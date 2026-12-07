package com.ec.chat_backend.social.friend.presentation;

import java.time.Instant;

public class MuteRequest {
    private String mutedId;
    private String reason;
    private Instant mutedUntil;

    public MuteRequest() {}

    public MuteRequest(String mutedId, String reason, Instant mutedUntil) {
        this.mutedId = mutedId;
        this.reason = reason;
        this.mutedUntil = mutedUntil;
    }

    public String getMutedId() { return mutedId; }
    public void setMutedId(String mutedId) { this.mutedId = mutedId; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public Instant getMutedUntil() { return mutedUntil; }
    public void setMutedUntil(Instant mutedUntil) { this.mutedUntil = mutedUntil; }
}
