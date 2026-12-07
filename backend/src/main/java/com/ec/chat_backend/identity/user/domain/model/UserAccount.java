package com.ec.chat_backend.identity.user.domain.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import lombok.Getter;
import lombok.Setter;

/**
 * Domain aggregate representing a user account and its linked authentication providers.
 *
 * <p>The aggregate owns account profile, lifecycle, privacy, and provider-link state.
 */
@Getter
@Setter
public class UserAccount {

    /** Unique account identifier. */
    private String id;
    /** Canonical email address used for account-level communication and sign-in. */
    private String primaryEmail;
    /** Optional VDSpace-managed email address. */
    private String vdspaceEmail;
    /** Optional email address associated with the linked Google identity. */
    private String googleEmail;
    /** User-facing display name. */
    private String displayName;
    /** Public username used for profile discovery and mentions. */
    private String username;
    /** Optional professional or occupational status. */
    private String professionalStatus;
    /** Optional profile avatar URL. */
    private String avatarUrl;
    /** Optional profile biography. */
    private String bio;
    /** Optional contact phone number. */
    private String phoneNumber;
    /** Optional user-provided location. */
    private String location;
    /** Whether the canonical email address has been verified. */
    private boolean emailVerified;
    /** Whether the profile is visible to users outside the account's connections. */
    private boolean publicProfile;
    /** Cached count of projects associated with the account. */
    private int projectsCount;
    /** Cached count of accepted connections. */
    private int connectionsCount;
    /** Account lifecycle status. */
    private UserStatus status;
    /** Scheduled permanent-deletion time, when deletion has been requested. */
    private Instant scheduledDeletionAt;
    /** Serialized account privacy settings. */
    private String privacySettings;
    /** Account creation timestamp. */
    private Instant createdAt;
    /** Authentication providers linked to this account. */
    private List<AuthenticationProvider> authenticationProviders = new ArrayList<>();

    /**
     * Links an authentication provider and enforces provider-key uniqueness within the account.
     *
     * <p>When the new provider is primary, all existing providers are demoted first.
     * @param provider provider link to add
     * @throws IllegalStateException when the provider type and key are already linked
     */
    public void addAuthenticationProvider(AuthenticationProvider provider) {
        if (findProvider(provider.getProviderType(), provider.getProviderKey()).isPresent()) {
            throw new IllegalStateException("Authentication provider already linked");
        }
        if (provider.isPrimary()) {
            authenticationProviders.forEach(p -> p.setPrimary(false));
        }
        authenticationProviders.add(provider);
    }

    /**
     * Finds a linked provider by type and case-insensitive provider key.
     * @param providerType identity-provider category
     * @param providerKey provider-specific account key
     * @return matching provider when linked
     */
    public Optional<AuthenticationProvider> findProvider(ProviderType providerType, String providerKey) {
        return authenticationProviders.stream()
                .filter(p -> p.getProviderType() == providerType && p.getProviderKey().equalsIgnoreCase(providerKey))
                .findFirst();
    }

    /** @return an unmodifiable view of the linked authentication providers */
    public List<AuthenticationProvider> getAuthenticationProviders() {
        return Collections.unmodifiableList(authenticationProviders);
    }

    /**
     * Selects the provider with the supplied identifier as the sole primary provider.
     * @param providerId identifier of the provider to mark as primary
     */
    public void setPrimaryProvider(String providerId) {
        authenticationProviders.forEach(provider -> provider.setPrimary(provider.getId().equals(providerId)));
    }

    /** @return {@code true} when a local-password provider is linked */
    public boolean hasLocalProvider() {
        return authenticationProviders.stream().anyMatch(AuthenticationProvider::isLocal);
    }
}
