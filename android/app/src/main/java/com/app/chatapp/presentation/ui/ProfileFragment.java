package com.app.chatapp.presentation.ui;

import android.content.Intent;
import android.net.Uri;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.google.android.material.card.MaterialCardView;
import android.graphics.Color;
import com.google.android.material.color.MaterialColors;
import com.app.chatapp.BuildConfig;
import com.app.chatapp.ChatApplication;
import com.app.chatapp.R;
import com.app.chatapp.authentication.domain.model.UserProfile;
import com.app.chatapp.core.utils.FileUtils;
import com.app.chatapp.core.utils.ThemeUtils;
import com.app.chatapp.presentation.activity.SplashActivity;
import com.app.chatapp.presentation.viewmodel.ProfileViewModel;
import com.bumptech.glide.Glide;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import java.io.File;

public class ProfileFragment extends Fragment {
    private ProfileViewModel viewModel;
    private View rootView;
    private TextView tvName, tvStatus, tvBio, tvProjects, tvConnections, tvEmail, tvPhone, tvLocation;
    private TextView tvGoogleEmail, tvLinkStatus;
    private TextView tvVDSpaceUsername, tvVDSpaceEmail, tvVDSpaceStatus;
    private ImageView ivGoogleAvatar, ivVDSpaceLogo;
    private View layoutPhone, layoutLocation;
    private ImageView ivAvatar, ivPresenceStatus;
    private ActivityResultLauncher<PickVisualMediaRequest> pickMedia;

    private final Handler countdownHandler = new Handler(Looper.getMainLooper());
    private final Runnable countdownRunnable = new Runnable() {
        @Override
        public void run() {
            UserProfile profile = viewModel.getProfile().getValue();
            if (profile != null && profile.getScheduledDeletionAt() != null) {
                updateCountdown(profile.getScheduledDeletionAt());
                countdownHandler.postDelayed(this, 1000); // update every second
            }
        }
    };

