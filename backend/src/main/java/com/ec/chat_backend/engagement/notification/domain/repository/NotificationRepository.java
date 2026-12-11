package com.ec.chat_backend.engagement.notification.domain.repository;

import com.ec.chat_backend.engagement.notification.domain.model.Notification;
import java.util.List;
import java.util.Optional;

/** Persistence port for user notifications; individual mutations are recipient-scoped. */
public interface NotificationRepository {
    Notification save(Notification notification);
    Optional<Notification> findById(String id);
    List<Notification> findByRecipientId(String recipientId, int page, int size);
    long countUnreadByRecipientId(String recipientId);

    /** @return number of rows updated for this notification and recipient pair */
    int markAsRead(String notificationId, String recipientId);

    void markAllAsRead(String recipientId);

    /** @return number of rows deleted for this notification and recipient pair */
    int delete(String notificationId, String recipientId);
}
