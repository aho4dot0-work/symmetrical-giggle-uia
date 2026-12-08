package com.app.chatapp.conversation.presentation.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.app.chatapp.R;
import com.app.chatapp.conversation.domain.model.Message;
import com.app.chatapp.conversation.domain.model.Attachment;
import android.content.res.ColorStateList;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.MaterialColors;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.ArrayList;

/**
 * Coordinates the message adapter presentation workflow.
 */
public class MessageAdapter extends ListAdapter<Message, MessageAdapter.ViewHolder> {
    /**
     * VIEW_TYPE_SENT view state or UI dependency.
     */
    private static final int VIEW_TYPE_SENT = 1;
    /**
     * VIEW_TYPE_RECEIVED view state or UI dependency.
     */
    private static final int VIEW_TYPE_RECEIVED = 2;
    /**
     * Identifier of the current account.
     */
    private final String currentUserId;
    /**
     * Formatter for message timestamps.
     */
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
    /**
     * Callback for long-press message actions.
     */
    private OnMessageLongClickListener longClickListener;

    /**
     * Callback contract for conversation list or message interaction events.
     */
    public interface OnMessageLongClickListener {
        void onMessageLongClick(Message message, View view);
    }

    /**
     * Callback for attachment selection.
     */
    private OnAttachmentClickListener attachmentClickListener;

    /**
     * Callback contract for conversation list or message interaction events.
     */
    public interface OnAttachmentClickListener {
        void onAttachmentClick(com.app.chatapp.conversation.domain.model.Attachment attachment);
    }

    /**
     * Callback contract for conversation list or message interaction events.
     */
    public interface OnReplyClickListener {
        void onReplyClick(Message message);
    }

    /**
     * Callback for quoted-message navigation.
     */
    private OnReplyClickListener replyClickListener;
    /**
     * Display-name lookup used by quoted-message rows.
     */
    private java.util.Map<String, String> userNames = new java.util.HashMap<>();
    /**
     * Updates display names used when rendering quoted messages.
     *
     * @param userNames lookup of participant display names
     */

    public void setUserNames(java.util.Map<String, String> userNames) {
        this.userNames = userNames;
        notifyDataSetChanged();
    }
    /**
     * Registers the listener for quoted-message navigation.
     *
     * @param listener callback invoked when the action is selected
     */

    public void setOnReplyClickListener(OnReplyClickListener listener) {
        this.replyClickListener = listener;
    }
    /**
     * Registers the listener for attachment actions.
     *
     * @param listener callback invoked when the action is selected
     */

    public void setOnAttachmentClickListener(OnAttachmentClickListener listener) {
        this.attachmentClickListener = listener;
    }
    /**
     * Handles the MessageAdapter presentation operation.
     *
     * @param currentUserId identifier of the current account
     */

    protected MessageAdapter(String currentUserId) {
        super(new DiffUtil.ItemCallback<Message>() {
            @Override
            public boolean areItemsTheSame(@NonNull Message oldItem, @NonNull Message newItem) {
                return oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Message oldItem, @NonNull Message newItem) {
                boolean attachmentsSame = (oldItem.getAttachments() == null && newItem.getAttachments() == null) ||
                        (oldItem.getAttachments() != null && newItem.getAttachments() != null && oldItem.getAttachments().size() == newItem.getAttachments().size());
                
                boolean reactionsSame = (oldItem.getReactions() == null && newItem.getReactions() == null);
                if (oldItem.getReactions() != null && newItem.getReactions() != null) {
                    if (oldItem.getReactions().size() == newItem.getReactions().size()) {
                        reactionsSame = true;
                        for (int i = 0; i < oldItem.getReactions().size(); i++) {
                            if (!oldItem.getReactions().get(i).getReaction().equals(newItem.getReactions().get(i).getReaction())) {
                                reactionsSame = false;
                                break;
                            }
                        }
                    }
                }

                boolean replySame = (oldItem.getReplyToId() == null && newItem.getReplyToId() == null) ||
                        (oldItem.getReplyToId() != null && oldItem.getReplyToId().equals(newItem.getReplyToId()));
                
                // Also check if reply content changed or replyTo object itself
                if (replySame && oldItem.getReplyTo() != null && newItem.getReplyTo() != null) {
                    replySame = oldItem.getReplyTo().getContent().equals(newItem.getReplyTo().getContent());
                }

                return oldItem.getContent().equals(newItem.getContent()) &&
                        oldItem.getStatus().equals(newItem.getStatus()) &&
                        oldItem.isEdited() == newItem.isEdited() &&
                        oldItem.isDeleted() == newItem.isDeleted() &&
                        oldItem.isUploading() == newItem.isUploading() &&
                        oldItem.getUploadProgress() == newItem.getUploadProgress() &&
                        attachmentsSame &&
                        reactionsSame &&
                        replySame;
            }
        });
        this.currentUserId = currentUserId;
    }
    /**
     * Registers the listener for long-press message actions.
     *
     * @param listener callback invoked when the action is selected
     */

