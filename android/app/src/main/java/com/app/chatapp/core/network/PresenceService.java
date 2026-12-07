package com.app.chatapp.core.network;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface PresenceService {
    @POST("api/v1/communication/presence/online")
    Call<Void> goOnline();

    @POST("api/v1/communication/presence/offline")
    Call<Void> goOffline();

    @POST("api/v1/communication/presence/heartbeat")
    Call<Void> heartbeat();

    @GET("api/v1/communication/presence/{userId}")
    Call<PresenceDto> getPresence(@Path("userId") String userId);

    class PresenceDto {
        private String userId;
        private String status;
        private String lastSeenAt;

        public String getUserId() { return userId; }
        public String getStatus() { return status; }
        public String getLastSeenAt() { return lastSeenAt; }
    }
}
