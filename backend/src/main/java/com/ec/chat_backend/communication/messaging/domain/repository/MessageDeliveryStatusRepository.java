package com.ec.chat_backend.communication.messaging.domain.repository;

import com.ec.chat_backend.communication.messaging.domain.model.MessageDeliveryStatus;
import java.util.List;
import java.util.Optional;

/**
 * Persistence port for per-recipient message delivery and read-state records.
 */
public interface MessageDeliveryStatusRepository {
    /**
     * Persists a delivery-status record.
     * @param status delivery-status record to save
     * @return saved record
     */
    MessageDeliveryStatus save(MessageDeliveryStatus status);
    /**
     * Looks up a delivery-status record by identifier.
     * @param id delivery-status record identifier
     * @return matching record when present
     */
    Optional<MessageDeliveryStatus> findById(String id);
    /**
     * Finds the delivery status for one message and recipient pair.
     * @param messageId message identifier
     * @param userId recipient account identifier
     * @return matching record when present
     */
    Optional<MessageDeliveryStatus> findByMessageIdAndUserId(String messageId, String userId);
    /**
     * Lists delivery-status records associated with a message.
     * @param messageId message identifier
     * @return delivery-status records for the message
     */
    List<MessageDeliveryStatus> findByMessageId(String messageId);
    /**
     * Deletes a delivery-status record by identifier.
     * @param id delivery-status record identifier
     */
    void delete(String id);
    /**
     * Counts unread message statuses for a recipient within a conversation.
     * @param userId recipient account identifier
     * @param conversationId conversation identifier
     * @return unread message count
     */
    long countUnreadByUserIdAndConversationId(String userId, String conversationId);
}
