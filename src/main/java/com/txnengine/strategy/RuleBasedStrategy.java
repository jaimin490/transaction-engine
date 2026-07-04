package com.txnengine.strategy;

import com.txnengine.dto.response.CategorizationResult;
import com.txnengine.entity.CategoryRule;
import com.txnengine.repository.CategoryRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@Order(1)
@RequiredArgsConstructor
public class RuleBasedStrategy implements CategorizationStrategy {

    private final CategoryRuleRepository categoryRuleRepository;

    @Override
    public Optional<CategorizationResult> categorize(String merchantName) {
        if (merchantName == null || merchantName.isBlank()) {
            return Optional.empty();
        }

        String normalizedMerchant = merchantName.toUpperCase();
        List<CategoryRule> activeRules = categoryRuleRepository.findByIsActiveTrueOrderByPriorityAsc();

        for (CategoryRule rule : activeRules) {
            String keyword = rule.getKeyword().toUpperCase();
            if (normalizedMerchant.contains(keyword)) {
                return Optional.of(new CategorizationResult(
                        rule.getCategory(),
                        rule.getSubCategory(),
                        BigDecimal.valueOf(1.00),
                        getStrategyName()
                ));
            }
        }

        return Optional.empty();
    }

    @Override
    public String getStrategyName() {
        return "RULE_BASED";
    }
}
