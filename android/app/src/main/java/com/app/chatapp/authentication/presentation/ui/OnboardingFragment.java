package com.app.chatapp.authentication.presentation.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.navigation.Navigation;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.app.chatapp.ChatApplication;
import com.app.chatapp.R;
import com.app.chatapp.authentication.domain.repository.AuthRepository;

public class OnboardingFragment extends Fragment {
    private ViewPager2 viewPager;
    private AuthRepository authRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_onboarding, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        ChatApplication application = (ChatApplication) requireActivity().getApplication();
        authRepository = application.getAppComponent().authRepository();

        viewPager = view.findViewById(R.id.view_pager);
        viewPager.setAdapter(new OnboardingAdapter(this));
    }

    public void nextPage() {
        int current = viewPager.getCurrentItem();
        if (current < 2) {
            viewPager.setCurrentItem(current + 1);
        }
    }

    public void finishOnboarding() {
        authRepository.setOnboardingCompleted(true);
        Navigation.findNavController(requireView()).navigate(R.id.action_onboarding_to_login);
    }

    private static class OnboardingAdapter extends FragmentStateAdapter {
        public OnboardingAdapter(@NonNull Fragment fragment) {
            super(fragment);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return OnboardingPageFragment.newInstance(position);
        }

        @Override
        public int getItemCount() {
            return 3;
        }
    }
}
