package com.ec.chat_backend.identity.user.domain.model;

/** Identifies the authentication mechanism linked to a user account. */
public enum ProviderType {
    /** Email/password credentials managed by the application. */
    LOCAL,
    /** Federated sign-in through Google identity services. */
    GOOGLE
}
