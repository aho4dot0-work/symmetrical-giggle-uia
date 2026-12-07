package com.ec.chat_backend.communication.conversation.infrastructure.repository;

import com.ec.chat_backend.communication.conversation.infrastructure.persistence.ConversationParticipantEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ConversationParticipantJpaRepository extends JpaRepository<ConversationParticipantEntity, String> {
    List<ConversationParticipantEntity> findByConversationId(String conversationId);

    @Query("SELECT p FROM ConversationParticipantEntity p WHERE p.conversationId = :conversationId AND p.leftAt IS NULL")
    List<ConversationParticipantEntity> findActiveByConversationId(@Param("conversationId") String conversationId);

    Optional<ConversationParticipantEntity> findByConversationIdAndUserId(String conversationId, String userId);

    @Query("SELECT COUNT(p) FROM ConversationParticipantEntity p WHERE p.conversationId = :conversationId AND p.leftAt IS NULL")
    int countActiveByConversationId(@Param("conversationId") String conversationId);

    void deleteByConversationIdAndUserId(String conversationId, String userId);

    void deleteByConversationId(String conversationId);
}
