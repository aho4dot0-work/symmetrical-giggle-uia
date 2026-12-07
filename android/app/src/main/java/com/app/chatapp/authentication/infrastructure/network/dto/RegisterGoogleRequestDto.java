package com.app.chatapp.authentication.infrastructure.network.dto;

public class RegisterGoogleRequestDto {
    private String firebaseIdToken;
    private String displayName;
    private String username;
    private String deviceId;
    private String deviceInfo;
    private String ip;

    public RegisterGoogleRequestDto(String firebaseIdToken, String displayName, String username, String deviceId, String deviceInfo, String ip) {
        this.firebaseIdToken = firebaseIdToken;
        this.displayName = displayName;
        this.username = username;
        this.deviceId = deviceId;
        this.deviceInfo = deviceInfo;
        this.ip = ip;
    }
}
