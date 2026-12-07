package com.ec.chat_backend.social.friend.domain.repository;

import com.ec.chat_backend.social.friend.domain.model.BlockRelationship;
import java.util.Optional;

/**
 * Domain persistence port for directional user-block relationships.
 */
public interface BlockRelationshipRepository {
    /**
     * Persists a block relationship.
     * @param relationship relationship to create or update
     * @return persisted relationship
     */
    BlockRelationship save(BlockRelationship relationship);
    /**
     * Finds a block relationship by its identifier.
     * @param id relationship identifier
     * @return matching relationship when present
     */
    Optional<BlockRelationship> findById(String id);
    /**
     * Finds a directional block owned by one account against another.
     * @param blockerId identifier of the account that created the block
     * @param blockedId identifier of the account being blocked
     * @return matching relationship when present
     */
    Optional<BlockRelationship> findByBlockerAndBlocked(String blockerId, String blockedId);
    /**
     * Deletes a block relationship by identifier.
     * @param id identifier of the relationship to delete
     */
    void deleteById(String id);
}
