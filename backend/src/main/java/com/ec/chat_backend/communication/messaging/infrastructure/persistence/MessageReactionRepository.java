package com.ec.chat_backend.communication.messaging.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface MessageReactionRepository extends JpaRepository<MessageReactionEntity, MessageReactionEntity.MessageReactionId> {
    Optional<MessageReactionEntity> findByMessageIdAndUserId(String messageId, String userId);
    void deleteByMessageIdAndUserId(String messageId, String userId);
}
