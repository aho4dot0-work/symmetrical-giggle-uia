package com.app.chatapp.presentation.ui;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.app.chatapp.BuildConfig;
import com.app.chatapp.ChatApplication;
import com.app.chatapp.R;
import com.app.chatapp.authentication.domain.model.UserProfile;
import com.app.chatapp.core.utils.FileUtils;
import com.app.chatapp.presentation.viewmodel.EditProfileViewModel;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.materialswitch.MaterialSwitch;
import java.io.File;

public class EditProfileFragment extends Fragment {
    private EditProfileViewModel viewModel;
    private EditText etName, etUsername, etStatus, etBio, etPhoneNumber, etLocation;
    private MaterialSwitch switchPublic;
    private ImageView ivAvatar;
    private UserProfile initialProfile;
    private String currentAvatarUrl;
    private ActivityResultLauncher<PickVisualMediaRequest> pickMedia;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            initialProfile = (UserProfile) getArguments().getSerializable("profile");
            if (initialProfile != null) {
                currentAvatarUrl = initialProfile.getAvatarUrl();
            }
        }
        pickMedia = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
            if (uri != null) {
                showPreviewDialog(uri);
            }
        });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ChatApplication app = (ChatApplication) requireActivity().getApplication();
        EditProfileViewModel.Factory factory = new EditProfileViewModel.Factory(app.getAppComponent().authRepository());
        viewModel = new ViewModelProvider(this, factory).get(EditProfileViewModel.class);

        etName = view.findViewById(R.id.etDisplayName);
        etUsername = view.findViewById(R.id.etUsername);
        etStatus = view.findViewById(R.id.etProfessionalStatus);
        etBio = view.findViewById(R.id.etBio);
        etPhoneNumber = view.findViewById(R.id.etPhoneNumber);
        etLocation = view.findViewById(R.id.etLocation);
        switchPublic = view.findViewById(R.id.switchPublicProfile);
        ivAvatar = view.findViewById(R.id.ivEditAvatar);

        if (initialProfile != null) {
            etName.setText(initialProfile.getDisplayName());
            etUsername.setText(initialProfile.getUsername());
            etStatus.setText(initialProfile.getProfessionalStatus());
            etBio.setText(initialProfile.getBio());
            etPhoneNumber.setText(initialProfile.getPhoneNumber());
            etLocation.setText(initialProfile.getLocation());
            switchPublic.setChecked(initialProfile.isPublicProfile());
            loadAvatar(initialProfile.getAvatarUrl());
        }

        view.findViewById(R.id.btnEditAvatarAction).setOnClickListener(v -> 
            pickMedia.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));

        MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> Navigation.findNavController(view).popBackStack());
        view.findViewById(R.id.btnCancel).setOnClickListener(v -> Navigation.findNavController(view).popBackStack());

        // Handle window insets for the scrollable content to avoid being covered by 
        // the system navigation bar or the software keyboard.
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(0, 0, 0, Math.max(systemBars.bottom, ime.bottom));
            return insets;
        });

        view.findViewById(R.id.btnSave).setOnClickListener(v -> {
            viewModel.updateProfile(
                    etName.getText().toString(),
                    etUsername.getText().toString(),
                    etStatus.getText().toString(),
                    etBio.getText().toString(),
                    etPhoneNumber.getText().toString(),
                    etLocation.getText().toString(),
                    currentAvatarUrl,
                    switchPublic.isChecked()
            );
        });

        viewModel.getAvatarUrl().observe(getViewLifecycleOwner(), url -> {
            currentAvatarUrl = url;
            loadAvatar(url);
        });

        viewModel.getSaveSuccess().observe(getViewLifecycleOwner(), success -> {
            if (success) {
                Toast.makeText(getContext(), "Profile updated", Toast.LENGTH_SHORT).show();
                Navigation.findNavController(view).popBackStack();
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) {
                String code = viewModel.getErrorCode().getValue();
                if ("USERNAME_ALREADY_EXISTS".equals(code)) {
                    new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                            .setTitle("Username unavailable")
                            .setMessage("This username is already taken. Please choose another one.")
                            .setPositiveButton("OK", null)
                            .show();
                } else {
                    Toast.makeText(getContext(), err, Toast.LENGTH_SHORT).show();
                }
            }
        });

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            view.findViewById(R.id.btnSave).setEnabled(!loading);
        });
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

    private void loadAvatar(String url) {
        if (url == null) return;
        String fullUrl = url.startsWith("http") ? url : BuildConfig.API_BASE_URL + url.substring(1);
        Glide.with(this)
            .load(fullUrl)
            .placeholder(R.drawable.ic_avatar_placeholder)
            .into(ivAvatar);
    }
}
