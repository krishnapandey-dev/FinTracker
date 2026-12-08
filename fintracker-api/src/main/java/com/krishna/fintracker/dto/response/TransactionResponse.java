package com.krishna.fintracker.dto.response;

import com.krishna.fintracker.enums.RecurrenceType;
import com.krishna.fintracker.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record TransactionResponse(
    String transactionId,
    TransactionType type,
    BigDecimal amount,
    LocalDate date,
    String description,
    String notes,
    CategoryResponse category,
    RecurrenceType recurrence,
    Instant createdAt
) {}
