package com.ec.chat_backend.identity.user.domain.exception;

/**
 * Indicates that an outbound account email could not be constructed or delivered.
 */
public class MailDeliveryException extends RuntimeException {
    /**
     * Creates a mail-delivery failure without an underlying cause.
     * @param message client-safe delivery failure description
     */
    public MailDeliveryException(String message) {
        super(message);
    }

    /**
     * Creates a mail-delivery failure and preserves the transport exception.
     * @param message client-safe delivery failure description
     * @param cause underlying mail-provider or message-construction failure
     */
    public MailDeliveryException(String message, Throwable cause) {
        super(message, cause);
    }
}
