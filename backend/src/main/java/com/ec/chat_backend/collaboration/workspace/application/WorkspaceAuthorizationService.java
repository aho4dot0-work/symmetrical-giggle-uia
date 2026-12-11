package com.ec.chat_backend.collaboration.workspace.application;

import com.ec.chat_backend.api.error.ForbiddenException;
import com.ec.chat_backend.api.error.NotFoundException;
import com.ec.chat_backend.collaboration.workspace.domain.model.WorkspacePermission;
import com.ec.chat_backend.collaboration.workspace.domain.repository.WorkspaceRepository;
import java.util.Collection;
import org.springframework.stereotype.Service;

/** Central authorization policy for workspace membership and custom-role permissions. */
@Service
public class WorkspaceAuthorizationService {
    private final WorkspaceRepository repository;

    public WorkspaceAuthorizationService(WorkspaceRepository repository) {
        this.repository = repository;
    }

    public void requireMember(String workspaceId, String userId) {
        if (ownerId(workspaceId).equals(userId)) {
            return;
        }
        if (repository.countActiveMember(workspaceId, userId) == 0) {
            throw new ForbiddenException("WORKSPACE_MEMBERSHIP_REQUIRED",
                    "Active workspace membership is required.");
        }
    }

    public void requirePermission(String workspaceId, String userId, WorkspacePermission permission) {
        if (!hasPermission(workspaceId, userId, permission)) {
            throw new ForbiddenException("WORKSPACE_PERMISSION_DENIED",
                    "The account does not have the required workspace permission.");
        }
    }

    public boolean hasPermission(String workspaceId, String userId, WorkspacePermission permission) {
        if (ownerId(workspaceId).equals(userId)) {
            return true;
        }
        return repository.hasPermission(workspaceId, userId, permission.name());
    }

    public void requireCanGrant(String workspaceId, String actorId,
            Collection<WorkspacePermission> requestedPermissions) {
        if (ownerId(workspaceId).equals(actorId)) {
            return;
        }
        for (WorkspacePermission permission : requestedPermissions) {
            if (!hasPermission(workspaceId, actorId, permission)) {
                throw new ForbiddenException("WORKSPACE_PERMISSION_ESCALATION",
                        "A role cannot grant permissions the acting account does not hold.");
            }
        }
    }

    public boolean hasPermissionForConversation(
            String conversationId, String userId, WorkspacePermission permission) {
        return repository.findWorkspaceIdByConversation(conversationId)
                .map(workspaceId -> hasPermission(workspaceId, userId, permission))
                .orElse(false);
    }

    public String ownerId(String workspaceId) {
        return repository.findOwnerId(workspaceId)
                .orElseThrow(() -> new NotFoundException("WORKSPACE_NOT_FOUND", "Workspace was not found."));
    }
}
