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

@Service
@RequiredArgsConstructor
public class NotificationApplicationService {

    private final NotificationRepository notificationRepository;

    @Transactional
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
    public List<Notification> getNotifications(String recipientId, int page, int size) {
        return notificationRepository.findByRecipientId(recipientId, page, size);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(String recipientId) {
        return notificationRepository.countUnreadByRecipientId(recipientId);
    }

    @Transactional
    public void markAsRead(String notificationId) {
        notificationRepository.markAsRead(notificationId);
    }

    @Transactional
    public void markAllAsRead(String recipientId) {
        notificationRepository.markAllAsRead(recipientId);
    }

    @Transactional
    public void deleteNotification(String notificationId) {
        notificationRepository.delete(notificationId);
    }
}
