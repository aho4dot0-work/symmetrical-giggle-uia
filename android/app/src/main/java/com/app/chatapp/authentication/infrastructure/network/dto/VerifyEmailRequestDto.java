package com.app.chatapp.authentication.infrastructure.network.dto;

public class VerifyEmailRequestDto {
    private String verificationToken;

    public VerifyEmailRequestDto() {
    }

    public VerifyEmailRequestDto(String verificationToken) {
        this.verificationToken = verificationToken;
    }

    public String getVerificationToken() {
        return verificationToken;
    }
}
