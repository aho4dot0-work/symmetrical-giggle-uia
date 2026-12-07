package com.ec.chat_backend.identity.user.presentation;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class VerifyPasswordResetOtpRequest {

    @NotBlank
    private String requestId;

    @NotBlank
    private String otp;
}
