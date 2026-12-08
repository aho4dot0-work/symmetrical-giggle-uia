package com.ec.chat_backend.communication.messaging;

import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationParticipant;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationType;
import com.ec.chat_backend.communication.conversation.domain.model.ParticipantRole;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationRepository;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationParticipantRepository;
import com.ec.chat_backend.communication.messaging.application.service.MessageAuthorizationService;
import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for conversation membership and message scope authorization.
 */
class MessageAuthorizationServiceTest {

    /** Identifier used by the authorized conversation fixture. */
    private static final String CONVERSATION_ID = "conversation-1";

    /** Identifier used by the active participant fixture. */
    private static final String ACTIVE_USER_ID = "user-active";

    /** Identifier used by the message fixture. */
    private static final String MESSAGE_ID = "message-1";

    /** Mock persistence port for conversation aggregates. */
    private ConversationRepository conversationRepository;

    /** Mock persistence port for message aggregates. */
    private MessageRepository messageRepository;

    /** Mock persistence port for participant roles. */
    private ConversationParticipantRepository participantRepository;

    /** Authorization service under test. */
    private MessageAuthorizationService authorizationService;

    /**
     * Initializes mocked persistence ports and the service under test.
     */
    @BeforeEach
    void setUp() {
        conversationRepository = mock(ConversationRepository.class);
        messageRepository = mock(MessageRepository.class);
        participantRepository = mock(ConversationParticipantRepository.class);
        authorizationService = new MessageAuthorizationService(
                conversationRepository,
                messageRepository,
                participantRepository);
    }

    /**
     * Allows an account with active membership to access its conversation.
     */
    @Test
    void requireActiveParticipantReturnsConversationForActiveMember() {
        Conversation conversation = createConversation(true);
        when(conversationRepository.findById(CONVERSATION_ID))
                .thenReturn(Optional.of(conversation));

        Conversation authorized = authorizationService.requireActiveParticipant(
                CONVERSATION_ID,
                ACTIVE_USER_ID);

        assertEquals(CONVERSATION_ID, authorized.getId());
    }

    /**
     * Rejects an account whose participant record is inactive.
     */
    @Test
    void requireActiveParticipantRejectsInactiveMember() {
        Conversation conversation = createConversation(false);
        when(conversationRepository.findById(CONVERSATION_ID))
                .thenReturn(Optional.of(conversation));

        assertThrows(
                IllegalStateException.class,
                () -> authorizationService.requireActiveParticipant(
                        CONVERSATION_ID,
                        ACTIVE_USER_ID));
    }

