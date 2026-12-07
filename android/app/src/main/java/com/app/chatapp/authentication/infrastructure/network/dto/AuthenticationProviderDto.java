package com.app.chatapp.authentication.infrastructure.network.dto;

public class AuthenticationProviderDto {
    private String type;
    private String email;
    private boolean primary;
    private String linkedAt;

    public String getType() { return type; }
    public String getEmail() { return email; }
    public boolean isPrimary() { return primary; }
    public String getLinkedAt() { return linkedAt; }
}
