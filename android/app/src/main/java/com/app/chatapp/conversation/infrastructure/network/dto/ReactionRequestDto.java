package com.app.chatapp.conversation.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;

public class ReactionRequestDto {
    @SerializedName("reaction")
    private String reaction;

    public ReactionRequestDto(String reaction) {
        this.reaction = reaction;
    }

    public String getReaction() { return reaction; }
}
