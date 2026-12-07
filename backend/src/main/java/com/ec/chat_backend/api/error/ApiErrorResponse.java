package com.ec.chat_backend.api.error;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

/**
 * Immutable response body used to communicate a normalized API error to clients.
 *
 * <p>The response carries an HTTP status, stable machine-readable code, request
 * path, and optional field-level details.
 */
@Schema(description = "Standard API error response")
/**
 * Immutable response body used to communicate a normalized API error to clients.
 *
 * <p>The response carries an HTTP status, stable machine-readable code, request
 * path, and optional field-level details.
 */
public class ApiErrorResponse {

    @Schema(description = "Timestamp in ISO-8601 format")
    /** ISO-8601 timestamp indicating when the error response was created. */
    /** ISO-8601 timestamp indicating when the error response was created. */
    private final String timestamp;

    @Schema(description = "HTTP status code")
    /** Numeric HTTP status code returned to the client. */
    /** Numeric HTTP status code returned to the client. */
    private final int status;

    @Schema(description = "HTTP status reason phrase")
    /** HTTP status reason phrase. */
    /** HTTP status reason phrase. */
    private final String error;

    @Schema(description = "Machine-readable error code")
    /** Stable application error code suitable for client-side handling. */
    /** Stable application error code suitable for client-side handling. */
    private final String code;

    @Schema(description = "Human-readable error message")
    /** Human-readable description of the error. */
    /** Human-readable description of the error. */
    private final String message;

    @Schema(description = "Request path")
    /** Request URI associated with the error. */
    /** Request URI associated with the error. */
    private final String path;

    @Schema(description = "Optional validation or error details")
    /** Optional field-level validation or diagnostic details. */
    /** Optional field-level validation or diagnostic details. */
    private final Map<String, String> details;

    /**
     * Creates an API error response with the supplied status and diagnostic information.
     *
     * @param timestamp ISO-8601 response creation timestamp
     * @param status numeric HTTP status code
     * @param error HTTP status reason phrase
     * @param code stable application error code
     * @param message human-readable error description
     * @param path request URI associated with the error
     * @param details optional validation or diagnostic details
     */
    /**
     * Creates an API error response with the supplied status and diagnostic information.
     *
     * @param timestamp ISO-8601 response creation timestamp
     * @param status numeric HTTP status code
     * @param error HTTP status reason phrase
     * @param code stable application error code
     * @param message human-readable error description
     * @param path request URI associated with the error
     * @param details optional validation or diagnostic details
     */
    public ApiErrorResponse(String timestamp, int status, String error, String code, String message, String path, Map<String, String> details) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.code = code;
        this.message = message;
        this.path = path;
        this.details = details;
    }

    /** @return the response creation timestamp */
    /** @return the response creation timestamp */
    public String getTimestamp() {
        return timestamp;
    }

    /** @return the numeric HTTP status code */
    /** @return the numeric HTTP status code */
    public int getStatus() {
        return status;
    }

    /** @return the HTTP status reason phrase */
    /** @return the HTTP status reason phrase */
    public String getError() {
        return error;
    }

    /** @return the stable application error code */
    /** @return the stable application error code */
    public String getCode() {
        return code;
    }

    /** @return the human-readable error description */
    /** @return the human-readable error description */
    public String getMessage() {
        return message;
    }

    /** @return the request URI associated with the error */
    /** @return the request URI associated with the error */
    public String getPath() {
        return path;
    }

    /** @return optional field-level validation or diagnostic details */
    /** @return optional field-level validation or diagnostic details */
    public Map<String, String> getDetails() {
        return details;
    }
}
