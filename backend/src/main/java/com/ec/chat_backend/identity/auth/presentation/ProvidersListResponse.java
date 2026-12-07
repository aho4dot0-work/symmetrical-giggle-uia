package com.ec.chat_backend.identity.auth.presentation;

import java.util.List;

public class ProvidersListResponse {
    private List<AuthenticationProviderDto> providers;

    public ProvidersListResponse() {}

    public ProvidersListResponse(List<AuthenticationProviderDto> providers) {
        this.providers = providers;
    }

    public List<AuthenticationProviderDto> getProviders() { return providers; }
    public void setProviders(List<AuthenticationProviderDto> providers) { this.providers = providers; }
}
