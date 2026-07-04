package com.txnengine.service.impl;

import com.txnengine.dto.request.TransactionIngestRequest;
import com.txnengine.dto.response.BulkIngestResponse;
import com.txnengine.dto.response.PagedTransactionResponse;
import com.txnengine.dto.response.RejectionReason;
import com.txnengine.dto.response.TransactionResponse;
import com.txnengine.entity.MerchantCategory;
import com.txnengine.entity.Transaction;
import com.txnengine.entity.TransactionSource;
import com.txnengine.mapper.TransactionMapper;
import com.txnengine.repository.MerchantCategoryRepository;
import com.txnengine.repository.TransactionRepository;
import com.txnengine.service.TransactionService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final MerchantCategoryRepository merchantCategoryRepository;
    private final Validator validator;
    private final TransactionMapper transactionMapper;

    private static final Set<String> ALLOWED_CURRENCIES = Set.of("USD", "EUR", "GBP", "INR", "JPY", "AUD", "CAD");

    @Override
    @Transactional
    public BulkIngestResponse ingestTransactions(List<TransactionIngestRequest> requests) {
        int accepted = 0;
        int rejected = 0;
        List<RejectionReason> rejectionReasons = new ArrayList<>();
        Set<String> batchUniqueKeys = new HashSet<>();

        for (int i = 0; i < requests.size(); i++) {
            TransactionIngestRequest req = requests.get(i);
            String merchantName = req.getMerchantName();

            // 1. JSR-303 Bean Validation
            Set<ConstraintViolation<TransactionIngestRequest>> violations = validator.validate(req);
            if (!violations.isEmpty()) {
                String reason = violations.stream()
                        .map(ConstraintViolation::getMessage)
                        .collect(Collectors.joining("; "));
                rejectionReasons.add(new RejectionReason(i, merchantName, reason));
                rejected++;
                continue;
            }

            // 2. Validate Currency Allow-list
            if (!ALLOWED_CURRENCIES.contains(req.getCurrency())) {
                rejectionReasons.add(new RejectionReason(i, merchantName, "Unsupported currency: " + req.getCurrency()));
                rejected++;
                continue;
            }

            // 3. Duplicate Detection (Batch-level and DB-level)
            String batchKey = String.format("%s|%s|%s|%s",
                    req.getMerchantName().trim().toLowerCase(),
                    req.getAmount().setScale(2).toString(),
                    req.getTransactionDate().toString(),
                    req.getSource().name()
            );

            boolean isDuplicate = batchUniqueKeys.contains(batchKey) ||
                    transactionRepository.existsDuplicate(
                            req.getMerchantName(),
                            req.getAmount(),
                            req.getTransactionDate(),
                            req.getSource()
                    );

            if (isDuplicate) {
                rejectionReasons.add(new RejectionReason(i, merchantName, "DUPLICATE"));
                rejected++;
                continue;
            }

            // 4. Save transaction (using mapper)
            Transaction transaction = transactionMapper.toEntity(req);
            transactionRepository.save(transaction);
            batchUniqueKeys.add(batchKey);
            accepted++;
        }

        return new BulkIngestResponse(requests.size(), accepted, rejected, rejectionReasons);
    }

    @Override
    public PagedTransactionResponse getTransactions(
            String category,
            String sourceStr,
            LocalDate fromDate,
            LocalDate toDate,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {
        TransactionSource source = null;
        if (sourceStr != null && !sourceStr.isBlank()) {
            source = TransactionSource.valueOf(sourceStr.toUpperCase());
        }

        Sort.Direction direction = Sort.Direction.fromString(sortDir);
        String sortProperty = "transactionDate".equalsIgnoreCase(sortBy) || "amount".equalsIgnoreCase(sortBy) ? sortBy : "transactionDate";
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(direction, sortProperty));

        Page<Transaction> txnPage = transactionRepository.findTransactionsWithFilters(category, source, fromDate, toDate, pageable);

        Set<String> merchants = txnPage.getContent().stream()
                .map(Transaction::getMerchantName)
                .collect(Collectors.toSet());

        Map<String, MerchantCategory> categoryMap = new HashMap<>();
        if (!merchants.isEmpty()) {
            for (String merchant : merchants) {
                merchantCategoryRepository.findByMerchantName(merchant)
                        .ifPresent(mc -> categoryMap.put(merchant, mc));
            }
        }

        // Map response items using mapper
        List<TransactionResponse> content = txnPage.getContent().stream()
                .map(t -> {
                    MerchantCategory mc = categoryMap.get(t.getMerchantName());
                    String cat = mc != null ? mc.getCategory() : null;
                    String subCat = mc != null ? mc.getSubCategory() : null;
                    return transactionMapper.toResponse(t, cat, subCat);
                })
                .collect(Collectors.toList());

        return new PagedTransactionResponse(
                content,
                txnPage.getNumber(),
                txnPage.getSize(),
                txnPage.getTotalElements(),
                txnPage.getTotalPages()
        );
    }
}
