package com.ec.chat_backend.collaboration.workspace.application;

import com.ec.chat_backend.api.error.NotFoundException;
import com.ec.chat_backend.collaboration.workspace.domain.model.WorkspacePermission;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.ec.chat_backend.collaboration.workspace.domain.repository.WorkspaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Resolves and authorizes member, role, and all-member mentions in workspace chat messages. */
@Service
public class WorkspaceMentionService {
    private static final Pattern MENTION_PATTERN = Pattern.compile(
            "(?<![A-Za-z0-9_])@(all|everyone|role:([A-Za-z0-9_-]+)|user:([A-Za-z0-9_-]+))\\b");

    private final WorkspaceRepository repository;
    private final WorkspaceAuthorizationService authorization;

    public WorkspaceMentionService(WorkspaceRepository repository, WorkspaceAuthorizationService authorization) {
        this.repository = repository;
        this.authorization = authorization;
    }

    @Transactional(readOnly = true)
    public Set<String> resolveRecipients(String conversationId, String senderId, String content) {
        if (content == null || content.isBlank()) {
            return Set.of();
        }
        String workspaceId = repository.findWorkspaceIdByConversation(conversationId).orElse(null);
        if (workspaceId == null) {
            return Set.of();
        }
        authorization.requireMember(workspaceId, senderId);
        Matcher matcher = MENTION_PATTERN.matcher(content);
        Set<String> recipients = new LinkedHashSet<>();
        while (matcher.find()) {
            String token = matcher.group(1);
            if ("all".equals(token) || "everyone".equals(token)) {
                authorization.requirePermission(
                        workspaceId, senderId, WorkspacePermission.MENTION_EVERYONE);
                recipients.addAll(repository.findActiveMemberIdsExcept(workspaceId, senderId));
            } else if (matcher.group(2) != null) {
                authorization.requirePermission(
                        workspaceId, senderId, WorkspacePermission.MENTION_ROLES);
                String roleId = matcher.group(2);
                if (!repository.roleExists(workspaceId, roleId)) {
                    throw new NotFoundException("WORKSPACE_ROLE_NOT_FOUND", "Mentioned workspace role was not found.");
                }
                recipients.addAll(repository.findActiveRoleMemberIdsExcept(workspaceId, roleId, senderId));
            } else {
                String userId = matcher.group(3);
                if (!repository.activeMemberExists(workspaceId, userId)) {
                    throw new NotFoundException("WORKSPACE_MEMBER_NOT_FOUND",
                            "Mentioned account is not an active workspace member.");
                }
                if (!senderId.equals(userId)) {
                    recipients.add(userId);
                }
            }
        }
        return recipients;
    }

    @Transactional(readOnly = true)
    public Set<String> resolveForWorkspace(String workspaceId, String actorId, String content) {
        authorization.requireMember(workspaceId, actorId);
        String conversationId = repository.findConversationIdByWorkspace(workspaceId)
                .orElseThrow(() -> new NotFoundException("WORKSPACE_NOT_FOUND", "Workspace was not found."));
        return resolveRecipients(conversationId, actorId, content);
    }
}
