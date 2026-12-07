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

/**
 * Exposes authenticated endpoints for creating and removing directional user blocks.
 * The blocking account is always taken from the authenticated JWT principal.
 */
@RestController
@RequestMapping("/api/v1/social/blocks")
public class BlockingController {

    /** Application service that manages block relationships. */
    private final BlockingService blockingService;

    /**
     * Creates the controller with its blocking use-case service.
     * @param blockingService service that creates, removes, and queries blocks
     */
    public BlockingController(BlockingService blockingService) {
        this.blockingService = blockingService;
    }

    /**
     * Creates a block from the authenticated account to the target in the request body.
     * @param jwt authenticated principal identifying the blocker
     * @param request target account and optional reason
     * @return HTTP 200 with the created block representation
     */
    @PostMapping
    public ResponseEntity<BlockResponse> blockUser(@AuthenticationPrincipal Jwt jwt, @RequestBody BlockRequest request) {
        String blockerId = jwt.getSubject();
        BlockRelationship result = blockingService.blockUser(blockerId, request.getBlockedId(), request.getReason());
        BlockResponse resp = new BlockResponse(result.getId(), result.getBlockerId(), result.getBlockedId(), result.getReason(), result.getCreatedAt());
        return ResponseEntity.ok(resp);
    }

    /**
     * Removes the authenticated account's block against the path account.
     * @param jwt authenticated principal identifying the blocker
     * @param blockedId account identifier to unblock
     * @return HTTP 204 after the removal operation
     */
    @DeleteMapping("/{blockedId}")
    public ResponseEntity<Void> unblockUser(@AuthenticationPrincipal Jwt jwt, @PathVariable("blockedId") String blockedId) {
        String blockerId = jwt.getSubject();
        blockingService.unblockUser(blockerId, blockedId);
        return ResponseEntity.noContent().build();
    }
}
