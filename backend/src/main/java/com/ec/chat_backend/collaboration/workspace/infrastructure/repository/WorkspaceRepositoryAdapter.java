package com.ec.chat_backend.collaboration.workspace.infrastructure.repository;

import com.ec.chat_backend.collaboration.workspace.domain.repository.WorkspaceRepository;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * JDBC adapter for workspace persistence operations.
 *
 * <p>This is the only Workspace component that owns SQL, JDBC APIs, and relational row mapping.
 * Application services use the domain persistence port and retain transaction orchestration.
 */
@Component
public class WorkspaceRepositoryAdapter implements WorkspaceRepository {
    private final JdbcTemplate jdbc;

    public WorkspaceRepositoryAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void insertWorkspace(String id, String name, String description, String avatarUrl,
            String coverUrl, String rules, String contactInfo, String chatWallpaperUrl,
            String ownerId, String conversationId, Boolean requireMemberApproval) {
        jdbc.update("""
                INSERT INTO workspaces
                    (id, name, description, avatar_url, cover_url, rules, contact_info,
                     chat_wallpaper_url, owner_id, conversation_id, require_member_approval,
                     created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, now(), now())
                """, id, name, description, avatarUrl, coverUrl, rules, contactInfo,
                chatWallpaperUrl, ownerId, conversationId, requireMemberApproval);
    }

    @Override
    public void insertOwnerMembership(String id, String workspaceId, String userId) {
        jdbc.update("""
                INSERT INTO workspace_members
                    (id, workspace_id, user_id, status, invited_by_id, joined_at, created_at, updated_at)
                VALUES (?, ?, ?, 'ACTIVE', ?, now(), now(), now())
                """, id, workspaceId, userId, userId);
    }

    @Override
    public List<Map<String, Object>> findWorkspacesForMember(String userId) {
        return jdbc.queryForList("""
                SELECT w.id, w.name, w.description, w.avatar_url AS "avatarUrl",
                       w.cover_url AS "coverUrl", w.owner_id AS "ownerId",
                       w.conversation_id AS "conversationId", w.created_at AS "createdAt",
                       (SELECT COUNT(*) FROM workspace_members m
                        WHERE m.workspace_id = w.id AND m.status = 'ACTIVE') AS "memberCount"
                FROM workspaces w
                JOIN workspace_members m ON m.workspace_id = w.id
                WHERE m.user_id = ? AND m.status = 'ACTIVE'
                ORDER BY w.updated_at DESC
                """, userId);
    }

    @Override
    public int countActiveMembers(String workspaceId) {
        return count("SELECT COUNT(*) FROM workspace_members WHERE workspace_id = ? AND status = 'ACTIVE'",
                workspaceId);
    }

    @Override
    public List<Map<String, Object>> findAdministrators(String workspaceId) {
        return jdbc.queryForList("""
                SELECT DISTINCT u.id AS "userId", u.display_name AS "displayName",
                       u.username, u.avatar_url AS "avatarUrl"
                FROM workspace_members m
                JOIN user_accounts u ON u.id = m.user_id
                JOIN workspace_member_roles mr
                  ON mr.workspace_id = m.workspace_id AND mr.user_id = m.user_id
                JOIN workspace_role_permissions rp ON rp.role_id = mr.role_id
                WHERE m.workspace_id = ? AND m.status = 'ACTIVE'
                  AND rp.permission = 'MANAGE_WORKSPACE'
                ORDER BY u.display_name
                """, workspaceId);
    }

    @Override
    public int updateWorkspaceSettings(String workspaceId, String name, String description,
            String avatarUrl, String coverUrl, String rules, String contactInfo,
            String chatWallpaperUrl, Boolean requireMemberApproval) {
        return jdbc.update("""
                UPDATE workspaces SET
                    name = COALESCE(?, name),
                    description = COALESCE(?, description),
                    avatar_url = COALESCE(?, avatar_url),
                    cover_url = COALESCE(?, cover_url),
                    rules = COALESCE(?, rules),
                    contact_info = COALESCE(?, contact_info),
                    chat_wallpaper_url = COALESCE(?, chat_wallpaper_url),
                    require_member_approval = COALESCE(?, require_member_approval),
                    updated_at = now()
                WHERE id = ?
                """, name, description, avatarUrl, coverUrl, rules, contactInfo,
                chatWallpaperUrl, requireMemberApproval, workspaceId);
    }

    @Override
    public List<Map<String, Object>> findMembers(String workspaceId) {
        return jdbc.queryForList("""
                SELECT m.user_id AS "userId", u.display_name AS "displayName",
                       u.username, u.avatar_url AS "avatarUrl", m.status,
                       m.joined_at AS "joinedAt", m.created_at AS "createdAt"
                FROM workspace_members m
                JOIN user_accounts u ON u.id = m.user_id
                WHERE m.workspace_id = ?
                ORDER BY CASE m.status WHEN 'ACTIVE' THEN 0 WHEN 'PENDING' THEN 1 ELSE 2 END,
                         u.display_name
                """, workspaceId);
    }

