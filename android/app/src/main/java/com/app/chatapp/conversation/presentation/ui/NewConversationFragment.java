package com.app.chatapp.conversation.presentation.ui;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.app.chatapp.ChatApplication;
import com.app.chatapp.R;
import com.app.chatapp.conversation.domain.model.Conversation;
import com.app.chatapp.conversation.presentation.viewmodel.NewConversationViewModel;
import com.app.chatapp.relationship.domain.model.Friend;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Presents the new conversation fragment workflow.
 */
public class NewConversationFragment extends Fragment {
    /**
     * ViewModel supplying fragment data and actions.
     */
    private NewConversationViewModel viewModel;
    /**
     * RecyclerView adapter displaying selectable destinations.
     */
    private UserAdapter adapter;
    /**
     * Loading indicator shown while friends are being loaded.
     */
    private View stateLoading;
    /**
     * Empty-state view shown when no friend destinations are available.
     */
    private View stateEmpty;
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
        return inflater.inflate(R.layout.fragment_new_conversation, container, false);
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
        NewConversationViewModel.Factory factory = new NewConversationViewModel.Factory(
                app.getAppComponent().socialRepository(),
                app.getAppComponent().conversationRepository()
        );
        viewModel = new ViewModelProvider(this, factory).get(NewConversationViewModel.class);

        com.google.android.material.appbar.MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> Navigation.findNavController(view).popBackStack());

        stateLoading = view.findViewById(R.id.stateLoading);
        stateEmpty = view.findViewById(R.id.stateEmpty);

        RecyclerView rv = view.findViewById(R.id.rvUsers);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new UserAdapter();
        rv.setAdapter(adapter);

        viewModel.getFriends().observe(getViewLifecycleOwner(), friends -> {
            adapter.setUsers(friends);
            stateEmpty.setVisibility(friends == null || friends.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.getExistingConversations().observe(getViewLifecycleOwner(), map -> {
            adapter.setExistingConversations(map);
        });

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            stateLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) Toast.makeText(getContext(), err, Toast.LENGTH_SHORT).show();
        });

        viewModel.getNavigateToChat().observe(getViewLifecycleOwner(), conversation -> {
            if (conversation != null) {
                Bundle args = new Bundle();
                args.putString("conversationId", conversation.getId());
                args.putString("conversationTitle", conversation.getTitle());
                args.putString("conversationAvatar", conversation.getAvatarUrl());
                
                androidx.navigation.NavOptions navOptions = new androidx.navigation.NavOptions.Builder()
                        .setPopUpTo(R.id.createDirectConversationFragment, true)
                        .build();
                
                Navigation.findNavController(view).navigate(R.id.action_global_chatFragment, args, navOptions);
                viewModel.resetNavigation();
            }
        });

        viewModel.loadFriends();
    }

    /**
     * RecyclerView adapter for selecting or displaying conversation media and destinations.
     */
    private class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {
        /**
         * Friends displayed in the destination picker.
         */
        private List<Friend> users = new ArrayList<>();
        /**
         * Existing direct conversations indexed by account identifier.
         */
        private Map<String, Conversation> existingConversations;
        /**
         * Replaces the friends shown in the new-conversation picker.
         *
         * @param users friends displayed by the adapter
         */

        public void setUsers(List<Friend> users) {
            this.users = users;
            notifyDataSetChanged();
        }
        /**
         * Updates existing direct conversations indexed by account identifier.
         *
         * @param map existing direct conversations keyed by user identifier
         */

        public void setExistingConversations(Map<String, Conversation> map) {
            this.existingConversations = map;
            notifyDataSetChanged();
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
            return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_new_chat, parent, false));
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
            Friend friend = users.get(position);
            holder.tvName.setText(friend.getDisplayName());
            holder.tvStatus.setText(friend.isOnline() ? "Online" : "Offline");
            
            Glide.with(holder.itemView)
                    .load(friend.getAvatarUrl())
                    .placeholder(R.drawable.ic_avatar_placeholder)
                    .into(holder.imgAvatar);

            Conversation existing = existingConversations != null ? existingConversations.get(friend.getUserId()) : null;
            if (existing != null) {
                holder.btnAction.setText("Chat");
                holder.btnAction.setOnClickListener(v -> {
                    Bundle args = new Bundle();
                    args.putString("conversationId", existing.getId());
                    args.putString("conversationTitle", existing.getTitle());
                    args.putString("conversationAvatar", existing.getAvatarUrl());
                    Navigation.findNavController(holder.itemView).navigate(R.id.action_global_chatFragment, args);
                });
            } else {
                holder.btnAction.setText("Create Chat");
                holder.btnAction.setOnClickListener(v -> viewModel.createChat(friend.getUserId()));
            }
        }
        /**
         * Returns the number of rows in the adapter.
         *
         * @return resulting view, value, or state
         */

        @Override
        public int getItemCount() { return users.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            final ImageView imgAvatar;
            final TextView tvName, tvStatus;
            final MaterialButton btnAction;

            ViewHolder(View v) {
                super(v);
                imgAvatar = v.findViewById(R.id.imgAvatar);
                tvName = v.findViewById(R.id.tvName);
                tvStatus = v.findViewById(R.id.tvStatus);
                btnAction = v.findViewById(R.id.btnAction);
            }
        }
    }
}
