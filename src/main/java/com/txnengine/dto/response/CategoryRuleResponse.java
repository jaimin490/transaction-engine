package com.txnengine.dto.response;

import java.time.LocalDateTime;

public record CategoryRuleResponse(
    Long id,
    String keyword,
    String category,
    String subCategory,
    Integer priority,
    Boolean isActive,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
