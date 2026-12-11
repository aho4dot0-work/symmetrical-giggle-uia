package com.ec.chat_backend.collaboration.workspace.application;

import com.ec.chat_backend.api.error.BadRequestException;
import com.ec.chat_backend.api.error.ConflictException;
import com.ec.chat_backend.api.error.ForbiddenException;
import com.ec.chat_backend.api.error.NotFoundException;
import com.ec.chat_backend.collaboration.workspace.domain.model.WorkspacePermission;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.AssignmentTarget;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.ChecklistItemRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.ChecklistItemUpdateRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.CreateTaskRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.TaskNoteRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.TaskRelationRequest;
import com.ec.chat_backend.collaboration.workspace.presentation.WorkspaceRequests.UpdateTaskRequest;
import com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService;
import com.ec.chat_backend.engagement.notification.domain.model.NotificationType;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import com.ec.chat_backend.collaboration.workspace.domain.repository.WorkspaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Manages workspace tasks, assignments, checklists, notes, and task relationships. */
@Service
public class WorkspaceTaskApplicationService {
    private final WorkspaceRepository repository;
    private final WorkspaceAuthorizationService authorization;
    private final NotificationApplicationService notifications;

    public WorkspaceTaskApplicationService(
            WorkspaceRepository repository,
            WorkspaceAuthorizationService authorization,
            NotificationApplicationService notifications) {
        this.repository = repository;
        this.authorization = authorization;
        this.notifications = notifications;
    }

