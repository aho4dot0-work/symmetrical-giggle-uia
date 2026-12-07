package com.ec.chat_backend.communication.presence.domain.model;

/** Defines the presence states supported by the application. */
public enum Status {
    /** Account is currently reported as online. */
    ONLINE,
    /** Account is currently reported as offline. */
    OFFLINE,
    /** Account is active but has been marked as away. */
    AWAY
}