    @Override
    public List<Map<String, Object>> findMemberRoles(String workspaceId, String userId) {
        return jdbc.queryForList("""
                SELECT r.id, r.name, r.color, r.position
                FROM workspace_member_roles mr
                JOIN workspace_roles r ON r.id = mr.role_id
                WHERE mr.workspace_id = ? AND mr.user_id = ?
                ORDER BY r.position DESC, r.name
                """, workspaceId, userId);
    }

    @Override
    public Optional<String> findMembershipStatus(String workspaceId, String userId) {
        return queryString("""
                SELECT status FROM workspace_members WHERE workspace_id = ? AND user_id = ?
                """, workspaceId, userId);
    }

    @Override
    public int approveMembership(String workspaceId, String userId, String approvedById) {
        return jdbc.update("""
                UPDATE workspace_members
                SET status = 'ACTIVE', approved_by_id = ?, joined_at = COALESCE(joined_at, now()), updated_at = now()
                WHERE workspace_id = ? AND user_id = ? AND status = 'PENDING'
                """, approvedById, workspaceId, userId);
    }

    @Override
    public int rejectMembership(String workspaceId, String userId) {
        return jdbc.update("""
                UPDATE workspace_members SET status = 'LEFT', updated_at = now()
                WHERE workspace_id = ? AND user_id = ? AND status = 'PENDING'
                """, workspaceId, userId);
    }

    @Override
    public int removeMembership(String workspaceId, String userId) {
        return jdbc.update("""
                UPDATE workspace_members SET status = 'LEFT', updated_at = now()
                WHERE workspace_id = ? AND user_id = ? AND status IN ('ACTIVE', 'PENDING', 'SUSPENDED')
                """, workspaceId, userId);
    }

    @Override
    public void upsertBan(String id, String workspaceId, String userId, String bannedById,
            String reason, Instant expiresAt) {
        jdbc.update("""
                INSERT INTO workspace_bans (id, workspace_id, user_id, banned_by_id, reason, expires_at, created_at)
                VALUES (?, ?, ?, ?, ?, ?, now())
                ON CONFLICT (workspace_id, user_id)
                DO UPDATE SET banned_by_id = EXCLUDED.banned_by_id, reason = EXCLUDED.reason,
                              expires_at = EXCLUDED.expires_at, revoked_at = NULL, created_at = now()
                """, id, workspaceId, userId, bannedById, reason, timestamp(expiresAt));
    }

    @Override
    public int markMembershipBanned(String workspaceId, String userId) {
        return jdbc.update("""
                UPDATE workspace_members SET status = 'BANNED', updated_at = now()
                WHERE workspace_id = ? AND user_id = ?
                """, workspaceId, userId);
    }

    @Override
    public int revokeBan(String workspaceId, String userId) {
        return jdbc.update("""
                UPDATE workspace_bans SET revoked_at = now()
                WHERE workspace_id = ? AND user_id = ? AND revoked_at IS NULL
                """, workspaceId, userId);
    }

    @Override
    public int markMembershipLeftAfterUnban(String workspaceId, String userId) {
        return jdbc.update("""
                UPDATE workspace_members SET status = 'LEFT', updated_at = now()
                WHERE workspace_id = ? AND user_id = ? AND status = 'BANNED'
                """, workspaceId, userId);
    }

    @Override
    public void insertInviteLink(String id, String workspaceId, String tokenHash, String createdById,
            int maxUses, Instant expiresAt, boolean requireApproval) {
        jdbc.update("""
                INSERT INTO workspace_invite_links
                    (id, workspace_id, token_hash, created_by_id, max_uses, use_count,
                     expires_at, require_approval, created_at)
                VALUES (?, ?, ?, ?, ?, 0, ?, ?, now())
                """, id, workspaceId, tokenHash, createdById, maxUses, timestamp(expiresAt), requireApproval);
    }

    @Override
    public Optional<Map<String, Object>> findInviteForUpdateByTokenHash(String tokenHash) {
        return queryMap("""
                SELECT id, workspace_id AS "workspaceId", max_uses AS "maxUses",
                       use_count AS "useCount", expires_at AS "expiresAt",
                       require_approval AS "requireApproval"
                FROM workspace_invite_links
                WHERE token_hash = ? AND revoked_at IS NULL
                  AND (expires_at IS NULL OR expires_at > now())
                FOR UPDATE
                """, tokenHash);
    }

    @Override
    public int incrementInviteUseCount(String inviteId) {
        return jdbc.update("UPDATE workspace_invite_links SET use_count = use_count + 1 WHERE id = ?",
                inviteId);
    }

    @Override
    public List<Map<String, Object>> findActiveBans(String workspaceId) {
        return jdbc.queryForList("""
                SELECT b.user_id AS "userId", u.display_name AS "displayName",
                       b.banned_by_id AS "bannedById", b.reason,
                       b.expires_at AS "expiresAt", b.created_at AS "createdAt",
                       b.revoked_at AS "revokedAt"
                FROM workspace_bans b
                JOIN user_accounts u ON u.id = b.user_id
                WHERE b.workspace_id = ? AND b.revoked_at IS NULL
                  AND (b.expires_at IS NULL OR b.expires_at > now())
                ORDER BY b.created_at DESC
                """, workspaceId);
    }

