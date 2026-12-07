package com.app.chatapp.authentication.presentation.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.app.chatapp.R;

public class SuccessFragment extends Fragment {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int countdown = 4;
    private TextView tvRedirectNote;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_auth_success, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvRedirectNote = view.findViewById(R.id.tv_redirect_note);
        view.findViewById(R.id.btn_dashboard).setOnClickListener(v -> finish());

        startCountdown();
    }

    private void startCountdown() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (countdown > 0) {
                    tvRedirectNote.setText(getString(R.string.auth_redirect_note, countdown));
                    countdown--;
                    handler.postDelayed(this, 1000);
                } else {
                    finish();
                }
            }
        }, 1000);
    }

    private void finish() {
        if (getActivity() != null) {
            android.content.Intent intent = new android.content.Intent(requireContext(), com.app.chatapp.MainActivity.class);
            startActivity(intent);
            getActivity().finish();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null);
    }
}
