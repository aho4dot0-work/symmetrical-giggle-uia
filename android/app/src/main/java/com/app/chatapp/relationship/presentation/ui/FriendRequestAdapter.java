package com.app.chatapp.relationship.presentation.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.app.chatapp.BuildConfig;
import com.app.chatapp.R;
import com.app.chatapp.relationship.domain.model.FriendRequest;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class FriendRequestAdapter extends ListAdapter<FriendRequest, FriendRequestAdapter.ViewHolder> {
    private final OnRequestListener listener;
    private final boolean isOutgoing;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());

    public interface OnRequestListener {
        void onAccept(FriendRequest request);
        void onReject(FriendRequest request);
        void onCancel(FriendRequest request);
        void onUserClick(String userId);
    }

    public FriendRequestAdapter(boolean isOutgoing, OnRequestListener listener) {
        super(new DiffUtil.ItemCallback<FriendRequest>() {
            @Override
            public boolean areItemsTheSame(@NonNull FriendRequest oldItem, @NonNull FriendRequest newItem) {
                return oldItem.getId().equals(newItem.getId());
            }
            @Override
            public boolean areContentsTheSame(@NonNull FriendRequest oldItem, @NonNull FriendRequest newItem) {
                return oldItem.getSenderDisplayName().equals(newItem.getSenderDisplayName()) &&
                       oldItem.getReceiverDisplayName().equals(newItem.getReceiverDisplayName()) &&
                       oldItem.getMessage().equals(newItem.getMessage());
            }
        });
        this.isOutgoing = isOutgoing;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = isOutgoing ? R.layout.item_friend_request_outgoing : R.layout.item_friend_request_incoming;
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FriendRequest request = getItem(position);
        
        String displayName = isOutgoing ? request.getReceiverDisplayName() : request.getSenderDisplayName();
        String professionalStatus = isOutgoing ? request.getReceiverProfessionalStatus() : request.getProfessionalStatus();
        String avatarUrl = isOutgoing ? request.getReceiverAvatarUrl() : request.getAvatarUrl();
        String userId = isOutgoing ? request.getReceiverId() : request.getSenderId();

        holder.tvName.setText(displayName != null ? displayName : "Unknown User");
        holder.tvStatus.setText(professionalStatus != null ? professionalStatus : "");
        holder.tvMessage.setText("\"" + request.getMessage() + "\"");
        holder.tvTime.setText(dateFormat.format(request.getCreatedAt()));

        if (avatarUrl != null) {
            String fullUrl = avatarUrl.startsWith("http") ? 
                avatarUrl : BuildConfig.API_BASE_URL + avatarUrl.substring(1);
            Glide.with(holder.itemView.getContext())
                .load(fullUrl)
                .placeholder(R.drawable.ic_avatar_placeholder)
                .into(holder.ivAvatar);
        } else {
            holder.ivAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
        }

        if (isOutgoing) {
            if (holder.btnCancel != null) {
                holder.btnCancel.setOnClickListener(v -> listener.onCancel(request));
            }
        } else {
            if (holder.btnAccept != null) {
                holder.btnAccept.setOnClickListener(v -> listener.onAccept(request));
            }
            if (holder.btnReject != null) {
                holder.btnReject.setOnClickListener(v -> listener.onReject(request));
            }
        }
        
        holder.itemView.setOnClickListener(v -> listener.onUserClick(userId));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAvatar;
        TextView tvName, tvStatus, tvMessage, tvTime;
        MaterialButton btnAccept, btnReject, btnCancel;

        ViewHolder(View v) {
            super(v);
            ivAvatar = v.findViewById(R.id.ivAvatar);
            tvName = v.findViewById(R.id.tvName);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvMessage = v.findViewById(R.id.tvMessage);
            tvTime = v.findViewById(R.id.tvTime);
            btnAccept = v.findViewById(R.id.btnAccept);
            btnReject = v.findViewById(R.id.btnReject);
            btnCancel = v.findViewById(R.id.btnCancel);
        }
    }
}
