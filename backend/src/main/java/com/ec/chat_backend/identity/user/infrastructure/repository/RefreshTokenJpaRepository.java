package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.infrastructure.persistence.RefreshTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RefreshTokenJpaRepository extends JpaRepository<RefreshTokenEntity, String> {
    List<RefreshTokenEntity> findBySessionId(String sessionId);
}
