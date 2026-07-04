package com.txnengine.service;

import com.txnengine.dto.response.AnalyticsSummaryResponse;
import java.time.LocalDate;

public interface AnalyticsService {
    AnalyticsSummaryResponse getSpendSummary(LocalDate fromDate, LocalDate toDate);
}
