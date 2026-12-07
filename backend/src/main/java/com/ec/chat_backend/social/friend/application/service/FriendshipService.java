package com.ec.chat_backend.social.friend.application.service;

import com.ec.chat_backend.social.friend.domain.model.FriendshipPage;
import com.ec.chat_backend.social.friend.domain.repository.FriendshipRepository;
import com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository;
import com.ec.chat_backend.identity.user.domain.model.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FriendshipService {

    private final FriendshipRepository repository;
    private final UserAccountRepository userAccountRepository;
    private final com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService notificationApplicationService;

    public FriendshipService(
            FriendshipRepository repository, 
            UserAccountRepository userAccountRepository,
            com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService notificationApplicationService) {
        this.repository = repository;
        this.userAccountRepository = userAccountRepository;
        this.notificationApplicationService = notificationApplicationService;
    }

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

    @Transactional(readOnly = true)
    public FriendshipPage listFriends(String userId, int page, int size) {
        return repository.findByUserId(userId, page, size);
    }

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

    @Transactional(readOnly = true)
    public long getMutualFriendsCount(String userAId, String userBId) {
        return repository.countMutualFriends(userAId, userBId);
    }
}
