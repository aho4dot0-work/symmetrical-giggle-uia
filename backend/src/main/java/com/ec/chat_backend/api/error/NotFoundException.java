package com.ec.chat_backend.api.error;

import org.springframework.http.HttpStatus;

public class NotFoundException extends ApiException {
    public NotFoundException(String code, String message) {
        super(code, message, HttpStatus.NOT_FOUND);
    }

    public NotFoundException(String code, String message, Throwable cause) {
        super(code, message, HttpStatus.NOT_FOUND, cause);
    }
}
