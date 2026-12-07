package com.app.chatapp.relationship.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;

public class RelationshipStatusDto {
    @SerializedName("isFriend")
    public boolean isFriend;
    @SerializedName("requestStatus")
    public String requestStatus;
    @SerializedName("requestId")
    public String requestId;
}
