package com.ec.chat_backend.social.friend.domain.repository;

import com.ec.chat_backend.social.friend.domain.model.MuteRelationship;
import java.util.Optional;

/**
 * Domain persistence port for directional mute relationships.
 */
public interface MuteRelationshipRepository {
    /**
     * Persists a mute relationship.
     * @param relationship relationship to create or update
     * @return persisted relationship
     */
    MuteRelationship save(MuteRelationship relationship);
    /**
     * Finds a mute relationship by its identifier.
     * @param id relationship identifier
     * @return matching relationship when present
     */
    Optional<MuteRelationship> findById(String id);
    /**
     * Finds a directional mute owned by one account against another.
     * @param muterId identifier of the account that created the mute
     * @param mutedId identifier of the account being muted
     * @return matching relationship when present
     */
    Optional<MuteRelationship> findByMuterAndMuted(String muterId, String mutedId);
    /**
     * Deletes a mute relationship by identifier.
     * @param id identifier of the relationship to delete
     */
    void deleteById(String id);
}
