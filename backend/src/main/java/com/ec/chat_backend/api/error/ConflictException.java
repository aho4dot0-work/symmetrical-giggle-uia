package com.ec.chat_backend.api.error;

import org.springframework.http.HttpStatus;

public class ConflictException extends ApiException {
    public ConflictException(String code, String message) {
        super(code, message, HttpStatus.CONFLICT);
    }

    public ConflictException(String code, String message, Throwable cause) {
        super(code, message, HttpStatus.CONFLICT, cause);
    }
}
