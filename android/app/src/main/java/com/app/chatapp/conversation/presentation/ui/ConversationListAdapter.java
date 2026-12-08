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
import com.app.chatapp.BuildConfig;
import com.app.chatapp.conversation.domain.model.Conversation;
import com.bumptech.glide.Glide;
import com.google.android.material.imageview.ShapeableImageView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Coordinates the conversation list adapter presentation workflow.
 */
public class ConversationListAdapter extends ListAdapter<Conversation, ConversationListAdapter.ViewHolder> {
    /**
     * Callback for conversation row selection.
     */
    private final OnConversationClickListener listener;
    /**
     * Formatter for message timestamps.
     */
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
    /**
     * Formatter for conversation dates.
     */
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd", Locale.getDefault());

    /**
     * Callback contract for conversation list or message interaction events.
     */
    public interface OnConversationClickListener {
        void onConversationClick(Conversation conversation);
    }
    /**
     * Handles the ConversationListAdapter presentation operation.
     *
     * @param listener callback invoked when the action is selected
     */

    protected ConversationListAdapter(OnConversationClickListener listener) {
        super(new DiffUtil.ItemCallback<Conversation>() {
            @Override
            public boolean areItemsTheSame(@NonNull Conversation oldItem, @NonNull Conversation newItem) {
                return oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Conversation oldItem, @NonNull Conversation newItem) {
                return oldItem.getLastMessage().equals(newItem.getLastMessage()) &&
                        oldItem.getUpdatedAt() == newItem.getUpdatedAt() &&
                        oldItem.getUnreadCount() == newItem.getUnreadCount() &&
                        oldItem.isOnline() == newItem.isOnline() &&
                        (oldItem.getLastMessageStatus() == null ? newItem.getLastMessageStatus() == null : oldItem.getLastMessageStatus().equals(newItem.getLastMessageStatus()));
            }
        });
        this.listener = listener;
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
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_conversation, parent, false));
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
        holder.bind(getItem(position), listener, timeFormat, dateFormat);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        /**
         * imgAvatar view state or UI dependency.
         */
        private final ShapeableImageView imgAvatar;
        /**
         * viewOnlineStatus view state or UI dependency.
         */
        private final ImageView viewOnlineStatus;
        /**
         * tvName view state or UI dependency.
         */
        private final TextView tvName;
        /**
         * tvLastMessage view state or UI dependency.
         */
        private final TextView tvLastMessage;
        /**
         * tvTime view state or UI dependency.
         */
        private final TextView tvTime;
        /**
         * tvUnreadCount view state or UI dependency.
         */
        private final TextView tvUnreadCount;
        /**
         * imgStatusTick view state or UI dependency.
         */
        private final ImageView imgStatusTick;
        /**
         * Handles the ViewHolder presentation operation.
         *
         * @param itemView operation argument
         */

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAvatar = itemView.findViewById(R.id.imgAvatar);
            viewOnlineStatus = itemView.findViewById(R.id.viewOnlineStatus);
            tvName = itemView.findViewById(R.id.tvName);
            tvLastMessage = itemView.findViewById(R.id.tvLastMessage);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvUnreadCount = itemView.findViewById(R.id.tvUnreadCount);
            imgStatusTick = itemView.findViewById(R.id.imgStatusTick);
        }
        /**
         * Binds message or destination data and listeners to the row views.
         *
         * @param conversation conversation whose metadata is being displayed
         *
         * @param listener callback invoked when the action is selected
         *
         * @param timeFormat formatter used for message times
         *
         * @param dateFormat formatter used for conversation dates
         */

        public void bind(Conversation conversation, OnConversationClickListener listener, SimpleDateFormat timeFormat, SimpleDateFormat dateFormat) {
            String title = conversation.getTitle();
            if (title == null || title.isEmpty()) {
                title = conversation.getType().equals("DIRECT") ? "Direct Chat" : "Group Chat";
            }
            tvName.setText(title);

            String lastMsg = conversation.getLastMessage();
            if (lastMsg == null || lastMsg.isEmpty()) {
                lastMsg = "No messages yet";
                tvLastMessage.setTypeface(null, android.graphics.Typeface.ITALIC);
            } else {
                tvLastMessage.setTypeface(null, android.graphics.Typeface.NORMAL);
            }
            tvLastMessage.setText(lastMsg);
            
            Date date = new Date(conversation.getUpdatedAt());
            long now = System.currentTimeMillis();
            long diff = now - conversation.getUpdatedAt();
            
            if (diff < 24 * 60 * 60 * 1000L && isSameDay(now, conversation.getUpdatedAt())) {
                tvTime.setText(timeFormat.format(date));
            } else if (isYesterday(now, conversation.getUpdatedAt())) {
                tvTime.setText("Yesterday");
            } else {
                tvTime.setText(dateFormat.format(date));
            }

            if (conversation.getUnreadCount() > 0) {
                tvUnreadCount.setVisibility(View.VISIBLE);
                tvUnreadCount.setText(String.valueOf(conversation.getUnreadCount()));
                tvName.setTypeface(null, android.graphics.Typeface.BOLD);
                tvLastMessage.setTypeface(null, android.graphics.Typeface.BOLD);
            } else {
                tvUnreadCount.setVisibility(View.GONE);
                tvName.setTypeface(null, android.graphics.Typeface.NORMAL);
                if (lastMsg.equals("No messages yet")) {
                    tvLastMessage.setTypeface(null, android.graphics.Typeface.ITALIC);
                } else {
                    tvLastMessage.setTypeface(null, android.graphics.Typeface.NORMAL);
                }
            }

            if ("DIRECT".equals(conversation.getType())) {
                viewOnlineStatus.setVisibility(View.VISIBLE);
                viewOnlineStatus.setImageResource(conversation.isOnline() ? R.drawable.ic_green_dot : R.drawable.ic_red_dot);
            } else {
                viewOnlineStatus.setVisibility(View.GONE);
            }
            
            if (conversation.getAvatarUrl() != null && !conversation.getAvatarUrl().isEmpty()) {
                String avatarUrl = conversation.getAvatarUrl();
                String fullUrl = avatarUrl.startsWith("http") ? 
                    avatarUrl : BuildConfig.API_BASE_URL + avatarUrl.substring(1);
                
                Glide.with(itemView.getContext())
                    .load(fullUrl)
                    .placeholder(R.drawable.ic_avatar_placeholder)
                    .error(R.drawable.ic_avatar_placeholder)
                    .into(imgAvatar);
            } else {
                imgAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
            }

            if (conversation.getLastMessageStatus() != null && conversation.getUnreadCount() == 0) {
                imgStatusTick.setVisibility(View.VISIBLE);
                
                int grayColor = com.google.android.material.color.MaterialColors.getColor(itemView, com.google.android.material.R.attr.colorOnSurfaceVariant);
                int activeColor = com.google.android.material.color.MaterialColors.getColor(itemView, com.google.android.material.R.attr.colorOnSurface);

                switch (conversation.getLastMessageStatus()) {
                    case "SENT":
                        imgStatusTick.setImageResource(R.drawable.ic_single_tick);
                        imgStatusTick.setColorFilter(grayColor);
                        break;
                    case "DELIVERED":
                        imgStatusTick.setImageResource(R.drawable.ic_double_tick);
                        imgStatusTick.setColorFilter(grayColor);
                        break;
                    case "READ":
                        imgStatusTick.setImageResource(R.drawable.ic_double_tick);
                        imgStatusTick.setColorFilter(activeColor);
                        break;
                    default:
                        imgStatusTick.setVisibility(View.GONE);
                }
            } else {
                imgStatusTick.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> listener.onConversationClick(conversation));
        }
        /**
         * Determines whether two timestamps fall on the same calendar day.
         *
         * @param t1 first timestamp
         *
         * @param t2 second timestamp
         *
         * @return resulting view, value, or state
         */

        private boolean isSameDay(long t1, long t2) {
            SimpleDateFormat dayFormat = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
            return dayFormat.format(new Date(t1)).equals(dayFormat.format(new Date(t2)));
        }
        /**
         * Determines whether a timestamp falls on the previous calendar day.
         *
         * @param now current timestamp
         *
         * @param then timestamp being compared
         *
         * @return resulting view, value, or state
         */

        private boolean isYesterday(long now, long then) {
            return isSameDay(now - 24 * 60 * 60 * 1000L, then);
        }
    }
}
