package com.app.chatapp.authentication.infrastructure.network.dto;

public class RegisterResponseDto {
    private String userAccountId;
    private String primaryEmail;

    public RegisterResponseDto() {
    }

    public String getUserAccountId() {
        return userAccountId;
    }

    public String getPrimaryEmail() {
        return primaryEmail;
    }
}
