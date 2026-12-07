package com.app.chatapp.relationship.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;

public class SendFriendRequestDto {
    @SerializedName("receiverId")
    public String receiverId;
    @SerializedName("message")
    public String message;

    public SendFriendRequestDto(String receiverId, String message) {
        this.receiverId = receiverId;
        this.message = message;
    }
}
