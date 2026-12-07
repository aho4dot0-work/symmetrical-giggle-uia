package com.ec.chat_backend.identity.user.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Domain model for an external or local authentication identity linked to a user account.
 */
@Getter
@Setter
@Builder
public class AuthenticationProvider {
    /** Unique identifier of the provider link. */
    private String id;
    /** Authentication provider category. */
    private ProviderType providerType;
    /** Provider-specific identity key, such as an email or external subject. */
    private String providerKey;
    /** Optional provider metadata serialized by the application. */
    private String providerData;
    /** Whether this provider is the account's selected primary sign-in method. */
    private boolean primary;
    /** Time at which the provider was linked to the account. */
    private Instant linkedAt;
    /** Local credential associated with this provider, when applicable. */
    private Credential credential;

    /** @return {@code true} when this provider represents local authentication */
    public boolean isLocal() {
        return providerType == ProviderType.LOCAL;
    }
}
