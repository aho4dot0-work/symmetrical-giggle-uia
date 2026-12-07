package com.ec.chat_backend.engagement.notification.domain.repository;

import com.ec.chat_backend.engagement.notification.domain.model.Notification;
import java.util.List;
import java.util.Optional;

/**
 * Persistence port for storing and querying user notifications.
 *
 * <p>Implementations translate between this domain contract and the selected storage technology.
 */
public interface NotificationRepository {
    /**
     * Persists a notification.
     * @param notification domain notification to save
     * @return saved notification
     */
    Notification save(Notification notification);
    /**
     * Looks up a notification by its identifier.
     * @param id notification identifier
     * @return the notification when it exists
     */
    Optional<Notification> findById(String id);
    /**
     * Retrieves a page of notifications for a recipient.
     * @param recipientId recipient account identifier
     * @param page zero-based page index
     * @param size maximum number of results
     * @return notifications ordered according to the implementation's recipient query
     */
    List<Notification> findByRecipientId(String recipientId, int page, int size);
    /**
     * Counts unread notifications for a recipient.
     * @param recipientId recipient account identifier
     * @return unread notification count
     */
    long countUnreadByRecipientId(String recipientId);
    /**
     * Marks one notification as read.
     * @param notificationId notification identifier
     */
    void markAsRead(String notificationId);
    /**
     * Marks all notifications for a recipient as read.
     * @param recipientId recipient account identifier
     */
    void markAllAsRead(String recipientId);
    /**
     * Deletes a notification by identifier.
     * @param notificationId notification identifier
     */
    void delete(String notificationId);
}
