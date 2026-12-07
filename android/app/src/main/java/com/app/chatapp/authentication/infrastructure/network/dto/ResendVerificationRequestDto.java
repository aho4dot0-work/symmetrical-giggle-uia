package com.app.chatapp.authentication.infrastructure.network.dto;

public class ResendVerificationRequestDto {
    private String email;

    public ResendVerificationRequestDto() {
    }

    public ResendVerificationRequestDto(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
