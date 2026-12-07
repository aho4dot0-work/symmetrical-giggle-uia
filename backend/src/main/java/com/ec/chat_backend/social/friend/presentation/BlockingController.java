package com.ec.chat_backend.social.friend.presentation;

import com.ec.chat_backend.social.friend.application.service.BlockingService;
import com.ec.chat_backend.social.friend.domain.model.BlockRelationship;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/social/blocks")
public class BlockingController {

    private final BlockingService blockingService;

    public BlockingController(BlockingService blockingService) {
        this.blockingService = blockingService;
    }

    @PostMapping
    public ResponseEntity<BlockResponse> blockUser(@AuthenticationPrincipal Jwt jwt, @RequestBody BlockRequest request) {
        String blockerId = jwt.getSubject();
        BlockRelationship result = blockingService.blockUser(blockerId, request.getBlockedId(), request.getReason());
        BlockResponse resp = new BlockResponse(result.getId(), result.getBlockerId(), result.getBlockedId(), result.getReason(), result.getCreatedAt());
        return ResponseEntity.ok(resp);
    }

    @DeleteMapping("/{blockedId}")
    public ResponseEntity<Void> unblockUser(@AuthenticationPrincipal Jwt jwt, @PathVariable("blockedId") String blockedId) {
        String blockerId = jwt.getSubject();
        blockingService.unblockUser(blockerId, blockedId);
        return ResponseEntity.noContent().build();
    }
}
