package com.app.chatapp.relationship.domain.model;

import java.io.Serializable;

public class UserSearchResult implements Serializable {
    private final String userId;
    private final String displayName;
    private final String username;
    private final String avatarUrl;
    private final String professionalStatus;
    private final long mutualFriendsCount;
    private final boolean isFriend;
    private final String requestStatus;
    private final String requestId;

    public UserSearchResult(String userId, String displayName, String username, String avatarUrl, String professionalStatus, long mutualFriendsCount, boolean isFriend, String requestStatus, String requestId) {
        this.userId = userId;
        this.displayName = displayName;
        this.username = username;
        this.avatarUrl = avatarUrl;
        this.professionalStatus = professionalStatus;
        this.mutualFriendsCount = mutualFriendsCount;
        this.isFriend = isFriend;
        this.requestStatus = requestStatus;
        this.requestId = requestId;
    }

    public String getUserId() { return userId; }
    public String getDisplayName() { return displayName; }
    public String getUsername() { return username; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getProfessionalStatus() { return professionalStatus; }
    public long getMutualFriendsCount() { return mutualFriendsCount; }
    public boolean isFriend() { return isFriend; }
    public String getRequestStatus() { return requestStatus; }
    public String getRequestId() { return requestId; }
}
