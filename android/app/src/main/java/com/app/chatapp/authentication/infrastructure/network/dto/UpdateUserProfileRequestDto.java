package com.app.chatapp.authentication.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;

public class UpdateUserProfileRequestDto {
    @SerializedName("displayName")
    public String displayName;
    @SerializedName("username")
    public String username;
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
    @SerializedName("publicProfile")
    public Boolean publicProfile;
}
