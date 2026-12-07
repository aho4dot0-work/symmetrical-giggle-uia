package com.ec.chat_backend.communication.presence.presentation;

import com.ec.chat_backend.communication.presence.application.service.PresenceService;
import com.ec.chat_backend.communication.presence.domain.model.PresenceStatus;
import com.ec.chat_backend.communication.presence.domain.model.Status;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/communication/presence")
public class PresenceController {

    private final PresenceService presenceService;

    public PresenceController(PresenceService presenceService) {
        this.presenceService = presenceService;
    }

    @PostMapping("/online")
    public ResponseEntity<PresenceStatusDto> goOnline(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        PresenceStatus status = presenceService.goOnline(userId);
        PresenceStatusDto dto = mapToDto(status);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/offline")
    public ResponseEntity<PresenceStatusDto> goOffline(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        PresenceStatus status = presenceService.goOffline(userId);
        PresenceStatusDto dto = mapToDto(status);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/away")
    public ResponseEntity<PresenceStatusDto> setAway(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        PresenceStatus status = presenceService.setAway(userId);
        PresenceStatusDto dto = mapToDto(status);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/update")
    public ResponseEntity<PresenceStatusDto> updatePresence(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody PresenceUpdateRequest request) {
        String userId = jwt.getSubject();
        Status newStatus = Status.valueOf(request.getStatus().toUpperCase());
        
        PresenceStatus status;
        if (newStatus == Status.ONLINE) {
            status = presenceService.goOnline(userId);
        } else if (newStatus == Status.OFFLINE) {
            status = presenceService.goOffline(userId);
        } else {
            status = presenceService.setAway(userId);
        }
        
        PresenceStatusDto dto = mapToDto(status);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<PresenceStatusDto> getUserPresence(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("userId") String userId) {
        PresenceStatus status = presenceService.getPresence(userId);
        PresenceStatusDto dto = mapToDto(status);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/heartbeat")
    public ResponseEntity<Void> sendHeartbeat(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        presenceService.updateLastSeen(userId);
        return ResponseEntity.ok().build();
    }

    private PresenceStatusDto mapToDto(PresenceStatus status) {
        return new PresenceStatusDto(
                status.getUserId(),
                status.getStatus().name(),
                status.getLastSeenAt()
        );
    }
}
