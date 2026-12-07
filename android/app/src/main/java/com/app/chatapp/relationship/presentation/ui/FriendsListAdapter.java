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
import com.app.chatapp.relationship.domain.model.Friend;
import com.bumptech.glide.Glide;
import com.google.android.material.imageview.ShapeableImageView;

public class FriendsListAdapter extends ListAdapter<Friend, FriendsListAdapter.ViewHolder> {
    private final OnFriendActionListener listener;

    public interface OnFriendActionListener {
        void onFriendClick(Friend friend);
        void onChatClick(Friend friend);
    }

    public FriendsListAdapter(OnFriendActionListener listener) {
        super(new DiffUtil.ItemCallback<Friend>() {
            @Override
            public boolean areItemsTheSame(@NonNull Friend oldItem, @NonNull Friend newItem) {
                return oldItem.getId().equals(newItem.getId());
            }
            @Override
            public boolean areContentsTheSame(@NonNull Friend oldItem, @NonNull Friend newItem) {
                return oldItem.getDisplayName().equals(newItem.getDisplayName()) &&
                       oldItem.isOnline() == newItem.isOnline();
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_friend, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Friend friend = getItem(position);
        holder.tvName.setText(friend.getDisplayName());
        holder.tvStatus.setText(friend.getProfessionalStatus() != null ? friend.getProfessionalStatus() : "");
        
        holder.viewOnlineStatus.setImageResource(friend.isOnline() ? R.drawable.ic_green_dot : R.drawable.ic_red_dot);

        if (friend.getAvatarUrl() != null && !friend.getAvatarUrl().isEmpty()) {
            String fullUrl = friend.getAvatarUrl().startsWith("http") ? 
                friend.getAvatarUrl() : BuildConfig.API_BASE_URL + friend.getAvatarUrl().substring(1);
            Glide.with(holder.itemView.getContext())
                .load(fullUrl)
                .placeholder(R.drawable.ic_avatar_placeholder)
                .error(R.drawable.ic_avatar_placeholder)
                .into(holder.ivAvatar);
        } else {
            holder.ivAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
        }

        holder.itemView.setOnClickListener(v -> listener.onFriendClick(friend));
        holder.btnChat.setOnClickListener(v -> listener.onChatClick(friend));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView ivAvatar;
        ImageView viewOnlineStatus;
        TextView tvName, tvStatus;
        View btnChat;

        ViewHolder(View v) {
            super(v);
            ivAvatar = v.findViewById(R.id.imgAvatar);
            viewOnlineStatus = v.findViewById(R.id.viewOnlineStatus);
            tvName = v.findViewById(R.id.tvName);
            tvStatus = v.findViewById(R.id.tvProfessionalStatus);
            btnChat = v.findViewById(R.id.btnChat);
        }
    }
}
