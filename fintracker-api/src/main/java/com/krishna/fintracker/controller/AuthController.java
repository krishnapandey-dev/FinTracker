package com.krishna.fintracker.controller;

import com.krishna.fintracker.dto.request.*;
import com.krishna.fintracker.dto.response.ApiResponse;
import com.krishna.fintracker.dto.response.AuthResponse;
import com.krishna.fintracker.dto.response.UserResponse;
import com.krishna.fintracker.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Authentication", description = "User registration, login, and token management")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user account")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
        @Valid @RequestBody RegisterRequest request,
        HttpServletRequest httpRequest
    ) {
        String appBaseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        AuthResponse response = authService.register(request, appBaseUrl);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Registration successful. Please check your email to verify your account.", response));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate with email and password")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok("Login successful", response));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token using a refresh token")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
        @RequestParam @NotBlank String token
    ) {
        AuthResponse response = authService.refreshToken(token);
        return ResponseEntity.ok(ApiResponse.ok("Token refreshed", response));
    }

    @GetMapping("/email-verification")
    @Operation(summary = "Verify email address via token link")
    public ModelAndView verifyEmail(
        @RequestParam @NotBlank(message = "token.not.blank") String token
    ) {
        authService.verifyEmail(token);
        // Redirect to client app after successful verification
        return new ModelAndView("redirect:/email-verified");
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Request a password reset email")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
        @Valid @RequestBody PasswordResetRequest request
    ) {
        authService.requestPasswordReset(request.email());
        return ResponseEntity.ok(ApiResponse.ok("If an account with that email exists, a password reset link has been sent."));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password using a valid reset token")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
        @Valid @RequestBody NewPasswordRequest request
    ) {
        authService.resetPassword(request.token(), request.password());
        return ResponseEntity.ok(ApiResponse.ok("Password reset successfully. Please log in with your new password."));
    }

    @GetMapping("/me")
    @Operation(summary = "Get the currently authenticated user's profile", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        UserResponse user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok(user));
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke refresh tokens and log out", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<Void>> logout(
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        authService.logout(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok("Logged out successfully."));
    }
}
