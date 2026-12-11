package com.ec.chat_backend.collaboration.workspace.presentation;

import com.ec.chat_backend.collaboration.workspace.application.WorkspaceReminderApplicationService;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.CreateReminderRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/** REST endpoints for workspace reminders. */
@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/reminders")
public class WorkspaceReminderController {
    private final WorkspaceReminderApplicationService service;

    public WorkspaceReminderController(WorkspaceReminderApplicationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @Valid @RequestBody CreateReminderRequest request) {
        return ResponseEntity.status(201).body(service.createReminder(workspaceId, jwt.getSubject(), request));
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> list(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId) {
        return ResponseEntity.ok(service.listReminders(workspaceId, jwt.getSubject()));
    }

    @DeleteMapping("/{reminderId}")
    public ResponseEntity<Void> cancel(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String reminderId) {
        service.deleteReminder(workspaceId, jwt.getSubject(), reminderId);
        return ResponseEntity.noContent().build();
    }
}
