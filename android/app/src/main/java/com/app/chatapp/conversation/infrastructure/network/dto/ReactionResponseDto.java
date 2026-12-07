package com.app.chatapp.conversation.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;

public class ReactionResponseDto {
    @SerializedName("userId")
    private String userId;
    @SerializedName("reaction")
    private String reaction;
    @SerializedName("createdAt")
    private String createdAt;

    public String getUserId() { return userId; }
    public String getReaction() { return reaction; }
    public String getCreatedAt() { return createdAt; }
}
