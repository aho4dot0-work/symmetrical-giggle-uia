package com.ec.chat_backend.social.friend.application.service;

import com.ec.chat_backend.social.friend.domain.model.FriendRequestPage;
import com.ec.chat_backend.social.friend.domain.repository.FriendRequestRepository;
import com.ec.chat_backend.social.friend.domain.repository.FriendshipRepository;
import com.ec.chat_backend.social.friend.presentation.RelationshipStatusResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles read-only queries for relationship state and incoming/outgoing pending requests.
 */
@Service
public class FriendRequestQueryService {

    /** Persistence port for pending friend-request lookup and paging. */
    private final FriendRequestRepository repository;
    /** Persistence port used to determine whether two accounts are already connected. */
    private final FriendshipRepository friendshipRepository;

    /**
     * Creates the query service with request and friendship repositories.
     * @param repository friend-request query port
     * @param friendshipRepository friendship lookup port
     */
    public FriendRequestQueryService(FriendRequestRepository repository, FriendshipRepository friendshipRepository) {
        this.repository = repository;
        this.friendshipRepository = friendshipRepository;
    }

    /**
     * Builds the current connection state between two accounts, including a pending request if found.
     * @param userId identifier of the account requesting the status
     * @param otherUserId identifier of the account being inspected
     * @return whether the accounts are friends and the pending request state and identifier, if any
     */
    @Transactional(readOnly = true)
    public RelationshipStatusResponse getRelationshipStatus(String userId, String otherUserId) {
        boolean isFriend = friendshipRepository.existsByUserPair(userId, otherUserId);
        var pendingReq = repository.findPendingBetween(userId, otherUserId);
        String status = pendingReq.map(r -> r.getStatus().name()).orElse(null);
        String id = pendingReq.map(com.ec.chat_backend.social.friend.domain.model.FriendRequest::getId).orElse(null);
        return new RelationshipStatusResponse(isFriend, status, id);
    }

    /**
     * Retrieves one page of pending requests sent by the specified account.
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
     * @param receiverId recipient account identifier
     * @param page zero-based page index
     * @param size requested page size
     * @return incoming pending requests and pagination metadata
     */
    @Transactional(readOnly = true)
    public FriendRequestPage listIncoming(String receiverId, int page, int size) {
        return repository.findByReceiverId(receiverId, page, size);
    }
}
