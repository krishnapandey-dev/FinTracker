package com.krishna.fintracker.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

    @NotBlank(message = "email.not.blank")
    @Email(message = "email.invalid")
    String email,

    @NotBlank(message = "password.not.blank")
    String password
) {}
