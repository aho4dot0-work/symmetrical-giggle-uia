package com.ec.chat_backend.identity.user.domain.repository;

import com.ec.chat_backend.identity.user.domain.model.PasswordResetToken;
import java.util.Optional;

public interface PasswordResetTokenRepository {
    PasswordResetToken save(PasswordResetToken token);
    Optional<PasswordResetToken> findById(String id);
    void deleteByUserAccountId(String userAccountId);
}
