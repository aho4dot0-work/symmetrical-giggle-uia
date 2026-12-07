package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.domain.model.EmailVerificationToken;
import com.ec.chat_backend.identity.user.domain.repository.EmailVerificationTokenRepository;
import com.ec.chat_backend.identity.user.infrastructure.persistence.EmailVerificationTokenEntity;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class EmailVerificationTokenRepositoryAdapter implements EmailVerificationTokenRepository {

    private final EmailVerificationTokenJpaRepository emailVerificationTokenJpaRepository;

    public EmailVerificationTokenRepositoryAdapter(EmailVerificationTokenJpaRepository emailVerificationTokenJpaRepository) {
        this.emailVerificationTokenJpaRepository = emailVerificationTokenJpaRepository;
    }

    @Override
    public EmailVerificationToken save(EmailVerificationToken token) {
        EmailVerificationTokenEntity entity = new EmailVerificationTokenEntity();
        entity.setId(token.getId());
        entity.setUserAccountId(token.getUserAccountId());
        entity.setTokenHash(token.getTokenHash());
        entity.setSalt(token.getSalt());
        entity.setAlgorithm(token.getAlgorithm());
        entity.setIssuedAt(token.getIssuedAt());
        entity.setExpiresAt(token.getExpiresAt());
        entity.setVerifiedAt(token.getVerifiedAt());
        entity.setCreatedAt(token.getCreatedAt());
        EmailVerificationTokenEntity saved = emailVerificationTokenJpaRepository.save(entity);
        token.setId(saved.getId());
        return token;
    }

    @Override
    public Optional<EmailVerificationToken> findById(String id) {
        return emailVerificationTokenJpaRepository.findById(id)
                .map(entity -> EmailVerificationToken.builder()
                        .id(entity.getId())
                        .userAccountId(entity.getUserAccountId())
                        .tokenHash(entity.getTokenHash())
                        .salt(entity.getSalt())
                        .algorithm(entity.getAlgorithm())
                        .issuedAt(entity.getIssuedAt())
                        .expiresAt(entity.getExpiresAt())
                        .verifiedAt(entity.getVerifiedAt())
                        .createdAt(entity.getCreatedAt())
                        .build());
    }

    @Override
    public void deleteByUserAccountId(String userAccountId) {
        emailVerificationTokenJpaRepository.deleteByUserAccountId(userAccountId);
    }
}
