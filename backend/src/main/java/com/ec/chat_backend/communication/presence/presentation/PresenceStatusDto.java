package com.ec.chat_backend.communication.presence.presentation;

import java.time.Instant;

/**
 * API representation of one account's presence state.
 */
public class PresenceStatusDto {

    /** Identifier of the account whose presence is represented. */
    private String userId;

    /** Presence status name. */
    private String status;

    /** Timestamp of the account's most recently observed activity. */
    private Instant lastSeenAt;

    /**
     * Creates an empty DTO for serialization frameworks.
     */
    public PresenceStatusDto() {
    }

    /**
     * Creates a DTO with the supplied presence values.
     *
     * @param userId account identifier
     * @param status presence status name
     * @param lastSeenAt most recent activity timestamp
     */
    public PresenceStatusDto(String userId, String status, Instant lastSeenAt) {
        this.userId = userId;
        this.status = status;
        this.lastSeenAt = lastSeenAt;
    }

    /**
     * Returns the account identifier.
     *
     * @return account identifier
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Updates the account identifier.
     *
     * @param userId account identifier
     */
    public void setUserId(String userId) {
        this.userId = userId;
    }

    /**
     * Returns the presence status name.
     *
     * @return presence status name
     */
    public String getStatus() {
        return status;
    }

    /**
     * Updates the presence status name.
     *
     * @param status presence status name
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Returns the most recent activity timestamp.
     *
     * @return most recent activity timestamp
     */
    public Instant getLastSeenAt() {
        return lastSeenAt;
    }

    /**
     * Updates the most recent activity timestamp.
     *
     * @param lastSeenAt most recent activity timestamp
     */
    public void setLastSeenAt(Instant lastSeenAt) {
        this.lastSeenAt = lastSeenAt;
    }
}
