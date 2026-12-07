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
import com.app.chatapp.relationship.domain.model.UserSearchResult;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;

public class UserSearchResultAdapter extends ListAdapter<UserSearchResult, UserSearchResultAdapter.ViewHolder> {
    private final OnSearchResultListener listener;

    public interface OnSearchResultListener {
        void onAction(UserSearchResult result);
        void onUserClick(String userId);
    }

    public UserSearchResultAdapter(OnSearchResultListener listener) {
        super(new DiffUtil.ItemCallback<UserSearchResult>() {
            @Override
            public boolean areItemsTheSame(@NonNull UserSearchResult oldItem, @NonNull UserSearchResult newItem) {
                return oldItem.getUserId().equals(newItem.getUserId());
            }
            @Override
            public boolean areContentsTheSame(@NonNull UserSearchResult oldItem, @NonNull UserSearchResult newItem) {
                return oldItem.getDisplayName().equals(newItem.getDisplayName()) &&
                       (oldItem.getUsername() == null ? newItem.getUsername() == null : oldItem.getUsername().equals(newItem.getUsername())) &&
                       oldItem.isFriend() == newItem.isFriend() &&
                       (oldItem.getRequestStatus() == null ? newItem.getRequestStatus() == null : oldItem.getRequestStatus().equals(newItem.getRequestStatus()));
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_search_user, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UserSearchResult result = getItem(position);
        holder.tvName.setText(result.getDisplayName());
        if (result.getUsername() != null && !result.getUsername().isEmpty()) {
            holder.tvUsername.setVisibility(View.VISIBLE);
            holder.tvUsername.setText("@" + result.getUsername());
        } else {
            holder.tvUsername.setVisibility(View.GONE);
        }
        holder.tvStatus.setText(result.getProfessionalStatus() != null ? result.getProfessionalStatus() : "No status");
        holder.tvMutual.setText(result.getMutualFriendsCount() + " mutual connections");

        if (result.isFriend()) {
            holder.btnAction.setText("Message");
            holder.btnAction.setIconResource(R.drawable.ic_chat_bubble);
            holder.btnAction.setEnabled(true);
        } else if ("PENDING".equalsIgnoreCase(result.getRequestStatus())) {
            holder.btnAction.setText("Cancel");
            holder.btnAction.setIconResource(R.drawable.ic_person_cancel);
            holder.btnAction.setEnabled(true);
        } else {
            holder.btnAction.setText("Connect");
            holder.btnAction.setIconResource(R.drawable.ic_add);
            holder.btnAction.setEnabled(true);
        }

        if (result.getAvatarUrl() != null) {
            String fullUrl = result.getAvatarUrl().startsWith("http") ? 
                result.getAvatarUrl() : BuildConfig.API_BASE_URL + result.getAvatarUrl().substring(1);
            Glide.with(holder.itemView.getContext())
                .load(fullUrl)
                .placeholder(R.drawable.ic_avatar_placeholder)
                .error(R.drawable.ic_avatar_placeholder)
                .into(holder.ivAvatar);
        } else {
            holder.ivAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
        }

        holder.btnAction.setOnClickListener(v -> listener.onAction(result));
        holder.itemView.setOnClickListener(v -> listener.onUserClick(result.getUserId()));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAvatar;
        TextView tvName, tvUsername, tvStatus, tvMutual;
        MaterialButton btnAction;

        ViewHolder(View v) {
            super(v);
            ivAvatar = v.findViewById(R.id.ivAvatar);
            tvName = v.findViewById(R.id.tvName);
            tvUsername = v.findViewById(R.id.tvUsername);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvMutual = v.findViewById(R.id.tvMutual);
            btnAction = v.findViewById(R.id.btnAction);
        }
    }
}
