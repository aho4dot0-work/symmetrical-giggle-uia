package com.ec.chat_backend.identity.user.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class AuthenticationProvider {
    private String id;
    private ProviderType providerType;
    private String providerKey;
    private String providerData;
    private boolean primary;
    private Instant linkedAt;
    private Credential credential;

    public boolean isLocal() {
        return providerType == ProviderType.LOCAL;
    }
}
