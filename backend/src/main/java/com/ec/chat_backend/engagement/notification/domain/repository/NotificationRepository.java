package com.ec.chat_backend.engagement.notification.domain.repository;

import com.ec.chat_backend.engagement.notification.domain.model.Notification;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository {
    Notification save(Notification notification);
    Optional<Notification> findById(String id);
    List<Notification> findByRecipientId(String recipientId, int page, int size);
    long countUnreadByRecipientId(String recipientId);
    void markAsRead(String notificationId);
    void markAllAsRead(String recipientId);
    void delete(String notificationId);
}
