package com.app.chatapp.conversation.domain.model;

public class Reaction {
    private final String userId;
    private final String reaction;
    private final long createdAt;

    public Reaction(String userId, String reaction, long createdAt) {
        this.userId = userId;
        this.reaction = reaction;
        this.createdAt = createdAt;
    }

    public String getUserId() { return userId; }
    public String getReaction() { return reaction; }
    public long getCreatedAt() { return createdAt; }
}
