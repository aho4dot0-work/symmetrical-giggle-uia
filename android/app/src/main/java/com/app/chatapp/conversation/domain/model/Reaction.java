package com.app.chatapp.conversation.domain.model;

/**
 * Represents reaction data used by the conversation feature.
 */
public class Reaction {
    /**
     * account identifier.
     */
    private final String userId;
    /**
     * reaction value.
     */
    private final String reaction;
    /**
     * message creation timestamp.
     */
    private final long createdAt;

    /**
     * Creates a reaction model using the supplied values.
     *
     * @param userId participant account identifier
     *
     * @param reaction reaction value
     *
     * @param createdAt creation timestamp
     */
    public Reaction(String userId, String reaction, long createdAt) {
        this.userId = userId;
        this.reaction = reaction;
        this.createdAt = createdAt;
    }

    /**
     * Returns account identifier.
     *
     * @return account identifier.
     */
    public String getUserId() { return userId; }
    /**
     * Returns reaction value.
     *
     * @return reaction value.
     */
    public String getReaction() { return reaction; }
    /**
     * Returns message creation timestamp.
     *
     * @return message creation timestamp.
     */
    public long getCreatedAt() { return createdAt; }
}
