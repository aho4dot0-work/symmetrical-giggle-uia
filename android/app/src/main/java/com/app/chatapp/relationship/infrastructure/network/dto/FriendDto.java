package com.app.chatapp.relationship.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;

public class FriendDto {
    @SerializedName("id")
    public String id;
    @SerializedName("friendId")
    public String friendId;
    @SerializedName("displayName")
    public String displayName;
    @SerializedName("professionalStatus")
    public String professionalStatus;
    @SerializedName("status")
    public String status;
    @SerializedName("avatarUrl")
    public String avatarUrl;
    @SerializedName("online")
    public boolean online;
}
