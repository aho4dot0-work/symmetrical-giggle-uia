package com.ec.chat_backend.communication.presence.infrastructure.repository;

import com.ec.chat_backend.communication.presence.infrastructure.persistence.PresenceStatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PresenceStatusJpaRepository extends JpaRepository<PresenceStatusEntity, String> {
    Optional<PresenceStatusEntity> findByUserId(String userId);
}
