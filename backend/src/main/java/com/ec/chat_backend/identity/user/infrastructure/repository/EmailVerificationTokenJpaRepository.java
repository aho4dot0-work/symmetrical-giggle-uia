package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.infrastructure.persistence.EmailVerificationTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data repository for email-verification token rows.
 */
public interface EmailVerificationTokenJpaRepository extends JpaRepository<EmailVerificationTokenEntity, String> {
    /**
     * Deletes verification-token rows belonging to an account.
     * @param userAccountId account identifier
     */
    void deleteByUserAccountId(String userAccountId);
}
