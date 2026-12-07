package com.app.chatapp.authentication.infrastructure.network.dto;

import java.util.List;

public class ProvidersListResponseDto {
    private List<AuthenticationProviderDto> providers;

    public List<AuthenticationProviderDto> getProviders() { return providers; }
}
