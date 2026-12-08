package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.infrastructure.persistence.RefreshTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Spring Data repository for session-bound refresh-token rows.
 */
public interface RefreshTokenJpaRepository extends JpaRepository<RefreshTokenEntity, String> {
    /**
     * Lists refresh-token records associated with a session.
     * @param sessionId session identifier
     * @return refresh-token entities belonging to the session
     */
    List<RefreshTokenEntity> findBySessionId(String sessionId);

    /**
     * Locks a refresh-token row until the surrounding transaction completes.
     * @param id refresh-token identifier
     * @return locked row when present
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select token from RefreshTokenEntity token where token.id = :id")
    Optional<RefreshTokenEntity> findByIdForUpdate(@Param("id") String id);
}
