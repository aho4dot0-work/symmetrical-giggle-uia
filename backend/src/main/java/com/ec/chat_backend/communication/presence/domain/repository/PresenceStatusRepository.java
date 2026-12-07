package com.ec.chat_backend.communication.presence.domain.repository;

import com.ec.chat_backend.communication.presence.domain.model.PresenceStatus;
import java.util.Optional;

/**
 * Persistence port for account-presence records.
 */
public interface PresenceStatusRepository {
    /**
     * Persists a presence record.
     * @param presenceStatus presence state to save
     * @return saved presence state
     */
    PresenceStatus save(PresenceStatus presenceStatus);
    /**
     * Looks up a presence record by its identifier.
     * @param id presence record identifier
     * @return matching record when present
     */
    Optional<PresenceStatus> findById(String id);
    /**
     * Looks up the presence record for an account.
     * @param userId account identifier
     * @return matching record when present
     */
    Optional<PresenceStatus> findByUserId(String userId);
    /**
     * Deletes a presence record by identifier.
     * @param id presence record identifier
     */
    void delete(String id);
}
