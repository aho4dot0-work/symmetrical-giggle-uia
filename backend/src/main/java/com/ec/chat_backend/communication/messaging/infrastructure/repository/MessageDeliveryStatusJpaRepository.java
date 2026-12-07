package com.ec.chat_backend.communication.messaging.infrastructure.repository;

import com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageDeliveryStatusEntity;
import com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data repository for recipient-specific message delivery states.
 */
public interface MessageDeliveryStatusJpaRepository extends JpaRepository<MessageDeliveryStatusEntity, String> {
    /**
     * Finds a delivery-status row for one message and recipient.
     * @param messageId message identifier
     * @param userId recipient account identifier
     * @return matching row when present
     */
    Optional<MessageDeliveryStatusEntity> findByMessageIdAndUserId(String messageId, String userId);
    /**
     * Lists all recipient delivery states for a message.
     * @param messageId message identifier
     * @return delivery-status rows for the message
     */
    List<MessageDeliveryStatusEntity> findByMessageId(String messageId);

    /**
     * Counts unread, non-deleted messages for a recipient in one conversation.
     * @param userId recipient account identifier
     * @param conversationId conversation identifier
     * @return number of unread messages
     */
    @Query("SELECT COUNT(s) FROM MessageDeliveryStatusEntity s " +
           "JOIN MessageEntity m ON s.messageId = m.id " +
           "WHERE s.userId = :userId AND m.conversationId = :conversationId " +
           "AND s.status <> 'READ' AND m.deletedAt IS NULL")
    long countUnreadByUserIdAndConversationId(@Param("userId") String userId, @Param("conversationId") String conversationId);
}
