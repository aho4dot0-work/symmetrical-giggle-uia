package com.ec.chat_backend.social.friend.domain.repository;

import com.ec.chat_backend.social.friend.domain.model.FriendRequest;
import java.util.Optional;

public interface FriendRequestRepository {
    FriendRequest save(FriendRequest request);
    Optional<FriendRequest> findById(String id);
    com.ec.chat_backend.social.friend.domain.model.FriendRequestPage findBySenderId(String senderId, int page, int size);
    com.ec.chat_backend.social.friend.domain.model.FriendRequestPage findByReceiverId(String receiverId, int page, int size);
    Optional<FriendRequest> findPendingBetween(String userA, String userB);
}
