package com.app.chatapp.engagement.presentation.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.app.chatapp.engagement.domain.repository.NotificationRepository;
import com.app.chatapp.engagement.infrastructure.network.dto.NotificationDto;
import com.app.chatapp.authentication.domain.repository.AuthRepository;
import java.util.ArrayList;
import java.util.List;

public class NotificationViewModel extends ViewModel {
    private final NotificationRepository notificationRepository;
    private final AuthRepository authRepository;

    private final MutableLiveData<List<NotificationDto>> notifications = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Long> unreadCount = new MutableLiveData<>(0L);

    private boolean isPolling = false;
    private final android.os.Handler pollHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private static final long POLL_INTERVAL = 10000; // 10 seconds

    public NotificationViewModel(NotificationRepository notificationRepository, AuthRepository authRepository) {
        this.notificationRepository = notificationRepository;
        this.authRepository = authRepository;
    }

    public LiveData<List<NotificationDto>> getNotifications() { return notifications; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<Long> getUnreadCount() { return unreadCount; }

    public void loadNotifications() {
        loadNotifications(false);
    }

    public void loadNotifications(boolean silent) {
        if (!silent) {
            loading.postValue(true);
            error.postValue(null);
        }
        notificationRepository.getNotifications(0, 50, new NotificationRepository.Callback<List<NotificationDto>>() {
            @Override
            public void onSuccess(List<NotificationDto> result) {
                notifications.postValue(result);
                if (!silent) {
                    loading.postValue(false);
                }
            }

            @Override
            public void onError(Throwable t) {
                if (!silent) {
                    error.postValue(t.getMessage());
                    loading.postValue(false);
                }
            }
        });
    }

    public void startPolling() {
        if (isPolling) return;
        isPolling = true;
        pollHandler.postDelayed(pollRunnable, POLL_INTERVAL);
    }

    public void stopPolling() {
        isPolling = false;
        pollHandler.removeCallbacks(pollRunnable);
    }

    private final Runnable pollRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isPolling) return;
            loadNotifications(true);
            loadUnreadCount();
            pollHandler.postDelayed(this, POLL_INTERVAL);
        }
    };

    public void markAsRead(String id) {
        notificationRepository.markAsRead(id, new NotificationRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                loadNotifications(true);
                loadUnreadCount();
            }

            @Override
            public void onError(Throwable t) {
                error.postValue(t.getMessage());
            }
        });
    }

    public void markAllAsRead() {
        notificationRepository.markAllAsRead(new NotificationRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                loadNotifications(true);
                loadUnreadCount();
            }

            @Override
            public void onError(Throwable t) {
                error.postValue(t.getMessage());
            }
        });
    }

    public void loadUnreadCount() {
        notificationRepository.getUnreadCount(new NotificationRepository.Callback<Long>() {
            @Override
            public void onSuccess(Long result) {
                unreadCount.postValue(result);
            }

            @Override
            public void onError(Throwable t) {
                // ignore
            }
        });
    }

    public void cancelDeletion() {
        loading.postValue(true);
        new Thread(() -> {
            try {
                authRepository.cancelAccountDeletion();
                loadNotifications(true);
                loadUnreadCount();
            } catch (Exception e) {
                error.postValue(e.getMessage());
            } finally {
                loading.postValue(false);
            }
        }).start();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        stopPolling();
    }

    public static class Factory implements ViewModelProvider.Factory {
        private final NotificationRepository notificationRepository;
        private final AuthRepository authRepository;

        public Factory(NotificationRepository notificationRepository, AuthRepository authRepository) {
            this.notificationRepository = notificationRepository;
            this.authRepository = authRepository;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new NotificationViewModel(notificationRepository, authRepository);
        }
    }
}
