package com.ec.chat_backend.communication.messaging.domain.model;

/** Defines the aggregate delivery state of a message. */
public enum MessageStatus {
    /** Message has been accepted by the sending application. */
    SENT,
    /** Message has been delivered to the recipient. */
    DELIVERED,
    /** Message has been read by the recipient. */
    READ
}
