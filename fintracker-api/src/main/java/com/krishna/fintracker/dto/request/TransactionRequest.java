package com.krishna.fintracker.dto.request;

import com.krishna.fintracker.enums.RecurrenceType;
import com.krishna.fintracker.enums.TransactionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(

    @NotNull(message = "type.not.null")
    TransactionType type,

    @NotNull(message = "amount.not.null")
    @Positive(message = "amount.positive")
    BigDecimal amount,

    @NotNull(message = "date.not.null")
    LocalDate date,

    @Size(max = 255, message = "description.size")
    String description,

    @Size(max = 500)
    String notes,

    String categoryId,

    RecurrenceType recurrence
) {}
