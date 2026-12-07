package com.ec.chat_backend.communication.conversation.domain.model;

/** Defines the authorization role held by a conversation participant. */
public enum ParticipantRole {
    /** Participant with administrative permissions for the conversation. */
    ADMIN,
    /** Standard participant without conversation-administration privileges. */
    MEMBER
}
