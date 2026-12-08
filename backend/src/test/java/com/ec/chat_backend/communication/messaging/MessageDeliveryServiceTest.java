package com.ec.chat_backend.communication.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationParticipant;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationType;
import com.ec.chat_backend.communication.conversation.domain.model.ParticipantRole;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationRepository;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationParticipantRepository;
import com.ec.chat_backend.communication.messaging.application.service.MessageAuthorizationService;
import com.ec.chat_backend.communication.messaging.application.service.MessageDeliveryService;
import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.model.MessageDeliveryStatus;
import com.ec.chat_backend.communication.messaging.domain.model.MessageStatus;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageDeliveryStatusRepository;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for authorized recipient delivery and read-state transitions.
 */
class MessageDeliveryServiceTest {

    /** Stable conversation identifier used by the test fixtures. */
    private static final String CONVERSATION_ID = "conversation-1";

    /** Stable message identifier used by the test fixtures. */
    private static final String MESSAGE_ID = "message-1";

    /** Authenticated recipient identifier used by the test fixtures. */
    private static final String RECIPIENT_ID = "recipient-1";

    /** Persistence port for recipient delivery-state records. */
    private MessageDeliveryStatusRepository deliveryStatusRepository;

    /** Persistence port for message aggregates. */
    private MessageRepository messageRepository;

    /** Persistence port for conversation aggregates. */
    private ConversationRepository conversationRepository;

    /** Persistence port for conversation participant roles. */
    private ConversationParticipantRepository participantRepository;

    /** Delivery application service under test. */
    private MessageDeliveryService deliveryService;

    /**
     * Initializes mocked persistence dependencies and the authorization boundary.
     */
    @BeforeEach
    void setUp() {
        deliveryStatusRepository = mock(MessageDeliveryStatusRepository.class);
        messageRepository = mock(MessageRepository.class);
        conversationRepository = mock(ConversationRepository.class);
        participantRepository = mock(ConversationParticipantRepository.class);
        deliveryService = new MessageDeliveryService(
                deliveryStatusRepository,
                new MessageAuthorizationService(
                        conversationRepository, messageRepository, participantRepository));
    }

    /**
     * Advances a recipient delivery record from sent to delivered.
     */
    @Test
    void markAsDeliveredUpdatesAuthorizedRecipientStatus() {
        MessageDeliveryStatus status = new MessageDeliveryStatus(MESSAGE_ID, RECIPIENT_ID);
        when(messageRepository.findById(MESSAGE_ID)).thenReturn(Optional.of(createMessage()));
        when(conversationRepository.findById(CONVERSATION_ID))
                .thenReturn(Optional.of(createConversation(true)));
        when(deliveryStatusRepository.findByMessageIdAndUserId(MESSAGE_ID, RECIPIENT_ID))
                .thenReturn(Optional.of(status));

        deliveryService.markAsDelivered(CONVERSATION_ID, MESSAGE_ID, RECIPIENT_ID);

        assertEquals(MessageStatus.DELIVERED, status.getStatus());
        verify(deliveryStatusRepository).save(status);
    }

    /**
     * Advances an authorized recipient delivery record to the read state.
     */
    @Test
    void markAsReadUpdatesAuthorizedRecipientStatus() {
        MessageDeliveryStatus status = new MessageDeliveryStatus(MESSAGE_ID, RECIPIENT_ID);
        when(messageRepository.findById(MESSAGE_ID)).thenReturn(Optional.of(createMessage()));
        when(conversationRepository.findById(CONVERSATION_ID))
                .thenReturn(Optional.of(createConversation(true)));
        when(deliveryStatusRepository.findByMessageIdAndUserId(MESSAGE_ID, RECIPIENT_ID))
                .thenReturn(Optional.of(status));

        deliveryService.markAsRead(CONVERSATION_ID, MESSAGE_ID, RECIPIENT_ID);

        assertEquals(MessageStatus.READ, status.getStatus());
        verify(deliveryStatusRepository).save(status);
    }

    /**
     * Rejects an inactive recipient before looking up or changing delivery state.
     */
    @Test
    void markAsReadRejectsInactiveConversationMember() {
        when(messageRepository.findById(MESSAGE_ID)).thenReturn(Optional.of(createMessage()));
        when(conversationRepository.findById(CONVERSATION_ID))
                .thenReturn(Optional.of(createConversation(false)));

        assertThrows(
                IllegalStateException.class,
                () -> deliveryService.markAsRead(
                        CONVERSATION_ID, MESSAGE_ID, RECIPIENT_ID));

        verify(deliveryStatusRepository, never())
                .findByMessageIdAndUserId(MESSAGE_ID, RECIPIENT_ID);
        verify(deliveryStatusRepository, never()).save(
                org.mockito.ArgumentMatchers.any(MessageDeliveryStatus.class));
    }

    /**
     * Returns the initial sent state when no recipient-specific record exists.
     */
    @Test
    void getMessageStatusDefaultsToSentWhenNoRecordExists() {
        when(deliveryStatusRepository.findByMessageIdAndUserId(MESSAGE_ID, RECIPIENT_ID))
                .thenReturn(Optional.empty());

        assertEquals(
                MessageStatus.SENT,
                deliveryService.getMessageStatus(MESSAGE_ID, RECIPIENT_ID));
    }

    /**
     * Creates a message belonging to the fixture conversation.
     *
     * @return message aggregate fixture
     */
    private Message createMessage() {
        Message message = new Message(
                CONVERSATION_ID, "sender-1", "Hello", "client-message-1");
        message.setId(MESSAGE_ID);
        return message;
    }

    /**
     * Creates a conversation fixture with an active or inactive recipient.
     *
     * @param active whether the recipient membership should be active
     * @return conversation aggregate fixture
     */
    private Conversation createConversation(boolean active) {
        Conversation conversation = new Conversation(
                ConversationType.GROUP, "Group", null, null, "sender-1");
        conversation.setId(CONVERSATION_ID);
        conversation.addParticipant(new ConversationParticipant(
                CONVERSATION_ID, "sender-1", ParticipantRole.MEMBER));
        ConversationParticipant recipient = new ConversationParticipant(
                CONVERSATION_ID, RECIPIENT_ID, ParticipantRole.MEMBER);
        if (!active) {
            recipient.leave();
        }
        conversation.addParticipant(recipient);
        return conversation;
    }
}
