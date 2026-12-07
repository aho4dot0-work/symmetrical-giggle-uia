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

@RestController
@RequestMapping("/api/v1/social/mutes")
public class MutingController {

    private final MutingService mutingService;

    public MutingController(MutingService mutingService) {
        this.mutingService = mutingService;
    }

    @PostMapping
    public ResponseEntity<MuteResponse> muteUser(@AuthenticationPrincipal Jwt jwt, @RequestBody MuteRequest request) {
        String muterId = jwt.getSubject();
        MuteRelationship result = mutingService.muteUser(muterId, request.getMutedId(), request.getReason(), request.getMutedUntil());
        MuteResponse resp = new MuteResponse(result.getId(), result.getMuterId(), result.getMutedId(), result.getReason(), result.getMutedUntil(), result.getCreatedAt());
        return ResponseEntity.ok(resp);
    }

    @DeleteMapping("/{mutedId}")
    public ResponseEntity<Void> unmuteUser(@AuthenticationPrincipal Jwt jwt, @PathVariable("mutedId") String mutedId) {
        String muterId = jwt.getSubject();
        mutingService.unmuteUser(muterId, mutedId);
        return ResponseEntity.noContent().build();
    }
}
