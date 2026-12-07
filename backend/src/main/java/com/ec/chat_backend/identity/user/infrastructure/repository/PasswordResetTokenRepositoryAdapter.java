package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.domain.model.PasswordResetToken;
import com.ec.chat_backend.identity.user.domain.repository.PasswordResetTokenRepository;
import com.ec.chat_backend.identity.user.infrastructure.persistence.PasswordResetTokenEntity;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Adapts the password-reset token domain port to Spring Data JPA.
 */
@Component
public class PasswordResetTokenRepositoryAdapter implements PasswordResetTokenRepository {

    /** Spring Data repository for password-reset token rows. */
    private final PasswordResetTokenJpaRepository passwordResetTokenJpaRepository;

    /**
     * Creates the adapter with its reset-token repository dependency.
     * @param passwordResetTokenJpaRepository Spring Data repository for reset-token rows
     */
    public PasswordResetTokenRepositoryAdapter(PasswordResetTokenJpaRepository passwordResetTokenJpaRepository) {
        this.passwordResetTokenJpaRepository = passwordResetTokenJpaRepository;
    }

    /**
     * Persists a reset-token record and copies the saved identifier to the domain object.
     * @param token reset-token record to save
     * @return supplied record with its persisted identifier
     */
    @Override
    public PasswordResetToken save(PasswordResetToken token) {
        PasswordResetTokenEntity entity = new PasswordResetTokenEntity();
        entity.setId(token.getId());
        entity.setUserAccountId(token.getUserAccountId());
        entity.setTokenHash(token.getTokenHash());
        entity.setSalt(token.getSalt());
        entity.setAlgorithm(token.getAlgorithm());
        entity.setIssuedAt(token.getIssuedAt());
        entity.setExpiresAt(token.getExpiresAt());
        entity.setVerifiedAt(token.getVerifiedAt());
        entity.setUsedAt(token.getUsedAt());
        entity.setCreatedAt(token.getCreatedAt());
        PasswordResetTokenEntity saved = passwordResetTokenJpaRepository.save(entity);
        token.setId(saved.getId());
        return token;
    }

    /**
     * Retrieves a reset-token record and maps it to the domain representation.
     * @param id reset-request identifier
     * @return mapped reset token when present
     */
    @Override
    public Optional<PasswordResetToken> findById(String id) {
        return passwordResetTokenJpaRepository.findById(id)
                .map(entity -> PasswordResetToken.builder()
                        .id(entity.getId())
                        .userAccountId(entity.getUserAccountId())
                        .tokenHash(entity.getTokenHash())
                        .salt(entity.getSalt())
                        .algorithm(entity.getAlgorithm())
                        .issuedAt(entity.getIssuedAt())
                        .expiresAt(entity.getExpiresAt())
                        .verifiedAt(entity.getVerifiedAt())
                        .usedAt(entity.getUsedAt())
                        .createdAt(entity.getCreatedAt())
                        .build());
    }

    /**
     * Deletes reset-token records belonging to an account.
     * @param userAccountId account identifier
     */
    @Override
    public void deleteByUserAccountId(String userAccountId) {
        passwordResetTokenJpaRepository.deleteByUserAccountId(userAccountId);
    }
}
