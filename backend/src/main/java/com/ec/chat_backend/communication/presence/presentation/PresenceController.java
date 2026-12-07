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

/**
 * Exposes authenticated endpoints for updating and retrieving account presence.
 *
 * <p>Presence changes made by the current user use the JWT subject as the account
 * identifier; the lookup endpoint accepts a target account identifier.
 */
@RestController
@RequestMapping("/api/v1/communication/presence")
public class PresenceController {

    /** Application service that coordinates presence transitions and queries. */
    private final PresenceService presenceService;

    /**
     * Creates the controller with its presence application service.
     * @param presenceService service used to execute presence operations
     */
    public PresenceController(PresenceService presenceService) {
        this.presenceService = presenceService;
    }

    /**
     * Marks the authenticated account as online.
     * @param jwt authenticated principal whose subject identifies the account
     * @return updated presence state
     */
    @PostMapping("/online")
    public ResponseEntity<PresenceStatusDto> goOnline(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        PresenceStatus status = presenceService.goOnline(userId);
        PresenceStatusDto dto = mapToDto(status);
        return ResponseEntity.ok(dto);
    }

    /**
     * Marks the authenticated account as offline.
     * @param jwt authenticated principal whose subject identifies the account
     * @return updated presence state
     */
    @PostMapping("/offline")
    public ResponseEntity<PresenceStatusDto> goOffline(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        PresenceStatus status = presenceService.goOffline(userId);
        PresenceStatusDto dto = mapToDto(status);
        return ResponseEntity.ok(dto);
    }

    /**
     * Marks the authenticated account as away.
     * @param jwt authenticated principal whose subject identifies the account
     * @return updated presence state
     */
    @PostMapping("/away")
    public ResponseEntity<PresenceStatusDto> setAway(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        PresenceStatus status = presenceService.setAway(userId);
        PresenceStatusDto dto = mapToDto(status);
        return ResponseEntity.ok(dto);
    }

    /**
     * Applies the presence state named in the request for the authenticated account.
     * @param jwt authenticated principal whose subject identifies the account
     * @param request requested presence state
     * @return updated presence state
     */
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

    /**
     * Retrieves the presence state for the specified account.
     * @param jwt authenticated principal making the lookup
     * @param userId account identifier whose presence is requested
     * @return presence state for the requested account
     */
    @GetMapping("/{userId}")
    public ResponseEntity<PresenceStatusDto> getUserPresence(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("userId") String userId) {
        PresenceStatus status = presenceService.getPresence(userId);
        PresenceStatusDto dto = mapToDto(status);
        return ResponseEntity.ok(dto);
    }

    /**
     * Refreshes the last-seen timestamp for the authenticated account when a record exists.
     * @param jwt authenticated principal whose subject identifies the account
     * @return HTTP 200 with an empty response body
     */
    @PostMapping("/heartbeat")
    public ResponseEntity<Void> sendHeartbeat(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        presenceService.updateLastSeen(userId);
        return ResponseEntity.ok().build();
    }

    /**
     * Maps the domain presence record to its API response representation.
     * @param status domain presence record
     * @return response DTO containing account status and last-seen time
     */
    private PresenceStatusDto mapToDto(PresenceStatus status) {
        return new PresenceStatusDto(
                status.getUserId(),
                status.getStatus().name(),
                status.getLastSeenAt()
        );
    }
}
