package com.ec.chat_backend.communication.messaging.infrastructure.repository;

import com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageDeliveryStatusEntity;
import com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface MessageDeliveryStatusJpaRepository extends JpaRepository<MessageDeliveryStatusEntity, String> {
    Optional<MessageDeliveryStatusEntity> findByMessageIdAndUserId(String messageId, String userId);
    List<MessageDeliveryStatusEntity> findByMessageId(String messageId);

    @Query("SELECT COUNT(s) FROM MessageDeliveryStatusEntity s " +
           "JOIN MessageEntity m ON s.messageId = m.id " +
           "WHERE s.userId = :userId AND m.conversationId = :conversationId " +
           "AND s.status <> 'READ' AND m.deletedAt IS NULL")
    long countUnreadByUserIdAndConversationId(@Param("userId") String userId, @Param("conversationId") String conversationId);
}
