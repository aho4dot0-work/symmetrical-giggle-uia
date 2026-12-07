package com.app.chatapp.relationship.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;
import java.util.Date;

public class UserSearchResultDto {
    @SerializedName("id")
    public String id;
    @SerializedName("primaryEmail")
    public String primaryEmail;
    @SerializedName("displayName")
    public String displayName;
    @SerializedName("username")
    public String username;
    @SerializedName("avatarUrl")
    public String avatarUrl;
    @SerializedName("bio")
    public String bio;
    @SerializedName("professionalStatus")
    public String professionalStatus;
    @SerializedName("status")
    public String status;
    @SerializedName("createdAt")
    public Date createdAt;
    @SerializedName("friend")
    public boolean friend;
    @SerializedName("requestStatus")
    public String requestStatus;
    @SerializedName("requestId")
    public String requestId;
    @SerializedName("mutualFriendsCount")
    public long mutualFriendsCount;
}
