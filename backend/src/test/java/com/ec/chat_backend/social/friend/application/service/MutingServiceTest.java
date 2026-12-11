package com.ec.chat_backend.social.friend.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ec.chat_backend.social.friend.domain.model.MuteRelationship;
import com.ec.chat_backend.social.friend.domain.repository.MuteRelationshipRepository;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Verifies mute creation when a previous relationship is active or expired. */
class MutingServiceTest {
    private MuteRelationshipRepository repository;
    private MutingService service;

    @BeforeEach
    void setUp() {
        repository = mock(MuteRelationshipRepository.class);
        service = new MutingService(repository);
    }

    @Test
    void muteUserReplacesAnExpiredRelationship() {
        MuteRelationship expired = MuteRelationship.builder()
                .id("expired-mute")
                .muterId("muter")
                .mutedId("muted")
                .mutedUntil(Instant.now().minusSeconds(60))
                .build();
        Instant newExpiry = Instant.now().plusSeconds(3600);
        when(repository.findByMuterAndMuted("muter", "muted")).thenReturn(Optional.of(expired));
        when(repository.save(any(MuteRelationship.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MuteRelationship result = service.muteUser("muter", "muted", null, newExpiry);

        verify(repository).deleteById("expired-mute");
        verify(repository).save(any(MuteRelationship.class));
        assertEquals(newExpiry, result.getMutedUntil());
    }

    @Test
    void muteUserRejectsAnExistingActiveRelationship() {
        MuteRelationship active = MuteRelationship.builder()
                .id("active-mute")
                .muterId("muter")
                .mutedId("muted")
                .mutedUntil(Instant.now().plusSeconds(3600))
                .build();
        when(repository.findByMuterAndMuted("muter", "muted")).thenReturn(Optional.of(active));

        assertThrows(IllegalStateException.class,
                () -> service.muteUser("muter", "muted", null, Instant.now().plusSeconds(7200)));

        verify(repository, never()).deleteById("active-mute");
        verify(repository, never()).save(any(MuteRelationship.class));
    }
}
