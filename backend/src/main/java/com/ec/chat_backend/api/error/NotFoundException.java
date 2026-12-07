package com.ec.chat_backend.api.error;

import org.springframework.http.HttpStatus;

/**
 * Represents a resource lookup that did not find an available resource.
 *
 * <p>The exception is serialized with HTTP status {@code NOT_FOUND}.
 */
public class NotFoundException extends ApiException {
    /**
     * Creates the exception with an application error code and message.
     * @param code stable application error code
     * @param message client-safe error message
     */
    public NotFoundException(String code, String message) {
        super(code, message, HttpStatus.NOT_FOUND);
    }

    /**
     * Creates the exception and preserves the underlying cause.
     * @param code stable application error code
     * @param message client-safe error message
     * @param cause underlying failure
     */
    public NotFoundException(String code, String message, Throwable cause) {
        super(code, message, HttpStatus.NOT_FOUND, cause);
    }
}
