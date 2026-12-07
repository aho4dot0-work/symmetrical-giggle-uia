package com.app.chatapp.core.network;

import android.os.Handler;
import android.os.Looper;
import com.app.chatapp.authentication.infrastructure.persistence.AuthPreferences;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import retrofit2.Response;

public class PresenceManager {
    private static final long HEARTBEAT_INTERVAL = 30000; // 30 seconds
    private final PresenceService presenceService;
    private final AuthPreferences authPreferences;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isForeground = false;
    private final Runnable heartbeatRunnable = new Runnable() {
        @Override
        public void run() {
            if (isForeground) {
                sendHeartbeat();
                handler.postDelayed(this, HEARTBEAT_INTERVAL);
            }
        }
    };

    public PresenceManager(PresenceService presenceService, AuthPreferences authPreferences) {
        this.presenceService = presenceService;
        this.authPreferences = authPreferences;
    }

    public void onAppForeground() {
        isForeground = true;
        executor.execute(() -> {
            if (authPreferences.getAccessToken() != null) {
                try {
                    presenceService.goOnline().execute();
                } catch (Exception ignored) {}
            }
        });
        handler.removeCallbacks(heartbeatRunnable);
        handler.post(heartbeatRunnable);
    }

    public void onAppBackground() {
        isForeground = false;
        handler.removeCallbacks(heartbeatRunnable);
        executor.execute(() -> {
            if (authPreferences.getAccessToken() != null) {
                try {
                    presenceService.goOffline().execute();
                } catch (Exception ignored) {}
            }
        });
    }

    private void sendHeartbeat() {
        executor.execute(() -> {
            if (authPreferences.getAccessToken() != null) {
                try {
                    presenceService.heartbeat().execute();
                } catch (Exception ignored) {}
            }
        });
    }
}
