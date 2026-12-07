package com.ec.chat_backend.communication.messaging.infrastructure.repository;

import com.ec.chat_backend.communication.messaging.domain.model.MessageDeliveryStatus;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageDeliveryStatusRepository;
import com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageDeliveryStatusEntity;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

/**
 * Adapts the message delivery-status domain port to Spring Data JPA.
 */
@Component
public class MessageDeliveryStatusRepositoryAdapter implements MessageDeliveryStatusRepository {

    /** Spring Data repository used to persist recipient delivery states. */
    private final MessageDeliveryStatusJpaRepository jpa;

    /**
     * Creates the adapter with its JPA repository dependency.
     * @param jpa repository for message delivery-status entities
     */
    public MessageDeliveryStatusRepositoryAdapter(MessageDeliveryStatusJpaRepository jpa) {
        this.jpa = jpa;
    }

    /**
     * Persists a delivery-status record and copies its generated identifier to the domain object.
     * @param status recipient delivery state to save
     * @return supplied domain object with its persisted identifier
     */
    @Override
    public MessageDeliveryStatus save(MessageDeliveryStatus status) {
        MessageDeliveryStatusEntity entity = mapToEntity(status);
        MessageDeliveryStatusEntity saved = jpa.save(entity);
        status.setId(saved.getId());
        return status;
    }

    /**
     * Retrieves a delivery-status record by its identifier.
     * @param id delivery-status identifier
     * @return mapped domain record when present
     */
    @Override
    public Optional<MessageDeliveryStatus> findById(String id) {
        return jpa.findById(id).map(this::mapToDomain);
    }

    /**
     * Retrieves the state for one message and recipient pair.
     * @param messageId message identifier
     * @param userId recipient account identifier
     * @return mapped delivery state when present
     */
    @Override
    public Optional<MessageDeliveryStatus> findByMessageIdAndUserId(String messageId, String userId) {
        return jpa.findByMessageIdAndUserId(messageId, userId).map(this::mapToDomain);
    }

    /**
     * Retrieves all recipient delivery states for a message.
     * @param messageId message identifier
     * @return mapped delivery states
     */
    @Override
    public List<MessageDeliveryStatus> findByMessageId(String messageId) {
        return jpa.findByMessageId(messageId).stream().map(this::mapToDomain).toList();
    }

    /**
     * Deletes a delivery-status record by identifier.
     * @param id delivery-status identifier
     */
    @Override
    public void delete(String id) {
        jpa.deleteById(id);
    }

    /**
     * Counts unread messages for a recipient in a conversation.
     * @param userId recipient account identifier
     * @param conversationId conversation identifier
     * @return unread message count
     */
    @Override
    public long countUnreadByUserIdAndConversationId(String userId, String conversationId) {
        return jpa.countUnreadByUserIdAndConversationId(userId, conversationId);
    }

    /**
     * Maps a JPA entity to the delivery-status domain model.
     * @param entity persistence entity to map
     * @return domain delivery-status record
     */
    private MessageDeliveryStatus mapToDomain(MessageDeliveryStatusEntity entity) {
        return MessageDeliveryStatus.builder()
                .id(entity.getId())
                .messageId(entity.getMessageId())
                .userId(entity.getUserId())
                .status(entity.getStatus())
                .deliveredAt(entity.getDeliveredAt())
                .readAt(entity.getReadAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    /**
     * Maps a delivery-status domain record to its JPA entity.
     * @param status domain record to map
     * @return persistence entity containing the supplied values
     */
    private MessageDeliveryStatusEntity mapToEntity(MessageDeliveryStatus status) {
        MessageDeliveryStatusEntity entity = new MessageDeliveryStatusEntity();
        entity.setId(status.getId());
        entity.setMessageId(status.getMessageId());
        entity.setUserId(status.getUserId());
        entity.setStatus(status.getStatus());
        entity.setDeliveredAt(status.getDeliveredAt());
        entity.setReadAt(status.getReadAt());
        entity.setCreatedAt(status.getCreatedAt());
        return entity;
    }
}
