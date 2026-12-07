package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.infrastructure.persistence.AuthenticationProviderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

/**
 * Spring Data repository for linked authentication-provider records.
 */
public interface AuthenticationProviderJpaRepository extends JpaRepository<AuthenticationProviderEntity, String> {
    /**
     * Finds a provider link by category and case-insensitive provider key.
     * @param providerType authentication provider category name
     * @param providerKey provider-specific identity key
     * @return matching provider entity when present
     */
    @Query("SELECT p FROM AuthenticationProviderEntity p WHERE p.providerType = :providerType AND LOWER(p.providerKey) = LOWER(:providerKey)")
    Optional<AuthenticationProviderEntity> findByProviderTypeAndProviderKeyIgnoreCase(@Param("providerType") String providerType, @Param("providerKey") String providerKey);

    /**
     * Lists all provider links belonging to an account.
     * @param userAccountId account identifier
     * @return linked provider entities
     */
    java.util.List<AuthenticationProviderEntity> findByUserAccountId(String userAccountId);
    /**
     * Deletes all provider links belonging to an account.
     * @param userAccountId account identifier
     */
    void deleteByUserAccountId(String userAccountId);
}
