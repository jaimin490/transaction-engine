package com.txnengine.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthOverMonthDelta {
    private BigDecimal currentMonthSpend;
    private BigDecimal previousMonthSpend;
    private BigDecimal deltaAmount;
    private BigDecimal deltaPercentage;
}
