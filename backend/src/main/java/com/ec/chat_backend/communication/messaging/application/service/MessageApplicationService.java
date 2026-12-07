package com.ec.chat_backend.communication.messaging.application.service;

import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.model.MessageDeliveryStatus;
import com.ec.chat_backend.communication.messaging.domain.model.MessagePage;
import com.ec.chat_backend.communication.messaging.domain.model.MessageStatus;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageRepository;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageDeliveryStatusRepository;
import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationRepository;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationParticipantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

/**
 * Coordinates message creation, history retrieval, editing, deletion, delivery state,
 * and reactions.
 *
 * <p>The service validates conversation membership and applies sender/admin permissions
 * before delegating persistence operations.
 */
@Service
public class MessageApplicationService {

    /** Domain port for message aggregates and history queries. */
    private final MessageRepository messageRepository;
    /** Domain port for recipient-specific delivery and read states. */
    private final MessageDeliveryStatusRepository deliveryStatusRepository;
    /** Domain port used to validate and update the containing conversation. */
    private final ConversationRepository conversationRepository;
    /** Domain port used to validate active membership and participant roles. */
    private final ConversationParticipantRepository participantRepository;
    /** Repository used to resolve sender and recipient account details. */
    private final com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository userAccountRepository;
    /** Application service used to notify active recipients about new messages. */
    private final com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService notificationApplicationService;

