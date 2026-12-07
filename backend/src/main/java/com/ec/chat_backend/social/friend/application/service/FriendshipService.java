package com.ec.chat_backend.social.friend.application.service;

import com.ec.chat_backend.social.friend.domain.model.FriendshipPage;
import com.ec.chat_backend.social.friend.domain.repository.FriendshipRepository;
import com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository;
import com.ec.chat_backend.identity.user.domain.model.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Coordinates friend-list queries, connection suggestions, removals, and mutual-friend counts.
 * Removal also emits a connection-removed notification to the other account.
 */
@Service
public class FriendshipService {

    /** Persistence port for friendship relationships and mutual-connection queries. */
    private final FriendshipRepository repository;
    /** Account lookup port used to retrieve candidate users and notification display names. */
    private final UserAccountRepository userAccountRepository;
    /** Application service used to notify an account when a connection is removed. */
    private final com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService notificationApplicationService;

    /**
     * Creates the service with friendship, account, and notification dependencies.
     * @param repository friendship persistence port
     * @param userAccountRepository account lookup port
     * @param notificationApplicationService notification creation service
     */
    public FriendshipService(
            FriendshipRepository repository, 
            UserAccountRepository userAccountRepository,
            com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService notificationApplicationService) {
        this.repository = repository;
        this.userAccountRepository = userAccountRepository;
        this.notificationApplicationService = notificationApplicationService;
    }

    /**
     * Returns a limited set of accounts that are not the requester and are not already friends.
     * The current implementation searches the first 100 account records before filtering; it does
     * not rank candidates by mutual friends or interests.
     * @param userId account identifier requesting suggestions
     * @param limit maximum number of suggestions to return
     * @return candidate accounts excluding the requester and existing friends
     */
    @Transactional(readOnly = true)
    public List<UserAccount> listSuggestions(String userId, int limit) {
        // Simple suggestion: users who are not friends, excluding self
        // In a real app, this would use mutual friends or interests
        // For MVP, we'll just get some users and filter
        return userAccountRepository.searchByDisplayNameOrUsername("", 0, 100).getItems().stream()
                .filter(u -> !u.getId().equals(userId))
                .filter(u -> !repository.existsByUserPair(userId, u.getId()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a page of the specified account's friendships.
     * @param userId account identifier whose connections are requested
     * @param page zero-based page index
     * @param size requested page size
     * @return friendship page and pagination metadata
     */
    @Transactional(readOnly = true)
    public FriendshipPage listFriends(String userId, int page, int size) {
        return repository.findByUserId(userId, page, size);
    }

    /**
     * Removes the friendship between two accounts and notifies {@code userBId}.
     * @param userAId identifier of the account initiating removal
     * @param userBId identifier of the other account in the friendship
     */
    @Transactional
    public void removeFriend(String userAId, String userBId) {
        repository.deleteByUserPair(userAId, userBId);
        
        // Notify userB that userA removed them (if we want this notification)
        var userAAccount = userAccountRepository.findById(userAId).orElse(null);
        String userAName = (userAAccount != null) ? userAAccount.getDisplayName() : "Someone";
        
        notificationApplicationService.createNotification(
            userBId,
            com.ec.chat_backend.engagement.notification.domain.model.NotificationType.CONNECTION_REMOVED,
            "Connection removed",
            userAName + " removed you from their connections",
            null,
            java.util.Map.of("removedBy", userAId, "action", "VIEW_FRIENDS")
        );
    }

    /**
     * Counts accounts that are friends with both supplied accounts.
     * @param userAId first account identifier
     * @param userBId second account identifier
     * @return number of mutual friends
     */
    @Transactional(readOnly = true)
    public long getMutualFriendsCount(String userAId, String userBId) {
        return repository.countMutualFriends(userAId, userBId);
    }
}
