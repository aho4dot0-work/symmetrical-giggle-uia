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
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.app.chatapp.ChatApplication;
import com.app.chatapp.R;
import com.app.chatapp.conversation.presentation.viewmodel.ConversationListViewModel;
import com.google.android.material.tabs.TabLayout;

/**
 * Coordinates the conversation list fragment presentation workflow.
 */
public class ConversationListFragment extends Fragment {
    /**
     * ViewModel providing conversation state and operations.
     */
    private ConversationListViewModel viewModel;
    /**
     * RecyclerView adapter rendering the current conversation.
     */
    private ConversationListAdapter adapter;
    /**
     * swipeRefresh view state or UI dependency.
     */
    private SwipeRefreshLayout swipeRefresh;
    /**
     * stateEmpty view state or UI dependency.
     */
    private View stateEmpty;
    /**
     * stateLoading view state or UI dependency.
     */
    private View stateLoading;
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
        return inflater.inflate(R.layout.fragment_conversation_list, container, false);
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
        ConversationListViewModel.Factory factory = new ConversationListViewModel.Factory(app.getAppComponent().conversationRepository());
        viewModel = new ViewModelProvider(this, factory).get(ConversationListViewModel.class);

        RecyclerView rv = view.findViewById(R.id.rvConversations);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        stateEmpty = view.findViewById(R.id.stateEmpty);
        stateLoading = view.findViewById(R.id.stateLoading);

        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ConversationListAdapter(conversation -> {
            Bundle args = new Bundle();
            args.putString("conversationId", conversation.getId());
            args.putString("conversationTitle", conversation.getTitle());
            args.putString("conversationAvatar", conversation.getAvatarUrl());
            
            if ("DIRECT".equals(conversation.getType()) && conversation.getParticipants() != null) {
                String myId = app.getAppComponent().authRepository().getCurrentUserId();
                for (com.app.chatapp.conversation.domain.model.Conversation.Participant p : conversation.getParticipants()) {
                    if (!p.getUserId().equals(myId)) {
                        args.putString("participantId", p.getUserId());
                        break;
                    }
                }
            }

            Navigation.findNavController(view).navigate(R.id.action_conversationList_to_chat, args);
        });
        rv.setAdapter(adapter);

        view.findViewById(R.id.fabNewChat).setOnClickListener(v -> 
            Navigation.findNavController(view).navigate(R.id.action_conversationList_to_create_direct)
        );

        swipeRefresh.setOnRefreshListener(() -> viewModel.loadConversations(null));

        viewModel.getConversations().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            boolean isEmpty = list == null || list.isEmpty();
            stateEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            swipeRefresh.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            if (isEmpty) {
                updateEmptyState();
            }
        });

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            if (!swipeRefresh.isRefreshing()) {
                stateLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
                if (loading) {
                    stateEmpty.setVisibility(View.GONE);
                    swipeRefresh.setVisibility(View.GONE);
                }
            }
            if (!loading) {
                swipeRefresh.setRefreshing(false);
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) {
                Toast.makeText(getContext(), err, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.loadConversations(null);
    }
    /**
     * Updates the empty and loading states for the conversation list.
     */

    private void updateEmptyState() {
        TextView tvEmptyTitle = stateEmpty.findViewById(R.id.tvEmptyTitle);
        TextView tvEmptySubtitle = stateEmpty.findViewById(R.id.tvEmptySubtitle);
        ImageView imgEmpty = stateEmpty.findViewById(R.id.imgEmpty);

        tvEmptyTitle.setText(R.string.conversation_empty_title);
        tvEmptySubtitle.setText(R.string.conversation_empty_subtitle);
        imgEmpty.setImageResource(R.drawable.ic_chat_bubble);
    }
}
