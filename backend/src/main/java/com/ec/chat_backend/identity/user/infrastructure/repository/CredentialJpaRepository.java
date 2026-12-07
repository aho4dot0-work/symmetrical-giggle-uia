package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.infrastructure.persistence.CredentialEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data repository for credentials associated with authentication providers.
 */
public interface CredentialJpaRepository extends JpaRepository<CredentialEntity, String> {
    /**
     * Lists credentials belonging to one authentication provider.
     * @param authenticationProviderId provider-link identifier
     * @return credential entities associated with the provider
     */
    java.util.List<CredentialEntity> findByAuthenticationProviderId(String authenticationProviderId);
    /**
     * Deletes credential rows belonging to one authentication provider.
     * @param authenticationProviderId provider-link identifier
     */
    void deleteByAuthenticationProviderId(String authenticationProviderId);
}
