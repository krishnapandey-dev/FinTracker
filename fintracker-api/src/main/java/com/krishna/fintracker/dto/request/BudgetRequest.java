package com.krishna.fintracker.dto.request;

import com.krishna.fintracker.enums.TransactionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record BudgetRequest(

    @NotNull
    String categoryId,

    @NotNull
    TransactionType type,

    @NotNull
    @Positive
    BigDecimal limitAmount,

    @NotNull
    Integer year,

    @NotNull
    Integer month
) {}
