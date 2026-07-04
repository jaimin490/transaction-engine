package com.txnengine.integration;

import com.txnengine.dto.request.CategoryRuleRequest;
import com.txnengine.dto.request.TransactionIngestRequest;
import com.txnengine.dto.response.AnalyticsSummaryResponse;
import com.txnengine.dto.response.BulkIngestResponse;
import com.txnengine.dto.response.PagedTransactionResponse;
import com.txnengine.entity.TransactionSource;
import com.txnengine.repository.MerchantCategoryRepository;
import com.txnengine.repository.TransactionRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Testcontainers
class TransactionFlowIntegrationTest {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("transaction_engine")
            .withUsername("root")
            .withPassword("root");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private MerchantCategoryRepository merchantCategoryRepository;

    @AfterEach
    void tearDown() {
        transactionRepository.deleteAll();
        merchantCategoryRepository.deleteAll();
    }

    private String getBaseUrl() {
        return "http://localhost:" + port + "/api/v1";
    }

    @Test
    void testEndToEndTransactionFlow() {
        // 1. Bulk Ingest Transactions
        TransactionIngestRequest tx1 = TransactionIngestRequest.builder()
                .merchantName("UBER TRIP HELP")
                .amount(BigDecimal.valueOf(25.50))
                .currency("USD")
                .transactionDate(LocalDate.now())
                .source(TransactionSource.BANK_FEED)
                .build();

        TransactionIngestRequest tx2Duplicate = TransactionIngestRequest.builder()
                .merchantName("UBER TRIP HELP")
                .amount(BigDecimal.valueOf(25.50))
                .currency("USD")
                .transactionDate(LocalDate.now())
                .source(TransactionSource.BANK_FEED)
                .build();

        TransactionIngestRequest tx3Invalid = TransactionIngestRequest.builder()
                .merchantName("AMAZON STORE")
                .amount(BigDecimal.valueOf(-10.00))
                .currency("USD")
                .transactionDate(LocalDate.now())
                .source(TransactionSource.BANK_FEED)
                .build();

        TransactionIngestRequest tx4Valid = TransactionIngestRequest.builder()
                .merchantName("STARBUCKS CAFE")
                .amount(BigDecimal.valueOf(5.80))
                .currency("USD")
                .transactionDate(LocalDate.now())
                .source(TransactionSource.MANUAL)
                .build();

        ResponseEntity<BulkIngestResponse> ingestResponse = restTemplate.postForEntity(
                getBaseUrl() + "/transactions/bulk",
                List.of(tx1, tx2Duplicate, tx3Invalid, tx4Valid),
                BulkIngestResponse.class
        );

        assertEquals(HttpStatus.OK, ingestResponse.getStatusCode());
        BulkIngestResponse bulkRes = ingestResponse.getBody();
        assertNotNull(bulkRes);
        assertEquals(4, bulkRes.getTotalReceived());
        assertEquals(2, bulkRes.getAccepted());
        assertEquals(2, bulkRes.getRejected());

        // 2. Create rule via rules API
        CategoryRuleRequest newRule = CategoryRuleRequest.builder()
                .keyword("STARBUCKS")
                .category("Food & Dining")
                .subCategory("Coffee Shop")
                .priority(1)
                .isActive(true)
                .build();

        ResponseEntity<Map> ruleResponse = restTemplate.postForEntity(
                getBaseUrl() + "/rules",
                newRule,
                Map.class
        );
        assertTrue(ruleResponse.getStatusCode().is2xxSuccessful());

        // 3. Trigger async categorisation
        ResponseEntity<Map> triggerResponse = restTemplate.postForEntity(
                getBaseUrl() + "/categorise/trigger",
                null,
                Map.class
        );
        assertEquals(HttpStatus.ACCEPTED, triggerResponse.getStatusCode());

        // 4. Wait for async categorisation using Awaitility
        await().atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(500))
                .untilAsserted(() -> {
                    ResponseEntity<PagedTransactionResponse> getTxns = restTemplate.getForEntity(
                            getBaseUrl() + "/transactions",
                            PagedTransactionResponse.class
                    );
                    assertEquals(HttpStatus.OK, getTxns.getStatusCode());
                    PagedTransactionResponse pagedRes = getTxns.getBody();
                    assertNotNull(pagedRes);
                    assertEquals(2, pagedRes.getContent().size());

                    long categorisedCount = pagedRes.getContent().stream()
                            .filter(t -> t.getCategory() != null)
                            .count();
                    assertEquals(2, categorisedCount);
                });

        // 5. Query transactions filtered by category
        ResponseEntity<PagedTransactionResponse> transportResponse = restTemplate.getForEntity(
                getBaseUrl() + "/transactions?category=Transport",
                PagedTransactionResponse.class
        );
        assertEquals(HttpStatus.OK, transportResponse.getStatusCode());
        PagedTransactionResponse transportPaged = transportResponse.getBody();
        assertNotNull(transportPaged);
        assertEquals(1, transportPaged.getContent().size());
        assertEquals("UBER TRIP HELP", transportPaged.getContent().get(0).getMerchantName());

        // 6. Query spending analytics
        ResponseEntity<AnalyticsSummaryResponse> analyticsResponse = restTemplate.getForEntity(
                getBaseUrl() + "/analytics/summary",
                AnalyticsSummaryResponse.class
        );
        assertEquals(HttpStatus.OK, analyticsResponse.getStatusCode());
        AnalyticsSummaryResponse analytics = analyticsResponse.getBody();
        assertNotNull(analytics);
        assertEquals(BigDecimal.valueOf(31.30).setScale(2), analytics.getTotalSpend().setScale(2));
    }
}
