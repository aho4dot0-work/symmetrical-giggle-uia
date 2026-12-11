package com.app.chatapp.relationship.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;

/** Request body for creating a directional mute relationship. */
public class MuteUserRequestDto {
    @SerializedName("mutedId")
    public final String mutedId;

    @SerializedName("reason")
    public final String reason;

    @SerializedName("mutedUntil")
    public final String mutedUntil;

    public MuteUserRequestDto(String mutedId, String reason, String mutedUntil) {
        this.mutedId = mutedId;
        this.reason = reason;
        this.mutedUntil = mutedUntil;
    }
}
