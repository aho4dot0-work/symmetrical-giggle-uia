package com.ec.chat_backend.social.friend.infrastructure.repository;

import com.ec.chat_backend.social.friend.infrastructure.persistence.BlockRelationshipEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BlockRelationshipJpaRepository extends JpaRepository<BlockRelationshipEntity, String> {
    Optional<BlockRelationshipEntity> findByBlockerIdAndBlockedId(String blockerId, String blockedId);
}
