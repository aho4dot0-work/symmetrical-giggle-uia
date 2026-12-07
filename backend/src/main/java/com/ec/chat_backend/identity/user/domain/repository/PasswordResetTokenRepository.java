package com.ec.chat_backend.identity.user.domain.repository;

import com.ec.chat_backend.identity.user.domain.model.PasswordResetToken;
import java.util.Optional;

/**
 * Persistence port for one-time password-reset request and OTP records.
 */
public interface PasswordResetTokenRepository {
    /**
     * Persists a password-reset token record.
     * @param token reset token record to save
     * @return saved reset token record
     */
    PasswordResetToken save(PasswordResetToken token);
    /**
     * Retrieves a reset request by its identifier.
     * @param id reset-request identifier
     * @return matching request when present
     */
    Optional<PasswordResetToken> findById(String id);
    /**
     * Deletes password-reset records belonging to an account.
     * @param userAccountId account identifier
     */
    void deleteByUserAccountId(String userAccountId);
}
