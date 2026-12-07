package com.app.chatapp.relationship.presentation.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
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
import com.app.chatapp.relationship.domain.model.Friend;
import com.app.chatapp.relationship.domain.model.FriendRequest;
import com.app.chatapp.relationship.domain.model.UserSearchResult;
import com.app.chatapp.relationship.presentation.viewmodel.FriendsListViewModel;
import com.google.android.material.tabs.TabLayout;

public class FriendsListFragment extends Fragment {
    private FriendsListViewModel viewModel;
    
    private FriendsListAdapter friendsAdapter;
    private FriendRequestAdapter requestAdapter;
    private UserSearchResultAdapter searchAdapter;
    
    private SwipeRefreshLayout swipeRefresh;
    private View scrollRequests, viewEmpty;
    private RecyclerView rvFriends, rvSearchResults;
    private EditText etSearch;
    private ImageView btnBackSearch;
    private TabLayout tabLayout;
    private TextView tvRequestCount;

    private boolean isSearchMode = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_friends_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViewModel();
        initViews(view);
        setupRecyclerViews();
        setupListeners();
        observeViewModel(view);

        viewModel.loadData();
    }

    private void initViewModel() {
        ChatApplication app = (ChatApplication) requireActivity().getApplication();
        FriendsListViewModel.Factory factory = new FriendsListViewModel.Factory(
                app.getAppComponent().socialRepository(),
                app.getAppComponent().conversationRepository()
        );
        viewModel = new ViewModelProvider(this, factory).get(FriendsListViewModel.class);
    }

    private void initViews(View view) {
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        scrollRequests = view.findViewById(R.id.scrollRequests);
        rvFriends = view.findViewById(R.id.rvFriends);
        rvSearchResults = view.findViewById(R.id.rvSearchResults);
        etSearch = view.findViewById(R.id.etSearch);
        btnBackSearch = view.findViewById(R.id.btnBackSearch);
        tabLayout = view.findViewById(R.id.tabLayout);
        tvRequestCount = view.findViewById(R.id.tvRequestCount);
        viewEmpty = view.findViewById(R.id.viewEmpty);
    }

    private void setupRecyclerViews() {
        // Friends
        rvFriends.setLayoutManager(new LinearLayoutManager(getContext()));
        friendsAdapter = new FriendsListAdapter(new FriendsListAdapter.OnFriendActionListener() {
            @Override
            public void onFriendClick(Friend friend) { navigateToProfile(friend.getUserId()); }
            @Override
            public void onChatClick(Friend friend) { viewModel.startChat(friend.getUserId()); }
        });
        rvFriends.setAdapter(friendsAdapter);

        // Requests
        RecyclerView rvRequests = getView().findViewById(R.id.rvRequests);
        rvRequests.setLayoutManager(new LinearLayoutManager(getContext()));
        requestAdapter = new FriendRequestAdapter(false, new FriendRequestAdapter.OnRequestListener() {
            @Override
            public void onAccept(FriendRequest request) { viewModel.acceptRequest(request); }
            @Override
            public void onReject(FriendRequest request) { viewModel.rejectRequest(request); }
            @Override
            public void onCancel(FriendRequest request) { /* Not used here for incoming */ }
            @Override
            public void onUserClick(String userId) { navigateToProfile(userId); }
        });
        rvRequests.setAdapter(requestAdapter);

        // Search Results
        rvSearchResults.setLayoutManager(new LinearLayoutManager(getContext()));
        searchAdapter = new UserSearchResultAdapter(new UserSearchResultAdapter.OnSearchResultListener() {
            @Override
            public void onAction(UserSearchResult result) {
                if (result.isFriend()) viewModel.startChat(result.getUserId());
                else if ("PENDING".equalsIgnoreCase(result.getRequestStatus())) viewModel.cancelRequest(result);
                else viewModel.sendRequest(result.getUserId(), "Hi! I'd like to connect.");
            }
            @Override
            public void onUserClick(String userId) { navigateToProfile(userId); }
        });
        rvSearchResults.setAdapter(searchAdapter);
    }

    private void setupListeners() {
        swipeRefresh.setOnRefreshListener(() -> viewModel.loadData());

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (isSearchMode) exitSearchMode();
                updateContentVisibility(tab.getPosition());
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                enterSearchMode(etSearch.getText().toString());
                return true;
            }
            return false;
        });

        btnBackSearch.setOnClickListener(v -> {
            if (isSearchMode) exitSearchMode();
        });
    }

    private void observeViewModel(View view) {
        viewModel.getFriends().observe(getViewLifecycleOwner(), list -> friendsAdapter.submitList(list));
        viewModel.getIncomingRequests().observe(getViewLifecycleOwner(), list -> {
            requestAdapter.submitList(list);
            tvRequestCount.setText("You have " + (list != null ? list.size() : 0) + " new requests this week.");
        });
        viewModel.getSearchResults().observe(getViewLifecycleOwner(), list -> {
            searchAdapter.submitList(list);
            if (isSearchMode) {
                rvSearchResults.setVisibility(View.VISIBLE);
                if (list == null || list.isEmpty()) {
                    viewEmpty.setVisibility(View.VISIBLE);
                    TextView tvTitle = viewEmpty.findViewById(R.id.tvEmptyTitle);
                    TextView tvSub = viewEmpty.findViewById(R.id.tvEmptySubtitle);
                    if (tvTitle != null) tvTitle.setText("No results found");
                    if (tvSub != null) tvSub.setText("Try searching for a different name or username.");
                } else {
                    viewEmpty.setVisibility(View.GONE);
                }
            }
        });

        viewModel.getNavigateToChat().observe(getViewLifecycleOwner(), conversation -> {
            if (conversation != null) {
                viewModel.onNavigatedToChat();
                Bundle args = new Bundle();
                args.putString("conversationId", conversation.getId());
                args.putString("conversationTitle", conversation.getTitle());
                args.putString("conversationAvatar", conversation.getAvatarUrl());
                Navigation.findNavController(view).navigate(R.id.nav_messaging, args);
            }
        });

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading -> swipeRefresh.setRefreshing(loading));
        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) Toast.makeText(getContext(), err, Toast.LENGTH_SHORT).show();
        });
    }

    private void enterSearchMode(String query) {
        isSearchMode = true;
        btnBackSearch.setImageResource(R.drawable.ic_arrow_back_ios);
        scrollRequests.setVisibility(View.GONE);
        rvFriends.setVisibility(View.GONE);
        rvSearchResults.setVisibility(View.VISIBLE);
        viewModel.searchUsers(query);
    }

    private void exitSearchMode() {
        isSearchMode = false;
        btnBackSearch.setImageResource(R.drawable.ic_search);
        etSearch.setText("");
        rvSearchResults.setVisibility(View.GONE);
        viewEmpty.setVisibility(View.GONE);
        updateContentVisibility(tabLayout.getSelectedTabPosition());
    }

    private void updateContentVisibility(int tabIndex) {
        if (tabIndex == 0) {
            scrollRequests.setVisibility(View.VISIBLE);
            rvFriends.setVisibility(View.GONE);
        } else {
            scrollRequests.setVisibility(View.GONE);
            rvFriends.setVisibility(View.VISIBLE);
        }
    }

    private void navigateToProfile(String userId) {
        Bundle args = new Bundle();
        args.putString("userId", userId);
        Navigation.findNavController(requireView()).navigate(R.id.userProfileFragment, args);
    }
}
