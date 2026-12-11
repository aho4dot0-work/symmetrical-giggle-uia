package com.app.chatapp.relationship.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;

/** API response containing friendship and directional moderation state. */
public class RelationshipStatusDto {
    @SerializedName("isFriend")
    public boolean isFriend;

    @SerializedName("requestStatus")
    public String requestStatus;

    @SerializedName("requestId")
    public String requestId;

    @SerializedName("blockedByCurrentUser")
    public boolean blockedByCurrentUser;

    @SerializedName("blockedByOtherUser")
    public boolean blockedByOtherUser;

    @SerializedName("mutedByCurrentUser")
    public boolean mutedByCurrentUser;

    @SerializedName("mutedUntil")
    public String mutedUntil;
}
