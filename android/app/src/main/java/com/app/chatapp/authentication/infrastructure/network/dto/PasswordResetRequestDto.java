package com.app.chatapp.authentication.infrastructure.network.dto;

public class PasswordResetRequestDto {
    private String email;

    public PasswordResetRequestDto() {
    }

    public PasswordResetRequestDto(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
