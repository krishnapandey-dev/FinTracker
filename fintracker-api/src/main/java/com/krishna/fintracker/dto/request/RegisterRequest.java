package com.krishna.fintracker.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

    @NotBlank(message = "firstName.not.blank")
    @Size(min = 2, max = 50, message = "firstName.size")
    String firstName,

    @NotBlank(message = "lastName.not.blank")
    @Size(min = 2, max = 50, message = "lastName.size")
    String lastName,

    @NotBlank(message = "email.not.blank")
    @Email(message = "email.invalid")
    String email,

    @NotBlank(message = "password.not.blank")
    @Size(min = 8, message = "password.size")
    String password
) {}
