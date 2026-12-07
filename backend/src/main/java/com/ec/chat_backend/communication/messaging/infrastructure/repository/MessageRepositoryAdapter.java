package com.ec.chat_backend.communication.messaging.infrastructure.repository;

import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.model.MessagePage;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageRepository;
import com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
public class MessageRepositoryAdapter implements MessageRepository {

    private final MessageJpaRepository jpa;
    private final com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageReactionRepository reactionJpa;

    public MessageRepositoryAdapter(
            MessageJpaRepository jpa, 
            com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageReactionRepository reactionJpa) {
        this.jpa = jpa;
        this.reactionJpa = reactionJpa;
    }

    @Override
    public Message save(Message message) {
        MessageEntity entity = mapToEntity(message);
        MessageEntity saved = jpa.save(entity);
        message.setId(saved.getId());
        return message;
    }

    @Override
    public Optional<Message> findById(String id) {
        return jpa.findById(id).map(this::mapToDomain);
    }

    @Override
    public Optional<Message> findByClientMessageId(String senderId, String clientMessageId) {
        return jpa.findByClientMessageId(senderId, clientMessageId).map(this::mapToDomain);
    }

    @Override
    public MessagePage findByConversationId(String conversationId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(Math.max(0, page), Math.max(1, size), Sort.by("createdAt").descending());
        Page<MessageEntity> result = jpa.findByConversationIdActive(conversationId, pageRequest);
        java.util.List<Message> items = result.stream().map(this::mapToDomain).toList();
        boolean hasMore = page < (result.getTotalElements() / Math.max(1, size));
        return new MessagePage(items, result.getTotalElements(), page, size, hasMore);
    }

    @Override
    public java.util.List<Message> findNewerThan(String conversationId, java.time.Instant after) {
        return jpa.findByConversationIdAndCreatedAtAfter(conversationId, after).stream()
                .map(this::mapToDomain)
                .toList();
    }

    @Override
    public void delete(String id) {
        jpa.deleteById(id);
    }

    @Override
    public void saveReaction(String messageId, String userId, String reaction) {
        var entity = reactionJpa.findByMessageIdAndUserId(messageId, userId)
                .orElse(new com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageReactionEntity());
        
        entity.setMessageId(messageId);
        entity.setUserId(userId);
        entity.setReaction(reaction);
        entity.setCreatedAt(java.time.Instant.now());
        
        reactionJpa.save(entity);
    }

    @Override
    public void deleteReaction(String messageId, String userId) {
        reactionJpa.deleteByMessageIdAndUserId(messageId, userId);
    }

    private Message mapToDomain(MessageEntity entity) {
        java.util.List<com.ec.chat_backend.communication.messaging.domain.model.Attachment> attachments = null;
        if (entity.getAttachments() != null) {
            attachments = entity.getAttachments().stream()
                .map(a -> com.ec.chat_backend.communication.messaging.domain.model.Attachment.builder()
                        .id(a.getId())
                        .messageId(a.getMessageId())
                        .type(a.getType())
                        .mediaType(a.getMediaType())
                        .url(a.getUrl())
                        .thumbnailUrl(a.getThumbnailUrl())
                        .fileName(a.getFileName())
                        .fileSize(a.getFileSize())
                        .createdAt(a.getCreatedAt())
                        .build())
                .collect(java.util.stream.Collectors.toList());
        }

        java.util.List<com.ec.chat_backend.communication.messaging.domain.model.MessageReaction> reactions = null;
        if (entity.getReactions() != null) {
            reactions = entity.getReactions().stream()
                .map(r -> com.ec.chat_backend.communication.messaging.domain.model.MessageReaction.builder()
                        .userId(r.getUserId())
                        .reaction(r.getReaction())
                        .createdAt(r.getCreatedAt())
                        .build())
                .collect(java.util.stream.Collectors.toList());
        }

        return Message.builder()
                .id(entity.getId())
                .conversationId(entity.getConversationId())
                .senderId(entity.getSenderId())
                .content(entity.getContent())
                .clientMessageId(entity.getClientMessageId())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .editedAt(entity.getEditedAt())
                .editedBy(entity.getEditedBy())
                .deletedAt(entity.getDeletedAt())
                .deletedBy(entity.getDeletedBy())
                .replyToId(entity.getReplyToId())
                .version(entity.getVersion())
                .attachments(attachments)
                .reactions(reactions)
                .build();
    }

    private MessageEntity mapToEntity(Message message) {
        MessageEntity entity = new MessageEntity();
        entity.setId(message.getId());
        entity.setConversationId(message.getConversationId());
        entity.setSenderId(message.getSenderId());
        entity.setContent(message.getContent());
        entity.setClientMessageId(message.getClientMessageId());
        entity.setStatus(message.getStatus());
        entity.setCreatedAt(message.getCreatedAt());
        entity.setEditedAt(message.getEditedAt());
        entity.setEditedBy(message.getEditedBy());
        entity.setDeletedAt(message.getDeletedAt());
        entity.setDeletedBy(message.getDeletedBy());
        entity.setReplyToId(message.getReplyToId());
        entity.setVersion(message.getVersion());
        
        if (message.getAttachments() != null) {
            java.util.List<com.ec.chat_backend.communication.messaging.infrastructure.persistence.AttachmentEntity> attachmentEntities = message.getAttachments().stream()
                .map(a -> {
                    com.ec.chat_backend.communication.messaging.infrastructure.persistence.AttachmentEntity ae = new com.ec.chat_backend.communication.messaging.infrastructure.persistence.AttachmentEntity();
                    ae.setId(a.getId());
                    ae.setMessage(entity);
                    ae.setType(a.getType());
                    ae.setMediaType(a.getMediaType());
                    ae.setUrl(a.getUrl());
                    ae.setThumbnailUrl(a.getThumbnailUrl());
                    ae.setFileName(a.getFileName());
                    ae.setFileSize(a.getFileSize());
                    ae.setCreatedAt(a.getCreatedAt());
                    return ae;
                })
                .collect(java.util.stream.Collectors.toList());
            entity.setAttachments(attachmentEntities);
        }

        if (message.getReactions() != null) {
            java.util.List<com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageReactionEntity> reactionEntities = message.getReactions().stream()
                .map(r -> {
                    com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageReactionEntity re = new com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageReactionEntity();
                    re.setMessageId(message.getId());
                    re.setUserId(r.getUserId());
                    re.setReaction(r.getReaction());
                    re.setCreatedAt(r.getCreatedAt());
                    re.setMessage(entity);
                    return re;
                })
                .collect(java.util.stream.Collectors.toList());
            entity.setReactions(reactionEntities);
        }

        return entity;
    }
}
