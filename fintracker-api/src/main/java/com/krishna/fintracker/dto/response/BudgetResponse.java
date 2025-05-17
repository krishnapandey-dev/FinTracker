package com.krishna.fintracker.dto.response;

import com.krishna.fintracker.enums.TransactionType;

import java.math.BigDecimal;

public record BudgetResponse(
    String budgetId,
    CategoryResponse category,
    TransactionType type,
    BigDecimal limitAmount,
    BigDecimal spentAmount,
    BigDecimal remainingAmount,
    double utilizationPercentage,
    boolean isOverBudget,
    Integer year,
    Integer month
) {}
