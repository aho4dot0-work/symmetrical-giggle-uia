package com.ec.chat_backend.communication.conversation.infrastructure.repository;

import com.ec.chat_backend.communication.conversation.infrastructure.persistence.ConversationParticipantEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data repository for conversation participant membership rows.
 */
public interface ConversationParticipantJpaRepository extends JpaRepository<ConversationParticipantEntity, String> {
    /**
     * Lists all membership records for a conversation.
     * @param conversationId conversation identifier
     * @return membership entities associated with the conversation
     */
    List<ConversationParticipantEntity> findByConversationId(String conversationId);

    /**
     * Lists membership records that are currently active in a conversation.
     * @param conversationId conversation identifier
     * @return active participant entities
     */
    @Query("SELECT p FROM ConversationParticipantEntity p WHERE p.conversationId = :conversationId AND p.leftAt IS NULL")
    List<ConversationParticipantEntity> findActiveByConversationId(@Param("conversationId") String conversationId);

    /**
     * Finds the membership record for one account in one conversation.
     * @param conversationId conversation identifier
     * @param userId account identifier
     * @return matching membership entity when present
     */
    Optional<ConversationParticipantEntity> findByConversationIdAndUserId(String conversationId, String userId);

    /**
     * Counts active memberships in a conversation.
     * @param conversationId conversation identifier
     * @return number of active membership rows
     */
    @Query("SELECT COUNT(p) FROM ConversationParticipantEntity p WHERE p.conversationId = :conversationId AND p.leftAt IS NULL")
    int countActiveByConversationId(@Param("conversationId") String conversationId);

    /**
     * Deletes the membership record for the specified conversation and account.
     * @param conversationId conversation identifier
     * @param userId account identifier
     */
    void deleteByConversationIdAndUserId(String conversationId, String userId);

    /**
     * Deletes every membership row belonging to a conversation.
     * @param conversationId conversation identifier
     */
    void deleteByConversationId(String conversationId);
}
