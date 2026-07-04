package com.txnengine.service;

import com.txnengine.dto.request.TransactionIngestRequest;
import com.txnengine.dto.response.BulkIngestResponse;
import com.txnengine.dto.response.PagedTransactionResponse;

import java.time.LocalDate;
import java.util.List;

public interface TransactionService {
    BulkIngestResponse ingestTransactions(List<TransactionIngestRequest> requests);
    PagedTransactionResponse getTransactions(
            String category,
            String source,
            LocalDate fromDate,
            LocalDate toDate,
            int page,
            int size,
            String sortBy,
            String sortDir
    );
}
