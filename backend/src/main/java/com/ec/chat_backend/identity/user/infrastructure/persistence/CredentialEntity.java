package com.ec.chat_backend.identity.user.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "credentials")
@Getter
@Setter
@NoArgsConstructor
public class CredentialEntity {

    @Id
    @Column(length = 32)
    private String id;

    @Column(name = "authentication_provider_id", length = 32, nullable = false)
    private String authenticationProviderId;

    @Column(name = "password_hash", length = 1024)
    private String passwordHash;

    @Column(name = "salt", length = 255)
    private String salt;

    @Column(name = "algorithm", length = 100)
    private String algorithm;

}
