package com.ec.chat_backend.identity.user.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity mapped to the {@code authentication_providers} table.
 */
@Entity
@Table(name = "authentication_providers")
@Getter
@Setter
@NoArgsConstructor
public class AuthenticationProviderEntity {

    /** Primary key of the provider-link row. */
    @Id
    @Column(length = 32)
    private String id;

    /** Identifier of the account owning the provider link. */
    @Column(name = "user_account_id", length = 32, nullable = false)
    private String userAccountId;

    /** Authentication provider category name. */
    @Column(name = "provider_type", length = 50, nullable = false)
    private String providerType;

    /** Provider-specific identity key. */
    @Column(name = "provider_key", length = 255, nullable = false)
    private String providerKey;

    /** Optional serialized provider metadata. */
    @Column(name = "provider_data", columnDefinition = "text")
    private String providerData;

    /** Whether this provider is the account's primary sign-in method. */
    @Column(name = "is_primary")
    private Boolean isPrimary;

    /** Timestamp at which the provider was linked. */
    @Column(name = "linked_at")
    private Instant linkedAt;

}
