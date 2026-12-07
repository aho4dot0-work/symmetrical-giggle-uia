package com.ec.chat_backend.communication.messaging.infrastructure.repository;

import com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface MessageJpaRepository extends JpaRepository<MessageEntity, String> {
    @Query("SELECT m FROM MessageEntity m WHERE m.conversationId = :conversationId AND m.deletedAt IS NULL ORDER BY m.createdAt DESC")
    Page<MessageEntity> findByConversationIdActive(@Param("conversationId") String conversationId, Pageable pageable);

    @Query("SELECT m FROM MessageEntity m WHERE m.senderId = :senderId AND m.clientMessageId = :clientMessageId")
    Optional<MessageEntity> findByClientMessageId(@Param("senderId") String senderId, @Param("clientMessageId") String clientMessageId);

    @Query("SELECT m FROM MessageEntity m WHERE m.conversationId = :conversationId AND m.createdAt > :after AND m.deletedAt IS NULL ORDER BY m.createdAt ASC")
    java.util.List<MessageEntity> findByConversationIdAndCreatedAtAfter(@Param("conversationId") String conversationId, @Param("after") java.time.Instant after);
}
