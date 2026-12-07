package com.ec.chat_backend.engagement.notification.infrastructure.persistence;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

/**
 * Spring Data repository for notification persistence operations.
 */
public interface NotificationJpaRepository extends JpaRepository<NotificationEntity, String> {
    /**
     * Finds a recipient's notifications from newest to oldest.
     * @param recipientId recipient account identifier
     * @param pageable page request controlling offset and result size
     * @return notification entities for the requested page
     */
    List<NotificationEntity> findByRecipientIdOrderByCreatedAtDesc(String recipientId, Pageable pageable);
    
    /**
     * Counts unread notifications belonging to the recipient.
     * @param recipientId recipient account identifier
     * @return number of unread notification rows
     */
    long countByRecipientIdAndIsReadFalse(String recipientId);

    @Modifying
    @Query("UPDATE NotificationEntity n SET n.isRead = true WHERE n.id = :id")
    /**
     * Sets the read flag for the notification with the supplied identifier.
     * @param id notification identifier
     */
    void markAsRead(@Param("id") String id);

    @Modifying
    @Query("UPDATE NotificationEntity n SET n.isRead = true WHERE n.recipientId = :recipientId")
    /**
     * Sets the read flag for every notification belonging to the recipient.
     * @param recipientId recipient account identifier
     */
    void markAllAsRead(@Param("recipientId") String recipientId);
}
