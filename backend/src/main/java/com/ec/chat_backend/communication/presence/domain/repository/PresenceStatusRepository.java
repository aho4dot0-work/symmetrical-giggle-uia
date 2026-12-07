package com.ec.chat_backend.communication.presence.domain.repository;

import com.ec.chat_backend.communication.presence.domain.model.PresenceStatus;
import java.util.Optional;

public interface PresenceStatusRepository {
    PresenceStatus save(PresenceStatus presenceStatus);
    Optional<PresenceStatus> findById(String id);
    Optional<PresenceStatus> findByUserId(String userId);
    void delete(String id);
}
