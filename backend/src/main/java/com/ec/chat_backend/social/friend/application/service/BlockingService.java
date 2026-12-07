package com.ec.chat_backend.social.friend.application.service;

import com.ec.chat_backend.social.friend.domain.model.BlockRelationship;
import com.ec.chat_backend.social.friend.domain.repository.BlockRelationshipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

/**
 * Manages directional user-block relationships. A block is owned by the account that created it;
 * removing a block only removes that owner's record.
 */
@Service
public class BlockingService {

    /** Persistence port for directional block relationships. */
    private final BlockRelationshipRepository repository;

    /**
     * Creates the service with its block-relationship persistence port.
     * @param repository persistence port for block relationships
     */
    public BlockingService(BlockRelationshipRepository repository) {
        this.repository = repository;
    }

    /**
     * Records that one account blocks another account.
     * @param blockerId identifier of the account creating the block
     * @param blockedId identifier of the account being blocked
     * @param reason optional user-supplied reason for the block
     * @return the persisted directional block relationship
     * @throws IllegalStateException if the same directional block already exists
     */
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

    /**
     * Removes the block created by {@code blockerId} against {@code blockedId}, if present.
     * Repeating the operation when no such relationship exists has no effect.
     * @param blockerId identifier of the account that owns the block
     * @param blockedId identifier of the account previously blocked
     */
    @Transactional
    public void unblockUser(String blockerId, String blockedId) {
        repository.findByBlockerAndBlocked(blockerId, blockedId).ifPresent(existing -> {
            repository.deleteById(existing.getId());
        });
    }

    /**
     * Checks whether the first account has blocked the second account.
     * @param blockerId identifier of the account that may own the block
     * @param blockedId identifier of the account that may be blocked
     * @return {@code true} when the directional relationship exists
     */
    @Transactional(readOnly = true)
    public boolean isBlocked(String blockerId, String blockedId) {
        return repository.findByBlockerAndBlocked(blockerId, blockedId).isPresent();
    }
}
