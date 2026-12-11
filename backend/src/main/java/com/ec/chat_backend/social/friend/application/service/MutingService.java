package com.ec.chat_backend.social.friend.application.service;

import com.ec.chat_backend.social.friend.domain.model.MuteRelationship;
import com.ec.chat_backend.social.friend.domain.repository.MuteRelationshipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

/**
 * Manages directional mute relationships, including optional expiry times.
 * A mute is owned by the account that created it and is active only until its expiry instant.
 */
@Service
public class MutingService {

    /** Persistence port for directional mute relationships. */
    private final MuteRelationshipRepository repository;

    /**
     * Creates the service with its mute-relationship persistence port.
     * @param repository persistence port for mute relationships
     */
    public MutingService(MuteRelationshipRepository repository) {
        this.repository = repository;
    }

    /**
     * Creates a mute relationship from one account to another.
     * @param muterId identifier of the account creating the mute
     * @param mutedId identifier of the account being muted
     * @param reason optional user-supplied reason
     * @param mutedUntil optional expiry instant; {@code null} represents no scheduled expiry
     * @return the persisted mute relationship
     * @throws IllegalStateException if the same directional mute already exists
     */
    @Transactional
    public MuteRelationship muteUser(String muterId, String mutedId, String reason, Instant mutedUntil) {
        Instant now = Instant.now();
        repository.findByMuterAndMuted(muterId, mutedId).ifPresent(existing -> {
            boolean active = existing.getMutedUntil() == null
                    || existing.getMutedUntil().isAfter(now);
            if (active) {
                throw new IllegalStateException("User is already muted");
            }
            repository.deleteById(existing.getId());
        });

        MuteRelationship relationship = MuteRelationship.builder()
                .id(UUID.randomUUID().toString().replace("-", ""))
                .muterId(muterId)
                .mutedId(mutedId)
                .reason(reason)
                .mutedUntil(mutedUntil)
                .createdAt(now)
                .build();
        
        return repository.save(relationship);
    }

    /**
     * Removes the mute owned by {@code muterId} against {@code mutedId}, if present.
     * Repeating the operation when no matching relationship exists has no effect.
     * @param muterId identifier of the account that owns the mute
     * @param mutedId identifier of the account previously muted
     */
    @Transactional
    public void unmuteUser(String muterId, String mutedId) {
        repository.findByMuterAndMuted(muterId, mutedId).ifPresent(existing -> {
            repository.deleteById(existing.getId());
        });
    }

    /**
     * Checks whether a mute exists and has not expired at the current instant.
     * @param muterId identifier of the account that may own the mute
     * @param mutedId identifier of the account that may be muted
     * @return {@code true} when the relationship exists and is unexpired or has no expiry
     */
    @Transactional(readOnly = true)
    public boolean isMuted(String muterId, String mutedId) {
        return repository.findByMuterAndMuted(muterId, mutedId)
                .filter(m -> m.getMutedUntil() == null || m.getMutedUntil().isAfter(Instant.now()))
                .isPresent();
    }
}
