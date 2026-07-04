package com.txnengine.dto.response;

import com.txnengine.entity.TransactionSource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private Long id;
    private String merchantName;
    private BigDecimal amount;
    private String currency;
    private LocalDate transactionDate;
    private TransactionSource source;
    private String category;
    private String subCategory;
}
