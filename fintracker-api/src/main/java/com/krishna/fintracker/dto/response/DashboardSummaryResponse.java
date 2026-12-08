package com.krishna.fintracker.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSummaryResponse(
    BigDecimal totalIncome,
    BigDecimal totalExpense,
    BigDecimal netSavings,
    BigDecimal monthlyIncome,
    BigDecimal monthlyExpense,
    BigDecimal monthlySavings,
    List<CategoryBreakdownItem> expenseBreakdown,
    List<CategoryBreakdownItem> incomeBreakdown,
    List<MonthlyTrendItem> monthlyTrend,
    List<RecentTransactionItem> recentTransactions
) {

    public record CategoryBreakdownItem(
        String categoryName,
        String color,
        BigDecimal amount,
        double percentage
    ) {}

    public record MonthlyTrendItem(
        int year,
        int month,
        String monthLabel,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal savings
    ) {}

    public record RecentTransactionItem(
        String transactionId,
        String type,
        BigDecimal amount,
        String description,
        String date,
        String categoryName,
        String categoryColor
    ) {}
}