    private final ActivityResultLauncher<android.content.Intent> googleLinkLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                    Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                    handleGoogleLinkResult(task);
                }
            }
    );

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        pickMedia = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
            if (uri != null) {
                showPreviewDialog(uri);
            }
        });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        this.rootView = view;

        ChatApplication app = (ChatApplication) requireActivity().getApplication();
        ProfileViewModel.Factory factory = new ProfileViewModel.Factory(
                app.getAppComponent().authRepository(),
                app.getAppComponent().socialRepository()
        );
        viewModel = new ViewModelProvider(this, factory).get(ProfileViewModel.class);

        ivAvatar = view.findViewById(R.id.ivProfileAvatar);
        ivPresenceStatus = view.findViewById(R.id.ivPresenceStatus);
        tvName = view.findViewById(R.id.tvProfileName);
        tvStatus = view.findViewById(R.id.tvProfileStatus);
        tvBio = view.findViewById(R.id.tvProfileBio);
        tvProjects = view.findViewById(R.id.tvProjectsCount);
        tvConnections = view.findViewById(R.id.tvConnectionsCount);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        tvPhone = view.findViewById(R.id.tvProfilePhone);
        tvLocation = view.findViewById(R.id.tvProfileLocation);
        tvGoogleEmail = view.findViewById(R.id.tvGoogleEmail);
        tvLinkStatus = view.findViewById(R.id.tvLinkStatus);
        ivGoogleAvatar = view.findViewById(R.id.ivGoogleAvatar);
        tvVDSpaceUsername = view.findViewById(R.id.tvVDSpaceUsername);
        tvVDSpaceEmail = view.findViewById(R.id.tvVDSpaceEmail);
        tvVDSpaceStatus = view.findViewById(R.id.tvVDSpaceStatus);
        ivVDSpaceLogo = view.findViewById(R.id.ivVDSpaceLogo);
        layoutPhone = view.findViewById(R.id.layoutProfilePhone);
        layoutLocation = view.findViewById(R.id.layoutProfileLocation);

        view.findViewById(R.id.btnChangeAvatar).setOnClickListener(v -> 
            pickMedia.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));

        view.findViewById(R.id.btnLinkGoogle).setOnClickListener(v -> {
            com.app.chatapp.authentication.infrastructure.network.dto.AuthenticationProviderDto gp = viewModel.getGoogleProvider().getValue();
            if (gp == null) {
                startGoogleLink();
            } else {
                showGoogleManagementDialog(gp);
            }
        });

        view.findViewById(R.id.cardVDSpaceAccount).setOnClickListener(v -> {
            com.app.chatapp.authentication.infrastructure.network.dto.AuthenticationProviderDto lp = viewModel.getLocalProvider().getValue();
            if (lp == null) {
                showBindLocalDialog();
            } else {
                Toast.makeText(requireContext(), "VDSpace account is already active", Toast.LENGTH_SHORT).show();
            }
        });

        // Theme Quick Actions
        view.findViewById(R.id.btnThemeLight).setOnClickListener(v -> updateTheme(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO));
        view.findViewById(R.id.btnThemeDark).setOnClickListener(v -> updateTheme(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES));
        view.findViewById(R.id.btnThemeSystem).setOnClickListener(v -> updateTheme(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));

        view.findViewById(R.id.btnEditProfile).setOnClickListener(v -> {
            UserProfile current = viewModel.getProfile().getValue();
            if (current != null) {
                Bundle args = new Bundle();
                args.putSerializable("profile", current);
                Navigation.findNavController(v).navigate(R.id.action_profile_to_editProfile, args);
            }
        });

        view.findViewById(R.id.btnSecurity).setOnClickListener(v -> 
            Toast.makeText(v.getContext(), "Security settings coming soon", Toast.LENGTH_SHORT).show());
        
        view.findViewById(R.id.btnSettings).setOnClickListener(v -> 
            Toast.makeText(v.getContext(), "App settings coming soon", Toast.LENGTH_SHORT).show());

        View btnInactivate = view.findViewById(R.id.btnInactivateAccount);
        if (btnInactivate != null) btnInactivate.setOnClickListener(v -> showInactivateConfirmation(v));
        
        View btnDelete = view.findViewById(R.id.btnPermanentDelete);
        if (btnDelete != null) btnDelete.setOnClickListener(v -> showPermanentDeleteConfirmation(v));

        view.findViewById(R.id.btnLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            String webClientId = getString(R.string.default_web_client_id);
            android.util.Log.d("ProfileFragment", "Logout - Injected Web Client ID: [" + webClientId + "]");
            GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestIdToken(webClientId)
                    .requestEmail()
                    .build();
            GoogleSignInClient client = GoogleSignIn.getClient(requireActivity(), gso);
            client.signOut().addOnCompleteListener(task -> {
                // Also revoke access to ensure the account chooser is shown next time
                client.revokeAccess().addOnCompleteListener(task2 -> {
                    viewModel.logout();
                });
            });
        });

        viewModel.getProfile().observe(getViewLifecycleOwner(), this::updateUi);
        viewModel.getGoogleProvider().observe(getViewLifecycleOwner(), this::updateGoogleProviderUi);
        viewModel.getLocalProvider().observe(getViewLifecycleOwner(), this::updateLocalProviderUi);
        viewModel.getActualConnectionsCount().observe(getViewLifecycleOwner(), (Integer count) -> {
            if (count != null) tvConnections.setText(String.valueOf(count));
        });
        viewModel.getLoggedOut().observe(getViewLifecycleOwner(), loggedOut -> {
            if (loggedOut && getActivity() != null) {
                Intent intent = new Intent(getActivity(), SplashActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });
        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) Toast.makeText(getContext(), err, Toast.LENGTH_SHORT).show();
        });

        viewModel.loadProfile();
        // showInactivateConfirmation(null);
    }

    private void startGoogleLink() {
        String webClientId = getString(R.string.default_web_client_id);
        android.util.Log.d("ProfileFragment", "Link - Injected Web Client ID: [" + webClientId + "]");
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(webClientId)
                .requestEmail()
                .build();
        GoogleSignInClient client = GoogleSignIn.getClient(requireActivity(), gso);
        client.signOut().addOnCompleteListener(task -> {
            googleLinkLauncher.launch(client.getSignInIntent());
        });
    }

    private void handleGoogleLinkResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount account = completedTask.getResult(ApiException.class);
            if (account != null) {
                firebaseLinkWithGoogle(account.getIdToken());
            }
        } catch (ApiException e) {
            Toast.makeText(requireContext(), "Google sign in failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showGoogleManagementDialog(com.app.chatapp.authentication.infrastructure.network.dto.AuthenticationProviderDto gp) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_google_account_management, null);
        TextView tvEmail = dialogView.findViewById(R.id.tvDialogGoogleEmail);
        TextView tvLinkedAt = dialogView.findViewById(R.id.tvDialogLinkedAt);
        View cardWarning = dialogView.findViewById(R.id.cardGoogleOnlyWarning);
        View btnUnlink = dialogView.findViewById(R.id.btnDialogUnlink);
        View btnChange = dialogView.findViewById(R.id.btnDialogChange);

        tvEmail.setText(gp.getEmail());
        if (gp.getLinkedAt() != null) {
            tvLinkedAt.setText("Linked on: " + gp.getLinkedAt());
            tvLinkedAt.setVisibility(View.VISIBLE);
        } else {
            tvLinkedAt.setVisibility(View.GONE);
        }

        com.app.chatapp.authentication.infrastructure.network.dto.AuthenticationProviderDto lp = viewModel.getLocalProvider().getValue();
        boolean hasLocal = (lp != null);

        if (hasLocal) {
            cardWarning.setVisibility(View.GONE);
            btnUnlink.setEnabled(true);
            btnUnlink.setAlpha(1.0f);
        } else {
            cardWarning.setVisibility(View.VISIBLE);
            btnUnlink.setEnabled(false);
            btnUnlink.setAlpha(0.5f);
        }

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Manage Google Account")
                .setView(dialogView)
                .show();

        btnChange.setOnClickListener(v -> {
            dialog.dismiss();
            startGoogleLink();
        });

        btnUnlink.setOnClickListener(v -> {
            dialog.dismiss();
            viewModel.unlinkGoogle();
        });
    }

    private void firebaseLinkWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        FirebaseAuth.getInstance().signInWithCredential(credential)
                .addOnCompleteListener(requireActivity(), task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                        if (user != null) {
                            user.getIdToken(true).addOnCompleteListener(t -> {
                                if (t.isSuccessful() && t.getResult() != null) {
                                    String firebaseIdToken = t.getResult().getToken();
                                    viewModel.linkGoogle(firebaseIdToken);
                                }
                            });
                        }
                    }
                });
    }

    private void updateGoogleProviderUi(com.app.chatapp.authentication.infrastructure.network.dto.AuthenticationProviderDto provider) {
        if (provider != null) {
            tvGoogleEmail.setText(provider.getEmail());
            tvLinkStatus.setText("Update");
            ivGoogleAvatar.setAlpha(1.0f);
        } else {
            tvGoogleEmail.setText("Not linked");
            tvLinkStatus.setText("Link");
            ivGoogleAvatar.setAlpha(0.5f);
        }
    }

    private void updateLocalProviderUi(com.app.chatapp.authentication.infrastructure.network.dto.AuthenticationProviderDto provider) {
        if (provider != null) {
            tvVDSpaceUsername.setText(viewModel.getProfile().getValue() != null ? viewModel.getProfile().getValue().getUsername() : "VDSpace Account");
            tvVDSpaceEmail.setText(provider.getEmail());
            tvVDSpaceStatus.setText("Active");
            int color = com.google.android.material.color.MaterialColors.getColor(tvVDSpaceStatus, com.google.android.material.R.attr.colorOnSurfaceVariant);
            tvVDSpaceStatus.setTextColor(color);
            ivVDSpaceLogo.setAlpha(1.0f);
        } else {
            tvVDSpaceUsername.setText("VDSpace Account");
            tvVDSpaceEmail.setText("Not linked");
            tvVDSpaceStatus.setText("Set password");
            int color = com.google.android.material.color.MaterialColors.getColor(requireContext(), androidx.appcompat.R.attr.colorPrimary, Color.BLUE);
            tvVDSpaceStatus.setTextColor(color);
            ivVDSpaceLogo.setAlpha(0.5f);
        }
        
        boolean isDark = (requireContext().getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        ivVDSpaceLogo.setImageResource(isDark ? R.drawable.logo_white : R.drawable.logo_black);
    }

    private void showBindLocalDialog() {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_bind_local, null);
        com.google.android.material.textfield.TextInputEditText etUsername = view.findViewById(R.id.etUsername);
        com.google.android.material.textfield.TextInputEditText etPassword = view.findViewById(R.id.etPassword);
        
        // Pre-fill username if available
        if (viewModel.getProfile().getValue() != null) {
            etUsername.setText(viewModel.getProfile().getValue().getUsername());
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Create VDSpace Account")
                .setMessage("Add a username and password to your account for native sign-in.")
                .setView(view)
                .setPositiveButton("Create", (dialog, which) -> {
                    String username = etUsername.getText().toString().trim();
                    String password = etPassword.getText().toString();
                    if (username.isEmpty() || password.length() < 8) {
                        Toast.makeText(requireContext(), "Username required and password must be 8+ characters", Toast.LENGTH_LONG).show();
                        return;
                    }
                    viewModel.bindLocal(username, password);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showPreviewDialog(Uri uri) {
        AvatarPreviewDialogFragment dialog = AvatarPreviewDialogFragment.newInstance(uri);
        dialog.setOnAvatarConfirmedListener(this::handleAvatarUpload);
        dialog.show(getChildFragmentManager(), "avatar_preview");
    }

    private void handleAvatarUpload(Uri uri) {
        File file = FileUtils.getFileFromUri(requireContext(), uri);
        if (file != null) {
            viewModel.uploadAvatar(file);
        } else {
            Toast.makeText(getContext(), "Error preparing image", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateTheme(int mode) {
        viewModel.setThemeMode(mode);
        ThemeUtils.applyTheme(mode);
        Toast.makeText(getContext(), "Theme updated", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.startPolling();
        startCountdown();
    }

    @Override
    public void onPause() {
        super.onPause();
        viewModel.stopPolling();
        stopCountdown();
    }

    private void startCountdown() {
        countdownHandler.removeCallbacks(countdownRunnable);
        countdownHandler.post(countdownRunnable);
    }

    private void stopCountdown() {
        countdownHandler.removeCallbacks(countdownRunnable);
    }

    private void updateCountdown(String scheduledAt) {
        if (scheduledAt == null || rootView == null) return;
        TextView tvRemaining = rootView.findViewById(R.id.tvStatusRemainingTime);
        if (tvRemaining == null) return;
        String text = getRemainingTimeText(scheduledAt);
        if (!text.isEmpty()) {
            tvRemaining.setText(text);
        }
    }

    private void updateUi(UserProfile profile) {
        if (profile == null) return;
        tvName.setText(profile.getDisplayName());
        tvStatus.setText(profile.getProfessionalStatus() != null && !profile.getProfessionalStatus().isEmpty() ? 
                profile.getProfessionalStatus() : "No status");
        tvBio.setText(profile.getBio() != null && !profile.getBio().isEmpty() ? 
                profile.getBio() : "No biography provided.");
        tvProjects.setText(String.valueOf(profile.getProjectsCount()));
        tvConnections.setText(String.valueOf(profile.getConnectionsCount()));
        tvEmail.setText(profile.getEmail());

        if (profile.getPhoneNumber() != null && !profile.getPhoneNumber().isEmpty()) {
            layoutPhone.setVisibility(View.VISIBLE);
            tvPhone.setText(profile.getPhoneNumber());
        } else {
            layoutPhone.setVisibility(View.GONE);
        }

        if (profile.getLocation() != null && !profile.getLocation().isEmpty()) {
            layoutLocation.setVisibility(View.VISIBLE);
            tvLocation.setText(profile.getLocation());
        } else {
            layoutLocation.setVisibility(View.GONE);
        }

        if (profile.getAvatarUrl() != null) {
            String fullUrl = profile.getAvatarUrl().startsWith("http") ? 
                profile.getAvatarUrl() : BuildConfig.API_BASE_URL + profile.getAvatarUrl().substring(1);
            Glide.with(this)
                .load(fullUrl)
                .placeholder(R.drawable.ic_avatar_placeholder)
                .error(R.drawable.ic_avatar_placeholder)
                .into(ivAvatar);
        }
        
        ivPresenceStatus.setVisibility(View.VISIBLE);
        ivPresenceStatus.setImageResource(R.drawable.ic_green_dot);

        // Render Auto-delete component based on backend lifecycle state
        if (rootView != null) {
            ViewGroup container = rootView.findViewById(R.id.containerAutoDelete);
            if (container != null) {
                if (profile.getScheduledDeletionAt() != null) {
                    renderAutoDeleteStatus(container, profile);
                    updateCountdown(profile.getScheduledDeletionAt());
                    startCountdown();
                } else {
                    renderAutoDeleteAction(container);
                    stopCountdown();
                }
            }
        }
    }

    private void renderAutoDeleteAction(ViewGroup container) {
        // Check if already rendered to avoid unnecessary inflations
        if (container.findViewById(R.id.cardAutoDeleteAction) != null) return;
        
        container.removeAllViews();
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.layout_profile_autodelete_action, container, false);
        view.setOnClickListener(this::showScheduleDeletionConfirmation);
        container.addView(view);
    }

    private void renderAutoDeleteStatus(ViewGroup container, UserProfile profile) {
        // Check if already rendered
        if (container.findViewById(R.id.cardAutoDeleteStatus) != null) {
            // Update only the dynamic fields if already present
            TextView tvDate = container.findViewById(R.id.tvStatusDeletionDate);
            if (tvDate != null) {
                tvDate.setText(com.app.chatapp.core.utils.DateUtils.formatHumanReadable(profile.getScheduledDeletionAt()));
            }
            return;
        }

        container.removeAllViews();
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.layout_profile_autodelete_status, container, false);
        
        TextView tvDate = view.findViewById(R.id.tvStatusDeletionDate);
        if (tvDate != null) {
            tvDate.setText(com.app.chatapp.core.utils.DateUtils.formatHumanReadable(profile.getScheduledDeletionAt()));
        }
        
        view.setOnClickListener(v -> showAutoDeleteDetailsDialog(profile));
        container.addView(view);
    }

    private void showCancelDeletionConfirmation(View v) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Cancel Deletion")
                .setMessage("Are you sure you want to cancel the scheduled account deletion? Your account will remain active.")
                .setPositiveButton("Cancel Deletion", (dialog, which) -> viewModel.cancelAccountDeletion())
                .setNegativeButton("Keep Scheduled", null)
                .show();
    }

    private void showInactivateConfirmation(View v) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Inactivate Account")
                .setMessage("Are you sure you want to inactivate your account? You will be logged out and cannot access system features until you reactivate it.")
                .setPositiveButton("Inactivate", (dialog, which) -> viewModel.deactivateAccount())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showScheduleDeletionConfirmation(View v) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Schedule Deletion")
                .setMessage("Your account will be marked for deletion in 30 days. You can cancel this at any time before then by contacting support.")
                .setPositiveButton("Schedule Deletion", (dialog, which) -> viewModel.scheduleAccountDeletion())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showPermanentDeleteConfirmation(View v) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("PERMANENT DELETION")
                .setMessage("THIS ACTION IS IRREVERSIBLE. All your data, messages, and account information will be permanently deleted immediately. Are you absolutely sure?")
                .setPositiveButton("DELETE EVERYTHING", (dialog, which) -> viewModel.permanentlyDeleteAccount())
                .setNegativeButton("Cancel", null)
                .setIcon(AppCompatResources.getDrawable(requireContext(), R.drawable.ic_explosion))
                .show();
    }

    private void showAutoDeleteDetailsDialog(UserProfile profile) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_auto_delete_details, null);
        TextView tvActivated = dialogView.findViewById(R.id.tvActivatedDate);
        TextView tvDeletion = dialogView.findViewById(R.id.tvDeletionDate);
        TextView tvRemaining = dialogView.findViewById(R.id.tvRemainingTime);
        View btnCancel = dialogView.findViewById(R.id.btnCancelAutoDelete);

        tvActivated.setText(com.app.chatapp.core.utils.DateUtils.formatHumanReadable(profile.getCreatedAt()));
        tvDeletion.setText(com.app.chatapp.core.utils.DateUtils.formatHumanReadable(profile.getScheduledDeletionAt()));
        
        final Handler dialogHandler = new Handler(Looper.getMainLooper());
        final Runnable dialogRunnable = new Runnable() {
            @Override
            public void run() {
                if (tvRemaining != null && profile.getScheduledDeletionAt() != null) {
                    tvRemaining.setText(getRemainingTimeText(profile.getScheduledDeletionAt()));
                    dialogHandler.postDelayed(this, 1000);
                }
            }
        };
        dialogHandler.post(dialogRunnable);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Auto-delete Details")
                .setView(dialogView)
                .setOnDismissListener(d -> dialogHandler.removeCallbacks(dialogRunnable))
                .show();

        btnCancel.setOnClickListener(v -> {
            dialog.dismiss();
            showCancelDeletionConfirmation(v);
        });
    }

    private String getRemainingTimeText(String scheduledAt) {
        try {
            long diff = com.app.chatapp.core.utils.DateUtils.parseIso(scheduledAt) - System.currentTimeMillis();
            if (diff <= 0) return "Deletion imminent";

            long days = diff / (24 * 60 * 60 * 1000);
            long hours = (diff / (60 * 60 * 1000)) % 24;
            long minutes = (diff / (60 * 1000)) % 60;
            // Requirement says e.g. "29 days 18 hours" or "5 hours 17 minutes"
            
            if (days > 0) {
                return String.format("%d days %d hours", days, hours);
            } else if (hours > 0) {
                return String.format("%d hours %d minutes", hours, minutes);
            } else {
                long seconds = (diff / 1000) % 60;
                return String.format("%d minutes %d seconds", minutes, seconds);
            }
        } catch (Exception e) {
            return "";
        }
    }
}
