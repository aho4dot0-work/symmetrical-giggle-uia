package com.app.chatapp.engagement.domain.repository;

import com.app.chatapp.engagement.infrastructure.network.dto.NotificationDto;
import java.util.List;

public interface NotificationRepository {
    interface Callback<T> {
        void onSuccess(T result);
        void onError(Throwable t);
    }

    void getNotifications(int page, int size, Callback<List<NotificationDto>> callback);
    void markAsRead(String id, Callback<Void> callback);
    void markAllAsRead(Callback<Void> callback);
    void getUnreadCount(Callback<Long> callback);
}
