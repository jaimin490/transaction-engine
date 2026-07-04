package com.txnengine.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsSummaryResponse {
    private Period period;
    private BigDecimal totalSpend;
    private List<CategorySpendItem> spendByCategory;
    private List<MerchantSpendItem> topMerchants;
    private MonthOverMonthDelta monthOverMonthDelta;
}
