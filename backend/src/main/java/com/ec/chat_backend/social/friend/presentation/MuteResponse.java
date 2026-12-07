package com.ec.chat_backend.social.friend.presentation;

import java.time.Instant;

public class MuteResponse {
    private String id;
    private String muterId;
    private String mutedId;
    private String reason;
    private Instant mutedUntil;
    private Instant createdAt;

    public MuteResponse() {}

    public MuteResponse(String id, String muterId, String mutedId, String reason, Instant mutedUntil, Instant createdAt) {
        this.id = id;
        this.muterId = muterId;
        this.mutedId = mutedId;
        this.reason = reason;
        this.mutedUntil = mutedUntil;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getMuterId() { return muterId; }
    public void setMuterId(String muterId) { this.muterId = muterId; }

    public String getMutedId() { return mutedId; }
    public void setMutedId(String mutedId) { this.mutedId = mutedId; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public Instant getMutedUntil() { return mutedUntil; }
    public void setMutedUntil(Instant mutedUntil) { this.mutedUntil = mutedUntil; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
