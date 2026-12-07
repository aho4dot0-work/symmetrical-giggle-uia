package com.ec.chat_backend.social.friend.presentation;

import java.time.Instant;

public class UserSearchResultDto {
    private String id;
    private String primaryEmail;
    private String displayName;
    private String username;
    private String avatarUrl;
    private String bio;
    private String professionalStatus;
    private String status;
    private Instant createdAt;
    private boolean friend;
    private String requestStatus; // null, PENDING, ACCEPTED, REJECTED
    private String requestId;
    private long mutualFriendsCount;

    public UserSearchResultDto() {}

    public UserSearchResultDto(String id, String primaryEmail, String displayName, String username, String avatarUrl, String bio, String professionalStatus, String status, Instant createdAt, boolean friend, String requestStatus, String requestId, long mutualFriendsCount) {
        this.id = id;
        this.primaryEmail = primaryEmail;
        this.displayName = displayName;
        this.username = username;
        this.avatarUrl = avatarUrl;
        this.bio = bio;
        this.professionalStatus = professionalStatus;
        this.status = status;
        this.createdAt = createdAt;
        this.friend = friend;
        this.requestStatus = requestStatus;
        this.requestId = requestId;
        this.mutualFriendsCount = mutualFriendsCount;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPrimaryEmail() { return primaryEmail; }
    public void setPrimaryEmail(String primaryEmail) { this.primaryEmail = primaryEmail; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getProfessionalStatus() { return professionalStatus; }
    public void setProfessionalStatus(String professionalStatus) { this.professionalStatus = professionalStatus; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public boolean isFriend() { return friend; }
    public void setFriend(boolean friend) { this.friend = friend; }

    public String getRequestStatus() { return requestStatus; }
    public void setRequestStatus(String requestStatus) { this.requestStatus = requestStatus; }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public long getMutualFriendsCount() { return mutualFriendsCount; }
    public void setMutualFriendsCount(long mutualFriendsCount) { this.mutualFriendsCount = mutualFriendsCount; }
}
