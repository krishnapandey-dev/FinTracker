package com.krishna.fintracker.service;

import com.krishna.fintracker.dto.request.*;
import com.krishna.fintracker.dto.response.AuthResponse;
import com.krishna.fintracker.dto.response.UserResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request, String appBaseUrl);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(String refreshToken);

    void verifyEmail(String token);

    void requestPasswordReset(String email);

    void resetPassword(String token, String newPassword);

    UserResponse getCurrentUser(String userId);

    void logout(String userId);
}
