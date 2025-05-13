package com.krishna.fintracker.service.impl;

import com.krishna.fintracker.dto.request.*;
import com.krishna.fintracker.dto.response.AuthResponse;
import com.krishna.fintracker.dto.response.UserResponse;
import com.krishna.fintracker.entity.RefreshToken;
import com.krishna.fintracker.entity.User;
import com.krishna.fintracker.exception.*;
import com.krishna.fintracker.repository.RefreshTokenRepository;
import com.krishna.fintracker.repository.UserRepository;
import com.krishna.fintracker.security.JwtService;
import com.krishna.fintracker.service.AuthService;
import com.krishna.fintracker.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    // 24h for email verification, 10 days for password reset
    private static final long EMAIL_VERIFICATION_EXPIRY_MS = 86_400_000L;
    private static final long PASSWORD_RESET_EXPIRY_MS = 864_000_000L;

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpirationMs;

    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpirationMs;

    @Value("${app.client-url}")
    private String clientUrl;

    @Value("${app.email.verification-url}")
    private String emailVerificationPath;

    @Value("${app.email.password-reset-url}")
    private String passwordResetUrl;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request, String appBaseUrl) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ResourceAlreadyExistsException("email.registered");
        }

        String userId = UUID.randomUUID().toString();
        String emailVerificationToken = jwtService.generateToken(request.email(), EMAIL_VERIFICATION_EXPIRY_MS);

        User user = User.builder()
            .userId(userId)
            .firstName(request.firstName())
            .lastName(request.lastName())
            .email(request.email())
            .encryptedPassword(passwordEncoder.encode(request.password()))
            .emailVerificationToken(emailVerificationToken)
            .emailVerificationStatus(false)
            .build();

        userRepository.save(user);

        // Send verification email asynchronously
        String verificationUrl = appBaseUrl + emailVerificationPath + emailVerificationToken;
        emailService.sendVerificationEmail(user, verificationUrl);

        log.info("User registered: userId={}", userId);

        // Return tokens — user can still get tokens but can't access protected routes until email is verified
        String accessToken = jwtService.generateAccessToken(userId);
        RefreshToken refreshToken = createRefreshToken(user);

        return AuthResponse.of(accessToken, refreshToken.getToken(), accessTokenExpirationMs, mapToUserResponse(user));
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
            .orElseThrow(() -> new ResourceNotFoundException("email.not.found"));

        if (!user.getEmailVerificationStatus()) {
            throw new EmailNotVerifiedException("email.not.verified");
        }

        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUserId(), request.password())
            );
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("bad.credentials");
        }

        // Revoke all existing refresh tokens for this user (single active session per login)
        refreshTokenRepository.revokeAllByUser(user);

        String accessToken = jwtService.generateAccessToken(user.getUserId());
        RefreshToken refreshToken = createRefreshToken(user);

        log.info("User logged in: userId={}", user.getUserId());

        return AuthResponse.of(accessToken, refreshToken.getToken(), accessTokenExpirationMs, mapToUserResponse(user));
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
            .orElseThrow(() -> new InvalidTokenException("invalid.refresh.token"));

        if (!refreshToken.isValid()) {
            refreshTokenRepository.delete(refreshToken);
            throw new InvalidTokenException("invalid.refresh.token");
        }

        User user = refreshToken.getUser();

        // Rotate: revoke old, issue new
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        String newAccessToken = jwtService.generateAccessToken(user.getUserId());
        RefreshToken newRefreshToken = createRefreshToken(user);

        log.debug("Refresh token rotated: userId={}", user.getUserId());

        return AuthResponse.of(newAccessToken, newRefreshToken.getToken(), accessTokenExpirationMs, mapToUserResponse(user));
    }

    @Override
    @Transactional
    public void verifyEmail(String token) {
        User user = userRepository.findByEmailVerificationToken(token)
            .orElseThrow(() -> new InvalidTokenException("invalid.token"));

        if (jwtService.isTokenExpired(token)) {
            throw new InvalidTokenException("email.verification.token.expired");
        }

        user.setEmailVerificationToken(null);
        user.setEmailVerificationStatus(true);
        userRepository.save(user);

        log.info("Email verified: userId={}", user.getUserId());
    }

    @Override
    @Transactional
    public void requestPasswordReset(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("email.not.found"));

        String resetToken = jwtService.generateToken(user.getUserId(), PASSWORD_RESET_EXPIRY_MS);
        String resetUrl = passwordResetUrl + resetToken;

        emailService.sendPasswordResetEmail(user, resetUrl);

        log.info("Password reset requested: userId={}", user.getUserId());
    }

    @Override
    @Transactional
    public void resetPassword(String token, String newPassword) {
        if (jwtService.isTokenExpired(token)) {
            throw new InvalidTokenException("reset.password.token.expired");
        }

        String userId = jwtService.extractSubject(token);
        User user = userRepository.findByUserId(userId)
            .orElseThrow(() -> new InvalidTokenException("invalid.token"));

        user.setEncryptedPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Revoke all refresh tokens on password change
        refreshTokenRepository.revokeAllByUser(user);

        log.info("Password reset completed: userId={}", user.getUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String userId) {
        User user = userRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("invalid.userId"));
        return mapToUserResponse(user);
    }

    @Override
    @Transactional
    public void logout(String userId) {
        User user = userRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("invalid.userId"));
        refreshTokenRepository.revokeAllByUser(user);
        log.info("User logged out: userId={}", userId);
    }

    // ──────────────────────────────────────────────────────────────────
    // Private helpers
    // ──────────────────────────────────────────────────────────────────

    private RefreshToken createRefreshToken(User user) {
        RefreshToken refreshToken = RefreshToken.builder()
            .token(UUID.randomUUID().toString())
            .user(user)
            .expiresAt(Instant.now().plusMillis(refreshTokenExpirationMs))
            .revoked(false)
            .build();
        return refreshTokenRepository.save(refreshToken);
    }

    private UserResponse mapToUserResponse(User user) {
        return new UserResponse(
            user.getUserId(),
            user.getFirstName(),
            user.getLastName(),
            user.getEmail(),
            user.getEmailVerificationStatus(),
            user.getCreatedAt()
        );
    }
}