    public void setOnMessageLongClickListener(OnMessageLongClickListener listener) {
        this.longClickListener = listener;
    }
    /**
     * Returns the row layout type for the requested adapter position.
     *
     * @param position adapter position to bind
     *
     * @return resulting view, value, or state
     */

    @Override
    public int getItemViewType(int position) {
        if (getItem(position).getSenderId().equals(currentUserId)) {
            return VIEW_TYPE_SENT;
        } else {
            return VIEW_TYPE_RECEIVED;
        }
    }
    /**
     * Creates a RecyclerView row view holder.
     *
     * @param parent RecyclerView parent container
     *
     * @param viewType row type requested by RecyclerView
     *
     * @return resulting view, value, or state
     */

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = viewType == VIEW_TYPE_SENT ? R.layout.item_message_sent : R.layout.item_message_received;
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(layout, parent, false));
    }
    /**
     * Binds data to the RecyclerView row view holder.
     *
     * @param holder row view holder to bind
     *
     * @param position adapter position to bind
     */

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Message message = getItem(position);
        holder.bind(message, timeFormat, currentUserId, userNames, attachmentClickListener, longClickListener, replyClickListener);
        
        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onMessageLongClick(message, holder.itemView);
                return true;
            }
            return false;
        });
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        /**
         * tvContent view state or UI dependency.
         */
        private final TextView tvContent;
        /**
         * tvTime view state or UI dependency.
         */
        private final TextView tvTime;
        /**
         * imgStatus view state or UI dependency.
         */
        private final ImageView imgStatus;
        /**
         * tvEdited view state or UI dependency.
         */
        private final TextView tvEdited;
        /**
         * attachmentContainer view state or UI dependency.
         */
        private final ViewGroup attachmentContainer;
        /**
         * uploadProgress view state or UI dependency.
         */
        private final com.google.android.material.progressindicator.CircularProgressIndicator uploadProgress;
        /**
         * imgError view state or UI dependency.
         */
        private final ImageView imgError;
        /**
         * reactionBadgeContainer view state or UI dependency.
         */
        private final View reactionBadgeContainer;
        /**
         * Quoted-message preview container.
         */
        private final View llReplyPreview;
        /**
         * Display name in the quoted-message preview.
         */
        private final TextView tvReplyName;
        /**
         * Message text in the quoted-message preview.
         */
        private final TextView tvReplyMessage;
        /**
         * ivReplyIcon view state or UI dependency.
         */
        private final ImageView ivReplyIcon;
        /**
         * ivReplyThumbnail view state or UI dependency.
         */
        private final ImageView ivReplyThumbnail;
        /**
         * replyMediaContainer view state or UI dependency.
         */
        private final View replyMediaContainer;
        /**
         * ivReplyPlayIcon view state or UI dependency.
         */
        private final View ivReplyPlayIcon;
        /**
         * replyTextContainer view state or UI dependency.
         */
        private final View replyTextContainer;
        /**
         * Handles the ViewHolder presentation operation.
         *
         * @param itemView operation argument
         */

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvContent = itemView.findViewById(R.id.tvContent);
            tvTime = itemView.findViewById(R.id.tvTime);
            imgStatus = itemView.findViewById(R.id.imgStatus);
            tvEdited = itemView.findViewById(R.id.tvEdited);
            attachmentContainer = itemView.findViewById(R.id.attachmentContainer);
            uploadProgress = itemView.findViewById(R.id.uploadProgress);
            imgError = itemView.findViewById(R.id.imgError);
            reactionBadgeContainer = itemView.findViewById(R.id.reactionBadgeContainer);
            llReplyPreview = itemView.findViewById(R.id.llReplyPreview);
            tvReplyName = itemView.findViewById(R.id.tvReplyName);
            tvReplyMessage = itemView.findViewById(R.id.tvReplyMessage);
            ivReplyIcon = itemView.findViewById(R.id.ivReplyIcon);
            ivReplyThumbnail = itemView.findViewById(R.id.ivReplyThumbnail);
            replyMediaContainer = itemView.findViewById(R.id.replyMediaContainer);
            ivReplyPlayIcon = itemView.findViewById(R.id.ivReplyPlayIcon);
            replyTextContainer = itemView.findViewById(R.id.replyTextContainer);
        }
        /**
         * Binds message or destination data and listeners to the row views.
         *
         * @param message message associated with the action
         *
         * @param timeFormat formatter used for message times
         *
         * @param currentUserId identifier of the current account
         *
         * @param userNames lookup of participant display names
         *
         * @param attachmentClickListener callback for attachment actions
         *
         * @param longClickListener callback for long-press actions
         *
         * @param replyClickListener callback for quoted-message navigation
         */

        public void bind(Message message, SimpleDateFormat timeFormat, String currentUserId, java.util.Map<String, String> userNames, OnAttachmentClickListener attachmentClickListener, OnMessageLongClickListener longClickListener, OnReplyClickListener replyClickListener) {
            if (message.isDeleted()) {
                tvContent.setText(R.string.chat_message_deleted);
                tvContent.setTypeface(null, android.graphics.Typeface.ITALIC);
                tvContent.setAlpha(0.6f);
                tvContent.setVisibility(View.VISIBLE);
            } else {
                tvContent.setText(message.getContent());
                tvContent.setTypeface(null, android.graphics.Typeface.NORMAL);
                tvContent.setAlpha(1.0f);
                
                if (message.getContent().isEmpty() && message.getAttachments() != null && !message.getAttachments().isEmpty()) {
                    tvContent.setVisibility(View.GONE);
                } else {
                    tvContent.setVisibility(View.VISIBLE);
                }
            }
            
            tvTime.setText(timeFormat.format(new Date(message.getCreatedAt())));

            bindReply(message, currentUserId, userNames, replyClickListener);
            bindAttachments(message, currentUserId, attachmentClickListener, longClickListener);
            bindReactions(message, currentUserId);

            if (tvEdited != null) {
                tvEdited.setVisibility(message.isEdited() && !message.isDeleted() ? View.VISIBLE : View.GONE);
            }

            if (imgStatus != null) {
                if (message.isDeleted() || message.isUploading() || message.getUploadError() != null) {
                    imgStatus.setVisibility(View.GONE);
                } else {
                    imgStatus.setVisibility(View.VISIBLE);
                    
                    int grayColor = com.google.android.material.color.MaterialColors.getColor(itemView, com.google.android.material.R.attr.colorOnSurfaceVariant);
                    int activeColor = com.google.android.material.color.MaterialColors.getColor(itemView, com.google.android.material.R.attr.colorOnSurface);

                    switch (message.getStatus()) {
                        case "SENT":
                            imgStatus.setImageResource(R.drawable.ic_single_tick);
                            imgStatus.setColorFilter(grayColor);
                            break;
                        case "DELIVERED":
                            imgStatus.setImageResource(R.drawable.ic_double_tick);
                            imgStatus.setColorFilter(grayColor);
                            break;
                        case "READ":
                            imgStatus.setImageResource(R.drawable.ic_double_tick);
                            imgStatus.setColorFilter(activeColor);
                            break;
                        default:
                            imgStatus.setVisibility(View.GONE);
                    }
                }
            }

            if (uploadProgress != null) {
                if (message.isUploading()) {
                    uploadProgress.setVisibility(View.VISIBLE);
                    uploadProgress.setProgress(message.getUploadProgress());
                } else {
                    uploadProgress.setVisibility(View.GONE);
                }
            }

            if (imgError != null) {
                imgError.setVisibility(message.getUploadError() != null ? View.VISIBLE : View.GONE);
            }
        }
        /**
         * Binds the quoted-message preview.
         *
         * @param message message associated with the action
         *
         * @param currentUserId identifier of the current account
         *
         * @param userNames lookup of participant display names
         *
         * @param replyClickListener callback for quoted-message navigation
         */

        private void bindReply(Message message, String currentUserId, java.util.Map<String, String> userNames, OnReplyClickListener replyClickListener) {
            if (llReplyPreview == null) return;
            
            Message replyTo = message.getReplyTo();
            if (message.getReplyToId() == null || message.isDeleted()) {
                llReplyPreview.setVisibility(View.GONE);
                return;
            }

            llReplyPreview.setVisibility(View.VISIBLE);
            
            if (replyTo == null) {
                tvReplyName.setText("---");
                tvReplyMessage.setText("Original message unavailable");
                if (ivReplyIcon != null) ivReplyIcon.setVisibility(View.GONE);
                llReplyPreview.setOnClickListener(null);
                return;
            }

            llReplyPreview.setOnClickListener(v -> {
                if (replyClickListener != null) {
                    replyClickListener.onReplyClick(replyTo);
                }
            });
            
            String senderName = replyTo.getSenderId().equals(currentUserId) ? "You" : userNames.getOrDefault(replyTo.getSenderId(), "User");
            tvReplyName.setText("Replying to " + senderName);
            
            String preview = replyTo.getContent();
            int iconRes = 0;
            String thumbnailUrl = null;

            if (replyTo.isDeleted()) {
                preview = itemView.getContext().getString(R.string.chat_message_deleted);
                tvReplyMessage.setTypeface(null, android.graphics.Typeface.ITALIC);
            } else {
                tvReplyMessage.setTypeface(null, android.graphics.Typeface.NORMAL);
                if (replyTo.getAttachments() != null && !replyTo.getAttachments().isEmpty()) {
                    com.app.chatapp.conversation.domain.model.Attachment a = replyTo.getAttachments().get(0);
                    com.app.chatapp.conversation.domain.model.Attachment.Type type = a.getType();
                    String mimeType = a.getMediaType() != null ? a.getMediaType() : "";
                    thumbnailUrl = a.getThumbnailUrl() != null ? a.getThumbnailUrl() : a.getUrl();

                    if (type == com.app.chatapp.conversation.domain.model.Attachment.Type.GIF) {
                        iconRes = R.drawable.ic_gif_box;
                        if (preview == null || preview.isEmpty()) preview = "🎞️ GIF";
                    } else if (type == com.app.chatapp.conversation.domain.model.Attachment.Type.STICKER) {
                        iconRes = R.drawable.ic_sticker;
                        if (preview == null || preview.isEmpty()) preview = "🏷️ Sticker";
                    } else if (mimeType.startsWith("image/")) {
                        iconRes = R.drawable.ic_image;
                        if (preview == null || preview.isEmpty()) preview = "🖼 Photo";
                    } else if (mimeType.startsWith("video/")) {
                        iconRes = R.drawable.ic_photo_camera;
                        if (preview == null || preview.isEmpty()) preview = "🎥 Video";
                    } else if (mimeType.startsWith("audio/")) {
                        iconRes = R.drawable.ic_mic;
                        if (preview == null || preview.isEmpty()) preview = "🎵 Audio";
                    } else {
                        iconRes = R.drawable.ic_file;
                        if (preview == null || preview.isEmpty()) {
                            String fileName = a.getFileName() != null ? a.getFileName() : "File";
                            preview = "📄 " + fileName + " (" + formatFileSize(a.getFileSize()) + ")";
                        }
                    }
                }
            }

            tvReplyMessage.setText(preview);
            if (ivReplyIcon != null) {
                if (iconRes != 0) {
                    ivReplyIcon.setVisibility(View.VISIBLE);
                    ivReplyIcon.setImageResource(iconRes);
                } else {
                    ivReplyIcon.setVisibility(View.GONE);
                }
            }
            
            if (replyMediaContainer != null) {
                if (thumbnailUrl != null && !replyTo.isDeleted()) {
                    replyMediaContainer.setVisibility(View.VISIBLE);
                    String fullUrl = thumbnailUrl.startsWith("http") || thumbnailUrl.startsWith("content") || thumbnailUrl.startsWith("file") ? 
                        thumbnailUrl : com.app.chatapp.BuildConfig.API_BASE_URL + (thumbnailUrl.startsWith("/") ? thumbnailUrl.substring(1) : thumbnailUrl);
                    com.bumptech.glide.Glide.with(itemView.getContext()).load(fullUrl).into(ivReplyThumbnail);
                    
                    if (ivReplyPlayIcon != null) {
                        ivReplyPlayIcon.setVisibility(View.GONE); // Static thumbnail only for video replies
                    }
                } else {
                    replyMediaContainer.setVisibility(View.GONE);
                }
            }

            if (replyTextContainer != null) {
                replyTextContainer.setVisibility((preview != null && !preview.isEmpty()) ? View.VISIBLE : View.GONE);
            }
        }
        /**
         * Binds message reactions and current-user state.
         *
         * @param message message associated with the action
         *
         * @param currentUserId identifier of the current account
         */

        private void bindReactions(Message message, String currentUserId) {
            if (reactionBadgeContainer == null) return;
            List<com.app.chatapp.conversation.domain.model.Reaction> reactions = message.getReactions();
            if (reactions == null || reactions.isEmpty() || message.isDeleted()) {
                reactionBadgeContainer.setVisibility(View.GONE);
                return;
            }

            reactionBadgeContainer.setVisibility(View.VISIBLE);
            if (reactionBadgeContainer instanceof ViewGroup) {
                ViewGroup container = (ViewGroup) reactionBadgeContainer;
                container.removeAllViews();
                
                java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
                String myReaction = null;
                for (com.app.chatapp.conversation.domain.model.Reaction r : reactions) {
                    counts.put(r.getReaction(), counts.getOrDefault(r.getReaction(), 0) + 1);
                    if (r.getUserId().equals(currentUserId)) {
                        myReaction = r.getReaction();
                    }
                }

                LayoutInflater inflater = LayoutInflater.from(itemView.getContext());
                for (java.util.Map.Entry<String, Integer> entry : counts.entrySet()) {
                    View chip = inflater.inflate(R.layout.item_reaction_chip, container, false);
                    TextView tvEmoji = chip.findViewById(R.id.tvEmoji);
                    TextView tvCount = chip.findViewById(R.id.tvCount);
                    
                    tvEmoji.setText(entry.getKey());
                    if (entry.getValue() > 1) {
                        tvCount.setVisibility(View.VISIBLE);
                        tvCount.setText(String.valueOf(entry.getValue()));
                    } else {
                        tvCount.setVisibility(View.GONE);
                    }
                    
                    if (entry.getKey().equals(myReaction)) {
                        chip.setBackgroundResource(R.drawable.bg_reaction_chip_selected);
                    } else {
                        chip.setBackgroundResource(R.drawable.bg_reaction_chip);
                    }
                    
                    container.addView(chip);
                }
            }
        }
        /**
         * Binds attachment previews and click handlers.
         *
         * @param message message associated with the action
         *
         * @param currentUserId identifier of the current account
         *
         * @param attachmentClickListener callback for attachment actions
         *
         * @param longClickListener callback for long-press actions
         */

        private void bindAttachments(Message message, String currentUserId, OnAttachmentClickListener attachmentClickListener, OnMessageLongClickListener longClickListener) {
            if (attachmentContainer == null) return;
            attachmentContainer.removeAllViews();
            if (message.getAttachments() == null || message.getAttachments().isEmpty() || message.isDeleted()) {
                attachmentContainer.setVisibility(View.GONE);
                return;
            }

            attachmentContainer.setVisibility(View.VISIBLE);
            LayoutInflater inflater = LayoutInflater.from(itemView.getContext());
            
            boolean isSent = message.getSenderId().equals(currentUserId);
            int textColor = com.google.android.material.color.MaterialColors.getColor(itemView, 
                    isSent ? com.google.android.material.R.attr.colorSurface : com.google.android.material.R.attr.colorOnSecondaryContainer);

            for (com.app.chatapp.conversation.domain.model.Attachment a : message.getAttachments()) {
                View attachmentView;
                com.app.chatapp.conversation.domain.model.Attachment.Type type = a.getType();
                String mimeType = a.getMediaType() != null ? a.getMediaType() : "";
                
                boolean isImage = mimeType.startsWith("image/") || type == com.app.chatapp.conversation.domain.model.Attachment.Type.GIF || type == com.app.chatapp.conversation.domain.model.Attachment.Type.STICKER;
                boolean isVideo = mimeType.startsWith("video/");
                boolean isAudio = mimeType.startsWith("audio/");

                if (isImage || isVideo) {
                    attachmentView = inflater.inflate(R.layout.item_attachment_media, attachmentContainer, false);
                    ImageView img = attachmentView.findViewById(R.id.imgMedia);
                    ImageView imgPlay = attachmentView.findViewById(R.id.imgPlay);
                    TextView tvName = attachmentView.findViewById(R.id.tvFileName);
                    TextView tvSize = attachmentView.findViewById(R.id.tvFileSize);

                    String url = a.getUrl();
                    if (url != null && !url.startsWith("http") && !url.startsWith("content") && !url.startsWith("file") && !url.startsWith("/")) {
                        url = com.app.chatapp.BuildConfig.API_BASE_URL + (url.startsWith("/") ? url.substring(1) : url);
                    } else if (url != null && url.startsWith("/") && !new java.io.File(url).exists()) {
                        url = com.app.chatapp.BuildConfig.API_BASE_URL + (url.startsWith("/") ? url.substring(1) : url);
                    }

                    com.bumptech.glide.Glide.with(itemView.getContext())
                            .load(url)
                            .into(img);

                    if (isVideo) {
                        imgPlay.setVisibility(View.VISIBLE);
                    } else {
                        imgPlay.setVisibility(View.GONE);
                    }

                    if (type == com.app.chatapp.conversation.domain.model.Attachment.Type.STICKER || type == com.app.chatapp.conversation.domain.model.Attachment.Type.GIF) {
                        tvName.setVisibility(View.GONE);
                        tvSize.setVisibility(View.GONE);

                        float density = itemView.getContext().getResources().getDisplayMetrics().density;
                        int minSize = (int) (160 * density);
                        int maxSize = (int) (280 * density);

                        img.setMinimumWidth(minSize);
                        img.setMinimumHeight(minSize);
                        img.setMaxHeight(maxSize);
                        
                        ViewGroup.LayoutParams lp = img.getLayoutParams();
                        lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                        img.setLayoutParams(lp);
                    } else {
                        tvName.setVisibility(View.VISIBLE);
                        tvSize.setVisibility(View.VISIBLE);
                        tvName.setText(a.getFileName());
                        tvSize.setText(formatFileSize(a.getFileSize()));
                        tvName.setTextColor(textColor);
                        tvSize.setTextColor(textColor);
                        tvSize.setAlpha(0.7f);
                        
                        float density = itemView.getContext().getResources().getDisplayMetrics().density;
                        img.setMinimumHeight((int) (100 * density));
                        img.setMaxHeight((int) (320 * density));
                    }

                    com.google.android.material.progressindicator.CircularProgressIndicator progress = attachmentView.findViewById(R.id.mediaUploadProgress);
                    if (progress != null) {
                        if (message.isUploading()) {
                            progress.setVisibility(View.VISIBLE);
                            progress.setProgress(message.getUploadProgress());
                        } else {
                            progress.setVisibility(View.GONE);
                        }
                    }
                } else if (isAudio) {
                    attachmentView = inflater.inflate(R.layout.item_attachment_audio, attachmentContainer, false);
                    setupAudioPlayer(attachmentView, a, textColor, message);
                } else {
                    attachmentView = inflater.inflate(R.layout.item_attachment_file, attachmentContainer, false);
                    ImageView icon = attachmentView.findViewById(R.id.imgFileIcon);
                    TextView tvName = attachmentView.findViewById(R.id.tvFileName);
                    TextView tvSize = attachmentView.findViewById(R.id.tvFileSize);

                    if (icon != null) {
                        icon.setImageResource(R.drawable.ic_file);
                        icon.setColorFilter(textColor);
                    }

                    tvName.setText(a.getFileName());
                    tvSize.setText(formatFileSize(a.getFileSize()));
                    tvName.setTextColor(textColor);
                    tvSize.setTextColor(textColor);
                    tvSize.setAlpha(0.7f);

                    com.google.android.material.progressindicator.CircularProgressIndicator progress = attachmentView.findViewById(R.id.fileUploadProgress);
                    if (progress != null) {
                        if (message.isUploading()) {
                            progress.setVisibility(View.VISIBLE);
                            progress.setProgress(message.getUploadProgress());
                            if (icon != null) icon.setVisibility(View.INVISIBLE);
                        } else {
                            progress.setVisibility(View.GONE);
                            if (icon != null) icon.setVisibility(View.VISIBLE);
                        }
                    }
                }

                attachmentView.setOnClickListener(v -> {
                    if (attachmentClickListener != null) {
                        attachmentClickListener.onAttachmentClick(a);
                    }
                });

                attachmentView.setOnLongClickListener(v -> {
                    if (longClickListener != null) {
                        longClickListener.onMessageLongClick(message, itemView);
                        return true;
                    }
                    return false;
                });

                attachmentContainer.addView(attachmentView);
            }
        }
        /**
         * Configures audio playback controls for an attachment.
         *
         * @param view root view created for the fragment
         *
         * @param a attachment to download or display
         *
         * @param textColor operation argument
         *
         * @param message message associated with the action
         */

        private void setupAudioPlayer(View view, com.app.chatapp.conversation.domain.model.Attachment a, int textColor, Message message) {
            android.widget.ImageButton btnPlayPause = view.findViewById(R.id.btnPlayPause);
            TextView tvDuration = view.findViewById(R.id.tvDuration);
            TextView tvSize = view.findViewById(R.id.tvFileSize);
            com.google.android.material.progressindicator.LinearProgressIndicator progress = view.findViewById(R.id.audioProgress);
            
            tvDuration.setTextColor(textColor);
            tvSize.setTextColor(textColor);
            tvSize.setAlpha(0.7f);
            tvSize.setText(formatFileSize(a.getFileSize()));
            
            if (btnPlayPause != null) {
                btnPlayPause.setColorFilter(textColor);
            }

            if (progress != null) {
                if (message.isUploading()) {
                    progress.setProgress(message.getUploadProgress());
                } else {
                    progress.setProgress(0);
                }
            }
        }
        /**
         * Formats a byte count for display.
         *
         * @param size file size in bytes
         *
         * @return resulting view, value, or state
         */

        private String formatFileSize(long size) {
            if (size <= 0) return "0 B";
            final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
            int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
            return new java.text.DecimalFormat("#,##0.#").format(size / Math.pow(1024, digitGroups)) + " " + units[digitGroups];
        }
    }
}
