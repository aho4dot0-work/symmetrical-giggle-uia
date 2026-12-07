package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.domain.model.RefreshToken;
import com.ec.chat_backend.identity.user.domain.repository.RefreshTokenRepository;
import com.ec.chat_backend.identity.user.infrastructure.persistence.RefreshTokenEntity;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository refreshTokenJpaRepository;

    public RefreshTokenRepositoryAdapter(RefreshTokenJpaRepository refreshTokenJpaRepository) {
        this.refreshTokenJpaRepository = refreshTokenJpaRepository;
    }

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        RefreshTokenEntity entity = new RefreshTokenEntity();
        entity.setId(refreshToken.getId());
        entity.setSessionId(refreshToken.getSessionId());
        entity.setRefreshTokenHash(refreshToken.getRefreshTokenHash());
        entity.setSalt(refreshToken.getSalt());
        entity.setAlgorithm(refreshToken.getAlgorithm());
        entity.setExpiresAt(refreshToken.getExpiresAt());
        entity.setCreatedAt(refreshToken.getCreatedAt());
        entity.setRotatedFromId(refreshToken.getRotatedFromId());
        RefreshTokenEntity saved = refreshTokenJpaRepository.save(entity);
        refreshToken.setId(saved.getId());
        return refreshToken;
    }

    @Override
    public Optional<RefreshToken> findById(String id) {
        return refreshTokenJpaRepository.findById(id).map(entity -> RefreshToken.builder()
                .id(entity.getId())
                .sessionId(entity.getSessionId())
                .refreshTokenHash(entity.getRefreshTokenHash())
                .salt(entity.getSalt())
                .algorithm(entity.getAlgorithm())
                .expiresAt(entity.getExpiresAt())
                .createdAt(entity.getCreatedAt())
                .rotatedFromId(entity.getRotatedFromId())
                .build());
    }

    @Override
    public void deleteBySessionId(String sessionId) {
        java.util.List<com.ec.chat_backend.identity.user.infrastructure.persistence.RefreshTokenEntity> list = refreshTokenJpaRepository.findBySessionId(sessionId);
        if (!list.isEmpty()) {
            refreshTokenJpaRepository.deleteAll(list);
        }
    }
}
