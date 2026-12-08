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

/**
 * Presents the sticker picker fragment workflow.
 */
public class StickerPickerFragment extends BottomSheetDialogFragment {

    /**
     * Callback contract for fragment selection events.
     */
    public interface OnStickerSelectedListener {
        void onStickerSelected(String url, String type);
    }

    /**
     * Callback invoked when a sticker is selected.
     */
    private OnStickerSelectedListener listener;
    /**
     * Media provider repository used to search for stickers and GIFs.
     */
    private MediaProviderRepository repository;
    /**
     * RecyclerView adapter displaying selectable destinations.
     */
    private MediaAdapter adapter;
    /**
     * Currently selected media category.
     */
    private String currentType = "STICKER";
    /**
     * Current media search query.
     */
    private String currentQuery = "";
    /**
     * Offset of the next media page.
     */
    private int currentOffset = 0;
    /**
     * Whether a media page request is in progress.
     */
    private boolean isLoadingMore = false;
    /**
     * Whether the media provider has no more pages.
     */
    private boolean isLastPage = false;
    /**
     * Maximum number of media items requested per page.
     */
    private final int LIMIT = 20;

    /**
     * Main-thread handler used to debounce media search.
     */
    private final android.os.Handler searchHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    /**
     * Pending debounced search operation.
     */
    private Runnable searchRunnable;
    /**
     * Loading panel shown while media results are requested.
     */
    private View loadingState;
    /**
     * Empty-result panel shown when no media items match.
     */
    private View emptyState;
    /**
     * Error panel shown when the media provider request fails.
     */
    private View errorState;
    /**
     * Title displayed in the empty-result panel.
     */
    private TextView tvEmptyTitle;
    /**
     * Supporting text displayed in the empty-result panel.
     */
    private TextView tvEmptySubtitle;
    /**
     * Registers the callback for a selected sticker.
     *
     * @param listener callback invoked when the action is selected
     */

    public void setOnStickerSelectedListener(OnStickerSelectedListener listener) {
        this.listener = listener;
    }
    /**
     * Initializes fragment state and registers required launchers.
     *
     * @param savedInstanceState previously saved fragment state
     */

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ChatApplication app = (ChatApplication) requireActivity().getApplication();
        repository = app.getAppComponent().mediaProviderRepository();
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
        return inflater.inflate(R.layout.fragment_sticker_picker, container, false);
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
    /**
     * Resets the media query and loads the first page.
     */

    private void resetAndLoad() {
        currentOffset = 0;
        isLastPage = false;
        isLoadingMore = false;
        adapter.clear();
        if (currentQuery.isEmpty()) loadTrending();
        else search(currentQuery);
    }
    /**
     * Loads the next page of media results.
     */

    private void loadMore() {
        isLoadingMore = true;
        currentOffset += LIMIT;
        if (currentQuery.isEmpty()) {
            loadTrending();
        } else {
            search(currentQuery);
        }
    }
    /**
     * Displays the requested loading, empty, or error state.
     *
     * @param state state panel to display
     */

    private void showState(View state) {
        loadingState.setVisibility(state == loadingState ? View.VISIBLE : View.GONE);
        emptyState.setVisibility(state == emptyState ? View.VISIBLE : View.GONE);
        errorState.setVisibility(state == errorState ? View.VISIBLE : View.GONE);
    }
    /**
     * Hides all media status panels.
     */

    private void hideStates() {
        loadingState.setVisibility(View.GONE);
        emptyState.setVisibility(View.GONE);
        errorState.setVisibility(View.GONE);
    }
    /**
     * Loads trending stickers from the media provider.
     */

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
    /**
     * Searches the media provider for the supplied query.
     *
     * @param query media search query
     */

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
    /**
     * Updates the picker state after a media-provider failure.
     *
     * @param error operation failure
     */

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

    /**
     * RecyclerView adapter for selecting or displaying conversation media and destinations.
     */
    private class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.ViewHolder> {
        /**
         * Media item URLs currently displayed.
         */
        private final List<String> items = new ArrayList<>();
        /**
         * Appends new media items to the adapter.
         *
         * @param newItems new media URLs to append
         */

        public void addItems(List<String> newItems) {
            int start = items.size();
            items.addAll(newItems);
            this.notifyItemRangeInserted(start, newItems.size());
        }
        /**
         * Removes all media items from the adapter.
         */

        public void clear() {
            items.clear();
            this.notifyDataSetChanged();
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
            return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_picker_media, parent, false));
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
            String url = items.get(position);
            Glide.with(holder.itemView).load(url).into(holder.img);
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onStickerSelected(url, currentType);
            });
        }
        /**
         * Returns the number of rows in the adapter.
         *
         * @return resulting view, value, or state
         */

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
