package com.ec.chat_backend.communication.conversation.infrastructure.repository;

import com.ec.chat_backend.communication.conversation.infrastructure.persistence.ConversationEntity;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface ConversationJpaRepository extends JpaRepository<ConversationEntity, String> {
    @Query("SELECT c FROM ConversationEntity c " +
           "JOIN ConversationParticipantEntity p ON c.id = p.conversationId " +
           "WHERE p.userId = :userId AND p.leftAt IS NULL " +
           "ORDER BY c.updatedAt DESC")
    Page<ConversationEntity> findActiveByUserId(@Param("userId") String userId, Pageable pageable);

    @Query("SELECT c FROM ConversationEntity c " +
           "JOIN ConversationParticipantEntity p ON c.id = p.conversationId " +
           "WHERE p.userId = :userId AND p.leftAt IS NULL AND c.conversationType = :type " +
           "ORDER BY c.updatedAt DESC")
    Page<ConversationEntity> findActiveByUserIdAndType(@Param("userId") String userId, @Param("type") ConversationType type, Pageable pageable);

    @Query("SELECT DISTINCT c FROM ConversationEntity c " +
           "WHERE c.conversationType = 'DIRECT' " +
           "AND EXISTS (SELECT 1 FROM ConversationParticipantEntity p1 WHERE p1.conversationId = c.id AND p1.userId = :userId1 AND p1.leftAt IS NULL) " +
           "AND EXISTS (SELECT 1 FROM ConversationParticipantEntity p2 WHERE p2.conversationId = c.id AND p2.userId = :userId2 AND p2.leftAt IS NULL) " +
           "AND (SELECT COUNT(DISTINCT p.userId) FROM ConversationParticipantEntity p WHERE p.conversationId = c.id AND p.leftAt IS NULL) = 2 " +
           "ORDER BY c.updatedAt DESC, c.createdAt DESC")
    java.util.List<ConversationEntity> findDirectConversations(@Param("userId1") String userId1, @Param("userId2") String userId2);
}