    @Override
    public List<Map<String, Object>> findInviteLinks(String workspaceId) {
        return jdbc.queryForList("""
                SELECT id, max_uses AS "maxUses", use_count AS "useCount",
                       expires_at AS "expiresAt", require_approval AS "requireApproval",
                       revoked_at AS "revokedAt", created_at AS "createdAt"
                FROM workspace_invite_links WHERE workspace_id = ?
                ORDER BY created_at DESC
                """, workspaceId);
    }

    @Override
    public int revokeInviteLink(String workspaceId, String inviteId) {
        return jdbc.update("""
                UPDATE workspace_invite_links SET revoked_at = now()
                WHERE workspace_id = ? AND id = ? AND revoked_at IS NULL
                """, workspaceId, inviteId);
    }

    @Override
    public List<Map<String, Object>> findRoles(String workspaceId) {
        return jdbc.queryForList("""
                SELECT id, name, color, position, is_system AS "systemRole"
                FROM workspace_roles WHERE workspace_id = ?
                ORDER BY position DESC, name
                """, workspaceId);
    }

    @Override
    public List<String> findRolePermissions(String roleId) {
        return jdbc.queryForList(
                "SELECT permission FROM workspace_role_permissions WHERE role_id = ? ORDER BY permission",
                String.class, roleId);
    }

    @Override
    public int updateRole(String workspaceId, String roleId, String name, String color, int position) {
        return jdbc.update("""
                UPDATE workspace_roles SET name = ?, color = ?, position = ?, updated_at = now()
                WHERE id = ? AND workspace_id = ?
                """, name, color, position, roleId, workspaceId);
    }

    @Override
    public int deleteRolePermissions(String roleId) {
        return jdbc.update("DELETE FROM workspace_role_permissions WHERE role_id = ?", roleId);
    }

    @Override
    public Optional<String> findDefaultMemberRoleId(String workspaceId) {
        return queryString("""
                SELECT id FROM workspace_roles WHERE workspace_id = ? AND name = 'Member'
                """, workspaceId);
    }

    @Override
    public int ensureDefaultRoleForMembersWithNoOtherRole(String workspaceId, String deletedRoleId,
            String defaultRoleId) {
        return jdbc.update("""
                INSERT INTO workspace_member_roles (workspace_id, user_id, role_id)
                SELECT mr.workspace_id, mr.user_id, ?
                FROM workspace_member_roles mr
                WHERE mr.workspace_id = ? AND mr.role_id = ?
                  AND NOT EXISTS (
                      SELECT 1 FROM workspace_member_roles other
                      WHERE other.workspace_id = mr.workspace_id
                        AND other.user_id = mr.user_id AND other.role_id <> ?
                  )
                ON CONFLICT DO NOTHING
                """, defaultRoleId, workspaceId, deletedRoleId, deletedRoleId);
    }

    @Override
    public int deleteRole(String workspaceId, String roleId) {
        return jdbc.update("DELETE FROM workspace_roles WHERE id = ? AND workspace_id = ?",
                roleId, workspaceId);
    }

    @Override
    public int countMemberRoles(String workspaceId, String userId) {
        return count("""
                SELECT COUNT(*) FROM workspace_member_roles
                WHERE workspace_id = ? AND user_id = ?
                """, workspaceId, userId);
    }

    @Override
    public int removeMemberRole(String workspaceId, String userId, String roleId) {
        return jdbc.update("""
                DELETE FROM workspace_member_roles
                WHERE workspace_id = ? AND user_id = ? AND role_id = ?
                """, workspaceId, userId, roleId);
    }

    @Override
    public List<Map<String, Object>> findAuditEvents(String workspaceId, int limit) {
        return jdbc.queryForList("""
                SELECT id, actor_id AS "actorId", action, target_id AS "targetId",
                       details, created_at AS "createdAt"
                FROM workspace_audit_events
                WHERE workspace_id = ? ORDER BY created_at DESC LIMIT ?
                """, workspaceId, limit);
    }

    @Override
    public Optional<Map<String, Object>> findWorkspace(String workspaceId) {
        return queryMap("""
                SELECT id, name, description, avatar_url AS "avatarUrl",
                       cover_url AS "coverUrl", rules, contact_info AS "contactInfo",
                       chat_wallpaper_url AS "chatWallpaperUrl", owner_id AS "ownerId",
                       conversation_id AS "conversationId",
                       require_member_approval AS "requireMemberApproval",
                       created_at AS "createdAt", updated_at AS "updatedAt"
                FROM workspaces WHERE id = ?
                """, workspaceId);
    }

    @Override
    public Optional<Map<String, Object>> findMembership(String workspaceId, String userId) {
        return queryMap("""
                SELECT workspace_id AS "workspaceId", user_id AS "userId", status,
                       joined_at AS "joinedAt", invited_by_id AS "invitedById"
                FROM workspace_members WHERE workspace_id = ? AND user_id = ?
                """, workspaceId, userId);
    }

