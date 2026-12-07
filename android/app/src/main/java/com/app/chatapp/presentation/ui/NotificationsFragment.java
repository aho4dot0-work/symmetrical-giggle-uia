package com.app.chatapp.presentation.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.app.chatapp.ChatApplication;
import com.app.chatapp.R;
import com.app.chatapp.engagement.presentation.ui.NotificationAdapter;
import com.app.chatapp.engagement.presentation.viewmodel.NotificationViewModel;

public class NotificationsFragment extends Fragment {
    private NotificationViewModel viewModel;
    private NotificationAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private View layoutEmpty, layoutError;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_notifications, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ChatApplication app = (ChatApplication) requireActivity().getApplication();
        NotificationViewModel.Factory factory = new NotificationViewModel.Factory(
                app.getAppComponent().notificationRepository(),
                app.getAppComponent().authRepository()
        );
        viewModel = new ViewModelProvider(this, factory).get(NotificationViewModel.class);

        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        progressBar = view.findViewById(R.id.progressBar);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);
        layoutError = view.findViewById(R.id.layoutError);
        RecyclerView rv = view.findViewById(R.id.rvNotifications);
        androidx.appcompat.widget.Toolbar toolbar = view.findViewById(R.id.toolbar);

        toolbar.inflateMenu(R.menu.menu_notifications);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_mark_all_read) {
                viewModel.markAllAsRead();
                return true;
            }
            return false;
        });

        adapter = new NotificationAdapter((notification, action) -> {
            if ("CANCEL_DELETION".equals(action)) {
                viewModel.cancelDeletion();
            } else if ("VIEW_CONVERSATION".equals(action)) {
                String conversationId = notification.getMetadata().get("conversationId");
                if (conversationId != null) {
                    Bundle args = new Bundle();
                    args.putString("conversationId", conversationId);
                    Navigation.findNavController(view).navigate(R.id.action_global_chatFragment, args);
                }
            } else if ("VIEW_FRIENDS".equals(action) || "VIEW_FRIEND_REQUESTS".equals(action)) {
                Navigation.findNavController(view).navigate(R.id.nav_friends);
            }
            // Mark as read when clicked
            if (!notification.isRead()) {
                viewModel.markAsRead(notification.getId());
            }
        });
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        rv.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(() -> viewModel.loadNotifications());

        View btnRetry = layoutError.findViewById(R.id.btnRetry);
        if (btnRetry != null) {
            btnRetry.setOnClickListener(v -> viewModel.loadNotifications());
        }

        viewModel.getNotifications().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            boolean isEmpty = list == null || list.isEmpty();
            layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            if (isEmpty) {
                android.widget.TextView tvTitle = layoutEmpty.findViewById(R.id.tvEmptyTitle);
                android.widget.TextView tvSubtitle = layoutEmpty.findViewById(R.id.tvEmptySubtitle);
                android.widget.ImageView imgEmpty = layoutEmpty.findViewById(R.id.imgEmpty);
                if (tvTitle != null) tvTitle.setText("No notifications");
                if (tvSubtitle != null) tvSubtitle.setText("You're all caught up!");
                if (imgEmpty != null) imgEmpty.setImageResource(R.drawable.ic_notifications);
            }
            swipeRefresh.setRefreshing(false);
        });

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            if (loading && !swipeRefresh.isRefreshing()) {
                progressBar.setVisibility(View.VISIBLE);
            } else {
                progressBar.setVisibility(View.GONE);
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            layoutError.setVisibility(err != null ? View.VISIBLE : View.GONE);
            swipeRefresh.setRefreshing(false);
        });

        viewModel.loadNotifications();
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.startPolling();
    }

    @Override
    public void onPause() {
        super.onPause();
        viewModel.stopPolling();
    }
}
