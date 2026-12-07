package com.ec.chat_backend.social.friend.presentation;

import com.ec.chat_backend.social.friend.application.service.FriendRequestApplicationService;
import com.ec.chat_backend.social.friend.domain.model.FriendRequest;
import com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository;
import com.ec.chat_backend.identity.user.domain.model.UserAccount;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/v1/social/friend-requests")
public class FriendRequestController {

    private final FriendRequestApplicationService service;
    private final com.ec.chat_backend.social.friend.application.service.FriendRequestQueryService queryService;
    private final UserAccountRepository userAccountRepository;
    private static final Logger log = LoggerFactory.getLogger(FriendRequestController.class);

    public FriendRequestController(FriendRequestApplicationService service, com.ec.chat_backend.social.friend.application.service.FriendRequestQueryService queryService, UserAccountRepository userAccountRepository) {
        this.service = service;
        this.queryService = queryService;
        this.userAccountRepository = userAccountRepository;
    }

    private FriendRequestDto toDto(FriendRequest request) {
        String senderEmail = "";
        String senderDisplayName = "";
        String senderProfessionalStatus = "";
        String senderAvatarUrl = "";
        
        var sender = userAccountRepository.findById(request.getSenderId());
        if (sender.isPresent()) {
            UserAccount user = sender.get();
            senderEmail = user.getPrimaryEmail();
            senderDisplayName = user.getDisplayName();
            senderProfessionalStatus = user.getProfessionalStatus();
            senderAvatarUrl = user.getAvatarUrl();
        }

        String receiverEmail = "";
        String receiverDisplayName = "";
        String receiverProfessionalStatus = "";
        String receiverAvatarUrl = "";

        var receiver = userAccountRepository.findById(request.getReceiverId());
        if (receiver.isPresent()) {
            UserAccount user = receiver.get();
            receiverEmail = user.getPrimaryEmail();
            receiverDisplayName = user.getDisplayName();
            receiverProfessionalStatus = user.getProfessionalStatus();
            receiverAvatarUrl = user.getAvatarUrl();
        }
        
        return new FriendRequestDto(request.getId(), request.getSenderId(), request.getReceiverId(), 
                request.getStatus().name(), request.getMessage(), request.getCreatedAt(), 
                senderEmail, senderDisplayName, senderProfessionalStatus, senderAvatarUrl,
                receiverEmail, receiverDisplayName, receiverProfessionalStatus, receiverAvatarUrl);
    }

    @PostMapping
    public ResponseEntity<FriendRequest> send(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SendFriendRequestRequest req) {
        String senderId = jwt.getSubject();
        try {
            FriendRequest created = service.sendRequest(senderId, req.getReceiverId(), req.getMessage());
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            log.error("Error sending friend request from {} to {}: {}", senderId, req.getReceiverId(), e.toString(), e);
            throw e;
        }
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<FriendRequest> accept(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") String id) {
        String actor = jwt.getSubject();
        FriendRequest updated = service.accept(id, actor);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<FriendRequest> reject(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") String id) {
        String actor = jwt.getSubject();
        FriendRequest updated = service.reject(id, actor);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") String id) {
        String actor = jwt.getSubject();
        service.cancel(id, actor);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/status/{userId}")
    public ResponseEntity<RelationshipStatusResponse> getStatus(@AuthenticationPrincipal Jwt jwt, @PathVariable("userId") String otherUserId) {
        String userId = jwt.getSubject();
        return ResponseEntity.ok(queryService.getRelationshipStatus(userId, otherUserId));
    }
    @GetMapping
    public ResponseEntity<FriendRequestsPageResponse> list(@AuthenticationPrincipal Jwt jwt,
                                                           @RequestParam(name = "direction", defaultValue = "incoming") String direction,
                                                           @RequestParam(name = "page", defaultValue = "0") int page,
                                                           @RequestParam(name = "size", defaultValue = "20") int size) {
        String userId = jwt.getSubject();
        com.ec.chat_backend.social.friend.domain.model.FriendRequestPage pageResult;
        if ("outgoing".equalsIgnoreCase(direction)) {
            pageResult = queryService.listOutgoing(userId, page, size);
        } else {
            pageResult = queryService.listIncoming(userId, page, size);
        }
        java.util.List<FriendRequestDto> items = pageResult.getItems().stream()
                .map(this::toDto)
                .toList();
        FriendRequestsPageResponse resp = new FriendRequestsPageResponse(items, page, size, pageResult.getTotalElements());
        return ResponseEntity.ok(resp);
    }
}
