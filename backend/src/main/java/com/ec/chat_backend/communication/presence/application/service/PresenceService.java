package com.ec.chat_backend.communication.presence.application.service;

import com.ec.chat_backend.communication.presence.domain.model.PresenceStatus;
import com.ec.chat_backend.communication.presence.domain.model.Status;
import com.ec.chat_backend.communication.presence.domain.repository.PresenceStatusRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

/**
 * Coordinates user-presence initialization and status transitions.
 *
 * <p>Presence records are created on first transition and updated through the
 * domain model before being persisted.
 */
@Service
public class PresenceService {

    /** Persistence port for user-presence records. */
    private final PresenceStatusRepository repository;

    /**
     * Creates the service with its presence persistence dependency.
     * @param repository repository used to load and save presence records
     */
    public PresenceService(PresenceStatusRepository repository) {
        this.repository = repository;
    }

    @Transactional
    /**
     * Ensures that a presence record exists for the specified account.
     * @param userId account identifier
     * @return existing presence record or a newly persisted offline record
     */
    public PresenceStatus initializePresence(String userId) {
        Optional<PresenceStatus> existing = repository.findByUserId(userId);
        if (existing.isPresent()) {
            return existing.get();
        }
        
        PresenceStatus status = new PresenceStatus(userId);
        return repository.save(status);
    }

    @Transactional
    /**
     * Transitions the account to online, creating its presence record when absent.
     * @param userId account identifier
     * @return persisted presence state after the transition
     */
    public PresenceStatus goOnline(String userId) {
        Optional<PresenceStatus> existing = repository.findByUserId(userId);
        PresenceStatus status = existing.orElseGet(() -> new PresenceStatus(userId));
        status.goOnline();
        return repository.save(status);
    }

    @Transactional
    /**
     * Transitions the account to offline, creating its presence record when absent.
     * @param userId account identifier
     * @return persisted presence state after the transition
     */
    public PresenceStatus goOffline(String userId) {
        Optional<PresenceStatus> existing = repository.findByUserId(userId);
        PresenceStatus status = existing.orElseGet(() -> new PresenceStatus(userId));
        status.goOffline();
        return repository.save(status);
    }

    @Transactional
    /**
     * Transitions the account to away, creating its presence record when absent.
     * @param userId account identifier
     * @return persisted presence state after the transition
     */
    public PresenceStatus setAway(String userId) {
        Optional<PresenceStatus> existing = repository.findByUserId(userId);
        PresenceStatus status = existing.orElseGet(() -> new PresenceStatus(userId));
        status.setAway();
        return repository.save(status);
    }

    @Transactional
    /**
     * Updates the last-seen timestamp when a presence record already exists.
     * @param userId account identifier
     */
    public void updateLastSeen(String userId) {
        Optional<PresenceStatus> existing = repository.findByUserId(userId);
        if (existing.isPresent()) {
            PresenceStatus status = existing.get();
            status.updateLastSeen();
            repository.save(status);
        }
    }

    @Transactional(readOnly = true)
    /**
     * Retrieves the presence record for an account.
     * @param userId account identifier
     * @return current presence record
     * @throws IllegalArgumentException when no presence record exists
     */
    public PresenceStatus getPresence(String userId) {
        return repository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Presence not found for user"));
    }

    @Transactional(readOnly = true)
    /**
     * Retrieves the account's status, defaulting to offline when no record exists.
     * @param userId account identifier
     * @return current status or {@link Status#OFFLINE}
     */
    public Status getUserStatus(String userId) {
        Optional<PresenceStatus> presence = repository.findByUserId(userId);
        return presence.map(PresenceStatus::getStatus).orElse(Status.OFFLINE);
    }
}
