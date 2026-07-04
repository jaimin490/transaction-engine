package com.txnengine.strategy;

import com.txnengine.dto.response.CategorizationResult;
import java.util.Optional;

public interface CategorizationStrategy {
    Optional<CategorizationResult> categorize(String merchantName);
    String getStrategyName();
}
