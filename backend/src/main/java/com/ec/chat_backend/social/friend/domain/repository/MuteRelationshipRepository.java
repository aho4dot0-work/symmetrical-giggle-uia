package com.ec.chat_backend.social.friend.domain.repository;

import com.ec.chat_backend.social.friend.domain.model.MuteRelationship;
import java.util.Optional;

public interface MuteRelationshipRepository {
    MuteRelationship save(MuteRelationship relationship);
    Optional<MuteRelationship> findById(String id);
    Optional<MuteRelationship> findByMuterAndMuted(String muterId, String mutedId);
    void deleteById(String id);
}