    @Override
    public void upsertMembership(String id, String workspaceId, String userId, String invitedById, String status) {
        jdbc.update("""
                INSERT INTO workspace_members
                    (id, workspace_id, user_id, status, invited_by_id, joined_at, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, CASE WHEN ? = 'ACTIVE' THEN now() ELSE NULL END, now(), now())
                ON CONFLICT (workspace_id, user_id)
                DO UPDATE SET status = EXCLUDED.status, invited_by_id = EXCLUDED.invited_by_id,
                              joined_at = EXCLUDED.joined_at, approved_by_id = NULL, updated_at = now()
                """, id, workspaceId, userId, status, invitedById, status);
    }

    @Override
    public int assignRole(String workspaceId, String userId, String roleId) {
        return jdbc.update("""
                INSERT INTO workspace_member_roles (workspace_id, user_id, role_id)
                VALUES (?, ?, ?) ON CONFLICT DO NOTHING
                """, workspaceId, userId, roleId);
    }

    @Override
    public void insertRole(String id, String workspaceId, String name, String color, int position,
            boolean systemRole, String creatorId) {
        jdbc.update("""
                INSERT INTO workspace_roles
                    (id, workspace_id, name, color, position, is_system, created_by_id, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, now(), now())
                """, id, workspaceId, name, color, position, systemRole, creatorId);
    }

    @Override
    public void insertRolePermission(String roleId, String permission) {
        jdbc.update("""
                INSERT INTO workspace_role_permissions (role_id, permission)
                VALUES (?, ?)
                """, roleId, permission);
    }

    @Override
    public List<String> findPermissions(String roleId) {
        return jdbc.queryForList(
                "SELECT permission FROM workspace_role_permissions WHERE role_id = ?",
                String.class, roleId);
    }

    @Override
    public Optional<Map<String, Object>> findRoleForWorkspace(String workspaceId, String roleId) {
        return queryMap("""
                SELECT id, name, color, position, is_system AS "systemRole"
                FROM workspace_roles WHERE workspace_id = ? AND id = ?
                """, workspaceId, roleId);
    }

    @Override
    public Optional<Map<String, Object>> findRole(String roleId) {
        return queryMap("""
                SELECT id, workspace_id AS "workspaceId", name, color, position,
                       is_system AS "systemRole"
                FROM workspace_roles WHERE id = ?
                """, roleId);
    }

    @Override
    public int countActiveMember(String workspaceId, String userId) {
        return count("""
                SELECT COUNT(*) FROM workspace_members
                WHERE workspace_id = ? AND user_id = ? AND status = 'ACTIVE'
                """, workspaceId, userId);
    }

    @Override
    public int countActiveBan(String workspaceId, String userId) {
        return count("""
                SELECT COUNT(*) FROM workspace_bans
                WHERE workspace_id = ? AND user_id = ? AND revoked_at IS NULL
                  AND (expires_at IS NULL OR expires_at > now())
                """, workspaceId, userId);
    }

    @Override
    public void insertAuditEvent(String workspaceId, String actorId, String action, String targetId, String details) {
        jdbc.update("""
                INSERT INTO workspace_audit_events
                    (id, workspace_id, actor_id, action, target_id, details, created_at)
                VALUES (?, ?, ?, ?, ?, ?, now())
                """, newId(), workspaceId, actorId, action, targetId, details);
    }

    @Override
    public Optional<String> findOwnerId(String workspaceId) {
        return queryString("SELECT owner_id FROM workspaces WHERE id = ?", workspaceId);
    }

    @Override
    public boolean hasPermission(String workspaceId, String userId, String permission) {
        return count("""
                SELECT COUNT(*)
                FROM workspace_members m
                JOIN workspace_member_roles mr
                  ON mr.workspace_id = m.workspace_id AND mr.user_id = m.user_id
                JOIN workspace_role_permissions rp ON rp.role_id = mr.role_id
                WHERE m.workspace_id = ? AND m.user_id = ? AND m.status = 'ACTIVE'
                  AND rp.permission = ?
                """, workspaceId, userId, permission) > 0;
    }

    @Override
    public Optional<String> findWorkspaceIdByConversation(String conversationId) {
        return queryString("SELECT id FROM workspaces WHERE conversation_id = ?", conversationId);
    }

    @Override
    public Optional<String> findConversationIdByWorkspace(String workspaceId) {
        return queryString("SELECT conversation_id FROM workspaces WHERE id = ?", workspaceId);
    }

    @Override
    public void insertMediaAsset(String id, String workspaceId, String kind, String name,
            String storageKey, String mediaType, long fileSize, String uploadedById) {
        jdbc.update("""
                INSERT INTO workspace_media_assets
                    (id, workspace_id, media_kind, display_name, storage_key,
                     media_type, file_size, uploaded_by_id, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, now())
                """, id, workspaceId, kind, name, storageKey, mediaType, fileSize, uploadedById);
    }

