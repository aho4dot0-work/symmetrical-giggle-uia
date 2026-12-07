package com.app.chatapp.authentication.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;

public class UserProfileDto {
    @SerializedName("userId")
    public String userId;
    @SerializedName("email")
    public String email;
    @SerializedName("vdspaceEmail")
    public String vdspaceEmail;
    @SerializedName("googleEmail")
    public String googleEmail;
    @SerializedName("username")
    public String username;
    @SerializedName("displayName")
    public String displayName;
    @SerializedName("professionalStatus")
    public String professionalStatus;
    @SerializedName("bio")
    public String bio;
    @SerializedName("phoneNumber")
    public String phoneNumber;
    @SerializedName("location")
    public String location;
    @SerializedName("avatarUrl")
    public String avatarUrl;
    @SerializedName("emailVerified")
    public boolean emailVerified;
    @SerializedName("publicProfile")
    public boolean publicProfile;
    @SerializedName("projectsCount")
    public int projectsCount;
    @SerializedName("connectionsCount")
    public int connectionsCount;
    @SerializedName("status")
    public String status;
    @SerializedName("scheduledDeletionAt")
    public String scheduledDeletionAt;
    @SerializedName("createdAt")
    public String createdAt;
}
