package com.app.chatapp.engagement.infrastructure.repository;

import com.app.chatapp.engagement.domain.repository.NotificationRepository;
import com.app.chatapp.engagement.infrastructure.network.NotificationService;
import com.app.chatapp.engagement.infrastructure.network.dto.NotificationDto;
import java.util.List;
import retrofit2.Call;
import retrofit2.Response;

public class NotificationRepositoryImpl implements NotificationRepository {
    private final NotificationService notificationService;

    public NotificationRepositoryImpl(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void getNotifications(int page, int size, Callback<List<NotificationDto>> callback) {
        notificationService.getNotifications(page, size).enqueue(new retrofit2.Callback<List<NotificationDto>>() {
            @Override
            public void onResponse(Call<List<NotificationDto>> call, Response<List<NotificationDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(new Exception("Failed to fetch notifications"));
                }
            }

            @Override
            public void onFailure(Call<List<NotificationDto>> call, Throwable t) {
                callback.onError(t);
            }
        });
    }

    @Override
    public void markAsRead(String id, Callback<Void> callback) {
        notificationService.markAsRead(id).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError(new Exception("Failed to mark as read"));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                callback.onError(t);
            }
        });
    }

    @Override
    public void markAllAsRead(Callback<Void> callback) {
        notificationService.markAllAsRead().enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError(new Exception("Failed to mark all as read"));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                callback.onError(t);
            }
        });
    }

    @Override
    public void getUnreadCount(Callback<Long> callback) {
        notificationService.getUnreadCount().enqueue(new retrofit2.Callback<Long>() {
            @Override
            public void onResponse(Call<Long> call, Response<Long> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(new Exception("Failed to get unread count"));
                }
            }

            @Override
            public void onFailure(Call<Long> call, Throwable t) {
                callback.onError(t);
            }
        });
    }
}
