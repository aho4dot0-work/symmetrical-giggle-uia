package com.ec.chat_backend.social.friend.infrastructure.repository;

import com.ec.chat_backend.social.friend.domain.model.BlockRelationship;
import com.ec.chat_backend.social.friend.domain.repository.BlockRelationshipRepository;
import com.ec.chat_backend.social.friend.infrastructure.persistence.BlockRelationshipEntity;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class BlockRelationshipRepositoryAdapter implements BlockRelationshipRepository {

    private final BlockRelationshipJpaRepository jpaRepository;

    public BlockRelationshipRepositoryAdapter(BlockRelationshipJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public BlockRelationship save(BlockRelationship relationship) {
        BlockRelationshipEntity entity = new BlockRelationshipEntity();
        entity.setId(relationship.getId());
        entity.setBlockerId(relationship.getBlockerId());
        entity.setBlockedId(relationship.getBlockedId());
        entity.setReason(relationship.getReason());
        entity.setCreatedAt(relationship.getCreatedAt());
        BlockRelationshipEntity saved = jpaRepository.save(entity);
        relationship.setId(saved.getId());
        return relationship;
    }

    @Override
    public Optional<BlockRelationship> findById(String id) {
        return jpaRepository.findById(id).map(this::mapToDomain);
    }

    @Override
    public Optional<BlockRelationship> findByBlockerAndBlocked(String blockerId, String blockedId) {
        return jpaRepository.findByBlockerIdAndBlockedId(blockerId, blockedId).map(this::mapToDomain);
    }

    @Override
    public void deleteById(String id) {
        jpaRepository.deleteById(id);
    }

    private BlockRelationship mapToDomain(BlockRelationshipEntity entity) {
        return BlockRelationship.builder()
                .id(entity.getId())
                .blockerId(entity.getBlockerId())
                .blockedId(entity.getBlockedId())
                .reason(entity.getReason())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
