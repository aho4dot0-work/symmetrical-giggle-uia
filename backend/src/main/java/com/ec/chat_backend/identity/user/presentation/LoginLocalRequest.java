package com.ec.chat_backend.identity.user.presentation;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LoginLocalRequest {

    @NotBlank
    private String email;

    @NotBlank
    private String password;

    private String deviceId;
    private String deviceInfo;
    private String ip;
}
