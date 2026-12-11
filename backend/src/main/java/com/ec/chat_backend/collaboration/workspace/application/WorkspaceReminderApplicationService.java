package com.ec.chat_backend.collaboration.workspace.application;

import com.ec.chat_backend.api.error.BadRequestException;
import com.ec.chat_backend.api.error.ForbiddenException;
import com.ec.chat_backend.api.error.NotFoundException;
import com.ec.chat_backend.collaboration.workspace.domain.model.WorkspacePermission;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.CreateReminderRequest;
import com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService;
import com.ec.chat_backend.engagement.notification.domain.model.NotificationType;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import com.ec.chat_backend.collaboration.workspace.domain.repository.WorkspaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Manages scheduled workspace reminders and their notification delivery. */
@Service
public class WorkspaceReminderApplicationService {
    private final WorkspaceRepository repository;
    private final WorkspaceAuthorizationService authorization;
    private final NotificationApplicationService notifications;

    public WorkspaceReminderApplicationService(
            WorkspaceRepository repository,
            WorkspaceAuthorizationService authorization,
            NotificationApplicationService notifications) {
        this.repository = repository;
        this.authorization = authorization;
        this.notifications = notifications;
    }

    @Transactional
    public Map<String, Object> createReminder(
            String workspaceId, String actorId, CreateReminderRequest request) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.CREATE_REMINDERS);
        if (request.remindAt() == null || !request.remindAt().isAfter(Instant.now())) {
            throw new BadRequestException("INVALID_REMINDER_TIME", "Reminder time must be in the future.");
        }
        String targetType = normalizeTargetType(request.targetType());
        validateTarget(workspaceId, targetType, request.targetId());
        String reminderId = newId();
        repository.insertReminder(reminderId, workspaceId, request.title().trim(), request.message(),
                request.remindAt(), targetType, request.targetId(), actorId);
        audit(workspaceId, actorId, "REMINDER_CREATED", reminderId, request.title());
        return reminder(reminderId, workspaceId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listReminders(String workspaceId, String actorId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.VIEW_WORKSPACE);
        return repository.findReminders(workspaceId);
    }

    @Transactional
    public void deleteReminder(String workspaceId, String actorId, String reminderId) {
        authorization.requireMember(workspaceId, actorId);
        Map<String, Object> reminder = reminder(reminderId, workspaceId);
        if (!authorization.hasPermission(workspaceId, actorId, WorkspacePermission.MANAGE_REMINDERS)
                && !actorId.equals(reminder.get("createdById"))) {
            throw new ForbiddenException("REMINDER_MANAGEMENT_DENIED",
                    "Only the reminder creator or a reminder manager can cancel it.");
        }
        int changed = repository.cancelPendingReminder(workspaceId, reminderId);
        if (changed == 0) {
            throw new NotFoundException("PENDING_REMINDER_NOT_FOUND", "Pending workspace reminder was not found.");
        }
        audit(workspaceId, actorId, "REMINDER_CANCELLED", reminderId, "Reminder cancelled");
    }

    /**
     * Claims due reminders with SKIP LOCKED and creates recipient notifications in the same
     * transaction, making delivery safe when more than one backend process is running.
     */
    @Transactional
    public int dispatchDueReminders() {
        List<Map<String, Object>> due = repository.claimDueReminders(50);
        for (Map<String, Object> reminder : due) {
            String workspaceId = (String) reminder.get("workspaceId");
            Set<String> recipients = resolveRecipients(workspaceId,
                    (String) reminder.get("targetType"), (String) reminder.get("targetId"));
            for (String recipientId : recipients) {
                notifications.createNotification(recipientId, NotificationType.WORKSPACE_REMINDER,
                        (String) reminder.get("title"),
                        reminder.get("message") == null ? "A workspace reminder is due."
                                : (String) reminder.get("message"),
                        null, Map.of("workspaceId", workspaceId, "reminderId", reminder.get("id").toString()));
            }
        }
        return due.size();
    }

    private Set<String> resolveRecipients(String workspaceId, String targetType, String targetId) {
        if ("USER".equals(targetType)) {
            return repository.activeMemberExists(workspaceId, targetId) ? Set.of(targetId) : Set.of();
        }
        if ("ROLE".equals(targetType)) {
            return new LinkedHashSet<>(repository.findReminderRecipientsByRole(workspaceId, targetId));
        }
        return new LinkedHashSet<>(repository.findActiveMemberIds(workspaceId));
    }

    private void validateTarget(String workspaceId, String type, String targetId) {
        if ("ALL_MEMBERS".equals(type)) {
            if (targetId != null && !targetId.isBlank()) {
                throw new BadRequestException("INVALID_REMINDER_TARGET", "ALL_MEMBERS does not accept an id.");
            }
            return;
        }
        if (!repository.reminderTargetExists(workspaceId, type, targetId)) {
            throw new NotFoundException("REMINDER_TARGET_NOT_FOUND", "Reminder target was not found in this workspace.");
        }
    }

    private String normalizeTargetType(String value) {
        String type = value == null ? "" : value.trim().toUpperCase();
        if (!Set.of("USER", "ROLE", "ALL_MEMBERS").contains(type)) {
            throw new BadRequestException("INVALID_REMINDER_TARGET", "Reminder target must be USER, ROLE, or ALL_MEMBERS.");
        }
        return type;
    }

    private Map<String, Object> reminder(String id, String workspaceId) {
        return repository.findReminder(workspaceId, id)
                .orElseThrow(() -> new NotFoundException(
                        "WORKSPACE_REMINDER_NOT_FOUND", "Workspace reminder was not found."));
    }

    private void audit(String workspaceId, String actorId, String action, String targetId, String details) {
        repository.insertAuditEvent(workspaceId, actorId, action, targetId, details);
    }

    private String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
