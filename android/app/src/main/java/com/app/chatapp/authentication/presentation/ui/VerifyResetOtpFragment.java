package com.app.chatapp.authentication.presentation.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.app.chatapp.ChatApplication;
import com.app.chatapp.R;
import com.app.chatapp.authentication.presentation.viewmodel.AuthViewModel;

public class VerifyResetOtpFragment extends Fragment {
    private AuthViewModel viewModel;
    private String requestId;
    private String email;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            requestId = getArguments().getString("requestId");
            email = getArguments().getString("email");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_verify_reset_otp, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        AuthViewModel.Factory factory = new AuthViewModel.Factory(ChatApplication.getInstance().getAppComponent().authRepository());
        viewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);

        com.google.android.material.textfield.TextInputEditText etOtp = view.findViewById(R.id.et_otp);
        com.google.android.material.button.MaterialButton verifyBtn = view.findViewById(R.id.btn_verify);
        TextView errorView = view.findViewById(R.id.tv_error);
        ProgressBar progressBar = view.findViewById(R.id.progress);
        View btnBack = view.findViewById(R.id.btn_back);
        View btnResend = view.findViewById(R.id.btn_resend);
        TextView subtitle = view.findViewById(R.id.tv_subtitle);

        if (email != null) {
            subtitle.setText("We sent a reset code to " + email + ". Please enter it below.");
        }

        verifyBtn.setOnClickListener(v -> {
            String otp = etOtp.getText() != null ? etOtp.getText().toString() : "";
            if (TextUtils.isEmpty(otp) || otp.length() < 6) {
                errorView.setText("Please enter the 6-digit code");
                errorView.setVisibility(View.VISIBLE);
                return;
            }
            viewModel.verifyResetOtp(requestId, otp);
        });

        btnResend.setOnClickListener(v -> {
            if (email != null) {
                viewModel.requestPasswordReset(email);
                Toast.makeText(getContext(), "Code resent", Toast.LENGTH_SHORT).show();
            }
        });

        btnBack.setOnClickListener(v -> Navigation.findNavController(view).popBackStack());

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) {
                errorView.setText(err);
                errorView.setVisibility(View.VISIBLE);
            } else {
                errorView.setVisibility(View.GONE);
            }
        });

        viewModel.getOtpVerified().observe(getViewLifecycleOwner(), verified -> {
            if (Boolean.TRUE.equals(verified)) {
                Bundle args = new Bundle();
                args.putString("requestId", requestId);
                viewModel.clearOtpVerified();
                Navigation.findNavController(view).navigate(R.id.action_verifyOtp_to_reset, args);
            }
        });
    }
}
