package com.ec.chat_backend.communication.conversation.presentation;

public class ParticipantDto {
    private String userId;
    private String displayName;
    private String avatarUrl;
    private boolean online;
    private String status;
    private boolean friend;

    public ParticipantDto() {}

    public ParticipantDto(String userId, String displayName, String avatarUrl, boolean online, String status, boolean friend) {
        this.userId = userId;
        this.displayName = displayName;
        this.avatarUrl = avatarUrl;
        this.online = online;
        this.status = status;
        this.friend = friend;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isFriend() { return friend; }
    public void setFriend(boolean friend) { this.friend = friend; }
}
