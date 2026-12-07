package com.ec.chat_backend.identity.user.presentation;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * API representation of a user profile with account status and public profile attributes.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDto {
    /** Account identifier. */
    private String userId;
    /** Canonical email address exposed by the profile endpoint. */
    private String email;
    /** Optional VDSpace-managed email address. */
    private String vdspaceEmail;
    /** Optional email address associated with the Google identity. */
    private String googleEmail;
    /** Public username. */
    private String username;
    /** User-facing display name. */
    private String displayName;
    /** Optional professional status. */
    private String professionalStatus;
    /** Optional profile biography. */
    private String bio;
    /** Optional contact phone number. */
    private String phoneNumber;
    /** Optional user-provided location. */
    private String location;
    /** Optional avatar URL. */
    private String avatarUrl;
    /** Whether the canonical email address is verified. */
    private boolean emailVerified;
    /** Whether the profile is public. */
    private boolean publicProfile;
    /** Number of projects associated with the account. */
    private int projectsCount;
    /** Number of accepted connections. */
    private int connectionsCount;
    /** Account lifecycle status name. */
    private String status;
    /** Scheduled permanent-deletion timestamp, when applicable. */
    private Instant scheduledDeletionAt;
    /** Account creation timestamp. */
    private Instant createdAt;
}
