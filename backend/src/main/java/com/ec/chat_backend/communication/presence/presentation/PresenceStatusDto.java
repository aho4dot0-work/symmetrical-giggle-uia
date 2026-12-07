package com.ec.chat_backend.communication.presence.presentation;

public class PresenceStatusDto {
    private String userId;
    private String status;
    private java.time.Instant lastSeenAt;

    public PresenceStatusDto() {}

    public PresenceStatusDto(String userId, String status, java.time.Instant lastSeenAt) {
        this.userId = userId;
        this.status = status;
        this.lastSeenAt = lastSeenAt;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public java.time.Instant getLastSeenAt() { return lastSeenAt; }
    public void setLastSeenAt(java.time.Instant lastSeenAt) { this.lastSeenAt = lastSeenAt; }
}
