package com.ec.chat_backend.social.friend.infrastructure.repository;

import com.ec.chat_backend.social.friend.domain.model.MuteRelationship;
import com.ec.chat_backend.social.friend.domain.repository.MuteRelationshipRepository;
import com.ec.chat_backend.social.friend.infrastructure.persistence.MuteRelationshipEntity;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class MuteRelationshipRepositoryAdapter implements MuteRelationshipRepository {

    private final MuteRelationshipJpaRepository jpaRepository;

    public MuteRelationshipRepositoryAdapter(MuteRelationshipJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public MuteRelationship save(MuteRelationship relationship) {
        MuteRelationshipEntity entity = new MuteRelationshipEntity();
        entity.setId(relationship.getId());
        entity.setMuterId(relationship.getMuterId());
        entity.setMutedId(relationship.getMutedId());
        entity.setReason(relationship.getReason());
        entity.setMutedUntil(relationship.getMutedUntil());
        entity.setCreatedAt(relationship.getCreatedAt());
        MuteRelationshipEntity saved = jpaRepository.save(entity);
        relationship.setId(saved.getId());
        return relationship;
    }

    @Override
    public Optional<MuteRelationship> findById(String id) {
        return jpaRepository.findById(id).map(this::mapToDomain);
    }

    @Override
    public Optional<MuteRelationship> findByMuterAndMuted(String muterId, String mutedId) {
        return jpaRepository.findByMuterIdAndMutedId(muterId, mutedId).map(this::mapToDomain);
    }

    @Override
    public void deleteById(String id) {
        jpaRepository.deleteById(id);
    }

    private MuteRelationship mapToDomain(MuteRelationshipEntity entity) {
        return MuteRelationship.builder()
                .id(entity.getId())
                .muterId(entity.getMuterId())
                .mutedId(entity.getMutedId())
                .reason(entity.getReason())
                .mutedUntil(entity.getMutedUntil())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
