package com.krishna.fintracker.dto.response;

import com.krishna.fintracker.enums.TransactionType;

public record CategoryResponse(
    String categoryId,
    String name,
    String color,
    String icon,
    TransactionType type,
    Boolean isDefault
) {}
