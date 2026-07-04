package com.txnengine.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategorizationResult {
    private String category;
    private String subCategory;
    private BigDecimal confidence;
    private String strategyUsed;
}
