package com.ec.chat_backend.collaboration.workspace.application;

import com.ec.chat_backend.api.error.BadRequestException;
import com.ec.chat_backend.api.error.ConflictException;
import com.ec.chat_backend.api.error.ForbiddenException;
import com.ec.chat_backend.api.error.NotFoundException;
import com.ec.chat_backend.collaboration.workspace.domain.model.WorkspacePermission;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.CreateInviteLinkRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.CreateRoleRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.CreateWorkspaceRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.UpdateRoleRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.UpdateWorkspaceRequest;
import com.ec.chat_backend.communication.conversation.application.service.WorkspaceConversationService;
import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService;
import com.ec.chat_backend.engagement.notification.domain.model.NotificationType;
import com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import com.ec.chat_backend.collaboration.workspace.domain.repository.WorkspaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Coordinates workspace lifecycle, member moderation, invitations, settings, and custom roles. */
@Service
public class WorkspaceApplicationService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Set<WorkspacePermission> MEMBER_PERMISSIONS = EnumSet.of(
            WorkspacePermission.VIEW_WORKSPACE,
            WorkspacePermission.SEND_MESSAGES,
            WorkspacePermission.CREATE_TASKS,
            WorkspacePermission.VOTE_POLLS);

    private final WorkspaceRepository repository;
    private final WorkspaceAuthorizationService authorization;
    private final WorkspaceConversationService conversationService;
    private final UserAccountRepository userAccountRepository;
    private final NotificationApplicationService notifications;

    public WorkspaceApplicationService(
            WorkspaceRepository repository,
            WorkspaceAuthorizationService authorization,
            WorkspaceConversationService conversationService,
            UserAccountRepository userAccountRepository,
            NotificationApplicationService notifications) {
        this.repository = repository;
        this.authorization = authorization;
        this.conversationService = conversationService;
        this.userAccountRepository = userAccountRepository;
        this.notifications = notifications;
    }

    @Transactional
    public Map<String, Object> createWorkspace(String actorId, CreateWorkspaceRequest request) {
        if (userAccountRepository.findById(actorId).isEmpty()) {
            throw new NotFoundException("ACCOUNT_NOT_FOUND", "Authenticated account was not found.");
        }
        String workspaceId = newId();
        String workspaceName = request.name().trim();
        Conversation chat = conversationService.createWorkspaceConversation(
                workspaceName, request.description(), request.avatarUrl(), actorId);
        repository.insertWorkspace(workspaceId, workspaceName, request.description(), request.avatarUrl(),
                request.coverUrl(), request.rules(), request.contactInfo(), request.chatWallpaperUrl(),
                actorId, chat.getId(), request.requireMemberApproval());
        repository.insertOwnerMembership(newId(), workspaceId, actorId);

        String ownerRole = createSystemRole(workspaceId, "Owner", "#D4AF37", 100,
                EnumSet.allOf(WorkspacePermission.class), actorId);
        createSystemRole(workspaceId, "Admin", "#5865F2", 80,
                withoutOwnerOnlyPermissions(), actorId);
        createSystemRole(workspaceId, "Member", "#99AAB5", 10, MEMBER_PERMISSIONS, actorId);
        assignRoleRow(workspaceId, actorId, ownerRole);
        conversationService.updateWorkspaceMetadata(chat.getId(), workspaceName, request.description(),
                request.avatarUrl(), request.chatWallpaperUrl());
        audit(workspaceId, actorId, "WORKSPACE_CREATED", workspaceId, workspaceName);
        return getWorkspace(workspaceId, actorId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listWorkspaces(String actorId) {
        return repository.findWorkspacesForMember(actorId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getWorkspace(String workspaceId, String actorId) {
        authorization.requireMember(workspaceId, actorId);
        Map<String, Object> result = workspaceRow(workspaceId);
        result.put("memberCount", repository.countActiveMembers(workspaceId));
        result.put("administrators", repository.findAdministrators(workspaceId));
        return result;
    }

    @Transactional
    public Map<String, Object> updateWorkspace(
            String workspaceId, String actorId, UpdateWorkspaceRequest request) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.MANAGE_WORKSPACE);
        repository.updateWorkspaceSettings(workspaceId, blankToNull(request.name()), request.description(),
                request.avatarUrl(), request.coverUrl(), request.rules(), request.contactInfo(),
                request.chatWallpaperUrl(), request.requireMemberApproval());
        Map<String, Object> updatedWorkspace = workspaceRow(workspaceId);
        conversationService.updateWorkspaceMetadata(
                (String) updatedWorkspace.get("conversationId"),
                (String) updatedWorkspace.get("name"),
                (String) updatedWorkspace.get("description"),
                (String) updatedWorkspace.get("avatarUrl"),
                (String) updatedWorkspace.get("chatWallpaperUrl"));
        audit(workspaceId, actorId, "WORKSPACE_SETTINGS_UPDATED", workspaceId, "Workspace settings updated");
        return getWorkspace(workspaceId, actorId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listMembers(String workspaceId, String actorId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.VIEW_WORKSPACE);
        List<Map<String, Object>> members = repository.findMembers(workspaceId);
        for (Map<String, Object> member : members) {
            member.put("roles", repository.findMemberRoles(workspaceId, (String) member.get("userId")));
        }
        return members;
    }

    @Transactional
    public Map<String, Object> inviteMember(String workspaceId, String actorId, String targetUserId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.INVITE_MEMBERS);
        if (actorId.equals(targetUserId)) {
            throw new BadRequestException("CANNOT_INVITE_SELF", "An account cannot invite itself.");
        }
        if (userAccountRepository.findById(targetUserId).isEmpty()) {
            throw new NotFoundException("ACCOUNT_NOT_FOUND", "Target account was not found.");
        }
        ensureNotBanned(workspaceId, targetUserId);
        String existingStatus = repository.findMembershipStatus(workspaceId, targetUserId).orElse(null);
        if ("ACTIVE".equals(existingStatus) || "PENDING".equals(existingStatus)) {
            throw new ConflictException("WORKSPACE_MEMBERSHIP_EXISTS",
                    "The account is already an active member or has a pending membership.");
        }
        Map<String, Object> workspace = workspaceRow(workspaceId);
        boolean approvalRequired = Boolean.TRUE.equals(workspace.get("requireMemberApproval"));
        String status = approvalRequired ? "PENDING" : "ACTIVE";
        upsertMembership(workspaceId, targetUserId, actorId, status);
        assignDefaultMemberRole(workspaceId, targetUserId);
        if (!approvalRequired) {
            conversationService.addMember((String) workspace.get("conversationId"), targetUserId);
        }
        notifications.createNotification(targetUserId, NotificationType.WORKSPACE_INVITATION,
                "Workspace invitation", "You have been invited to " + workspace.get("name") + ".",
                null, Map.of("workspaceId", workspaceId, "status", status));
        audit(workspaceId, actorId, "MEMBER_INVITED", targetUserId, status);
        return membership(workspaceId, targetUserId);
    }

    @Transactional
    public Map<String, Object> approveMember(String workspaceId, String actorId, String targetUserId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.APPROVE_MEMBERS);
        int changed = repository.approveMembership(workspaceId, targetUserId, actorId);
        if (changed == 0) {
            throw new ConflictException("MEMBERSHIP_NOT_PENDING", "The membership is not awaiting approval.");
        }
        Map<String, Object> workspace = workspaceRow(workspaceId);
        conversationService.addMember((String) workspace.get("conversationId"), targetUserId);
        notifications.createNotification(targetUserId, NotificationType.WORKSPACE_MEMBER_APPROVAL,
                "Workspace membership approved", "Your membership in " + workspace.get("name") + " was approved.",
                null, Map.of("workspaceId", workspaceId));
        audit(workspaceId, actorId, "MEMBER_APPROVED", targetUserId, "Membership approved");
        return membership(workspaceId, targetUserId);
    }


    @Transactional
    public void rejectMember(String workspaceId, String actorId, String targetUserId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.APPROVE_MEMBERS);
        int changed = repository.rejectMembership(workspaceId, targetUserId);
        if (changed == 0) {
            throw new ConflictException("MEMBERSHIP_NOT_PENDING", "The membership is not awaiting approval.");
        }
        notifications.createNotification(targetUserId, NotificationType.WORKSPACE_MEMBER_REJECTED,
                "Workspace membership declined", "Your request to join the workspace was declined.",
                null, Map.of("workspaceId", workspaceId));
        audit(workspaceId, actorId, "MEMBER_REJECTED", targetUserId, "Membership request declined");
    }

    @Transactional
    public void removeMember(String workspaceId, String actorId, String targetUserId) {
        if (!actorId.equals(targetUserId)) {
            authorization.requirePermission(workspaceId, actorId, WorkspacePermission.KICK_MEMBERS);
        } else {
            authorization.requireMember(workspaceId, actorId);
        }
        if (authorization.ownerId(workspaceId).equals(targetUserId)) {
            throw new ForbiddenException("WORKSPACE_OWNER_PROTECTED", "The workspace owner cannot be removed.");
        }
        int changed = repository.removeMembership(workspaceId, targetUserId);
        if (changed == 0) {
            throw new NotFoundException("WORKSPACE_MEMBER_NOT_FOUND", "Workspace member was not found.");
        }
        String conversationId = (String) workspaceRow(workspaceId).get("conversationId");
        conversationService.removeMember(conversationId, targetUserId);
        audit(workspaceId, actorId, actorId.equals(targetUserId) ? "MEMBER_LEFT" : "MEMBER_REMOVED",
                targetUserId, "Membership ended");
    }

    @Transactional
    public void banMember(String workspaceId, String actorId, String targetUserId, String reason, Instant expiresAt) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.BAN_MEMBERS);
        if (actorId.equals(targetUserId)) {
            throw new BadRequestException("CANNOT_BAN_SELF", "An account cannot ban itself.");
        }
        if (authorization.ownerId(workspaceId).equals(targetUserId)) {
            throw new ForbiddenException("WORKSPACE_OWNER_PROTECTED", "The workspace owner cannot be banned.");
        }
        if (expiresAt != null && !expiresAt.isAfter(Instant.now())) {
            throw new BadRequestException("INVALID_BAN_EXPIRY", "Ban expiry must be in the future.");
        }
        if (userAccountRepository.findById(targetUserId).isEmpty()) {
            throw new NotFoundException("ACCOUNT_NOT_FOUND", "Target account was not found.");
        }
        repository.upsertBan(newId(), workspaceId, targetUserId, actorId, reason, expiresAt);
        repository.markMembershipBanned(workspaceId, targetUserId);
        String conversationId = (String) workspaceRow(workspaceId).get("conversationId");
        conversationService.removeMember(conversationId, targetUserId);
        audit(workspaceId, actorId, "MEMBER_BANNED", targetUserId, reason);
    }

    @Transactional
    public void unbanMember(String workspaceId, String actorId, String targetUserId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.BAN_MEMBERS);
        int changed = repository.revokeBan(workspaceId, targetUserId);
        if (changed == 0) {
            throw new NotFoundException("WORKSPACE_BAN_NOT_FOUND", "Active workspace ban was not found.");
        }
        repository.markMembershipLeftAfterUnban(workspaceId, targetUserId);
        audit(workspaceId, actorId, "MEMBER_UNBANNED", targetUserId, "Ban revoked");
    }

    @Transactional
    public Map<String, Object> createInviteLink(
            String workspaceId, String actorId, CreateInviteLinkRequest request) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.MANAGE_INVITES);
        if (request.maxUses() < 1) {
            throw new BadRequestException("INVALID_INVITE_LIMIT", "Invite link maxUses must be positive.");
        }
        if (request.expiresAt() != null && !request.expiresAt().isAfter(Instant.now())) {
            throw new BadRequestException("INVALID_INVITE_EXPIRY", "Invite link expiry must be in the future.");
        }
        byte[] random = new byte[32];
        RANDOM.nextBytes(random);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
        String inviteId = newId();
        Map<String, Object> workspace = workspaceRow(workspaceId);
        boolean requireApproval = request.requireApproval() == null
                ? Boolean.TRUE.equals(workspace.get("requireMemberApproval"))
                : request.requireApproval();
        repository.insertInviteLink(inviteId, workspaceId, sha256(token), actorId,
                request.maxUses(), request.expiresAt(), requireApproval);
        audit(workspaceId, actorId, "INVITE_LINK_CREATED", inviteId, "Invite link created");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", inviteId);
        result.put("token", token);
        result.put("joinPath", "/api/v1/workspaces/join/" + token);
        result.put("maxUses", request.maxUses());
        result.put("expiresAt", request.expiresAt());
        result.put("requireApproval", requireApproval);
        return result;
    }

    @Transactional
    public Map<String, Object> joinByInvite(String actorId, String token) {
        if (token == null || token.isBlank()) {
            throw new BadRequestException("INVALID_INVITE_TOKEN", "Invite token is required.");
        }
        Map<String, Object> invite = repository.findInviteForUpdateByTokenHash(sha256(token))
                .orElseThrow(() -> new NotFoundException(
                        "WORKSPACE_INVITE_NOT_FOUND", "Invite link was not found."));
        int uses = ((Number) invite.get("useCount")).intValue();
        int maxUses = ((Number) invite.get("maxUses")).intValue();
        if (uses >= maxUses) {
            throw new ConflictException("WORKSPACE_INVITE_EXHAUSTED", "Invite link has reached its use limit.");
        }
        String workspaceId = (String) invite.get("workspaceId");
        ensureNotBanned(workspaceId, actorId);
        String existingStatus = repository.findMembershipStatus(workspaceId, actorId).orElse(null);
        if ("ACTIVE".equals(existingStatus) || "PENDING".equals(existingStatus)) {
            return membership(workspaceId, actorId);
        }
        String status = Boolean.TRUE.equals(invite.get("requireApproval")) ? "PENDING" : "ACTIVE";
        upsertMembership(workspaceId, actorId, null, status);
        assignDefaultMemberRole(workspaceId, actorId);
        repository.incrementInviteUseCount((String) invite.get("id"));
        if ("ACTIVE".equals(status)) {
            String conversationId = (String) workspaceRow(workspaceId).get("conversationId");
            conversationService.addMember(conversationId, actorId);
        }
        audit(workspaceId, actorId, "INVITE_LINK_REDEEMED", (String) invite.get("id"), status);
        return membership(workspaceId, actorId);
    }


    @Transactional(readOnly = true)
    public List<Map<String, Object>> listBans(String workspaceId, String actorId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.BAN_MEMBERS);
        return repository.findActiveBans(workspaceId);
    }


    @Transactional(readOnly = true)
    public List<Map<String, Object>> listInviteLinks(String workspaceId, String actorId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.MANAGE_INVITES);
        return repository.findInviteLinks(workspaceId);
    }

    @Transactional
    public void revokeInviteLink(String workspaceId, String actorId, String inviteId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.MANAGE_INVITES);
        int changed = repository.revokeInviteLink(workspaceId, inviteId);
        if (changed == 0) {
            throw new NotFoundException("WORKSPACE_INVITE_NOT_FOUND", "Active workspace invite link was not found.");
        }
        audit(workspaceId, actorId, "INVITE_LINK_REVOKED", inviteId, "Invite link revoked");
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listRoles(String workspaceId, String actorId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.VIEW_WORKSPACE);
        List<Map<String, Object>> roles = repository.findRoles(workspaceId);
        for (Map<String, Object> role : roles) {
            role.put("permissions", repository.findRolePermissions((String) role.get("id")));
        }
        return roles;
    }

    @Transactional
    public Map<String, Object> createRole(String workspaceId, String actorId, CreateRoleRequest request) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.MANAGE_ROLES);
        Set<WorkspacePermission> permissions = request.permissions() == null
                ? Set.of() : request.permissions();
        authorization.requireCanGrant(workspaceId, actorId, permissions);
        String roleId = createCustomRole(workspaceId, request.name(), request.color(),
                request.position(), permissions, actorId);
        audit(workspaceId, actorId, "ROLE_CREATED", roleId, request.name());
        return role(roleId);
    }

    @Transactional
    public Map<String, Object> updateRole(
            String workspaceId, String actorId, String roleId, UpdateRoleRequest request) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.MANAGE_ROLES);
        Map<String, Object> existing = roleForWorkspace(workspaceId, roleId);
        if (Boolean.TRUE.equals(existing.get("systemRole"))) {
            throw new ForbiddenException("SYSTEM_ROLE_PROTECTED", "System roles cannot be modified.");
        }
        Set<WorkspacePermission> permissions = request.permissions() == null
                ? Set.of() : request.permissions();
        authorization.requireCanGrant(workspaceId, actorId, permissions);
        repository.updateRole(workspaceId, roleId, request.name().trim(), request.color(), request.position());
        repository.deleteRolePermissions(roleId);
        insertPermissions(roleId, permissions);
        audit(workspaceId, actorId, "ROLE_UPDATED", roleId, request.name());
        return role(roleId);
    }

    @Transactional
    public void deleteRole(String workspaceId, String actorId, String roleId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.MANAGE_ROLES);
        Map<String, Object> role = roleForWorkspace(workspaceId, roleId);
        if (Boolean.TRUE.equals(role.get("systemRole"))) {
            throw new ForbiddenException("SYSTEM_ROLE_PROTECTED", "System roles cannot be deleted.");
        }
        String defaultMemberRoleId = repository.findDefaultMemberRoleId(workspaceId)
                .orElseThrow(() -> new IllegalStateException("Workspace Member role is missing."));
        repository.ensureDefaultRoleForMembersWithNoOtherRole(workspaceId, roleId, defaultMemberRoleId);
        repository.deleteRole(workspaceId, roleId);
        audit(workspaceId, actorId, "ROLE_DELETED", roleId, role.get("name").toString());
    }

    @Transactional
    public void assignRole(String workspaceId, String actorId, String targetUserId, String roleId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.ASSIGN_ROLES);
        requireActiveMember(workspaceId, targetUserId);
        Map<String, Object> role = roleForWorkspace(workspaceId, roleId);
        if ("Owner".equals(role.get("name"))) {
            throw new ForbiddenException("OWNER_ROLE_PROTECTED", "The owner role cannot be assigned.");
        }
        Set<WorkspacePermission> permissions = permissions(roleId);
        authorization.requireCanGrant(workspaceId, actorId, permissions);
        assignRoleRow(workspaceId, targetUserId, roleId);
        audit(workspaceId, actorId, "ROLE_ASSIGNED", targetUserId, roleId);
    }

    @Transactional
    public void removeRole(String workspaceId, String actorId, String targetUserId, String roleId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.ASSIGN_ROLES);
        Map<String, Object> role = roleForWorkspace(workspaceId, roleId);
        if ("Owner".equals(role.get("name"))) {
            throw new ForbiddenException("OWNER_ROLE_PROTECTED", "The owner role cannot be removed.");
        }
        int assignedRoleCount = repository.countMemberRoles(workspaceId, targetUserId);
        if (assignedRoleCount <= 1) {
            throw new ConflictException("WORKSPACE_MEMBER_REQUIRES_ROLE",
                    "A member must retain at least one workspace role.");
        }
        repository.removeMemberRole(workspaceId, targetUserId, roleId);
        audit(workspaceId, actorId, "ROLE_REMOVED", targetUserId, roleId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listAuditEvents(String workspaceId, String actorId, int limit) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.VIEW_AUDIT_LOG);
        int safeLimit = Math.max(1, Math.min(limit, 200));
        return repository.findAuditEvents(workspaceId, safeLimit);
    }

    private Map<String, Object> workspaceRow(String workspaceId) {
        return repository.findWorkspace(workspaceId)
                .orElseThrow(() -> new NotFoundException(
                        "WORKSPACE_NOT_FOUND", "Workspace was not found."));
    }

    private Map<String, Object> membership(String workspaceId, String userId) {
        return repository.findMembership(workspaceId, userId)
                .orElseThrow(() -> new NotFoundException(
                        "WORKSPACE_MEMBER_NOT_FOUND", "Workspace membership was not found."));
    }

    private void upsertMembership(String workspaceId, String userId, String invitedById, String status) {
        repository.upsertMembership(newId(), workspaceId, userId, invitedById, status);
    }

    private void assignDefaultMemberRole(String workspaceId, String userId) {
        String roleId = repository.findDefaultMemberRoleId(workspaceId)
                .orElseThrow(() -> new IllegalStateException("Workspace Member role is missing."));
        assignRoleRow(workspaceId, userId, roleId);
    }

    private void assignRoleRow(String workspaceId, String userId, String roleId) {
        repository.assignRole(workspaceId, userId, roleId);
    }

    private String createSystemRole(String workspaceId, String name, String color,
            int position, Set<WorkspacePermission> permissions, String creatorId) {
        return insertRole(workspaceId, name, color, position, true, permissions, creatorId);
    }

    private String createCustomRole(String workspaceId, String name, String color,
            int position, Set<WorkspacePermission> permissions, String creatorId) {
        return insertRole(workspaceId, name, color, position, false, permissions, creatorId);
    }

    private String insertRole(String workspaceId, String name, String color, int position,
            boolean system, Set<WorkspacePermission> permissions, String creatorId) {
        String roleId = newId();
        repository.insertRole(roleId, workspaceId, name, color, position, system, creatorId);
        insertPermissions(roleId, permissions);
        return roleId;
    }

    private void insertPermissions(String roleId, Set<WorkspacePermission> permissions) {
        for (WorkspacePermission permission : permissions) {
            repository.insertRolePermission(roleId, permission.name());
        }
    }

    private Set<WorkspacePermission> permissions(String roleId) {
        List<String> values = repository.findPermissions(roleId);
        EnumSet<WorkspacePermission> result = EnumSet.noneOf(WorkspacePermission.class);
        values.forEach(value -> result.add(WorkspacePermission.valueOf(value)));
        return result;
    }

    private Map<String, Object> roleForWorkspace(String workspaceId, String roleId) {
        return repository.findRoleForWorkspace(workspaceId, roleId)
                .orElseThrow(() -> new NotFoundException(
                        "WORKSPACE_ROLE_NOT_FOUND", "Workspace role was not found."));
    }

    private Map<String, Object> role(String roleId) {
        Map<String, Object> result = repository.findRole(roleId)
                .orElseThrow(() -> new NotFoundException("WORKSPACE_ROLE_NOT_FOUND", "Workspace role was not found."));
        result.put("permissions", repository.findRolePermissions(roleId));
        return result;
    }

    private void requireActiveMember(String workspaceId, String userId) {
        if (repository.countActiveMember(workspaceId, userId) == 0) {
            throw new NotFoundException("WORKSPACE_MEMBER_NOT_FOUND", "Active workspace member was not found.");
        }
    }

    private void ensureNotBanned(String workspaceId, String userId) {
        if (repository.countActiveBan(workspaceId, userId) > 0) {
            throw new ForbiddenException("WORKSPACE_MEMBER_BANNED", "This account is banned from the workspace.");
        }
    }

    private void audit(String workspaceId, String actorId, String action, String targetId, String details) {
        repository.insertAuditEvent(workspaceId, actorId, action, targetId, details);
    }

    private Set<WorkspacePermission> withoutOwnerOnlyPermissions() {
        EnumSet<WorkspacePermission> permissions = EnumSet.allOf(WorkspacePermission.class);
        permissions.remove(WorkspacePermission.DELETE_WORKSPACE);
        permissions.remove(WorkspacePermission.TRANSFER_OWNERSHIP);
        return permissions;
    }

    private String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (Exception exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
