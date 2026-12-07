package com.app.chatapp.conversation.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;

public class ParticipantResponseDto {
    @SerializedName("userId")
    private String userId;
    @SerializedName("displayName")
    private String displayName;
    @SerializedName("avatarUrl")
    private String avatarUrl;
    @SerializedName("online")
    private boolean online;
    @SerializedName("status")
    private String status;
    @SerializedName("friend")
    private boolean friend;

    public String getUserId() { return userId; }
    public String getDisplayName() { return displayName; }
    public String getAvatarUrl() { return avatarUrl; }
    public boolean isOnline() { return online; }
    public String getStatus() { return status; }
    public boolean isFriend() { return friend; }
}
