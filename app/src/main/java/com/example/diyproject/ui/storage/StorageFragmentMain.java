package com.example.diyproject.ui.storage;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.diyproject.R;
import com.example.diyproject.databinding.FragmentStorageMainBinding;
import com.example.diyproject.service.NetworkService;
import com.example.diyproject.service.SessionManager;
import com.example.diyproject.service.classes.Category;
import com.example.diyproject.service.classes.Material;
import com.example.diyproject.ui.common.DeleteConfirmationBottomSheet;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StorageFragmentMain extends Fragment {

    private FragmentStorageMainBinding binding;
    private MaterialAdapter adapter;
    private StorageViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentStorageMainBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(StorageViewModel.class);

        setupRecyclerView();
        loadCategoriesFromDatabase();
        fetchAllMaterialsFromDatabase();

        getParentFragmentManager().setFragmentResultListener("addMaterialToStorage", getViewLifecycleOwner(), (requestKey, result) -> {
            Material newItem = (Material) result.getSerializable("materialItem");
            if (newItem != null) {
                viewModel.addMaterial(newItem);
            }
            fetchAllMaterialsFromDatabase();
            loadCategoriesFromDatabase();
        });

        getParentFragmentManager().setFragmentResultListener("editMaterialSaveRequest", getViewLifecycleOwner(), (requestKey, result) -> {
            int position = result.getInt("position", -1);
            Material savedItem = (Material) result.getSerializable("materialItem");

            if (savedItem != null) {
                List<Material> currentList = viewModel.getMaterials().getValue();
                if (currentList != null && position >= 0 && position < currentList.size()) {
                    viewModel.updateMaterial(position, savedItem);
                } else {
                    viewModel.addMaterial(savedItem);
                }
            }

            fetchAllMaterialsFromDatabase();
            loadCategoriesFromDatabase();
        });

        binding.fabMain.setOnClickListener(v -> {
            NavController navController = NavHostFragment.findNavController(StorageFragmentMain.this);
            navController.navigate(R.id.action_storageFragmentMain_to_newMaterialFragment1);
        });
    }

    private void fetchAllMaterialsFromDatabase() {
        NetworkService.getInstance().getApi()
                .getUserMaterials(new SessionManager(requireContext()).getUserId())
                .enqueue(new Callback<List<Material>>() {
                    @Override
                    public void onResponse(Call<List<Material>> call, Response<List<Material>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            viewModel.setMaterials(response.body());
                        } else {
                            if (isAdded()) {
                                Toast.makeText(requireContext(), "Не удалось загрузить материалы из БД", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Material>> call, Throwable t) {
                        if (isAdded()) {
                            Toast.makeText(requireContext(), "Ошибка подключения к БД: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void loadCategoriesFromDatabase() {
        NetworkService.getInstance().getApi()
                .getUserCategoriesWithMaterials(new SessionManager(requireContext()).getUserId())
                .enqueue(new Callback<List<Category>>() {
                    @Override
                    public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            setupTabs(response.body());
                        } else {
                            setupTabs(new ArrayList<>());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Category>> call, Throwable t) {
                        setupTabs(new ArrayList<>());
                    }
                });
    }

    private void setupTabs(List<Category> categories) {
        binding.tabLayout.removeAllTabs();

        TabLayout.Tab allTab = binding.tabLayout.newTab();
        allTab.setText("Все");
        binding.tabLayout.addTab(allTab);

        for (Category category : categories) {
            TabLayout.Tab tab = binding.tabLayout.newTab();
            tab.setText(category.getName());
            tab.setTag(category.getId());
            binding.tabLayout.addTab(tab);
        }

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    fetchAllMaterialsFromDatabase();
                } else {
                    Long categoryId = (Long) tab.getTag();
                    if (categoryId != null) {
                        fetchUserMaterialsByCategory(categoryId);
                    }
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void fetchUserMaterialsByCategory(Long categoryId) {
        NetworkService.getInstance().getApi()
                .getUserMaterialsByCategory(new SessionManager(requireContext()).getUserId(), categoryId)
                .enqueue(new Callback<List<Material>>() {
                    @Override
                    public void onResponse(Call<List<Material>> call, Response<List<Material>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            viewModel.setMaterials(response.body());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Material>> call, Throwable t) {
                        if (isAdded()) {
                            Toast.makeText(requireContext(), "Ошибка загрузки категории из БД", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void setupRecyclerView() {
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        viewModel.getMaterials().observe(getViewLifecycleOwner(), materials -> {
            if (materials != null) {
                adapter = new MaterialAdapter(materials, true, true, false, new MaterialAdapter.OnMaterialClickListener() {
                    @Override
                    public void onCardClick(Material item) {}

                    @Override
                    public void onDeleteClick(Material item) {
                        showDeleteConfirmationDialog(item);
                    }

                    @Override
                    public void onSettingsClick(Material item) {
                        int index = materials.indexOf(item);
                        StorageFragmentMainDirections.ActionStorageFragmentMainToEditMaterialFragment action =
                                StorageFragmentMainDirections.actionStorageFragmentMainToEditMaterialFragment();
                        action.setMaterialId(item.getId() != null ? item.getId() : -1L);
                        action.setMaterialTitle(item.getTitle());
                        action.setMaterialDescription(item.getDescription());
                        action.setMaterialTag(item.getTag());
                        action.setMaterialImageUriString(item.getImageUri());
                        action.setMaterialPosition(index);

                        if (item.getCategories() != null && !item.getCategories().isEmpty()) {
                            List<String> names = new ArrayList<>();
                            for (Category c : item.getCategories()) {
                                if (c != null && c.getName() != null) {
                                    names.add(c.getName());
                                }
                            }
                            if (!names.isEmpty()) {
                                action.setMaterialCategories(names.toArray(new String[0]));
                            }
                        }

                        NavHostFragment.findNavController(StorageFragmentMain.this).navigate(action);
                    }
                });
                binding.recyclerView.setAdapter(adapter);
            }
        });
    }

    private void showDeleteConfirmationDialog(Material item) {
        DeleteConfirmationBottomSheet bottomSheet =
                DeleteConfirmationBottomSheet.newInstance(item.getTitle());
        bottomSheet.setListener(() -> {
            if (item.getId() != null) {
                NetworkService.getInstance().getApi()
                        .removeMaterialFromUser(new SessionManager(requireContext()).getUserId(), item.getId())
                        .enqueue(new Callback<ResponseBody>() {
                            @Override
                            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                                if (response.isSuccessful()) {
                                    Toast.makeText(requireContext(), "Материал удален со Склада", Toast.LENGTH_SHORT).show();
                                    List<Material> current = viewModel.getMaterials().getValue();
                                    if (current != null) {
                                        List<Material> updated = new ArrayList<>(current);
                                        updated.remove(item);
                                        viewModel.setMaterials(updated);
                                    }
                                } else {
                                    Toast.makeText(requireContext(), "Ошибка при удалении: " + response.code(), Toast.LENGTH_SHORT).show();
                                }
                                fetchAllMaterialsFromDatabase();
                                loadCategoriesFromDatabase();
                            }

                            @Override
                            public void onFailure(Call<ResponseBody> call, Throwable t) {
                                Toast.makeText(requireContext(), "Ошибка связи с БД: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
            } else {
                List<Material> current = viewModel.getMaterials().getValue();
                if (current != null) {
                    List<Material> updated = new ArrayList<>(current);
                    updated.remove(item);
                    viewModel.setMaterials(updated);
                }
            }
        });
        bottomSheet.show(getParentFragmentManager(), "DeleteConfirmationBottomSheet");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
