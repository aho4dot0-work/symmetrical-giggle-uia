package com.app.chatapp.presentation.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.app.chatapp.authentication.domain.model.UserProfile;
import com.app.chatapp.authentication.domain.repository.AuthRepository;
import com.app.chatapp.relationship.domain.model.Friend;
import com.app.chatapp.relationship.domain.repository.SocialRepository;
import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileViewModel extends ViewModel {
    private final AuthRepository authRepository;
    private final SocialRepository socialRepository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final android.os.Handler pollHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private static final long POLL_INTERVAL = 30000; // 30 seconds
    private boolean isPolling = false;

    private final MutableLiveData<UserProfile> profile = new MutableLiveData<>();
    private final MutableLiveData<Integer> actualConnectionsCount = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loggedOut = new MutableLiveData<>(false);
    private final MutableLiveData<com.app.chatapp.authentication.infrastructure.network.dto.AuthenticationProviderDto> googleProvider = new MutableLiveData<>();
    private final MutableLiveData<com.app.chatapp.authentication.infrastructure.network.dto.AuthenticationProviderDto> localProvider = new MutableLiveData<>();

    public ProfileViewModel(AuthRepository authRepository, SocialRepository socialRepository) {
        this.authRepository = authRepository;
        this.socialRepository = socialRepository;
    }

    public LiveData<UserProfile> getProfile() { return profile; }
    public LiveData<Integer> getActualConnectionsCount() { return actualConnectionsCount; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<Boolean> getLoggedOut() { return loggedOut; }
    public LiveData<com.app.chatapp.authentication.infrastructure.network.dto.AuthenticationProviderDto> getGoogleProvider() { return googleProvider; }
    public LiveData<com.app.chatapp.authentication.infrastructure.network.dto.AuthenticationProviderDto> getLocalProvider() { return localProvider; }

    public void setThemeMode(int mode) {
        authRepository.setThemeMode(mode);
    }

    public int getThemeMode() {
        return authRepository.getThemeMode();
    }

    public void loadProfile() {
        if (Boolean.TRUE.equals(loading.getValue()) && !isPolling) return;
        if (!isPolling) loading.postValue(true);
        error.postValue(null);
        executor.execute(() -> {
            try {
                UserProfile result = authRepository.getMe();
                
                // If we are logging out, ignore any results from background refreshes
                if (Boolean.TRUE.equals(getLoggedOut().getValue())) return;

                profile.postValue(result);
                
                // Fetch providers
                java.util.List<com.app.chatapp.authentication.infrastructure.network.dto.AuthenticationProviderDto> providers = authRepository.getProviders();
                
                if (Boolean.TRUE.equals(getLoggedOut().getValue())) return;

                com.app.chatapp.authentication.infrastructure.network.dto.AuthenticationProviderDto gp = providers.stream()
                        .filter(p -> "GOOGLE".equals(p.getType()))
                        .findFirst()
                        .orElse(null);
                googleProvider.postValue(gp);

                com.app.chatapp.authentication.infrastructure.network.dto.AuthenticationProviderDto lp = providers.stream()
                        .filter(p -> "LOCAL".equals(p.getType()))
                        .findFirst()
                        .orElse(null);
                localProvider.postValue(lp);

                // Also fetch actual connections count
                socialRepository.getFriends(0, 1, new SocialRepository.Callback<List<Friend>>() {
                    @Override
                    public void onSuccess(List<Friend> result, long total) {
                        if (!Boolean.TRUE.equals(getLoggedOut().getValue())) {
                            actualConnectionsCount.postValue((int) total);
                        }
                    }
                    @Override
                    public void onError(Throwable t) {
                        // fallback to profile count if social fetch fails
                    }
                });
            } catch (Exception e) {
                // Ignore errors if we are already logging out or the session was cleared
                if (!Boolean.TRUE.equals(getLoggedOut().getValue()) && !isPolling) {
                    error.postValue(e.getMessage());
                }
            } finally {
                if (!isPolling) loading.postValue(false);
            }
        });
    }

    public void startPolling() {
        if (isPolling) return;
        isPolling = true;
        pollHandler.post(pollRunnable);
    }

    public void stopPolling() {
        isPolling = false;
        pollHandler.removeCallbacks(pollRunnable);
    }

    private final Runnable pollRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isPolling) return;
            loadProfile();
            pollHandler.postDelayed(this, POLL_INTERVAL);
        }
    };

    public void logout() {
        executor.execute(() -> {
            authRepository.clearSession();
            loggedOut.postValue(true);
        });
    }

    public void uploadAvatar(File file) {
        loading.postValue(true);
        executor.execute(() -> {
            try {
                UserProfile updated = authRepository.uploadAvatar(file);
                profile.postValue(updated);
            } catch (Exception e) {
                error.postValue("Failed to upload avatar: " + e.getMessage());
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void linkGoogle(String firebaseIdToken) {
        loading.postValue(true);
        executor.execute(() -> {
            try {
                authRepository.linkGoogle(firebaseIdToken);
                loadProfile();
            } catch (Exception e) {
                error.postValue("Failed to link Google: " + e.getMessage());
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void unlinkGoogle() {
        loading.postValue(true);
        executor.execute(() -> {
            try {
                authRepository.unlinkGoogle();
                loadProfile();
            } catch (Exception e) {
                error.postValue("Failed to unlink Google: " + e.getMessage());
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void bindLocal(String username, String password) {
        loading.postValue(true);
        executor.execute(() -> {
            try {
                authRepository.bindLocal(username, password);
                loadProfile();
            } catch (Exception e) {
                error.postValue("Failed to create VDSpace account: " + e.getMessage());
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void deactivateAccount() {
        loading.postValue(true);
        executor.execute(() -> {
            try {
                authRepository.deactivateAccount();
                loggedOut.postValue(true);
            } catch (Exception e) {
                if (!Boolean.TRUE.equals(getLoggedOut().getValue())) {
                    error.postValue("Failed to deactivate account: " + e.getMessage());
                }
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void scheduleAccountDeletion() {
        loading.postValue(true);
        executor.execute(() -> {
            try {
                authRepository.scheduleAccountDeletion();
                loadProfile(); // reload to show new state
            } catch (Exception e) {
                error.postValue("Failed to schedule deletion: " + e.getMessage());
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void cancelAccountDeletion() {
        loading.postValue(true);
        executor.execute(() -> {
            try {
                authRepository.cancelAccountDeletion();
                loadProfile(); // reload to show new state
            } catch (Exception e) {
                error.postValue("Failed to cancel deletion: " + e.getMessage());
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void permanentlyDeleteAccount() {
        loading.postValue(true);
        executor.execute(() -> {
            try {
                authRepository.permanentlyDeleteAccount();
                loggedOut.postValue(true);
            } catch (Exception e) {
                if (!Boolean.TRUE.equals(getLoggedOut().getValue())) {
                    error.postValue("Failed to delete account: " + e.getMessage());
                }
            } finally {
                loading.postValue(false);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }

    public static class Factory implements ViewModelProvider.Factory {
        private final AuthRepository authRepository;
        private final SocialRepository socialRepository;

        public Factory(AuthRepository authRepository, SocialRepository socialRepository) {
            this.authRepository = authRepository;
            this.socialRepository = socialRepository;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new ProfileViewModel(authRepository, socialRepository);
        }
    }
}
