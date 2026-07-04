package com.txnengine.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategorySpendItem {
    private String category;
    private BigDecimal totalSpend;
    private long transactionCount;
}
