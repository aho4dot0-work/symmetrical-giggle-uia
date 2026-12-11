package com.ec.chat_backend.collaboration.workspace.domain.repository;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Persistence port for workspace aggregates and their collaboration resources.
 *
 * <p>Application services depend on this use-case-oriented contract. SQL, JDBC types,
 * row mapping, and locking details belong to the infrastructure adapter.
 */
public interface WorkspaceRepository {
    // Workspace lifecycle, membership, invitations, roles, and audit.
    void insertWorkspace(String id, String name, String description, String avatarUrl,
            String coverUrl, String rules, String contactInfo, String chatWallpaperUrl,
            String ownerId, String conversationId, Boolean requireMemberApproval);
    void insertOwnerMembership(String id, String workspaceId, String userId);
    List<Map<String, Object>> findWorkspacesForMember(String userId);
    int countActiveMembers(String workspaceId);
    List<Map<String, Object>> findAdministrators(String workspaceId);
    int updateWorkspaceSettings(String workspaceId, String name, String description,
            String avatarUrl, String coverUrl, String rules, String contactInfo,
            String chatWallpaperUrl, Boolean requireMemberApproval);
    List<Map<String, Object>> findMembers(String workspaceId);
    List<Map<String, Object>> findMemberRoles(String workspaceId, String userId);
    Optional<String> findMembershipStatus(String workspaceId, String userId);
    int approveMembership(String workspaceId, String userId, String approvedById);
    int rejectMembership(String workspaceId, String userId);
    int removeMembership(String workspaceId, String userId);
    void upsertBan(String id, String workspaceId, String userId, String bannedById,
            String reason, Instant expiresAt);
    int markMembershipBanned(String workspaceId, String userId);
    int revokeBan(String workspaceId, String userId);
    int markMembershipLeftAfterUnban(String workspaceId, String userId);
    void insertInviteLink(String id, String workspaceId, String tokenHash, String createdById,
            int maxUses, Instant expiresAt, boolean requireApproval);
    Optional<Map<String, Object>> findInviteForUpdateByTokenHash(String tokenHash);
    int incrementInviteUseCount(String inviteId);
    List<Map<String, Object>> findActiveBans(String workspaceId);
    List<Map<String, Object>> findInviteLinks(String workspaceId);
    int revokeInviteLink(String workspaceId, String inviteId);
    List<Map<String, Object>> findRoles(String workspaceId);
    List<String> findRolePermissions(String roleId);
    int updateRole(String workspaceId, String roleId, String name, String color, int position);
    int deleteRolePermissions(String roleId);
    Optional<String> findDefaultMemberRoleId(String workspaceId);
    int ensureDefaultRoleForMembersWithNoOtherRole(String workspaceId, String deletedRoleId,
            String defaultRoleId);
    int deleteRole(String workspaceId, String roleId);
    int countMemberRoles(String workspaceId, String userId);
    int removeMemberRole(String workspaceId, String userId, String roleId);
    List<Map<String, Object>> findAuditEvents(String workspaceId, int limit);
    Optional<Map<String, Object>> findWorkspace(String workspaceId);
    Optional<Map<String, Object>> findMembership(String workspaceId, String userId);
    void upsertMembership(String id, String workspaceId, String userId, String invitedById, String status);
    int assignRole(String workspaceId, String userId, String roleId);
    void insertRole(String id, String workspaceId, String name, String color, int position,
            boolean systemRole, String creatorId);
    void insertRolePermission(String roleId, String permission);
    List<String> findPermissions(String roleId);
    Optional<Map<String, Object>> findRoleForWorkspace(String workspaceId, String roleId);
    Optional<Map<String, Object>> findRole(String roleId);
    int countActiveMember(String workspaceId, String userId);
    int countActiveBan(String workspaceId, String userId);
    void insertAuditEvent(String workspaceId, String actorId, String action, String targetId, String details);

    // Authorization and conversation-to-workspace lookup.
    Optional<String> findOwnerId(String workspaceId);
    boolean hasPermission(String workspaceId, String userId, String permission);
    Optional<String> findWorkspaceIdByConversation(String conversationId);
    Optional<String> findConversationIdByWorkspace(String workspaceId);

