package com.ec.chat_backend.social.friend.presentation;

import com.ec.chat_backend.social.friend.application.service.UserSearchService;
import com.ec.chat_backend.social.friend.domain.repository.FriendshipRepository;
import com.ec.chat_backend.social.friend.domain.repository.FriendRequestRepository;
import com.ec.chat_backend.social.friend.domain.model.FriendRequest;
import com.ec.chat_backend.identity.user.domain.model.UserAccount;
import com.ec.chat_backend.identity.user.domain.model.UserStatus;
import com.ec.chat_backend.identity.user.domain.model.UserSearchPage;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.Collectors;

/**
 * Exposes authenticated account search and enriches matches with connection metadata.
 * The current account is excluded from the returned result items.
 */
@RestController
@RequestMapping("/api/v1/social/users")
public class UserSearchController {

    /** Application service that searches account names and usernames. */
    private final UserSearchService userSearchService;
    /** Friendship lookup port used to mark existing connections and count mutual friends. */
    private final FriendshipRepository friendshipRepository;
    /** Pending-request lookup port used to expose relationship request metadata. */
    private final FriendRequestRepository friendRequestRepository;

    /**
     * Creates the controller with account search and relationship lookup dependencies.
     * @param userSearchService account search use-case service
     * @param friendshipRepository friendship lookup port
     * @param friendRequestRepository pending-request lookup port
     */
    public UserSearchController(UserSearchService userSearchService, FriendshipRepository friendshipRepository, FriendRequestRepository friendRequestRepository) {
        this.userSearchService = userSearchService;
        this.friendshipRepository = friendshipRepository;
        this.friendRequestRepository = friendRequestRepository;
    }

    /**
     * Searches accounts and adds friendship, pending-request, and mutual-friend metadata to each match.
     * The authenticated account is filtered from the result items.
     * @param jwt authenticated principal identifying the requester
     * @param query required display-name or username search text
     * @param page zero-based page index
     * @param size requested page size
     * @return HTTP 200 with enriched search results and pagination metadata
     */
    @GetMapping("/search")
    public ResponseEntity<UserSearchPageResponse> search(@AuthenticationPrincipal Jwt jwt,
                                                         @RequestParam("q") String query,
                                                         @RequestParam(name = "page", defaultValue = "0") int page,
                                                         @RequestParam(name = "size", defaultValue = "20") int size) {
        String authenticatedUserId = jwt.getSubject();
        UserSearchPage pageResult = userSearchService.searchUsers(query, page, size);
        java.util.List<UserSearchResultDto> items = pageResult.getItems().stream()
                .filter(u -> !u.getId().equals(authenticatedUserId))
                .map(u -> {
                    boolean isFriend = friendshipRepository.existsByUserPair(authenticatedUserId, u.getId());
                    var pendingReq = friendRequestRepository.findPendingBetween(authenticatedUserId, u.getId());
                    String requestStatus = pendingReq.map(r -> r.getStatus().name()).orElse(null);
                    String requestId = pendingReq.map(FriendRequest::getId).orElse(null);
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
                        isFriend,
                        requestStatus,
                        requestId,
                        friendshipRepository.countMutualFriends(authenticatedUserId, u.getId())
                    );
                })
                .collect(Collectors.toList());
        UserSearchPageResponse resp = new UserSearchPageResponse(items, page, size, pageResult.getTotalElements());
        return ResponseEntity.ok(resp);
    }
}
