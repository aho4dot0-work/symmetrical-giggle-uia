package com.app.chatapp.authentication.presentation.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.app.chatapp.authentication.domain.exception.ApiException;
import com.app.chatapp.authentication.domain.exception.ValidationException;
import com.app.chatapp.authentication.domain.exception.NetworkException;
import com.app.chatapp.authentication.domain.model.AuthTokens;
import com.app.chatapp.authentication.domain.model.GoogleSignInResult;
import com.app.chatapp.authentication.domain.model.RegisterResult;
import com.app.chatapp.authentication.domain.repository.AuthRepository;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AuthViewModel extends ViewModel {
    private final AuthRepository authRepository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final ExecutorService pollingExecutor = Executors.newSingleThreadExecutor();
    private java.util.concurrent.Future<?> pollingFuture;

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<String> errorCode = new MutableLiveData<>();
    private final MutableLiveData<java.util.Map<String, String>> fieldErrors = new MutableLiveData<>();
    private final MutableLiveData<AuthTokens> authTokens = new MutableLiveData<>();
    private final MutableLiveData<RegisterResult> registerResult = new MutableLiveData<>();
    private final MutableLiveData<Boolean> emailVerified = new MutableLiveData<>();
    private final MutableLiveData<Boolean> verificationResent = new MutableLiveData<>();
    private final MutableLiveData<String> resetRequestId = new MutableLiveData<>();
    private final MutableLiveData<Boolean> otpVerified = new MutableLiveData<>();
    private final MutableLiveData<Boolean> passwordReset = new MutableLiveData<>();
    private final MutableLiveData<String> emailVerificationRequired = new MutableLiveData<>();
    private final MutableLiveData<AccountStatusRestriction> accountStatusRestriction = new MutableLiveData<>();
    private final MutableLiveData<GoogleSignInResult> googleOnboardingData = new MutableLiveData<>();

    public static class AccountStatusRestriction {
        public final String email;
        public final String status;
        public final String message;
        public final String scheduledDeletionAt;

        public AccountStatusRestriction(String email, String status, String message, String scheduledDeletionAt) {
            this.email = email;
            this.status = status;
            this.message = message;
            this.scheduledDeletionAt = scheduledDeletionAt;
        }
    }

    public AuthViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<String> getErrorCode() { return errorCode; }
    public LiveData<AuthTokens> getAuthTokens() { return authTokens; }
    public LiveData<RegisterResult> getRegisterResult() { return registerResult; }
    public LiveData<java.util.Map<String, String>> getFieldErrors() { return fieldErrors; }
    public LiveData<Boolean> getEmailVerified() { return emailVerified; }
    public LiveData<Boolean> getVerificationResent() { return verificationResent; }
    public LiveData<String> getResetRequestId() { return resetRequestId; }
    public LiveData<Boolean> getOtpVerified() { return otpVerified; }
    public LiveData<Boolean> getPasswordReset() { return passwordReset; }
    public LiveData<String> getEmailVerificationRequired() { return emailVerificationRequired; }
    public LiveData<AccountStatusRestriction> getAccountStatusRestriction() { return accountStatusRestriction; }
    public LiveData<GoogleSignInResult> getGoogleOnboardingData() { return googleOnboardingData; }

    public void clearResetRequestId() { resetRequestId.postValue(null); }
    public void clearRegisterResult() { registerResult.postValue(null); }
    public void clearOtpVerified() { otpVerified.postValue(null); }
    public void clearEmailVerified() { emailVerified.postValue(null); }
    public void clearVerificationResent() { verificationResent.postValue(null); }
    public void clearPasswordReset() { passwordReset.postValue(null); }
    public void clearAuthTokens() { authTokens.postValue(null); }
    public void clearAccountStatusRestriction() { accountStatusRestriction.postValue(null); }
    public void clearGoogleOnboardingData() { googleOnboardingData.postValue(null); }
    public void clearErrorCode() { errorCode.postValue(null); }

    public void loginLocal(String email, String password, String deviceId, String deviceInfo, String ip) {
        loading.postValue(true);
        error.postValue(null);
        errorCode.postValue(null);
        executor.execute(() -> {
            try {
                AuthTokens tokens = authRepository.loginLocal(email, password, deviceId, deviceInfo, ip);
                authTokens.postValue(tokens);
            } catch (ApiException e) {
                errorCode.postValue(e.getErrorCode());
                if ("EMAIL_NOT_VERIFIED".equals(e.getErrorCode())) {
                    emailVerificationRequired.postValue(email);
                } else if ("ACCOUNT_STATUS_RESTRICTION".equals(e.getErrorCode())) {
                    String status = e.getDetails() != null ? e.getDetails().get("status") : "UNKNOWN";
                    String scheduledDeletionAt = e.getDetails() != null ? e.getDetails().get("scheduledDeletionAt") : null;
                    accountStatusRestriction.postValue(new AccountStatusRestriction(email, status, e.getMessage(), scheduledDeletionAt));
                } else if (e instanceof ValidationException) {
                    fieldErrors.postValue(((ValidationException) e).getDetails());
                }
                error.postValue(e.getMessage());
            } catch (NetworkException e) {
                error.postValue("Network error");
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void loginGoogle(String firebaseIdToken, String deviceId, String deviceInfo, String ip) {
        loading.postValue(true);
        error.postValue(null);
        errorCode.postValue(null);
        executor.execute(() -> {
            try {
                com.app.chatapp.authentication.domain.model.GoogleSignInResult result = authRepository.loginGoogle(firebaseIdToken, deviceId, deviceInfo, ip);
                if (result.isOnboardingRequired()) {
                    googleOnboardingData.postValue(result);
                } else {
                    authTokens.postValue(result.getTokens());
                }
            } catch (ApiException e) {
                errorCode.postValue(e.getErrorCode());
                if ("ACCOUNT_STATUS_RESTRICTION".equals(e.getErrorCode())) {
                    String status = e.getDetails() != null ? e.getDetails().get("status") : "UNKNOWN";
                    String emailDetails = e.getDetails() != null ? e.getDetails().get("email") : null;
                    String scheduledDeletionAt = e.getDetails() != null ? e.getDetails().get("scheduledDeletionAt") : null;
                    accountStatusRestriction.postValue(new AccountStatusRestriction(emailDetails, status, e.getMessage(), scheduledDeletionAt));
                }
                error.postValue(e.getMessage());
            } catch (NetworkException e) {
                error.postValue("Network error");
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void registerGoogle(String firebaseIdToken, String displayName, String username, String deviceId, String deviceInfo, String ip) {
        loading.postValue(true);
        error.postValue(null);
        errorCode.postValue(null);
        executor.execute(() -> {
            try {
                AuthTokens tokens = authRepository.registerGoogle(firebaseIdToken, displayName, username, deviceId, deviceInfo, ip);
                authTokens.postValue(tokens);
            } catch (ApiException e) {
                errorCode.postValue(e.getErrorCode());
                if (e instanceof ValidationException) {
                    fieldErrors.postValue(((ValidationException) e).getDetails());
                }
                error.postValue(e.getMessage());
            } catch (NetworkException e) {
                error.postValue("Network error");
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void registerLocal(String email, String password, String displayName) {
        loading.postValue(true);
        error.postValue(null);
        errorCode.postValue(null);
        executor.execute(() -> {
            try {
                RegisterResult res = authRepository.registerLocal(email, password, displayName);
                registerResult.postValue(res);
            } catch (ApiException e) {
                errorCode.postValue(e.getErrorCode());
                if ("EMAIL_NOT_VERIFIED".equals(e.getErrorCode())) {
                    emailVerificationRequired.postValue(email);
                } else if ("ACCOUNT_STATUS_RESTRICTION".equals(e.getErrorCode())) {
                    String status = e.getDetails() != null ? e.getDetails().get("status") : "UNKNOWN";
                    String scheduledDeletionAt = e.getDetails() != null ? e.getDetails().get("scheduledDeletionAt") : null;
                    accountStatusRestriction.postValue(new AccountStatusRestriction(email, status, e.getMessage(), scheduledDeletionAt));
                } else if (e instanceof ValidationException) {
                    fieldErrors.postValue(((ValidationException) e).getDetails());
                }
                error.postValue(e.getMessage());
            } catch (NetworkException e) {
                error.postValue("Network error");
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void requestPasswordReset(String email) {
        loading.postValue(true);
        error.postValue(null);
        executor.execute(() -> {
            try {
                String requestId = authRepository.requestPasswordReset(email);
                resetRequestId.postValue(requestId);
            } catch (ApiException e) {
                if ("EMAIL_NOT_VERIFIED".equals(e.getErrorCode())) {
                    emailVerificationRequired.postValue(email);
                } else if ("ACCOUNT_STATUS_RESTRICTION".equals(e.getErrorCode())) {
                    String status = e.getDetails() != null ? e.getDetails().get("status") : "UNKNOWN";
                    String scheduledDeletionAt = e.getDetails() != null ? e.getDetails().get("scheduledDeletionAt") : null;
                    accountStatusRestriction.postValue(new AccountStatusRestriction(email, status, e.getMessage(), scheduledDeletionAt));
                } else if (e instanceof ValidationException) {
                    fieldErrors.postValue(((ValidationException) e).getDetails());
                }
                error.postValue(e.getMessage());
            } catch (NetworkException e) {
                error.postValue("Network error");
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void verifyResetOtp(String requestId, String otp) {
        loading.postValue(true);
        error.postValue(null);
        executor.execute(() -> {
            try {
                authRepository.verifyResetOtp(requestId, otp);
                otpVerified.postValue(true);
            } catch (ApiException e) {
                if ("EMAIL_NOT_VERIFIED".equals(e.getErrorCode())) {
                    emailVerificationRequired.postValue(e.getDetails().get("email"));
                } else if (e instanceof ValidationException) {
                    fieldErrors.postValue(((ValidationException) e).getDetails());
                }
                error.postValue(e.getMessage());
            } catch (NetworkException e) {
                error.postValue("Network error");
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void verifyEmail(String verificationToken) {
        loading.postValue(true);
        error.postValue(null);
        executor.execute(() -> {
            try {
                authRepository.verifyEmail(verificationToken);
                emailVerified.postValue(true);
            } catch (ApiException e) {
                error.postValue(e.getMessage());
            } catch (NetworkException e) {
                error.postValue("Network error");
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void resendVerification(String email) {
        loading.postValue(true);
        error.postValue(null);
        executor.execute(() -> {
            try {
                authRepository.resendVerification(email);
                verificationResent.postValue(true);
            } catch (ApiException e) {
                if ("EMAIL_NOT_VERIFIED".equals(e.getErrorCode())) {
                    emailVerificationRequired.postValue(email);
                } else if ("ACCOUNT_STATUS_RESTRICTION".equals(e.getErrorCode())) {
                    String status = e.getDetails() != null ? e.getDetails().get("status") : "UNKNOWN";
                    String scheduledDeletionAt = e.getDetails() != null ? e.getDetails().get("scheduledDeletionAt") : null;
                    accountStatusRestriction.postValue(new AccountStatusRestriction(email, status, e.getMessage(), scheduledDeletionAt));
                } else if (e instanceof ValidationException) {
                    fieldErrors.postValue(((ValidationException) e).getDetails());
                }
                error.postValue(e.getMessage());
            } catch (NetworkException e) {
                error.postValue("Network error");
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void resetPassword(String resetToken, String newPassword) {
        loading.postValue(true);
        error.postValue(null);
        executor.execute(() -> {
            try {
                authRepository.resetPassword(resetToken, newPassword);
                passwordReset.postValue(true);
            } catch (ApiException e) {
                if ("EMAIL_NOT_VERIFIED".equals(e.getErrorCode())) {
                    emailVerificationRequired.postValue(e.getDetails().get("email"));
                } else if (e instanceof ValidationException) {
                    fieldErrors.postValue(((ValidationException) e).getDetails());
                }
                error.postValue(e.getMessage());
            } catch (NetworkException e) {
                error.postValue("Network error");
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void requestReactivation(String email) {
        loading.postValue(true);
        error.postValue(null);
        executor.execute(() -> {
            try {
                authRepository.requestReactivation(email);
                verificationResent.postValue(true);
            } catch (ApiException e) {
                error.postValue(e.getMessage());
            } catch (NetworkException e) {
                error.postValue("Network error");
            } finally {
                loading.postValue(false);
            }
        });
    }

    public void startPollingVerificationStatus(String email) {
        stopPollingVerificationStatus();
        pollingFuture = pollingExecutor.submit(() -> {
            boolean activated = false;
            while (!activated && !Thread.currentThread().isInterrupted()) {
                try {
                    // Poll for account status instead of just email verification
                    // Activated accounts are both email-verified AND have status ACTIVE
                    activated = authRepository.isAccountActive(email);
                    if (activated) {
                        emailVerified.postValue(true);
                    } else {
                        Thread.sleep(3000);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (Exception e) {
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        });
    }

    public void stopPollingVerificationStatus() {
        if (pollingFuture != null) {
            pollingFuture.cancel(true);
            pollingFuture = null;
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdownNow();
        stopPollingVerificationStatus();
        pollingExecutor.shutdownNow();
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
            return (T) new AuthViewModel(authRepository);
        }
    }
}
