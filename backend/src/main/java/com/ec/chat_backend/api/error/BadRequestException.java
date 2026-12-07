package com.ec.chat_backend.api.error;

import org.springframework.http.HttpStatus;

/**
 * Represents a client request that is syntactically valid but fails application validation.
 *
 * <p>The exception is serialized with HTTP status {@code BAD_REQUEST}.
 */
/**
 * Represents a client request that fails request or application validation.
 *
 * <p>The exception is serialized with HTTP status {@code BAD_REQUEST}.
 */
public class BadRequestException extends ApiException {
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
    public BadRequestException(String code, String message) {
        super(code, message, HttpStatus.BAD_REQUEST);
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
    public BadRequestException(String code, String message, Throwable cause) {
        super(code, message, HttpStatus.BAD_REQUEST, cause);
    }
}
