package com.txnengine.service.impl;

import com.txnengine.repository.TransactionRepository;
import com.txnengine.service.CategorizationOrchestrator;
import com.txnengine.service.CategorizationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategorizationOrchestratorImpl implements CategorizationOrchestrator {

    private final TransactionRepository transactionRepository;
    private final CategorizationService categorizationService;

    @Override
    @Async("categorizationExecutor")
    public void triggerCategorization() {
        log.info("Starting background async transaction categorization job...");

        List<String> uncategorizedMerchants = transactionRepository.findUncategorisedMerchants();
        int total = uncategorizedMerchants.size();
        int succeeded = 0;
        int failed = 0;

        log.info("Found {} uncategorized merchants to process.", total);

        for (String merchant : uncategorizedMerchants) {
            try {
                categorizationService.categorizeMerchant(merchant);
                succeeded++;
            } catch (Exception e) {
                log.error("Failed to process categorisation for merchant '{}'", merchant, e);
                failed++;
            }
        }

        log.info("Finished background async transaction categorization job. Total processed: {}, Succeeded: {}, Failed: {}", total, succeeded, failed);
    }
}
