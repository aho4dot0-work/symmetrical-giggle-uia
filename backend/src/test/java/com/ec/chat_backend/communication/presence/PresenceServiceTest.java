package com.ec.chat_backend.communication.presence;

import com.ec.chat_backend.communication.presence.application.service.PresenceService;
import com.ec.chat_backend.communication.presence.domain.model.PresenceStatus;
import com.ec.chat_backend.communication.presence.domain.model.Status;
import com.ec.chat_backend.communication.presence.domain.repository.PresenceStatusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PresenceServiceTest {

    private PresenceStatusRepository repository;
    private PresenceService service;

    @BeforeEach
    void setUp() {
        repository = mock(PresenceStatusRepository.class);
        service = new PresenceService(repository);
    }

    @Test
    void goOfflineCreatesNewPresenceWhenAbsent() {
        when(repository.findByUserId("user1")).thenReturn(Optional.empty());
        when(repository.save(any(PresenceStatus.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PresenceStatus status = service.goOffline("user1");

        assertNotNull(status);
        assertEquals(Status.OFFLINE, status.getStatus());
        assertEquals("user1", status.getUserId());
        verify(repository).save(status);
    }

    @Test
    void goOfflineUpdatesExistingPresence() {
        PresenceStatus existing = new PresenceStatus("user2");
        existing.goOnline();

        when(repository.findByUserId("user2")).thenReturn(Optional.of(existing));
        when(repository.save(any(PresenceStatus.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PresenceStatus status = service.goOffline("user2");

        assertNotNull(status);
        assertEquals(Status.OFFLINE, status.getStatus());
        verify(repository).save(existing);
    }
}
