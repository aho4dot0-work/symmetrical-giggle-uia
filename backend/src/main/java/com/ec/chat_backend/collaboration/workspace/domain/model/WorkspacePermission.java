package com.ec.chat_backend.collaboration.workspace.domain.model;

/** Fine-grained capabilities that can be granted to a custom workspace role. */
public enum WorkspacePermission {
    VIEW_WORKSPACE,
    MANAGE_WORKSPACE,
    INVITE_MEMBERS,
    APPROVE_MEMBERS,
    KICK_MEMBERS,
    BAN_MEMBERS,
    MANAGE_ROLES,
    ASSIGN_ROLES,
    MANAGE_INVITES,
    MANAGE_STICKERS,
    SEND_MESSAGES,
    MANAGE_MESSAGES,
    CREATE_TASKS,
    MANAGE_TASKS,
    CREATE_POLLS,
    VOTE_POLLS,
    MANAGE_POLLS,
    CREATE_REMINDERS,
    MANAGE_REMINDERS,
    MENTION_EVERYONE,
    MENTION_ROLES,
    VIEW_AUDIT_LOG,
    DELETE_WORKSPACE,
    TRANSFER_OWNERSHIP
}
