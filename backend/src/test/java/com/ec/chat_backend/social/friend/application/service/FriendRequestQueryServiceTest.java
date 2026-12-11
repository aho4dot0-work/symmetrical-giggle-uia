package com.ec.chat_backend.social.friend.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ec.chat_backend.social.friend.domain.model.BlockRelationship;
import com.ec.chat_backend.social.friend.domain.model.MuteRelationship;
import com.ec.chat_backend.social.friend.domain.repository.BlockRelationshipRepository;
import com.ec.chat_backend.social.friend.domain.repository.FriendRequestRepository;
import com.ec.chat_backend.social.friend.domain.repository.FriendshipRepository;
import com.ec.chat_backend.social.friend.domain.repository.MuteRelationshipRepository;
import com.ec.chat_backend.social.friend.presentation.RelationshipStatusResponse;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Verifies directional block state and active mute expiry in relationship queries. */
class FriendRequestQueryServiceTest {
    private FriendRequestRepository requestRepository;
    private FriendshipRepository friendshipRepository;
    private BlockRelationshipRepository blockRepository;
    private MuteRelationshipRepository muteRepository;
    private FriendRequestQueryService service;

    @BeforeEach
    void setUp() {
        requestRepository = mock(FriendRequestRepository.class);
        friendshipRepository = mock(FriendshipRepository.class);
        blockRepository = mock(BlockRelationshipRepository.class);
        muteRepository = mock(MuteRelationshipRepository.class);
        service = new FriendRequestQueryService(
                requestRepository, friendshipRepository, blockRepository, muteRepository);
        when(friendshipRepository.existsByUserPair("viewer", "profile")).thenReturn(false);
        when(requestRepository.findPendingBetween("viewer", "profile")).thenReturn(Optional.empty());
        when(blockRepository.findByBlockerAndBlocked("viewer", "profile")).thenReturn(Optional.empty());
        when(blockRepository.findByBlockerAndBlocked("profile", "viewer")).thenReturn(Optional.empty());
        when(muteRepository.findByMuterAndMuted("viewer", "profile")).thenReturn(Optional.empty());
    }

    @Test
    void relationshipStatusIncludesDirectionalBlocksAndActiveMute() {
        Instant expiry = Instant.now().plusSeconds(3600);
        when(blockRepository.findByBlockerAndBlocked("viewer", "profile"))
                .thenReturn(Optional.of(BlockRelationship.builder()
                        .id("block-1").blockerId("viewer").blockedId("profile").build()));
        when(muteRepository.findByMuterAndMuted("viewer", "profile"))
                .thenReturn(Optional.of(MuteRelationship.builder()
                        .id("mute-1").muterId("viewer").mutedId("profile").mutedUntil(expiry).build()));

        RelationshipStatusResponse result = service.getRelationshipStatus("viewer", "profile");

        assertFalse(result.isIsFriend());
        assertTrue(result.isBlockedByCurrentUser());
        assertFalse(result.isBlockedByOtherUser());
        assertTrue(result.isMutedByCurrentUser());
        assertEquals(expiry, result.getMutedUntil());
    }

    @Test
    void relationshipStatusReportsBlockCreatedByOtherAccount() {
        when(blockRepository.findByBlockerAndBlocked("profile", "viewer"))
                .thenReturn(Optional.of(BlockRelationship.builder()
                        .id("block-2").blockerId("profile").blockedId("viewer").build()));

        RelationshipStatusResponse result = service.getRelationshipStatus("viewer", "profile");

        assertFalse(result.isBlockedByCurrentUser());
        assertTrue(result.isBlockedByOtherUser());
        assertFalse(result.isMutedByCurrentUser());
        assertNull(result.getMutedUntil());
    }

    @Test
    void expiredMuteIsNotReportedAsActive() {
        when(muteRepository.findByMuterAndMuted("viewer", "profile"))
                .thenReturn(Optional.of(MuteRelationship.builder()
                        .id("mute-expired").muterId("viewer").mutedId("profile")
                        .mutedUntil(Instant.now().minusSeconds(60)).build()));

        RelationshipStatusResponse result = service.getRelationshipStatus("viewer", "profile");

        assertFalse(result.isMutedByCurrentUser());
        assertNull(result.getMutedUntil());
    }
}
