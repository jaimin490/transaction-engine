package com.txnengine.client.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LlmResponse {
    private String category;
    private String subCategory;
    private BigDecimal confidence;
}
