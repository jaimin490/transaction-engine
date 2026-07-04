package com.txnengine.controller;

import com.txnengine.dto.request.TransactionIngestRequest;
import com.txnengine.dto.response.BulkIngestResponse;
import com.txnengine.dto.response.PagedTransactionResponse;
import com.txnengine.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions API", description = "Endpoints for ingesting and querying financial transactions")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/bulk")
    @Operation(summary = "Bulk ingest transactions", description = "Ingests multiple transactions with partial-acceptance validation and duplicate detection.")
    public ResponseEntity<BulkIngestResponse> bulkIngest(@RequestBody List<TransactionIngestRequest> requests) {
        var response = transactionService.ingestTransactions(requests);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Query transactions", description = "Query transactions with optional filtering and pagination.")
    public ResponseEntity<PagedTransactionResponse> getTransactions(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "transactionDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        var response = transactionService.getTransactions(category, source, fromDate, toDate, page, size, sortBy, sortDir);
        return ResponseEntity.ok(response);
    }
}
