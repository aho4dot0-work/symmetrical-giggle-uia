package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.domain.model.PasswordResetToken;
import com.ec.chat_backend.identity.user.domain.repository.PasswordResetTokenRepository;
import com.ec.chat_backend.identity.user.infrastructure.persistence.PasswordResetTokenEntity;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class PasswordResetTokenRepositoryAdapter implements PasswordResetTokenRepository {

    private final PasswordResetTokenJpaRepository passwordResetTokenJpaRepository;

    public PasswordResetTokenRepositoryAdapter(PasswordResetTokenJpaRepository passwordResetTokenJpaRepository) {
        this.passwordResetTokenJpaRepository = passwordResetTokenJpaRepository;
    }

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

    @Override
    public void deleteByUserAccountId(String userAccountId) {
        passwordResetTokenJpaRepository.deleteByUserAccountId(userAccountId);
    }
}
