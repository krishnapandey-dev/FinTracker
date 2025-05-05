package com.krishna.fintracker.exception.handler;

import com.krishna.fintracker.exception.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global exception handler providing structured, consistent error responses
 * for all API error scenarios.
 */
@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private final MessageSource messageSource;

    // ──────────────────────────────────────────────────────────────────
    // Domain exceptions
    // ──────────────────────────────────────────────────────────────────

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, WebRequest request) {
        log.warn("Resource not found: {}", ex.getMessageCode());
        return buildError(HttpStatus.NOT_FOUND, resolveMessage(ex.getMessageCode()), request);
    }

    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleConflict(ResourceAlreadyExistsException ex, WebRequest request) {
        log.warn("Resource conflict: {}", ex.getMessageCode());
        return buildError(HttpStatus.CONFLICT, resolveMessage(ex.getMessageCode()), request);
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ErrorResponse> handleInvalidToken(InvalidTokenException ex, WebRequest request) {
        log.warn("Invalid token: {}", ex.getMessageCode());
        return buildError(HttpStatus.UNAUTHORIZED, resolveMessage(ex.getMessageCode()), request);
    }

    @ExceptionHandler(EmailNotVerifiedException.class)
    public ResponseEntity<ErrorResponse> handleEmailNotVerified(EmailNotVerifiedException ex, WebRequest request) {
        log.warn("Email not verified: {}", ex.getMessageCode());
        return buildError(HttpStatus.FORBIDDEN, resolveMessage(ex.getMessageCode()), request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex, WebRequest request) {
        log.warn("Access denied: {}", ex.getMessage());
        return buildError(HttpStatus.FORBIDDEN, resolveMessage("access.denied"), request);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex, WebRequest request) {
        log.warn("Bad credentials attempt");
        return buildError(HttpStatus.UNAUTHORIZED, resolveMessage("bad.credentials"), request);
    }

    // ──────────────────────────────────────────────────────────────────
    // Validation exceptions
    // ──────────────────────────────────────────────────────────────────

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
        MethodArgumentNotValidException ex,
        HttpHeaders headers,
        HttpStatusCode status,
        WebRequest request
    ) {
        Map<String, String> fieldErrors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .collect(Collectors.toMap(
                FieldError::getField,
                fe -> resolveMessage(fe.getDefaultMessage()),
                (first, second) -> first
            ));

        log.warn("Validation failed: {}", fieldErrors);

        var body = new ValidationErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            "Validation failed",
            Instant.now().toString(),
            extractPath(request),
            fieldErrors
        );
        return ResponseEntity.badRequest().body(body);
    }

    // ──────────────────────────────────────────────────────────────────
    // Catch-all
    // ──────────────────────────────────────────────────────────────────

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAll(Exception ex, WebRequest request) {
        log.error("Unhandled exception", ex);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, resolveMessage("server.error"), request);
    }

    // ──────────────────────────────────────────────────────────────────
    // Helpers
    // ──────────────────────────────────────────────────────────────────

    private ResponseEntity<ErrorResponse> buildError(HttpStatus status, String message, WebRequest request) {
        var body = new ErrorResponse(status.value(), message, Instant.now().toString(), extractPath(request));
        return new ResponseEntity<>(body, status);
    }

    private String resolveMessage(String code) {
        try {
            return messageSource.getMessage(code, null, LocaleContextHolder.getLocale());
        } catch (Exception e) {
            return code;
        }
    }

    private String extractPath(WebRequest request) {
        String desc = request.getDescription(false);
        return desc.startsWith("uri=") ? desc.substring(4) : desc;
    }

    // ──────────────────────────────────────────────────────────────────
    // Error response records
    // ──────────────────────────────────────────────────────────────────

    public record ErrorResponse(int status, String message, String timestamp, String path) {}

    public record ValidationErrorResponse(
        int status,
        String message,
        String timestamp,
        String path,
        Map<String, String> errors
    ) {}
}
