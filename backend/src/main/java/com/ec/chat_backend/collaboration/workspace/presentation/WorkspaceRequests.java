package com.ec.chat_backend.collaboration.workspace.presentation;

import com.ec.chat_backend.collaboration.workspace.domain.model.WorkspacePermission;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.Set;

/** Request contracts for workspace lifecycle, moderation, roles, work, and engagement. */
public final class WorkspaceRequests {
    private WorkspaceRequests() { }

    public record CreateWorkspaceRequest(
            @NotBlank @Size(max = 100) String name,
            @Size(max = 4000) String description,
            @Size(max = 1000) String avatarUrl,
            @Size(max = 1000) String coverUrl,
            @Size(max = 10000) String rules,
            @Size(max = 1000) String contactInfo,
            @Size(max = 1000) String chatWallpaperUrl,
            boolean requireMemberApproval) { }

    public record UpdateWorkspaceRequest(
            @Size(max = 100) String name,
            @Size(max = 4000) String description,
            @Size(max = 1000) String avatarUrl,
            @Size(max = 1000) String coverUrl,
            @Size(max = 10000) String rules,
            @Size(max = 1000) String contactInfo,
            @Size(max = 1000) String chatWallpaperUrl,
            Boolean requireMemberApproval) { }

    public record InviteMemberRequest(@NotBlank String userId) { }

    public record BanMemberRequest(
            @Size(max = 1000) String reason,
            Instant expiresAt) { }

    public record CreateInviteLinkRequest(
            @Min(1) @Max(10000) int maxUses,
            Instant expiresAt,
            Boolean requireApproval) { }

    public record CreateRoleRequest(
            @NotBlank @Size(max = 50) String name,
            @Size(max = 16) String color,
            int position,
            Set<WorkspacePermission> permissions) { }

    public record UpdateRoleRequest(
            @NotBlank @Size(max = 50) String name,
            @Size(max = 16) String color,
            int position,
            Set<WorkspacePermission> permissions) { }

    public record CreateTaskRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 10000) String description,
            Instant startsAt,
            Instant dueAt,
            @Min(0) @Max(1000000) Integer workMinutes,
            List<AssignmentTarget> assignees) { }

    public record UpdateTaskRequest(
            @Size(max = 200) String title,
            @Size(max = 10000) String description,
            String status,
            String priority,
            Instant startsAt,
            Instant dueAt,
            @Min(0) @Max(1000000) Integer workMinutes) { }

    public record AssignmentTarget(
            @NotBlank String type,
            String id) { }

    public record ChecklistItemRequest(
            @NotBlank @Size(max = 300) String title,
            int position) { }

    public record ChecklistItemUpdateRequest(boolean completed) { }

    public record TaskNoteRequest(@NotBlank @Size(max = 10000) String content) { }

    public record TaskRelationRequest(
            @NotBlank String relatedTaskId,
            @NotBlank String relationType) { }

    public record CreatePollRequest(
            @NotBlank @Size(max = 500) String question,
            @NotEmpty List<@NotBlank @Size(max = 300) String> options,
            boolean multipleChoice,
            boolean anonymous,
            Instant closesAt) { }

    public record VoteRequest(@NotEmpty Set<String> optionIds) { }

    public record CreateReminderRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 2000) String message,
            Instant remindAt,
            @NotBlank String targetType,
            String targetId) { }

    public record MentionRequest(@NotBlank String content) { }
}
