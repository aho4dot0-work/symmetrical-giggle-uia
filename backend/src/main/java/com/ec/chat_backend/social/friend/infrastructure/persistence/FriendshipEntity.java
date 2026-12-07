package com.ec.chat_backend.social.friend.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "friendships")
public class FriendshipEntity {

    @Id
    private String id;

    @Column(name = "user_a_id", nullable = false)
    private String userAId;

    @Column(name = "user_b_id", nullable = false)
    private String userBId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserAId() { return userAId; }
    public void setUserAId(String userAId) { this.userAId = userAId; }
    public String getUserBId() { return userBId; }
    public void setUserBId(String userBId) { this.userBId = userBId; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
