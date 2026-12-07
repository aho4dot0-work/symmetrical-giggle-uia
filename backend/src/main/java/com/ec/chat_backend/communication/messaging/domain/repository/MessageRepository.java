package com.ec.chat_backend.communication.messaging.domain.repository;

import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.model.MessagePage;
import java.util.Optional;

public interface MessageRepository {
    Message save(Message message);
    Optional<Message> findById(String id);
    Optional<Message> findByClientMessageId(String senderId, String clientMessageId);
    MessagePage findByConversationId(String conversationId, int page, int size);
    java.util.List<Message> findNewerThan(String conversationId, java.time.Instant after);
    void delete(String id);

    void saveReaction(String messageId, String userId, String reaction);
    void deleteReaction(String messageId, String userId);
}
