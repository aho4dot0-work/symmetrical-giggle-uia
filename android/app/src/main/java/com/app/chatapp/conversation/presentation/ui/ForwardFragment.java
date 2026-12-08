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
import com.app.chatapp.conversation.presentation.viewmodel.ForwardViewModel;
import com.app.chatapp.relationship.domain.model.Friend;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Presents the forward fragment workflow.
 */
public class ForwardFragment extends Fragment {
    /**
     * ViewModel supplying fragment data and actions.
     */
    private ForwardViewModel viewModel;
    /**
     * RecyclerView adapter displaying selectable destinations.
     */
    private DestinationAdapter adapter;
    /**
     * Identifier of the message being forwarded.
     */
    private String messageId;
    /**
     * Text content of the message being forwarded.
     */
    private String content;
    /**
     * Attachments associated with the forwarded message.
     */
    private List<com.app.chatapp.conversation.domain.model.Attachment> attachments;
    /**
     * Loading indicator for the fragment.
     */
    private View stateLoading;
    /**
     * Initializes fragment state and registers required launchers.
     *
     * @param savedInstanceState previously saved fragment state
     */

    @Override
    @SuppressWarnings("unchecked")
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            messageId = getArguments().getString("messageId");
            content = getArguments().getString("content");
            attachments = (List<com.app.chatapp.conversation.domain.model.Attachment>) getArguments().getSerializable("attachments");
        }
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
        return inflater.inflate(R.layout.fragment_forward, container, false);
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
        ForwardViewModel.Factory factory = new ForwardViewModel.Factory(
                app.getAppComponent().socialRepository(),
                app.getAppComponent().conversationRepository(),
                app.getAppComponent().messageRepository()
        );
        viewModel = new ViewModelProvider(this, factory).get(ForwardViewModel.class);

        com.google.android.material.appbar.MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> Navigation.findNavController(view).popBackStack());

        stateLoading = view.findViewById(R.id.stateLoading);

        RecyclerView rv = view.findViewById(R.id.rvDestinations);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new DestinationAdapter();
        rv.setAdapter(adapter);

        TabLayout tabs = view.findViewById(R.id.tabLayout);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) viewModel.loadChats();
                else viewModel.loadFriends();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        viewModel.getChats().observe(getViewLifecycleOwner(), chats -> {
            if (tabs.getSelectedTabPosition() == 0) adapter.setChats(chats);
        });

        viewModel.getFriends().observe(getViewLifecycleOwner(), friends -> {
            if (tabs.getSelectedTabPosition() == 1) adapter.setFriends(friends);
        });

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            stateLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) Toast.makeText(getContext(), err, Toast.LENGTH_SHORT).show();
        });

        viewModel.getNavigateToChat().observe(getViewLifecycleOwner(), conversation -> {
            if (conversation != null) {
                String sourceId = getArguments() != null ? getArguments().getString("sourceConversationId") : null;
                if (conversation.getId().equals(sourceId)) {
                    Navigation.findNavController(view).popBackStack();
                } else {
                    Bundle args = new Bundle();
                    args.putString("conversationId", conversation.getId());
                    args.putString("conversationTitle", conversation.getTitle());
                    args.putString("conversationAvatar", conversation.getAvatarUrl());
                    
                    androidx.navigation.NavOptions navOptions = new androidx.navigation.NavOptions.Builder()
                            .setPopUpTo(R.id.forwardFragment, true)
                            .build();
                    
                    Navigation.findNavController(view).navigate(R.id.action_global_chatFragment, args, navOptions);
                }
                viewModel.resetNavigation();
            }
        });

        viewModel.loadChats();
    }

    /**
     * RecyclerView adapter for selecting or displaying conversation media and destinations.
     */
    private class DestinationAdapter extends RecyclerView.Adapter<DestinationAdapter.ViewHolder> {
        /**
         * Media item URLs currently displayed.
         */
        private List<Object> items = new ArrayList<>();
        /**
         * Replaces the list of conversations available as forwarding destinations.
         *
         * @param chats conversation destinations to display
         */

        public void setChats(List<Conversation> chats) {
            this.items = new ArrayList<>(chats);
            notifyDataSetChanged();
        }
        /**
         * Replaces the list of friends available as forwarding destinations.
         *
         * @param friends friend destinations to display
         */

        public void setFriends(List<Friend> friends) {
            this.items = new ArrayList<>(friends);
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
            Object item = items.get(position);
            holder.btnAction.setText("Forward");
            
            if (item instanceof Conversation) {
                Conversation c = (Conversation) item;
                holder.tvName.setText(c.getTitle());
                if (c.getLastMessage() != null && !c.getLastMessage().isEmpty()) {
                    holder.tvStatus.setVisibility(View.VISIBLE);
                    holder.tvStatus.setText(c.getLastMessage());
                } else {
                    holder.tvStatus.setVisibility(View.GONE);
                }
                Glide.with(holder.itemView).load(c.getAvatarUrl()).placeholder(R.drawable.ic_avatar_placeholder).into(holder.imgAvatar);
                holder.btnAction.setOnClickListener(v -> viewModel.forwardToConversation(c, content, attachments, messageId));
            } else if (item instanceof Friend) {
                Friend f = (Friend) item;
                holder.tvName.setText(f.getDisplayName());
                holder.tvStatus.setVisibility(View.VISIBLE);
                holder.tvStatus.setText(f.isOnline() ? "Online" : "Offline");
                Glide.with(holder.itemView).load(f.getAvatarUrl()).placeholder(R.drawable.ic_avatar_placeholder).into(holder.imgAvatar);
                holder.btnAction.setOnClickListener(v -> viewModel.forwardToFriend(f, content, attachments, messageId));
            }
        }
        /**
         * Returns the number of rows in the adapter.
         *
         * @return resulting view, value, or state
         */

        @Override
        public int getItemCount() { return items.size(); }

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
