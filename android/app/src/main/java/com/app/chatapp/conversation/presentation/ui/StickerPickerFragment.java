package com.app.chatapp.conversation.presentation.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.app.chatapp.ChatApplication;
import com.app.chatapp.R;
import com.app.chatapp.conversation.domain.repository.MediaProviderRepository;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;

public class StickerPickerFragment extends BottomSheetDialogFragment {

    public interface OnStickerSelectedListener {
        void onStickerSelected(String url, String type);
    }

    private OnStickerSelectedListener listener;
    private MediaProviderRepository repository;
    private MediaAdapter adapter;
    private String currentType = "STICKER";
    private String currentQuery = "";
    private int currentOffset = 0;
    private boolean isLoadingMore = false;
    private boolean isLastPage = false;
    private final int LIMIT = 20;

    private final android.os.Handler searchHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable searchRunnable;
    private View loadingState, emptyState, errorState;
    private TextView tvEmptyTitle, tvEmptySubtitle;

    public void setOnStickerSelectedListener(OnStickerSelectedListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ChatApplication app = (ChatApplication) requireActivity().getApplication();
        repository = app.getAppComponent().mediaProviderRepository();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_sticker_picker, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        view.findViewById(R.id.btnClose).setOnClickListener(v -> dismiss());
        
        loadingState = view.findViewById(R.id.loadingState);
        emptyState = view.findViewById(R.id.emptyState);
        errorState = view.findViewById(R.id.errorState);
        tvEmptyTitle = emptyState.findViewById(R.id.tvEmptyTitle);
        tvEmptySubtitle = emptyState.findViewById(R.id.tvEmptySubtitle);

        View btnRetry = errorState.findViewById(R.id.btnRetry);
        if (btnRetry != null) {
            btnRetry.setOnClickListener(v -> {
                if (currentQuery.isEmpty()) loadTrending();
                else search(currentQuery);
            });
        }

        RecyclerView rv = view.findViewById(R.id.rvMedia);
        rv.setLayoutManager(new GridLayoutManager(getContext(), 3));
        adapter = new MediaAdapter();
        rv.setAdapter(adapter);

        rv.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (!recyclerView.canScrollVertically(1) && !isLoadingMore && !isLastPage) {
                    loadMore();
                }
            }
        });

        TabLayout tabs = view.findViewById(R.id.tabLayout);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentType = tab.getPosition() == 0 ? "STICKER" : "GIF";
                resetAndLoad();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        EditText etSearch = view.findViewById(R.id.etSearch);
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                currentQuery = etSearch.getText().toString();
                resetAndLoad();
                return true;
            }
            return false;
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);
                searchRunnable = () -> {
                    String query = s.toString();
                    if (!query.equals(currentQuery)) {
                        currentQuery = query;
                        if (currentQuery.length() >= 4 || currentQuery.isEmpty()) {
                            resetAndLoad();
                        }
                    }
                };
                searchHandler.postDelayed(searchRunnable, 600);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        loadTrending();
    }

    private void resetAndLoad() {
        currentOffset = 0;
        isLastPage = false;
        isLoadingMore = false;
        adapter.clear();
        if (currentQuery.isEmpty()) loadTrending();
        else search(currentQuery);
    }

    private void loadMore() {
        isLoadingMore = true;
        currentOffset += LIMIT;
        if (currentQuery.isEmpty()) {
            loadTrending();
        } else {
            search(currentQuery);
        }
    }

    private void showState(View state) {
        loadingState.setVisibility(state == loadingState ? View.VISIBLE : View.GONE);
        emptyState.setVisibility(state == emptyState ? View.VISIBLE : View.GONE);
        errorState.setVisibility(state == errorState ? View.VISIBLE : View.GONE);
    }

    private void hideStates() {
        loadingState.setVisibility(View.GONE);
        emptyState.setVisibility(View.GONE);
        errorState.setVisibility(View.GONE);
    }

    private void loadTrending() {
        if (currentOffset == 0) showState(loadingState);
        
        MediaProviderRepository.Callback<List<String>> callback = new MediaProviderRepository.Callback<List<String>>() {
            @Override
            public void onSuccess(List<String> result) {
                isLoadingMore = false;
                if (result.isEmpty()) {
                    if (currentOffset == 0) {
                        tvEmptyTitle.setText("No content found");
                        tvEmptySubtitle.setText("Check back later for trending items");
                        showState(emptyState);
                    } else {
                        isLastPage = true;
                    }
                } else {
                    hideStates();
                    List<String> itemsToShow = result;
                    if (currentOffset == 0 && result.size() > 10) {
                        itemsToShow = result.subList(0, 10);
                    }
                    adapter.addItems(itemsToShow);
                    if (result.size() < LIMIT) isLastPage = true;
                }
            }
            @Override
            public void onError(Throwable error) {
                isLoadingMore = false;
                handleError(error);
            }
        };

        if (currentType.equals("GIF")) {
            repository.getTrendingGifs(LIMIT, currentOffset, callback);
        } else {
            repository.getTrendingStickers(LIMIT, currentOffset, callback);
        }
    }

    private void search(String query) {
        if (currentOffset == 0) showState(loadingState);

        MediaProviderRepository.Callback<List<String>> callback = new MediaProviderRepository.Callback<List<String>>() {
            @Override
            public void onSuccess(List<String> result) {
                isLoadingMore = false;
                if (result.isEmpty()) {
                    if (currentOffset == 0) {
                        tvEmptyTitle.setText("No results");
                        tvEmptySubtitle.setText("Try searching for something else");
                        showState(emptyState);
                    } else {
                        isLastPage = true;
                    }
                } else {
                    hideStates();
                    adapter.addItems(result);
                    if (result.size() < LIMIT) isLastPage = true;
                }
            }
            @Override
            public void onError(Throwable error) {
                isLoadingMore = false;
                handleError(error);
            }
        };

        if (currentType.equals("GIF")) {
            repository.searchGifs(query, LIMIT, currentOffset, callback);
        } else {
            repository.searchStickers(query, LIMIT, currentOffset, callback);
        }
    }

    private void handleError(Throwable error) {
        if (currentOffset > 0) {
            return;
        }
        
        String msg = error.getMessage() != null ? error.getMessage().toLowerCase() : "";
        if (msg.contains("no media provider") || msg.contains("401") || msg.contains("403")) {
            tvEmptyTitle.setText("Provider not configured");
            tvEmptySubtitle.setText("The GIF/Sticker provider has not yet been configured with valid API credentials.");
            showState(emptyState);
        } else {
            showState(errorState);
        }
    }

    private class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.ViewHolder> {
        private final List<String> items = new ArrayList<>();

        public void addItems(List<String> newItems) {
            int start = items.size();
            items.addAll(newItems);
            this.notifyItemRangeInserted(start, newItems.size());
        }

        public void clear() {
            items.clear();
            this.notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_picker_media, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            String url = items.get(position);
            Glide.with(holder.itemView).load(url).into(holder.img);
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onStickerSelected(url, currentType);
            });
        }

        @Override
        public int getItemCount() { return items.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            final ImageView img;
            ViewHolder(View v) {
                super(v);
                img = v.findViewById(R.id.imgMedia);
            }
        }
    }
}
