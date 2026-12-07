package com.ec.chat_backend.communication.messaging.infrastructure.repository;

import com.ec.chat_backend.communication.messaging.domain.model.MessageDeliveryStatus;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageDeliveryStatusRepository;
import com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageDeliveryStatusEntity;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
public class MessageDeliveryStatusRepositoryAdapter implements MessageDeliveryStatusRepository {

    private final MessageDeliveryStatusJpaRepository jpa;

    public MessageDeliveryStatusRepositoryAdapter(MessageDeliveryStatusJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public MessageDeliveryStatus save(MessageDeliveryStatus status) {
        MessageDeliveryStatusEntity entity = mapToEntity(status);
        MessageDeliveryStatusEntity saved = jpa.save(entity);
        status.setId(saved.getId());
        return status;
    }

    @Override
    public Optional<MessageDeliveryStatus> findById(String id) {
        return jpa.findById(id).map(this::mapToDomain);
    }

    @Override
    public Optional<MessageDeliveryStatus> findByMessageIdAndUserId(String messageId, String userId) {
        return jpa.findByMessageIdAndUserId(messageId, userId).map(this::mapToDomain);
    }

    @Override
    public List<MessageDeliveryStatus> findByMessageId(String messageId) {
        return jpa.findByMessageId(messageId).stream().map(this::mapToDomain).toList();
    }

    @Override
    public void delete(String id) {
        jpa.deleteById(id);
    }

    @Override
    public long countUnreadByUserIdAndConversationId(String userId, String conversationId) {
        return jpa.countUnreadByUserIdAndConversationId(userId, conversationId);
    }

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
