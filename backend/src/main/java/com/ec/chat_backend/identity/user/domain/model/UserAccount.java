package com.ec.chat_backend.identity.user.domain.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserAccount {

    private String id;
    private String primaryEmail;
    private String vdspaceEmail;
    private String googleEmail;
    private String displayName;
    private String username;
    private String professionalStatus;
    private String avatarUrl;
    private String bio;
    private String phoneNumber;
    private String location;
    private boolean emailVerified;
    private boolean publicProfile;
    private int projectsCount;
    private int connectionsCount;
    private UserStatus status;
    private Instant scheduledDeletionAt;
    private String privacySettings;
    private Instant createdAt;
    private List<AuthenticationProvider> authenticationProviders = new ArrayList<>();

    public void addAuthenticationProvider(AuthenticationProvider provider) {
        if (findProvider(provider.getProviderType(), provider.getProviderKey()).isPresent()) {
            throw new IllegalStateException("Authentication provider already linked");
        }
        if (provider.isPrimary()) {
            authenticationProviders.forEach(p -> p.setPrimary(false));
        }
        authenticationProviders.add(provider);
    }

    public Optional<AuthenticationProvider> findProvider(ProviderType providerType, String providerKey) {
        return authenticationProviders.stream()
                .filter(p -> p.getProviderType() == providerType && p.getProviderKey().equalsIgnoreCase(providerKey))
                .findFirst();
    }

    public List<AuthenticationProvider> getAuthenticationProviders() {
        return Collections.unmodifiableList(authenticationProviders);
    }

    public void setPrimaryProvider(String providerId) {
        authenticationProviders.forEach(provider -> provider.setPrimary(provider.getId().equals(providerId)));
    }

    public boolean hasLocalProvider() {
        return authenticationProviders.stream().anyMatch(AuthenticationProvider::isLocal);
    }
}
