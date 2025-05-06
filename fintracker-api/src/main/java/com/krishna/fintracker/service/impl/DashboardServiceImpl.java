package com.krishna.fintracker.service.impl;

import com.krishna.fintracker.dto.response.DashboardSummaryResponse;
import com.krishna.fintracker.dto.response.DashboardSummaryResponse.*;
import com.krishna.fintracker.entity.Transaction;
import com.krishna.fintracker.entity.User;
import com.krishna.fintracker.enums.TransactionType;
import com.krishna.fintracker.exception.ResourceNotFoundException;
import com.krishna.fintracker.repository.TransactionRepository;
import com.krishna.fintracker.repository.UserRepository;
import com.krishna.fintracker.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary(String userId) {
        User user = getUser(userId);
        LocalDate now = LocalDate.now();
        LocalDate monthStart = now.withDayOfMonth(1);
        LocalDate monthEnd = now.withDayOfMonth(now.lengthOfMonth());

        // All-time totals
        BigDecimal totalIncome = sumByType(user, TransactionType.INCOME, LocalDate.of(2000, 1, 1), now);
        BigDecimal totalExpense = sumByType(user, TransactionType.EXPENSE, LocalDate.of(2000, 1, 1), now);

        // Current month
        BigDecimal monthlyIncome = sumByType(user, TransactionType.INCOME, monthStart, monthEnd);
        BigDecimal monthlyExpense = sumByType(user, TransactionType.EXPENSE, monthStart, monthEnd);

        // Category breakdown for expenses (last 30 days)
        List<CategoryBreakdownItem> expenseBreakdown = buildCategoryBreakdown(user, TransactionType.EXPENSE, monthStart, monthEnd);
        List<CategoryBreakdownItem> incomeBreakdown = buildCategoryBreakdown(user, TransactionType.INCOME, monthStart, monthEnd);

        // Monthly trend (last 6 months)
        List<MonthlyTrendItem> monthlyTrend = buildMonthlyTrend(user, now.minusMonths(5).withDayOfMonth(1), monthEnd);

        // Recent 5 transactions
        List<RecentTransactionItem> recent = buildRecentTransactions(user, 5);

        return new DashboardSummaryResponse(
            totalIncome, totalExpense, totalIncome.subtract(totalExpense),
            monthlyIncome, monthlyExpense, monthlyIncome.subtract(monthlyExpense),
            expenseBreakdown, incomeBreakdown,
            monthlyTrend, recent
        );
    }

    // ──────────────────────────────────────────────────────────────────
    // Private helpers
    // ──────────────────────────────────────────────────────────────────

    private BigDecimal sumByType(User user, TransactionType type, LocalDate start, LocalDate end) {
        BigDecimal result = transactionRepository.sumByUserAndTypeAndDateBetween(user, type, start, end);
        return result != null ? result : BigDecimal.ZERO;
    }

    private List<CategoryBreakdownItem> buildCategoryBreakdown(
        User user, TransactionType type, LocalDate start, LocalDate end
    ) {
        List<Object[]> raw = transactionRepository.findCategoryBreakdownRaw(user, type, start, end);
        BigDecimal total = raw.stream()
            .map(r -> (BigDecimal) r[2])
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return raw.stream().map(r -> {
            BigDecimal amount = (BigDecimal) r[2];
            double pct = total.compareTo(BigDecimal.ZERO) == 0 ? 0.0
                : amount.multiply(BigDecimal.valueOf(100)).divide(total, 2, RoundingMode.HALF_UP).doubleValue();
            return new CategoryBreakdownItem((String) r[0], (String) r[1], amount, pct);
        }).toList();
    }

    private List<MonthlyTrendItem> buildMonthlyTrend(User user, LocalDate start, LocalDate end) {
        List<Object[]> raw = transactionRepository.findMonthlyTrendRaw(user, start, end);

        // Group by year+month
        Map<String, BigDecimal[]> grouped = new LinkedHashMap<>();
        for (Object[] row : raw) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            String key = year + "-" + month;
            TransactionType type = row[2] instanceof TransactionType
                ? (TransactionType) row[2]
                : TransactionType.valueOf(String.valueOf(row[2]));
            BigDecimal amount = (BigDecimal) row[3];

            grouped.computeIfAbsent(key, k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            if (type == TransactionType.INCOME) grouped.get(key)[0] = amount;
            else if (type == TransactionType.EXPENSE) grouped.get(key)[1] = amount;
        }

        // Fill in any missing months in range
        List<MonthlyTrendItem> result = new ArrayList<>();
        YearMonth cursor = YearMonth.from(start);
        YearMonth endYM = YearMonth.from(end);
        while (!cursor.isAfter(endYM)) {
            String key = cursor.getYear() + "-" + cursor.getMonthValue();
            BigDecimal[] data = grouped.getOrDefault(key, new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            BigDecimal income = data[0];
            BigDecimal expense = data[1];
            String label = Month.of(cursor.getMonthValue()).getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                + " " + cursor.getYear();
            result.add(new MonthlyTrendItem(cursor.getYear(), cursor.getMonthValue(), label, income, expense, income.subtract(expense)));
            cursor = cursor.plusMonths(1);
        }
        return result;
    }

    private List<RecentTransactionItem> buildRecentTransactions(User user, int limit) {
        return transactionRepository.findByUserAndDeletedFalseOrderByDateDesc(user)
            .stream()
            .limit(limit)
            .map(t -> new RecentTransactionItem(
                t.getTransactionId(),
                t.getType().name(),
                t.getAmount(),
                t.getDescription(),
                t.getDate().toString(),
                t.getCategory() != null ? t.getCategory().getName() : null,
                t.getCategory() != null ? t.getCategory().getColor() : null
            ))
            .toList();
    }

    private User getUser(String userId) {
        return userRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("invalid.userId"));
    }
}
