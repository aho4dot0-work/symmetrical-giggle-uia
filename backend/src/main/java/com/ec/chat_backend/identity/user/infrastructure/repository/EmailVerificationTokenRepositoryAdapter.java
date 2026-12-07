package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.domain.model.EmailVerificationToken;
import com.ec.chat_backend.identity.user.domain.repository.EmailVerificationTokenRepository;
import com.ec.chat_backend.identity.user.infrastructure.persistence.EmailVerificationTokenEntity;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Adapts the email-verification token domain port to Spring Data JPA.
 */
@Component
public class EmailVerificationTokenRepositoryAdapter implements EmailVerificationTokenRepository {

    /** Spring Data repository for email-verification token rows. */
    private final EmailVerificationTokenJpaRepository emailVerificationTokenJpaRepository;

    /**
     * Creates the adapter with its token repository dependency.
     * @param emailVerificationTokenJpaRepository Spring Data token repository
     */
    public EmailVerificationTokenRepositoryAdapter(EmailVerificationTokenJpaRepository emailVerificationTokenJpaRepository) {
        this.emailVerificationTokenJpaRepository = emailVerificationTokenJpaRepository;
    }

    /**
     * Persists a verification token and copies the saved identifier to the domain object.
     * @param token verification token to save
     * @return supplied token with its persisted identifier
     */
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

    /**
     * Retrieves a verification token and maps it to the domain representation.
     * @param id token identifier
     * @return mapped token when present
     */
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

    /**
     * Deletes all verification tokens belonging to an account.
     * @param userAccountId account identifier
     */
    @Override
    public void deleteByUserAccountId(String userAccountId) {
        emailVerificationTokenJpaRepository.deleteByUserAccountId(userAccountId);
    }
}
