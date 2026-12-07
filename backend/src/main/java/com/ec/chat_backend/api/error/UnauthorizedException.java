package com.ec.chat_backend.api.error;

import org.springframework.http.HttpStatus;

/**
 * Represents a request that lacks valid authentication credentials.
 *
 * <p>The exception is serialized with HTTP status {@code UNAUTHORIZED}.
 */
public class UnauthorizedException extends ApiException {
    /**
     * Creates the exception with an application error code and message.
     * @param code stable application error code
     * @param message client-safe error message
     */
    public UnauthorizedException(String code, String message) {
        super(code, message, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Creates the exception and preserves the underlying cause.
     * @param code stable application error code
     * @param message client-safe error message
     * @param cause underlying failure
     */
    public UnauthorizedException(String code, String message, Throwable cause) {
        super(code, message, HttpStatus.UNAUTHORIZED, cause);
    }
}
