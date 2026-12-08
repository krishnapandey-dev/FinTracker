package com.krishna.fintracker.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewPasswordRequest(

    @NotBlank(message = "token.not.blank")
    String token,

    @NotBlank(message = "password.not.blank")
    @Size(min = 8, message = "password.size")
    String password
) {}
