package com.ec.chat_backend.communication.presence.infrastructure.repository;

import com.ec.chat_backend.communication.presence.domain.model.PresenceStatus;
import com.ec.chat_backend.communication.presence.domain.repository.PresenceStatusRepository;
import com.ec.chat_backend.communication.presence.infrastructure.persistence.PresenceStatusEntity;
import org.springframework.stereotype.Component;
import java.util.Optional;

/**
 * Adapts the presence domain repository to Spring Data JPA persistence.
 */
@Component
public class PresenceStatusRepositoryAdapter implements PresenceStatusRepository {

    /** Spring Data repository used to store and retrieve presence entities. */
    private final PresenceStatusJpaRepository jpa;

    /**
     * Creates the adapter with its JPA repository dependency.
     * @param jpa Spring Data repository for presence entities
     */
    public PresenceStatusRepositoryAdapter(PresenceStatusJpaRepository jpa) {
        this.jpa = jpa;
    }

    /**
     * Persists a domain presence record and copies the generated identifier back to it.
     * @param presenceStatus domain presence state to persist
     * @return the supplied domain object with its persisted identifier
     */
    @Override
    public $3PresenceStatus save(PresenceStatus presenceStatus) {
        PresenceStatusEntity entity = mapToEntity(presenceStatus);
        PresenceStatusEntity saved = jpa.save(entity);
        presenceStatus.setId(saved.getId());
        return presenceStatus;
    }

    /**
     * Retrieves a presence record by its identifier.
     * @param id presence record identifier
     * @return mapped domain record when present
     */
    @Override
    public $3Optional<PresenceStatus> findById(String id) {
        return jpa.findById(id).map(this::mapToDomain);
    }

    /**
     * Retrieves the presence record belonging to an account.
     * @param userId account identifier
     * @return mapped domain record when present
     */
    @Override
    public $3Optional<PresenceStatus> findByUserId(String userId) {
        return jpa.findByUserId(userId).map(this::mapToDomain);
    }

    /**
     * Deletes a presence record by identifier.
     * @param id presence record identifier
     */
    @Override
    public $3void delete(String id) {
        jpa.deleteById(id);
    }

    /**
     * Maps a JPA entity into the presence domain model.
     * @param entity persistence entity to map
     * @return domain presence record
     */
    private PresenceStatus mapToDomain(PresenceStatusEntity entity) {
        return PresenceStatus.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .status(entity.getStatus())
                .lastSeenAt(entity.getLastSeenAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    /**
     * Maps a domain presence record into its JPA entity representation.
     * @param presenceStatus domain record to map
     * @return persistence entity containing the domain values
     */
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
