package com.ec.chat_backend.communication.messaging;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ec.chat_backend.collaboration.workspace.application.WorkspaceMentionService;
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
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Unit tests for recipient delivery-state creation and message notification dispatch. */
class MessageRecipientNotificationServiceTest {
    private MessageDeliveryStatusRepository deliveryStatusRepository;
    private ConversationParticipantRepository participantRepository;
    private UserAccountRepository userAccountRepository;
    private NotificationApplicationService notificationApplicationService;
    private MutingService mutingService;
    private WorkspaceMentionService workspaceMentionService;
    private MessageRecipientNotificationService service;

    @BeforeEach
    void setUp() {
        deliveryStatusRepository = mock(MessageDeliveryStatusRepository.class);
        participantRepository = mock(ConversationParticipantRepository.class);
        userAccountRepository = mock(UserAccountRepository.class);
        notificationApplicationService = mock(NotificationApplicationService.class);
        mutingService = mock(MutingService.class);
        workspaceMentionService = mock(WorkspaceMentionService.class);
        when(workspaceMentionService.resolveRecipients(any(), any(), any())).thenReturn(Set.of());
        service = new MessageRecipientNotificationService(
                deliveryStatusRepository,
                participantRepository,
                userAccountRepository,
                notificationApplicationService,
                mutingService,
                workspaceMentionService);
    }

    @Test
    void notifyRecipientsCreatesDeliveryAndNewMessageNotification() {
        Conversation conversation = createConversation(ConversationType.GROUP);
        Message message = createMessage();
        when(participantRepository.findActiveByConversationId("conversation-1"))
                .thenReturn(conversation.getParticipants());
        when(userAccountRepository.findById("sender-1")).thenReturn(Optional.empty());

        service.notifyRecipients(conversation, message, "sender-1", "Hello", null);

        verify(deliveryStatusRepository).save(any(MessageDeliveryStatus.class));
        verify(deliveryStatusRepository, never()).save(
                org.mockito.ArgumentMatchers.argThat(status -> "sender-1".equals(status.getUserId())));
        verify(notificationApplicationService).createNotification(
                eq("recipient-1"), eq(NotificationType.NEW_MESSAGE),
                eq("New message from Someone"), eq("Hello"), eq(null), anyMap());
    }

    @Test
    void notifyRecipientsUsesReplyNotificationForOriginalAuthor() {
        Conversation conversation = createConversation(ConversationType.GROUP);
        Message message = createMessage();
        Message originalMessage = new Message(
                "conversation-1", "recipient-1", "Original message", "original-client-id");
        when(participantRepository.findActiveByConversationId("conversation-1"))
                .thenReturn(conversation.getParticipants());
        when(userAccountRepository.findById("sender-1")).thenReturn(Optional.empty());

        service.notifyRecipients(conversation, message, "sender-1", "A reply", originalMessage);

        verify(notificationApplicationService).createNotification(
                eq("recipient-1"), eq(NotificationType.REPLY_RECEIVED),
                eq("Someone replied to your message"), eq("A reply"), eq(null), anyMap());
    }

    @Test
    void notifyRecipientsUsesMentionNotificationWhenRecipientIsMentioned() {
        Conversation conversation = createConversation(ConversationType.GROUP);
        Message message = createMessage();
        when(participantRepository.findActiveByConversationId("conversation-1"))
                .thenReturn(conversation.getParticipants());
        when(userAccountRepository.findById("sender-1")).thenReturn(Optional.empty());

        service.notifyRecipients(conversation, message, "sender-1", "Hello @recipient-1", null);

        verify(notificationApplicationService).createNotification(
                eq("recipient-1"), eq(NotificationType.MENTION),
                eq("Someone mentioned you"), eq("Hello @recipient-1"), eq(null), anyMap());
    }

    @Test
    void notifyRecipientsResolvesWorkspaceRoleMentions() {
        Conversation conversation = createConversation(ConversationType.WORKSPACE);
        Message message = createMessage();
        when(participantRepository.findActiveByConversationId("conversation-1"))
                .thenReturn(conversation.getParticipants());
        when(userAccountRepository.findById("sender-1")).thenReturn(Optional.empty());
        when(workspaceMentionService.resolveRecipients("conversation-1", "sender-1", "@role:role-1"))
                .thenReturn(Set.of("recipient-1"));

        service.notifyRecipients(conversation, message, "sender-1", "@role:role-1", null);

        verify(notificationApplicationService).createNotification(
                eq("recipient-1"), eq(NotificationType.WORKSPACE_MENTION),
                eq("Someone mentioned you"), eq("@role:role-1"), eq(null), anyMap());
    }

    @Test
    void notifyRecipientsDoesNotCreateNotificationWhenRecipientMutedSender() {
        Conversation conversation = createConversation(ConversationType.GROUP);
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

    private Conversation createConversation(ConversationType type) {
        Conversation conversation = new Conversation(type, "Group", "Description", null, "sender-1");
        conversation.setId("conversation-1");
        conversation.addParticipant(new ConversationParticipant(
                "conversation-1", "sender-1", ParticipantRole.MEMBER));
        conversation.addParticipant(new ConversationParticipant(
                "conversation-1", "recipient-1", ParticipantRole.MEMBER));
        return conversation;
    }

    private Message createMessage() {
        Message message = new Message(
                "conversation-1", "sender-1", "Hello", "client-message-id");
        message.setId("message-1");
        return message;
    }
}
