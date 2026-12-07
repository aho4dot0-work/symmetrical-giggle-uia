package com.ec.chat_backend.identity.user.domain.repository;

import com.ec.chat_backend.identity.user.domain.model.EmailVerificationToken;
import java.util.Optional;

/**
 * Persistence port for time-limited email-verification token records.
 */
public interface EmailVerificationTokenRepository {
    /**
     * Persists a verification-token record.
     * @param token token record to save
     * @return saved token record
     */
    EmailVerificationToken save(EmailVerificationToken token);
    /**
     * Retrieves a verification token by its identifier.
     * @param id token identifier
     * @return matching token when present
     */
    Optional<EmailVerificationToken> findById(String id);
    /**
     * Deletes verification-token records belonging to an account.
     * @param userAccountId account identifier
     */
    void deleteByUserAccountId(String userAccountId);
}
