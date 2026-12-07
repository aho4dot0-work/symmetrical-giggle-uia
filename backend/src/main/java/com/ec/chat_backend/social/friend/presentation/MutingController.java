package com.ec.chat_backend.social.friend.presentation;

import com.ec.chat_backend.social.friend.application.service.MutingService;
import com.ec.chat_backend.social.friend.domain.model.MuteRelationship;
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
 * Exposes authenticated endpoints for creating and removing directional mute relationships.
 * The muting account is derived from the authenticated JWT principal.
 */
@RestController
@RequestMapping("/api/v1/social/mutes")
public class MutingController {

    /** Application service that manages mute relationships and expiry checks. */
    private final MutingService mutingService;

    /**
     * Creates the controller with its muting use-case service.
     * @param mutingService service that creates and removes mute relationships
     */
    public MutingController(MutingService mutingService) {
        this.mutingService = mutingService;
    }

    /**
     * Creates a mute from the authenticated account to the target in the request body.
     * @param jwt authenticated principal identifying the muter
     * @param request target account, optional reason, and optional expiry instant
     * @return HTTP 200 with the created mute representation
     */
    @PostMapping
    public ResponseEntity<MuteResponse> muteUser(@AuthenticationPrincipal Jwt jwt, @RequestBody MuteRequest request) {
        String muterId = jwt.getSubject();
        MuteRelationship result = mutingService.muteUser(muterId, request.getMutedId(), request.getReason(), request.getMutedUntil());
        MuteResponse resp = new MuteResponse(result.getId(), result.getMuterId(), result.getMutedId(), result.getReason(), result.getMutedUntil(), result.getCreatedAt());
        return ResponseEntity.ok(resp);
    }

    /**
     * Removes the authenticated account's mute against the path account.
     * @param jwt authenticated principal identifying the muter
     * @param mutedId account identifier to unmute
     * @return HTTP 204 after the removal operation
     */
    @DeleteMapping("/{mutedId}")
    public ResponseEntity<Void> unmuteUser(@AuthenticationPrincipal Jwt jwt, @PathVariable("mutedId") String mutedId) {
        String muterId = jwt.getSubject();
        mutingService.unmuteUser(muterId, mutedId);
        return ResponseEntity.noContent().build();
    }
}
