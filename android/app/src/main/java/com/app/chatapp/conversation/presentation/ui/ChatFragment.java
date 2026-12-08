package com.app.chatapp.conversation.presentation.ui;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.app.chatapp.BuildConfig;
import com.app.chatapp.ChatApplication;
import com.app.chatapp.R;
import com.app.chatapp.conversation.domain.model.Conversation;
import com.app.chatapp.conversation.domain.model.Message;
import com.app.chatapp.conversation.presentation.viewmodel.ChatViewModel;
import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Coordinates the chat fragment presentation workflow.
 */
public class ChatFragment extends Fragment {
    /**
     * ViewModel providing conversation state and operations.
     */
    private ChatViewModel viewModel;
    /**
     * RecyclerView adapter rendering the current conversation.
     */
    private MessageAdapter adapter;
    /**
     * Message composer input.
     */
    private EditText etMessage;
    /**
     * Identifier of the active conversation.
     */
    private String conversationId;
    /**
     * Display title of the active conversation.
     */
    private String conversationTitle;
    /**
     * Avatar URL for the active conversation.
     */
    private String conversationAvatar;
    /**
     * Identifier of the current account.
     */
    private String currentUserId;
    /**
     * Identifier of the other conversation participant.
     */
    private String participantId;
    /**
     * View shown when the direct-conversation relationship is restricted.
     */
    private View cardNotFriend;
    /**
     * Control used to submit the current message.
     */
    private com.google.android.material.floatingactionbutton.FloatingActionButton btnSend;
    /**
     * Message currently being edited, if any.
     */
    private com.app.chatapp.conversation.domain.model.Message editingMessage = null;
    /**
     * Contextual action overlay for a selected message.
     */
    private View actionOverlay;
    /**
     * Default reaction choices available in the message toolbar.
     */
    private java.util.List<String> defaultReactions = new java.util.ArrayList<>();
    /**
     * Activity result launcher for selecting a wallpaper image.
     */
    private ActivityResultLauncher<PickVisualMediaRequest> pickWallpaper;
    /**
     * Activity result launcher for selecting message media.
     */
    private ActivityResultLauncher<PickVisualMediaRequest> pickMedia;
    /**
     * Activity result launcher for selecting a file attachment.
     */
    private ActivityResultLauncher<String[]> pickFile;

