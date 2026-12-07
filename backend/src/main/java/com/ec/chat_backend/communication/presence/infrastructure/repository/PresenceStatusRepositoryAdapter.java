package com.ec.chat_backend.communication.presence.infrastructure.repository;

import com.ec.chat_backend.communication.presence.domain.model.PresenceStatus;
import com.ec.chat_backend.communication.presence.domain.repository.PresenceStatusRepository;
import com.ec.chat_backend.communication.presence.infrastructure.persistence.PresenceStatusEntity;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
public class PresenceStatusRepositoryAdapter implements PresenceStatusRepository {

    private final PresenceStatusJpaRepository jpa;

    public PresenceStatusRepositoryAdapter(PresenceStatusJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public PresenceStatus save(PresenceStatus presenceStatus) {
        PresenceStatusEntity entity = mapToEntity(presenceStatus);
        PresenceStatusEntity saved = jpa.save(entity);
        presenceStatus.setId(saved.getId());
        return presenceStatus;
    }

    @Override
    public Optional<PresenceStatus> findById(String id) {
        return jpa.findById(id).map(this::mapToDomain);
    }

    @Override
    public Optional<PresenceStatus> findByUserId(String userId) {
        return jpa.findByUserId(userId).map(this::mapToDomain);
    }

    @Override
    public void delete(String id) {
        jpa.deleteById(id);
    }

    private PresenceStatus mapToDomain(PresenceStatusEntity entity) {
        return PresenceStatus.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .status(entity.getStatus())
                .lastSeenAt(entity.getLastSeenAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private PresenceStatusEntity mapToEntity(PresenceStatus presenceStatus) {
        PresenceStatusEntity entity = new PresenceStatusEntity();
        entity.setId(presenceStatus.getId());
        entity.setUserId(presenceStatus.getUserId());
        entity.setStatus(presenceStatus.getStatus());
        entity.setLastSeenAt(presenceStatus.getLastSeenAt());
        entity.setUpdatedAt(presenceStatus.getUpdatedAt());
        return entity;
    }
}
