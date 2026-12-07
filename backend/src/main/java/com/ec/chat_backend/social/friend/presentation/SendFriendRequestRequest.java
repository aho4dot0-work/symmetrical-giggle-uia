package com.ec.chat_backend.social.friend.presentation;

import jakarta.validation.constraints.NotBlank;

public class SendFriendRequestRequest {
    @NotBlank
    private String receiverId;
    private String message;

    public SendFriendRequestRequest() {}

    public String getReceiverId() { return receiverId; }
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
