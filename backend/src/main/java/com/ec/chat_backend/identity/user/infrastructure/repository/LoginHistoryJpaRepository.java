package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.infrastructure.persistence.LoginHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data repository for authentication event history.
 */
public interface LoginHistoryJpaRepository extends JpaRepository<LoginHistoryEntity, String> {
    /**
     * Deletes login-history rows belonging to an account.
     * @param userAccountId account identifier
     */
    void deleteByUserAccountId(String userAccountId);
}
