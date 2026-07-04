package com.txnengine.service;

import com.txnengine.dto.request.CategoryRuleRequest;
import com.txnengine.dto.response.CategoryRuleResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RuleService {
    CategoryRuleResponse upsertRule(CategoryRuleRequest request);
    Page<CategoryRuleResponse> getRules(Pageable pageable);
    void softDeleteRule(Long id);
    boolean existsByKeyword(String keyword);
}
