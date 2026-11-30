package com.example.diyproject.ui.storage;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.diyproject.R;
import com.example.diyproject.databinding.FragmentMaterialSelectionBinding;
import com.example.diyproject.service.NetworkService;
import com.example.diyproject.service.classes.Material;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MaterialSelectionFragment extends Fragment {

    private MaterialAdapter adapter;
    private FragmentMaterialSelectionBinding binding;
    private String screenTitle = "Выбор материалов";
    private boolean showSettings = false;
    private boolean showCheckBox = true;
    private final ArrayList<String> preSelected = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentMaterialSelectionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            MaterialSelectionFragmentArgs args = MaterialSelectionFragmentArgs.fromBundle(getArguments());
            String[] preSelectedArray = args.getSelectedMaterials();
            if (preSelectedArray != null) {
                Collections.addAll(preSelected, preSelectedArray);
            }
            if (args.getScreenTitle() != null) {
                screenTitle = args.getScreenTitle();
            }
            showSettings = args.getShowSettings();
            showCheckBox = args.getShowCheckBox();
        }

        setupToolbar();

        binding.recyclerViewMaterials.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Загрузка материалов из сервиса/БД
        fetchAllMaterials("");

        // Обработка ввода в поисковую строку
        binding.etSearchMaterials.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                fetchAllMaterials(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        if (!showCheckBox) {
            binding.btnSelect.setVisibility(View.GONE);
        } else {
            binding.btnSelect.setVisibility(View.VISIBLE);
            binding.btnSelect.setOnClickListener(v -> {
                if (adapter != null) {
                    List<Material> selected = adapter.getSelectedItems();
                    if (!selected.isEmpty()) {
                        ArrayList<String> titles = new ArrayList<>();
                        ArrayList<Material> selectedList = new ArrayList<>(selected);
                        for (Material m : selected) {
                            titles.add(m.getTitle());
                        }

                        Bundle result = new Bundle();
                        result.putStringArrayList("selectedMaterials", titles);
                        result.putSerializable("selectedMaterialsList", selectedList);
                        getParentFragmentManager().setFragmentResult("materialRequest", result);

                        NavHostFragment.findNavController(MaterialSelectionFragment.this).popBackStack();
                    } else {
                        Toast.makeText(requireContext(), "Выберите хотя бы один материал", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    private void fetchAllMaterials(String query) {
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
                    updateAdapter(response.body());
                } else {
                    useFallbackMaterials(query);
                }
            }

            @Override
            public void onFailure(Call<List<Material>> call, Throwable t) {
                useFallbackMaterials(query);
            }
        });
    }

    private void useFallbackMaterials(String query) {
        List<Material> materials = new ArrayList<>();
        materials.add(new Material("Пряжа", "Зеленая, 4мм", "вязание"));
        materials.add(new Material("Гвозди", "5см, тонкие", "ремонт"));
        materials.add(new Material("Нитки", "Белые, хлопок", "шитье"));
        materials.add(new Material("Бисер", "Мелкий, красный", "рукоделие"));
        materials.add(new Material("Крючок", "3мм", "вязание"));

        if (query != null && !query.trim().isEmpty()) {
            String cleanQuery = query.replace("#", "").toLowerCase().trim();
            List<Material> filtered = new ArrayList<>();
            for (Material item : materials) {
                boolean matchTitle = item.getTitle() != null && item.getTitle().toLowerCase().contains(cleanQuery);
                boolean matchDesc = item.getDescription() != null && item.getDescription().toLowerCase().contains(cleanQuery);
                boolean matchTag = item.getTag() != null && item.getTag().toLowerCase().contains(cleanQuery);
                if (matchTitle || matchDesc || matchTag) {
                    filtered.add(item);
                }
            }
            updateAdapter(filtered);
        } else {
            updateAdapter(materials);
        }
    }

    private void updateAdapter(List<Material> materials) {
        adapter = new MaterialAdapter(materials, showSettings, showCheckBox, preSelected, new MaterialAdapter.OnMaterialClickListener() {
            @Override
            public void onCardClick(Material item) {
                if (showSettings) {
                    Bundle result = new Bundle();
                    result.putSerializable("materialItem", item);
                    getParentFragmentManager().setFragmentResult("addMaterialToStorage", result);

                    NavController navController = NavHostFragment.findNavController(MaterialSelectionFragment.this);
                    if (!navController.popBackStack(R.id.storageFragmentMain, false)) {
                        navController.navigate(R.id.action_materialSelectionFragment_to_storageFragmentMain);
                    }
                }
            }

            @Override
            public void onSettingsClick(Material item) {
                MaterialSelectionFragmentDirections.ActionMaterialSelectionFragmentToEditMaterialFragment action =
                        MaterialSelectionFragmentDirections.actionMaterialSelectionFragmentToEditMaterialFragment();
                action.setMaterialTitle(item.getTitle());
                action.setMaterialDescription(item.getDescription());
                action.setMaterialTag(item.getTag());
                action.setMaterialImageUriString(item.getImageUri());

                NavHostFragment.findNavController(MaterialSelectionFragment.this).navigate(action);
            }
        });
        binding.recyclerViewMaterials.setAdapter(adapter);
    }

    private void setupToolbar() {
        binding.customToolbar.tvToolbarTitle.setText(screenTitle);
        binding.customToolbar.btnLeftAction.setImageResource(R.drawable.ic_arrow_back);
        binding.customToolbar.btnLeftAction.setOnClickListener(v -> {
            NavHostFragment.findNavController(this).popBackStack();
        });
        binding.customToolbar.btnRightAction.setVisibility(View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
