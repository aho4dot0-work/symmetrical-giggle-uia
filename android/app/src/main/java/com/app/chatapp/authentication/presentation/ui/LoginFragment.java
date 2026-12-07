package com.app.chatapp.authentication.presentation.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.app.chatapp.ChatApplication;
import com.app.chatapp.R;
import com.app.chatapp.authentication.presentation.viewmodel.AuthViewModel;
import com.app.chatapp.core.utils.DeviceUtils;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

public class LoginFragment extends Fragment {
    private AuthViewModel viewModel;
    private FirebaseAuth firebaseAuth;
    private String firebaseIdToken;
    private GoogleSignInClient googleSignInClient;

    private final ActivityResultLauncher<Intent> googleSignInLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                android.util.Log.d("LoginFragment", "Google Sign-In Activity Result received");
                if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                    Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                    try {
                        GoogleSignInAccount account = task.getResult(ApiException.class);
                        if (account != null) {
                            String idToken = account.getIdToken();
                            android.util.Log.d("LoginFragment", "Google ID Token obtained via Legacy API");
                            firebaseAuthWithGoogle(idToken);
                        }
                    } catch (ApiException e) {
                        android.util.Log.e("LoginFragment", "Google Sign-In failed: " + e.getStatusCode(), e);
                        Toast.makeText(requireContext(), "Google Sign-In failed: " + e.getStatusCode(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    android.util.Log.w("LoginFragment", "Google Sign-In result not OK: " + result.getResultCode());
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        android.util.Log.d("LoginFragment", "onViewCreated() started");
        ChatApplication application = (ChatApplication) requireActivity().getApplication();
        AuthViewModel.Factory factory = new AuthViewModel.Factory(application.getAppComponent().authRepository());
        viewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);

        firebaseAuth = FirebaseAuth.getInstance();
        
        String webClientId = getString(R.string.default_web_client_id);
        android.util.Log.d("LoginFragment", "Injected Web Client ID: [" + webClientId + "]");

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(webClientId)
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso);
        
        com.google.android.material.textfield.TextInputEditText email = view.findViewById(R.id.et_email);
        com.google.android.material.textfield.TextInputEditText password = view.findViewById(R.id.et_password);
        com.google.android.material.textfield.TextInputLayout tilEmail = view.findViewById(R.id.til_email);
        com.google.android.material.textfield.TextInputLayout tilPassword = view.findViewById(R.id.til_password);
        com.google.android.material.button.MaterialButton loginBtn = view.findViewById(R.id.btn_login);
        com.google.android.material.button.MaterialButton googleBtn = view.findViewById(R.id.btn_google_login);
        TextView errorView = view.findViewById(R.id.tv_error);
        ProgressBar progressBar = view.findViewById(R.id.progress);
        TextView forgotPassword = view.findViewById(R.id.tv_forgot_password);
        TextView signUp = view.findViewById(R.id.tv_signup);

        loginBtn.setOnClickListener(v -> {
            String e = email.getText() != null ? email.getText().toString() : "";
            String p = password.getText() != null ? password.getText().toString() : "";
            if (TextUtils.isEmpty(e) || TextUtils.isEmpty(p)) {
                errorView.setText("Please enter email and password");
                return;
            }
            viewModel.loginLocal(e, p, DeviceUtils.getDeviceId(requireContext()), DeviceUtils.getDeviceInfo(), null);
        });

        forgotPassword.setOnClickListener(v -> {
            Navigation.findNavController(view).navigate(R.id.action_login_to_forgot);
        });

        signUp.setOnClickListener(v -> {
            Navigation.findNavController(view).navigate(R.id.action_login_to_register);
        });

        googleBtn.setOnClickListener(v -> {
            signInWithGoogle();
        });

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            if (loading) {
                tilEmail.setError(null);
                tilPassword.setError(null);
            }
        });
        viewModel.getError().observe(getViewLifecycleOwner(), err -> errorView.setText(err != null ? err : ""));

        viewModel.getFieldErrors().observe(getViewLifecycleOwner(), details -> {
            if (details != null) {
                tilEmail.setError(details.get("email"));
                tilPassword.setError(details.get("password"));
            } else {
                tilEmail.setError(null);
                tilPassword.setError(null);
            }
        });

        viewModel.getAuthTokens().observe(getViewLifecycleOwner(), tokens -> {
            if (tokens != null) {
                viewModel.clearAuthTokens();
                Intent intent = new Intent(requireContext(), com.app.chatapp.MainActivity.class);
                startActivity(intent);
                requireActivity().finish();
            }
        });

        viewModel.getGoogleOnboardingData().observe(getViewLifecycleOwner(), result -> {
            if (result != null) {
                viewModel.clearGoogleOnboardingData();
                Bundle args = new Bundle();
                args.putString("email", result.getEmail());
                args.putString("displayName", result.getDisplayName());
                args.putString("firebaseIdToken", firebaseIdToken);
                Navigation.findNavController(view).navigate(R.id.action_login_to_googleOnboarding, args);
            }
        });

        viewModel.getEmailVerificationRequired().observe(getViewLifecycleOwner(), unverifiedEmail -> {
            if (unverifiedEmail != null) {
                showVerificationRequiredDialog(unverifiedEmail);
            }
        });

        viewModel.getAccountStatusRestriction().observe(getViewLifecycleOwner(), restriction -> {
            if (restriction != null) {
                showAccountStatusDialog(restriction);
            }
        });

        viewModel.getVerificationResent().observe(getViewLifecycleOwner(), resent -> {
            if (Boolean.TRUE.equals(resent)) {
                viewModel.clearVerificationResent();
                Toast.makeText(requireContext(), "Recovery email sent", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void signInWithGoogle() {
        android.util.Log.d("LoginFragment", "signInWithGoogle() started (Legacy)");
        String webClientId = getString(R.string.default_web_client_id);
        
        if (TextUtils.isEmpty(webClientId) || webClientId.equals("YOUR_WEB_CLIENT_ID_HERE")) {
            android.util.Log.e("LoginFragment", "Invalid Web Client ID");
            Toast.makeText(requireContext(), "Google Sign-In is not configured correctly", Toast.LENGTH_LONG).show();
            return;
        }

        // Force account chooser by signing out first
        googleSignInClient.signOut().addOnCompleteListener(requireActivity(), task -> {
            android.util.Log.d("LoginFragment", "Google Sign-Out complete, launching sign-in intent");
            Intent signInIntent = googleSignInClient.getSignInIntent();
            googleSignInLauncher.launch(signInIntent);
        });
    }

    private void showAccountStatusDialog(AuthViewModel.AccountStatusRestriction restriction) {
        String dialogTitle = "Account Inactive";
        StringBuilder dialogMessage = new StringBuilder(restriction.message != null ? restriction.message : "Your account is currently inactive.");
        String actionButton = "Reactivate Account";

        if (restriction.scheduledDeletionAt != null) {
            dialogTitle = "Inactive & Scheduled for Deletion";
            actionButton = "Reactivate & Cancel Deletion";
            
            dialogMessage.append("\n\nNOTICE: This account is scheduled for permanent deletion.");
            
            try {
                java.time.Instant deletionTime = java.time.Instant.parse(restriction.scheduledDeletionAt);
                java.time.Duration remaining = java.time.Duration.between(java.time.Instant.now(), deletionTime);
                if (!remaining.isNegative()) {
                    long days = remaining.toDays();
                    long hours = (remaining.toHours() % 24);
                    long minutes = (remaining.toMinutes() % 60);
                    
                    String countdown;
                    if (days > 0) {
                        countdown = String.format("Time remaining: %d days, %d hours", days, hours);
                    } else if (hours > 0) {
                        countdown = String.format("Time remaining: %d hours, %d minutes", hours, minutes);
                    } else {
                        countdown = String.format("Time remaining: %d minutes", minutes);
                    }
                    dialogMessage.append("\n").append(countdown);
                    
                    java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy • HH:mm")
                            .withZone(java.time.ZoneId.systemDefault());
                    dialogMessage.append("\nScheduled date: ").append(formatter.format(deletionTime));
                }
            } catch (Exception e) {
                dialogMessage.append("\nScheduled for: ").append(com.app.chatapp.core.utils.DateUtils.formatHumanReadable(restriction.scheduledDeletionAt));
            }
        }

        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle(dialogTitle)
                .setMessage(dialogMessage + "\n\nWould you like to recover your account? A confirmation email will be sent to " + restriction.email)
                .setPositiveButton(actionButton, (dialog, which) -> {
                    viewModel.requestReactivation(restriction.email);
                    viewModel.clearAccountStatusRestriction();
                })
                .setNegativeButton("Cancel", (dialog, which) -> viewModel.clearAccountStatusRestriction())
                .setOnCancelListener(dialog -> viewModel.clearAccountStatusRestriction())
                .show();
    }

    private void showVerificationRequiredDialog(String email) {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle("Email Verification Required")
                .setMessage("Your account has not been activated yet. Please check your inbox for the verification link.")
                .setPositiveButton("Resend Email", (dialog, which) -> {
                    viewModel.resendVerification(email);
                    Toast.makeText(requireContext(), "Verification email resent", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(requireActivity(), task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        if (user != null) {
                            user.getIdToken(true).addOnCompleteListener(t -> {
                                if (t.isSuccessful() && t.getResult() != null) {
                                    this.firebaseIdToken = t.getResult().getToken();
                                    viewModel.loginGoogle(this.firebaseIdToken, DeviceUtils.getDeviceId(requireContext()), DeviceUtils.getDeviceInfo(), null);
                                } else {
                                    android.util.Log.e("LoginFragment", "Failed to get Firebase token");
                                    Toast.makeText(requireContext(), "Failed to get Firebase token", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else {
                            android.util.Log.e("LoginFragment", "Firebase user is null after successful auth");
                        }
                    } else {
                        android.util.Log.e("LoginFragment", "Firebase authentication failed");
                        Toast.makeText(requireContext(), "Firebase authentication failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
