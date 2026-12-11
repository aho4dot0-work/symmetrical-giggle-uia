package com.ec.chat_backend.communication.messaging.application.service;

import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationParticipantRepository;
import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.model.MessageDeliveryStatus;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageDeliveryStatusRepository;
import com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService;
import com.ec.chat_backend.engagement.notification.domain.model.NotificationType;
import com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository;
import com.ec.chat_backend.social.friend.application.service.MutingService;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Coordinates recipient delivery-state creation and notification dispatch for new messages.
 *
 * <p>This service isolates recipient fan-out from message lifecycle orchestration. It creates
 * one delivery-state record and one notification for each active participant other than the
 * sender. All operations participate in the caller's message transaction.
 */
@Service
public class MessageRecipientNotificationService {

    /** Repository used to create recipient-specific delivery-state records. */
    private final MessageDeliveryStatusRepository deliveryStatusRepository;

    /** Repository used to resolve active conversation recipients. */
    private final ConversationParticipantRepository participantRepository;

    /** Repository used to resolve the sender's display name. */
    private final UserAccountRepository userAccountRepository;

    /** Application service used to persist recipient notifications. */
    private final NotificationApplicationService notificationApplicationService;
    private final MutingService mutingService;

    /**
     * Creates the recipient notification coordinator.
     *
     * @param deliveryStatusRepository persistence port for recipient delivery states
     * @param participantRepository persistence port for active conversation membership
     * @param userAccountRepository persistence port for sender account details
     * @param notificationApplicationService application service for notification creation
     * @param mutingService service that checks recipient-owned mute relationships
     */
    public MessageRecipientNotificationService(
            MessageDeliveryStatusRepository deliveryStatusRepository,
            ConversationParticipantRepository participantRepository,
            UserAccountRepository userAccountRepository,
            NotificationApplicationService notificationApplicationService,
            MutingService mutingService) {
        this.deliveryStatusRepository = deliveryStatusRepository;
        this.participantRepository = participantRepository;
        this.userAccountRepository = userAccountRepository;
        this.notificationApplicationService = notificationApplicationService;
        this.mutingService = mutingService;
    }

    /**
     * Creates delivery states and notifications for every active recipient of a new message.
     *
     * <p>A reply notifies the original message author with {@link NotificationType#REPLY_RECEIVED}.
     * A message containing the recipient's {@code @userId} token is classified as a mention.
     * Other recipients receive a standard new-message notification.
     *
     * @param conversation conversation containing the new message
     * @param message persisted message aggregate
     * @param senderId authenticated sender account identifier
     * @param content message content, which may be {@code null} for attachment-only messages
     * @param originalMessage optional message being replied to
     * @throws org.springframework.transaction.IllegalTransactionStateException when invoked without an active transaction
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

        var activeParticipants = participantRepository.findActiveByConversationId(
                conversation.getId());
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
            } else if (content != null && content.contains("@" + recipientId)) {
                notificationType = NotificationType.MENTION;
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
