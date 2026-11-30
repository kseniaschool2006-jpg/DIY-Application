package com.example.diyproject.ui.storage;

import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.UnderlineSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.diyproject.R;
import com.example.diyproject.databinding.FragmentNewMaterial1Binding;
import com.example.diyproject.service.NetworkService;
import com.example.diyproject.service.classes.Material;
import com.google.android.material.card.MaterialCardView;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewMaterialFragment1 extends Fragment {

    private FragmentNewMaterial1Binding binding;
    private MaterialAdapter adapter;

    // Выбор фото из Галереи
    private final ActivityResultLauncher<PickVisualMediaRequest> pickGalleryLauncher =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    NewMaterialFragment1Directions.ActionNewMaterialFragment1ToEditMaterialFragment action =
                            NewMaterialFragment1Directions.actionNewMaterialFragment1ToEditMaterialFragment();
                    action.setMaterialImageUriString(uri.toString());
                    NavHostFragment.findNavController(NewMaterialFragment1.this).navigate(action);
                }
            });

    // Съемка фото на Камеру
    private final ActivityResultLauncher<Void> takeCameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) {
                    try {
                        File file = new File(requireContext().getCacheDir(), "camera_material_" + System.currentTimeMillis() + ".jpg");
                        FileOutputStream out = new FileOutputStream(file);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
                        out.flush();
                        out.close();
                        Uri imageUri = Uri.fromFile(file);

                        NewMaterialFragment1Directions.ActionNewMaterialFragment1ToEditMaterialFragment action =
                                NewMaterialFragment1Directions.actionNewMaterialFragment1ToEditMaterialFragment();
                        action.setMaterialImageUriString(imageUri.toString());
                        NavHostFragment.findNavController(NewMaterialFragment1.this).navigate(action);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentNewMaterial1Binding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupCard(binding.cardGallery.getRoot(), R.drawable.ic_gallery, "Галерея", true);
        setupCard(binding.cardCamera.getRoot(), R.drawable.ic_camera, "Камера", false);

        binding.cardGallery.getRoot().setOnClickListener(v -> {
            pickGalleryLauncher.launch(new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build());
        });

        binding.cardCamera.getRoot().setOnClickListener(v -> {
            takeCameraLauncher.launch(null);
        });

        setupToolbar();

        binding.recyclerViewLibrary.setLayoutManager(new LinearLayoutManager(requireContext()));

        fetchLibraryMaterials("");

        binding.etSearchLibrary.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                fetchLibraryMaterials(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        String text = "Посмотреть все";
        SpannableString spannable = new SpannableString(text);
        spannable.setSpan(new UnderlineSpan(), 0, text.length(), 0);
        binding.tvSeeAll.setText(spannable);

        binding.tvSeeAll.setOnClickListener(v -> {
            NewMaterialFragment1Directions.ActionNewMaterialFragment1ToMaterialSelectionFragment action =
                    NewMaterialFragment1Directions.actionNewMaterialFragment1ToMaterialSelectionFragment();
            action.setScreenTitle("Библиотека материалов");
            action.setShowSettings(true);
            action.setShowCheckBox(false);

            NavHostFragment.findNavController(NewMaterialFragment1.this).navigate(action);
        });
    }

    private void fetchLibraryMaterials(String query) {
        Call<List<Material>> call;
        if (query == null || query.trim().isEmpty()) {
            call = NetworkService.getInstance().getApi().getAllMaterials();
        } else {
            String cleanQuery = query.replace("#", "").trim();
            call = NetworkService.getInstance().getApi().searchMaterials(cleanQuery);
        }

        call.enqueue(new Callback<List<Material>>() {
            @Override
            public void onResponse(Call<List<Material>> call, Response<List<Material>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    List<Material> materials = response.body();
                    List<Material> preview = materials.size() > 3 ? materials.subList(0, 3) : materials;
                    updateAdapter(preview);
                } else {
                    useFallbackLibraryMaterials(query);
                }
            }

            @Override
            public void onFailure(Call<List<Material>> call, Throwable t) {
                useFallbackLibraryMaterials(query);
            }
        });
    }

    private void useFallbackLibraryMaterials(String query) {
        List<Material> libraryMaterials = new ArrayList<>();
        libraryMaterials.add(new Material("Нитки", "черные", "шитье"));
        libraryMaterials.add(new Material("Гвозди", "3см, тонкие", "ремонт"));
        libraryMaterials.add(new Material("Пряжа", "Зеленая пряжа", "вязание"));

        if (query != null && !query.trim().isEmpty()) {
            String cleanQuery = query.replace("#", "").toLowerCase().trim();
            List<Material> filtered = new ArrayList<>();
            for (Material item : libraryMaterials) {
                boolean matchTitle = item.getTitle() != null && item.getTitle().toLowerCase().contains(cleanQuery);
                boolean matchDesc = item.getDescription() != null && item.getDescription().toLowerCase().contains(cleanQuery);
                boolean matchTag = item.getTag() != null && item.getTag().toLowerCase().contains(cleanQuery);
                if (matchTitle || matchDesc || matchTag) {
                    filtered.add(item);
                }
            }
            updateAdapter(filtered);
        } else {
            updateAdapter(libraryMaterials);
        }
    }

    private void updateAdapter(List<Material> materials) {
        adapter = new MaterialAdapter(materials, true, false, new MaterialAdapter.OnMaterialClickListener() {
            @Override
            public void onCardClick(Material item) {
                Bundle result = new Bundle();
                result.putSerializable("materialItem", item);
                getParentFragmentManager().setFragmentResult("addMaterialToStorage", result);

                NavController navController = NavHostFragment.findNavController(NewMaterialFragment1.this);
                if (!navController.popBackStack(R.id.storageFragmentMain, false)) {
                    navController.navigate(R.id.action_newMaterialFragment1_to_storageFragmentMain);
                }
            }

            @Override
            public void onSettingsClick(Material item) {
                NewMaterialFragment1Directions.ActionNewMaterialFragment1ToEditMaterialFragment action =
                        NewMaterialFragment1Directions.actionNewMaterialFragment1ToEditMaterialFragment();
                action.setMaterialTitle(item.getTitle());
                action.setMaterialDescription(item.getDescription());
                action.setMaterialTag(item.getTag());
                action.setMaterialImageUriString(item.getImageUri());

                NavHostFragment.findNavController(NewMaterialFragment1.this).navigate(action);
            }
        });
        binding.recyclerViewLibrary.setAdapter(adapter);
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

    private void setupToolbar() {
        binding.customToolbar.tvToolbarTitle.setText("Добавить материал");
        binding.customToolbar.btnLeftAction.setImageResource(R.drawable.ic_close);
        binding.customToolbar.btnLeftAction.setOnClickListener(v -> {
            requireActivity().getOnBackPressedDispatcher().onBackPressed();
        });

        binding.customToolbar.btnRightAction.setVisibility(View.VISIBLE);
        binding.customToolbar.btnRightAction.setImageResource(R.drawable.ic_question);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
