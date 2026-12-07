package com.app.chatapp.authentication.presentation.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
// Material views used inline by fully-qualified names
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.app.chatapp.ChatApplication;
import com.app.chatapp.R;
import com.app.chatapp.authentication.presentation.viewmodel.AuthViewModel;

public class ForgotPasswordFragment extends Fragment {
    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_forgot_password, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        AuthViewModel.Factory factory = new AuthViewModel.Factory(ChatApplication.getInstance().getAppComponent().authRepository());
        viewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);

        com.google.android.material.textfield.TextInputEditText email = view.findViewById(R.id.et_email);
        com.google.android.material.button.MaterialButton sendBtn = view.findViewById(R.id.btn_send);
        TextView errorView = view.findViewById(R.id.tv_error);
        ProgressBar progressBar = view.findViewById(R.id.progress);
        com.google.android.material.textfield.TextInputLayout tilEmail = view.findViewById(R.id.til_email);
        View btnBack = view.findViewById(R.id.btn_back);
        TextView backToLogin = view.findViewById(R.id.tv_back_to_login);

        sendBtn.setOnClickListener(v -> {
            String e = email.getText() != null ? email.getText().toString() : "";
            if (TextUtils.isEmpty(e)) {
                errorView.setText("Please enter your email");
                return;
            }
            viewModel.requestPasswordReset(e);
        });

        btnBack.setOnClickListener(v -> Navigation.findNavController(view).popBackStack());
        backToLogin.setOnClickListener(v -> Navigation.findNavController(view).popBackStack());

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            if (loading) {
                tilEmail.setError(null);
            }
        });
        viewModel.getError().observe(getViewLifecycleOwner(), err -> errorView.setText(err != null ? err : ""));

        viewModel.getFieldErrors().observe(getViewLifecycleOwner(), details -> {
            if (details != null) {
                tilEmail.setError(details.get("email"));
            } else {
                tilEmail.setError(null);
            }
        });

        viewModel.getResetRequestId().observe(getViewLifecycleOwner(), requestId -> {
            if (requestId != null) {
                String e = email.getText() != null ? email.getText().toString() : "";
                Bundle args = new Bundle();
                args.putString("requestId", requestId);
                args.putString("email", e);
                viewModel.clearResetRequestId();
                Navigation.findNavController(view).navigate(R.id.action_forgot_to_verifyOtp, args);
            }
        });
    }
}
