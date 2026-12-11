package com.ec.chat_backend.collaboration.workspace.application;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Scheduled entry point for dispatching persisted workspace reminders. */
@Component
public class WorkspaceReminderDispatcher {
    private final WorkspaceReminderApplicationService reminderService;

    public WorkspaceReminderDispatcher(WorkspaceReminderApplicationService reminderService) {
        this.reminderService = reminderService;
    }

    @Scheduled(fixedDelayString = "${app.workspace.reminder-dispatch-delay-ms:30000}")
    public void dispatchDueReminders() {
        reminderService.dispatchDueReminders();
    }
}
