package com.txnengine.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MerchantSpendItem {
    private String merchantName;
    private BigDecimal totalSpend;
    private long transactionCount;
}
