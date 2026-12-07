package com.ec.chat_backend.social.friend.presentation;

import java.time.Instant;

public class FriendDto {
    private String id;
    private String userAId;
    private String userBId;
    private Instant createdAt;
    private String friendId;
    private String displayName;
    private String email;
    private String avatarUrl;
    private String bio;
    private String professionalStatus;
    private String status;
    private boolean online;

    public FriendDto() {}

    public FriendDto(String id, String userAId, String userBId, Instant createdAt) {
        this.id = id; this.userAId = userAId; this.userBId = userBId; this.createdAt = createdAt;
    }

    public FriendDto(String id, String userAId, String userBId, Instant createdAt, String friendId, String displayName, String email, String avatarUrl, String bio) {
        this(id, userAId, userBId, createdAt, friendId, displayName, email, avatarUrl, bio, null);
    }

    public FriendDto(String id, String userAId, String userBId, Instant createdAt, String friendId, String displayName, String email, String avatarUrl, String bio, String professionalStatus) {
        this(id, userAId, userBId, createdAt, friendId, displayName, email, avatarUrl, bio, professionalStatus, false);
    }

    public FriendDto(String id, String userAId, String userBId, Instant createdAt, String friendId, String displayName, String email, String avatarUrl, String bio, String professionalStatus, boolean online) {
        this(id, userAId, userBId, createdAt, friendId, displayName, email, avatarUrl, bio, professionalStatus, null, online);
    }

    public FriendDto(String id, String userAId, String userBId, Instant createdAt, String friendId, String displayName, String email, String avatarUrl, String bio, String professionalStatus, String status, boolean online) {
        this.id = id; this.userAId = userAId; this.userBId = userBId; this.createdAt = createdAt;
        this.friendId = friendId; this.displayName = displayName; this.email = email; this.avatarUrl = avatarUrl;
        this.bio = bio; this.professionalStatus = professionalStatus; this.status = status; this.online = online;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserAId() { return userAId; }
    public void setUserAId(String userAId) { this.userAId = userAId; }
    public String getUserBId() { return userBId; }
    public void setUserBId(String userBId) { this.userBId = userBId; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public String getFriendId() { return friendId; }
    public void setFriendId(String friendId) { this.friendId = friendId; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getProfessionalStatus() { return professionalStatus; }
    public void setProfessionalStatus(String professionalStatus) { this.professionalStatus = professionalStatus; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }
}
