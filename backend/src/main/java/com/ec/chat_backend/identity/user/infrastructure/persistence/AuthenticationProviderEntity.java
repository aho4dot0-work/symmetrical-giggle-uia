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

@Entity
@Table(name = "authentication_providers")
@Getter
@Setter
@NoArgsConstructor
public class AuthenticationProviderEntity {

    @Id
    @Column(length = 32)
    private String id;

    @Column(name = "user_account_id", length = 32, nullable = false)
    private String userAccountId;

    @Column(name = "provider_type", length = 50, nullable = false)
    private String providerType;

    @Column(name = "provider_key", length = 255, nullable = false)
    private String providerKey;

    @Column(name = "provider_data", columnDefinition = "text")
    private String providerData;

    @Column(name = "is_primary")
    private Boolean isPrimary;

    @Column(name = "linked_at")
    private Instant linkedAt;

}
