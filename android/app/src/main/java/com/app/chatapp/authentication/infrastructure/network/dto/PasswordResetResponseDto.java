package com.app.chatapp.authentication.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;

public class PasswordResetResponseDto {
    @SerializedName("requestId")
    private String requestId;

    public String getRequestId() { return requestId; }
}
