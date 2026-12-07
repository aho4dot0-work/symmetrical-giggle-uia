package com.app.chatapp.authentication.presentation.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.app.chatapp.core.utils.DeviceUtils;

public class GoogleOnboardingFragment extends Fragment {
    private AuthViewModel viewModel;
    private String firebaseIdToken;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_google_onboarding, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ChatApplication application = (ChatApplication) requireActivity().getApplication();
        AuthViewModel.Factory factory = new AuthViewModel.Factory(application.getAppComponent().authRepository());
        viewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);

        com.google.android.material.textfield.TextInputEditText email = view.findViewById(R.id.et_email);
        com.google.android.material.textfield.TextInputEditText displayName = view.findViewById(R.id.et_display_name);
        com.google.android.material.textfield.TextInputEditText username = view.findViewById(R.id.et_username);
        com.google.android.material.textfield.TextInputLayout tilDisplayName = view.findViewById(R.id.til_display_name);
        com.google.android.material.textfield.TextInputLayout tilUsername = view.findViewById(R.id.til_username);
        com.google.android.material.button.MaterialButton completeBtn = view.findViewById(R.id.btn_complete);
        TextView errorView = view.findViewById(R.id.tv_error);
        ProgressBar progressBar = view.findViewById(R.id.progress);

        if (getArguments() != null) {
            email.setText(getArguments().getString("email"));
            displayName.setText(getArguments().getString("displayName"));
            firebaseIdToken = getArguments().getString("firebaseIdToken");
        }

        completeBtn.setOnClickListener(v -> {
            String dn = displayName.getText() != null ? displayName.getText().toString() : "";
            String un = username.getText() != null ? username.getText().toString() : "";
            if (TextUtils.isEmpty(dn)) {
                tilDisplayName.setError("Display name is required");
                return;
            }
            viewModel.registerGoogle(firebaseIdToken, dn, un, DeviceUtils.getDeviceId(requireContext()), DeviceUtils.getDeviceInfo(), null);
        });

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            if (loading) {
                tilDisplayName.setError(null);
                tilUsername.setError(null);
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            errorView.setText(err != null ? err : "");
        });

        viewModel.getFieldErrors().observe(getViewLifecycleOwner(), details -> {
            if (details != null) {
                tilDisplayName.setError(details.get("displayName"));
                tilUsername.setError(details.get("username"));
            } else {
                tilDisplayName.setError(null);
                tilUsername.setError(null);
            }
        });

        viewModel.getAuthTokens().observe(getViewLifecycleOwner(), tokens -> {
            if (tokens != null) {
                viewModel.clearAuthTokens();
                android.content.Intent intent = new android.content.Intent(requireContext(), com.app.chatapp.MainActivity.class);
                startActivity(intent);
                requireActivity().finish();
            }
        });
    }
}
