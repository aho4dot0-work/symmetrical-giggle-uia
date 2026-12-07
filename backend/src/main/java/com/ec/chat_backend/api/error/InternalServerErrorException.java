package com.ec.chat_backend.api.error;

import org.springframework.http.HttpStatus;

public class InternalServerErrorException extends ApiException {
    public InternalServerErrorException(String code, String message) {
        super(code, message, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public InternalServerErrorException(String code, String message, Throwable cause) {
        super(code, message, HttpStatus.INTERNAL_SERVER_ERROR, cause);
    }
}
