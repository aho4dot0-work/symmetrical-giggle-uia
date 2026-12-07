package com.app.chatapp.authentication.domain.exception;

public class NetworkException extends Exception {
    public NetworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
