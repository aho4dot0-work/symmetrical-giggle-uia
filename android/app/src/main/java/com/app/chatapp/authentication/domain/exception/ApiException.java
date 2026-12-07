package com.app.chatapp.authentication.domain.exception;

import java.util.Collections;
import java.util.Map;

public class ApiException extends Exception {
    private final int statusCode;
    private final String errorCode;
    private final Map<String, String> details;

    public ApiException(String message, int statusCode, String errorCode, Map<String, String> details) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
        this.details = details != null ? details : Collections.emptyMap();
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public Map<String, String> getDetails() {
        return details;
    }
}
