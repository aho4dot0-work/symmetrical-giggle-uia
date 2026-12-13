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

/**
 * Adapts message aggregates to JPA entities and coordinates message-reaction persistence.
 *
 * <p>Attachment and reaction child rows are mapped as part of the message aggregate.
 */
@Component
public class MessageRepositoryAdapter implements MessageRepository {

    /** Spring Data repository for message rows and history queries. */
    private final MessageJpaRepository jpa;
    /** Spring Data repository for message reaction rows. */
    private final com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageReactionRepository reactionJpa;

    /**
     * Creates the adapter with message and reaction repositories.
     * @param jpa repository for message entities
     * @param reactionJpa repository for message reaction entities
     */
    public MessageRepositoryAdapter(
            MessageJpaRepository jpa, 
            com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageReactionRepository reactionJpa) {
        this.jpa = jpa;
        this.reactionJpa = reactionJpa;
    }

    /**
     * Persists a message aggregate and copies the saved identifier to the domain object.
     * @param message message aggregate to save
     * @return supplied message with its persisted identifier
     */
    @Override
    public Message save(Message message) {
        MessageEntity entity = mapToEntity(message);
        MessageEntity saved = jpa.save(entity);
        message.setId(saved.getId());
        return message;
    }

    /**
     * Retrieves a message and maps its attachments and reactions.
     * @param id message identifier
     * @return mapped message when present
     */
    @Override
    public Optional<Message> findById(String id) {
        return jpa.findById(id).map(this::mapToDomain);
    }

    /**
     * Retrieves an existing message using the sender-scoped idempotency key.
     * @param senderId sending account identifier
     * @param clientMessageId client-generated message identifier
     * @return mapped message when the key has already been used
     */
    @Override
    public Optional<Message> findByClientMessageId(String senderId, String clientMessageId) {
        return jpa.findByClientMessageId(senderId, clientMessageId).map(this::mapToDomain);
    }

    /**
     * Resolves the conversation owning an attachment URL from persisted message data.
     *
     * @param attachmentUrl exact persisted attachment URL
     * @return owning conversation identifier when the attachment is linked to an active message
     */
    @Override
    public java.util.List<String> findConversationIdsByAttachmentUrl(String attachmentUrl) {
        return jpa.findConversationIdsByAttachmentUrl(attachmentUrl);
    }

    /**
     * Retrieves a descending-creation-time page of active messages for a conversation.
     * @param conversationId conversation identifier
     * @param page zero-based page index
     * @param size maximum number of results
     * @return message page with total-result and has-more metadata
     */
    @Override
    public MessagePage findByConversationId(String conversationId, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, size);
        PageRequest pageRequest = PageRequest.of(
                safePage, safeSize, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        Page<MessageEntity> result = jpa.findByConversationIdActive(conversationId, pageRequest);
        java.util.List<Message> items = result.stream().map(this::mapToDomain).toList();
        boolean hasMore = ((long) safePage + 1) * safeSize < result.getTotalElements();
        return new MessagePage(
                items, result.getTotalElements(), safePage, safeSize, hasMore);
    }

    /**
     * Retrieves active messages created after a supplied timestamp.
     * @param conversationId conversation identifier
     * @param after exclusive lower-bound timestamp
     * @return newer messages in ascending creation order
     */
    @Override
    public java.util.List<Message> findNewerThan(String conversationId, java.time.Instant after) {
        return jpa.findByConversationIdAndCreatedAtAfter(conversationId, after).stream()
                .map(this::mapToDomain)
                .toList();
    }

    /**
     * Retrieves active messages after a composite timestamp and identifier cursor.
     * @param conversationId conversation identifier
     * @param after timestamp boundary
     * @param afterId identifier boundary for messages sharing the timestamp
     * @return newer messages in ascending timestamp and identifier order
     */
    @Override
    public java.util.List<Message> findNewerThan(
            String conversationId, java.time.Instant after, String afterId) {
        return jpa.findByConversationIdAndCreatedAtAfterOrSameTimestampWithIdAfter(
                        conversationId, after, afterId).stream()
                .map(this::mapToDomain)
                .toList();
    }

    /**
     * Deletes the message row by identifier.
     * @param id message identifier
     */
    @Override
    public void delete(String id) {
        jpa.deleteById(id);
    }

    /**
     * Creates or updates the reaction associated with a message and user pair.
     * @param messageId message identifier
     * @param userId reacting account identifier
     * @param reaction reaction token or emoji value
     */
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

    /**
     * Removes the reaction associated with a message and user pair.
     * @param messageId message identifier
     * @param userId reacting account identifier
     */
    @Override
    public void deleteReaction(String messageId, String userId) {
        reactionJpa.deleteByMessageIdAndUserId(messageId, userId);
    }

    /**
     * Maps a message entity and its child rows to the domain aggregate.
     * @param entity message persistence entity
     * @return domain message including attachment and reaction values
     */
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

    /**
     * Maps a message aggregate and its child collections to persistence entities.
     * @param message domain aggregate to map
     * @return JPA message entity with attachment and reaction children
     */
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
