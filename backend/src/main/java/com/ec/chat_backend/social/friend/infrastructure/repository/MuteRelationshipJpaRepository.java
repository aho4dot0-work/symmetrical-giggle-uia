package com.ec.chat_backend.social.friend.infrastructure.repository;

import com.ec.chat_backend.social.friend.infrastructure.persistence.MuteRelationshipEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MuteRelationshipJpaRepository extends JpaRepository<MuteRelationshipEntity, String> {
    Optional<MuteRelationshipEntity> findByMuterIdAndMutedId(String muterId, String mutedId);
}
