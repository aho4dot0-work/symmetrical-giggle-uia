package com.ec.chat_backend.social.friend.domain.model;

import java.time.Instant;

public class Friendship {
    private String id;
    private String userAId;
    private String userBId;
    private Instant createdAt;

    public Friendship() {}

    public Friendship(String id, String userAId, String userBId, Instant createdAt) {
        this.id = id;
        this.userAId = userAId;
        this.userBId = userBId;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserAId() { return userAId; }
    public void setUserAId(String userAId) { this.userAId = userAId; }
    public String getUserBId() { return userBId; }
    public void setUserBId(String userBId) { this.userBId = userBId; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
