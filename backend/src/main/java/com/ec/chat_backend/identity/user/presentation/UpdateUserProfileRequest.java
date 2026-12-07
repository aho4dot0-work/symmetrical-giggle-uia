package com.ec.chat_backend.identity.user.presentation;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateUserProfileRequest {
    private String displayName;
    private String username;
    private String professionalStatus;
    private String bio;
    private String phoneNumber;
    private String location;
    private String avatarUrl;
    private Boolean publicProfile;
}
