package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.infrastructure.persistence.EmailVerificationTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailVerificationTokenJpaRepository extends JpaRepository<EmailVerificationTokenEntity, String> {
    void deleteByUserAccountId(String userAccountId);
}
