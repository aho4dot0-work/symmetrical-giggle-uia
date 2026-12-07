package com.ec.chat_backend.communication.conversation.domain.repository;

import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationPage;
import java.util.Optional;

public interface ConversationRepository {
    Conversation save(Conversation conversation);
    Optional<Conversation> findById(String id);
    ConversationPage findByUserId(String userId, int page, int size);
    ConversationPage findByUserIdAndType(String userId, String type, int page, int size);
    Optional<Conversation> findDirectConversation(String userId1, String userId2);
    void delete(String id);
}
