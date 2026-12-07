package com.ec.chat_backend.api.error;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Value("${api.error.include-details:false}")
    private boolean includeDetails;

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiErrorResponse> handleApiException(ApiException ex, HttpServletRequest request) {
        return buildResponse(ex.getStatus(), ex.getCode(), ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> details = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        error -> error.getField(),
                        error -> error.getDefaultMessage() != null ? error.getDefaultMessage() : "Invalid value",
                        (existing, replacement) -> existing
                ));
        return buildResponse(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Validation failed.", request.getRequestURI(), details);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        Map<String, String> details = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        violation -> violation.getMessage(),
                        (existing, replacement) -> existing
                ));

        return buildResponse(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Validation failed.", request.getRequestURI(), details);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiErrorResponse> handleBadRequest(Exception ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "MALFORMED_REQUEST", "Malformed request payload or invalid parameter.", request.getRequestURI(), null);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthenticationException(AuthenticationException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Authentication failed.", request.getRequestURI(), null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, "FORBIDDEN", "Access is denied.", request.getRequestURI(), null);
    }

    @ExceptionHandler(com.ec.chat_backend.identity.user.domain.exception.AuthenticationFailedException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthenticationFailed(com.ec.chat_backend.identity.user.domain.exception.AuthenticationFailedException ex, HttpServletRequest request) {
        log.warn("Authentication failed for request {}: {}", request.getRequestURI(), ex.getMessage());
        return buildResponse(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(com.ec.chat_backend.identity.user.domain.exception.UserAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> handleUserAlreadyExists(com.ec.chat_backend.identity.user.domain.exception.UserAlreadyExistsException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, "USER_ALREADY_EXISTS", ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(com.ec.chat_backend.identity.user.domain.exception.UserEmailNotVerifiedException.class)
    public ResponseEntity<ApiErrorResponse> handleUserEmailNotVerified(com.ec.chat_backend.identity.user.domain.exception.UserEmailNotVerifiedException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, "EMAIL_NOT_VERIFIED", ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(com.ec.chat_backend.identity.user.domain.exception.AccountStatusException.class)
    public ResponseEntity<ApiErrorResponse> handleAccountStatus(com.ec.chat_backend.identity.user.domain.exception.AccountStatusException ex, HttpServletRequest request) {
        log.warn("Account status restriction for request {}: {}", request.getRequestURI(), ex.getMessage());
        java.util.Map<String, String> details = new java.util.HashMap<>();
        details.put("status", ex.getStatus().name());
        details.put("email", ex.getEmail() != null ? ex.getEmail() : "");
        if (ex.getScheduledDeletionAt() != null) {
            details.put("scheduledDeletionAt", ex.getScheduledDeletionAt().toString());
        }
        return buildResponse(HttpStatus.FORBIDDEN, "ACCOUNT_STATUS_RESTRICTION", ex.getMessage(), request.getRequestURI(), details);
    }

    @ExceptionHandler(com.ec.chat_backend.identity.user.domain.exception.MailDeliveryException.class)
    public ResponseEntity<ApiErrorResponse> handleMailDelivery(com.ec.chat_backend.identity.user.domain.exception.MailDeliveryException ex, HttpServletRequest request) {
        log.error("Mail delivery failed: {}", ex.getMessage());
        return buildResponse(HttpStatus.SERVICE_UNAVAILABLE, "MAIL_DELIVERY_FAILED", "Could not send email. Please try again later.", request.getRequestURI(), null);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        log.warn("Illegal argument for request {}: {}", request.getRequestURI(), ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, "INVALID_ARGUMENT", ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalState(IllegalStateException ex, HttpServletRequest request) {
        log.warn("Illegal state for request {}: {}", request.getRequestURI(), ex.getMessage());
        return buildResponse(HttpStatus.CONFLICT, "INVALID_STATE", ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ApiErrorResponse> handleJwtException(JwtException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "INVALID_TOKEN", "Invalid or expired token.", request.getRequestURI(), null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleDatabaseException(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Database exception: {}", ex.getMessage());
        String message = "A database error occurred.";
        String code = "DATABASE_ERROR";
        
        String msg = ex.getMessage();
        if (msg != null) {
            if (msg.contains("UK_user_accounts_username") || msg.contains("user_accounts.username")) {
                message = "This username is already taken. Please choose another one.";
                code = "USERNAME_ALREADY_EXISTS";
            } else if (msg.contains("UK_user_accounts_primary_email") || msg.contains("user_accounts.primary_email")) {
                message = "This email address is already in use.";
                code = "EMAIL_ALREADY_EXISTS";
            }
        }
        
        return buildResponse(HttpStatus.CONFLICT, code, message, request.getRequestURI(), null);
    }

    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiErrorResponse> handleMaxUploadSizeExceeded(org.springframework.web.multipart.MaxUploadSizeExceededException ex, HttpServletRequest request) {
        log.warn("Upload size limit exceeded: {}", ex.getMessage());
        return buildResponse(HttpStatus.PAYLOAD_TOO_LARGE, "UPLOAD_SIZE_EXCEEDED", "The uploaded file exceeds the maximum permitted size.", request.getRequestURI(), null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error handling request {}", request.getRequestURI(), ex);
        Map<String, String> details = Map.of(
                "exception", ex.getClass().getName(),
                "message", ex.getMessage() == null ? "" : ex.getMessage()
        );
        if (includeDetails && ex.getStackTrace() != null) {
            details = new java.util.HashMap<>(details);
            details.put("stackTrace", java.util.Arrays.stream(ex.getStackTrace())
                    .map(StackTraceElement::toString)
                    .limit(10)
                    .collect(Collectors.joining(" | "))
            );
        }
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", "An unexpected error occurred.", request.getRequestURI(), details);
    }

    private ResponseEntity<ApiErrorResponse> buildResponse(HttpStatus status, String code, String message, String path, Map<String, String> details) {
        ApiErrorResponse body = new ApiErrorResponse(
                Instant.now().toString(),
                status.value(),
                status.name(),
                code,
                message,
                path,
                details
        );
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }
}
