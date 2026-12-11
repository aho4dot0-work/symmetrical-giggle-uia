package com.ec.chat_backend.communication.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ec.chat_backend.collaboration.workspace.application.WorkspaceAuthorizationService;
import com.ec.chat_backend.collaboration.workspace.domain.model.WorkspacePermission;
import com.ec.chat_backend.communication.conversation.domain.model.Conversation;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationParticipant;
import com.ec.chat_backend.communication.conversation.domain.model.ConversationType;
import com.ec.chat_backend.communication.conversation.domain.model.ParticipantRole;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationParticipantRepository;
import com.ec.chat_backend.communication.conversation.domain.repository.ConversationRepository;
import com.ec.chat_backend.communication.messaging.application.service.MessageAuthorizationService;
import com.ec.chat_backend.communication.messaging.domain.model.Message;
import com.ec.chat_backend.communication.messaging.domain.repository.MessageRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Verifies that custom workspace permissions govern workspace-chat moderation. */
class WorkspaceMessageAuthorizationTest {
    private static final String CONVERSATION_ID = "workspace-chat-1";
    private static final String ACTOR_ID = "workspace-moderator";
    private static final String MESSAGE_ID = "message-1";

    private ConversationRepository conversationRepository;
    private MessageRepository messageRepository;
    private ConversationParticipantRepository participantRepository;
    private WorkspaceAuthorizationService workspaceAuthorizationService;
    private MessageAuthorizationService service;

    @BeforeEach
    void setUp() {
        conversationRepository = mock(ConversationRepository.class);
        messageRepository = mock(MessageRepository.class);
        participantRepository = mock(ConversationParticipantRepository.class);
        workspaceAuthorizationService = mock(WorkspaceAuthorizationService.class);
        service = new MessageAuthorizationService(
                conversationRepository,
                messageRepository,
                participantRepository,
                workspaceAuthorizationService);
    }

    @Test
    void allowsWorkspaceRoleWithManageMessagesPermissionToModerateChat() {
        Conversation conversation = new Conversation(
                ConversationType.WORKSPACE, "Workspace", null, null, "workspace-owner");
        conversation.setId(CONVERSATION_ID);
        conversation.addParticipant(new ConversationParticipant(
                CONVERSATION_ID, ACTOR_ID, ParticipantRole.MEMBER));

        Message message = new Message(
                CONVERSATION_ID, "another-member", "Message content", "client-message-1");
        message.setId(MESSAGE_ID);

        when(messageRepository.findById(MESSAGE_ID)).thenReturn(Optional.of(message));
        when(conversationRepository.findById(CONVERSATION_ID)).thenReturn(Optional.of(conversation));
        when(workspaceAuthorizationService.hasPermissionForConversation(
                CONVERSATION_ID, ACTOR_ID, WorkspacePermission.VIEW_WORKSPACE)).thenReturn(true);
        when(workspaceAuthorizationService.hasPermissionForConversation(
                CONVERSATION_ID, ACTOR_ID, WorkspacePermission.MANAGE_MESSAGES)).thenReturn(true);

        Message authorized = service.requireMessageModificationAccess(
                CONVERSATION_ID, MESSAGE_ID, ACTOR_ID);

        assertEquals(MESSAGE_ID, authorized.getId());
    }
}
