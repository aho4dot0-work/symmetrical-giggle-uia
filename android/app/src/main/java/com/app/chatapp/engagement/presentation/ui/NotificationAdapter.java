package com.app.chatapp.engagement.presentation.ui;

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
import com.app.chatapp.engagement.infrastructure.network.dto.NotificationDto;
import java.util.Objects;

public class NotificationAdapter extends ListAdapter<NotificationDto, NotificationAdapter.ViewHolder> {

    public interface OnNotificationActionListener {
        void onActionClick(NotificationDto notification, String action);
    }

    private final OnNotificationActionListener actionListener;

    public NotificationAdapter(OnNotificationActionListener actionListener) {
        super(new DiffUtil.ItemCallback<NotificationDto>() {
            @Override
            public boolean areItemsTheSame(@NonNull NotificationDto oldItem, @NonNull NotificationDto newItem) {
                return Objects.equals(oldItem.getId(), newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull NotificationDto oldItem, @NonNull NotificationDto newItem) {
                return Objects.equals(oldItem.getTitle(), newItem.getTitle()) &&
                       Objects.equals(oldItem.getDescription(), newItem.getDescription()) &&
                       oldItem.isRead() == newItem.isRead() &&
                       Objects.equals(oldItem.getMetadata(), newItem.getMetadata());
            }
        });
        this.actionListener = actionListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view, actionListener);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivIcon;
        private final TextView tvTitle, tvDescription, tvTime;
        private final View viewUnreadDot;
        private final com.google.android.material.button.MaterialButton btnAction;
        private final OnNotificationActionListener actionListener;

        public ViewHolder(@NonNull View itemView, OnNotificationActionListener actionListener) {
            super(itemView);
            this.actionListener = actionListener;
            ivIcon = itemView.findViewById(R.id.ivIcon);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvTime = itemView.findViewById(R.id.tvTime);
            viewUnreadDot = itemView.findViewById(R.id.viewUnreadDot);
            btnAction = itemView.findViewById(R.id.btnAction);
        }

        public void bind(NotificationDto notification) {
            tvTitle.setText(notification.getTitle());
            tvDescription.setText(notification.getDescription());
            
            // Unread dot
            if (viewUnreadDot != null) {
                viewUnreadDot.setVisibility(notification.isRead() ? View.GONE : View.VISIBLE);
            }
            
            // Format time
            if (notification.getCreatedAt() != null) {
                try {
                    java.time.Instant instant = java.time.Instant.parse(notification.getCreatedAt());
                    java.time.LocalDateTime ldt = java.time.LocalDateTime.ofInstant(instant, java.time.ZoneId.systemDefault());
                    java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd MMM HH:mm");
                    tvTime.setText(ldt.format(formatter));
                } catch (Exception e) {
                    tvTime.setText(notification.getCreatedAt());
                }
            }
            
            // Set icon based on type
            String type = notification.getType();
            if (type == null) type = "SYSTEM_MESSAGE";
            
            switch (type) {
                case "NEW_MESSAGE":
                case "MENTION":
                case "REPLY_RECEIVED":
                    ivIcon.setImageResource(R.drawable.ic_chat_bubble);
                    break;
                case "CONNECTION_REQUEST_RECEIVED":
                    ivIcon.setImageResource(R.drawable.ic_person);
                    break;
                case "CONNECTION_REQUEST_ACCEPTED":
                    ivIcon.setImageResource(R.drawable.ic_check_circle);
                    break;
                case "CONNECTION_REMOVED":
                    ivIcon.setImageResource(R.drawable.ic_person_cancel);
                    break;
                case "ACCOUNT_ACTIVATED":
                case "ACCOUNT_REACTIVATED":
                case "ACCOUNT_DELETION_CANCELLED":
                    ivIcon.setImageResource(R.drawable.ic_check_circle);
                    break;
                case "ACCOUNT_INACTIVATED":
                case "REACTIVATION_REQUESTED":
                    ivIcon.setImageResource(R.drawable.ic_warning);
                    break;
                case "ACCOUNT_DELETION_SCHEDULED":
                    ivIcon.setImageResource(R.drawable.ic_auto_delete);
                    break;
                case "GOOGLE_ACCOUNT_LINKED":
                    ivIcon.setImageResource(R.drawable.ic_link);
                    break;
                case "GOOGLE_ACCOUNT_CHANGED":
                    ivIcon.setImageResource(R.drawable.ic_swap_horiz);
                    break;
                case "PRIMARY_EMAIL_UPDATED":
                    ivIcon.setImageResource(R.drawable.ic_alternate_email);
                    break;
                case "PERMANENT_DELETION_CONFIRMED":
                    ivIcon.setImageResource(R.drawable.ic_delete_forever);
                    break;
                default:
                    ivIcon.setImageResource(R.drawable.ic_notifications);
                    break;
            }

            // Handle actions
            if (notification.getMetadata() != null && notification.getMetadata().containsKey("action")) {
                String action = notification.getMetadata().get("action");
                btnAction.setVisibility(View.VISIBLE);
                if ("CANCEL_DELETION".equals(action)) {
                    btnAction.setText("Cancel Auto-delete");
                } else if ("VIEW_CONVERSATION".equals(action)) {
                    btnAction.setText("View Chat");
                } else {
                    btnAction.setText("View");
                }
                btnAction.setOnClickListener(v -> {
                    if (actionListener != null) {
                        actionListener.onActionClick(notification, action);
                    }
                });
            } else {
                btnAction.setVisibility(View.GONE);
            }
            
            itemView.setAlpha(notification.isRead() ? 0.6f : 1.0f);
        }
    }
}
