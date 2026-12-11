package com.ec.chat_backend.collaboration.workspace.presentation;

import com.ec.chat_backend.collaboration.workspace.application.WorkspacePollApplicationService;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.CreatePollRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.VoteRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/** REST endpoints for workspace polls and voting. */
@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/polls")
public class WorkspacePollController {
    private final WorkspacePollApplicationService service;

    public WorkspacePollController(WorkspacePollApplicationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @Valid @RequestBody CreatePollRequest request) {
        return ResponseEntity.status(201).body(service.createPoll(workspaceId, jwt.getSubject(), request));
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> list(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId) {
        return ResponseEntity.ok(service.listPolls(workspaceId, jwt.getSubject()));
    }

    @PostMapping("/{pollId}/votes")
    public ResponseEntity<Map<String, Object>> vote(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String pollId, @Valid @RequestBody VoteRequest request) {
        return ResponseEntity.ok(service.vote(workspaceId, jwt.getSubject(), pollId, request));
    }

    @PostMapping("/{pollId}/close")
    public ResponseEntity<Map<String, Object>> close(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String pollId) {
        return ResponseEntity.ok(service.closePoll(workspaceId, jwt.getSubject(), pollId));
    }
}
