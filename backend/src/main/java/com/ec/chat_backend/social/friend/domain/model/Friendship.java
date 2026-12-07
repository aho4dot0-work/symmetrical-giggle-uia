package com.ec.chat_backend.social.friend.domain.model;

import java.time.Instant;

/**
 * Domain value describing an established, undirected connection between two accounts.
 * Repository implementations normalize participant ordering when persisting the pair.
 */
public class Friendship {
    /** Stable identifier of the friendship. */
    private String id;
    /** Identifier of the first account in the normalized participant pair. */
    private String userAId;
    /** Identifier of the second account in the normalized participant pair. */
    private String userBId;
    /** Instant at which the friendship was established. */
    private Instant createdAt;

    /** Creates an empty instance for persistence mapping and serialization frameworks. */
    public Friendship() {}

    /**
     * Creates a friendship with its identifier, normalized participant pair, and creation instant.
     * @param id friendship identifier
     * @param userAId first participant identifier
     * @param userBId second participant identifier
     * @param createdAt instant the connection was established
     */
    public Friendship(String id, String userAId, String userBId, Instant createdAt) {
        this.id = id;
        this.userAId = userAId;
        this.userBId = userBId;
        this.createdAt = createdAt;
    }

/** @return the friendship identifier */
    public String getId() { return id; }
/** @param id friendship identifier to assign */
    public void setId(String id) { this.id = id; }
/** @return first participant identifier */
    public String getUserAId() { return userAId; }
/** @param userAId first participant identifier to assign */
    public void setUserAId(String userAId) { this.userAId = userAId; }
/** @return second participant identifier */
    public String getUserBId() { return userBId; }
/** @param userBId second participant identifier to assign */
    public void setUserBId(String userBId) { this.userBId = userBId; }
/** @return friendship creation instant */
    public Instant getCreatedAt() { return createdAt; }
/** @param createdAt friendship creation instant to assign */
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
