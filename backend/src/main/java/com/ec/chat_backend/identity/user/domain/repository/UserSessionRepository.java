package com.ec.chat_backend.identity.user.domain.repository;

import com.ec.chat_backend.identity.user.domain.model.UserSession;
import java.util.Optional;

/**
 * Persistence port for authenticated account sessions and paginated session queries.
 */
public interface UserSessionRepository {
    /**
     * Persists a user session.
     * @param session session record to save
     * @return saved session record
     */
    UserSession save(UserSession session);
    /**
     * Retrieves a session by identifier.
     * @param id session identifier
     * @return matching session when present
     */
    Optional<UserSession> findById(String id);
    /**
     * Lists all sessions belonging to an account.
     * @param userAccountId account identifier
     * @return account sessions
     */
    java.util.List<UserSession> findByUserAccountId(String userAccountId);
    /**
     * Deletes all sessions belonging to an account.
     * @param userAccountId account identifier
     */
    void deleteByUserAccountId(String userAccountId);
    /**
     * Retrieves a page of sessions belonging to an account.
     * @param userAccountId account identifier
     * @param page zero-based page index
     * @param size maximum number of sessions in the page
     * @return page of sessions and total-result metadata
     */
    // Returns paginated sessions with total count
    com.ec.chat_backend.identity.user.domain.model.UserSessionPage findByUserAccountId(String userAccountId, int page, int size);
}
