package com.ec.chat_backend.communication.messaging;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationParticipant;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationType;
import com.ec.chat_backend.communication.conversation.domain.model.ParticipantRole;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationParticipantRepository;
import com.ec.chat_backend.communication.messaging.application.service.MessageRecipientNotificationService;
import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.model.MessageDeliveryStatus;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageDeliveryStatusRepository;
import com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService;
import com.ec.chat_backend.engagement.notification.domain.model.NotificationType;
import com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository;
import com.ec.chat_backend.social.friend.application.service.MutingService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for recipient delivery-state creation and message notification dispatch.
 */
class MessageRecipientNotificationServiceTest {

    /** Mock persistence port for recipient delivery states. */
    private MessageDeliveryStatusRepository deliveryStatusRepository;

    /** Mock persistence port for active conversation participants. */
    private ConversationParticipantRepository participantRepository;

    /** Mock persistence port for sender account details. */
    private UserAccountRepository userAccountRepository;

    /** Mock notification application service. */
    private NotificationApplicationService notificationApplicationService;

    /** Mock service used to determine whether a recipient muted the sender. */
    private MutingService mutingService;

    /** Service under test. */
    private MessageRecipientNotificationService service;

    /**
     * Initializes isolated dependencies for each notification scenario.
     */
    @BeforeEach
    void setUp() {
        deliveryStatusRepository = mock(MessageDeliveryStatusRepository.class);
        participantRepository = mock(ConversationParticipantRepository.class);
        userAccountRepository = mock(UserAccountRepository.class);
        notificationApplicationService = mock(NotificationApplicationService.class);
        mutingService = mock(MutingService.class);
        service = new MessageRecipientNotificationService(
                deliveryStatusRepository,
                participantRepository,
                userAccountRepository,
                notificationApplicationService,
                mutingService);
    }

    /**
     * Creates one delivery record and one standard notification for each non-sender participant.
     */
    @Test
    void notifyRecipientsCreatesDeliveryAndNewMessageNotification() {
        Conversation conversation = createConversation();
        Message message = createMessage();
        when(participantRepository.findActiveByConversationId("conversation-1"))
                .thenReturn(conversation.getParticipants());
        when(userAccountRepository.findById("sender-1")).thenReturn(Optional.empty());

        service.notifyRecipients(conversation, message, "sender-1", "Hello", null);

        verify(deliveryStatusRepository).save(any(MessageDeliveryStatus.class));
        verify(deliveryStatusRepository, never()).save(
                org.mockito.ArgumentMatchers.argThat(status -> "sender-1".equals(status.getUserId())));
        verify(notificationApplicationService).createNotification(
                eq("recipient-1"),
                eq(NotificationType.NEW_MESSAGE),
                eq("New message from Someone"),
                eq("Hello"),
                eq(null),
                anyMap());
    }

    /**
     * Classifies the notification for the original author as a reply notification.
     */
    @Test
    void notifyRecipientsUsesReplyNotificationForOriginalAuthor() {
        Conversation conversation = createConversation();
        Message message = createMessage();
        Message originalMessage = new Message(
                "conversation-1", "recipient-1", "Original message", "original-client-id");
        when(participantRepository.findActiveByConversationId("conversation-1"))
                .thenReturn(conversation.getParticipants());
        when(userAccountRepository.findById("sender-1")).thenReturn(Optional.empty());

        service.notifyRecipients(conversation, message, "sender-1", "A reply", originalMessage);

        verify(notificationApplicationService).createNotification(
                eq("recipient-1"),
                eq(NotificationType.REPLY_RECEIVED),
                eq("Someone replied to your message"),
                eq("A reply"),
                eq(null),
                anyMap());
    }

    /**
     * Classifies a recipient mention when the content contains the recipient identifier token.
     */
    @Test
    void notifyRecipientsUsesMentionNotificationWhenRecipientIsMentioned() {
        Conversation conversation = createConversation();
        Message message = createMessage();
        when(participantRepository.findActiveByConversationId("conversation-1"))
                .thenReturn(conversation.getParticipants());
        when(userAccountRepository.findById("sender-1")).thenReturn(Optional.empty());

        service.notifyRecipients(
                conversation, message, "sender-1", "Hello @recipient-1", null);

        verify(notificationApplicationService).createNotification(
                eq("recipient-1"),
                eq(NotificationType.MENTION),
                eq("Someone mentioned you"),
                eq("Hello @recipient-1"),
                eq(null),
                anyMap());
    }

    /**
     * Keeps message delivery state while suppressing the notification for a muted sender.
     */
    @Test
    void notifyRecipientsDoesNotCreateNotificationWhenRecipientMutedSender() {
        Conversation conversation = createConversation();
        Message message = createMessage();
        when(participantRepository.findActiveByConversationId("conversation-1"))
                .thenReturn(conversation.getParticipants());
        when(userAccountRepository.findById("sender-1")).thenReturn(Optional.empty());
        when(mutingService.isMuted("recipient-1", "sender-1")).thenReturn(true);

        service.notifyRecipients(conversation, message, "sender-1", "Muted message", null);

        verify(deliveryStatusRepository).save(any(MessageDeliveryStatus.class));
        verify(notificationApplicationService, never()).createNotification(
                any(), any(), any(), any(), isNull(), anyMap());
    }

    /**
     * Creates a group conversation containing one sender and one recipient.
     *
     * @return conversation fixture
     */
    private Conversation createConversation() {
        Conversation conversation = new Conversation(
                ConversationType.GROUP, "Group", "Description", null, "sender-1");
        conversation.setId("conversation-1");
        conversation.addParticipant(new ConversationParticipant(
                "conversation-1", "sender-1", ParticipantRole.MEMBER));
        conversation.addParticipant(new ConversationParticipant(
                "conversation-1", "recipient-1", ParticipantRole.MEMBER));
        return conversation;
    }

    /**
     * Creates a persisted-message fixture.
     *
     * @return message fixture with a stable identifier
     */
    private Message createMessage() {
        Message message = new Message(
                "conversation-1", "sender-1", "Hello", "client-message-id");
        message.setId("message-1");
        return message;
    }
}
