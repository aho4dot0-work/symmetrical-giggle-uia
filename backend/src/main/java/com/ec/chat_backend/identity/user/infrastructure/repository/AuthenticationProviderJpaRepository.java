package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.infrastructure.persistence.AuthenticationProviderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface AuthenticationProviderJpaRepository extends JpaRepository<AuthenticationProviderEntity, String> {
    @Query("SELECT p FROM AuthenticationProviderEntity p WHERE p.providerType = :providerType AND LOWER(p.providerKey) = LOWER(:providerKey)")
    Optional<AuthenticationProviderEntity> findByProviderTypeAndProviderKeyIgnoreCase(@Param("providerType") String providerType, @Param("providerKey") String providerKey);

    java.util.List<AuthenticationProviderEntity> findByUserAccountId(String userAccountId);
    void deleteByUserAccountId(String userAccountId);
}
