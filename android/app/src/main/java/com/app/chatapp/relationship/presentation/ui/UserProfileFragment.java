package com.app.chatapp.relationship.presentation.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.app.chatapp.BuildConfig;
import com.app.chatapp.ChatApplication;
import com.app.chatapp.R;
import com.app.chatapp.authentication.domain.model.UserProfile;
import com.app.chatapp.relationship.presentation.viewmodel.UserProfileViewModel;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class UserProfileFragment extends Fragment {
    private UserProfileViewModel viewModel;
    private String userId;

    private ImageView ivAvatar;
    private ImageView viewOnlineStatus;
    private TextView tvName, tvStatus, tvBio, tvEmail, tvPhone, tvLocation;
    private View layoutPhone, layoutLocation;
    private View btnMessage, btnUnfriend, btnConnect, btnCancelRequest, cardUnavailable;
    private MaterialButton btnBlock, btnMute;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            userId = getArguments().getString("userId");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_user_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ChatApplication app = (ChatApplication) requireActivity().getApplication();
        UserProfileViewModel.Factory factory = new UserProfileViewModel.Factory(
                app.getAppComponent().authRepository(),
                app.getAppComponent().socialRepository(),
                app.getAppComponent().conversationRepository()
        );
        viewModel = new ViewModelProvider(this, factory).get(UserProfileViewModel.class);

        MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> Navigation.findNavController(view).popBackStack());

        ivAvatar = view.findViewById(R.id.ivAvatar);
        viewOnlineStatus = view.findViewById(R.id.viewOnlineStatus);
        tvName = view.findViewById(R.id.tvName);
        tvStatus = view.findViewById(R.id.tvStatus);
        tvBio = view.findViewById(R.id.tvBio);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvPhone = view.findViewById(R.id.tvPhone);
        tvLocation = view.findViewById(R.id.tvLocation);
        layoutPhone = view.findViewById(R.id.layoutPhone);
        layoutLocation = view.findViewById(R.id.layoutLocation);

        btnMessage = view.findViewById(R.id.btnMessage);
        btnUnfriend = view.findViewById(R.id.btnUnfriend);
        btnConnect = view.findViewById(R.id.btnConnect);
        btnCancelRequest = view.findViewById(R.id.btnCancelRequest);
        btnBlock = view.findViewById(R.id.btnBlock);
        btnMute = view.findViewById(R.id.btnMute);
        cardUnavailable = view.findViewById(R.id.cardUnavailable);

        btnMessage.setOnClickListener(v -> {
            if (userId != null) viewModel.startChat(userId);
        });

        btnUnfriend.setOnClickListener(v -> {
            if (userId != null) viewModel.unfriend(userId);
        });

        btnConnect.setOnClickListener(v -> {
            if (userId != null) viewModel.sendRequest(userId, "Hi! I'd like to connect.");
        });

        btnCancelRequest.setOnClickListener(v -> {
            if (userId != null) viewModel.cancelRequest(userId);
        });
        btnBlock.setOnClickListener(v -> showBlockConfirmation());
        btnMute.setOnClickListener(v -> showMuteOptions());

        viewModel.getProfile().observe(getViewLifecycleOwner(), this::updateUi);
        viewModel.getIsFriend().observe(getViewLifecycleOwner(), isFriend -> updateActionButtons());
        viewModel.getFriendshipStatus().observe(getViewLifecycleOwner(), status -> updateActionButtons());
        viewModel.getBlockedByCurrentUser().observe(getViewLifecycleOwner(), value -> {
            updateActionButtons();
            updateModerationButtons();
        });
        viewModel.getBlockedByOtherUser().observe(getViewLifecycleOwner(), value -> {
            updateActionButtons();
            updateModerationButtons();
        });
        viewModel.getMutedByCurrentUser().observe(getViewLifecycleOwner(), value -> updateModerationButtons());
        viewModel.getRelationshipStatusLoaded().observe(getViewLifecycleOwner(), value -> updateModerationButtons());
        viewModel.getLoading().observe(getViewLifecycleOwner(), value -> updateModerationButtons());

        viewModel.getNavigateToChat().observe(getViewLifecycleOwner(), conversation -> {
            if (conversation != null) {
                viewModel.onNavigatedToChat();
                Bundle args = new Bundle();
                args.putString("conversationId", conversation.getId());
                args.putString("conversationTitle", conversation.getTitle());
                args.putString("conversationAvatar", conversation.getAvatarUrl());
                Navigation.findNavController(view).navigate(R.id.nav_messaging, args);
            }
        });

        viewModel.getFriendRemoved().observe(getViewLifecycleOwner(), removed -> {
            if (removed) {
                Toast.makeText(getContext(), "Friend removed", Toast.LENGTH_SHORT).show();
                Navigation.findNavController(view).popBackStack();
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) Toast.makeText(getContext(), err, Toast.LENGTH_LONG).show();
        });

        if (userId != null) {
            viewModel.loadProfile(userId);
        }
    }

    private void updateUi(UserProfile profile) {
        tvName.setText(profile.getDisplayName());
        tvStatus.setText(profile.getProfessionalStatus() != null && !profile.getProfessionalStatus().isEmpty() ? 
                profile.getProfessionalStatus() : "No status");
        tvBio.setText(profile.getBio() != null && !profile.getBio().isEmpty() ? 
                profile.getBio() : "No biography provided.");
        tvEmail.setText(profile.getEmail() != null ? profile.getEmail() : "N/A");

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

        if (profile.getAvatarUrl() != null && !profile.getAvatarUrl().isEmpty()) {
            String fullUrl = profile.getAvatarUrl().startsWith("http") ? 
                profile.getAvatarUrl() : BuildConfig.API_BASE_URL + profile.getAvatarUrl().substring(1);
            Glide.with(this)
                .load(fullUrl)
                .placeholder(R.drawable.ic_avatar_placeholder)
                .error(R.drawable.ic_avatar_placeholder)
                .into(ivAvatar);
        }

        viewOnlineStatus.setVisibility(View.VISIBLE);
        viewOnlineStatus.setImageResource(profile.isOnline() ? R.drawable.ic_green_dot : R.drawable.ic_red_dot);

        updateActionButtons();
        updateModerationButtons();
    }

    private void showBlockConfirmation() {
        boolean blockedByCurrent = Boolean.TRUE.equals(viewModel.getBlockedByCurrentUser().getValue());
        boolean blockedByOther = Boolean.TRUE.equals(viewModel.getBlockedByOtherUser().getValue());
        if (userId == null || (blockedByOther && !blockedByCurrent)) {
            return;
        }
        boolean blocked = blockedByCurrent;
        String displayName = tvName.getText().toString();
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(blocked ? R.string.social_unblock_title : R.string.social_block_title)
                .setMessage(getString(
                        blocked ? R.string.social_unblock_confirmation : R.string.social_block_confirmation,
                        displayName))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(
                        blocked ? R.string.social_unblock_user : R.string.social_block_user,
                        (dialog, which) -> {
                            if (blocked) {
                                viewModel.unblockUser(userId);
                            } else {
                                viewModel.blockUser(userId);
                            }
                        })
                .show();
    }

    private void showMuteOptions() {
        if (userId == null) {
            return;
        }
        boolean muted = Boolean.TRUE.equals(viewModel.getMutedByCurrentUser().getValue());
        if (muted) {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.social_unmute_title)
                    .setMessage(R.string.social_unmute_confirmation)
                    .setNegativeButton(R.string.action_cancel, null)
                    .setPositiveButton(R.string.social_unmute_user,
                            (dialog, which) -> viewModel.unmuteUser(userId))
                    .show();
            return;
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.social_mute_duration_title)
                .setItems(R.array.social_mute_durations,
                        (dialog, which) -> viewModel.muteUser(userId, muteExpiryFor(which)))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private String muteExpiryFor(int selection) {
        long durationMillis;
        switch (selection) {
            case 0:
                durationMillis = 60L * 60L * 1000L;
                break;
            case 1:
                durationMillis = 8L * 60L * 60L * 1000L;
                break;
            case 2:
                durationMillis = 24L * 60L * 60L * 1000L;
                break;
            case 3:
                durationMillis = 7L * 24L * 60L * 60L * 1000L;
                break;
            default:
                return null;
        }
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        return formatter.format(new Date(System.currentTimeMillis() + durationMillis));
    }

    private void updateModerationButtons() {
        if (btnBlock == null || btnMute == null) {
            return;
        }
        UserProfile currentProfile = viewModel.getProfile().getValue();
        boolean unavailable = currentProfile != null && currentProfile.getStatus() != null
                && !"ACTIVE".equals(currentProfile.getStatus())
                && !"DELETION_SCHEDULED".equals(currentProfile.getStatus());
        if (currentProfile == null || unavailable) {
            btnBlock.setVisibility(View.GONE);
            btnMute.setVisibility(View.GONE);
            return;
        }

        btnBlock.setVisibility(View.VISIBLE);
        btnMute.setVisibility(View.VISIBLE);
        boolean loaded = Boolean.TRUE.equals(viewModel.getRelationshipStatusLoaded().getValue());
        boolean busy = Boolean.TRUE.equals(viewModel.getLoading().getValue());
        boolean blockedByCurrent = Boolean.TRUE.equals(viewModel.getBlockedByCurrentUser().getValue());
        boolean blockedByOther = Boolean.TRUE.equals(viewModel.getBlockedByOtherUser().getValue());
        boolean muted = Boolean.TRUE.equals(viewModel.getMutedByCurrentUser().getValue());

        btnBlock.setText(blockedByCurrent ? R.string.social_unblock_user
                : blockedByOther ? R.string.social_blocked_by_user : R.string.social_block_user);
        btnBlock.setEnabled(loaded && !busy && (blockedByCurrent || !blockedByOther));
        btnMute.setText(muted ? R.string.social_unmute_user : R.string.social_mute_user);
        btnMute.setEnabled(loaded && !busy);
    }

    private void updateActionButtons() {
        UserProfile profile = viewModel.getProfile().getValue();
        if (profile == null) {
            cardUnavailable.setVisibility(View.GONE);
            btnConnect.setVisibility(View.GONE);
            btnCancelRequest.setVisibility(View.GONE);
            btnUnfriend.setVisibility(View.GONE);
            btnMessage.setEnabled(false);
            updateModerationButtons();
            return;
        }
        boolean isUnavailable = profile.getStatus() != null
                && !"ACTIVE".equals(profile.getStatus())
                && !"DELETION_SCHEDULED".equals(profile.getStatus());

        cardUnavailable.setVisibility(isUnavailable ? View.VISIBLE : View.GONE);

        if (isUnavailable) {
            btnConnect.setVisibility(View.GONE);
            btnCancelRequest.setVisibility(View.GONE);
            btnUnfriend.setVisibility(View.GONE);
            btnMessage.setEnabled(false);
            btnConnect.setEnabled(false);
            btnUnfriend.setEnabled(false);
            return;
        }

        btnMessage.setEnabled(true);
        btnConnect.setEnabled(true);
        btnUnfriend.setEnabled(true);

        Boolean isFriendValue = viewModel.getIsFriend().getValue();
        String status = viewModel.getFriendshipStatus().getValue();

        boolean relationshipBlocked = Boolean.TRUE.equals(viewModel.getBlockedByCurrentUser().getValue())
                || Boolean.TRUE.equals(viewModel.getBlockedByOtherUser().getValue());
        if (Boolean.TRUE.equals(isFriendValue)) {
            btnConnect.setVisibility(View.GONE);
            btnCancelRequest.setVisibility(View.GONE);
            btnUnfriend.setVisibility(View.VISIBLE);
            btnMessage.setVisibility(View.VISIBLE);
        } else if (relationshipBlocked) {
            btnConnect.setVisibility(View.GONE);
            btnCancelRequest.setVisibility(View.GONE);
            btnUnfriend.setVisibility(View.GONE);
            btnMessage.setVisibility(View.VISIBLE);
        } else if ("PENDING".equalsIgnoreCase(status)) {
            btnConnect.setVisibility(View.GONE);
            btnCancelRequest.setVisibility(View.VISIBLE);
            btnUnfriend.setVisibility(View.GONE);
            btnMessage.setVisibility(View.VISIBLE);
        } else {
            btnConnect.setVisibility(View.VISIBLE);
            btnCancelRequest.setVisibility(View.GONE);
            btnUnfriend.setVisibility(View.GONE);
            btnMessage.setVisibility(View.VISIBLE);
        }
        updateModerationButtons();
    }
}
