package com.ec.chat_backend.identity.user.domain.exception;

/**
 * Indicates that registration conflicts with an existing account identity.
 */
public class UserAlreadyExistsException extends RuntimeException {
    /**
     * Creates a duplicate-account exception.
     * @param message client-safe conflict description
     */
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
