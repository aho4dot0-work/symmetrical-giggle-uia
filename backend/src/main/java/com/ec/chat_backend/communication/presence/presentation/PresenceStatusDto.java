package com.ec.chat_backend.communication.presence.presentation;

/**
 * API representation of one account's presence state.
 */
public class PresenceStatusDto {
    /** Identifier of the account whose presence is represented. */
    private String userId;
    /** Presence status name. */
    private String status;
    /** Timestamp of the account's most recently observed activity. */
    private java.time.Instant lastSeenAt;

    /** Creates an empty DTO for serialization frameworks. */
    public PresenceStatusDto() {}

    /**
     * Creates a DTO with the supplied presence values.
     * @param userId account identifier
     * @param status presence status name
     * @param lastSeenAt most recent activity timestamp
     */
    public PresenceStatusDto(String userId, String status, java.time.Instant lastSeenAt) {
        this.userId = userId;
        this.status = status;
        this.lastSeenAt = lastSeenAt;
    }

    /** @return account identifier */
    public String getUserId() { return userId; }
    /** @param userId account identifier */
    public void setUserId(String userId) { this.userId = userId; }

    /** @return presence status name */
    public String getStatus() { return status; }
    /** @param status presence status name */
    public void setStatus(String status) { this.status = status; }

    /** @return most recent activity timestamp */
    public java.time.Instant getLastSeenAt() { return lastSeenAt; }
    /** @param lastSeenAt most recent activity timestamp */
    public void setLastSeenAt(java.time.Instant lastSeenAt) { this.lastSeenAt = lastSeenAt; }
}
