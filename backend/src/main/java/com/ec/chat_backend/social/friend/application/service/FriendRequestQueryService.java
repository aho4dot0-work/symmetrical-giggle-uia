package com.ec.chat_backend.social.friend.application.service;

import com.ec.chat_backend.social.friend.domain.model.FriendRequestPage;
import com.ec.chat_backend.social.friend.domain.repository.FriendRequestRepository;
import com.ec.chat_backend.social.friend.domain.repository.FriendshipRepository;
import com.ec.chat_backend.social.friend.presentation.RelationshipStatusResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FriendRequestQueryService {

    private final FriendRequestRepository repository;
    private final FriendshipRepository friendshipRepository;

    public FriendRequestQueryService(FriendRequestRepository repository, FriendshipRepository friendshipRepository) {
        this.repository = repository;
        this.friendshipRepository = friendshipRepository;
    }

    @Transactional(readOnly = true)
    public RelationshipStatusResponse getRelationshipStatus(String userId, String otherUserId) {
        boolean isFriend = friendshipRepository.existsByUserPair(userId, otherUserId);
        var pendingReq = repository.findPendingBetween(userId, otherUserId);
        String status = pendingReq.map(r -> r.getStatus().name()).orElse(null);
        String id = pendingReq.map(com.ec.chat_backend.social.friend.domain.model.FriendRequest::getId).orElse(null);
        return new RelationshipStatusResponse(isFriend, status, id);
    }

    @Transactional(readOnly = true)
    public FriendRequestPage listOutgoing(String senderId, int page, int size) {
        return repository.findBySenderId(senderId, page, size);
    }

    @Transactional(readOnly = true)
    public FriendRequestPage listIncoming(String receiverId, int page, int size) {
        return repository.findByReceiverId(receiverId, page, size);
    }
}
