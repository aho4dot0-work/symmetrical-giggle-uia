package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.domain.model.RefreshToken;
import com.ec.chat_backend.identity.user.domain.repository.RefreshTokenRepository;
import com.ec.chat_backend.identity.user.infrastructure.persistence.RefreshTokenEntity;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Adapts the refresh-token domain port to Spring Data JPA.
 */
@Component
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepository {

    /** Spring Data repository for refresh-token rows. */
    private final RefreshTokenJpaRepository refreshTokenJpaRepository;

    /**
     * Creates the adapter with its refresh-token repository dependency.
     * @param refreshTokenJpaRepository Spring Data repository for refresh-token rows
     */
    public RefreshTokenRepositoryAdapter(RefreshTokenJpaRepository refreshTokenJpaRepository) {
        this.refreshTokenJpaRepository = refreshTokenJpaRepository;
    }

    /**
     * Persists a refresh-token record and copies the saved identifier to the domain object.
     * @param refreshToken refresh-token record to save
     * @return supplied record with its persisted identifier
     */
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

    /**
     * Retrieves a refresh-token record and maps it to the domain representation.
     * @param id refresh-token identifier
     * @return mapped refresh token when present
     */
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

    /**
     * Retrieves a refresh-token row under a pessimistic write lock.
     * @param id refresh-token identifier
     * @return locked token when present
     */
    @Override
    public Optional<RefreshToken> findByIdForUpdate(String id) {
        return refreshTokenJpaRepository.findByIdForUpdate(id).map(entity -> RefreshToken.builder()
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

    /**
     * Deletes a refresh-token row after it has been rotated.
     * @param id refresh-token identifier
     */
    @Override
    public void deleteById(String id) {
        refreshTokenJpaRepository.deleteById(id);
    }

    /**
     * Deletes every refresh-token record associated with a session.
     * @param sessionId session identifier
     */
    @Override
    public void deleteBySessionId(String sessionId) {
        java.util.List<com.ec.chat_backend.identity.user.infrastructure.persistence.RefreshTokenEntity> list = refreshTokenJpaRepository.findBySessionId(sessionId);
        if (!list.isEmpty()) {
            refreshTokenJpaRepository.deleteAll(list);
        }
    }
}
