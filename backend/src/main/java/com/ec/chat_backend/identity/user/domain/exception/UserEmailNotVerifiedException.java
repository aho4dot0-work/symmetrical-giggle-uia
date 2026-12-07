package com.ec.chat_backend.identity.user.domain.exception;

/**
 * Indicates that an operation requires the account email to be verified first.
 */
public class UserEmailNotVerifiedException extends RuntimeException {
    /**
     * Creates an email-verification requirement exception.
     * @param message client-safe explanation of the verification requirement
     */
    public UserEmailNotVerifiedException(String message) {
        super(message);
    }
}
