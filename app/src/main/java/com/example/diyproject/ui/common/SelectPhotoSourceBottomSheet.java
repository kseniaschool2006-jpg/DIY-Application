package com.example.diyproject.ui.common;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.diyproject.R;
import com.example.diyproject.databinding.DialogSelectPhotoSourceBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.card.MaterialCardView;

public class SelectPhotoSourceBottomSheet extends BottomSheetDialogFragment {

    public interface OnPhotoSourceSelectedListener {
        void onGallerySelected();
        void onCameraSelected();
    }

    private OnPhotoSourceSelectedListener listener;
    private DialogSelectPhotoSourceBinding binding;

    public void setListener(OnPhotoSourceSelectedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogSelectPhotoSourceBinding.inflate(inflater, container, false);

        setupCard(binding.cardGallery.getRoot(), R.drawable.ic_gallery, "Галерея", true);
        setupCard(binding.cardCamera.getRoot(), R.drawable.ic_camera, "Камера", false);

        binding.cardGallery.getRoot().setOnClickListener(v -> {
            if (listener != null) listener.onGallerySelected();
            dismiss();
        });

        binding.cardCamera.getRoot().setOnClickListener(v -> {
            if (listener != null) listener.onCameraSelected();
            dismiss();
        });

        return binding.getRoot();
    }

    private void setupCard(View includeView, int iconRes, String title, boolean isActive) {
        if (includeView == null) return;
        MaterialCardView card = (MaterialCardView) includeView;
        ImageView icon = includeView.findViewById(R.id.ivIcon);
        TextView text = includeView.findViewById(R.id.tvTitle);

        if (icon != null) {
            icon.setImageResource(iconRes);
        }
        if (text != null) {
            text.setText(title);
        }

        int greenColor = ContextCompat.getColor(requireContext(), R.color.color_green);
        int whiteColor = ContextCompat.getColor(requireContext(), R.color.color_white);
        int beigeDarkColor = ContextCompat.getColor(requireContext(), R.color.color_beige_dark);

        if (isActive) {
            card.setCardBackgroundColor(greenColor);
            card.setStrokeWidth(0);
            if (icon != null) {
                icon.setImageTintList(ColorStateList.valueOf(whiteColor));
            }
            if (text != null) {
                text.setTextColor(whiteColor);
            }
        } else {
            card.setCardBackgroundColor(whiteColor);
            card.setStrokeWidth(1);
            card.setStrokeColor(greenColor);
            if (icon != null) {
                icon.setImageTintList(ColorStateList.valueOf(beigeDarkColor));
            }
            if (text != null) {
                text.setTextColor(beigeDarkColor);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
