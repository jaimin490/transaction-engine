package com.txnengine.strategy;

import com.txnengine.client.LlmClient;
import com.txnengine.dto.response.CategorizationResult;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Order(2)
@ConditionalOnProperty(name = "categorization.fallback.enabled", havingValue = "true")
@RequiredArgsConstructor
public class FallbackLlmStrategy implements CategorizationStrategy {

    private final LlmClient llmClient;

    @Override
    public Optional<CategorizationResult> categorize(String merchantName) {
        if (merchantName == null || merchantName.isBlank()) {
            return Optional.empty();
        }

        return llmClient.categorizeMerchant(merchantName)
                .map(llmRes -> new CategorizationResult(
                        llmRes.getCategory(),
                        llmRes.getSubCategory(),
                        llmRes.getConfidence(),
                        getStrategyName()
                ));
    }

    @Override
    public String getStrategyName() {
        return "LLM_FALLBACK";
    }
}
