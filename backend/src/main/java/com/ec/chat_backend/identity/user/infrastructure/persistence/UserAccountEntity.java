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

@Entity
@Table(name = "user_accounts")
@Getter
@Setter
@NoArgsConstructor
public class UserAccountEntity {

    @Id
    @Column(length = 32)
    private String id;

    @Column(name = "primary_email", length = 255, unique = true)
    private String primaryEmail;

    @Column(name = "vdspace_email", length = 255)
    private String vdspaceEmail;

    @Column(name = "google_email", length = 255)
    private String googleEmail;

    @Column(name = "display_name", length = 255)
    private String displayName;

    @Column(name = "username", length = 50, unique = true)
    private String username;

    @Column(name = "professional_status", length = 255)
    private String professionalStatus;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "location", length = 255)
    private String location;

    @Column(name = "avatar_url", length = 1024)
    private String avatarUrl;

    @Column(name = "bio", columnDefinition = "text")
    private String bio;

    @Column(name = "email_verified", nullable = false)
    private Boolean emailVerified = false;

    @Column(name = "public_profile")
    private Boolean publicProfile = true;

    @Column(name = "projects_count")
    private Integer projectsCount = 0;

    @Column(name = "connections_count")
    private Integer connectionsCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private UserStatus status;

    @Column(name = "scheduled_deletion_at")
    private Instant scheduledDeletionAt;

    @Column(name = "privacy_settings", columnDefinition = "text")
    private String privacySettings;

    @Column(name = "created_at")
    private Instant createdAt;

}
