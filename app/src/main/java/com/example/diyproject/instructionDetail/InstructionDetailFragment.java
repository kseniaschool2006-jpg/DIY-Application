package com.example.diyproject.instructionDetail;

import android.net.Uri;
import android.os.Bundle;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.diyproject.R;
import com.example.diyproject.databinding.FragmentInstructionDetailBinding;
import com.example.diyproject.model.InstructionStepItem;
import com.example.diyproject.model.StepMediaItem;
import com.example.diyproject.service.NetworkService;
import com.example.diyproject.service.SessionManager;
import com.example.diyproject.service.classes.Category;
import com.example.diyproject.service.classes.Hashtag;
import com.example.diyproject.service.classes.Instruction;
import com.example.diyproject.service.classes.InstructionStep;
import com.example.diyproject.service.classes.Material;
import com.example.diyproject.profile.SaveToAlbumBottomSheet;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InstructionDetailFragment extends Fragment {
    public static final String ARG_INSTRUCTION_ID = "instruction_id";
    public static final String ARG_USER_ID = "user_id";
    public static final String ARG_AUTHOR_NAME = "author_name";

    private long authorId = -1L;
    private String authorName = "";
    private FragmentInstructionDetailBinding binding;
    private MaterialAdapter materialAdapter;
    private InstructionStepAdapter stepAdapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentInstructionDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupClicks();
        setupLists();

        if (getArguments() != null) {
            authorId = getArguments().getLong(ARG_USER_ID, -1L);
            authorName = getArguments().getString(ARG_AUTHOR_NAME, "");
        }

        long instructionId = getArguments() != null
                ? getArguments().getLong(ARG_INSTRUCTION_ID, -1L)
                : -1L;

        long albumId = getArguments() != null ? getArguments().getLong("album_id", -1L) : -1L;
        if (albumId == -1L) {
            binding.btnMore.setVisibility(View.GONE);
        } else {
            binding.btnMore.setVisibility(View.VISIBLE);
            binding.btnMore.setOnClickListener(v -> {
                ContextThemeWrapper wrapper = new ContextThemeWrapper(requireContext(), R.style.PopupMenuTheme);
                PopupMenu popupMenu = new PopupMenu(wrapper, v, Gravity.END);
                popupMenu.getMenu().add("Удалить инструкцию из альбома");
                popupMenu.setOnMenuItemClickListener(item -> {
                    long instId = getArguments() != null ? getArguments().getLong(ARG_INSTRUCTION_ID, -1L) : -1L;
                    if (albumId != -1L && instId != -1L) {
                        NetworkService.getInstance()
                                .getApi()
                                .removeInstructionFromAlbum(albumId, instId)
                                .enqueue(new Callback<ResponseBody>() {
                            @Override
                            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                                if (!isAdded()) return;
                                if (response.isSuccessful()) {
                                    Toast.makeText(requireContext(), "Инструкция удалена из альбома", Toast.LENGTH_SHORT).show();
                                    NavHostFragment.findNavController(InstructionDetailFragment.this).popBackStack();
                                } else {
                                    Toast.makeText(requireContext(), "Не удалось удалить из альбома", Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                                if (!isAdded()) return;
                                Toast.makeText(requireContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                    return true;
                });
                popupMenu.show();
            });
        }

        if (instructionId != -1L) {
            loadInstructionFromDatabase(instructionId);
        } else {
            Toast.makeText(requireContext(), "Инструкция не найдена", Toast.LENGTH_SHORT).show();
            NavHostFragment.findNavController(this).navigateUp();
        }
    }

    private void setupClicks() {
        binding.btnBack.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        binding.btnLike.setOnClickListener(v -> v.setSelected(!v.isSelected()));
        binding.btnBookmark.setOnClickListener(v -> {
            long instructionId = getArguments() != null ? getArguments().getLong(ARG_INSTRUCTION_ID, -1L) : -1L;
            if (instructionId != -1L) {
                SaveToAlbumBottomSheet bottomSheet = SaveToAlbumBottomSheet.newInstance(instructionId);
                bottomSheet.setListener(album -> binding.btnBookmark.setSelected(true));
                bottomSheet.show(getParentFragmentManager(), "SaveToAlbumBottomSheet");
            } else {
                v.setSelected(!v.isSelected());
            }
        });
        binding.boxAuthor.setOnClickListener(v -> openAuthorProfile(authorId, authorName));
    }

    private void setupLists() {
        materialAdapter = new MaterialAdapter((item, isChecked, position) -> {
            SessionManager sessionManager = new SessionManager(requireContext());
            long userId = sessionManager.getUserId();
            if (userId == -1L) userId = 1L;

        });
        binding.rvMaterials.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvMaterials.setAdapter(materialAdapter);

        stepAdapter = new InstructionStepAdapter((mediaItem, position) -> { });
        binding.rvSteps.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSteps.setAdapter(stepAdapter);
    }

    private void loadInstructionFromDatabase(long instructionId) {
        NetworkService.getInstance()
                .getApi()
                .getInstructionById(instructionId)
                .enqueue(new Callback<Instruction>() {
            @Override
            public void onResponse(@NonNull Call<Instruction> call, @NonNull Response<Instruction> response) {
                if (!isAdded() || binding == null) return;
                if (response.isSuccessful() && response.body() != null) {
                    Instruction inst = response.body();
                    bindInstructionData(inst);
                } else {
                    Toast.makeText(requireContext(), "Не удалось загрузить инструкцию", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Instruction> call, @NonNull Throwable t) {
                if (!isAdded() || binding == null) return;
                Toast.makeText(requireContext(), "Ошибка сети при загрузке инструкции", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindInstructionData(Instruction inst) {
        String dispAuthor = inst.getAuthorName() != null && !inst.getAuthorName().isEmpty()
                ? inst.getAuthorName()
                : (authorName != null && !authorName.isEmpty() ? authorName : "Автор");

        String avatarUri;
        if (inst.getAuthorPhotoUri() != null && !inst.getAuthorPhotoUri().isEmpty()) {
            avatarUri = inst.getAuthorPhotoUri();
        } else {
            avatarUri = Uri.parse("android.resource://" + requireContext().getPackageName() + "/" + R.drawable.profile_img).toString();
        }

        if (inst.getAuthorId() != null) {
            authorId = inst.getAuthorId();
        }
        authorName = dispAuthor;

        String mainPhotoUri = inst.getImageUri() != null ? inst.getImageUri() : "";
        String duration = inst.getTimeToComplete() != null ? inst.getTimeToComplete() : "";

        bindHeader(
                authorId,
                dispAuthor,
                avatarUri,
                mainPhotoUri,
                inst.getTitle() != null ? inst.getTitle() : "",
                inst.getDescription() != null ? inst.getDescription() : "",
                duration
        );

        List<String> categoryStrings = new ArrayList<>();
        if (inst.getCategories() != null) {
            for (Category c : inst.getCategories()) {
                if (c != null && c.getName() != null && !c.getName().trim().isEmpty()) {
                    categoryStrings.add(c.getName().trim());
                }
            }
        }
        bindCategories(categoryStrings);

        List<String> hashtagStrings = new ArrayList<>();
        if (inst.getHashtags() != null) {
            for (Hashtag h : inst.getHashtags()) {
                if (h != null && h.getName() != null && !h.getName().trim().isEmpty()) {
                    hashtagStrings.add(h.getName());
                }
            }
        }
        bindHashtags(hashtagStrings);

        if (inst.getMaterials() != null) {
            SessionManager sessionManager = new SessionManager(requireContext());
            long userId = sessionManager.getUserId();
            if (userId == -1L) userId = 1L;

            NetworkService.getInstance().getApi().getUserMaterials(userId).enqueue(new Callback<List<Material>>() {
                @Override
                public void onResponse(@NonNull Call<List<Material>> call, @NonNull Response<List<Material>> response) {
                    if (!isAdded() || binding == null) return;
                    List<Material> userMaterials = response.body();
                    Set<Long> userMaterialIds = new HashSet<>();
                    Set<String> userMaterialTitles = new HashSet<>();
                    if (userMaterials != null) {
                        for (Material um : userMaterials) {
                            if (um != null) {
                                if (um.getId() != null) userMaterialIds.add(um.getId());
                                if (um.getTitle() != null) userMaterialTitles.add(um.getTitle().trim().toLowerCase());
                            }
                        }
                    }

                    for (Material mat : inst.getMaterials()) {
                        if (mat != null) {
                            boolean inStock = (mat.getId() != null && userMaterialIds.contains(mat.getId()))
                                    || (mat.getTitle() != null && userMaterialTitles.contains(mat.getTitle().trim().toLowerCase()));
                            mat.setInStock(inStock);
                        }
                    }
                    bindMaterials(inst.getMaterials());
                }

                @Override
                public void onFailure(@NonNull Call<List<Material>> call, @NonNull Throwable t) {
                    if (!isAdded() || binding == null) return;
                    bindMaterials(inst.getMaterials());
                }
            });
        } else {
            bindMaterials(new ArrayList<>());
        }

        List<InstructionStepItem> stepItems = new ArrayList<>();
        if (inst.getSteps() != null) {
            int num = 1;
            for (InstructionStep s : inst.getSteps()) {
                if (s == null) continue;
                int stepNo = s.getStepNumber() != null ? s.getStepNumber() : num;
                List<StepMediaItem> mediaList = new ArrayList<>();
                if (s.getImageUri() != null && !s.getImageUri().trim().isEmpty()) {
                    mediaList.add(new StepMediaItem(s.getImageUri(), StepMediaItem.TYPE_IMAGE, 0));
                }
                stepItems.add(new InstructionStepItem(
                        stepNo,
                        s.getTitle() != null ? s.getTitle() : "",
                        s.getDescription() != null ? s.getDescription() : "",
                        mediaList
                ));
                num++;
            }
        }
        bindSteps(stepItems);
    }

    public void bindHeader(long authorId,
                           String authorName,
                           String avatarUri,
                           String mainPhotoUri,
                           String title,
                           String description,
                           String duration) {
        this.authorId = authorId;
        this.authorName = authorName;
        binding.tvAuthorName.setText(authorName);
        binding.tvTitle.setText(title);
        binding.tvDescription.setText(description);

        if (duration == null || duration.trim().isEmpty()) {
            binding.chipDuration.setVisibility(View.GONE);
        } else {
            binding.chipDuration.setVisibility(View.VISIBLE);
            binding.chipDuration.setText(duration);
        }

        Glide.with(this)
                .load(avatarUri)
                .placeholder(R.drawable.profile_img)
                .error(R.drawable.profile_img)
                .centerCrop()
                .into(binding.ivAuthorAvatar);

        if (mainPhotoUri != null && !mainPhotoUri.trim().isEmpty()) {
            Glide.with(this)
                    .load(mainPhotoUri)
                    .placeholder(R.drawable.post_image)
                    .error(R.drawable.post_image)
                    .centerCrop()
                    .into(binding.ivItemPhoto);
        } else {
            binding.ivItemPhoto.setImageResource(R.drawable.post_image);
        }
    }

    public void bindCategories(List<String> categories) {
        binding.chipGroupCategories.removeAllViews();

        if (categories == null || categories.isEmpty()) {
            binding.chipGroupCategories.setVisibility(View.GONE);
            return;
        }

        binding.chipGroupCategories.setVisibility(View.VISIBLE);
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (String cat : categories) {
            if (cat == null || cat.trim().isEmpty()) continue;

            Chip chip = (Chip) inflater.inflate(
                    R.layout.item_chip_category,
                    binding.chipGroupCategories,
                    false
            );
            chip.setText(cat.trim());
            binding.chipGroupCategories.addView(chip);
        }
    }

    public void bindHashtags(List<String> hashtags) {
        binding.chipGroupHashtags.removeAllViews();

        if (hashtags == null || hashtags.isEmpty()) {
            binding.chipGroupHashtags.setVisibility(View.GONE);
            return;
        }

        binding.chipGroupHashtags.setVisibility(View.VISIBLE);
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (String tag : hashtags) {
            if (tag == null) continue;
            String cleanTag = tag.replace("#", "").trim();
            if (cleanTag.isEmpty()) continue;

            TextView tagView = (TextView) inflater.inflate(
                    R.layout.item_hashtag,
                    binding.chipGroupHashtags,
                    false
            );
            tagView.setText(getString(R.string.tag_hash_format, cleanTag));
            binding.chipGroupHashtags.addView(tagView);
        }
    }

    public void bindMaterials(List<Material> materials) {
        materialAdapter.setItems(materials);
    }

    public void bindSteps(List<InstructionStepItem> steps) {
        stepAdapter.setSteps(steps);
    }

    private void openAuthorProfile(long targetAuthorId, String targetAuthorName) {
        Bundle args = new Bundle();
        args.putLong(ARG_USER_ID, targetAuthorId);
        args.putString(ARG_AUTHOR_NAME, targetAuthorName);

        NavHostFragment.findNavController(this)
                .navigate(R.id.action_instructionDetailFragment_to_userAccountFragment, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
