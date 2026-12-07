package com.ec.chat_backend.communication.presence.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PresenceStatus {
    private String id;
    private String userId;
    private Status status;
    private Instant lastSeenAt;
    private Instant updatedAt;

    public PresenceStatus(String userId) {
        this.id = UUID.randomUUID().toString().replace("-", "");
        this.userId = userId;
        this.status = Status.OFFLINE;
        this.lastSeenAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void goOnline() {
        this.status = Status.ONLINE;
        this.updatedAt = Instant.now();
        this.lastSeenAt = Instant.now();
    }

    public void goOffline() {
        this.status = Status.OFFLINE;
        this.updatedAt = Instant.now();
    }

    public void setAway() {
        this.status = Status.AWAY;
        this.updatedAt = Instant.now();
    }

    public void updateLastSeen() {
        this.lastSeenAt = Instant.now();
        this.updatedAt = Instant.now();
    }
}
