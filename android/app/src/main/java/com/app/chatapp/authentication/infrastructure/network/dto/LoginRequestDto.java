package com.app.chatapp.authentication.infrastructure.network.dto;

public class LoginRequestDto {
    private String email;
    private String password;
    private String deviceId;
    private String deviceInfo;
    private String ip;

    public LoginRequestDto() {
    }

    public LoginRequestDto(String email, String password, String deviceId, String deviceInfo, String ip) {
        this.email = email;
        this.password = password;
        this.deviceId = deviceId;
        this.deviceInfo = deviceInfo;
        this.ip = ip;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getDeviceInfo() {
        return deviceInfo;
    }

    public String getIp() {
        return ip;
    }
}
