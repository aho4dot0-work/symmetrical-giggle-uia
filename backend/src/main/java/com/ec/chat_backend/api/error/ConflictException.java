package com.ec.chat_backend.api.error;

import org.springframework.http.HttpStatus;

/**
 * Represents a request that conflicts with the current resource or application state.
 *
 * <p>The exception is serialized with HTTP status {@code CONFLICT}.
 */
/**
 * Represents a request that conflicts with the current resource or application state.
 *
 * <p>The exception is serialized with HTTP status {@code CONFLICT}.
 */
public class ConflictException extends ApiException {
    /**
     * Creates the exception with an application error code and message.
     *
     * @param code stable application error code
     * @param message client-safe error message
     */
    /**
     * Creates the exception with an application error code and message.
     * @param code stable application error code
     * @param message client-safe error message
     */
    public ConflictException(String code, String message) {
        super(code, message, HttpStatus.CONFLICT);
    }

    /**
     * Creates the exception and preserves the underlying cause.
     *
     * @param code stable application error code
     * @param message client-safe error message
     * @param cause underlying failure
     */
    /**
     * Creates the exception and preserves the underlying cause.
     * @param code stable application error code
     * @param message client-safe error message
     * @param cause underlying failure
     */
    public ConflictException(String code, String message, Throwable cause) {
        super(code, message, HttpStatus.CONFLICT, cause);
    }
}
