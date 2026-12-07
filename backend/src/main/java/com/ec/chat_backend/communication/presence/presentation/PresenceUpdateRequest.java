package com.ec.chat_backend.communication.presence.presentation;

public class PresenceUpdateRequest {
    private String status; // ONLINE, OFFLINE, AWAY

    public PresenceUpdateRequest() {}

    public PresenceUpdateRequest(String status) {
        this.status = status;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
