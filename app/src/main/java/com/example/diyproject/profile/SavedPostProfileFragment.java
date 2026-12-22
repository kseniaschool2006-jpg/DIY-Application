package com.example.diyproject.profile;

import android.app.AlertDialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.diyproject.R;
import com.example.diyproject.databinding.DialogAddAlbumBinding;
import com.example.diyproject.databinding.FragmentSavedPostProfileBinding;
import com.example.diyproject.model.AlbumItemProfile;
import com.example.diyproject.service.NetworkService;
import com.example.diyproject.service.SessionManager;
import com.example.diyproject.service.classes.Album;
import com.example.diyproject.service.classes.Instruction;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class SavedPostProfileFragment extends Fragment {

    private FragmentSavedPostProfileBinding binding;
    private final List<AlbumItemProfile> albumList = new ArrayList<>();
    private SavedPostAdapter adapter;
    private long userId;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentSavedPostProfileBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        RecyclerView recyclerView = binding.recyclerView;
        recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 2));

        int spacingInDp = 10;
        int spacingInPx = Math.round(spacingInDp * getResources().getDisplayMetrics().density);
        binding.recyclerView.addItemDecoration(new GridSpacingItemDecoration(2, spacingInPx, false));

        adapter = new SavedPostAdapter(albumList, new SavedPostAdapter.OnAlbumClickListener() {
            @Override
            public void onAlbumClick(AlbumItemProfile album) {
                Bundle args = new Bundle();
                args.putLong("album_id", album.id);
                args.putString("album_title", album.title);
                args.putInt("album_count", album.count);

                Navigation.findNavController(requireActivity(), R.id.nav_host_fragment)
                        .navigate(R.id.action_profileFragment_to_albumDetailFragment, args);
            }

            @Override
            public void onAddClick() {
                showAddAlbumDialog();
            }
        });

        binding.recyclerView.setAdapter(adapter);

        SessionManager sessionManager = new SessionManager(requireContext());
        userId = sessionManager.getUserId();
        if (userId == -1L) {
            userId = 1L;
        }

        loadAlbums();

        return view;
    }

    private void loadAlbums() {
        NetworkService.getInstance()
                .getApi()
                .getUserAlbums(userId)
                .enqueue(new Callback<List<Album>>() {
            @Override
            public void onResponse(@NonNull Call<List<Album>> call, @NonNull Response<List<Album>> response) {
                if (!isAdded() || binding == null) return;
                albumList.clear();

                if (response.isSuccessful() && response.body() != null) {
                    for (Album album : response.body()) {
                        int count = album.getInstructions() != null ? album.getInstructions().size() : 0;
                        String cover1 = null, cover2 = null, cover3 = null;
                        if (album.getInstructions() != null) {
                            List<Instruction> insts = album.getInstructions();
                            if (insts.size() > 0 && insts.get(0) != null) cover1 = insts.get(0).getImageUri();
                            if (insts.size() > 1 && insts.get(1) != null) cover2 = insts.get(1).getImageUri();
                            if (insts.size() > 2 && insts.get(2) != null) cover3 = insts.get(2).getImageUri();
                        }
                        albumList.add(new AlbumItemProfile(
                                album.getId() != null ? album.getId() : 0L,
                                album.getName() != null ? album.getName() : "Альбом",
                                count,
                                cover1, cover2, cover3
                        ));
                    }
                }
                albumList.add(new AlbumItemProfile(true));
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(@NonNull Call<List<Album>> call, @NonNull Throwable t) {
                if (!isAdded() || binding == null) return;
                albumList.clear();
                albumList.add(new AlbumItemProfile(true));
                adapter.notifyDataSetChanged();
            }
        });
    }

    private void showAddAlbumDialog() {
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
                    if (response.isSuccessful()) {
                        Toast.makeText(requireContext(), "Альбом создан", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        loadAlbums();
                    } else {
                        Toast.makeText(requireContext(), "Ошибка при создании альбома", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Album> call, @NonNull Throwable t) {
                    if (!isAdded()) return;
                    Toast.makeText(requireContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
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
