package com.app.chatapp.authentication.domain.exception;

import java.util.Collections;
import java.util.Map;

public class AuthenticationException extends ApiException {
    public AuthenticationException(String message, int statusCode, String errorCode) {
        super(message, statusCode, errorCode, Collections.emptyMap());
    }

    public AuthenticationException(String message, int statusCode, String errorCode, Map<String, String> details) {
        super(message, statusCode, errorCode, details);
    }
}