    /**
     * Creates the service with message, conversation, identity, and notification dependencies.
     * @param messageRepository message persistence port
     * @param deliveryStatusRepository recipient delivery-state persistence port
     * @param conversationRepository conversation persistence port
     * @param participantRepository conversation membership persistence port
     * @param userAccountRepository account lookup port
     * @param notificationApplicationService notification creation service
     */
    public MessageApplicationService(
            MessageRepository messageRepository,
            MessageDeliveryStatusRepository deliveryStatusRepository,
            ConversationRepository conversationRepository,
            ConversationParticipantRepository participantRepository,
            com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository userAccountRepository,
            com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService notificationApplicationService) {
        this.messageRepository = messageRepository;
        this.deliveryStatusRepository = deliveryStatusRepository;
        this.conversationRepository = conversationRepository;
        this.participantRepository = participantRepository;
        this.userAccountRepository = userAccountRepository;
        this.notificationApplicationService = notificationApplicationService;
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
     * @param attachmentRequests optional attachment metadata supplied by the client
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
        Conversation conversation = requireActiveParticipant(conversationId, senderId);

        // Check idempotency: if the same sender-scoped key exists, return its message.
        Optional<Message> existing = messageRepository.findByClientMessageId(senderId, clientMessageId);
        if (existing.isPresent()) {
            if (!conversationId.equals(existing.get().getConversationId())) {
                throw new IllegalStateException("Client message identifier is already used in another conversation");
            }
            return existing.get();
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
        
        if (attachmentRequests != null && !attachmentRequests.isEmpty()) {
            for (var req : attachmentRequests) {
                if (req.getType() == null) {
                    throw new IllegalArgumentException("Attachment type must not be null");
                }
                com.ec.chat_backend.communication.messaging.domain.model.Attachment attachment = new com.ec.chat_backend.communication.messaging.domain.model.Attachment(
                        req.getId(),
                        com.ec.chat_backend.communication.messaging.domain.model.AttachmentType.valueOf(req.getType().toUpperCase()),
                        req.getMediaType(),
                        req.getUrl(),
                        req.getThumbnailUrl(),
                        req.getFileName(),
                        req.getFileSize()
                );
                message.getAttachments().add(attachment);
            }
        }

        Message saved = messageRepository.save(message);

        // Update conversation updatedAt
        conversation.setUpdatedAt(saved.getCreatedAt());
        conversationRepository.save(conversation);

        // Notify participants and create delivery status
        var senderAccount = userAccountRepository.findById(senderId).orElse(null);
        String senderName = (senderAccount != null) ? senderAccount.getDisplayName() : "Someone";
        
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

        var activeParticipants = participantRepository.findActiveByConversationId(conversationId);
        for (var participant : activeParticipants) {
            if (!participant.getUserId().equals(senderId)) {
                MessageDeliveryStatus status = new MessageDeliveryStatus(saved.getId(), participant.getUserId());
                deliveryStatusRepository.save(status);

                // Determine notification type
                com.ec.chat_backend.engagement.notification.domain.model.NotificationType notifyType = com.ec.chat_backend.engagement.notification.domain.model.NotificationType.NEW_MESSAGE;
                String notifyTitle = "New message from " + senderName;
                
                if (originalMessage != null && participant.getUserId().equals(originalMessage.getSenderId())) {
                    notifyType = com.ec.chat_backend.engagement.notification.domain.model.NotificationType.REPLY_RECEIVED;
                    notifyTitle = senderName + " replied to your message";
                } else if (content != null && content.contains("@" + participant.getUserId())) { // Simple mention check by userId or should it be username?
                    // Assuming for simplicity we use @userId or some way to identify. 
                    // Let's use @ + username if we can.
                    notifyType = com.ec.chat_backend.engagement.notification.domain.model.NotificationType.MENTION;
                    notifyTitle = senderName + " mentioned you";
                }

                notificationApplicationService.createNotification(
                    participant.getUserId(),
                    notifyType,
                    notifyTitle,
                    content != null ? content : "Sent an attachment",
                    null,
                    java.util.Map.of(
                        "conversationId", conversationId,
                        "messageId", saved.getId(),
                        "senderId", senderId,
                        "action", "VIEW_CONVERSATION"
                    )
                );
            }
        }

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
     * @param page zero-based page index
     * @param size maximum number of messages in the page
     * @return page of messages and pagination metadata
     */
    @Transactional(readOnly = true)
    public MessagePage getMessages(String conversationId, String userId, int page, int size) {
        requireActiveParticipant(conversationId, userId);
        return messageRepository.findByConversationId(conversationId, page, size);
    }

    /**
     * Retrieves messages created after the supplied timestamp.
     * @param conversationId conversation identifier
     * @param after exclusive lower-bound timestamp
     * @return messages newer than the supplied timestamp
     */
    @Transactional(readOnly = true)
    public java.util.List<Message> getMessagesAfter(String conversationId, String userId, java.time.Instant after) {
        requireActiveParticipant(conversationId, userId);
        return messageRepository.findNewerThan(conversationId, after);
    }

    /**
     * Edits a message when the actor is its sender or an active conversation administrator.
     * @param messageId message identifier
     * @param newContent replacement content
     * @param editorId account identifier of the actor
     * @return persisted message after the edit
     * @throws IllegalStateException when the actor lacks edit permission
     */
    @Transactional
    public Message editMessage(String conversationId, String messageId, String newContent, String editorId) {
        Message message = requireMessageAccess(conversationId, messageId, editorId);
        
        // Allow edit by sender or conversation ADMIN
        boolean allowed = message.getSenderId().equals(editorId);
        if (!allowed) {
            var participantOpt = participantRepository.findByConversationIdAndUserId(message.getConversationId(), editorId);
            if (participantOpt.isPresent() && participantOpt.get().isActive() && participantOpt.get().getRole() == com.ec.chat_backend.communication.conversation.domain.model.ParticipantRole.ADMIN) {
                allowed = true;
            }
        }

        if (!allowed) {
            throw new IllegalStateException("Only the sender or conversation admin can edit this message");
        }

        message.edit(newContent, editorId);
        return messageRepository.save(message);
    }

    /**
     * Soft-deletes a message when the actor is its sender or an active conversation administrator.
     * @param messageId message identifier
     * @param deleterId account identifier of the actor
     * @param reason optional deletion reason supplied by the caller
     * @throws IllegalStateException when the actor lacks delete permission
     */
    @Transactional
    public void deleteMessage(String conversationId, String messageId, String deleterId, String reason) {
        Message message = requireMessageAccess(conversationId, messageId, deleterId);
        
        // Allow delete by sender or conversation ADMIN
        boolean allowed = message.getSenderId().equals(deleterId);
        if (!allowed) {
            var participantOpt = participantRepository.findByConversationIdAndUserId(message.getConversationId(), deleterId);
            if (participantOpt.isPresent() && participantOpt.get().isActive() && participantOpt.get().getRole() == com.ec.chat_backend.communication.conversation.domain.model.ParticipantRole.ADMIN) {
                allowed = true;
            }
        }

        if (!allowed) {
            throw new IllegalStateException("Only the sender or conversation admin can delete this message");
        }

        message.delete(deleterId, reason);
        messageRepository.save(message);
    }

    /**
     * Advances the recipient-specific delivery state when a record exists.
     * @param messageId message identifier
     * @param userId recipient account identifier
     */
    @Transactional
    public void markAsDelivered(String conversationId, String messageId, String userId) {
        requireMessageAccess(conversationId, messageId, userId);
        Optional<MessageDeliveryStatus> status = deliveryStatusRepository.findByMessageIdAndUserId(messageId, userId);
        if (status.isPresent()) {
            status.get().markAsDelivered();
            deliveryStatusRepository.save(status.get());
        }
    }

    /**
     * Marks the recipient-specific delivery state as read when a record exists.
     * @param messageId message identifier
     * @param userId recipient account identifier
     */
    @Transactional
    public void markAsRead(String conversationId, String messageId, String userId) {
        requireMessageAccess(conversationId, messageId, userId);
        Optional<MessageDeliveryStatus> status = deliveryStatusRepository.findByMessageIdAndUserId(messageId, userId);
        if (status.isPresent()) {
            status.get().markAsRead();
            deliveryStatusRepository.save(status.get());
        }
    }

    /**
     * Retrieves a recipient's delivery state, defaulting to {@link MessageStatus#SENT} when absent.
     * @param messageId message identifier
     * @param userId recipient account identifier
     * @return recipient-specific status or the initial sent state
     */
    @Transactional(readOnly = true)
    public MessageStatus getMessageStatus(String messageId, String userId) {
        Optional<MessageDeliveryStatus> status = deliveryStatusRepository.findByMessageIdAndUserId(messageId, userId);
        return status.map(MessageDeliveryStatus::getStatus).orElse(MessageStatus.SENT);
    }

    /**
     * Adds or updates a reaction after confirming that the message exists.
     * @param messageId message identifier
     * @param userId reacting account identifier
     * @param reaction reaction token or emoji value
     * @throws IllegalArgumentException when the message does not exist
     */
    @Transactional
    public void addReaction(String conversationId, String messageId, String userId, String reaction) {
        requireMessageAccess(conversationId, messageId, userId);
        messageRepository.saveReaction(messageId, userId, reaction);
    }

    /**
     * Removes the reaction associated with a message and account pair.
     * @param messageId message identifier
     * @param userId reacting account identifier
     */
    @Transactional
    public void removeReaction(String conversationId, String messageId, String userId) {
        requireMessageAccess(conversationId, messageId, userId);
        messageRepository.deleteReaction(messageId, userId);
    }

    /**
     * Loads a conversation and verifies that the account is an active participant.
     *
     * @param conversationId conversation identifier
     * @param userId authenticated account identifier
     * @return the conversation visible to the account
     * @throws IllegalArgumentException when the conversation does not exist
     * @throws IllegalStateException when the account is not an active participant
     */
    private Conversation requireActiveParticipant(String conversationId, String userId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));
        if (!conversation.isCurrentlyParticipant(userId)) {
            throw new IllegalStateException("Active conversation membership is required");
        }
        return conversation;
    }

    /**
     * Loads a message only when it belongs to the route conversation and the actor is active.
     *
     * @param conversationId conversation identifier from the request route
     * @param messageId message identifier
     * @param userId authenticated account identifier
     * @return authorized message aggregate
     * @throws IllegalArgumentException when the message does not exist or belongs elsewhere
     * @throws IllegalStateException when the account is not an active participant
     */
    private Message requireMessageAccess(String conversationId, String messageId, String userId) {
        Message message = getMessage(messageId);
        if (!conversationId.equals(message.getConversationId())) {
            throw new IllegalArgumentException("Message does not belong to the requested conversation");
        }
        requireActiveParticipant(conversationId, userId);
        return message;
    }
}
