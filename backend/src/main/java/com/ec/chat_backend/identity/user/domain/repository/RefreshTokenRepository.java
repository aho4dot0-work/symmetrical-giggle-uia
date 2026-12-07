package com.ec.chat_backend.identity.user.domain.repository;

import com.ec.chat_backend.identity.user.domain.model.RefreshToken;
import java.util.Optional;

/**
 * Persistence port for refresh-token records associated with user sessions.
 */
public interface RefreshTokenRepository {
    /**
     * Persists a refresh-token record.
     * @param refreshToken refresh-token record to save
     * @return saved refresh-token record
     */
    RefreshToken save(RefreshToken refreshToken);
    /**
     * Retrieves a refresh-token record by identifier.
     * @param id refresh-token identifier
     * @return matching record when present
     */
    Optional<RefreshToken> findById(String id);
    /**
     * Deletes refresh-token records belonging to a session.
     * @param sessionId session identifier
     */
    void deleteBySessionId(String sessionId);
}
