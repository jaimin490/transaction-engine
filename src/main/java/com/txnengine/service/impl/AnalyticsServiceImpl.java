package com.txnengine.service.impl;

import com.txnengine.dto.response.AnalyticsSummaryResponse;
import com.txnengine.dto.response.CategorySpendItem;
import com.txnengine.dto.response.MerchantSpendItem;
import com.txnengine.dto.response.Period;
import com.txnengine.dto.response.MonthOverMonthDelta;
import com.txnengine.repository.TransactionRepository;
import com.txnengine.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final TransactionRepository transactionRepository;

    @Override
    public AnalyticsSummaryResponse getSpendSummary(LocalDate fromDate, LocalDate toDate) {
        LocalDate today = LocalDate.now();
        LocalDate defaultFrom = today.withDayOfMonth(1);
        LocalDate defaultTo = today.with(TemporalAdjusters.lastDayOfMonth());

        LocalDate queryFrom = (fromDate != null) ? fromDate : defaultFrom;
        LocalDate queryTo = (toDate != null) ? toDate : defaultTo;

        // 1. Total Spend in Query Range
        BigDecimal totalSpend = transactionRepository.getTotalSpend(queryFrom, queryTo);
        if (totalSpend == null) {
            totalSpend = BigDecimal.ZERO;
        }

        // 2. Spend by Category
        List<Object[]> categoryData = transactionRepository.getSpendByCategory(queryFrom, queryTo);
        List<CategorySpendItem> spendByCategory = new ArrayList<>();
        for (Object[] row : categoryData) {
            String category = (String) row[0];
            BigDecimal spend = (BigDecimal) row[1];
            long count = (long) row[2];
            spendByCategory.add(new CategorySpendItem(category, spend != null ? spend : BigDecimal.ZERO, count));
        }

        // 3. Top Merchants (Limit 10)
        List<Object[]> merchantData = transactionRepository.getTopMerchants(queryFrom, queryTo, PageRequest.of(0, 10));
        List<MerchantSpendItem> topMerchants = new ArrayList<>();
        for (Object[] row : merchantData) {
            String merchantName = (String) row[0];
            BigDecimal spend = (BigDecimal) row[1];
            long count = (long) row[2];
            topMerchants.add(new MerchantSpendItem(merchantName, spend != null ? spend : BigDecimal.ZERO, count));
        }

        // 4. MoM Delta Calculations (Current calendar month vs previous calendar month)
        LocalDate curMonthStart = today.withDayOfMonth(1);
        LocalDate curMonthEnd = today.with(TemporalAdjusters.lastDayOfMonth());

        LocalDate prevMonthStart = today.minusMonths(1).withDayOfMonth(1);
        LocalDate prevMonthEnd = today.minusMonths(1).with(TemporalAdjusters.lastDayOfMonth());

        BigDecimal curSpend = transactionRepository.getTotalSpend(curMonthStart, curMonthEnd);
        BigDecimal prevSpend = transactionRepository.getTotalSpend(prevMonthStart, prevMonthEnd);

        if (curSpend == null) curSpend = BigDecimal.ZERO;
        if (prevSpend == null) prevSpend = BigDecimal.ZERO;

        BigDecimal deltaAmount = curSpend.subtract(prevSpend);
        BigDecimal deltaPercentage = null;

        if (prevSpend.compareTo(BigDecimal.ZERO) > 0) {
            deltaPercentage = deltaAmount.divide(prevSpend, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        MonthOverMonthDelta momDelta = new MonthOverMonthDelta(
                curSpend,
                prevSpend,
                deltaAmount,
                deltaPercentage
        );

        return new AnalyticsSummaryResponse(
                new Period(queryFrom, queryTo),
                totalSpend,
                spendByCategory,
                topMerchants,
                momDelta
        );
    }
}
