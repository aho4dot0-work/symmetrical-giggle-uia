package com.ec.chat_backend.communication.messaging.domain.repository;

import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.model.MessagePage;
import java.util.Optional;

/**
 * Persistence port for message aggregates, history queries, and reactions.
 */
public interface MessageRepository {
    /**
     * Persists a message aggregate.
     * @param message message to save
     * @return saved message
     */
    Message save(Message message);
    /**
     * Looks up a message by identifier.
     * @param id message identifier
     * @return matching message when present
     */
    Optional<Message> findById(String id);
    /**
     * Finds a message using the sender-scoped client idempotency key.
     * @param senderId sending account identifier
     * @param clientMessageId client-generated message identifier
     * @return existing message when the idempotency key has already been used
     */
    Optional<Message> findByClientMessageId(String senderId, String clientMessageId);
    /**
     * Retrieves a page of messages for a conversation.
     * @param conversationId conversation identifier
     * @param page zero-based page index
     * @param size maximum number of results
     * @return message page and pagination metadata
     */
    MessagePage findByConversationId(String conversationId, int page, int size);
    /**
     * Finds messages in the conversation created after the supplied instant.
     * @param conversationId conversation identifier
     * @param after exclusive lower-bound timestamp
     * @return messages newer than the supplied timestamp
     */
    java.util.List<Message> findNewerThan(String conversationId, java.time.Instant after);
    /**
     * Deletes a message by identifier.
     * @param id message identifier
     */
    void delete(String id);

    /**
     * Persists or updates a user's reaction to a message.
     * @param messageId message identifier
     * @param userId reacting account identifier
     * @param reaction reaction token or emoji value
     */
    void saveReaction(String messageId, String userId, String reaction);
    /**
     * Deletes a user's reaction from a message.
     * @param messageId message identifier
     * @param userId reacting account identifier
     */
    void deleteReaction(String messageId, String userId);
}
