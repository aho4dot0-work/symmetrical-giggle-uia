package com.ec.chat_backend.social.friend.application.service;

import com.ec.chat_backend.social.friend.domain.model.FriendRequest;
import com.ec.chat_backend.social.friend.domain.model.FriendRequestStatus;
import com.ec.chat_backend.social.friend.domain.repository.FriendRequestRepository;
import com.ec.chat_backend.social.friend.domain.model.Friendship;
import com.ec.chat_backend.social.friend.domain.repository.FriendshipRepository;
import com.ec.chat_backend.social.friend.domain.repository.BlockRelationshipRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Coordinates friend-request creation and response use cases, including friendship persistence
 * and recipient notifications. Write operations execute within a transaction.
 */
@Service
public class FriendRequestApplicationService {

    /** Persistence port for friend-request aggregates and pending-request queries. */
    private final FriendRequestRepository repository;
    /** Persistence port used to prevent duplicate friendships and create accepted connections. */
    private final FriendshipRepository friendshipRepository;
    /** Persistence port used to enforce block rules in both directions. */
    private final BlockRelationshipRepository blockRelationshipRepository;
    /** Account lookup port used to resolve display names for notification content. */
    private final com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository userAccountRepository;
    /** Application service that creates notifications for friend-request events. */
    private final com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService notificationApplicationService;

    /**
     * Creates the use-case coordinator with its persistence and notification dependencies.
     * @param repository friend-request persistence port
     * @param friendshipRepository friendship persistence port
     * @param userAccountRepository account lookup port
     * @param notificationApplicationService notification creation service
     */
    public FriendRequestApplicationService(
            FriendRequestRepository repository, 
            FriendshipRepository friendshipRepository,
            BlockRelationshipRepository blockRelationshipRepository,
            com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository userAccountRepository,
            com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService notificationApplicationService) {
        this.repository = repository;
        this.friendshipRepository = friendshipRepository;
        this.blockRelationshipRepository = blockRelationshipRepository;
        this.userAccountRepository = userAccountRepository;
        this.notificationApplicationService = notificationApplicationService;
    }

    /**
     * Creates a pending request and notifies its intended receiver.
     * @param senderId account identifier of the requester
     * @param receiverId account identifier of the intended receiver
     * @param message optional message accompanying the request
     * @return the persisted pending request
     * @throws IllegalStateException if the participants are identical, already friends, or have
     *         a pending request in either direction
     */
    @Transactional
    public FriendRequest sendRequest(String senderId, String receiverId, String message) {
        if (senderId.equals(receiverId)) {
            throw new IllegalStateException("Cannot send friend request to yourself");
        }

        ensureNoBlockBetween(senderId, receiverId);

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

    /**
     * Accepts a request addressed to the acting account, creates the friendship if absent,
     * and notifies the original sender.
     * @param requestId identifier of the request to accept
     * @param actorId account identifier of the acting receiver
     * @return the persisted accepted request
     * @throws IllegalStateException if the request does not exist or the actor is not its receiver
     */
    @Transactional
    public FriendRequest accept(String requestId, String actorId) {
        FriendRequest req = repository.findById(requestId).orElseThrow(() -> new IllegalStateException("Request not found"));
        if (!req.getReceiverId().equals(actorId)) {
            throw new IllegalStateException("Not authorized to accept this request");
        }
        ensureNoBlockBetween(req.getSenderId(), req.getReceiverId());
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

    /**
     * Rejects a request addressed to the acting account.
     * @param requestId identifier of the request to reject
     * @param actorId account identifier of the acting receiver
     * @return the persisted rejected request
     * @throws IllegalStateException if the request does not exist or the actor is not its receiver
     */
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

    /**
     * Cancels a request created by the acting account.
     * @param requestId identifier of the request to cancel
     * @param actorId account identifier of the acting sender
     * @throws IllegalStateException if the request does not exist or the actor is not its sender
     */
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

    /**
     * Ensures neither participant has blocked the other account.
     * @param userA first account identifier
     * @param userB second account identifier
     * @throws IllegalStateException when a directional block exists
     */
    private void ensureNoBlockBetween(String userA, String userB) {
        boolean blockedByA = blockRelationshipRepository.findByBlockerAndBlocked(userA, userB).isPresent();
        boolean blockedByB = blockRelationshipRepository.findByBlockerAndBlocked(userB, userA).isPresent();
        if (blockedByA || blockedByB) {
            throw new IllegalStateException("Friend requests are unavailable between blocked accounts");
        }
    }

    /** @return a compact UUID string suitable for a new relationship identifier */
    private String generateId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
