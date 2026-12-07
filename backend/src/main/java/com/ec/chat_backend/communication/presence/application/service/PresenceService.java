package com.ec.chat_backend.communication.presence.application.service;

import com.ec.chat_backend.communication.presence.domain.model.PresenceStatus;
import com.ec.chat_backend.communication.presence.domain.model.Status;
import com.ec.chat_backend.communication.presence.domain.repository.PresenceStatusRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
public class PresenceService {

    private final PresenceStatusRepository repository;

    public PresenceService(PresenceStatusRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public PresenceStatus initializePresence(String userId) {
        Optional<PresenceStatus> existing = repository.findByUserId(userId);
        if (existing.isPresent()) {
            return existing.get();
        }
        
        PresenceStatus status = new PresenceStatus(userId);
        return repository.save(status);
    }

    @Transactional
    public PresenceStatus goOnline(String userId) {
        Optional<PresenceStatus> existing = repository.findByUserId(userId);
        PresenceStatus status = existing.orElseGet(() -> new PresenceStatus(userId));
        status.goOnline();
        return repository.save(status);
    }

    @Transactional
    public PresenceStatus goOffline(String userId) {
        Optional<PresenceStatus> existing = repository.findByUserId(userId);
        PresenceStatus status = existing.orElseGet(() -> new PresenceStatus(userId));
        status.goOffline();
        return repository.save(status);
    }

    @Transactional
    public PresenceStatus setAway(String userId) {
        Optional<PresenceStatus> existing = repository.findByUserId(userId);
        PresenceStatus status = existing.orElseGet(() -> new PresenceStatus(userId));
        status.setAway();
        return repository.save(status);
    }

    @Transactional
    public void updateLastSeen(String userId) {
        Optional<PresenceStatus> existing = repository.findByUserId(userId);
        if (existing.isPresent()) {
            PresenceStatus status = existing.get();
            status.updateLastSeen();
            repository.save(status);
        }
    }

    @Transactional(readOnly = true)
    public PresenceStatus getPresence(String userId) {
        return repository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Presence not found for user"));
    }

    @Transactional(readOnly = true)
    public Status getUserStatus(String userId) {
        Optional<PresenceStatus> presence = repository.findByUserId(userId);
        return presence.map(PresenceStatus::getStatus).orElse(Status.OFFLINE);
    }
}
