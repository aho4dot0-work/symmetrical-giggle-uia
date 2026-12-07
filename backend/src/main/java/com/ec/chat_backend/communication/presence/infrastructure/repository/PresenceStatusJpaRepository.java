package com.ec.chat_backend.communication.presence.infrastructure.repository;

import com.ec.chat_backend.communication.presence.infrastructure.persistence.PresenceStatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * Spring Data repository for persistence queries on presence records.
 */
public interface PresenceStatusJpaRepository extends JpaRepository<PresenceStatusEntity, String> {
    /**
     * Finds the unique presence record belonging to an account.
     * @param userId account identifier
     * @return matching entity when present
     */
    Optional<PresenceStatusEntity> findByUserId(String userId);
}
