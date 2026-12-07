package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.infrastructure.persistence.CredentialEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CredentialJpaRepository extends JpaRepository<CredentialEntity, String> {
    java.util.List<CredentialEntity> findByAuthenticationProviderId(String authenticationProviderId);
    void deleteByAuthenticationProviderId(String authenticationProviderId);
}