    /**
     * Quoted-message preview container.
     */
    private View llReplyPreview;
    /**
     * Display name in the quoted-message preview.
     */
    private TextView tvReplyName;
    /**
     * Message text in the quoted-message preview.
     */
    private TextView tvReplyMessage;
    /**
     * Initializes fragment state and registers required launchers.
     *
     * @param savedInstanceState previously saved fragment state
     */

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            conversationId = getArguments().getString("conversationId");
            conversationTitle = getArguments().getString("conversationTitle");
            conversationAvatar = getArguments().getString("conversationAvatar");
            participantId = getArguments().getString("participantId");
        }
        loadReactionsConfig();
        pickWallpaper = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
            if (uri != null) {
                uploadWallpaper(uri);
            }
        });
        pickMedia = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
            if (uri != null) {
                uploadAttachment(uri, com.app.chatapp.conversation.domain.model.Attachment.Type.MEDIA);
            }
        });
        pickFile = registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if (uri != null) {
                uploadAttachment(uri, com.app.chatapp.conversation.domain.model.Attachment.Type.FILE);
            }
        });
    }
    /**
     * Inflates the fragment layout.
     *
     * @param inflater layout inflater used to create the view
     *
     * @param container optional parent view container
     *
     * @param savedInstanceState previously saved fragment state
     *
     * @return resulting view, value, or state
     */

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_chat, container, false);
    }
    /**
     * Binds views, observers, listeners, and initial data.
     *
     * @param view root view created for the fragment
     *
     * @param savedInstanceState previously saved fragment state
     */

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ChatApplication app = (ChatApplication) requireActivity().getApplication();
        ChatViewModel.Factory factory = new ChatViewModel.Factory(
                app.getAppComponent().messageRepository(),
                app.getAppComponent().conversationRepository(),
                app.getAppComponent().authRepository(),
                app.getAppComponent().conversationRealtimeClient()
        );
        viewModel = new ViewModelProvider(this, factory).get(ChatViewModel.class);

        TextView tvTitle = view.findViewById(R.id.tvChatName);
        tvTitle.setText(conversationTitle != null ? conversationTitle : "Chat");

        ImageView ivAvatar = view.findViewById(R.id.imgChatAvatar);
        if (conversationAvatar != null && !conversationAvatar.isEmpty()) {
            String fullUrl = conversationAvatar.startsWith("http") ? 
                conversationAvatar : BuildConfig.API_BASE_URL + conversationAvatar.substring(1);
            Glide.with(this)
                .load(fullUrl)
                .placeholder(R.drawable.ic_avatar_placeholder)
                .error(R.drawable.ic_avatar_placeholder)
                .into(ivAvatar);
        } else {
            ivAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
        }

        com.google.android.material.appbar.MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> Navigation.findNavController(view).popBackStack());
        toolbar.inflateMenu(R.menu.menu_chat);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_wallpaper) {
                pickWallpaper.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build());
                return true;
            }
            return false;
        });

        view.findViewById(R.id.layoutChatHeader).setOnClickListener(v -> {
            if (participantId != null) {
                Bundle args = new Bundle();
                args.putString("userId", participantId);
                Navigation.findNavController(view).navigate(R.id.action_global_userProfileFragment, args);
            }
        });

        // Handle window insets for the chat input and messages
        View inputLayout = view.findViewById(R.id.llInput);
        ViewCompat.setOnApplyWindowInsetsListener(inputLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            
            int bottomInset = Math.max(systemBars.bottom, ime.bottom);
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), bottomInset);
            
            return WindowInsetsCompat.CONSUMED;
        });

        RecyclerView rv = view.findViewById(R.id.rvMessages);
        LinearLayoutManager lm = new LinearLayoutManager(getContext());
        lm.setReverseLayout(true);
        rv.setLayoutManager(lm);

        etMessage = view.findViewById(R.id.etMessage);
        cardNotFriend = view.findViewById(R.id.cardNotFriend);
        btnSend = view.findViewById(R.id.btnSend);

        view.findViewById(R.id.btnCloseNotFriendBanner).setOnClickListener(v -> cardNotFriend.setVisibility(View.GONE));

        llReplyPreview = view.findViewById(R.id.llReplyPreview);
        tvReplyName = view.findViewById(R.id.tvReplyName);
        tvReplyMessage = view.findViewById(R.id.tvReplyMessage);
        view.findViewById(R.id.btnCancelReply).setOnClickListener(v -> viewModel.cancelReply());

        actionOverlay = view.findViewById(R.id.actionOverlay);
        actionOverlay.setOnClickListener(v -> hideActionOverlay());
        view.findViewById(R.id.btnCancelEdit).setOnClickListener(v -> cancelEditing());

        view.findViewById(R.id.btnMedia).setOnClickListener(v -> {
            pickMedia.launch(new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageAndVideo.INSTANCE)
                    .build());
        });

        view.findViewById(R.id.btnFile).setOnClickListener(v -> {
            pickFile.launch(new String[]{"*/*"});
        });

        view.findViewById(R.id.btnSticker).setOnClickListener(v -> {
            showStickerPicker();
        });

        btnSend.setOnClickListener(v -> {
            String text = etMessage.getText().toString().trim();
            if (!text.isEmpty() && conversationId != null) {
                if (editingMessage != null) {
                    viewModel.editMessage(conversationId, editingMessage.getId(), text);
                    cancelEditing();
                } else {
                    viewModel.sendMessage(conversationId, text);
                }
            }
        });

        viewModel.getSentMessage().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) {
                etMessage.setText("");
                rv.scrollToPosition(0);
            }
        });

        viewModel.getCurrentUserId().observe(getViewLifecycleOwner(), currentUserId -> {
            this.currentUserId = currentUserId;
            if (adapter == null) {
                adapter = new MessageAdapter(currentUserId);
                rv.setAdapter(adapter);

                adapter.setOnMessageLongClickListener((message, messageView) -> {
                    if (!message.isDeleted()) {
                        showActionOverlay(message, messageView);
                    }
                });

                adapter.setOnAttachmentClickListener(attachment -> {
                    handleAttachmentClick(attachment);
                });

                adapter.setOnReplyClickListener(replyTo -> {
                    scrollToMessage(replyTo.getId());
                });

                adapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
                    @Override
                    public void onItemRangeInserted(int positionStart, int itemCount) {
                        if (positionStart == 0) {
                            if (lm.findFirstVisibleItemPosition() <= 1) {
                                rv.scrollToPosition(0);
                            }
                        }
                    }
                });
            } else {
                rv.setAdapter(adapter);
            }

            viewModel.getMessages().observe(getViewLifecycleOwner(), list -> {
                adapter.submitList(list);
                if (lm.findFirstVisibleItemPosition() == -1 && list != null && !list.isEmpty()) {
                    rv.post(() -> rv.scrollToPosition(0));
                }
            });
        });

        viewModel.getReplyToMessage().observe(getViewLifecycleOwner(), this::updateReplyPreview);

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) {
                Toast.makeText(getContext(), err, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getWallpaperUrl().observe(getViewLifecycleOwner(), url -> applyWallpaper(url));

        viewModel.getConversation().observe(getViewLifecycleOwner(), this::onConversationLoaded);

        if (conversationId != null) {
            viewModel.loadMessages(conversationId);
            viewModel.loadConversation(conversationId);
        }
    }
    /**
     * Updates the quoted-message preview in the composer.
     *
     * @param message message associated with the action
     */

    private void updateReplyPreview(com.app.chatapp.conversation.domain.model.Message message) {
        if (message == null) {
            llReplyPreview.setVisibility(View.GONE);
            return;
        }

        llReplyPreview.setVisibility(View.VISIBLE);
        
        // Find sender name (this might need to be resolved via conversation participants)
        String senderName = "User";
        if (message.getSenderId().equals(currentUserId)) {
            senderName = "You";
        } else {
            com.app.chatapp.conversation.domain.model.Conversation conv = viewModel.getConversation().getValue();
            if (conv != null && conv.getParticipants() != null) {
                for (com.app.chatapp.conversation.domain.model.Conversation.Participant p : conv.getParticipants()) {
                    if (p.getUserId().equals(message.getSenderId())) {
                        senderName = p.getDisplayName() != null ? p.getDisplayName() : "User";
                        break;
                    }
                }
            }
        }
        
        tvReplyName.setText("Replying to " + senderName);
        
        String preview = message.getContent();
        String thumbnailUrl = null;
        
        if (message.getAttachments() != null && !message.getAttachments().isEmpty()) {
            com.app.chatapp.conversation.domain.model.Attachment att = message.getAttachments().get(0);
            thumbnailUrl = att.getThumbnailUrl() != null ? att.getThumbnailUrl() : att.getUrl();
            
            if (preview == null || preview.isEmpty()) {
                switch (att.getType()) {
                    case MEDIA:
                        if (att.getMediaType() != null && att.getMediaType().startsWith("video/")) {
                            preview = "🎥 Video";
                        } else {
                            preview = "🖼 Photo";
                        }
                        break;
                    case FILE:
                        preview = "📄 " + (att.getFileName() != null ? att.getFileName() : "File");
                        break;
                    case GIF:
                        preview = "🎞️ GIF";
                        break;
                    case STICKER:
                        preview = "🏷️ Sticker";
                        break;
                }
            }
        }
        
        tvReplyMessage.setText(preview);
        
        ImageView ivThumbnail = llReplyPreview.findViewById(R.id.ivReplyThumbnail);
        View playIcon = llReplyPreview.findViewById(R.id.ivReplyPlayIcon);
        
        if (thumbnailUrl != null) {
            ivThumbnail.setVisibility(View.VISIBLE);
            String fullUrl = thumbnailUrl.startsWith("http") || thumbnailUrl.startsWith("content") || thumbnailUrl.startsWith("file") ? 
                thumbnailUrl : BuildConfig.API_BASE_URL + (thumbnailUrl.startsWith("/") ? thumbnailUrl.substring(1) : thumbnailUrl);
            Glide.with(this).load(fullUrl).into(ivThumbnail);
            
            if (playIcon != null) {
                playIcon.setVisibility(View.GONE); // Static thumbnail only for video replies
            }
        } else {
            ivThumbnail.setVisibility(View.GONE);
            if (playIcon != null) {
                playIcon.setVisibility(View.GONE);
            }
        }
        
        etMessage.requestFocus();
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(etMessage, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
        }
    }
    /**
     * Loads supported reaction choices from application configuration.
     */

    private void loadReactionsConfig() {
        try {
            java.io.InputStream is = requireContext().getAssets().open("reactions.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, "UTF-8");
            org.json.JSONObject obj = new org.json.JSONObject(json);
            org.json.JSONArray array = obj.getJSONArray("defaultReactions");
            for (int i = 0; i < array.length(); i++) {
                defaultReactions.add(array.getString(i));
            }
        } catch (Exception e) {
            e.printStackTrace();
            defaultReactions = java.util.Arrays.asList("👍", "❤️", "😂", "😮", "😢", "😡");
        }
    }
    /**
     * Displays contextual actions for the selected message.
     *
     * @param message message associated with the action
     *
     * @param messageView row view that owns the selected message
     */

    private void showActionOverlay(com.app.chatapp.conversation.domain.model.Message message, View messageView) {
        if (messageView == null || !isAdded()) return;
        
        View cardView = messageView.findViewById(R.id.cardMessage);
        if (cardView == null) return;

        actionOverlay.setVisibility(View.VISIBLE);
        actionOverlay.setAlpha(0f);
        actionOverlay.animate().alpha(1f).setDuration(200).start();

        LinearLayout reactionContainer = actionOverlay.findViewById(R.id.reactionContainer);
        reactionContainer.removeAllViews();
        
        String myReaction = null;
        if (message.getReactions() != null) {
            for (com.app.chatapp.conversation.domain.model.Reaction r : message.getReactions()) {
                if (r.getUserId().equals(currentUserId)) {
                    myReaction = r.getReaction();
                    break;
                }
            }
        }

        for (String emoji : defaultReactions) {
            TextView tv = new TextView(requireContext());
            tv.setText(emoji);
            tv.setTextSize(24);
            tv.setPadding(12, 8, 12, 8);
            
            if (emoji.equals(myReaction)) {
                tv.setBackgroundResource(R.drawable.bg_emoji_item_selected);
            } else {
                tv.setBackgroundResource(R.drawable.bg_emoji_item);
            }
            
            final String finalMyReaction = myReaction;
            tv.setOnClickListener(v -> {
                if (emoji.equals(finalMyReaction)) {
                    viewModel.removeReaction(conversationId, message.getId());
                } else {
                    viewModel.addReaction(conversationId, message.getId(), emoji);
                }
                hideActionOverlay();
            });
            reactionContainer.addView(tv);
        }

        TextView plusBtn = new TextView(requireContext());
        plusBtn.setText("+");
        plusBtn.setTextSize(24);
        plusBtn.setPadding(12, 8, 12, 8);
        plusBtn.setBackgroundResource(R.drawable.bg_emoji_item);
        plusBtn.setOnClickListener(v -> {
            hideActionOverlay();
            showLiteEmojiPicker(message);
        });
        reactionContainer.addView(plusBtn);

        LinearLayout actionContainer = actionOverlay.findViewById(R.id.actionContainer);
        actionContainer.removeAllViews();
        
        addActionIcon(actionContainer, R.drawable.ic_reply, v -> {
            viewModel.setReplyToMessage(message);
            hideActionOverlay();
        });

        if (message.getContent() != null && !message.getContent().isEmpty()) {
            addActionIcon(actionContainer, R.drawable.ic_content_copy, v -> {
                copyToClipboard(message.getContent());
                hideActionOverlay();
            });
            
            if (message.getSenderId().equals(currentUserId)) {
                addActionIcon(actionContainer, R.drawable.ic_edit, v -> {
                    startEditing(message);
                    hideActionOverlay();
                });
            }
        }

        if (message.getAttachments() != null && !message.getAttachments().isEmpty()) {
            addActionIcon(actionContainer, R.drawable.ic_download, v -> {
                downloadAttachments(message);
                hideActionOverlay();
            });
        }

        addActionIcon(actionContainer, R.drawable.ic_forward, v -> {
            openForwardingScreen(message);
            hideActionOverlay();
        });

        if (message.getSenderId().equals(currentUserId)) {
            addActionIcon(actionContainer, R.drawable.ic_delete, v -> {
                showDeleteConfirmation(message);
                hideActionOverlay();
            });
        }

        final View reactionBar = actionOverlay.findViewById(R.id.reactionBar);
        final View actionBar = actionOverlay.findViewById(R.id.messageActionBar);
        
        final int[] location = new int[2];
        cardView.getLocationOnScreen(location);
        
        final int[] overlayLoc = new int[2];
        actionOverlay.getLocationOnScreen(overlayLoc);
        
        final int cardWidth = cardView.getWidth();
        final int cardHeight = cardView.getHeight();
        final float density = requireContext().getResources().getDisplayMetrics().density;
        
        reactionBar.post(() -> {
            if (!isAdded()) return;
            
            int maxActionWidth = (int) (actionOverlay.getWidth() * 0.8f);
            if (actionBar.getWidth() > maxActionWidth) {
                View scrollChild = actionBar.findViewById(R.id.actionContainer).getParent() instanceof View ? 
                        (View) actionBar.findViewById(R.id.actionContainer).getParent() : null;
                if (scrollChild != null) {
                    ViewGroup.LayoutParams lp = scrollChild.getLayoutParams();
                    lp.width = maxActionWidth;
                    scrollChild.setLayoutParams(lp);
                    actionBar.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
                }
            }

            int spacing = (int)(8 * density);
            int topLimit = (int)(16 * density);
            int bottomLimit = actionOverlay.getHeight() - (int)(16 * density);

            // Target layout (top to bottom): Action Bar, Reaction Bar, Message
            int ry = location[1] - overlayLoc[1] - reactionBar.getHeight() - spacing;
            int ay = ry - actionBar.getHeight() - spacing;

            if (ay < topLimit) {
                // If no space above, move BOTH below the message
                // Layout (top to bottom): Message, Action Bar, Reaction Bar
                ay = location[1] - overlayLoc[1] + cardHeight + spacing;
                ry = ay + actionBar.getHeight() + spacing;
            }
            
            if (ry + reactionBar.getHeight() > bottomLimit) {
                 // Push back up if it goes out of bottom
                 ry = bottomLimit - reactionBar.getHeight();
                 ay = ry - actionBar.getHeight() - spacing;
            }
            
            if (ay < topLimit) ay = topLimit;
            if (ry + reactionBar.getHeight() > bottomLimit) ry = bottomLimit - reactionBar.getHeight();

            int rx = location[0] - overlayLoc[0] + (cardWidth / 2) - (reactionBar.getWidth() / 2);
            int ax = location[0] - overlayLoc[0] + (cardWidth / 2) - (actionBar.getWidth() / 2);
            
            int margin = (int) (16 * density);
            rx = Math.max(margin, Math.min(rx, actionOverlay.getWidth() - reactionBar.getWidth() - margin));
            ax = Math.max(margin, Math.min(ax, actionOverlay.getWidth() - actionBar.getWidth() - margin));
            
            reactionBar.setTranslationY(ry);
            reactionBar.setTranslationX(rx);
            
            actionBar.setTranslationY(ay);
            actionBar.setTranslationX(ax);
            
            actionBar.setAlpha(0f);
            actionBar.animate().alpha(1f).setDuration(200).start();
        });
    }
    /**
     * Adds an action icon to the contextual message toolbar.
     *
     * @param container optional parent view container
     *
     * @param iconRes drawable resource for the action icon
     *
     * @param listener callback invoked when the action is selected
     */

    private void addActionIcon(LinearLayout container, int iconRes, View.OnClickListener listener) {
        ImageView iv = new ImageView(requireContext());
        iv.setImageResource(iconRes);
        iv.setPadding(24, 24, 24, 24);
        iv.setBackgroundResource(R.drawable.bg_emoji_item);
        iv.setImageTintList(android.content.res.ColorStateList.valueOf(
            com.google.android.material.color.MaterialColors.getColor(iv, com.google.android.material.R.attr.colorOnSurface)
        ));
        iv.setOnClickListener(listener);
        container.addView(iv);
    }
    /**
     * Dismisses the contextual message action toolbar.
     */

    private void hideActionOverlay() {
        actionOverlay.animate().alpha(0f).setDuration(200).withEndAction(() -> actionOverlay.setVisibility(View.GONE)).start();
    }
    /**
     * Routes an attachment click to the appropriate viewer or downloader.
     *
     * @param attachment attachment selected by the user
     */

    private void handleAttachmentClick(com.app.chatapp.conversation.domain.model.Attachment attachment) {
        String url = attachment.getUrl();
        if (url == null) return;

        String fullUrl = url;
        if (!url.startsWith("http") && !url.startsWith("content") && !url.startsWith("file") && !url.startsWith("/")) {
            fullUrl = BuildConfig.API_BASE_URL + (url.startsWith("/") ? url.substring(1) : url);
        } else if (url.startsWith("/") && !new java.io.File(url).exists()) {
            fullUrl = BuildConfig.API_BASE_URL + (url.startsWith("/") ? url.substring(1) : url);
        }

        String mimeType = attachment.getMediaType();
        if (mimeType != null && mimeType.startsWith("image/")) {
            showFullScreenImage(fullUrl);
        } else if (mimeType != null && (mimeType.startsWith("video/") || mimeType.startsWith("audio/"))) {
            if (fullUrl.startsWith("http")) {
                downloadAndOpen(attachment, fullUrl);
            } else {
                openUrl(fullUrl);
            }
        } else {
            openUrl(fullUrl);
        }
    }
    /**
     * Downloads an attachment and opens it with the appropriate viewer.
     *
     * @param a attachment to download or display
     *
     * @param url resource URL to open
     */

    private void downloadAndOpen(com.app.chatapp.conversation.domain.model.Attachment a, String url) {
        java.io.File cacheDir = new java.io.File(requireContext().getCacheDir(), "attachments");
        if (!cacheDir.exists()) cacheDir.mkdirs();
        
        java.io.File cacheFile = new java.io.File(cacheDir, a.getId() + "_" + a.getFileName());
        if (cacheFile.exists()) {
            openUrl(cacheFile.getAbsolutePath());
            return;
        }

        Toast.makeText(getContext(), "Opening " + a.getFileName() + "...", Toast.LENGTH_SHORT).show();

        ChatApplication app = (ChatApplication) requireActivity().getApplication();
        okhttp3.OkHttpClient client = app.getAppComponent().okHttpClient();

        okhttp3.Request request = new okhttp3.Request.Builder().url(url).build();
        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(@NonNull okhttp3.Call call, @NonNull java.io.IOException e) {
                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> 
                        Toast.makeText(getContext(), "Failed to load attachment", Toast.LENGTH_SHORT).show());
                }
            }

            @Override
            public void onResponse(@NonNull okhttp3.Call call, @NonNull okhttp3.Response response) throws java.io.IOException {
                if (!response.isSuccessful() || response.body() == null) {
                    if (isAdded()) {
                        requireActivity().runOnUiThread(() -> 
                            Toast.makeText(getContext(), "Error: " + response.code(), Toast.LENGTH_SHORT).show());
                    }
                    return;
                }

                try (java.io.InputStream is = response.body().byteStream();
                     java.io.FileOutputStream os = new java.io.FileOutputStream(cacheFile)) {
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = is.read(buffer)) != -1) {
                        os.write(buffer, 0, read);
                    }
                    os.flush();
                }

                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> openUrl(cacheFile.getAbsolutePath()));
                }
            }
        });
    }
    /**
     * Displays an image in the full-screen image viewer.
     *
     * @param url resource URL to open
     */

    private void showFullScreenImage(String url) {
        android.app.Dialog dialog = new android.app.Dialog(requireContext(), android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_full_screen_image);
        
        ImageView photoView = dialog.findViewById(R.id.imgFull);
        Glide.with(this).load(url).into(photoView);
        
        photoView.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
    /**
     * Opens a resource URL using the platform intent handler.
     *
     * @param url resource URL to open
     */

    private void openUrl(String url) {
        try {
            android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW);
            Uri uri;
            String mimeType = null;
            
            if (url.startsWith("content://")) {
                uri = Uri.parse(url);
                mimeType = getContext().getContentResolver().getType(uri);
            } else if (url.startsWith("file://") || url.startsWith("/")) {
                java.io.File file = new java.io.File(url.startsWith("file://") ? url.substring(7) : url);
                uri = androidx.core.content.FileProvider.getUriForFile(requireContext(), 
                        requireContext().getPackageName() + ".fileprovider", file);
                mimeType = com.app.chatapp.core.utils.FileUtils.getMimeType(file);
            } else {
                uri = Uri.parse(url);
            }
            
            if (mimeType == null) {
                if (url.toLowerCase().contains(".mp4")) mimeType = "video/mp4";
                else if (url.toLowerCase().contains(".mp3")) mimeType = "audio/mpeg";
                else if (url.toLowerCase().contains(".wav")) mimeType = "audio/wav";
            }
            
            if (mimeType != null) {
                intent.setDataAndType(uri, mimeType);
            } else {
                intent.setData(uri);
            }
            
            intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception e) {
            try {
                android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
            } catch (Exception e2) {
                Toast.makeText(getContext(), "No app found to open this file", Toast.LENGTH_SHORT).show();
            }
        }
    }
    /**
     * Downloads attachments associated with a message.
     *
     * @param message message associated with the action
     */

    private void downloadAttachments(com.app.chatapp.conversation.domain.model.Message message) {
        if (message.getAttachments() != null) {
            String accessToken = ((ChatApplication) requireActivity().getApplication()).getAppComponent().authPreferences().getAccessToken();

            for (com.app.chatapp.conversation.domain.model.Attachment a : message.getAttachments()) {
                String url = a.getUrl();
                if (url == null || url.isEmpty()) continue;

                String fullUrl = url;
                if (!url.startsWith("http") && !url.startsWith("content") && !url.startsWith("file") && !url.startsWith("/")) {
                    fullUrl = BuildConfig.API_BASE_URL + (url.startsWith("/") ? url.substring(1) : url);
                } else if (url.startsWith("/") && !new java.io.File(url).exists()) {
                    fullUrl = BuildConfig.API_BASE_URL + (url.startsWith("/") ? url.substring(1) : url);
                }
                
                String fileName = a.getFileName();
                if (fileName == null || fileName.trim().isEmpty()) {
                    String extension = "";
                    if (a.getMediaType() != null && !a.getMediaType().isEmpty()) {
                        extension = android.webkit.MimeTypeMap.getSingleton().getExtensionFromMimeType(a.getMediaType());
                    }
                    
                    if (extension == null || extension.isEmpty()) {
                        if (a.getType() == com.app.chatapp.conversation.domain.model.Attachment.Type.GIF) {
                            extension = "gif";
                        } else if (a.getType() == com.app.chatapp.conversation.domain.model.Attachment.Type.STICKER) {
                            extension = "webp";
                        } else if (fullUrl.contains(".mp4")) {
                            extension = "mp4";
                        } else {
                            extension = "bin";
                        }
                    }
                    fileName = "attachment_" + a.getId().substring(0, Math.min(a.getId().length(), 8)) + "." + extension;
                }
                
                try {
                    android.app.DownloadManager.Request request = new android.app.DownloadManager.Request(Uri.parse(fullUrl));
                    request.setTitle(fileName);
                    
                    if (fullUrl.startsWith(BuildConfig.API_BASE_URL) && accessToken != null && !accessToken.isEmpty()) {
                        request.addRequestHeader("Authorization", "Bearer " + accessToken);
                    }
                    
                    request.setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                    request.setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS, fileName);
                    
                    android.app.DownloadManager manager = (android.app.DownloadManager) requireContext().getSystemService(android.content.Context.DOWNLOAD_SERVICE);
                    if (manager != null) {
                        manager.enqueue(request);
                        Toast.makeText(getContext(), "Downloading " + fileName, Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(getContext(), "Failed to start download: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        }
    }
    /**
     * Enters edit mode for the selected message.
     *
     * @param message message associated with the action
     */

    private void startEditing(com.app.chatapp.conversation.domain.model.Message message) {
        editingMessage = message;
        getView().findViewById(R.id.llEditing).setVisibility(View.VISIBLE);
        etMessage.setText(message.getContent());
        etMessage.requestFocus();
        etMessage.setSelection(etMessage.getText().length());
        btnSend.setImageResource(R.drawable.ic_check);
        
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(etMessage, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
        }
    }
    /**
     * Leaves message edit mode without saving changes.
     */

    private void cancelEditing() {
        editingMessage = null;
        getView().findViewById(R.id.llEditing).setVisibility(View.GONE);
        etMessage.setText("");
        btnSend.setImageResource(R.drawable.ic_send);
    }
    /**
     * Requests confirmation before deleting a message.
     *
     * @param message message associated with the action
     */

    private void showDeleteConfirmation(com.app.chatapp.conversation.domain.model.Message message) {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.chat_delete_message)
                .setMessage(R.string.chat_delete_confirmation)
                .setPositiveButton(R.string.chat_action_delete, (dialog, which) -> 
                    viewModel.deleteMessage(conversationId, message.getId()))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
    /**
     * Copies text to the Android clipboard.
     *
     * @param text text to copy to the clipboard
     */

    private void copyToClipboard(String text) {
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager) requireContext().getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        android.content.ClipData clip = android.content.ClipData.newPlainText("message", text);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(getContext(), "Copied to clipboard", Toast.LENGTH_SHORT).show();
    }
    /**
     * Restarts realtime updates while the screen is visible.
     */

    @Override
    public void onResume() {
        super.onResume();
        if (conversationId != null) {
            viewModel.startRealtime(conversationId);
        }
    }
    /**
     * Stops realtime updates while the screen is not visible.
     */

    @Override
    public void onPause() {
        super.onPause();
        viewModel.stopRealtime();
    }
    /**
     * Uploads a selected image as the conversation wallpaper.
     *
     * @param uri content URI selected by the user
     */

    private void uploadWallpaper(Uri uri) {
        applyWallpaper(uri.toString());
        if (conversationId != null && getContext() != null) {
            java.io.File file = com.app.chatapp.core.utils.FileUtils.getFileFromUri(getContext(), uri);
            if (file != null) {
                viewModel.uploadWallpaper(conversationId, file);
            } else {
                Toast.makeText(getContext(), "Error preparing image", Toast.LENGTH_SHORT).show();
            }
        }
    }
    /**
     * Applies the supplied wallpaper URL to the conversation screen.
     *
     * @param url resource URL to open
     */

    private void applyWallpaper(String url) {
        View root = getView();
        if (root != null && url != null && !url.isEmpty()) {
            ImageView ivBackground = root.findViewById(R.id.ivChatBackground);
            if (ivBackground != null) {
                ivBackground.setVisibility(View.VISIBLE);
                String fullUrl;
                if (url.startsWith("http") || url.startsWith("content") || url.startsWith("file")) {
                    fullUrl = url;
                } else {
                    fullUrl = BuildConfig.API_BASE_URL + (url.startsWith("/") ? url.substring(1) : url);
                }
                Glide.with(this).load(fullUrl).into(ivBackground);
            }
        } else if (root != null) {
            ImageView ivBackground = root.findViewById(R.id.ivChatBackground);
            if (ivBackground != null) {
                ivBackground.setVisibility(View.GONE);
            }
        }
    }
    /**
     * Opens the sticker selection interface.
     */

    private void showStickerPicker() {
        StickerPickerFragment picker = new StickerPickerFragment();
        picker.setOnStickerSelectedListener((url, type) -> {
            com.app.chatapp.conversation.domain.model.Attachment.Type aType = 
                "GIF".equals(type) ? com.app.chatapp.conversation.domain.model.Attachment.Type.GIF : com.app.chatapp.conversation.domain.model.Attachment.Type.STICKER;
            
            com.app.chatapp.conversation.domain.model.Attachment attachment = new com.app.chatapp.conversation.domain.model.Attachment(
                    java.util.UUID.randomUUID().toString(),
                    aType,
                    "GIF".equals(type) ? "image/gif" : "image/webp",
                    url,
                    url,
                    "",
                    0
            );
            viewModel.sendMessage(conversationId, "", java.util.Collections.singletonList(attachment));
        });
        picker.show(getChildFragmentManager(), "sticker_picker");
    }
    /**
     * Uploads a selected attachment and sends it with the current draft.
     *
     * @param uri content URI selected by the user
     *
     * @param type attachment category
     */

    private void uploadAttachment(Uri uri, com.app.chatapp.conversation.domain.model.Attachment.Type type) {
        if (conversationId != null && getContext() != null) {
            String originalFileName = com.app.chatapp.core.utils.FileUtils.getFileName(getContext(), uri);
            java.io.File file = com.app.chatapp.core.utils.FileUtils.getFileFromUri(getContext(), uri);
            if (file != null) {
                if (file.length() > 50 * 1024 * 1024) {
                    Toast.makeText(getContext(), "File too large (max 50MB)", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (type == com.app.chatapp.conversation.domain.model.Attachment.Type.MEDIA) {
                    String mimeType = getContext().getContentResolver().getType(uri);
                    if (mimeType != null && mimeType.startsWith("image/") && !mimeType.contains("gif")) {
                        file = compressImage(file);
                    }
                }

                viewModel.uploadAttachment(conversationId, file, originalFileName, type);
            }
        }
    }
    /**
     * Compresses an image file before upload when appropriate.
     *
     * @param file local file to process
     *
     * @return resulting view, value, or state
     */

    private java.io.File compressImage(java.io.File file) {
        try {
            android.graphics.Bitmap bitmap = android.graphics.BitmapFactory.decodeFile(file.getAbsolutePath());
            java.io.File compressedFile = new java.io.File(requireContext().getCacheDir(), "compressed_" + file.getName());
            java.io.FileOutputStream fos = new java.io.FileOutputStream(compressedFile);
            
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 80, fos);
            fos.flush();
            fos.close();
            return compressedFile;
        } catch (Exception e) {
            e.printStackTrace();
            return file;
        }
    }
    /**
     * Applies participant and conversation metadata to the screen.
     *
     * @param conversation conversation whose metadata is being displayed
     */

    private void onConversationLoaded(com.app.chatapp.conversation.domain.model.Conversation conversation) {
        if (conversation == null || !isAdded()) return;

        TextView tvTitle = getView().findViewById(R.id.tvChatName);
        if (tvTitle != null) {
            tvTitle.setText(conversation.getTitle() != null ? conversation.getTitle() : "Chat");
        }

        if (adapter != null && conversation.getParticipants() != null) {
            java.util.Map<String, String> names = new java.util.HashMap<>();
            for (com.app.chatapp.conversation.domain.model.Conversation.Participant p : conversation.getParticipants()) {
                names.put(p.getUserId(), p.getDisplayName());
            }
            adapter.setUserNames(names);
        }

        ImageView ivAvatar = getView().findViewById(R.id.imgChatAvatar);
        if (ivAvatar != null) {
            if (conversation.getAvatarUrl() != null && !conversation.getAvatarUrl().isEmpty()) {
                String fullUrl = conversation.getAvatarUrl().startsWith("http") ? 
                    conversation.getAvatarUrl() : BuildConfig.API_BASE_URL + conversation.getAvatarUrl().substring(1);
                Glide.with(this)
                    .load(fullUrl)
                    .placeholder(R.drawable.ic_avatar_placeholder)
                    .error(R.drawable.ic_avatar_placeholder)
                    .into(ivAvatar);
            } else {
                ivAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
            }
        }

        boolean isUnavailable = false;
        boolean isNotFriend = false;
        String unavailableReason = "This user is currently unavailable";

        if ("DIRECT".equals(conversation.getType())) {
            com.app.chatapp.ChatApplication app = (com.app.chatapp.ChatApplication) requireActivity().getApplication();
            String myId = app.getAppComponent().authRepository().getCurrentUserId();

            if (conversation.getParticipants() != null) {
                for (com.app.chatapp.conversation.domain.model.Conversation.Participant p : conversation.getParticipants()) {
                    if (!p.getUserId().equals(myId)) {
                        participantId = p.getUserId();
                        if (p.getStatus() != null && !"ACTIVE".equals(p.getStatus()) && !"DELETION_SCHEDULED".equals(p.getStatus())) {
                            isUnavailable = true;
                            if ("DELETED".equals(p.getStatus())) {
                                unavailableReason = "This account has been deleted";
                            } else {
                                unavailableReason = "This user is currently unavailable";
                            }
                        }
                        if (!p.isFriend()) {
                            isNotFriend = true;
                        }
                        break;
                    }
                }
            }
        }

        View root = getView();
        if (root != null) {
            View cardU = root.findViewById(R.id.cardUnavailable);
            View cardNF = root.findViewById(R.id.cardNotFriend);
            View input = root.findViewById(R.id.llInput);
            TextView tvU = root.findViewById(R.id.tvUnavailableMessage);

            if (cardU != null) cardU.setVisibility(isUnavailable ? View.VISIBLE : View.GONE);
            if (cardNF != null) cardNF.setVisibility((!isUnavailable && isNotFriend) ? View.VISIBLE : View.GONE);
            if (input != null) input.setVisibility(isUnavailable ? View.GONE : View.VISIBLE);
            if (tvU != null) tvU.setText(unavailableReason);
        }
    }
    /**
     * Displays the lightweight reaction picker for a message.
     *
     * @param message message associated with the action
     */

    private void showLiteEmojiPicker(com.app.chatapp.conversation.domain.model.Message message) {
        final String[] extraEmojis = {"👏", "🙌", "🔥", "✨", "💯", "✅", "❌", "❓", "👀", "🎉"};
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle("Select Reaction")
                .setItems(extraEmojis, (dialog, which) -> {
                    if (which >= 0 && which < extraEmojis.length) {
                        viewModel.addReaction(conversationId, message.getId(), extraEmojis[which]);
                    }
                })
                .show();
    }
    /**
     * Scrolls the message list to the requested message.
     *
     * @param messageId message identifier to locate
     */

    private void scrollToMessage(String messageId) {
        if (adapter == null) return;
        List<Message> currentList = adapter.getCurrentList();
        int position = -1;
        for (int i = 0; i < currentList.size(); i++) {
            if (currentList.get(i).getId().equals(messageId)) {
                position = i;
                break;
            }
        }

        if (position != -1) {
            RecyclerView rv = getView().findViewById(R.id.rvMessages);
            final int targetPos = position;
            
            rv.smoothScrollToPosition(targetPos);
            rv.postDelayed(() -> {
                RecyclerView.ViewHolder vh = rv.findViewHolderForAdapterPosition(targetPos);
                if (vh != null) {
                    View viewToHighlight = vh.itemView.findViewById(R.id.cardMessage);
                    if (viewToHighlight != null) {
                        int originalColor = com.google.android.material.color.MaterialColors.getColor(viewToHighlight, 
                                vh.getItemViewType() == 1 ? com.google.android.material.R.attr.colorOnSurface : com.google.android.material.R.attr.colorSecondaryContainer);
                        int highlightColor = com.google.android.material.color.MaterialColors.getColor(viewToHighlight, com.google.android.material.R.attr.colorPrimaryContainer);
                        
                        android.animation.ValueAnimator animator = android.animation.ValueAnimator.ofArgb(originalColor, highlightColor, originalColor);
                        animator.setDuration(1000);
                        animator.addUpdateListener(animation -> viewToHighlight.setBackgroundTintList(android.content.res.ColorStateList.valueOf((int) animation.getAnimatedValue())));
                        animator.start();
                    }
                }
            }, 300);
        }
    }
    /**
     * Navigates to the forwarding flow for the selected message.
     *
     * @param message message associated with the action
     */

    private void openForwardingScreen(com.app.chatapp.conversation.domain.model.Message message) {
        Bundle args = new Bundle();
        args.putString("messageId", message.getId());
        args.putString("content", message.getContent());
        args.putString("sourceConversationId", conversationId);
        if (message.getAttachments() != null && !message.getAttachments().isEmpty()) {
            args.putSerializable("attachments", new java.util.ArrayList<>(message.getAttachments()));
        }
        Navigation.findNavController(getView()).navigate(R.id.forwardFragment, args);
    }
}