    @Override
    public void updateWorkspaceMediaUrl(String workspaceId, String kind, String url) {
        String column = switch (kind) {
            case "AVATAR" -> "avatar_url";
            case "COVER" -> "cover_url";
            case "CHAT_WALLPAPER" -> "chat_wallpaper_url";
            default -> throw new IllegalArgumentException("Unsupported workspace media URL kind: " + kind);
        };
        jdbc.update("UPDATE workspaces SET " + column + " = ?, updated_at = now() WHERE id = ?",
                url, workspaceId);
    }

    @Override
    public void insertSticker(String id, String workspaceId, String name, String assetId, String createdById) {
        jdbc.update("""
                INSERT INTO workspace_stickers (id, workspace_id, name, asset_id, created_by_id, created_at)
                VALUES (?, ?, ?, ?, ?, now())
                """, id, workspaceId, name, assetId, createdById);
    }

    @Override
    public Optional<Map<String, Object>> findWorkspaceMediaMetadata(String workspaceId) {
        return queryMap("""
                SELECT conversation_id AS "conversationId", name, description,
                       avatar_url AS "avatarUrl", chat_wallpaper_url AS "chatWallpaperUrl"
                FROM workspaces WHERE id = ?
                """, workspaceId);
    }

    @Override
    public List<Map<String, Object>> findStickers(String workspaceId) {
        return jdbc.queryForList("""
                SELECT s.id, s.name, s.asset_id AS "assetId",
                       '/api/v1/workspaces/' || s.workspace_id || '/media/' || s.asset_id AS "assetUrl",
                       s.created_by_id AS "createdById", s.created_at AS "createdAt"
                FROM workspace_stickers s
                WHERE s.workspace_id = ? AND s.archived_at IS NULL
                ORDER BY s.name
                """, workspaceId);
    }

    @Override
    public Optional<Map<String, Object>> findSticker(String workspaceId, String stickerId) {
        return queryMap("""
                SELECT s.asset_id AS "assetId", a.storage_key AS "storageKey"
                FROM workspace_stickers s
                JOIN workspace_media_assets a ON a.id = s.asset_id
                WHERE s.workspace_id = ? AND s.id = ? AND s.archived_at IS NULL
                """, workspaceId, stickerId);
    }

    @Override
    public int deleteSticker(String workspaceId, String stickerId) {
        return jdbc.update("DELETE FROM workspace_stickers WHERE workspace_id = ? AND id = ?",
                workspaceId, stickerId);
    }

    @Override
    public int deleteMediaAsset(String workspaceId, String assetId) {
        return jdbc.update("DELETE FROM workspace_media_assets WHERE id = ? AND workspace_id = ?",
                assetId, workspaceId);
    }

    @Override
    public Optional<Map<String, Object>> findMediaAsset(String workspaceId, String assetId) {
        return queryMap("""
                SELECT id, workspace_id AS "workspaceId", media_kind AS "mediaKind",
                       storage_key AS "storageKey", media_type AS "mediaType",
                       file_size AS "fileSize", display_name AS "displayName"
                FROM workspace_media_assets WHERE id = ? AND workspace_id = ?
                """, assetId, workspaceId);
    }

    @Override
    public List<String> findActiveMemberIdsExcept(String workspaceId, String excludedUserId) {
        return jdbc.queryForList("""
                SELECT user_id FROM workspace_members
                WHERE workspace_id = ? AND status = 'ACTIVE' AND user_id <> ?
                """, String.class, workspaceId, excludedUserId);
    }

    @Override
    public boolean roleExists(String workspaceId, String roleId) {
        return count("SELECT COUNT(*) FROM workspace_roles WHERE workspace_id = ? AND id = ?",
                workspaceId, roleId) > 0;
    }

    @Override
    public List<String> findActiveRoleMemberIdsExcept(
            String workspaceId, String roleId, String excludedUserId) {
        return jdbc.queryForList("""
                SELECT DISTINCT m.user_id
                FROM workspace_members m
                JOIN workspace_member_roles mr
                  ON mr.workspace_id = m.workspace_id AND mr.user_id = m.user_id
                WHERE m.workspace_id = ? AND m.status = 'ACTIVE'
                  AND mr.role_id = ? AND m.user_id <> ?
                """, String.class, workspaceId, roleId, excludedUserId);
    }

    @Override
    public boolean activeMemberExists(String workspaceId, String userId) {
        return count("""
                SELECT COUNT(*) FROM workspace_members
                WHERE workspace_id = ? AND user_id = ? AND status = 'ACTIVE'
                """, workspaceId, userId) > 0;
    }

    @Override
    public List<String> findActiveMemberIds(String workspaceId) {
        return jdbc.queryForList("""
                SELECT user_id FROM workspace_members
                WHERE workspace_id = ? AND status = 'ACTIVE'
                """, String.class, workspaceId);
    }

    @Override
    public List<String> findActiveRoleMemberIds(String workspaceId, String roleId) {
        return jdbc.queryForList("""
                SELECT DISTINCT m.user_id
                FROM workspace_members m
                JOIN workspace_member_roles mr
                  ON mr.workspace_id = m.workspace_id AND mr.user_id = m.user_id
                WHERE m.workspace_id = ? AND m.status = 'ACTIVE' AND mr.role_id = ?
                """, String.class, workspaceId, roleId);
    }

