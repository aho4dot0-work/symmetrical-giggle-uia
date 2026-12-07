package com.app.chatapp.authentication.infrastructure.network.dto;

public class LinkProviderRequestDto {
    private String firebaseIdToken;

    public LinkProviderRequestDto(String firebaseIdToken) {
        this.firebaseIdToken = firebaseIdToken;
    }
}
