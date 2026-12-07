package com.ec.chat_backend.communication.messaging.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Spring Data repository for composite-key message reaction rows.
 */
@Repository
public interface MessageReactionRepository extends JpaRepository<MessageReactionEntity, MessageReactionEntity.MessageReactionId> {
    /**
     * Finds a reaction by the message and account that created it.
     * @param messageId message identifier
     * @param userId reacting account identifier
     * @return matching reaction when present
     */
    Optional<MessageReactionEntity> findByMessageIdAndUserId(String messageId, String userId);
    /**
     * Deletes the reaction associated with the message and account pair.
     * @param messageId message identifier
     * @param userId reacting account identifier
     */
    void deleteByMessageIdAndUserId(String messageId, String userId);
}
