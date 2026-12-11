package com.ec.chat_backend.engagement.notification.infrastructure.persistence;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

/** Spring Data repository for notification persistence operations. */
public interface NotificationJpaRepository extends JpaRepository<NotificationEntity, String> {
    List<NotificationEntity> findByRecipientIdOrderByCreatedAtDesc(String recipientId, Pageable pageable);
    @Query("SELECT COUNT(n) FROM NotificationEntity n WHERE n.recipientId = :recipientId AND n.isRead = false")
    long countUnreadByRecipientId(@Param("recipientId") String recipientId);

    /** Atomically scopes the read-state update to the authenticated recipient. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE NotificationEntity n SET n.isRead = true WHERE n.id = :id AND n.recipientId = :recipientId")
    int markAsReadForRecipient(@Param("id") String id, @Param("recipientId") String recipientId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE NotificationEntity n SET n.isRead = true WHERE n.recipientId = :recipientId")
    void markAllAsRead(@Param("recipientId") String recipientId);

    /** Atomically scopes deletion to the authenticated recipient. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM NotificationEntity n WHERE n.id = :id AND n.recipientId = :recipientId")
    int deleteForRecipient(@Param("id") String id, @Param("recipientId") String recipientId);
}
