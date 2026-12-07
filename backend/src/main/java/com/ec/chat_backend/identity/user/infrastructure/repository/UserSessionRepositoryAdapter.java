package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.domain.model.UserSession;
import com.ec.chat_backend.identity.user.domain.repository.UserSessionRepository;
import com.ec.chat_backend.identity.user.infrastructure.persistence.UserSessionEntity;
import org.springframework.stereotype.Component;

@Component
public class UserSessionRepositoryAdapter implements UserSessionRepository {

    private final UserSessionJpaRepository userSessionJpaRepository;

    public UserSessionRepositoryAdapter(UserSessionJpaRepository userSessionJpaRepository) {
        this.userSessionJpaRepository = userSessionJpaRepository;
    }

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

    @Override
    public void deleteByUserAccountId(String userAccountId) {
        userSessionJpaRepository.deleteByUserAccountId(userAccountId);
    }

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
