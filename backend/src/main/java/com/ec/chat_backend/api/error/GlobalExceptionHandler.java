package com.ec.chat_backend.api.error;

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

/**
 * Translates application, validation, authentication, and unexpected exceptions
 * into the backend's standard JSON error response.
 *
 * <p>Diagnostic details are controlled by {@code api.error.include-details} and
 * should remain disabled in production environments.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Logger for request failures and server-side diagnostics. */
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Whether unexpected-error responses include limited diagnostic details. */
    @Value("${api.error.include-details:false}")
    private boolean includeDetails;

    /**
     * Handles application exceptions that already define an HTTP status and error code.
     * @param ex application exception to serialize
     * @param request HTTP request associated with the exception
     * @return normalized API error response
     */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiErrorResponse> handleApiException(ApiException ex, HttpServletRequest request) {
        return buildResponse(ex.getStatus(), ex.getCode(), ex.getMessage(), request.getRequestURI(), null);
    }

    /**
     * Converts bean-validation field errors into a field-to-message details map.
     * @param ex validation exception raised during request binding
     * @param request HTTP request associated with the invalid payload
     * @return HTTP 400 response containing validation details
     */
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

    /**
     * Converts constraint violations raised during method or parameter validation.
     * @param ex exception containing the violated constraints
     * @param request HTTP request associated with the violation
     * @return HTTP 400 response containing constraint details
     */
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

    /**
     * Handles malformed request bodies and parameters that cannot be converted.
     * @param ex request parsing or parameter conversion failure
     * @param request HTTP request associated with the malformed input
     * @return HTTP 400 response with a stable malformed-request code
     */
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiErrorResponse> handleBadRequest(Exception ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "MALFORMED_REQUEST", "Malformed request payload or invalid parameter.", request.getRequestURI(), null);
    }

    /**
     * Converts Spring Security authentication failures to an unauthorized response.
     * @param ex authentication failure raised by the security layer
     * @param request HTTP request that could not be authenticated
     * @return HTTP 401 response
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthenticationException(AuthenticationException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Authentication failed.", request.getRequestURI(), null);
    }

    /**
     * Converts authorization failures to a forbidden response.
     * @param ex access-denied failure raised by the security layer
     * @param request HTTP request whose operation was denied
     * @return HTTP 403 response
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, "FORBIDDEN", "Access is denied.", request.getRequestURI(), null);
    }

    /**
     * Handles domain authentication failures and records the affected request path.
     * @param ex domain authentication failure
     * @param request HTTP request associated with the failed authentication
     * @return HTTP 401 response
     */
    @ExceptionHandler(com.ec.chat_backend.identity.user.domain.exception.AuthenticationFailedException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthenticationFailed(com.ec.chat_backend.identity.user.domain.exception.AuthenticationFailedException ex, HttpServletRequest request) {
        log.warn("Authentication failed for request {}: {}", request.getRequestURI(), ex.getMessage());
        return buildResponse(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", ex.getMessage(), request.getRequestURI(), null);
    }

    /**
     * Handles attempts to register an account that already exists.
     * @param ex domain exception describing the duplicate account
     * @param request HTTP request associated with the registration attempt
     * @return HTTP 409 response
     */
    @ExceptionHandler(com.ec.chat_backend.identity.user.domain.exception.UserAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> handleUserAlreadyExists(com.ec.chat_backend.identity.user.domain.exception.UserAlreadyExistsException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, "USER_ALREADY_EXISTS", ex.getMessage(), request.getRequestURI(), null);
    }

    /**
     * Handles operations blocked because the account email is not verified.
     * @param ex domain exception describing the verification requirement
     * @param request HTTP request associated with the blocked operation
     * @return HTTP 403 response
     */
    @ExceptionHandler(com.ec.chat_backend.identity.user.domain.exception.UserEmailNotVerifiedException.class)
    public ResponseEntity<ApiErrorResponse> handleUserEmailNotVerified(com.ec.chat_backend.identity.user.domain.exception.UserEmailNotVerifiedException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, "EMAIL_NOT_VERIFIED", ex.getMessage(), request.getRequestURI(), null);
    }

    /**
     * Handles account lifecycle restrictions and includes applicable status metadata.
     * @param ex domain exception containing account status and lifecycle information
     * @param request HTTP request blocked by the account status
     * @return HTTP 403 response with account-status details
     */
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

    /**
     * Converts mail-provider failures to a retryable service-unavailable response.
     * @param ex mail delivery failure
     * @param request HTTP request that initiated the mail operation
     * @return HTTP 503 response without exposing provider internals
     */
    @ExceptionHandler(com.ec.chat_backend.identity.user.domain.exception.MailDeliveryException.class)
    public ResponseEntity<ApiErrorResponse> handleMailDelivery(com.ec.chat_backend.identity.user.domain.exception.MailDeliveryException ex, HttpServletRequest request) {
        log.error("Mail delivery failed: {}", ex.getMessage());
        return buildResponse(HttpStatus.SERVICE_UNAVAILABLE, "MAIL_DELIVERY_FAILED", "Could not send email. Please try again later.", request.getRequestURI(), null);
    }

    /**
     * Maps invalid application arguments to a client error response.
     * @param ex exception describing the invalid argument
     * @param request HTTP request associated with the invalid operation
     * @return HTTP 400 response
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        log.warn("Illegal argument for request {}: {}", request.getRequestURI(), ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, "INVALID_ARGUMENT", ex.getMessage(), request.getRequestURI(), null);
    }

    /**
     * Maps operations rejected by the current application state to a conflict response.
     * @param ex exception describing the invalid state transition
     * @param request HTTP request associated with the operation
     * @return HTTP 409 response
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalState(IllegalStateException ex, HttpServletRequest request) {
        log.warn("Illegal state for request {}: {}", request.getRequestURI(), ex.getMessage());
        return buildResponse(HttpStatus.CONFLICT, "INVALID_STATE", ex.getMessage(), request.getRequestURI(), null);
    }

    /**
     * Handles invalid or expired JWTs without disclosing token-validation internals.
     * @param ex JWT decoding or validation failure
     * @param request HTTP request carrying the token
     * @return HTTP 401 response
     */
    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ApiErrorResponse> handleJwtException(JwtException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "INVALID_TOKEN", "Invalid or expired token.", request.getRequestURI(), null);
    }

    /**
     * Maps persistence constraint violations to stable database or uniqueness errors.
     * @param ex persistence exception raised by the data-access layer
     * @param request HTTP request associated with the failed persistence operation
     * @return HTTP 409 response with a client-safe message
     */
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

    /**
     * Handles multipart requests that exceed the configured upload limit.
     * @param ex multipart size-limit exception
     * @param request HTTP request containing the oversized upload
     * @return HTTP 413 response
     */
    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiErrorResponse> handleMaxUploadSizeExceeded(org.springframework.web.multipart.MaxUploadSizeExceededException ex, HttpServletRequest request) {
        log.warn("Upload size limit exceeded: {}", ex.getMessage());
        return buildResponse(HttpStatus.PAYLOAD_TOO_LARGE, "UPLOAD_SIZE_EXCEEDED", "The uploaded file exceeds the maximum permitted size.", request.getRequestURI(), null);
    }

    /**
     * Provides a final fallback for unexpected exceptions and logs the full failure.
     *
     * <p>The response message remains generic. Additional diagnostics are included
     * only when {@code api.error.include-details} is enabled.
     * @param ex unexpected exception not handled by a more specific handler
     * @param request HTTP request being processed when the failure occurred
     * @return HTTP 500 response with a generic client-facing message
     */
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

    /**
     * Builds the common JSON error envelope used by all exception handlers.
     * @param status HTTP status returned to the client
     * @param code stable application error code
     * @param message client-facing error description
     * @param path request URI associated with the failure
     * @param details optional validation or diagnostic metadata
     * @return response entity containing the normalized error body
     */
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
