package com.app.chatapp.authentication.presentation.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ViewFlipper;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.app.chatapp.ChatApplication;
import com.app.chatapp.R;
import com.app.chatapp.authentication.domain.repository.AuthRepository;
import com.app.chatapp.authentication.presentation.viewmodel.AuthViewModel;
import com.google.android.material.button.MaterialButton;

public class VerifyEmailFragment extends Fragment {
    private AuthViewModel viewModel;
    private ViewFlipper viewFlipper;
    private View horizontalProgress;
    private String email;
    private String verificationToken;

    private static final int STATE_PENDING = 0;
    private static final int STATE_SUCCESS = 1;
    private static final int STATE_ERROR = 2;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            email = getArguments().getString("email");
            verificationToken = getArguments().getString("token");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_verify_email, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        AuthRepository authRepository = ChatApplication.getInstance().getAppComponent().authRepository();
        AuthViewModel.Factory factory = new AuthViewModel.Factory(authRepository);
        viewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);

        viewFlipper = view.findViewById(R.id.view_flipper);
        horizontalProgress = view.findViewById(R.id.progress_horizontal);
        
        // Pending state views
        TextView tvEmailDisplay = view.findViewById(R.id.tv_email_display);
        MaterialButton btnOpenEmail = view.findViewById(R.id.btn_open_email);
        MaterialButton btnResend = view.findViewById(R.id.btn_resend);
        View btnBack = view.findViewById(R.id.btn_back);

        tvEmailDisplay.setText(email != null ? email : "");

        btnOpenEmail.setOnClickListener(v -> openEmailApp());
        btnResend.setOnClickListener(v -> viewModel.resendVerification(email));
        btnBack.setOnClickListener(v -> Navigation.findNavController(v).popBackStack());

        // Success state views
        MaterialButton btnGoToLogin = view.findViewById(R.id.btn_go_to_login);
        btnGoToLogin.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.action_verify_to_login));

        // Error state views
        MaterialButton btnResendError = view.findViewById(R.id.btn_resend_error);
        MaterialButton btnBackToLogin = view.findViewById(R.id.btn_back_to_login);
        btnResendError.setOnClickListener(v -> {
            viewFlipper.setDisplayedChild(STATE_PENDING);
            viewModel.resendVerification(email);
        });
        btnBackToLogin.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.action_verify_to_login));

        setupObservers();

        // If we arrived here with a token (from deep link), verify it immediately
        if (verificationToken != null && !verificationToken.isEmpty()) {
            viewModel.verifyEmail(verificationToken);
        } else if (email != null && !email.isEmpty()) {
            viewModel.startPollingVerificationStatus(email);
        }
    }

    private void setupObservers() {
        viewModel.getEmailVerified().observe(getViewLifecycleOwner(), isVerified -> {
            if (isVerified != null && isVerified) {
                viewFlipper.setDisplayedChild(STATE_SUCCESS);
                viewModel.stopPollingVerificationStatus();
                
                // Automatically transition to login after a success message
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                    if (isAdded()) {
                        Navigation.findNavController(requireView()).navigate(R.id.action_verify_to_login);
                    }
                }, 3000);
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                if (verificationToken != null) {
                    viewFlipper.setDisplayedChild(STATE_ERROR);
                }
                // Don't stop polling on network/temp errors, AuthViewModel handles retry
            }
        });

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            if (horizontalProgress != null) {
                horizontalProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void openEmailApp() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_APP_EMAIL);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(intent);
        } catch (android.content.ActivityNotFoundException e) {
            Intent mailIntent = new Intent(Intent.ACTION_SENDTO);
            mailIntent.setData(Uri.parse("mailto:"));
            try {
                startActivity(Intent.createChooser(mailIntent, "Open with"));
            } catch (Exception ex) {
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        viewModel.stopPollingVerificationStatus();
    }
}