    @Override
    public void insertPoll(String id, String workspaceId, String question, boolean multipleChoice,
            boolean anonymous, Instant closesAt, String createdById) {
        jdbc.update("""
                INSERT INTO workspace_polls
                    (id, workspace_id, question, multiple_choice, anonymous, closes_at,
                     created_by_id, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, now())
                """, id, workspaceId, question, multipleChoice, anonymous, timestamp(closesAt), createdById);
    }

    @Override
    public void insertPollOption(String id, String pollId, String optionText, int position) {
        jdbc.update("""
                INSERT INTO workspace_poll_options (id, poll_id, option_text, position)
                VALUES (?, ?, ?, ?)
                """, id, pollId, optionText, position);
    }

    @Override
    public List<Map<String, Object>> findPolls(String workspaceId) {
        return jdbc.queryForList("""
                SELECT id, question, multiple_choice AS "multipleChoice",
                       anonymous, closes_at AS "closesAt", created_by_id AS "createdById",
                       created_at AS "createdAt"
                FROM workspace_polls WHERE workspace_id = ?
                ORDER BY created_at DESC
                """, workspaceId);
    }

    @Override
    public boolean pollOptionExists(String pollId, String optionId) {
        return count("""
                SELECT COUNT(*) FROM workspace_poll_options
                WHERE poll_id = ? AND id = ?
                """, pollId, optionId) > 0;
    }

    @Override
    public int deleteVotesByVoter(String pollId, String voterId) {
        return jdbc.update("DELETE FROM workspace_poll_votes WHERE poll_id = ? AND voter_id = ?",
                pollId, voterId);
    }

    @Override
    public void insertPollVote(String id, String pollId, String optionId, String voterId) {
        jdbc.update("""
                INSERT INTO workspace_poll_votes (id, poll_id, option_id, voter_id, created_at)
                VALUES (?, ?, ?, ?, now())
                ON CONFLICT (poll_id, option_id, voter_id) DO NOTHING
                """, id, pollId, optionId, voterId);
    }

    @Override
    public int closePoll(String workspaceId, String pollId) {
        return jdbc.update("""
                UPDATE workspace_polls SET closed_at = COALESCE(closed_at, now())
                WHERE id = ? AND workspace_id = ?
                """, pollId, workspaceId);
    }

    @Override
    public Optional<Map<String, Object>> findPoll(String workspaceId, String pollId) {
        return queryMap("""
                SELECT id, workspace_id AS "workspaceId", question,
                       multiple_choice AS "multipleChoice", anonymous,
                       closes_at AS "closesAt", closed_at AS "closedAt",
                       created_by_id AS "createdById", created_at AS "createdAt"
                FROM workspace_polls WHERE workspace_id = ? AND id = ?
                """, workspaceId, pollId);
    }

    @Override
    public List<Map<String, Object>> findPollOptions(String pollId, String actorId) {
        return jdbc.queryForList("""
                SELECT o.id, o.option_text AS "text", o.position,
                       COUNT(v.id) AS votes,
                       COUNT(v.id) FILTER (WHERE v.voter_id = ?) > 0 AS "votedByMe"
                FROM workspace_poll_options o
                LEFT JOIN workspace_poll_votes v ON v.option_id = o.id
                WHERE o.poll_id = ?
                GROUP BY o.id, o.option_text, o.position
                ORDER BY o.position
                """, actorId, pollId);
    }

    @Override
    public List<String> findPollVoterIds(String optionId) {
        return jdbc.queryForList(
                "SELECT voter_id FROM workspace_poll_votes WHERE option_id = ? ORDER BY created_at",
                String.class, optionId);
    }

    @Override
    public boolean isPollClosed(String pollId) {
        Boolean closed = jdbc.queryForObject("""
                SELECT closed_at IS NOT NULL OR (closes_at IS NOT NULL AND closes_at <= now())
                FROM workspace_polls WHERE id = ?
                """, Boolean.class, pollId);
        return Boolean.TRUE.equals(closed);
    }

    @Override
    public int countDistinctPollVoters(String pollId) {
        return count("SELECT COUNT(DISTINCT voter_id) FROM workspace_poll_votes WHERE poll_id = ?", pollId);
    }

    @Override
    public void insertReminder(String id, String workspaceId, String title, String message,
            Instant remindAt, String targetType, String targetId, String createdById) {
        jdbc.update("""
                INSERT INTO workspace_reminders
                    (id, workspace_id, title, message, remind_at, target_type, target_id,
                     created_by_id, status, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'PENDING', now())
                """, id, workspaceId, title, message, timestamp(remindAt), targetType, targetId, createdById);
    }

    @Override
    public List<Map<String, Object>> findReminders(String workspaceId) {
        return jdbc.queryForList("""
                SELECT id, title, message, remind_at AS "remindAt",
                       target_type AS "targetType", target_id AS "targetId",
                       status, created_by_id AS "createdById", sent_at AS "sentAt"
                FROM workspace_reminders WHERE workspace_id = ?
                ORDER BY remind_at
                """, workspaceId);
    }

