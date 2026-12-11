package com.ec.chat_backend.engagement.notification.application.service;

import com.ec.chat_backend.api.error.NotFoundException;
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

/** Coordinates notification lifecycle operations and enforces recipient-scoped mutations. */
@Service
@RequiredArgsConstructor
public class NotificationApplicationService {
    private final NotificationRepository notificationRepository;

    @Transactional
    public void createNotification(String recipientId, NotificationType type, String title,
            String description, String icon, Map<String, String> metadata) {
        Notification notification = Notification.builder()
                .id(UUID.randomUUID().toString()).recipientId(recipientId).type(type)
                .title(title).description(description).icon(icon).createdAt(Instant.now())
                .read(false).metadata(metadata).build();
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<Notification> getNotifications(String recipientId, int page, int size) {
        return notificationRepository.findByRecipientId(recipientId, page, size);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(String recipientId) {
        return notificationRepository.countUnreadByRecipientId(recipientId);
    }

    /** Missing and foreign-owned identifiers share one result to prevent existence disclosure. */
    @Transactional
    public void markAsRead(String notificationId, String recipientId) {
        if (notificationRepository.markAsRead(notificationId, recipientId) == 0) {
            throw notificationNotFound();
        }
    }

    @Transactional
    public void markAllAsRead(String recipientId) {
        notificationRepository.markAllAsRead(recipientId);
    }

    /** Deletes an owned notification without disclosing whether a foreign identifier exists. */
    @Transactional
    public void deleteNotification(String notificationId, String recipientId) {
        if (notificationRepository.delete(notificationId, recipientId) == 0) {
            throw notificationNotFound();
        }
    }

    private NotFoundException notificationNotFound() {
        return new NotFoundException("NOTIFICATION_NOT_FOUND", "Notification was not found.");
    }
}
