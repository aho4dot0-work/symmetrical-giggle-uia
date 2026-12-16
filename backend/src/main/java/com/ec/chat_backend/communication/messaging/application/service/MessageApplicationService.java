package com.ec.chat_backend.communication.messaging.application.service;

import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.model.MessagePage;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageRepository;
import com.ec.chat_backend.communication.messaging.application.event.MessageRealtimeEventPublisher;
import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

/**
 * Coordinates message creation, history retrieval, editing, deletion, and reactions.
 *
 * <p>The service validates conversation membership and applies sender/admin permissions
 * before delegating persistence operations.
 */
@Service
public class MessageApplicationService {

    /** Domain port for message aggregates and history queries. */
    private final MessageRepository messageRepository;
    /** Domain port used to update the containing conversation. */
    private final ConversationRepository conversationRepository;
    /** Application component responsible for conversation and message access authorization. */
    private final MessageAuthorizationService authorizationService;
    /** Application service that validates and consumes uploads owned by the sender. */
    private final PendingAttachmentService pendingAttachmentService;
    /** Repository used to resolve sender and recipient account details. */
    private final com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository userAccountRepository;
    /** Application service responsible for recipient delivery states and notifications. */
    private final MessageRecipientNotificationService recipientNotificationService;
    /** Publishes versioned message lifecycle events after successful transaction commits. */
    private final MessageRealtimeEventPublisher realtimeEventPublisher;

    /**
     * Creates the service with message, conversation, identity, and notification dependencies.
     * @param messageRepository message persistence port
     * @param conversationRepository conversation persistence port
     * @param authorizationService centralized conversation and message authorization
     * @param pendingAttachmentService validates and consumes sender-owned pending uploads
     * @param userAccountRepository account lookup port
     * @param recipientNotificationService delivery-state and recipient-notification coordinator
     * @param realtimeEventPublisher transaction-bound real-time event publisher
     */
    public MessageApplicationService(
            MessageRepository messageRepository,
            ConversationRepository conversationRepository,
            MessageAuthorizationService authorizationService,
            PendingAttachmentService pendingAttachmentService,
            com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository userAccountRepository,
            MessageRecipientNotificationService recipientNotificationService,
            MessageRealtimeEventPublisher realtimeEventPublisher) {
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
        this.authorizationService = authorizationService;
        this.pendingAttachmentService = pendingAttachmentService;
        this.userAccountRepository = userAccountRepository;
        this.recipientNotificationService = recipientNotificationService;
        this.realtimeEventPublisher = realtimeEventPublisher;
    }

    /**
     * Sends a message after checking idempotency, conversation membership, and recipient availability.
     *
     * <p>The operation persists attachments, creates per-recipient delivery states, updates
     * conversation activity, and emits notifications for active recipients.
     * @param conversationId target conversation identifier
     * @param senderId sending account identifier
     * @param content message text; may be empty when attachments are supplied
     * @param clientMessageId client-generated idempotency key
     * @param replyToId optional identifier of the message being replied to
     * @param attachmentRequests optional references to previously uploaded attachment identifiers
     * @return persisted message aggregate, or the existing aggregate for a repeated idempotency key
     * @throws IllegalArgumentException when content and attachments are both absent or the conversation is missing
     * @throws IllegalStateException when the sender is not an active participant or a direct recipient is unavailable
     */
    @Transactional
    public Message sendMessage(String conversationId, String senderId, String content, String clientMessageId, String replyToId, java.util.List<com.ec.chat_backend.communication.messaging.presentation.AttachmentRequest> attachmentRequests) {
        if ((content == null || content.trim().isEmpty()) && (attachmentRequests == null || attachmentRequests.isEmpty())) {
            throw new IllegalArgumentException("Message must have content or at least one attachment. Provided content: [" + content + "], attachments count: " + (attachmentRequests != null ? attachmentRequests.size() : "null"));
        }

        // Validate membership before returning an idempotent result.
        Conversation conversation = authorizationService.requireActiveParticipant(conversationId, senderId);
        authorizationService.requireCanSendMessage(conversationId, senderId);

        // Check idempotency: if the same sender-scoped key exists, return its message.
        Optional<Message> existing = messageRepository.findByClientMessageId(senderId, clientMessageId);
        if (existing.isPresent()) {
            if (!conversationId.equals(existing.get().getConversationId())) {
                throw new IllegalStateException("Client message identifier is already used in another conversation");
            }
            return existing.get();
        }

        Message originalMessage = null;
        if (replyToId != null) {
            originalMessage = messageRepository.findById(replyToId)
                    .orElseThrow(() -> new IllegalArgumentException("Reply target message not found"));
            if (!conversationId.equals(originalMessage.getConversationId())) {
                throw new IllegalArgumentException("Reply target must belong to the same conversation");
            }
            if (originalMessage.isDeleted()) {
                throw new IllegalArgumentException("Cannot reply to a deleted message");
            }
        }

        // Check if other participant is unavailable in DIRECT conversation
        if (conversation.getType() == com.ec.chat_backend.communication.conversation.domain.model.ConversationType.DIRECT) {
            String otherUserId = conversation.getParticipants().stream()
                    .map(com.ec.chat_backend.communication.conversation.domain.model.ConversationParticipant::getUserId)
                    .filter(id -> !id.equals(senderId))
                    .findFirst()
                    .orElse(null);
            
            if (otherUserId != null) {
                var otherUser = userAccountRepository.findById(otherUserId).orElse(null);
                if (otherUser != null && otherUser.getStatus() != null && 
                    otherUser.getStatus() == com.ec.chat_backend.identity.user.domain.model.UserStatus.DELETED) {
                    throw new IllegalStateException("You cannot send messages because the other user is no longer available");
                }
            }
        }

        // Create message
        Message message = new Message(conversationId, senderId, content, clientMessageId);
        message.setReplyToId(replyToId);
        
        message.setAttachments(pendingAttachmentService.claimForMessage(senderId, attachmentRequests));

        Message saved = messageRepository.save(message);

        // Update conversation updatedAt
        conversation.setUpdatedAt(saved.getCreatedAt());
        conversationRepository.save(conversation);

        recipientNotificationService.notifyRecipients(
                conversation, saved, senderId, content, originalMessage);
        realtimeEventPublisher.publishCreated(saved);

        return saved;
    }

