package com.txnengine.controller;

import com.txnengine.dto.request.CategoryRuleRequest;
import com.txnengine.dto.response.CategoryRuleResponse;
import com.txnengine.service.RuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/rules")
@RequiredArgsConstructor
@Tag(name = "Rules API", description = "Endpoints for managing categorization keyword rules")
public class RuleController {

    private final RuleService ruleService;

    @PostMapping
    @Operation(summary = "Upsert categorisation rule", description = "Creates a rule if it doesn't exist, otherwise updates the existing rule.")
    public ResponseEntity<CategoryRuleResponse> upsertRule(@Valid @RequestBody CategoryRuleRequest request) {
        boolean exists = ruleService.existsByKeyword(request.getKeyword());
        CategoryRuleResponse rule = ruleService.upsertRule(request);
        if (exists) {
            return ResponseEntity.ok(rule);
        } else {
            return ResponseEntity.status(HttpStatus.CREATED).body(rule);
        }
    }

    @GetMapping
    @Operation(summary = "Get rules list", description = "Retrieve a paginated list of all categorisation rules.")
    public ResponseEntity<Page<CategoryRuleResponse>> getRules(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "priority") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        Sort.Direction direction = Sort.Direction.fromString(sortDir);
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(direction, sortBy));
        Page<CategoryRuleResponse> rules = ruleService.getRules(pageable);
        return ResponseEntity.ok(rules);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete rule", description = "Deactivates a classification rule by setting is_active to false.")
    public ResponseEntity<Void> deleteRule(@PathVariable Long id) {
        ruleService.softDeleteRule(id);
        return ResponseEntity.noContent().build();
    }
}
