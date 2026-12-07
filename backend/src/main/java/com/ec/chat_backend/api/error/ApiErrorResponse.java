package com.ec.chat_backend.api.error;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

@Schema(description = "Standard API error response")
public class ApiErrorResponse {

    @Schema(description = "Timestamp in ISO-8601 format")
    private final String timestamp;

    @Schema(description = "HTTP status code")
    private final int status;

    @Schema(description = "HTTP status reason phrase")
    private final String error;

    @Schema(description = "Machine-readable error code")
    private final String code;

    @Schema(description = "Human-readable error message")
    private final String message;

    @Schema(description = "Request path")
    private final String path;

    @Schema(description = "Optional validation or error details")
    private final Map<String, String> details;

    public ApiErrorResponse(String timestamp, int status, String error, String code, String message, String path, Map<String, String> details) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.code = code;
        this.message = message;
        this.path = path;
        this.details = details;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public Map<String, String> getDetails() {
        return details;
    }
}
