package com.ec.chat_backend.collaboration.workspace.presentation;

import com.ec.chat_backend.collaboration.workspace.application.WorkspaceMentionService;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.MentionRequest;
import jakarta.validation.Valid;
import java.util.Map;
import java.util.Set;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/** Resolves mention tokens against active workspace members and role assignments. */
@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/mentions")
public class WorkspaceMentionController {
    private final WorkspaceMentionService service;

    public WorkspaceMentionController(WorkspaceMentionService service) {
        this.service = service;
    }

    @PostMapping("/resolve")
    public ResponseEntity<Map<String, Object>> resolve(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @Valid @RequestBody MentionRequest request) {
        Set<String> recipients = service.resolveForWorkspace(workspaceId, jwt.getSubject(), request.content());
        return ResponseEntity.ok(Map.of("recipientIds", recipients));
    }
}