    // Workspace media and stickers.
    void insertMediaAsset(String id, String workspaceId, String kind, String name,
            String storageKey, String mediaType, long fileSize, String uploadedById);
    void updateWorkspaceMediaUrl(String workspaceId, String kind, String url);
    void insertSticker(String id, String workspaceId, String name, String assetId, String createdById);
    Optional<Map<String, Object>> findWorkspaceMediaMetadata(String workspaceId);
    List<Map<String, Object>> findStickers(String workspaceId);
    Optional<Map<String, Object>> findSticker(String workspaceId, String stickerId);
    int deleteSticker(String workspaceId, String stickerId);
    int deleteMediaAsset(String workspaceId, String assetId);
    Optional<Map<String, Object>> findMediaAsset(String workspaceId, String assetId);

    // Workspace chat mentions.
    List<String> findActiveMemberIdsExcept(String workspaceId, String excludedUserId);
    boolean roleExists(String workspaceId, String roleId);
    List<String> findActiveRoleMemberIdsExcept(String workspaceId, String roleId, String excludedUserId);
    boolean activeMemberExists(String workspaceId, String userId);
    List<String> findActiveMemberIds(String workspaceId);
    List<String> findActiveRoleMemberIds(String workspaceId, String roleId);

    // Polls and votes.
    void insertPoll(String id, String workspaceId, String question, boolean multipleChoice,
            boolean anonymous, Instant closesAt, String createdById);
    void insertPollOption(String id, String pollId, String optionText, int position);
    List<Map<String, Object>> findPolls(String workspaceId);
    boolean pollOptionExists(String pollId, String optionId);
    int deleteVotesByVoter(String pollId, String voterId);
    void insertPollVote(String id, String pollId, String optionId, String voterId);
    int closePoll(String workspaceId, String pollId);
    Optional<Map<String, Object>> findPoll(String workspaceId, String pollId);
    List<Map<String, Object>> findPollOptions(String pollId, String actorId);
    List<String> findPollVoterIds(String optionId);
    boolean isPollClosed(String pollId);
    int countDistinctPollVoters(String pollId);

    // Reminders.
    void insertReminder(String id, String workspaceId, String title, String message,
            Instant remindAt, String targetType, String targetId, String createdById);
    List<Map<String, Object>> findReminders(String workspaceId);
    int cancelPendingReminder(String workspaceId, String reminderId);
    List<Map<String, Object>> claimDueReminders(int limit);
    boolean reminderTargetExists(String workspaceId, String targetType, String targetId);
    Optional<Map<String, Object>> findReminder(String workspaceId, String reminderId);
    List<String> findReminderRecipientsByRole(String workspaceId, String roleId);

    // Tasks, assignees, checklist, notes, and dependencies.
    void insertTask(String id, String workspaceId, String title, String description,
            Instant startsAt, Instant dueAt, Integer workMinutes, String createdById);
    List<Map<String, Object>> findTasks(String workspaceId);
    int updateTask(String workspaceId, String taskId, String title, String description,
            String status, String priority, Instant startsAt, Instant dueAt, Integer workMinutes);
    int deleteTask(String workspaceId, String taskId);
    void insertChecklistItem(String id, String taskId, String title, int position);
    int updateChecklistItem(String taskId, String itemId, boolean completed, String completedById, Instant completedAt);
    void insertTaskNote(String id, String taskId, String authorId, String content);
    void insertTaskRelation(String id, String taskId, String relatedTaskId, String relationType, String createdById);
    int deleteTaskRelation(String taskId, String relationId);
    int deleteTaskAssignees(String taskId);
    void insertTaskAssignee(String id, String taskId, String type, String assigneeId);
    Optional<Map<String, Object>> findTask(String workspaceId, String taskId);
    List<Map<String, Object>> findTaskChecklist(String taskId);
    List<Map<String, Object>> findTaskNotes(String taskId);
    List<Map<String, Object>> findTaskRelations(String taskId);
    List<Map<String, Object>> findTaskAssignees(String taskId);
    Map<String, Object> findTaskChecklistSummary(String taskId);
    boolean createsDependencyCycle(String taskId, String dependencyId);
}
