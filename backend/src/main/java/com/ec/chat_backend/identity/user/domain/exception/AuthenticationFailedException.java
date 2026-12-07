package com.ec.chat_backend.identity.user.domain.exception;

/**
 * Indicates that supplied authentication credentials could not be verified.
 */
public class AuthenticationFailedException extends RuntimeException {
    /**
     * Creates an authentication failure with a client-safe message.
     * @param message authentication failure description
     */
    public AuthenticationFailedException(String message) {
        super(message);
    }
}
