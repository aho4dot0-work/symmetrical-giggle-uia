package com.ec.chat_backend.communication.conversation.domain.model;

/** Defines the supported conversation categories. */
public enum ConversationType {
    /** One-to-one conversation between participants. */
    DIRECT,
    /** Conversation with a named or multi-member group. */
    GROUP,
    /** Conversation associated with a workspace context. */
    WORKSPACE
}
