package com.example.diyproject.profile;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;

import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.Toast;

import com.example.diyproject.R;
import com.example.diyproject.databinding.DialogDeleteAlbumBinding;
import com.example.diyproject.databinding.FragmentAlbumDetailBinding;
import com.example.diyproject.instructionDetail.InstructionDetailFragment;
import com.example.diyproject.model.AlbumInstructionItem;
import com.example.diyproject.service.NetworkService;
import com.example.diyproject.service.classes.Instruction;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AlbumDetailFragment extends Fragment {

    private static final String ARG_ALBUM_ID = "album_id";
    private static final String ARG_ALBUM_TITLE = "album_title";
    private static final String ARG_ALBUM_COUNT = "album_count";

    private FragmentAlbumDetailBinding binding;

    private long albumId = -1L;
    private String albumTitle = "Альбом";
    private int albumCount = 0;

    private final List<AlbumInstructionItem> albumInstructions = new ArrayList<>();
    private AlbumInstructionsAdapter adapter;

    @Override
    public View onCreateView( LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAlbumDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated( View view,  Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            albumId = getArguments().getLong(ARG_ALBUM_ID, -1L);
            albumTitle = getArguments().getString(ARG_ALBUM_TITLE, "Альбом");
            albumCount = getArguments().getInt(ARG_ALBUM_COUNT, 0);
        }

        binding.topBar.tvTopBarTitle.setText(albumTitle);
        binding.tvInstructionsCount.setText(albumCount + " инструкций");

        binding.topBar.btnBack.setOnClickListener(v ->
                Navigation.findNavController(requireActivity(), R.id.nav_host_fragment).navigateUp()
        );

        binding.topBar.btnShare.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Альбом: " + albumTitle);
            startActivity(Intent.createChooser(shareIntent, "Поделиться альбомом"));
        });

        binding.topBar.btnMore.setOnClickListener(v -> {
            ContextThemeWrapper wrapper = new ContextThemeWrapper(requireContext(), R.style.PopupMenuTheme);
            PopupMenu popupMenu = new PopupMenu(wrapper, v, Gravity.END);
            popupMenu.getMenu().add("Удалить альбом");
            popupMenu.setOnMenuItemClickListener(item -> {
                showDeleteDialog();
                return true;
            });
            popupMenu.show();
        });

        binding.rvAlbumInstructions.setLayoutManager(new GridLayoutManager(requireContext(), 2));

        int spacingInDp = 10;
        int spacingInPx = Math.round(spacingInDp * getResources().getDisplayMetrics().density);
        binding.rvAlbumInstructions.addItemDecoration(new GridSpacingItemDecoration(2, spacingInPx, false));

        adapter = new AlbumInstructionsAdapter(albumInstructions, item -> {
            Bundle args = new Bundle();
            args.putLong(InstructionDetailFragment.ARG_INSTRUCTION_ID, item.id);
            args.putLong("album_id", albumId);
            NavHostFragment.findNavController(this)
                    .navigate(R.id.instructionDetailFragment, args);
        });

        binding.rvAlbumInstructions.setAdapter(adapter);

        loadAlbumInstructions();
    }

    private void showDeleteDialog() {
        DialogDeleteAlbumBinding dialogBinding =
                DialogDeleteAlbumBinding.inflate(getLayoutInflater());

        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        dialog.setContentView(dialogBinding.getRoot());

        dialogBinding.btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.btnDelete.setOnClickListener(v -> {
            dialog.dismiss();
            deleteAlbumOnServer();
        });

        dialog.show();
    }
    private void deleteAlbumOnServer() {
        if (albumId == -1L) return;

        NetworkService.getInstance()
                .getApi()
                .deleteAlbum(albumId)
                .enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (!isAdded()) return;
                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(), "Альбом удален", Toast.LENGTH_SHORT).show();
                    NavHostFragment.findNavController(AlbumDetailFragment.this).popBackStack();
                } else {
                    Toast.makeText(requireContext(), "Не удалось удалить альбом", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Ошибка сети при удалении", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadAlbumInstructions() {
        if (albumId == -1L) return;

        NetworkService.getInstance()
                .getApi()
                .getAlbumInstructions(albumId)
                .enqueue(new Callback<List<Instruction>>() {
            @Override
            public void onResponse(@NonNull Call<List<Instruction>> call, @NonNull Response<List<Instruction>> response) {
                if (!isAdded() || binding == null) return;
                albumInstructions.clear();

                if (response.isSuccessful() && response.body() != null) {
                    List<Instruction> list = response.body();
                    for (Instruction inst : list) {
                        albumInstructions.add(new AlbumInstructionItem(
                                inst.getId() != null ? inst.getId() : 0L,
                                inst.getTitle() != null ? inst.getTitle() : "",
                                inst.getImageUri()
                        ));
                    }
                    binding.tvInstructionsCount.setText(albumInstructions.size() + " инструкций");
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(@NonNull Call<List<Instruction>> call, @NonNull Throwable t) {
                if (!isAdded() || binding == null) return;
                Toast.makeText(requireContext(), "Не удалось загрузить инструкции альбома", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
