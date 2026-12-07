package com.ec.chat_backend.identity.user.presentation;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterGoogleRequest {
    @NotBlank
    private String firebaseIdToken;
    
    @NotBlank
    private String displayName;
    
    private String username;
    private String deviceId;
    private String deviceInfo;
    private String ip;
}
