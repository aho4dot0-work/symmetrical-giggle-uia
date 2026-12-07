package com.ec.chat_backend.communication.conversation.domain.repository;

import com.ec.chat_backend.communication.conversation.domain.model.ConversationParticipant;
import java.util.List;
import java.util.Optional;

public interface ConversationParticipantRepository {
    ConversationParticipant save(ConversationParticipant participant);
    Optional<ConversationParticipant> findById(String id);
    List<ConversationParticipant> findByConversationId(String conversationId);
    List<ConversationParticipant> findActiveByConversationId(String conversationId);
    Optional<ConversationParticipant> findByConversationIdAndUserId(String conversationId, String userId);
    void delete(String id);
    void deleteByConversationIdAndUserId(String conversationId, String userId);
    int countActiveByConversationId(String conversationId);
}
