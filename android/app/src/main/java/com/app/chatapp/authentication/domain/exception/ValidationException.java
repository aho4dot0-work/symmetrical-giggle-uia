package com.app.chatapp.authentication.domain.exception;

import java.util.Map;

public class ValidationException extends ApiException {

    public ValidationException(String message, int statusCode, String errorCode, Map<String, String> details) {
        super(message, statusCode, errorCode, details);
    }
}
