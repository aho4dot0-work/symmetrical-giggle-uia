package com.app.chatapp.conversation.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;

public class EditMessageRequestDto {
    @SerializedName("content")
    private final String content;

    public EditMessageRequestDto(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }
}
