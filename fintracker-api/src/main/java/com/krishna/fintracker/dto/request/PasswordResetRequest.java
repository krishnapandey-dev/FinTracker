package com.krishna.fintracker.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PasswordResetRequest(

    @NotBlank(message = "email.not.blank")
    @Email(message = "email.invalid")
    String email
) {}
