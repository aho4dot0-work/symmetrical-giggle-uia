package com.ec.chat_backend.social.friend.application.service;

import com.ec.chat_backend.social.friend.domain.model.BlockRelationship;
import com.ec.chat_backend.social.friend.domain.repository.BlockRelationshipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Service
public class BlockingService {

    private final BlockRelationshipRepository repository;

    public BlockingService(BlockRelationshipRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public BlockRelationship blockUser(String blockerId, String blockedId, String reason) {
        // Check if already blocked
        repository.findByBlockerAndBlocked(blockerId, blockedId).ifPresent(existing -> {
            throw new IllegalStateException("User is already blocked");
        });
        
        BlockRelationship relationship = BlockRelationship.builder()
                .id(UUID.randomUUID().toString().replace("-", ""))
                .blockerId(blockerId)
                .blockedId(blockedId)
                .reason(reason)
                .createdAt(Instant.now())
                .build();
        
        return repository.save(relationship);
    }

    @Transactional
    public void unblockUser(String blockerId, String blockedId) {
        repository.findByBlockerAndBlocked(blockerId, blockedId).ifPresent(existing -> {
            repository.deleteById(existing.getId());
        });
    }

    @Transactional(readOnly = true)
    public boolean isBlocked(String blockerId, String blockedId) {
        return repository.findByBlockerAndBlocked(blockerId, blockedId).isPresent();
    }
}
