package com.txnengine.service.impl;

import com.txnengine.dto.request.CategoryRuleRequest;
import com.txnengine.dto.response.CategoryRuleResponse;
import com.txnengine.entity.CategoryRule;
import com.txnengine.exception.ResourceNotFoundException;
import com.txnengine.mapper.CategoryRuleMapper;
import com.txnengine.repository.CategoryRuleRepository;
import com.txnengine.service.RuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RuleServiceImpl implements RuleService {

    private final CategoryRuleRepository categoryRuleRepository;
    private final CategoryRuleMapper categoryRuleMapper;

    @Override
    @Transactional
    public CategoryRuleResponse upsertRule(CategoryRuleRequest request) {
        CategoryRule rule = categoryRuleRepository.findByKeywordIgnoreCase(request.getKeyword())
                .map(existingRule -> {
                    existingRule.setCategory(request.getCategory());
                    existingRule.setSubCategory(request.getSubCategory());
                    existingRule.setPriority(request.getPriority());
                    if (request.getIsActive() != null) {
                        existingRule.setIsActive(request.getIsActive());
                    }
                    existingRule.setUpdatedAt(LocalDateTime.now());
                    return categoryRuleRepository.save(existingRule);
                })
                .orElseGet(() -> {
                    CategoryRule newRule = categoryRuleMapper.toEntity(request);
                    if (newRule.getIsActive() == null) {
                        newRule.setIsActive(true);
                    }
                    return categoryRuleRepository.save(newRule);
                });
        return categoryRuleMapper.toResponse(rule);
    }

    @Override
    public Page<CategoryRuleResponse> getRules(Pageable pageable) {
        Page<CategoryRule> rulesPage = categoryRuleRepository.findAll(pageable);
        return rulesPage.map(categoryRuleMapper::toResponse);
    }

    @Override
    @Transactional
    public void softDeleteRule(Long id) {
        CategoryRule rule = categoryRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rule not found with id: " + id));
        rule.setIsActive(false);
        rule.setUpdatedAt(LocalDateTime.now());
        categoryRuleRepository.save(rule);
    }

    @Override
    public boolean existsByKeyword(String keyword) {
        return categoryRuleRepository.findByKeywordIgnoreCase(keyword).isPresent();
    }
}
