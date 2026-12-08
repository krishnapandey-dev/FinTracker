package com.krishna.fintracker.dto.request;

import com.krishna.fintracker.enums.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryRequest(

    @NotBlank
    @Size(max = 60)
    String name,

    @NotNull
    TransactionType type,

    @Size(max = 7)
    String color,

    @Size(max = 10)
    String icon
) {}
