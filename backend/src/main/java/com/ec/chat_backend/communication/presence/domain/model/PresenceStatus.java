package com.ec.chat_backend.communication.presence.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

/**
 * Domain model for an account's current online, offline, or away presence state.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PresenceStatus {
    /** Unique identifier of the presence record. */
    private String id;
    /** Identifier of the account whose presence is tracked. */
    private String userId;
    /** Current presence state. */
    private Status status;
    /** Most recent time the account was observed or reported active. */
    private Instant lastSeenAt;
    /** Time at which the presence state was last changed. */
    private Instant updatedAt;

    /**
     * Creates an initial offline presence record for the specified account.
     * @param userId account identifier
     */
    public PresenceStatus(String userId) {
        this.id = UUID.randomUUID().toString().replace("-", "");
        this.userId = userId;
        this.status = Status.OFFLINE;
        this.lastSeenAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    /** Sets the presence to online and refreshes both activity timestamps. */
    public void goOnline() {
        this.status = Status.ONLINE;
        this.updatedAt = Instant.now();
        this.lastSeenAt = Instant.now();
    }

    /** Sets the presence to offline and updates the state-change timestamp. */
    public void goOffline() {
        this.status = Status.OFFLINE;
        this.updatedAt = Instant.now();
    }

    /** Sets the presence to away and updates the state-change timestamp. */
    public void setAway() {
        this.status = Status.AWAY;
        this.updatedAt = Instant.now();
    }

    /** Refreshes the last-seen and state-update timestamps without changing status. */
    public void updateLastSeen() {
        this.lastSeenAt = Instant.now();
        this.updatedAt = Instant.now();
    }
}
