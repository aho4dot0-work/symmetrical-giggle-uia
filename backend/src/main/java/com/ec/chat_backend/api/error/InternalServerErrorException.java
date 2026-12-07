package com.ec.chat_backend.api.error;

import org.springframework.http.HttpStatus;

/**
 * Represents a server-side application failure with an explicit API error code.
 *
 * <p>The exception is serialized with HTTP status {@code INTERNAL_SERVER_ERROR}.
 */
public class InternalServerErrorException extends ApiException {
    /**
     * Creates the exception with an application error code and message.
     * @param code stable application error code
     * @param message client-safe error message
     */
    public InternalServerErrorException(String code, String message) {
        super(code, message, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Creates the exception and preserves the underlying cause.
     * @param code stable application error code
     * @param message client-safe error message
     * @param cause underlying failure
     */
    public InternalServerErrorException(String code, String message, Throwable cause) {
        super(code, message, HttpStatus.INTERNAL_SERVER_ERROR, cause);
    }
}