    @Override
    public int cancelPendingReminder(String workspaceId, String reminderId) {
        return jdbc.update("""
                UPDATE workspace_reminders SET status = 'CANCELLED'
                WHERE id = ? AND workspace_id = ? AND status = 'PENDING'
                """, reminderId, workspaceId);
    }

    @Override
    public List<Map<String, Object>> claimDueReminders(int limit) {
        return jdbc.queryForList("""
                WITH due AS (
                    SELECT id FROM workspace_reminders
                    WHERE status = 'PENDING' AND remind_at <= now()
                    ORDER BY remind_at
                    LIMIT ?
                    FOR UPDATE SKIP LOCKED
                )
                UPDATE workspace_reminders r
                SET status = 'SENT', sent_at = now()
                FROM due
                WHERE r.id = due.id
                RETURNING r.id, r.workspace_id AS "workspaceId", r.title, r.message,
                          r.target_type AS "targetType", r.target_id AS "targetId"
                """, limit);
    }

    @Override
    public boolean reminderTargetExists(String workspaceId, String targetType, String targetId) {
        if ("USER".equals(targetType)) {
            return activeMemberExists(workspaceId, targetId);
        }
        return roleExists(workspaceId, targetId);
    }

    @Override
    public Optional<Map<String, Object>> findReminder(String workspaceId, String reminderId) {
        return queryMap("""
                SELECT id, workspace_id AS "workspaceId", title, message,
                       remind_at AS "remindAt", target_type AS "targetType",
                       target_id AS "targetId", status, created_by_id AS "createdById"
                FROM workspace_reminders WHERE workspace_id = ? AND id = ?
                """, workspaceId, reminderId);
    }

    @Override
    public List<String> findReminderRecipientsByRole(String workspaceId, String roleId) {
        return findActiveRoleMemberIds(workspaceId, roleId);
    }

    @Override
    public void insertTask(String id, String workspaceId, String title, String description,
            Instant startsAt, Instant dueAt, Integer workMinutes, String createdById) {
        jdbc.update("""
                INSERT INTO workspace_tasks
                    (id, workspace_id, title, description, status, priority, starts_at, due_at,
                     work_minutes, created_by_id, created_at, updated_at)
                VALUES (?, ?, ?, ?, 'OPEN', 'NORMAL', ?, ?, ?, ?, now(), now())
                """, id, workspaceId, title, description, timestamp(startsAt), timestamp(dueAt),
                workMinutes, createdById);
    }

    @Override
    public List<Map<String, Object>> findTasks(String workspaceId) {
        return jdbc.queryForList("""
                SELECT id, title, description, status, priority, starts_at AS "startsAt",
                       due_at AS "dueAt", work_minutes AS "workMinutes",
                       created_by_id AS "createdById", created_at AS "createdAt",
                       updated_at AS "updatedAt"
                FROM workspace_tasks WHERE workspace_id = ?
                ORDER BY CASE status WHEN 'OPEN' THEN 0 WHEN 'IN_PROGRESS' THEN 1
                                     WHEN 'BLOCKED' THEN 2 WHEN 'COMPLETED' THEN 3 ELSE 4 END,
                         due_at NULLS LAST, created_at DESC
                """, workspaceId);
    }

    @Override
    public int updateTask(String workspaceId, String taskId, String title, String description,
            String status, String priority, Instant startsAt, Instant dueAt, Integer workMinutes) {
        return jdbc.update("""
                UPDATE workspace_tasks SET
                    title = COALESCE(?, title),
                    description = COALESCE(?, description),
                    status = COALESCE(?, status),
                    priority = COALESCE(?, priority),
                    starts_at = COALESCE(?, starts_at),
                    due_at = COALESCE(?, due_at),
                    work_minutes = COALESCE(?, work_minutes),
                    completed_at = CASE WHEN ? = 'COMPLETED' THEN COALESCE(completed_at, now())
                                        WHEN ? IS NOT NULL THEN NULL ELSE completed_at END,
                    updated_at = now()
                WHERE id = ? AND workspace_id = ?
                """, title, description, status, priority, timestamp(startsAt), timestamp(dueAt),
                workMinutes, status, status, taskId, workspaceId);
    }

    @Override
    public int deleteTask(String workspaceId, String taskId) {
        return jdbc.update("DELETE FROM workspace_tasks WHERE id = ? AND workspace_id = ?", taskId, workspaceId);
    }

    @Override
    public void insertChecklistItem(String id, String taskId, String title, int position) {
        jdbc.update("""
                INSERT INTO workspace_task_checklist_items
                    (id, task_id, title, position, completed, created_at)
                VALUES (?, ?, ?, ?, false, now())
                """, id, taskId, title, position);
    }

    @Override
    public int updateChecklistItem(String taskId, String itemId, boolean completed,
            String completedById, Instant completedAt) {
        return jdbc.update("""
                UPDATE workspace_task_checklist_items
                SET completed = ?, completed_by_id = ?, completed_at = ?, updated_at = now()
                WHERE id = ? AND task_id = ?
                """, completed, completedById, timestamp(completedAt), itemId, taskId);
    }

