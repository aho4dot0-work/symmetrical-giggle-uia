package com.ec.chat_backend.engagement.notification.application.service;

import com.ec.chat_backend.engagement.notification.domain.model.Notification;
import com.ec.chat_backend.engagement.notification.domain.model.NotificationType;
import com.ec.chat_backend.engagement.notification.domain.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Coordinates notification creation, retrieval, read-state updates, and deletion.
 *
 * <p>This service is the application boundary used by other modules and the API layer.
 */
@Service
@RequiredArgsConstructor
public class NotificationApplicationService {

    /** Repository used to persist and query notification records. */
    private final NotificationRepository notificationRepository;

    @Transactional
    /**
     * Creates and persists a notification for the specified recipient.
     * @param recipientId identifier of the receiving account
     * @param type notification category
     * @param title short notification title
     * @param description human-readable notification description
     * @param icon optional icon identifier or URL
     * @param metadata optional string metadata for client navigation or context
     */
    public void createNotification(String recipientId, NotificationType type, String title, String description, String icon, Map<String, String> metadata) {
        Notification notification = Notification.builder()
                .id(UUID.randomUUID().toString())
                .recipientId(recipientId)
                .type(type)
                .title(title)
                .description(description)
                .icon(icon)
                .createdAt(Instant.now())
                .read(false)
                .metadata(metadata)
                .build();
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    /**
     * Retrieves a page of notifications for one recipient.
     * @param recipientId identifier of the receiving account
     * @param page zero-based page index
     * @param size maximum number of notifications in the page
     * @return notifications for the requested page
     */
    public List<Notification> getNotifications(String recipientId, int page, int size) {
        return notificationRepository.findByRecipientId(recipientId, page, size);
    }

    @Transactional(readOnly = true)
    /**
     * Counts unread notifications belonging to one recipient.
     * @param recipientId identifier of the receiving account
     * @return number of unread notifications
     */
    public long getUnreadCount(String recipientId) {
        return notificationRepository.countUnreadByRecipientId(recipientId);
    }

    @Transactional
    /**
     * Marks the specified notification as read.
     * @param notificationId identifier of the notification to update
     */
    public void markAsRead(String notificationId) {
        notificationRepository.markAsRead(notificationId);
    }

    @Transactional
    /**
     * Marks all notifications belonging to the recipient as read.
     * @param recipientId identifier of the receiving account
     */
    public void markAllAsRead(String recipientId) {
        notificationRepository.markAllAsRead(recipientId);
    }

    @Transactional
    /**
     * Deletes the specified notification.
     * @param notificationId identifier of the notification to delete
     */
    public void deleteNotification(String notificationId) {
        notificationRepository.delete(notificationId);
    }
}
