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

public class RegisterFragment extends Fragment {
    private AuthViewModel viewModel;
    private FirebaseAuth firebaseAuth;
    private String firebaseIdToken;
    private GoogleSignInClient googleSignInClient;

    private final ActivityResultLauncher<Intent> googleSignInLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                android.util.Log.d("RegisterFragment", "Google Sign-In Activity Result received");
                if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                    Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                    try {
                        GoogleSignInAccount account = task.getResult(ApiException.class);
                        if (account != null) {
                            String idToken = account.getIdToken();
                            android.util.Log.d("RegisterFragment", "Google ID Token obtained via Legacy API");
                            firebaseAuthWithGoogle(idToken);
                        }
                    } catch (ApiException e) {
                        android.util.Log.e("RegisterFragment", "Google Sign-In failed: " + e.getStatusCode(), e);
                        Toast.makeText(requireContext(), "Google Sign-In failed: " + e.getStatusCode(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    android.util.Log.w("RegisterFragment", "Google Sign-In result not OK: " + result.getResultCode());
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_register, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        android.util.Log.d("RegisterFragment", "onViewCreated() started");
        AuthViewModel.Factory factory = new AuthViewModel.Factory(ChatApplication.getInstance().getAppComponent().authRepository());
        viewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);

        firebaseAuth = FirebaseAuth.getInstance();
        
        String webClientId = getString(R.string.default_web_client_id);
        android.util.Log.d("RegisterFragment", "Injected Web Client ID: [" + webClientId + "]");

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(webClientId)
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso);

        com.google.android.material.textfield.TextInputEditText email = view.findViewById(R.id.et_email);
        com.google.android.material.textfield.TextInputEditText password = view.findViewById(R.id.et_password);
        com.google.android.material.textfield.TextInputEditText display = view.findViewById(R.id.et_display_name);
        com.google.android.material.textfield.TextInputLayout tilEmail = view.findViewById(R.id.til_email);
        com.google.android.material.textfield.TextInputLayout tilPassword = view.findViewById(R.id.til_password);
        com.google.android.material.button.MaterialButton registerBtn = view.findViewById(R.id.btn_register);
        TextView errorView = view.findViewById(R.id.tv_error);
        ProgressBar progressBar = view.findViewById(R.id.progress);
        TextView loginLink = view.findViewById(R.id.tv_login);
        com.google.android.material.button.MaterialButton googleBtn = view.findViewById(R.id.btn_google_login);

        registerBtn.setOnClickListener(v -> {
            String e = email.getText() != null ? email.getText().toString() : "";
            String p = password.getText() != null ? password.getText().toString() : "";
            String d = display.getText() != null ? display.getText().toString() : "";
            if (TextUtils.isEmpty(e) || TextUtils.isEmpty(p)) {
                errorView.setText("Please enter email and password");
                return;
            }
            viewModel.registerLocal(e, p, d);
        });

        loginLink.setOnClickListener(v -> {
            Navigation.findNavController(view).navigate(R.id.action_register_to_login);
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
        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) {
                String code = viewModel.getErrorCode().getValue();
                if ("USER_ALREADY_EXISTS".equals(code)) {
                    tilEmail.setError("A user with this email already exists");
                } else {
                    errorView.setText(err);
                }
            } else {
                errorView.setText("");
            }
        });

        viewModel.getFieldErrors().observe(getViewLifecycleOwner(), details -> {
            if (details != null) {
                tilEmail.setError(details.get("email"));
                tilPassword.setError(details.get("password"));
            } else {
                tilEmail.setError(null);
                tilPassword.setError(null);
            }
        });
        viewModel.getRegisterResult().observe(getViewLifecycleOwner(), res -> {
            if (res != null) {
                Bundle args = new Bundle();
                args.putString("email", res.getPrimaryEmail());
                viewModel.clearRegisterResult();
                Navigation.findNavController(view).navigate(R.id.action_register_to_verify, args);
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
                Navigation.findNavController(view).navigate(R.id.action_register_to_googleOnboarding, args);
            }
        });
    }

    private void signInWithGoogle() {
        android.util.Log.d("RegisterFragment", "signInWithGoogle() started (Legacy)");
        String webClientId = getString(R.string.default_web_client_id);
        
        if (TextUtils.isEmpty(webClientId) || webClientId.equals("YOUR_WEB_CLIENT_ID_HERE")) {
            android.util.Log.e("RegisterFragment", "Invalid Web Client ID");
            Toast.makeText(requireContext(), "Google Sign-In is not configured correctly", Toast.LENGTH_LONG).show();
            return;
        }

        // Force account chooser by signing out first
        googleSignInClient.signOut().addOnCompleteListener(requireActivity(), task -> {
            android.util.Log.d("RegisterFragment", "Google Sign-Out complete, launching sign-in intent");
            Intent signInIntent = googleSignInClient.getSignInIntent();
            googleSignInLauncher.launch(signInIntent);
        });
    }

    private void firebaseAuthWithGoogle(String idToken) {
        android.util.Log.d("RegisterFragment", "firebaseAuthWithGoogle() called with idToken length: " + (idToken != null ? idToken.length() : "null"));
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        android.util.Log.d("RegisterFragment", "Calling firebaseAuth.signInWithCredential");
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(requireActivity(), task -> {
                    if (task.isSuccessful()) {
                        android.util.Log.d("RegisterFragment", "Firebase Auth success");
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        if (user != null) {
                            android.util.Log.d("RegisterFragment", "Requesting Firebase ID Token for user: " + user.getUid());
                            user.getIdToken(true).addOnCompleteListener(t -> {
                                if (t.isSuccessful() && t.getResult() != null) {
                                    this.firebaseIdToken = t.getResult().getToken();
                                    android.util.Log.d("RegisterFragment", "Firebase ID Token obtained, sending to backend");
                                    viewModel.loginGoogle(this.firebaseIdToken, DeviceUtils.getDeviceId(requireContext()), DeviceUtils.getDeviceInfo(), null);
                                } else {
                                    android.util.Log.e("RegisterFragment", "Failed to get Firebase token");
                                    Toast.makeText(requireContext(), "Failed to get Firebase token", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else {
                            android.util.Log.e("RegisterFragment", "Firebase user is null after successful auth");
                        }
                    } else {
                        android.util.Log.e("RegisterFragment", "Firebase authentication failed");
                        Toast.makeText(requireContext(), "Firebase authentication failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
