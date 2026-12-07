package com.ec.chat_backend.identity.user.presentation;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDto {
    private String userId;
    private String email;
    private String vdspaceEmail;
    private String googleEmail;
    private String username;
    private String displayName;
    private String professionalStatus;
    private String bio;
    private String phoneNumber;
    private String location;
    private String avatarUrl;
    private boolean emailVerified;
    private boolean publicProfile;
    private int projectsCount;
    private int connectionsCount;
    private String status;
    private Instant scheduledDeletionAt;
    private Instant createdAt;
}
