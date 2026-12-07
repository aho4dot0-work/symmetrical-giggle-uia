package com.app.chatapp.authentication.infrastructure.network.dto;

public class BindLocalRequestDto {
    public String username;
    public String password;

    public BindLocalRequestDto(String username, String password) {
        this.username = username;
        this.password = password;
    }
}
