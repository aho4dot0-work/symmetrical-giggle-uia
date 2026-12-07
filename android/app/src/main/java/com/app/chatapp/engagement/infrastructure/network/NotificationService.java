package com.app.chatapp.engagement.infrastructure.network;

import com.app.chatapp.engagement.infrastructure.network.dto.NotificationDto;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface NotificationService {
    @GET("notifications")
    Call<List<NotificationDto>> getNotifications(
            @Query("page") int page,
            @Query("size") int size
    );

    @GET("notifications/unread-count")
    Call<Long> getUnreadCount();

    @POST("notifications/{id}/read")
    Call<Void> markAsRead(@Path("id") String id);

    @POST("notifications/read-all")
    Call<Void> markAllAsRead();

    @DELETE("notifications/{id}")
    Call<Void> deleteNotification(@Path("id") String id);
}