    /**
     * Rejects access when the requested conversation does not exist.
     */
    @Test
    void requireActiveParticipantRejectsMissingConversation() {
        when(conversationRepository.findById(CONVERSATION_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> authorizationService.requireActiveParticipant(
                        CONVERSATION_ID,
                        ACTIVE_USER_ID));
    }

    /**
     * Allows an active member to access a message in the requested conversation.
     */
    @Test
    void requireMessageAccessReturnsMessageForActiveMember() {
        Conversation conversation = createConversation(true);
        Message message = new Message(
                CONVERSATION_ID,
                "sender-user",
                "Message content",
                "client-message-1");
        message.setId(MESSAGE_ID);

        when(messageRepository.findById(MESSAGE_ID)).thenReturn(Optional.of(message));
        when(conversationRepository.findById(CONVERSATION_ID))
                .thenReturn(Optional.of(conversation));

        Message authorized = authorizationService.requireMessageAccess(
                CONVERSATION_ID,
                MESSAGE_ID,
                ACTIVE_USER_ID);

        assertEquals(MESSAGE_ID, authorized.getId());
    }

    /**
     * Rejects a message identifier that belongs to a different conversation.
     */
    @Test
    void requireMessageAccessRejectsMessageFromAnotherConversation() {
        Message message = new Message(
                "another-conversation",
                "sender-user",
                "Message content",
                "client-message-1");
        message.setId(MESSAGE_ID);

        when(messageRepository.findById(MESSAGE_ID)).thenReturn(Optional.of(message));

        assertThrows(
                IllegalArgumentException.class,
                () -> authorizationService.requireMessageAccess(
                        CONVERSATION_ID,
                        MESSAGE_ID,
                        ACTIVE_USER_ID));

        verify(conversationRepository, never()).findById(CONVERSATION_ID);
    }

    /**
     * Rejects message access when the actor is not an active conversation member.
     */
    @Test
    void requireMessageAccessRejectsInactiveMember() {
        Message message = new Message(
                CONVERSATION_ID,
                "sender-user",
                "Message content",
                "client-message-1");
        message.setId(MESSAGE_ID);
        when(messageRepository.findById(MESSAGE_ID)).thenReturn(Optional.of(message));
        when(conversationRepository.findById(CONVERSATION_ID))
                .thenReturn(Optional.of(createConversation(false)));

        assertThrows(
                IllegalStateException.class,
                () -> authorizationService.requireMessageAccess(
                        CONVERSATION_ID,
                        MESSAGE_ID,
                        ACTIVE_USER_ID));
    }

    /**
     * Allows a message sender to modify their own message without an administrator lookup.
     */
    @Test
    void requireMessageModificationAccessAllowsSender() {
        Message message = createMessage(ACTIVE_USER_ID);
        when(messageRepository.findById(MESSAGE_ID)).thenReturn(Optional.of(message));
        when(conversationRepository.findById(CONVERSATION_ID))
                .thenReturn(Optional.of(createConversation(true)));

        Message authorized = authorizationService.requireMessageModificationAccess(
                CONVERSATION_ID, MESSAGE_ID, ACTIVE_USER_ID);

        assertEquals(MESSAGE_ID, authorized.getId());
        verify(participantRepository, never())
                .findByConversationIdAndUserId(CONVERSATION_ID, ACTIVE_USER_ID);
    }

    /**
     * Allows an active conversation administrator to modify another participant's message.
     */
    @Test
    void requireMessageModificationAccessAllowsActiveAdministrator() {
        Message message = createMessage("sender-user");
        ConversationParticipant administrator = new ConversationParticipant(
                CONVERSATION_ID, ACTIVE_USER_ID, ParticipantRole.ADMIN);
        when(messageRepository.findById(MESSAGE_ID)).thenReturn(Optional.of(message));
        when(conversationRepository.findById(CONVERSATION_ID))
                .thenReturn(Optional.of(createConversation(true)));
        when(participantRepository.findByConversationIdAndUserId(
                CONVERSATION_ID, ACTIVE_USER_ID)).thenReturn(Optional.of(administrator));

        Message authorized = authorizationService.requireMessageModificationAccess(
                CONVERSATION_ID, MESSAGE_ID, ACTIVE_USER_ID);

        assertEquals(MESSAGE_ID, authorized.getId());
    }

    /**
     * Rejects an active conversation member whose role is not administrator.
     */
    @Test
    void requireMessageModificationAccessRejectsRegularMember() {
        Message message = createMessage("sender-user");
        when(messageRepository.findById(MESSAGE_ID)).thenReturn(Optional.of(message));
        when(conversationRepository.findById(CONVERSATION_ID))
                .thenReturn(Optional.of(createConversation(true)));
        when(participantRepository.findByConversationIdAndUserId(
                CONVERSATION_ID, ACTIVE_USER_ID))
                .thenReturn(Optional.of(new ConversationParticipant(
                        CONVERSATION_ID, ACTIVE_USER_ID, ParticipantRole.MEMBER)));

        assertThrows(
                IllegalStateException.class,
                () -> authorizationService.requireMessageModificationAccess(
                        CONVERSATION_ID, MESSAGE_ID, ACTIVE_USER_ID));
    }

    /**
     * Rejects an administrator membership record that is no longer active.
     */
    @Test
    void requireMessageModificationAccessRejectsInactiveAdministrator() {
        Message message = createMessage("sender-user");
        ConversationParticipant administrator = new ConversationParticipant(
                CONVERSATION_ID, ACTIVE_USER_ID, ParticipantRole.ADMIN);
        administrator.leave();
        when(messageRepository.findById(MESSAGE_ID)).thenReturn(Optional.of(message));
        when(conversationRepository.findById(CONVERSATION_ID))
                .thenReturn(Optional.of(createConversation(true)));
        when(participantRepository.findByConversationIdAndUserId(
                CONVERSATION_ID, ACTIVE_USER_ID)).thenReturn(Optional.of(administrator));

        assertThrows(
                IllegalStateException.class,
                () -> authorizationService.requireMessageModificationAccess(
                        CONVERSATION_ID, MESSAGE_ID, ACTIVE_USER_ID));
    }

    /**
     * Creates a message fixture in the authorized conversation.
     *
     * @param senderId account identifier of the message sender
     * @return message aggregate fixture
     */
    private Message createMessage(String senderId) {
        Message message = new Message(
                CONVERSATION_ID, senderId, "Message content", "client-message-1");
        message.setId(MESSAGE_ID);
        return message;
    }

    /**
     * Allows attachment access when exactly one active conversation owns the URL.
     */
    @Test
    void requireAttachmentAccessAllowsUniqueOwnerForActiveMember() {
        when(messageRepository.findConversationIdsByAttachmentUrl("/attachments/file-1"))
                .thenReturn(List.of(CONVERSATION_ID));
        when(conversationRepository.findById(CONVERSATION_ID))
                .thenReturn(Optional.of(createConversation(true)));

        String authorizedConversationId = authorizationService.requireAttachmentAccess(
                "/attachments/file-1",
                ACTIVE_USER_ID);

        assertEquals(CONVERSATION_ID, authorizedConversationId);
    }

    /**
     * Rejects an attachment URL that is not associated with an active message.
     */
    @Test
    void requireAttachmentAccessRejectsUnknownAttachment() {
        when(messageRepository.findConversationIdsByAttachmentUrl("/attachments/missing"))
                .thenReturn(List.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> authorizationService.requireAttachmentAccess(
                        "/attachments/missing",
                        ACTIVE_USER_ID));
    }

    /**
     * Rejects an attachment URL associated with messages in multiple conversations.
     */
    @Test
    void requireAttachmentAccessRejectsAmbiguousOwnership() {
        when(messageRepository.findConversationIdsByAttachmentUrl("/attachments/shared"))
                .thenReturn(List.of(CONVERSATION_ID, "another-conversation"));

        assertThrows(
                IllegalArgumentException.class,
                () -> authorizationService.requireAttachmentAccess(
                        "/attachments/shared",
                        ACTIVE_USER_ID));

        verify(conversationRepository, never()).findById(CONVERSATION_ID);
    }

    /**
     * Creates a conversation fixture containing an active or inactive member.
     *
     * @param active whether the fixture participant should remain active
     * @return conversation aggregate used by authorization tests
     */
    private Conversation createConversation(boolean active) {
        Conversation conversation = new Conversation(
                ConversationType.GROUP,
                "Test group",
                null,
                null,
                "creator-user");
        conversation.setId(CONVERSATION_ID);

        ConversationParticipant participant = new ConversationParticipant(
                CONVERSATION_ID,
                ACTIVE_USER_ID,
                ParticipantRole.MEMBER);
        if (!active) {
            participant.leave();
        }
        conversation.addParticipant(participant);
        return conversation;
    }
}
