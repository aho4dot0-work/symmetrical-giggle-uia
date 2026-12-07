package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.infrastructure.persistence.RefreshTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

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
}
