package com.ec.chat_backend.social.friend.application.service;

import com.ec.chat_backend.social.friend.domain.model.FriendRequestPage;
import com.ec.chat_backend.social.friend.domain.model.MuteRelationship;
import com.ec.chat_backend.social.friend.domain.repository.BlockRelationshipRepository;
import com.ec.chat_backend.social.friend.domain.repository.FriendRequestRepository;
import com.ec.chat_backend.social.friend.domain.repository.FriendshipRepository;
import com.ec.chat_backend.social.friend.domain.repository.MuteRelationshipRepository;
import com.ec.chat_backend.social.friend.presentation.RelationshipStatusResponse;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles read-only queries for friendship state, directional moderation relationships,
 * and incoming or outgoing pending requests.
 */
@Service
public class FriendRequestQueryService {
    private final FriendRequestRepository repository;
    private final FriendshipRepository friendshipRepository;
    private final BlockRelationshipRepository blockRelationshipRepository;
    private final MuteRelationshipRepository muteRelationshipRepository;

    /**
     * Creates the query service with the persistence ports required to resolve relationship state.
     *
     * @param repository friend-request query port
     * @param friendshipRepository friendship lookup port
     * @param blockRelationshipRepository directional block lookup port
     * @param muteRelationshipRepository directional mute lookup port
     */
    public FriendRequestQueryService(
            FriendRequestRepository repository,
            FriendshipRepository friendshipRepository,
            BlockRelationshipRepository blockRelationshipRepository,
            MuteRelationshipRepository muteRelationshipRepository) {
        this.repository = repository;
        this.friendshipRepository = friendshipRepository;
        this.blockRelationshipRepository = blockRelationshipRepository;
        this.muteRelationshipRepository = muteRelationshipRepository;
    }

    /**
     * Builds the relationship state from the authenticated account's perspective.
     *
     * @param userId identifier of the account requesting the status
     * @param otherUserId identifier of the account being inspected
     * @return friendship, pending request, directional block, and active mute state
     */
    @Transactional(readOnly = true)
    public RelationshipStatusResponse getRelationshipStatus(String userId, String otherUserId) {
        boolean isFriend = friendshipRepository.existsByUserPair(userId, otherUserId);
        var pendingRequest = repository.findPendingBetween(userId, otherUserId);
        String requestStatus = pendingRequest.map(request -> request.getStatus().name()).orElse(null);
        String requestId = pendingRequest
                .map(com.ec.chat_backend.social.friend.domain.model.FriendRequest::getId)
                .orElse(null);

        boolean blockedByCurrentUser = blockRelationshipRepository
                .findByBlockerAndBlocked(userId, otherUserId)
                .isPresent();
        boolean blockedByOtherUser = blockRelationshipRepository
                .findByBlockerAndBlocked(otherUserId, userId)
                .isPresent();

        Instant now = Instant.now();
        var activeMute = muteRelationshipRepository.findByMuterAndMuted(userId, otherUserId)
                .filter(mute -> mute.getMutedUntil() == null || mute.getMutedUntil().isAfter(now));
        Instant mutedUntil = activeMute.map(MuteRelationship::getMutedUntil).orElse(null);

        return new RelationshipStatusResponse(
                isFriend,
                requestStatus,
                requestId,
                blockedByCurrentUser,
                blockedByOtherUser,
                activeMute.isPresent(),
                mutedUntil);
    }

    /**
     * Retrieves one page of pending requests sent by the specified account.
     *
     * @param senderId initiating account identifier
     * @param page zero-based page index
     * @param size requested page size
     * @return outgoing pending requests and pagination metadata
     */
    @Transactional(readOnly = true)
    public FriendRequestPage listOutgoing(String senderId, int page, int size) {
        return repository.findBySenderId(senderId, page, size);
    }

    /**
     * Retrieves one page of pending requests addressed to the specified account.
     *
     * @param receiverId account identifier receiving the requests
     * @param page zero-based page index
     * @param size requested page size
     * @return incoming pending requests and pagination metadata
     */
    @Transactional(readOnly = true)
    public FriendRequestPage listIncoming(String receiverId, int page, int size) {
        return repository.findByReceiverId(receiverId, page, size);
    }
}
