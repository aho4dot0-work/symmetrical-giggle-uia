package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.infrastructure.persistence.PasswordResetTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data repository for one-time password-reset request rows.
 */
public interface PasswordResetTokenJpaRepository extends JpaRepository<PasswordResetTokenEntity, String> {
    /**
     * Deletes reset-request rows belonging to an account.
     * @param userAccountId account identifier
     */
    void deleteByUserAccountId(String userAccountId);
}
