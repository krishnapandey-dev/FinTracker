package com.krishna.fintracker.dto.response;

import java.time.Instant;

public record UserResponse(
    String userId,
    String firstName,
    String lastName,
    String email,
    Boolean emailVerificationStatus,
    Instant createdAt
) {}
