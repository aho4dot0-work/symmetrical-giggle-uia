package com.app.chatapp.authentication.infrastructure.network.dto;

public class RegisterRequestDto {
    private String email;
    private String password;
    private String displayName;

    public RegisterRequestDto() {
    }

    public RegisterRequestDto(String email, String password, String displayName) {
        this.email = email;
        this.password = password;
        this.displayName = displayName;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getDisplayName() {
        return displayName;
    }
}
