package com.txnengine.controller;

import com.txnengine.service.CategorizationOrchestrator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/categorise")
@RequiredArgsConstructor
@Tag(name = "Categorisation API", description = "Endpoints for triggering the categorization job")
public class CategorisationController {

    private final CategorizationOrchestrator categorizationOrchestrator;

    @PostMapping("/trigger")
    @Operation(summary = "Trigger async categorisation", description = "Starts the categorization process in the background for all currently uncategorized merchants.")
    public ResponseEntity<Map<String, String>> triggerCategorisation() {
        categorizationOrchestrator.triggerCategorization();
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of(
                "status", "TRIGGERED",
                "message", "Categorisation started in background"
        ));
    }
}
