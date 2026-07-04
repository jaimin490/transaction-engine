package com.txnengine.service;

import com.txnengine.dto.request.TransactionIngestRequest;
import com.txnengine.dto.response.BulkIngestResponse;
import com.txnengine.entity.Transaction;
import com.txnengine.entity.TransactionSource;
import com.txnengine.repository.MerchantCategoryRepository;
import com.txnengine.repository.TransactionRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import com.txnengine.service.impl.TransactionServiceImpl;
import com.txnengine.mapper.TransactionMapper;
import org.mapstruct.factory.Mappers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionServiceTest {

    private TransactionRepository transactionRepository;
    private MerchantCategoryRepository merchantCategoryRepository;
    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        transactionRepository = mock(TransactionRepository.class);
        merchantCategoryRepository = mock(MerchantCategoryRepository.class);
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        TransactionMapper transactionMapper = Mappers.getMapper(TransactionMapper.class);
        transactionService = new TransactionServiceImpl(transactionRepository, merchantCategoryRepository, validator, transactionMapper);
    }

    @Test
    void whenMerchantNameBlank_thenRejected() {
        TransactionIngestRequest request = TransactionIngestRequest.builder()
                .merchantName(" ")
                .amount(BigDecimal.TEN)
                .currency("USD")
                .transactionDate(LocalDate.now())
                .source(TransactionSource.BANK_FEED)
                .build();

        BulkIngestResponse response = transactionService.ingestTransactions(List.of(request));

        assertEquals(1, response.getTotalReceived());
        assertEquals(0, response.getAccepted());
        assertEquals(1, response.getRejected());
        assertTrue(response.getRejectionReasons().get(0).getReason().contains("merchantName must not be blank"));
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void whenCurrencyInvalid_thenRejected() {
        TransactionIngestRequest request = TransactionIngestRequest.builder()
                .merchantName("Walmart")
                .amount(BigDecimal.TEN)
                .currency("XXX")
                .transactionDate(LocalDate.now())
                .source(TransactionSource.BANK_FEED)
                .build();

        BulkIngestResponse response = transactionService.ingestTransactions(List.of(request));

        assertEquals(1, response.getTotalReceived());
        assertEquals(0, response.getAccepted());
        assertEquals(1, response.getRejected());
        assertEquals("Unsupported currency: XXX", response.getRejectionReasons().get(0).getReason());
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void whenAmountNegativeOrZero_thenRejected() {
        TransactionIngestRequest requestZero = TransactionIngestRequest.builder()
                .merchantName("Walmart")
                .amount(BigDecimal.ZERO)
                .currency("USD")
                .transactionDate(LocalDate.now())
                .source(TransactionSource.BANK_FEED)
                .build();

        TransactionIngestRequest requestNegative = TransactionIngestRequest.builder()
                .merchantName("Walmart")
                .amount(BigDecimal.valueOf(-5.00))
                .currency("USD")
                .transactionDate(LocalDate.now())
                .source(TransactionSource.BANK_FEED)
                .build();

        BulkIngestResponse response = transactionService.ingestTransactions(List.of(requestZero, requestNegative));

        assertEquals(2, response.getTotalReceived());
        assertEquals(0, response.getAccepted());
        assertEquals(2, response.getRejected());
        assertTrue(response.getRejectionReasons().get(0).getReason().contains("amount must be greater than zero"));
        assertTrue(response.getRejectionReasons().get(1).getReason().contains("amount must be greater than zero"));
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void whenFutureDate_thenRejected() {
        TransactionIngestRequest request = TransactionIngestRequest.builder()
                .merchantName("Walmart")
                .amount(BigDecimal.TEN)
                .currency("USD")
                .transactionDate(LocalDate.now().plusDays(1))
                .source(TransactionSource.BANK_FEED)
                .build();

        BulkIngestResponse response = transactionService.ingestTransactions(List.of(request));

        assertEquals(1, response.getTotalReceived());
        assertEquals(0, response.getAccepted());
        assertEquals(1, response.getRejected());
        assertTrue(response.getRejectionReasons().get(0).getReason().contains("transactionDate must not be in the future"));
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void whenDuplicateInBatchOrDb_thenSecondOccurrenceRejected() {
        TransactionIngestRequest req1 = TransactionIngestRequest.builder()
                .merchantName("Amazon")
                .amount(BigDecimal.valueOf(100.00))
                .currency("USD")
                .transactionDate(LocalDate.of(2026, 6, 15))
                .source(TransactionSource.BANK_FEED)
                .build();

        TransactionIngestRequest req2Duplicate = TransactionIngestRequest.builder()
                .merchantName("Amazon")
                .amount(BigDecimal.valueOf(100.00))
                .currency("USD")
                .transactionDate(LocalDate.of(2026, 6, 15))
                .source(TransactionSource.BANK_FEED)
                .build();

        when(transactionRepository.existsDuplicate("Amazon", BigDecimal.valueOf(100.00), LocalDate.of(2026, 6, 15), TransactionSource.BANK_FEED))
                .thenReturn(false);

        BulkIngestResponse response = transactionService.ingestTransactions(List.of(req1, req2Duplicate));

        assertEquals(2, response.getTotalReceived());
        assertEquals(1, response.getAccepted());
        assertEquals(1, response.getRejected());
        assertEquals("DUPLICATE", response.getRejectionReasons().get(0).getReason());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void whenDuplicateExistsInDb_thenRejected() {
        TransactionIngestRequest req = TransactionIngestRequest.builder()
                .merchantName("Amazon")
                .amount(BigDecimal.valueOf(100.00))
                .currency("USD")
                .transactionDate(LocalDate.of(2026, 6, 15))
                .source(TransactionSource.BANK_FEED)
                .build();

        when(transactionRepository.existsDuplicate("Amazon", BigDecimal.valueOf(100.00), LocalDate.of(2026, 6, 15), TransactionSource.BANK_FEED))
                .thenReturn(true);

        BulkIngestResponse response = transactionService.ingestTransactions(List.of(req));

        assertEquals(1, response.getTotalReceived());
        assertEquals(0, response.getAccepted());
        assertEquals(1, response.getRejected());
        assertEquals("DUPLICATE", response.getRejectionReasons().get(0).getReason());
        verify(transactionRepository, never()).save(any(Transaction.class));
    }
}
