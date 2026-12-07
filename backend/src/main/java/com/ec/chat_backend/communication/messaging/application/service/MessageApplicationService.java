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

@Service
public class MessageApplicationService {

    private final MessageRepository messageRepository;
    private final MessageDeliveryStatusRepository deliveryStatusRepository;
    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository participantRepository;
    private final com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository userAccountRepository;
    private final com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService notificationApplicationService;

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

    @Transactional
    public Message sendMessage(String conversationId, String senderId, String content, String clientMessageId, String replyToId, java.util.List<com.ec.chat_backend.communication.messaging.presentation.AttachmentRequest> attachmentRequests) {
        if ((content == null || content.trim().isEmpty()) && (attachmentRequests == null || attachmentRequests.isEmpty())) {
            throw new IllegalArgumentException("Message must have content or at least one attachment. Provided content: [" + content + "], attachments count: " + (attachmentRequests != null ? attachmentRequests.size() : "null"));
        }

        // Check idempotency: if same (senderId, clientMessageId) exists, return existing
        Optional<Message> existing = messageRepository.findByClientMessageId(senderId, clientMessageId);
        if (existing.isPresent()) {
            return existing.get();
        }

        // Validate conversation exists and sender is participant
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found for ID: " + conversationId));
        
        if (!conversation.isCurrentlyParticipant(senderId)) {
            throw new IllegalStateException("Sender is not a participant in this conversation");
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
        
        Message originalMessage = (replyToId != null) ? messageRepository.findById(replyToId).orElse(null) : null;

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

    @Transactional(readOnly = true)
    public Message getMessage(String messageId) {
        return messageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found"));
    }

    @Transactional(readOnly = true)
    public MessagePage getMessages(String conversationId, int page, int size) {
        return messageRepository.findByConversationId(conversationId, page, size);
    }

    @Transactional(readOnly = true)
    public java.util.List<Message> getMessagesAfter(String conversationId, java.time.Instant after) {
        return messageRepository.findNewerThan(conversationId, after);
    }

    @Transactional
    public Message editMessage(String messageId, String newContent, String editorId) {
        Message message = getMessage(messageId);
        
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

    @Transactional
    public void deleteMessage(String messageId, String deleterId, String reason) {
        Message message = getMessage(messageId);
        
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

    @Transactional
    public void markAsDelivered(String messageId, String userId) {
        Optional<MessageDeliveryStatus> status = deliveryStatusRepository.findByMessageIdAndUserId(messageId, userId);
        if (status.isPresent()) {
            status.get().markAsDelivered();
            deliveryStatusRepository.save(status.get());
        }
    }

    @Transactional
    public void markAsRead(String messageId, String userId) {
        Optional<MessageDeliveryStatus> status = deliveryStatusRepository.findByMessageIdAndUserId(messageId, userId);
        if (status.isPresent()) {
            status.get().markAsRead();
            deliveryStatusRepository.save(status.get());
        }
    }

    @Transactional(readOnly = true)
    public MessageStatus getMessageStatus(String messageId, String userId) {
        Optional<MessageDeliveryStatus> status = deliveryStatusRepository.findByMessageIdAndUserId(messageId, userId);
        return status.map(MessageDeliveryStatus::getStatus).orElse(MessageStatus.SENT);
    }

    @Transactional
    public void addReaction(String messageId, String userId, String reaction) {
        // Validate message exists
        if (!messageRepository.findById(messageId).isPresent()) {
            throw new IllegalArgumentException("Message not found");
        }
        messageRepository.saveReaction(messageId, userId, reaction);
    }

    @Transactional
    public void removeReaction(String messageId, String userId) {
        messageRepository.deleteReaction(messageId, userId);
    }
}
