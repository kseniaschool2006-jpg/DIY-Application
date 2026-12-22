package com.example.diyproject.profile;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.diyproject.databinding.BottomSheetSaveToAlbumBinding;
import com.example.diyproject.databinding.DialogAddAlbumBinding;
import com.example.diyproject.service.NetworkService;
import com.example.diyproject.service.SessionManager;
import com.example.diyproject.service.classes.Album;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SaveToAlbumBottomSheet extends BottomSheetDialogFragment {

    public interface OnSavedToAlbumListener {
        void onSavedToAlbum(Album album);
    }

    private static final String ARG_INSTRUCTION_ID = "instruction_id";

    private long instructionId = -1L;
    private long userId = -1L;
    private OnSavedToAlbumListener listener;
    private BottomSheetSaveToAlbumBinding binding;
    private SaveToAlbumAdapter adapter;
    private final List<Album> albumList = new ArrayList<>();

    public static SaveToAlbumBottomSheet newInstance(long instructionId) {
        SaveToAlbumBottomSheet fragment = new SaveToAlbumBottomSheet();
        Bundle args = new Bundle();
        args.putLong(ARG_INSTRUCTION_ID, instructionId);
        fragment.setArguments(args);
        return fragment;
    }

    public void setListener(OnSavedToAlbumListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = BottomSheetSaveToAlbumBinding.inflate(inflater, container, false);

        if (getArguments() != null) {
            instructionId = getArguments().getLong(ARG_INSTRUCTION_ID, -1L);
        }

        SessionManager sessionManager = new SessionManager(requireContext());
        userId = sessionManager.getUserId();
        if (userId == -1L) {
            userId = 1L;
        }

        binding.rvAlbums.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new SaveToAlbumAdapter(albumList, album -> addInstructionToAlbum(album));
        binding.rvAlbums.setAdapter(adapter);

        binding.btnAddAlbum.setOnClickListener(v -> showCreateAlbumDialog());

        loadUserAlbums();

        return binding.getRoot();
    }

    private void loadUserAlbums() {
        NetworkService.getInstance()
                .getApi()
                .getUserAlbums(userId)
                .enqueue(new Callback<List<Album>>() {
            @Override
            public void onResponse(@NonNull Call<List<Album>> call, @NonNull Response<List<Album>> response) {
                if (!isAdded() || binding == null) return;
                albumList.clear();
                if (response.isSuccessful() && response.body() != null) {
                    albumList.addAll(response.body());
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(@NonNull Call<List<Album>> call, @NonNull Throwable t) {
                if (!isAdded() || binding == null) return;
                Toast.makeText(requireContext(), "Не удалось загрузить альбомы", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addInstructionToAlbum(Album album) {
        if (instructionId == -1L) return;

        NetworkService.getInstance()
                .getApi()
                .addInstructionToAlbum(album.getId(), instructionId)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                        if (!isAdded()) return;
                        if (response.isSuccessful()) {
                            Toast.makeText(requireContext(), "Добавлено в альбом \"" + album.getName() + "\"", Toast.LENGTH_SHORT).show();
                            if (listener != null) {
                                listener.onSavedToAlbum(album);
                            }
                            dismiss();
                        } else {
                            Toast.makeText(requireContext(), "Ошибка при добавлении в альбом", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showCreateAlbumDialog() {
        DialogAddAlbumBinding dialogBinding = DialogAddAlbumBinding.inflate(getLayoutInflater());

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogBinding.getRoot())
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        dialogBinding.btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialogBinding.btnCreate.setOnClickListener(v -> {
            String name = dialogBinding.etAlbumName.getText().toString().trim();
            if (name.isEmpty()) {
                dialogBinding.tilAlbumName.setError("Введите название");
                return;
            }

            Album newAlbum = new Album();
            newAlbum.setName(name);

            NetworkService.getInstance()
                    .getApi()
                    .createAlbum(userId, newAlbum)
                    .enqueue(new Callback<Album>() {
                @Override
                public void onResponse(@NonNull Call<Album> call, @NonNull Response<Album> response) {
                    if (!isAdded()) return;
                    if (response.isSuccessful() && response.body() != null) {
                        Album created = response.body();
                        dialog.dismiss();
                        addInstructionToAlbum(created);
                    } else {
                        Toast.makeText(requireContext(), "Не удалось создать альбом", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Album> call, @NonNull Throwable t) {
                    if (!isAdded()) return;
                    Toast.makeText(requireContext(), "Ошибка сети при создании альбома", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
