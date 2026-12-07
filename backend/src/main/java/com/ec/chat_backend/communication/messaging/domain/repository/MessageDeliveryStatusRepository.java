package com.ec.chat_backend.communication.messaging.domain.repository;

import com.ec.chat_backend.communication.messaging.domain.model.MessageDeliveryStatus;
import java.util.List;
import java.util.Optional;

public interface MessageDeliveryStatusRepository {
    MessageDeliveryStatus save(MessageDeliveryStatus status);
    Optional<MessageDeliveryStatus> findById(String id);
    Optional<MessageDeliveryStatus> findByMessageIdAndUserId(String messageId, String userId);
    List<MessageDeliveryStatus> findByMessageId(String messageId);
    void delete(String id);
    long countUnreadByUserIdAndConversationId(String userId, String conversationId);
}