    /**
     * Retrieves a message by identifier.
     * @param messageId message identifier
     * @return matching message aggregate
     * @throws IllegalArgumentException when the message does not exist
     */
    @Transactional(readOnly = true)
    public Message getMessage(String messageId) {
        return messageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found"));
    }

    /**
     * Retrieves a page of messages for a conversation.
     * @param conversationId conversation identifier
     * @param userId authenticated account identifier requesting the history
     * @param page zero-based page index
     * @param size maximum number of messages in the page
     * @return page of messages and pagination metadata
     */
    @Transactional(readOnly = true)
    public MessagePage getMessages(String conversationId, String userId, int page, int size) {
        authorizationService.requireActiveParticipant(conversationId, userId);
        return messageRepository.findByConversationId(conversationId, page, size);
    }

    /**
     * Retrieves messages created after the supplied timestamp.
     * @param conversationId conversation identifier
     * @param userId authenticated account identifier requesting the updates
     * @param after exclusive lower-bound timestamp
     * @return messages newer than the supplied timestamp
     */
    @Transactional(readOnly = true)
    public java.util.List<Message> getMessagesAfter(String conversationId, String userId, java.time.Instant after) {
        authorizationService.requireActiveParticipant(conversationId, userId);
        return messageRepository.findNewerThan(conversationId, after);
    }

    /**
     * Retrieves messages after a composite timestamp and identifier cursor.
     * @param conversationId conversation identifier
     * @param userId authenticated account identifier requesting the updates
     * @param after timestamp boundary
     * @param afterId identifier boundary for messages sharing the timestamp
     * @return newer messages in ascending timestamp and identifier order
     */
    @Transactional(readOnly = true)
    public java.util.List<Message> getMessagesAfter(
            String conversationId, String userId, java.time.Instant after, String afterId) {
        authorizationService.requireActiveParticipant(conversationId, userId);
        return messageRepository.findNewerThan(conversationId, after, afterId);
    }

    /**
     * Edits a message when the actor is its sender or an active conversation administrator.
     * @param conversationId conversation identifier from the request route
     * @param messageId message identifier
     * @param newContent replacement content
     * @param editorId account identifier of the actor
     * @return persisted message after the edit
     * @throws IllegalStateException when the actor lacks edit permission
     */
    @Transactional
    public Message editMessage(String conversationId, String messageId, String newContent, String editorId) {
        Message message = authorizationService.requireMessageModificationAccess(
                conversationId, messageId, editorId);

        message.edit(newContent, editorId);
        Message saved = messageRepository.save(message);
        realtimeEventPublisher.publishUpdated(saved);
        return saved;
    }

    /**
     * Soft-deletes a message when the actor is its sender or an active conversation administrator.
     * @param conversationId conversation identifier from the request route
     * @param messageId message identifier
     * @param deleterId account identifier of the actor
     * @param reason optional deletion reason supplied by the caller
     * @throws IllegalStateException when the actor lacks delete permission
     */
    @Transactional
    public void deleteMessage(String conversationId, String messageId, String deleterId, String reason) {
        Message message = authorizationService.requireMessageModificationAccess(
                conversationId, messageId, deleterId);

        message.delete(deleterId, reason);
        Message saved = messageRepository.save(message);
        realtimeEventPublisher.publishDeleted(saved);
    }

    /**
     * Adds or updates a reaction after confirming that the message exists.
     * @param conversationId conversation identifier from the request route
     * @param messageId message identifier
     * @param userId reacting account identifier
     * @param reaction reaction token or emoji value
     * @throws IllegalArgumentException when the message does not exist
     */
    @Transactional
    public void addReaction(String conversationId, String messageId, String userId, String reaction) {
        authorizationService.requireMessageAccess(conversationId, messageId, userId);
        messageRepository.saveReaction(messageId, userId, reaction);
    }

    /**
     * Removes the reaction associated with a message and account pair.
     * @param conversationId conversation identifier from the request route
     * @param messageId message identifier
     * @param userId reacting account identifier
     */
    @Transactional
    public void removeReaction(String conversationId, String messageId, String userId) {
        authorizationService.requireMessageAccess(conversationId, messageId, userId);
        messageRepository.deleteReaction(messageId, userId);
    }


}
