package com.ec.chat_backend.social.friend.application.service;

import com.ec.chat_backend.social.friend.domain.model.FriendRequest;
import com.ec.chat_backend.social.friend.domain.model.FriendRequestStatus;
import com.ec.chat_backend.social.friend.domain.repository.FriendRequestRepository;
import com.ec.chat_backend.social.friend.domain.model.Friendship;
import com.ec.chat_backend.social.friend.domain.repository.FriendshipRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FriendRequestApplicationService {

    private final FriendRequestRepository repository;
    private final FriendshipRepository friendshipRepository;
    private final com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository userAccountRepository;
    private final com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService notificationApplicationService;

    public FriendRequestApplicationService(
            FriendRequestRepository repository, 
            FriendshipRepository friendshipRepository,
            com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository userAccountRepository,
            com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService notificationApplicationService) {
        this.repository = repository;
        this.friendshipRepository = friendshipRepository;
        this.userAccountRepository = userAccountRepository;
        this.notificationApplicationService = notificationApplicationService;
    }

    @Transactional
    public FriendRequest sendRequest(String senderId, String receiverId, String message) {
        if (senderId.equals(receiverId)) {
            throw new IllegalStateException("Cannot send friend request to yourself");
        }

        // Check if already friends
        if (friendshipRepository.existsByUserPair(senderId, receiverId)) {
            throw new IllegalStateException("You are already friends with this user");
        }

        // Check if a pending request already exists in either direction
        if (repository.findPendingBetween(senderId, receiverId).isPresent()) {
            throw new IllegalStateException("A friend request is already pending between these users");
        }

        String id = generateId();
        FriendRequest req = new FriendRequest(id, senderId, receiverId, FriendRequestStatus.PENDING, message, Instant.now());
        FriendRequest saved = repository.save(req);

        // Notify receiver
        var senderAccount = userAccountRepository.findById(senderId).orElse(null);
        String senderName = (senderAccount != null) ? senderAccount.getDisplayName() : "Someone";
        
        notificationApplicationService.createNotification(
            receiverId,
            com.ec.chat_backend.engagement.notification.domain.model.NotificationType.CONNECTION_REQUEST_RECEIVED,
            "New connection request",
            senderName + " wants to connect with you",
            null,
            java.util.Map.of("requestId", saved.getId(), "senderId", senderId, "action", "VIEW_FRIEND_REQUESTS")
        );

        return saved;
    }

    @Transactional
    public FriendRequest accept(String requestId, String actorId) {
        FriendRequest req = repository.findById(requestId).orElseThrow(() -> new IllegalStateException("Request not found"));
        if (!req.getReceiverId().equals(actorId)) {
            throw new IllegalStateException("Not authorized to accept this request");
        }
        req.setStatus(FriendRequestStatus.ACCEPTED);
        req.setUpdatedAt(Instant.now());
        FriendRequest saved = repository.save(req);

        // create friendship if not exists
        String a = saved.getSenderId();
        String b = saved.getReceiverId();
        if (!friendshipRepository.existsByUserPair(a, b)) {
            // normalize ordering
            String userA = a.compareTo(b) <= 0 ? a : b;
            String userB = a.compareTo(b) <= 0 ? b : a;
            Friendship f = new Friendship(generateId(), userA, userB, Instant.now());
            friendshipRepository.save(f);
        }

        // Notify sender
        var receiverAccount = userAccountRepository.findById(actorId).orElse(null);
        String receiverName = (receiverAccount != null) ? receiverAccount.getDisplayName() : "Someone";

        notificationApplicationService.createNotification(
            saved.getSenderId(),
            com.ec.chat_backend.engagement.notification.domain.model.NotificationType.CONNECTION_REQUEST_ACCEPTED,
            "Connection request accepted",
            receiverName + " accepted your connection request",
            null,
            java.util.Map.of("requestId", saved.getId(), "receiverId", actorId, "action", "VIEW_FRIENDS")
        );

        return saved;
    }

    @Transactional
    public FriendRequest reject(String requestId, String actorId) {
        FriendRequest req = repository.findById(requestId).orElseThrow(() -> new IllegalStateException("Request not found"));
        if (!req.getReceiverId().equals(actorId)) {
            throw new IllegalStateException("Not authorized to reject this request");
        }
        req.setStatus(FriendRequestStatus.REJECTED);
        req.setUpdatedAt(Instant.now());
        return repository.save(req);
    }

    @Transactional
    public void cancel(String requestId, String actorId) {
        FriendRequest req = repository.findById(requestId).orElseThrow(() -> new IllegalStateException("Request not found"));
        if (!req.getSenderId().equals(actorId)) {
            throw new IllegalStateException("Not authorized to cancel this request");
        }
        req.setStatus(FriendRequestStatus.CANCELLED);
        req.setUpdatedAt(Instant.now());
        repository.save(req);
    }

    private String generateId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
