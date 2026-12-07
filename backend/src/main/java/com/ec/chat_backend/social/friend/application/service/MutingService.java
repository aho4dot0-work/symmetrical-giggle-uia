package com.ec.chat_backend.social.friend.application.service;

import com.ec.chat_backend.social.friend.domain.model.MuteRelationship;
import com.ec.chat_backend.social.friend.domain.repository.MuteRelationshipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Service
public class MutingService {

    private final MuteRelationshipRepository repository;

    public MutingService(MuteRelationshipRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public MuteRelationship muteUser(String muterId, String mutedId, String reason, Instant mutedUntil) {
        // Check if already muted
        repository.findByMuterAndMuted(muterId, mutedId).ifPresent(existing -> {
            throw new IllegalStateException("User is already muted");
        });
        
        MuteRelationship relationship = MuteRelationship.builder()
                .id(UUID.randomUUID().toString().replace("-", ""))
                .muterId(muterId)
                .mutedId(mutedId)
                .reason(reason)
                .mutedUntil(mutedUntil)
                .createdAt(Instant.now())
                .build();
        
        return repository.save(relationship);
    }

    @Transactional
    public void unmuteUser(String muterId, String mutedId) {
        repository.findByMuterAndMuted(muterId, mutedId).ifPresent(existing -> {
            repository.deleteById(existing.getId());
        });
    }

    @Transactional(readOnly = true)
    public boolean isMuted(String muterId, String mutedId) {
        return repository.findByMuterAndMuted(muterId, mutedId)
                .filter(m -> m.getMutedUntil() == null || m.getMutedUntil().isAfter(Instant.now()))
                .isPresent();
    }
}
