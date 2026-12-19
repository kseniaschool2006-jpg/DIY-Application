package com.example.diyproject.ui.common;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.diyproject.databinding.DialogDeleteMaterialBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class DeleteConfirmationBottomSheet extends BottomSheetDialogFragment {

    public interface OnDeleteConfirmListener {
        void onDeleteConfirmed();
    }

    private String materialTitle;
    private OnDeleteConfirmListener listener;
    private DialogDeleteMaterialBinding binding;

    public static DeleteConfirmationBottomSheet newInstance(String materialTitle) {
        DeleteConfirmationBottomSheet fragment = new DeleteConfirmationBottomSheet();
        Bundle args = new Bundle();
        args.putString("materialTitle", materialTitle);
        fragment.setArguments(args);
        return fragment;
    }

    public void setListener(OnDeleteConfirmListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogDeleteMaterialBinding.inflate(inflater, container, false);

        if (getArguments() != null) {
            materialTitle = getArguments().getString("materialTitle");
        }

        if (materialTitle != null && !materialTitle.isEmpty()) {
            binding.tvMessage.setText("Вы уверены, что хотите удалить \"" + materialTitle + "\" со Склада? Он останется доступен в общей библиотеке.");
        }

        binding.btnCancel.setOnClickListener(v -> dismiss());

        binding.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteConfirmed();
            dismiss();
        });

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
