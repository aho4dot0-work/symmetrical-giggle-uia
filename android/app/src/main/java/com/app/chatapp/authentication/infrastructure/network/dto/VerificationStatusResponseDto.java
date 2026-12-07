package com.app.chatapp.authentication.infrastructure.network.dto;

public class VerificationStatusResponseDto {
    private boolean verified;
    private String status;

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