    @Transactional
    public Map<String, Object> createTask(String workspaceId, String actorId, CreateTaskRequest request) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.CREATE_TASKS);
        validateDates(request.startsAt(), request.dueAt());
        String taskId = newId();
        repository.insertTask(taskId, workspaceId, request.title().trim(), request.description(),
                request.startsAt(), request.dueAt(), request.workMinutes(), actorId);
        replaceAssigneesInternal(workspaceId, taskId, request.assignees());
        audit(workspaceId, actorId, "TASK_CREATED", taskId, request.title());
        return taskDetail(workspaceId, actorId, taskId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listTasks(String workspaceId, String actorId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.VIEW_WORKSPACE);
        List<Map<String, Object>> tasks = repository.findTasks(workspaceId);
        for (Map<String, Object> task : tasks) {
            task.put("assignees", assignees((String) task.get("id")));
            task.put("checklistSummary", checklistSummary((String) task.get("id")));
        }
        return tasks;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getTask(String workspaceId, String actorId, String taskId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.VIEW_WORKSPACE);
        return taskDetail(workspaceId, actorId, taskId);
    }

    @Transactional
    public Map<String, Object> updateTask(
            String workspaceId, String actorId, String taskId, UpdateTaskRequest request) {
        requireTaskManager(workspaceId, actorId, taskId);
        Map<String, Object> currentTask = requireTask(workspaceId, taskId);
        Instant effectiveStart = request.startsAt() != null
                ? request.startsAt() : toInstant(currentTask.get("startsAt"));
        Instant effectiveDue = request.dueAt() != null
                ? request.dueAt() : toInstant(currentTask.get("dueAt"));
        validateDates(effectiveStart, effectiveDue);
        String status = normalizeChoice(request.status(), Set.of(
                "OPEN", "IN_PROGRESS", "BLOCKED", "COMPLETED", "CANCELLED"), "task status");
        String priority = normalizeChoice(request.priority(), Set.of(
                "LOW", "NORMAL", "HIGH", "URGENT"), "task priority");
        repository.updateTask(workspaceId, taskId, blankToNull(request.title()), request.description(),
                status, priority, request.startsAt(), request.dueAt(), request.workMinutes());
        audit(workspaceId, actorId, "TASK_UPDATED", taskId, "Task updated");
        return taskDetail(workspaceId, actorId, taskId);
    }

    @Transactional
    public void deleteTask(String workspaceId, String actorId, String taskId) {
        authorization.requirePermission(workspaceId, actorId, WorkspacePermission.MANAGE_TASKS);
        requireTask(workspaceId, taskId);
        repository.deleteTask(workspaceId, taskId);
        audit(workspaceId, actorId, "TASK_DELETED", taskId, "Task deleted");
    }

    @Transactional
    public Map<String, Object> replaceAssignees(
            String workspaceId, String actorId, String taskId, List<AssignmentTarget> targets) {
        requireTaskManager(workspaceId, actorId, taskId);
        replaceAssigneesInternal(workspaceId, taskId, targets);
        audit(workspaceId, actorId, "TASK_ASSIGNEES_UPDATED", taskId, "Assignees replaced");
        return taskDetail(workspaceId, actorId, taskId);
    }

    @Transactional
    public Map<String, Object> addChecklistItem(
            String workspaceId, String actorId, String taskId, ChecklistItemRequest request) {
        requireTaskManager(workspaceId, actorId, taskId);
        String itemId = newId();
        repository.insertChecklistItem(itemId, taskId, request.title().trim(), request.position());
        return taskDetail(workspaceId, actorId, taskId);
    }

    @Transactional
    public Map<String, Object> updateChecklistItem(
            String workspaceId, String actorId, String taskId, String itemId,
            ChecklistItemUpdateRequest request) {
        requireTaskManager(workspaceId, actorId, taskId);
        int changed = repository.updateChecklistItem(taskId, itemId, request.completed(),
                request.completed() ? actorId : null, request.completed() ? Instant.now() : null);
        if (changed == 0) {
            throw new NotFoundException("TASK_CHECKLIST_ITEM_NOT_FOUND", "Task checklist item was not found.");
        }
        return taskDetail(workspaceId, actorId, taskId);
    }

    @Transactional
    public Map<String, Object> addTaskNote(
            String workspaceId, String actorId, String taskId, TaskNoteRequest request) {
        authorization.requireMember(workspaceId, actorId);
        requireTask(workspaceId, taskId);
        repository.insertTaskNote(newId(), taskId, actorId, request.content());
        return taskDetail(workspaceId, actorId, taskId);
    }

    @Transactional
    public Map<String, Object> addTaskRelation(
            String workspaceId, String actorId, String taskId, TaskRelationRequest request) {
        requireTaskManager(workspaceId, actorId, taskId);
        requireTask(workspaceId, request.relatedTaskId());
        if (taskId.equals(request.relatedTaskId())) {
            throw new BadRequestException("INVALID_TASK_RELATION", "A task cannot be related to itself.");
        }
        String relationType = normalizeChoice(request.relationType(),
                Set.of("RELATED", "DEPENDS_ON"), "task relation type");
        if ("DEPENDS_ON".equals(relationType) && createsDependencyCycle(taskId, request.relatedTaskId())) {
            throw new ConflictException("TASK_DEPENDENCY_CYCLE", "The dependency would create a task cycle.");
        }
        String relationId = newId();
        repository.insertTaskRelation(relationId, taskId, request.relatedTaskId(), relationType, actorId);
        audit(workspaceId, actorId, "TASK_RELATION_CREATED", taskId,
                relationType + ":" + request.relatedTaskId());
        return taskDetail(workspaceId, actorId, taskId);
    }

    @Transactional
    public void deleteTaskRelation(
            String workspaceId, String actorId, String taskId, String relationId) {
        requireTaskManager(workspaceId, actorId, taskId);
        int changed = repository.deleteTaskRelation(taskId, relationId);
        if (changed == 0) {
            throw new NotFoundException("TASK_RELATION_NOT_FOUND", "Task relation was not found.");
        }
    }

    private void replaceAssigneesInternal(
            String workspaceId, String taskId, List<AssignmentTarget> targets) {
        repository.deleteTaskAssignees(taskId);
        if (targets == null || targets.isEmpty()) {
            return;
        }
        Set<String> recipients = new LinkedHashSet<>();
        for (AssignmentTarget target : targets) {
            String type = normalizeChoice(target.type(), Set.of("USER", "ROLE", "ALL_MEMBERS"),
                    "assignee type");
            String targetId = target.id();
            if ("ALL_MEMBERS".equals(type)) {
                if (targetId != null && !targetId.isBlank()) {
                    throw new BadRequestException("INVALID_TASK_ASSIGNEE", "ALL_MEMBERS does not accept an id.");
                }
                repository.insertTaskAssignee(newId(), taskId, "ALL_MEMBERS", null);
                recipients.addAll(repository.findActiveMemberIds(workspaceId));
            } else if ("USER".equals(type)) {
                requireActiveMember(workspaceId, targetId);
                repository.insertTaskAssignee(newId(), taskId, "USER", targetId);
                recipients.add(targetId);
            } else {
                if (!repository.roleExists(workspaceId, targetId)) {
                    throw new NotFoundException("WORKSPACE_ROLE_NOT_FOUND", "Workspace role was not found.");
                }
                repository.insertTaskAssignee(newId(), taskId, "ROLE", targetId);
                recipients.addAll(repository.findActiveRoleMemberIds(workspaceId, targetId));
            }
        }
        Map<String, Object> task = requireTask(workspaceId, taskId);
        for (String recipientId : recipients) {
            notifications.createNotification(recipientId, NotificationType.WORKSPACE_TASK_ASSIGNED,
                    "Workspace task assigned", "You have been assigned to " + task.get("title") + ".",
                    null, Map.of("workspaceId", workspaceId, "taskId", taskId));
        }
    }

    private Map<String, Object> taskDetail(String workspaceId, String actorId, String taskId) {
        authorization.requireMember(workspaceId, actorId);
        Map<String, Object> task = requireTask(workspaceId, taskId);
        task.put("assignees", assignees(taskId));
        task.put("checklist", repository.findTaskChecklist(taskId));
        task.put("notes", repository.findTaskNotes(taskId));
        task.put("relations", repository.findTaskRelations(taskId));
        return task;
    }

    private Map<String, Object> requireTask(String workspaceId, String taskId) {
        return repository.findTask(workspaceId, taskId)
                .orElseThrow(() -> new NotFoundException(
                        "WORKSPACE_TASK_NOT_FOUND", "Workspace task was not found."));
    }

    private List<Map<String, Object>> assignees(String taskId) {
        return repository.findTaskAssignees(taskId);
    }

    private Map<String, Object> checklistSummary(String taskId) {
        return repository.findTaskChecklistSummary(taskId);
    }

    private void requireTaskManager(String workspaceId, String actorId, String taskId) {
        authorization.requireMember(workspaceId, actorId);
        Map<String, Object> task = requireTask(workspaceId, taskId);
        if (!authorization.hasPermission(workspaceId, actorId, WorkspacePermission.MANAGE_TASKS)
                && !actorId.equals(task.get("createdById"))) {
            throw new ForbiddenException("WORKSPACE_TASK_MANAGEMENT_DENIED",
                    "Only the task creator or a task manager can modify this task.");
        }
    }

    private void requireActiveMember(String workspaceId, String userId) {
        if (repository.countActiveMember(workspaceId, userId) == 0) {
            throw new NotFoundException("WORKSPACE_MEMBER_NOT_FOUND", "Active workspace member was not found.");
        }
    }

    private boolean createsDependencyCycle(String taskId, String dependencyId) {
        return repository.createsDependencyCycle(taskId, dependencyId);
    }

    private void validateDates(Instant startsAt, Instant dueAt) {
        if (startsAt != null && dueAt != null && dueAt.isBefore(startsAt)) {
            throw new BadRequestException("INVALID_TASK_SCHEDULE", "Task due date must not precede its start date.");
        }
    }

    private String normalizeChoice(String value, Set<String> allowed, String field) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toUpperCase();
        if (!allowed.contains(normalized)) {
            throw new BadRequestException("INVALID_" + field.toUpperCase().replace(' ', '_'),
                    "Unsupported " + field + ".");
        }
        return normalized;
    }


    private Instant toInstant(Object value) {
        if (value instanceof Timestamp timestamp) {
            return timestamp.toInstant();
        }
        if (value instanceof java.time.OffsetDateTime offsetDateTime) {
            return offsetDateTime.toInstant();
        }
        if (value instanceof Instant instant) {
            return instant;
        }
        return null;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private void audit(String workspaceId, String actorId, String action, String targetId, String details) {
        repository.insertAuditEvent(workspaceId, actorId, action, targetId, details);
    }

    private String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
