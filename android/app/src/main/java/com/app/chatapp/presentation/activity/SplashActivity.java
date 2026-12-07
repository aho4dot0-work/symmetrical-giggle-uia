package com.app.chatapp.presentation.activity;

import android.content.Intent;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import com.app.chatapp.ChatApplication;
import com.app.chatapp.MainActivity;
import com.app.chatapp.R;
import com.app.chatapp.authentication.domain.exception.ApiException;
import com.app.chatapp.authentication.domain.exception.NetworkException;
import com.app.chatapp.authentication.domain.repository.AuthRepository;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SplashActivity extends AppCompatActivity {
    private AuthRepository authRepository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        ChatApplication application = (ChatApplication) getApplication();
        authRepository = application.getAppComponent().authRepository();

        checkSession();
    }

    private void checkSession() {
        executor.execute(() -> {
            boolean isLoggedIn = false;
            try {
                // Try to refresh/validate the session. 
                // If this succeeds, it means we have valid credentials.
                authRepository.refreshAccessToken();
                isLoggedIn = true;
            } catch (Exception e) {
                // If refresh fails, we are definitely not logged in reliably.
                isLoggedIn = false;
            }

            if (isLoggedIn) {
                navigateToMain();
            } else {
                navigateToAuth();
            }
        });
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void navigateToAuth() {
        Intent intent = new Intent(this, AuthActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
