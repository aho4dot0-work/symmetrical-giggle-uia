package com.app.chatapp.presentation.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.app.chatapp.authentication.domain.model.UserProfile;
import com.app.chatapp.authentication.domain.model.UserProfile;
import com.app.chatapp.authentication.domain.repository.AuthRepository;
import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EditProfileViewModel extends ViewModel {
    private final AuthRepository authRepository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<Boolean> saveSuccess = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<String> errorCode = new MutableLiveData<>();
    private final MutableLiveData<String> avatarUrl = new MutableLiveData<>();

    public EditProfileViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public LiveData<Boolean> getSaveSuccess() { return saveSuccess; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<String> getErrorCode() { return errorCode; }
    public LiveData<String> getAvatarUrl() { return avatarUrl; }

    public void updateProfile(String displayName, String username, String professionalStatus, String bio, String phoneNumber, String location, String avatarUrl, boolean publicProfile) {
        loading.postValue(true);
        error.postValue(null);
        errorCode.postValue(null);
        executor.execute(() -> {
            try {
                authRepository.updateProfile(displayName, username, professionalStatus, bio, phoneNumber, location, avatarUrl, publicProfile);
                saveSuccess.postValue(true);
            } catch (com.app.chatapp.authentication.domain.exception.ApiException e) {
                errorCode.postValue(e.getErrorCode());
                error.postValue(e.getMessage());
            } catch (Exception e) {
                error.postValue(e.getMessage());
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void uploadAvatar(File file) {
        loading.postValue(true);
        executor.execute(() -> {
            try {
                UserProfile updated = authRepository.uploadAvatar(file);
                avatarUrl.postValue(updated.getAvatarUrl());
            } catch (Exception e) {
                error.postValue("Avatar upload failed: " + e.getMessage());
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

        public Factory(AuthRepository authRepository) {
            this.authRepository = authRepository;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new EditProfileViewModel(authRepository);
        }
    }
}
