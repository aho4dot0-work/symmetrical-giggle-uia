package com.app.chatapp.presentation.ui;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.app.chatapp.R;
import java.io.InputStream;

public class AvatarPreviewDialogFragment extends DialogFragment {

    public interface OnAvatarConfirmedListener {
        void onConfirmed(Uri uri);
    }

    private Uri imageUri;
    private OnAvatarConfirmedListener listener;

    public static AvatarPreviewDialogFragment newInstance(Uri uri) {
        AvatarPreviewDialogFragment fragment = new AvatarPreviewDialogFragment();
        Bundle args = new Bundle();
        args.putParcelable("uri", uri);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnAvatarConfirmedListener(OnAvatarConfirmedListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            imageUri = getArguments().getParcelable("uri");
        }
        setStyle(STYLE_NORMAL, R.style.Theme_VDSpace);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_avatar_preview, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView ivPreview = view.findViewById(R.id.ivPreview);
        try {
            InputStream is = requireContext().getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(is);
            ivPreview.setImageBitmap(bitmap);
        } catch (Exception e) {
            e.printStackTrace();
        }

        view.findViewById(R.id.btnSaveAvatar).setOnClickListener(v -> {
            if (listener != null) {
                listener.onConfirmed(imageUri);
            }
            dismiss();
        });

        view.findViewById(R.id.btnCancelAvatar).setOnClickListener(v -> dismiss());
    }
}