    @Override
    public void insertTaskNote(String id, String taskId, String authorId, String content) {
        jdbc.update("""
                INSERT INTO workspace_task_notes (id, task_id, author_id, content, created_at)
                VALUES (?, ?, ?, ?, now())
                """, id, taskId, authorId, content);
    }

    @Override
    public void insertTaskRelation(String id, String taskId, String relatedTaskId,
            String relationType, String createdById) {
        jdbc.update("""
                INSERT INTO workspace_task_relations
                    (id, task_id, related_task_id, relation_type, created_by_id, created_at)
                VALUES (?, ?, ?, ?, ?, now())
                ON CONFLICT (task_id, related_task_id, relation_type) DO NOTHING
                """, id, taskId, relatedTaskId, relationType, createdById);
    }

    @Override
    public int deleteTaskRelation(String taskId, String relationId) {
        return jdbc.update("""
                DELETE FROM workspace_task_relations
                WHERE id = ? AND task_id = ?
                """, relationId, taskId);
    }

    @Override
    public int deleteTaskAssignees(String taskId) {
        return jdbc.update("DELETE FROM workspace_task_assignees WHERE task_id = ?", taskId);
    }

    @Override
    public void insertTaskAssignee(String id, String taskId, String type, String assigneeId) {
        jdbc.update("""
                INSERT INTO workspace_task_assignees (id, task_id, assignee_type, assignee_id)
                VALUES (?, ?, ?, ?)
                """, id, taskId, type, assigneeId);
    }

    @Override
    public Optional<Map<String, Object>> findTask(String workspaceId, String taskId) {
        return queryMap("""
                SELECT id, workspace_id AS "workspaceId", title, description, status, priority,
                       starts_at AS "startsAt", due_at AS "dueAt", work_minutes AS "workMinutes",
                       created_by_id AS "createdById", created_at AS "createdAt",
                       updated_at AS "updatedAt", completed_at AS "completedAt"
                FROM workspace_tasks WHERE workspace_id = ? AND id = ?
                """, workspaceId, taskId);
    }

    @Override
    public List<Map<String, Object>> findTaskChecklist(String taskId) {
        return jdbc.queryForList("""
                SELECT id, title, position, completed, completed_by_id AS "completedById",
                       completed_at AS "completedAt"
                FROM workspace_task_checklist_items WHERE task_id = ?
                ORDER BY position, created_at
                """, taskId);
    }

    @Override
    public List<Map<String, Object>> findTaskNotes(String taskId) {
        return jdbc.queryForList("""
                SELECT n.id, n.author_id AS "authorId", u.display_name AS "authorName",
                       n.content, n.created_at AS "createdAt"
                FROM workspace_task_notes n
                JOIN user_accounts u ON u.id = n.author_id
                WHERE n.task_id = ? ORDER BY n.created_at
                """, taskId);
    }

    @Override
    public List<Map<String, Object>> findTaskRelations(String taskId) {
        return jdbc.queryForList("""
                SELECT id, related_task_id AS "relatedTaskId", relation_type AS "relationType"
                FROM workspace_task_relations WHERE task_id = ?
                ORDER BY created_at
                """, taskId);
    }

    @Override
    public List<Map<String, Object>> findTaskAssignees(String taskId) {
        return jdbc.queryForList("""
                SELECT assignee_type AS "type", assignee_id AS "id"
                FROM workspace_task_assignees WHERE task_id = ?
                ORDER BY assignee_type, assignee_id
                """, taskId);
    }

    @Override
    public Map<String, Object> findTaskChecklistSummary(String taskId) {
        return jdbc.queryForMap("""
                SELECT COUNT(*) AS total,
                       COUNT(*) FILTER (WHERE completed = true) AS completed
                FROM workspace_task_checklist_items WHERE task_id = ?
                """, taskId);
    }

    @Override
    public boolean createsDependencyCycle(String taskId, String dependencyId) {
        return count("""
                WITH RECURSIVE dependency_path(task_id) AS (
                    SELECT related_task_id FROM workspace_task_relations
                    WHERE task_id = ? AND relation_type = 'DEPENDS_ON'
                    UNION
                    SELECT r.related_task_id FROM workspace_task_relations r
                    JOIN dependency_path p ON r.task_id = p.task_id
                    WHERE r.relation_type = 'DEPENDS_ON'
                )
                SELECT COUNT(*) FROM dependency_path WHERE task_id = ?
                """, dependencyId, taskId) > 0;
    }

    private int count(String sql, Object... arguments) {
        Integer result = jdbc.queryForObject(sql, Integer.class, arguments);
        return result == null ? 0 : result;
    }

    private Optional<String> queryString(String sql, Object... arguments) {
        try {
            return Optional.ofNullable(jdbc.queryForObject(sql, String.class, arguments));
        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }
    }

    private Optional<Map<String, Object>> queryMap(String sql, Object... arguments) {
        try {
            return Optional.of(jdbc.queryForMap(sql, arguments));
        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }
    }

    private Timestamp timestamp(Instant value) {
        return value == null ? null : Timestamp.from(value);
    }

    private String newId() {
        return java.util.UUID.randomUUID().toString().replace("-", "");
    }
}
