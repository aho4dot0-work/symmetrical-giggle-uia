package com.app.chatapp;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavGraph;
import androidx.navigation.fragment.NavHostFragment;
import com.app.chatapp.authentication.domain.repository.AuthRepository;
import com.app.chatapp.engagement.domain.repository.NotificationRepository;
import com.app.chatapp.core.network.PresenceManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.time.Instant;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.time.ZoneId;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private PresenceManager presenceManager;
    private android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable autoHideRunnable;
    private Runnable notificationPollRunnable;
    private android.content.SharedPreferences.OnSharedPreferenceChangeListener preferenceChangeListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ChatApplication application = (ChatApplication) getApplication();
        AuthRepository authRepository = application.getAppComponent().authRepository();
        com.app.chatapp.authentication.infrastructure.persistence.AuthPreferences authPreferences = application.getAppComponent().authPreferences();
        presenceManager = new PresenceManager(
                application.getAppComponent().presenceService(),
                authPreferences
        );

        setupBanner(authPreferences, authRepository);
        
        preferenceChangeListener = (sharedPreferences, key) -> {
            if ("scheduled_deletion_at".equals(key)) {
                handler.post(() -> setupBanner(authPreferences, authRepository));
            } else if ("access_token".equals(key)) {
                if (authPreferences.getAccessToken() == null) {
                    handler.post(() -> {
                        android.content.Intent intent = new android.content.Intent(MainActivity.this, com.app.chatapp.presentation.activity.SplashActivity.class);
                        intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        MainActivity.this.startActivity(intent);
                        MainActivity.this.finish();
                    });
                }
            }
        };
        authPreferences.registerOnSharedPreferenceChangeListener(preferenceChangeListener);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();
            
            BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
            androidx.navigation.ui.NavigationUI.setupWithNavController(bottomNav, navController);

            // Handle system insets for the bottom navigation to ensure it's above the system nav bar
            ViewCompat.setOnApplyWindowInsetsListener(bottomNav, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(0, 0, 0, systemBars.bottom);
                return insets;
            });

            // Hide bottom navigation on certain destinations as per SSOT
            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                int id = destination.getId();
                // Check if destination is in any of the nested graphs or is a specific fragment
                boolean shouldHide = false;
                
                // Get the graph id if available
                int graphId = destination.getParent() != null ? destination.getParent().getId() : -1;

                if (id == R.id.chatFragment || 
                    graphId == R.id.nav_messaging ||
                    id == R.id.conversationDetailFragment || 
                    id == R.id.userProfileFragment ||
                    id == R.id.createDirectConversationFragment || 
                    id == R.id.createGroupConversationFragment ||
                    id == R.id.editProfileFragment) {
                    shouldHide = true;
                }

                if (shouldHide) {
                    bottomNav.setVisibility(View.GONE);
                } else {
                    bottomNav.setVisibility(View.VISIBLE);
                }
                
                // Request inset re-application when visibility changes
                ViewCompat.requestApplyInsets(findViewById(R.id.main));
            });
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // Only handle top and side insets at the activity level to avoid overlapping 
            // the status bar and display cutouts. Bottom insets (navigation bar and IME)
            // are handled by the individual fragments or the BottomNavigationView
            // to allow for proper Edge-to-Edge bleeding backgrounds.
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (presenceManager != null) {
            presenceManager.onAppForeground();
        }
        setupNotificationPolling();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (presenceManager != null) {
            presenceManager.onAppBackground();
        }
        if (autoHideRunnable != null) {
            handler.removeCallbacks(autoHideRunnable);
        }
        if (notificationPollRunnable != null) {
            handler.removeCallbacks(notificationPollRunnable);
        }
    }

    private void setupNotificationPolling() {
        if (notificationPollRunnable != null) return;
        
        ChatApplication application = (ChatApplication) getApplication();
        AuthRepository authRepository = application.getAppComponent().authRepository();
        if (authRepository.getCurrentUserId() == null) return;
        
        NotificationRepository notificationRepository = application.getAppComponent().notificationRepository();
        
        notificationPollRunnable = new Runnable() {
            @Override
            public void run() {
                notificationRepository.getUnreadCount(new NotificationRepository.Callback<Long>() {
                    @Override
                    public void onSuccess(Long count) {
                        updateNotificationBadge(count);
                        handler.postDelayed(notificationPollRunnable, 30000);
                    }
                    @Override
                    public void onError(Throwable t) {
                        handler.postDelayed(notificationPollRunnable, 30000);
                    }
                });
            }
        };
        handler.post(notificationPollRunnable);
    }

    private void updateNotificationBadge(Long count) {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        if (bottomNav != null) {
            com.google.android.material.badge.BadgeDrawable badge = bottomNav.getOrCreateBadge(R.id.nav_notifications);
            if (count != null && count > 0) {
                badge.setVisible(true);
                badge.setNumber(count.intValue());
            } else {
                badge.setVisible(false);
            }
        }
    }

    private void setupBanner(com.app.chatapp.authentication.infrastructure.persistence.AuthPreferences prefs, AuthRepository authRepository) {
        android.widget.FrameLayout container = findViewById(R.id.bannerContainer);
        if (container == null) return;
        
        container.removeAllViews();
        if (autoHideRunnable != null) {
            handler.removeCallbacks(autoHideRunnable);
        }

        String deletionAt = prefs.getScheduledDeletionAt();
        if (deletionAt == null || deletionAt.isEmpty()) return;

        View banner = android.view.LayoutInflater.from(MainActivity.this).inflate(R.layout.view_deletion_warning_banner, container, false);
        container.addView(banner);

        android.widget.TextView tvDesc = banner.findViewById(R.id.tvWarningDescription);
        View btnCancel = banner.findViewById(R.id.btnCancelDeletion);
        View btnDismiss = banner.findViewById(R.id.btnDismiss);

        try {
            Instant scheduledTime = Instant.parse(deletionAt);
            Duration remaining = Duration.between(Instant.now(), scheduledTime);
            long days = remaining.toDays();
            
            String dateStr = com.app.chatapp.core.utils.DateUtils.formatHumanReadable(deletionAt);

            String desc = String.format("Your account will be deleted on %s. (%d days remaining)", dateStr, days);
            tvDesc.setText(desc);
        } catch (Exception e) {
            tvDesc.setText("Your account is scheduled for deletion.");
        }

        btnCancel.setOnClickListener(v -> {
            executor.execute(() -> {
                try {
                    authRepository.cancelAccountDeletion();
                    handler.post(() -> {
                        container.removeAllViews();
                        if (autoHideRunnable != null) handler.removeCallbacks(autoHideRunnable);
                        android.widget.Toast.makeText(this, "Account deletion cancelled", android.widget.Toast.LENGTH_LONG).show();
                    });
                } catch (Exception e) {
                    handler.post(() -> android.widget.Toast.makeText(this, "Failed to cancel deletion: " + e.getMessage(), android.widget.Toast.LENGTH_SHORT).show());
                }
            });
        });

        btnDismiss.setOnClickListener(v -> {
            container.removeAllViews();
            if (autoHideRunnable != null) handler.removeCallbacks(autoHideRunnable);
        });

        autoHideRunnable = () -> container.removeAllViews();
        handler.postDelayed(autoHideRunnable, 10000);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        try {
            return super.dispatchTouchEvent(ev);
        } catch (Exception e) {
            return true;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (preferenceChangeListener != null) {
            ChatApplication application = (ChatApplication) getApplication();
            application.getAppComponent().authPreferences().unregisterOnSharedPreferenceChangeListener(preferenceChangeListener);
        }
        executor.shutdownNow();
    }
}