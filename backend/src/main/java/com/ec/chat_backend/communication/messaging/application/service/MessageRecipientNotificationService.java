package com.ec.chat_backend.communication.messaging.application.service;

import com.ec.chat_backend.collaboration.workspace.application.WorkspaceMentionService;
import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationType;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationParticipantRepository;
import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.model.MessageDeliveryStatus;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageDeliveryStatusRepository;
import com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService;
import com.ec.chat_backend.engagement.notification.domain.model.NotificationType;
import com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository;
import com.ec.chat_backend.social.friend.application.service.MutingService;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Coordinates recipient delivery-state creation and notification dispatch for new messages.
 *
 * <p>This service isolates recipient fan-out from message lifecycle orchestration. It creates
 * one delivery-state record for each active participant other than the sender. Notification
 * creation is skipped when the recipient muted the sender; Workspace mentions are resolved
 * through the Workspace application contract before notification classification.
 */
@Service
public class MessageRecipientNotificationService {
    private final MessageDeliveryStatusRepository deliveryStatusRepository;
    private final ConversationParticipantRepository participantRepository;
    private final UserAccountRepository userAccountRepository;
    private final NotificationApplicationService notificationApplicationService;
    private final MutingService mutingService;
    private final WorkspaceMentionService workspaceMentionService;

    public MessageRecipientNotificationService(
            MessageDeliveryStatusRepository deliveryStatusRepository,
            ConversationParticipantRepository participantRepository,
            UserAccountRepository userAccountRepository,
            NotificationApplicationService notificationApplicationService,
            MutingService mutingService,
            WorkspaceMentionService workspaceMentionService) {
        this.deliveryStatusRepository = deliveryStatusRepository;
        this.participantRepository = participantRepository;
        this.userAccountRepository = userAccountRepository;
        this.notificationApplicationService = notificationApplicationService;
        this.mutingService = mutingService;
        this.workspaceMentionService = workspaceMentionService;
    }

    /**
     * Creates delivery states and notifications for active conversation recipients.
     *
     * <p>Replies notify the original message author. Workspace role and all-member mentions
     * are resolved and authorized by WorkspaceMentionService. A recipient who muted the sender
     * retains delivery state but receives no message notification.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void notifyRecipients(
            Conversation conversation,
            Message message,
            String senderId,
            String content,
            Message originalMessage) {
        var senderAccount = userAccountRepository.findById(senderId).orElse(null);
        String senderName = senderAccount != null ? senderAccount.getDisplayName() : "Someone";

        Set<String> workspaceMentionRecipients = conversation.getType() == ConversationType.WORKSPACE
                ? workspaceMentionService.resolveRecipients(conversation.getId(), senderId, content)
                : Set.of();

        var activeParticipants = participantRepository.findActiveByConversationId(conversation.getId());
        for (var participant : activeParticipants) {
            String recipientId = participant.getUserId();
            if (recipientId.equals(senderId)) {
                continue;
            }

            deliveryStatusRepository.save(new MessageDeliveryStatus(message.getId(), recipientId));
            if (mutingService.isMuted(recipientId, senderId)) {
                continue;
            }

            NotificationType notificationType = NotificationType.NEW_MESSAGE;
            String notificationTitle = "New message from " + senderName;
            if (originalMessage != null && recipientId.equals(originalMessage.getSenderId())) {
                notificationType = NotificationType.REPLY_RECEIVED;
                notificationTitle = senderName + " replied to your message";
            } else if (workspaceMentionRecipients.contains(recipientId)
                    || (content != null && content.contains("@" + recipientId))) {
                notificationType = conversation.getType() == ConversationType.WORKSPACE
                        ? NotificationType.WORKSPACE_MENTION : NotificationType.MENTION;
                notificationTitle = senderName + " mentioned you";
            }

            notificationApplicationService.createNotification(
                    recipientId,
                    notificationType,
                    notificationTitle,
                    content != null ? content : "Sent an attachment",
                    null,
                    Map.of(
                            "conversationId", conversation.getId(),
                            "messageId", message.getId(),
                            "senderId", senderId,
                            "action", "VIEW_CONVERSATION"));
        }
    }
}
