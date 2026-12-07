package com.app.chatapp.authentication.presentation.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ImageView;

public class ResetPasswordFragment extends Fragment {
    private AuthViewModel viewModel;
    private TextInputEditText etNewPassword;
    private TextInputEditText etConfirmPassword;
    private TextInputLayout tilNewPassword;
    private TextInputLayout tilConfirmPassword;
    private MaterialButton btnReset;
    private TextView tvError;
    private ProgressBar progress;
    private ImageView ivCheckLength;
    private ImageView ivCheckSpecial;
    private TextView tvCheckLength;
    private TextView tvCheckSpecial;
    private View viewStrengthBar;
    private TextView tvStrengthLabel;
    private String resetToken;
    private String requestId;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            resetToken = getArguments().getString("token", "");
            requestId = getArguments().getString("requestId", "");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reset_password, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etNewPassword = view.findViewById(R.id.et_new_password);
        etConfirmPassword = view.findViewById(R.id.et_confirm_password);
        tilNewPassword = view.findViewById(R.id.til_new_password);
        tilConfirmPassword = view.findViewById(R.id.til_confirm_password);
        btnReset = view.findViewById(R.id.btn_reset);
        tvError = view.findViewById(R.id.tv_error);
        progress = view.findViewById(R.id.progress);
        ivCheckLength = view.findViewById(R.id.iv_check_length);
        ivCheckSpecial = view.findViewById(R.id.iv_check_special);
        tvCheckLength = view.findViewById(R.id.tv_check_length);
        tvCheckSpecial = view.findViewById(R.id.tv_check_special);
        viewStrengthBar = view.findViewById(R.id.view_strength_bar);
        tvStrengthLabel = view.findViewById(R.id.tv_strength_label);
        View btnBack = view.findViewById(R.id.btn_back);

        AuthRepository authRepository = ChatApplication.getInstance().getAppComponent().authRepository();
        AuthViewModel.Factory factory = new AuthViewModel.Factory(authRepository);
        viewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);

        btnReset.setOnClickListener(v -> handleResetPassword());
        btnBack.setOnClickListener(v -> Navigation.findNavController(view).popBackStack());

        etNewPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePasswordStrength(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        viewModel.getLoading().observe(getViewLifecycleOwner(), isLoading -> {
            progress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            btnReset.setEnabled(!isLoading);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), errorMsg -> {
            if (errorMsg != null && !errorMsg.isEmpty()) {
                tvError.setText(errorMsg);
                tvError.setVisibility(View.VISIBLE);
            } else {
                tvError.setVisibility(View.GONE);
            }
        });

        viewModel.getFieldErrors().observe(getViewLifecycleOwner(), fieldErrors -> {
            if (fieldErrors != null) {
                if (fieldErrors.containsKey("newPassword")) {
                    tilNewPassword.setError(fieldErrors.get("newPassword"));
                }
                if (fieldErrors.containsKey("confirmPassword")) {
                    tilConfirmPassword.setError(fieldErrors.get("confirmPassword"));
                }
            }
        });

        viewModel.getPasswordReset().observe(getViewLifecycleOwner(), isReset -> {
            if (isReset != null && isReset) {
                viewModel.clearPasswordReset();
                Navigation.findNavController(view).navigate(R.id.action_reset_to_login);
            }
        });
    }

    private void handleResetPassword() {
        tilNewPassword.setError(null);
        tilConfirmPassword.setError(null);
        tvError.setVisibility(View.GONE);

        String newPassword = etNewPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (newPassword.isEmpty()) {
            tilNewPassword.setError("Password is required");
            return;
        }
        if (confirmPassword.isEmpty()) {
            tilConfirmPassword.setError("Confirm password is required");
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            tilConfirmPassword.setError("Passwords do not match");
            return;
        }

        String finalToken = (resetToken != null && !resetToken.isEmpty()) ? resetToken : requestId;
        viewModel.resetPassword(finalToken, newPassword);
    }

    private void updatePasswordStrength(String password) {
        if (!isAdded()) return;
        
        boolean hasMinLength = password.length() >= 8;
        boolean hasSpecialChar = password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*");

        updateCheckItem(ivCheckLength, tvCheckLength, hasMinLength);
        updateCheckItem(ivCheckSpecial, tvCheckSpecial, hasSpecialChar);

        int strengthValue = 0;
        if (!password.isEmpty()) strengthValue++;
        if (hasMinLength) strengthValue++;
        if (hasSpecialChar) strengthValue++;
        if (password.matches(".*[A-Z].*")) strengthValue++;
        if (password.matches(".*[0-9].*")) strengthValue++;

        int color;
        String label;
        int widthPercent;

        if (password.isEmpty()) {
            color = requireContext().getColor(R.color.outline);
            label = getString(R.string.auth_password_strength_weak);
            widthPercent = 0;
        } else if (strengthValue <= 2) {
            color = requireContext().getColor(R.color.error);
            label = getString(R.string.auth_password_strength_weak);
            widthPercent = 33;
        } else if (strengthValue <= 4) {
            color = requireContext().getColor(android.R.color.holo_orange_light);
            label = getString(R.string.auth_password_strength_medium);
            widthPercent = 66;
        } else {
            color = requireContext().getColor(android.R.color.holo_green_light);
            label = getString(R.string.auth_password_strength_strong);
            widthPercent = 100;
        }

        viewStrengthBar.setBackgroundColor(color);
        tvStrengthLabel.setText(label);
        tvStrengthLabel.setTextColor(color);
        
        // Update bar width
        viewStrengthBar.post(() -> {
            View view = getView();
            if (view != null) {
                ViewGroup.LayoutParams lp = viewStrengthBar.getLayoutParams();
                lp.width = view.getWidth() * widthPercent / 100;
                viewStrengthBar.setLayoutParams(lp);
            }
        });
    }

    private void updateCheckItem(ImageView iv, TextView tv, boolean isValid) {
        if (!isAdded()) return;
        
        if (isValid) {
            iv.setImageResource(R.drawable.ic_check_circle);
            iv.setColorFilter(requireContext().getColor(android.R.color.holo_green_light));
            tv.setTextColor(requireContext().getColor(R.color.onSurface));
        } else {
            iv.setImageResource(R.drawable.ic_circle);
            iv.setColorFilter(requireContext().getColor(R.color.outline));
            tv.setTextColor(requireContext().getColor(R.color.onSurfaceVariant));
        }
    }
}
