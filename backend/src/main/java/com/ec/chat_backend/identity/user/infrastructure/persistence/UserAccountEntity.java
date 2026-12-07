package com.ec.chat_backend.identity.user.infrastructure.persistence;

import com.ec.chat_backend.identity.user.domain.model.UserStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity mapped to the {@code user_accounts} table.
 *
 * <p>Authentication-provider and credential rows are persisted separately.
 */
@Entity
@Table(name = "user_accounts")
@Getter
@Setter
@NoArgsConstructor
public class UserAccountEntity {

    /** Primary key of the user account row. */
    @Id
    @Column(length = 32)
    private String id;

    /** Canonical email address, unique across accounts. */
    @Column(name = "primary_email", length = 255, unique = true)
    private String primaryEmail;

    /** Optional VDSpace-managed email address. */
    @Column(name = "vdspace_email", length = 255)
    private String vdspaceEmail;

    /** Optional email address from the linked Google identity. */
    @Column(name = "google_email", length = 255)
    private String googleEmail;

    /** User-facing display name. */
    @Column(name = "display_name", length = 255)
    private String displayName;

    /** Public username, unique across accounts. */
    @Column(name = "username", length = 50, unique = true)
    private String username;

    /** Optional professional status. */
    @Column(name = "professional_status", length = 255)
    private String professionalStatus;

    /** Optional contact phone number. */
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    /** Optional user-provided location. */
    @Column(name = "location", length = 255)
    private String location;

    /** Optional profile avatar URL. */
    @Column(name = "avatar_url", length = 1024)
    private String avatarUrl;

    /** Optional profile biography. */
    @Column(name = "bio", columnDefinition = "text")
    private String bio;

    /** Whether the account's canonical email has been verified. */
    @Column(name = "email_verified", nullable = false)
    private Boolean emailVerified = false;

    /** Whether the account profile is public. */
    @Column(name = "public_profile")
    private Boolean publicProfile = true;

    /** Cached project count associated with the account. */
    @Column(name = "projects_count")
    private Integer projectsCount = 0;

    /** Cached accepted-connection count. */
    @Column(name = "connections_count")
    private Integer connectionsCount = 0;

    /** Account lifecycle status persisted by enum name. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private UserStatus status;

    /** Scheduled permanent-deletion timestamp, when applicable. */
    @Column(name = "scheduled_deletion_at")
    private Instant scheduledDeletionAt;

    /** Serialized account privacy settings. */
    @Column(name = "privacy_settings", columnDefinition = "text")
    private String privacySettings;

    /** Account creation timestamp. */
    @Column(name = "created_at")
    private Instant createdAt;

}
