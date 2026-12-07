package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.domain.model.UserSession;
import com.ec.chat_backend.identity.user.domain.repository.UserSessionRepository;
import com.ec.chat_backend.identity.user.infrastructure.persistence.UserSessionEntity;
import org.springframework.stereotype.Component;

/**
 * Adapts the user-session domain port to Spring Data JPA and maps pagination metadata.
 */
@Component
public class UserSessionRepositoryAdapter implements UserSessionRepository {

    /** Spring Data repository for user-session rows. */
    private final UserSessionJpaRepository userSessionJpaRepository;

    /**
     * Creates the adapter with its session repository dependency.
     * @param userSessionJpaRepository Spring Data repository for session rows
     */
    public UserSessionRepositoryAdapter(UserSessionJpaRepository userSessionJpaRepository) {
        this.userSessionJpaRepository = userSessionJpaRepository;
    }

    /**
     * Persists a session and copies the saved identifier to the domain object.
     * @param session session to save
     * @return supplied session with its persisted identifier
     */
    @Override
    public UserSession save(UserSession session) {
        UserSessionEntity entity = new UserSessionEntity();
        entity.setId(session.getId());
        entity.setUserAccountId(session.getUserAccountId());
        entity.setDeviceId(session.getDeviceId());
        entity.setDeviceInfo(session.getDeviceInfo());
        entity.setIp(session.getIp());
        entity.setCreatedAt(session.getCreatedAt());
        entity.setLastSeenAt(session.getLastSeenAt());
        entity.setRevokedAt(session.getRevokedAt());
        UserSessionEntity saved = userSessionJpaRepository.save(entity);
        session.setId(saved.getId());
        return session;
    }

    /**
     * Retrieves a session by identifier and maps it to the domain model.
     * @param id session identifier
     * @return mapped session when present
     */
    @Override
    public java.util.Optional<UserSession> findById(String id) {
        return userSessionJpaRepository.findById(id).map(entity -> UserSession.builder()
                .id(entity.getId())
                .userAccountId(entity.getUserAccountId())
                .deviceId(entity.getDeviceId())
                .deviceInfo(entity.getDeviceInfo())
                .ip(entity.getIp())
                .createdAt(entity.getCreatedAt())
                .lastSeenAt(entity.getLastSeenAt())
                .revokedAt(entity.getRevokedAt())
                .build());
    }

    /**
     * Retrieves all sessions belonging to an account.
     * @param userAccountId account identifier
     * @return mapped session records
     */
    @Override
    public java.util.List<UserSession> findByUserAccountId(String userAccountId) {
        return userSessionJpaRepository.findByUserAccountId(userAccountId).stream()
                .map(entity -> UserSession.builder()
                        .id(entity.getId())
                        .userAccountId(entity.getUserAccountId())
                        .deviceId(entity.getDeviceId())
                        .deviceInfo(entity.getDeviceInfo())
                        .ip(entity.getIp())
                        .createdAt(entity.getCreatedAt())
                        .lastSeenAt(entity.getLastSeenAt())
                        .revokedAt(entity.getRevokedAt())
                        .build())
                .toList();
    }

    /**
     * Deletes every session belonging to an account.
     * @param userAccountId account identifier
     */
    @Override
    public void deleteByUserAccountId(String userAccountId) {
        userSessionJpaRepository.deleteByUserAccountId(userAccountId);
    }

    /**
     * Retrieves a page of sessions, ordered by creation time descending.
     *
     * <p>Negative page indices are clamped to zero and page sizes below one are clamped to one.
     * @param userAccountId account identifier
     * @param page zero-based page index
     * @param size requested page size
     * @return mapped session page with the total result count
     */
    @Override
    public com.ec.chat_backend.identity.user.domain.model.UserSessionPage findByUserAccountId(String userAccountId, int page, int size) {
        org.springframework.data.domain.PageRequest pageRequest = org.springframework.data.domain.PageRequest.of(Math.max(0, page), Math.max(1, size), org.springframework.data.domain.Sort.by("createdAt").descending());
        org.springframework.data.domain.Page<com.ec.chat_backend.identity.user.infrastructure.persistence.UserSessionEntity> result = userSessionJpaRepository.findByUserAccountId(userAccountId, pageRequest);
        java.util.List<UserSession> items = result.stream()
                .map(entity -> UserSession.builder()
                        .id(entity.getId())
                        .userAccountId(entity.getUserAccountId())
                        .deviceId(entity.getDeviceId())
                        .deviceInfo(entity.getDeviceInfo())
                        .ip(entity.getIp())
                        .createdAt(entity.getCreatedAt())
                        .lastSeenAt(entity.getLastSeenAt())
                        .revokedAt(entity.getRevokedAt())
                        .build())
                .toList();
        return new com.ec.chat_backend.identity.user.domain.model.UserSessionPage(items, result.getTotalElements(), page, size);
    }
}
