package com.app.chatapp.authentication.presentation.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.app.chatapp.R;

public class OnboardingPageFragment extends Fragment {
    private static final String ARG_POSITION = "position";

    public static OnboardingPageFragment newInstance(int position) {
        OnboardingPageFragment fragment = new OnboardingPageFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_POSITION, position);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        int position = getArguments() != null ? getArguments().getInt(ARG_POSITION) : 0;
        int layoutRes = position == 0 ? R.layout.item_onboarding_landing : R.layout.item_onboarding_page;
        return inflater.inflate(layoutRes, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        int position = getArguments() != null ? getArguments().getInt(ARG_POSITION) : 0;
        
        if (position == 0) {
            setupLandingPage(view);
        } else {
            setupInfoPage(view, position);
        }
    }

    private void setupLandingPage(View view) {
        TextView title = view.findViewById(R.id.tv_title);
        TextView subtitle = view.findViewById(R.id.tv_subtitle);
        View btnGetStarted = view.findViewById(R.id.btn_get_started);
        View btnLogin = view.findViewById(R.id.btn_log_in);

        title.setText(R.string.onboarding_landing_title);
        subtitle.setText(R.string.onboarding_landing_subtitle);

        btnGetStarted.setOnClickListener(v -> {
            if (getParentFragment() instanceof OnboardingFragment) {
                ((OnboardingFragment) getParentFragment()).nextPage();
            }
        });

        btnLogin.setOnClickListener(v -> {
            if (getParentFragment() instanceof OnboardingFragment) {
                ((OnboardingFragment) getParentFragment()).finishOnboarding();
            }
        });
    }

    private void setupInfoPage(View view, int position) {
        ImageView image = view.findViewById(R.id.img_illustration);
        TextView title = view.findViewById(R.id.tv_title);
        TextView subtitle = view.findViewById(R.id.tv_subtitle);
        View btnNext = view.findViewById(R.id.btn_next);
        View btnSkip = view.findViewById(R.id.btn_skip);

        if (position == 1) {
            image.setImageResource(R.drawable.ic_mobile); // Placeholder for sync
            title.setText(R.string.onboarding_sync_title);
            subtitle.setText(R.string.onboarding_sync_subtitle);
        } else {
            image.setImageResource(R.drawable.ic_group); // Placeholder for teams
            title.setText(R.string.onboarding_teams_title);
            subtitle.setText(R.string.onboarding_teams_subtitle);
            
            if (btnNext instanceof com.google.android.material.button.MaterialButton) {
                ((com.google.android.material.button.MaterialButton) btnNext).setText(R.string.onboarding_btn_get_started);
            }
            btnSkip.setVisibility(View.GONE);
        }

        btnNext.setOnClickListener(v -> {
            if (getParentFragment() instanceof OnboardingFragment) {
                if (position == 2) {
                    ((OnboardingFragment) getParentFragment()).finishOnboarding();
                } else {
                    ((OnboardingFragment) getParentFragment()).nextPage();
                }
            }
        });

        btnSkip.setOnClickListener(v -> {
            if (getParentFragment() instanceof OnboardingFragment) {
                ((OnboardingFragment) getParentFragment()).finishOnboarding();
            }
        });
    }
}
