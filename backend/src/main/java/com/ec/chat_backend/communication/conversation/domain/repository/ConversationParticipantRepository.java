package com.ec.chat_backend.communication.conversation.domain.repository;

import com.ec.chat_backend.communication.conversation.domain.model.ConversationParticipant;
import java.util.List;
import java.util.Optional;

/**
 * Persistence port for conversation membership records.
 */
public interface ConversationParticipantRepository {
    /**
     * Persists a participant membership record.
     * @param participant membership record to save
     * @return saved membership record
     */
    ConversationParticipant save(ConversationParticipant participant);
    /**
     * Looks up a membership record by its identifier.
     * @param id membership record identifier
     * @return matching record when present
     */
    Optional<ConversationParticipant> findById(String id);
    /**
     * Lists all membership records for a conversation.
     * @param conversationId conversation identifier
     * @return membership records associated with the conversation
     */
    List<ConversationParticipant> findByConversationId(String conversationId);
    /**
     * Lists active membership records for a conversation.
     * @param conversationId conversation identifier
     * @return membership records whose leave timestamp is unset
     */
    List<ConversationParticipant> findActiveByConversationId(String conversationId);
    /**
     * Finds the membership record for one account in one conversation.
     * @param conversationId conversation identifier
     * @param userId account identifier
     * @return matching membership record when present
     */
    Optional<ConversationParticipant> findByConversationIdAndUserId(String conversationId, String userId);
    /**
     * Deletes a membership record by its identifier.
     * @param id membership record identifier
     */
    void delete(String id);
    /**
     * Deletes the membership record for the supplied conversation and account.
     * @param conversationId conversation identifier
     * @param userId account identifier
     */
    void deleteByConversationIdAndUserId(String conversationId, String userId);
    /**
     * Counts active participants in a conversation.
     * @param conversationId conversation identifier
     * @return number of active participant records
     */
    int countActiveByConversationId(String conversationId);
}
