package com.ec.chat_backend.api.error;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends ApiException {
    public ForbiddenException(String code, String message) {
        super(code, message, HttpStatus.FORBIDDEN);
    }

    public ForbiddenException(String code, String message, Throwable cause) {
        super(code, message, HttpStatus.FORBIDDEN, cause);
    }
}
