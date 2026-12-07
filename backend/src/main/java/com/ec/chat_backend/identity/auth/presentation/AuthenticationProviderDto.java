package com.ec.chat_backend.identity.auth.presentation;

import java.time.Instant;

public class AuthenticationProviderDto {
    private String type;
    private String email;
    private boolean primary;
    private Instant linkedAt;

    public AuthenticationProviderDto() {}

    public AuthenticationProviderDto(String type, String email, boolean primary, Instant linkedAt) {
        this.type = type;
        this.email = email;
        this.primary = primary;
        this.linkedAt = linkedAt;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isPrimary() { return primary; }
    public void setPrimary(boolean primary) { this.primary = primary; }

    public Instant getLinkedAt() { return linkedAt; }
    public void setLinkedAt(Instant linkedAt) { this.linkedAt = linkedAt; }
}
