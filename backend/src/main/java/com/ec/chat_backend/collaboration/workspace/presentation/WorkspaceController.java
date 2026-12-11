package com.ec.chat_backend.collaboration.workspace.presentation;

import com.ec.chat_backend.collaboration.workspace.application.WorkspaceApplicationService;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.BanMemberRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.CreateInviteLinkRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.CreateRoleRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.CreateWorkspaceRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.InviteMemberRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.UpdateRoleRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.UpdateWorkspaceRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/** REST API for workspace lifecycle, membership moderation, invites, roles, and audit history. */
@RestController
@RequestMapping("/api/v1/workspaces")
public class WorkspaceController {
    private final WorkspaceApplicationService service;

    public WorkspaceController(WorkspaceApplicationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateWorkspaceRequest request) {
        return ResponseEntity.status(201).body(service.createWorkspace(jwt.getSubject(), request));
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> list(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(service.listWorkspaces(jwt.getSubject()));
    }

    @GetMapping("/{workspaceId}")
    public ResponseEntity<Map<String, Object>> get(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId) {
        return ResponseEntity.ok(service.getWorkspace(workspaceId, jwt.getSubject()));
    }

    @PatchMapping("/{workspaceId}")
    public ResponseEntity<Map<String, Object>> update(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @Valid @RequestBody UpdateWorkspaceRequest request) {
        return ResponseEntity.ok(service.updateWorkspace(workspaceId, jwt.getSubject(), request));
    }

    @GetMapping("/{workspaceId}/members")
    public ResponseEntity<List<Map<String, Object>>> listMembers(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId) {
        return ResponseEntity.ok(service.listMembers(workspaceId, jwt.getSubject()));
    }

    @PostMapping("/{workspaceId}/members/invitations")
    public ResponseEntity<Map<String, Object>> inviteMember(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @Valid @RequestBody InviteMemberRequest request) {
        return ResponseEntity.status(201).body(
                service.inviteMember(workspaceId, jwt.getSubject(), request.userId()));
    }

    @PostMapping("/{workspaceId}/members/{userId}/approve")
    public ResponseEntity<Map<String, Object>> approveMember(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String userId) {
        return ResponseEntity.ok(service.approveMember(workspaceId, jwt.getSubject(), userId));
    }

    @PostMapping("/{workspaceId}/members/{userId}/reject")
    public ResponseEntity<Void> rejectMember(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String userId) {
        service.rejectMember(workspaceId, jwt.getSubject(), userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{workspaceId}/members/{userId}")
    public ResponseEntity<Void> removeMember(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String userId) {
        service.removeMember(workspaceId, jwt.getSubject(), userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{workspaceId}/members/{userId}/ban")
    public ResponseEntity<Void> banMember(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String userId, @RequestBody(required = false) BanMemberRequest request) {
        service.banMember(workspaceId, jwt.getSubject(), userId,
                request == null ? null : request.reason(),
                request == null ? null : request.expiresAt());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{workspaceId}/members/{userId}/ban")
    public ResponseEntity<Void> unbanMember(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String userId) {
        service.unbanMember(workspaceId, jwt.getSubject(), userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{workspaceId}/bans")
    public ResponseEntity<List<Map<String, Object>>> listBans(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId) {
        return ResponseEntity.ok(service.listBans(workspaceId, jwt.getSubject()));
    }

    @PostMapping("/{workspaceId}/invites")
    public ResponseEntity<Map<String, Object>> createInviteLink(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @Valid @RequestBody CreateInviteLinkRequest request) {
        return ResponseEntity.status(201).body(
                service.createInviteLink(workspaceId, jwt.getSubject(), request));
    }

    @GetMapping("/{workspaceId}/invites")
    public ResponseEntity<List<Map<String, Object>>> listInviteLinks(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId) {
        return ResponseEntity.ok(service.listInviteLinks(workspaceId, jwt.getSubject()));
    }

    @DeleteMapping("/{workspaceId}/invites/{inviteId}")
    public ResponseEntity<Void> revokeInviteLink(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String inviteId) {
        service.revokeInviteLink(workspaceId, jwt.getSubject(), inviteId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/join/{token}")
    public ResponseEntity<Map<String, Object>> joinByInvite(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String token) {
        return ResponseEntity.ok(service.joinByInvite(jwt.getSubject(), token));
    }

    @GetMapping("/{workspaceId}/roles")
    public ResponseEntity<List<Map<String, Object>>> listRoles(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId) {
        return ResponseEntity.ok(service.listRoles(workspaceId, jwt.getSubject()));
    }

    @PostMapping("/{workspaceId}/roles")
    public ResponseEntity<Map<String, Object>> createRole(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @Valid @RequestBody CreateRoleRequest request) {
        return ResponseEntity.status(201).body(service.createRole(workspaceId, jwt.getSubject(), request));
    }

    @PatchMapping("/{workspaceId}/roles/{roleId}")
    public ResponseEntity<Map<String, Object>> updateRole(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String roleId, @Valid @RequestBody UpdateRoleRequest request) {
        return ResponseEntity.ok(service.updateRole(workspaceId, jwt.getSubject(), roleId, request));
    }

    @DeleteMapping("/{workspaceId}/roles/{roleId}")
    public ResponseEntity<Void> deleteRole(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String roleId) {
        service.deleteRole(workspaceId, jwt.getSubject(), roleId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{workspaceId}/members/{userId}/roles/{roleId}")
    public ResponseEntity<Void> assignRole(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String userId, @PathVariable String roleId) {
        service.assignRole(workspaceId, jwt.getSubject(), userId, roleId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{workspaceId}/members/{userId}/roles/{roleId}")
    public ResponseEntity<Void> removeRole(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @PathVariable String userId, @PathVariable String roleId) {
        service.removeRole(workspaceId, jwt.getSubject(), userId, roleId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{workspaceId}/audit")
    public ResponseEntity<List<Map<String, Object>>> audit(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String workspaceId,
            @RequestParam(defaultValue = "100") int limit) {
        return ResponseEntity.ok(service.listAuditEvents(workspaceId, jwt.getSubject(), limit));
    }
}
