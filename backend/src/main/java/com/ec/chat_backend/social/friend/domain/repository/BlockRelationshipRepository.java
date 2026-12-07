package com.ec.chat_backend.social.friend.domain.repository;

import com.ec.chat_backend.social.friend.domain.model.BlockRelationship;
import java.util.Optional;

public interface BlockRelationshipRepository {
    BlockRelationship save(BlockRelationship relationship);
    Optional<BlockRelationship> findById(String id);
    Optional<BlockRelationship> findByBlockerAndBlocked(String blockerId, String blockedId);
    void deleteById(String id);
}
