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

@RestController
@RequestMapping("/api/v1/social/friends")
public class FriendsController {

    private final FriendshipService friendshipService;
    private final UserAccountRepository userAccountRepository;
    private final FriendRequestRepository friendRequestRepository;

    public FriendsController(FriendshipService friendshipService, UserAccountRepository userAccountRepository, FriendRequestRepository friendRequestRepository) {
        this.friendshipService = friendshipService;
        this.userAccountRepository = userAccountRepository;
        this.friendRequestRepository = friendRequestRepository;
    }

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

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> removeFriend(@AuthenticationPrincipal Jwt jwt, @PathVariable("userId") String userId) {
        String requesterId = jwt.getSubject();
        friendshipService.removeFriend(requesterId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}/mutual")
    public ResponseEntity<MutualFriendsResponse> getMutualFriendsCount(@AuthenticationPrincipal Jwt jwt, @PathVariable("userId") String userId) {
        String requesterId = jwt.getSubject();
        long count = friendshipService.getMutualFriendsCount(requesterId, userId);
        MutualFriendsResponse resp = new MutualFriendsResponse(count);
        return ResponseEntity.ok(resp);
    }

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
