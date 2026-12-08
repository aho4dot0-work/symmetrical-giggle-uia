package com.ec.chat_backend.communication.messaging;

import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationParticipant;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationType;
import com.ec.chat_backend.communication.conversation.domain.model.ParticipantRole;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationParticipantRepository;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationRepository;
import com.ec.chat_backend.communication.messaging.application.service.MessageApplicationService;
import com.ec.chat_backend.communication.messaging.application.service.MessageAuthorizationService;
import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.model.MessageDeliveryStatus;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageDeliveryStatusRepository;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageRepository;
import com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService;
import com.ec.chat_backend.engagement.notification.domain.model.NotificationType;
import com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MessageApplicationServiceTest {

    private MessageRepository messageRepository;
    private MessageDeliveryStatusRepository deliveryStatusRepository;
    private ConversationRepository conversationRepository;
    private ConversationParticipantRepository participantRepository;
    private UserAccountRepository userAccountRepository;
    private NotificationApplicationService notificationApplicationService;
    private MessageApplicationService service;
    private com.ec.chat_backend.communication.messaging.application.service.PendingAttachmentService pendingAttachmentService;

    @BeforeEach
    void setUp() {
        messageRepository = mock(MessageRepository.class);
        deliveryStatusRepository = mock(MessageDeliveryStatusRepository.class);
        conversationRepository = mock(ConversationRepository.class);
        participantRepository = mock(ConversationParticipantRepository.class);
        userAccountRepository = mock(UserAccountRepository.class);
        notificationApplicationService = mock(NotificationApplicationService.class);
        pendingAttachmentService = mock(
                com.ec.chat_backend.communication.messaging.application.service.PendingAttachmentService.class);
        service = new MessageApplicationService(
                messageRepository,
                deliveryStatusRepository,
                conversationRepository,
                new MessageAuthorizationService(conversationRepository, messageRepository),
                pendingAttachmentService,
                participantRepository,
                userAccountRepository,
                notificationApplicationService);
        when(pendingAttachmentService.claimForMessage(anyString(), any())).thenReturn(List.of());
    }

    @Test
    void sendMessageCreatesDeliveryStatusAndNotificationForOtherParticipants() {
        when(messageRepository.findByClientMessageId("sender-id", "client-msg-1"))
                .thenReturn(Optional.empty());
        Conversation conversation = createConversation();
        when(conversationRepository.findById("conv-1")).thenReturn(Optional.of(conversation));
        when(messageRepository.save(any(Message.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(deliveryStatusRepository.save(any(MessageDeliveryStatus.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(participantRepository.findActiveByConversationId("conv-1"))
                .thenReturn(conversation.getParticipants());

        Message sent = service.sendMessage(
                "conv-1", "sender-id", "Hello", "client-msg-1", null, null);

        assertNotNull(sent);
        assertEquals("conv-1", sent.getConversationId());
        assertEquals("sender-id", sent.getSenderId());
        verify(messageRepository).save(any(Message.class));
        verify(deliveryStatusRepository, times(1)).save(any(MessageDeliveryStatus.class));
        verify(notificationApplicationService).createNotification(
                eq("other-user"),
                eq(NotificationType.NEW_MESSAGE),
                eq("New message from Someone"),
                eq("Hello"),
                isNull(),
                anyMap());
    }



    @Test
    void sendMessageRejectsReusingClientMessageIdAcrossConversations() {
        Conversation conversation = createConversation();
        when(conversationRepository.findById("conv-1")).thenReturn(Optional.of(conversation));
        Message existing = new Message("other-conversation", "sender-id", "Existing", "client-msg-1");
        when(messageRepository.findByClientMessageId("sender-id", "client-msg-1"))
                .thenReturn(Optional.of(existing));

        assertThrows(IllegalStateException.class,
                () -> service.sendMessage("conv-1", "sender-id", "Hello", "client-msg-1", null, null));

        verify(messageRepository, never()).save(any(Message.class));
    }

    @Test
    void getMessagesRejectsAccountsThatAreNotActiveParticipants() {
        Conversation conversation = createConversation();
        conversation.getParticipants().get(0).leave();
        when(conversationRepository.findById("conv-1")).thenReturn(Optional.of(conversation));

        assertThrows(IllegalStateException.class,
                () -> service.getMessages("conv-1", "sender-id", 0, 20));

        verify(messageRepository, never()).findByConversationId(anyString(), anyInt(), anyInt());
    }

    @Test
    void getMessagesRequiresAnExistingConversation() {
        when(conversationRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.getMessages("missing", "sender-id", 0, 20));

        verify(messageRepository, never()).findByConversationId(anyString(), anyInt(), anyInt());
    }


    @Test
    void sendMessageRejectsReplyTargetFromAnotherConversationBeforePersistence() {
        Conversation conversation = createConversation();
        when(conversationRepository.findById("conv-1")).thenReturn(Optional.of(conversation));
        Message replyTarget = new Message("another-conversation", "other-user", "Original", "original-client-id");
        when(messageRepository.findById("reply-message")).thenReturn(Optional.of(replyTarget));

        assertThrows(IllegalArgumentException.class,
                () -> service.sendMessage(
                        "conv-1", "sender-id", "Reply", "client-reply-1", "reply-message", null));

        verify(messageRepository, never()).save(any(Message.class));
        verify(notificationApplicationService, never()).createNotification(
                anyString(), any(), anyString(), anyString(), any(), anyMap());
    }

    @Test
    void editMessageRejectsMessageFromAnotherConversationBeforePersistence() {
        Message message = new Message("another-conversation", "sender-id", "Original", "client-original");
        when(messageRepository.findById("message-1")).thenReturn(Optional.of(message));

        assertThrows(IllegalArgumentException.class,
                () -> service.editMessage("conv-1", "message-1", "Changed", "sender-id"));

        verify(messageRepository, never()).save(any(Message.class));
    }

    @Test
    void markAsReadRejectsInactiveConversationMembersBeforeUpdatingDeliveryState() {
        Conversation conversation = createConversation();
        conversation.getParticipants().get(0).leave();
        when(conversationRepository.findById("conv-1")).thenReturn(Optional.of(conversation));
        Message message = new Message("conv-1", "other-user", "Hello", "client-message");
        when(messageRepository.findById("message-1")).thenReturn(Optional.of(message));

        assertThrows(IllegalStateException.class,
                () -> service.markAsRead("conv-1", "message-1", "sender-id"));

        verify(deliveryStatusRepository, never()).findByMessageIdAndUserId(anyString(), anyString());
        verify(deliveryStatusRepository, never()).save(any(MessageDeliveryStatus.class));
    }

    private Conversation createConversation() {
        Conversation conversation = new Conversation(
                ConversationType.GROUP, "Group", "Desc", null, "sender-id");
        conversation.setId("conv-1");
        conversation.addParticipant(
                new ConversationParticipant("conv-1", "sender-id", ParticipantRole.MEMBER));
        conversation.addParticipant(
                new ConversationParticipant("conv-1", "other-user", ParticipantRole.MEMBER));
        return conversation;
    }
}
