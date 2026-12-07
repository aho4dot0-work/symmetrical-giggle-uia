package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.infrastructure.persistence.UserSessionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data repository for account sessions and paginated session queries.
 */
public interface UserSessionJpaRepository extends JpaRepository<UserSessionEntity, String> {
    /**
     * Lists every session belonging to an account.
     * @param userAccountId account identifier
     * @return account session entities
     */
    java.util.List<UserSessionEntity> findByUserAccountId(String userAccountId);
    /**
     * Retrieves a page of sessions belonging to an account.
     * @param userAccountId account identifier
     * @param pageable page and sort configuration
     * @return requested session page
     */
    Page<UserSessionEntity> findByUserAccountId(String userAccountId, Pageable pageable);
    /**
     * Deletes all sessions belonging to an account.
     * @param userAccountId account identifier
     */
    void deleteByUserAccountId(String userAccountId);
}
