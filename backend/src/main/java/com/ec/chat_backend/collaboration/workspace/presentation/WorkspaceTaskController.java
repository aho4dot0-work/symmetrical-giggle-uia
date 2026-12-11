package com.ec.chat_backend.collaboration.workspace.presentation;

import com.ec.chat_backend.collaboration.workspace.application.WorkspaceTaskApplicationService;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.AssignmentTarget;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.ChecklistItemRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.ChecklistItemUpdateRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.CreateTaskRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.TaskNoteRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.TaskRelationRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.UpdateTaskRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/** REST endpoints for workspace task planning and execution. */
@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/tasks")
public class WorkspaceTaskController {
    private final WorkspaceTaskApplicationService service;

    public WorkspaceTaskController(WorkspaceTaskApplicationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @Valid @RequestBody CreateTaskRequest request) {
        return ResponseEntity.status(201).body(service.createTask(workspaceId, jwt.getSubject(), request));
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> list(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId) {
        return ResponseEntity.ok(service.listTasks(workspaceId, jwt.getSubject()));
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<Map<String, Object>> get(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String taskId) {
        return ResponseEntity.ok(service.getTask(workspaceId, jwt.getSubject(), taskId));
    }

    @PatchMapping("/{taskId}")
    public ResponseEntity<Map<String, Object>> update(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String taskId, @Valid @RequestBody UpdateTaskRequest request) {
        return ResponseEntity.ok(service.updateTask(workspaceId, jwt.getSubject(), taskId, request));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String taskId) {
        service.deleteTask(workspaceId, jwt.getSubject(), taskId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{taskId}/assignees")
    public ResponseEntity<Map<String, Object>> replaceAssignees(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String taskId, @RequestBody List<AssignmentTarget> targets) {
        return ResponseEntity.ok(service.replaceAssignees(workspaceId, jwt.getSubject(), taskId, targets));
    }

    @PostMapping("/{taskId}/checklist")
    public ResponseEntity<Map<String, Object>> addChecklistItem(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String taskId, @Valid @RequestBody ChecklistItemRequest request) {
        return ResponseEntity.status(201).body(
                service.addChecklistItem(workspaceId, jwt.getSubject(), taskId, request));
    }

    @PatchMapping("/{taskId}/checklist/{itemId}")
    public ResponseEntity<Map<String, Object>> updateChecklistItem(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String taskId, @PathVariable String itemId,
            @RequestBody ChecklistItemUpdateRequest request) {
        return ResponseEntity.ok(service.updateChecklistItem(
                workspaceId, jwt.getSubject(), taskId, itemId, request));
    }

    @PostMapping("/{taskId}/notes")
    public ResponseEntity<Map<String, Object>> addNote(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String taskId, @Valid @RequestBody TaskNoteRequest request) {
        return ResponseEntity.status(201).body(service.addTaskNote(
                workspaceId, jwt.getSubject(), taskId, request));
    }

    @PostMapping("/{taskId}/relations")
    public ResponseEntity<Map<String, Object>> addRelation(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String taskId, @Valid @RequestBody TaskRelationRequest request) {
        return ResponseEntity.status(201).body(service.addTaskRelation(
                workspaceId, jwt.getSubject(), taskId, request));
    }

    @DeleteMapping("/{taskId}/relations/{relationId}")
    public ResponseEntity<Void> deleteRelation(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String taskId, @PathVariable String relationId) {
        service.deleteTaskRelation(workspaceId, jwt.getSubject(), taskId, relationId);
        return ResponseEntity.noContent().build();
    }
}
