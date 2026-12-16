package com.ec.chat_backend.communication.messaging.infrastructure.repository;

import com.ec.chat_backend.communication.messaging.infrastructure.persistence.MessageEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data repository for message rows and conversation-history queries.
 */
public interface MessageJpaRepository extends JpaRepository<MessageEntity, String> {
    /**
     * Retrieves non-deleted messages in a conversation, newest first.
     * @param conversationId conversation identifier
     * @param pageable pagination and sorting configuration
     * @return page of active message entities
     */
    @Query("SELECT m FROM MessageEntity m WHERE m.conversationId = :conversationId AND m.deletedAt IS NULL")
    Page<MessageEntity> findByConversationIdActive(@Param("conversationId") String conversationId, Pageable pageable);

    /**
     * Finds a message by the sender-scoped client idempotency key.
     * @param senderId sending account identifier
     * @param clientMessageId client-generated message identifier
     * @return matching message entity when present
     */
    @Query("SELECT m FROM MessageEntity m WHERE m.senderId = :senderId AND m.clientMessageId = :clientMessageId")
    Optional<MessageEntity> findByClientMessageId(@Param("senderId") String senderId, @Param("clientMessageId") String clientMessageId);

    /**
     * Finds the conversation identifier for a persisted attachment URL.
     *
     * @param attachmentUrl exact URL stored on an attachment row
     * @return owning conversation identifier when the attachment belongs to an active message
     */
    @Query("SELECT DISTINCT m.conversationId FROM MessageEntity m JOIN m.attachments a WHERE a.url = :attachmentUrl AND m.deletedAt IS NULL")
    List<String> findConversationIdsByAttachmentUrl(@Param("attachmentUrl") String attachmentUrl);

    /**
     * Retrieves every persisted attachment URL, including attachments of soft-deleted messages.
     *
     * @return distinct attachment URLs that must be retained by local storage cleanup
     */
    @Query("SELECT DISTINCT a.url FROM MessageEntity m JOIN m.attachments a")
    List<String> findAllAttachmentUrls();

    /**
     * Retrieves non-deleted messages created after the supplied timestamp.
     * @param conversationId conversation identifier
     * @param after exclusive lower-bound timestamp
     * @return newer message entities in ascending creation order
     */
    @Query("SELECT m FROM MessageEntity m WHERE m.conversationId = :conversationId AND m.createdAt > :after AND m.deletedAt IS NULL ORDER BY m.createdAt ASC, m.id ASC")
    java.util.List<MessageEntity> findByConversationIdAndCreatedAtAfter(@Param("conversationId") String conversationId, @Param("after") java.time.Instant after);

    /**
     * Retrieves active messages after a composite timestamp and identifier cursor.
     * @param conversationId conversation identifier
     * @param after timestamp boundary
     * @param afterId identifier boundary for messages sharing the timestamp
     * @return newer message entities in ascending timestamp and identifier order
     */
    @Query("SELECT m FROM MessageEntity m WHERE m.conversationId = :conversationId AND m.deletedAt IS NULL AND (m.createdAt > :after OR (m.createdAt = :after AND m.id > :afterId)) ORDER BY m.createdAt ASC, m.id ASC")
    java.util.List<MessageEntity> findByConversationIdAndCreatedAtAfterOrSameTimestampWithIdAfter(
            @Param("conversationId") String conversationId,
            @Param("after") java.time.Instant after,
            @Param("afterId") String afterId);
}
