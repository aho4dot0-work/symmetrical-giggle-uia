package com.app.chatapp.authentication.infrastructure.network.dto;

import com.google.gson.annotations.SerializedName;

public class VerifyResetOtpRequestDto {
    @SerializedName("requestId")
    private String requestId;

    @SerializedName("otp")
    private String otp;

    public VerifyResetOtpRequestDto(String requestId, String otp) {
        this.requestId = requestId;
        this.otp = otp;
    }
}
