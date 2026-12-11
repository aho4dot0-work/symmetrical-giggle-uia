package com.ec.chat_backend.engagement.notification.domain.model;

/**
 * Categorizes account, messaging, social, and system notifications delivered to users.
 */
public enum NotificationType {
    // Identity & Account
    /** A Google identity provider was linked to the account. */
    GOOGLE_ACCOUNT_LINKED,
    /** The Google identity provider associated with the account changed. */
    GOOGLE_ACCOUNT_CHANGED,
    /** The account's primary email address was updated. */
    PRIMARY_EMAIL_UPDATED,
    /** The account was activated. */
    ACCOUNT_ACTIVATED,
    /** The account was inactivated. */
    ACCOUNT_INACTIVATED,
    /** A previously inactive account was reactivated. */
    ACCOUNT_REACTIVATED,
    /** A request to reactivate an account was submitted. */
    REACTIVATION_REQUESTED,
    /** Account deletion was scheduled for a future date. */
    ACCOUNT_DELETION_SCHEDULED,
    /** A scheduled account deletion was cancelled. */
    ACCOUNT_DELETION_CANCELLED,
    /** Permanent account deletion was confirmed. */
    PERMANENT_DELETION_CONFIRMED,
    /** A security-relevant event occurred on the account. */
    SECURITY_EVENT,
    
    // Messaging
    /** A new message was received in a conversation. */
    NEW_MESSAGE,
    /** The recipient was mentioned in a message. */
    MENTION,
    /** Another user replied to a message authored by the recipient. */
    REPLY_RECEIVED,
    
    // Social
    /** The recipient received a connection request. */
    CONNECTION_REQUEST_RECEIVED,
    /** A connection request sent by the recipient was accepted. */
    CONNECTION_REQUEST_ACCEPTED,
    /** A connection involving the recipient was removed. */
    CONNECTION_REMOVED,

    /** A system-generated message is available to the recipient. */
    SYSTEM_MESSAGE,
    /** The recipient has been invited to a workspace. */
    WORKSPACE_INVITATION,
    /** A pending workspace membership has been approved. */
    WORKSPACE_MEMBER_APPROVAL,
    /** A workspace membership request has been declined. */
    WORKSPACE_MEMBER_REJECTED,
    /** The recipient has been assigned a workspace task. */
    WORKSPACE_TASK_ASSIGNED,
    /** A scheduled workspace reminder is due. */
    WORKSPACE_REMINDER,
    /** The recipient was mentioned in a workspace chat. */
    WORKSPACE_MENTION
}
