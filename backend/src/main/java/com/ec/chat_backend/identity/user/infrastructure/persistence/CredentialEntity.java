package com.ec.chat_backend.identity.user.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity mapped to the {@code credentials} table.
 *
 * <p>Stores derived password-hash material associated with an authentication provider.
 */
@Entity
@Table(name = "credentials")
@Getter
@Setter
@NoArgsConstructor
public class CredentialEntity {

    /** Primary key of the credential row. */
    @Id
    @Column(length = 32)
    private String id;

    /** Identifier of the authentication provider that owns this credential. */
    @Column(name = "authentication_provider_id", length = 32, nullable = false)
    private String authenticationProviderId;

    /** One-way password hash; raw passwords are never persisted. */
    @Column(name = "password_hash", length = 1024)
    private String passwordHash;

    /** Salt used to derive the stored password hash. */
    @Column(name = "salt", length = 255)
    private String salt;

    /** Password-hashing algorithm identifier. */
    @Column(name = "algorithm", length = 100)
    private String algorithm;

}
