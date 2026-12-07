package com.app.chatapp.authentication.infrastructure.network.dto;

public class GoogleSignInRequestDto {
    private final String firebaseIdToken;
    private final String deviceId;
    private final String deviceInfo;
    private final String ip;

    public GoogleSignInRequestDto(String firebaseIdToken, String deviceId, String deviceInfo, String ip) {
        this.firebaseIdToken = firebaseIdToken;
        this.deviceId = deviceId;
        this.deviceInfo = deviceInfo;
        this.ip = ip;
    }

    public String getFirebaseIdToken() { return firebaseIdToken; }
    public String getDeviceId() { return deviceId; }
    public String getDeviceInfo() { return deviceInfo; }
    public String getIp() { return ip; }
}
