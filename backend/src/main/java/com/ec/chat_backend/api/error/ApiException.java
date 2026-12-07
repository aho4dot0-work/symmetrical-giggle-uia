package com.ec.chat_backend.api.error;

import org.springframework.http.HttpStatus;

/**
 * Base exception for application errors that map to a defined HTTP status and error code.
 *
 * <p>Subclasses select the appropriate HTTP status while callers provide a stable
 * error code and a client-safe message.
 */
/**
 * Base exception for application errors that map to a defined HTTP status and error code.
 *
 * <p>Subclasses select the HTTP status while callers provide a stable error code
 * and a client-safe message.
 */
public abstract class ApiException extends RuntimeException {
    /** Stable application error code exposed in the API response. */
    /** Stable application error code exposed in the API response. */
    private final String code;
    /** HTTP status associated with this application error. */
    /** HTTP status associated with this application error. */
    private final HttpStatus status;

    /**
     * Creates an API exception without an underlying cause.
     *
     * @param code stable application error code
     * @param message client-safe error message
     * @param status HTTP status returned for this error
     */
    /**
     * Creates an API exception without an underlying cause.
     *
     * @param code stable application error code
     * @param message client-safe error message
     * @param status HTTP status returned for this error
     */
    protected ApiException(String code, String message, HttpStatus status) {
        super(message);
        this.code = code;
        this.status = status;
    }

    /**
     * Creates an API exception and retains the underlying cause.
     *
     * @param code stable application error code
     * @param message client-safe error message
     * @param status HTTP status returned for this error
     * @param cause underlying failure that triggered this exception
     */
    /**
     * Creates an API exception and retains the underlying cause.
     *
     * @param code stable application error code
     * @param message client-safe error message
     * @param status HTTP status returned for this error
     * @param cause underlying failure that triggered this exception
     */
    protected ApiException(String code, String message, HttpStatus status, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.status = status;
    }

    /** @return stable application error code */
    /** @return stable application error code */
    public String getCode() {
        return code;
    }

    /** @return HTTP status associated with this exception */
    /** @return HTTP status associated with this exception */
    public HttpStatus getStatus() {
        return status;
    }
}
