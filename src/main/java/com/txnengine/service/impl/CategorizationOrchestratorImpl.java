package com.txnengine.service.impl;

import com.txnengine.repository.TransactionRepository;
import com.txnengine.service.CategorizationOrchestrator;
import com.txnengine.service.CategorizationService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategorizationOrchestratorImpl implements CategorizationOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(CategorizationOrchestratorImpl.class);

    private final TransactionRepository transactionRepository;
    private final CategorizationService categorizationService;

    @Override
    @Async("categorizationExecutor")
    public void triggerCategorization() {
        log.info("Starting background async transaction categorization job...");

        List<String> uncategorisedMerchants = transactionRepository.findUncategorisedMerchants();
        int total = uncategorisedMerchants.size();
        int succeeded = 0;
        int failed = 0;

        log.info("Found {} uncategorised merchants to process.", total);

        for (String merchant : uncategorisedMerchants) {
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
