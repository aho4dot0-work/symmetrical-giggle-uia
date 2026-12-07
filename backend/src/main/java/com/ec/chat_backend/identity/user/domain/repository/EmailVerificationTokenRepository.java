package com.ec.chat_backend.identity.user.domain.repository;

import com.ec.chat_backend.identity.user.domain.model.EmailVerificationToken;
import java.util.Optional;

public interface EmailVerificationTokenRepository {
    EmailVerificationToken save(EmailVerificationToken token);
    Optional<EmailVerificationToken> findById(String id);
    void deleteByUserAccountId(String userAccountId);
}
