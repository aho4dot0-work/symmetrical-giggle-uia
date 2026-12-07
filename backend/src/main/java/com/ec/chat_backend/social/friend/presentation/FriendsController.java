package com.ec.chat_backend.social.friend.presentation;

import com.ec.chat_backend.social.friend.application.service.FriendshipService;
import com.ec.chat_backend.social.friend.domain.model.Friendship;
import com.ec.chat_backend.social.friend.domain.model.FriendshipPage;
import com.ec.chat_backend.social.friend.domain.repository.FriendRequestRepository;
import com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository;
import com.ec.chat_backend.identity.user.domain.model.UserAccount;
import com.ec.chat_backend.identity.user.domain.model.UserStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.Collectors;

/**
 * Exposes authenticated friendship listing, removal, mutual-count, and suggestion endpoints.
 * Account-specific results are always scoped using the authenticated JWT subject.
 */
@RestController
@RequestMapping("/api/v1/social/friends")
public class FriendsController {

    /** Application service for friendship queries, suggestions, and removal. */
    private final FriendshipService friendshipService;
    /** Account lookup port used to enrich friendship results with profile fields. */
    private final UserAccountRepository userAccountRepository;
    /** Request lookup port used to attach pending-request metadata to suggestions. */
    private final FriendRequestRepository friendRequestRepository;

    /**
     * Creates the controller with friendship, account, and friend-request dependencies.
     * @param friendshipService friendship query and command service
     * @param userAccountRepository account lookup port
     * @param friendRequestRepository pending-request lookup port
     */
    public FriendsController(FriendshipService friendshipService, UserAccountRepository userAccountRepository, FriendRequestRepository friendRequestRepository) {
        this.friendshipService = friendshipService;
        this.userAccountRepository = userAccountRepository;
        this.friendRequestRepository = friendRequestRepository;
    }

    /**
     * Lists the authenticated account's friends and enriches each result with available profile data.
     * @param jwt authenticated principal identifying the account
     * @param page zero-based page index
     * @param size requested page size
     * @return HTTP 200 with friend items and pagination metadata
     */
    @GetMapping
    public ResponseEntity<FriendsPageResponse> list(@AuthenticationPrincipal Jwt jwt,
                                                    @RequestParam(name = "page", defaultValue = "0") int page,
                                                    @RequestParam(name = "size", defaultValue = "20") int size) {
        String userId = jwt.getSubject();
        FriendshipPage pageResult = friendshipService.listFriends(userId, page, size);
        java.util.List<FriendDto> items = pageResult.getItems().stream()
                .map(f -> {
                    String friendId = f.getUserAId().equals(userId) ? f.getUserBId() : f.getUserAId();
                    var friendUser = userAccountRepository.findById(friendId);
                    String displayName = "";
                    String email = "";
                    String avatarUrl = "";
                    String bio = "";
                    String professionalStatus = "";
                    String status = "";
                    if (friendUser.isPresent()) {
                        UserAccount user = friendUser.get();
                        displayName = user.getDisplayName();
                        email = user.getPrimaryEmail();
                        avatarUrl = user.getAvatarUrl();
                        bio = user.getBio();
                        professionalStatus = user.getProfessionalStatus();
                        status = user.getStatus() != null ? user.getStatus().name() : UserStatus.ACTIVE.name();
                    }
                    return new FriendDto(f.getId(), f.getUserAId(), f.getUserBId(), f.getCreatedAt(), friendId, displayName, email, avatarUrl, bio, professionalStatus, status, false);
                })
                .collect(Collectors.toList());
        FriendsPageResponse resp = new FriendsPageResponse(items, page, size, pageResult.getTotalElements());
        return ResponseEntity.ok(resp);
    }

    /**
     * Removes the friendship between the authenticated account and the path account.
     * @param jwt authenticated principal initiating removal
     * @param userId account identifier to remove from the connection list
     * @return HTTP 204 after the removal operation
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> removeFriend(@AuthenticationPrincipal Jwt jwt, @PathVariable("userId") String userId) {
        String requesterId = jwt.getSubject();
        friendshipService.removeFriend(requesterId, userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Counts mutual friends shared by the authenticated account and the path account.
     * @param jwt authenticated principal identifying the requester
     * @param userId account identifier to compare against
     * @return HTTP 200 with the mutual-friend count
     */
    @GetMapping("/{userId}/mutual")
    public ResponseEntity<MutualFriendsResponse> getMutualFriendsCount(@AuthenticationPrincipal Jwt jwt, @PathVariable("userId") String userId) {
        String requesterId = jwt.getSubject();
        long count = friendshipService.getMutualFriendsCount(requesterId, userId);
        MutualFriendsResponse resp = new MutualFriendsResponse(count);
        return ResponseEntity.ok(resp);
    }

    /**
     * Returns account suggestions and enriches each with pending-request and mutual-friend metadata.
     * @param jwt authenticated principal identifying the requester
     * @param limit maximum number of candidates requested
     * @return HTTP 200 with suggested account representations
     */
    @GetMapping("/suggestions")
    public ResponseEntity<java.util.List<UserSearchResultDto>> getSuggestions(@AuthenticationPrincipal Jwt jwt,
                                                                             @RequestParam(name = "limit", defaultValue = "10") int limit) {
        String userId = jwt.getSubject();
        java.util.List<UserAccount> suggestions = friendshipService.listSuggestions(userId, limit);
        java.util.List<UserSearchResultDto> dtos = suggestions.stream()
                .map(u -> {
                    var pendingReq = friendRequestRepository.findPendingBetween(userId, u.getId());
                    return new UserSearchResultDto(
                        u.getId(),
                        u.getPrimaryEmail(),
                        u.getDisplayName(),
                        u.getUsername(),
                        u.getAvatarUrl(),
                        u.getBio(),
                        u.getProfessionalStatus(),
                        u.getStatus() != null ? u.getStatus().name() : UserStatus.ACTIVE.name(),
                        u.getCreatedAt(),
                        false,
                        pendingReq.map(r -> r.getStatus().name()).orElse(null),
                        pendingReq.map(com.ec.chat_backend.social.friend.domain.model.FriendRequest::getId).orElse(null),
                        friendshipService.getMutualFriendsCount(userId, u.getId())
                    );
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
}
