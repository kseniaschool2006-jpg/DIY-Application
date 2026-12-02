package com.example.diyproject.ui.instruction;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.diyproject.R;
import com.example.diyproject.databinding.FragmentCategorySelectionBinding;
import com.example.diyproject.service.NetworkService;
import com.example.diyproject.service.classes.Category;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategorySelectionFragment extends Fragment {

    private CategoryAdapter adapter;
    private FragmentCategorySelectionBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCategorySelectionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupToolbar();

        ArrayList<String> preSelected = new ArrayList<>();
        if (getArguments() != null) {
            CategorySelectionFragmentArgs args = CategorySelectionFragmentArgs.fromBundle(getArguments());
            String[] preSelectedArray = args.getSelectedThemes();
            if (preSelectedArray != null) {
                Collections.addAll(preSelected, preSelectedArray);
            }
        }

        binding.recyclerViewCategories.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Загружаем список категорий из базы данных
        fetchCategoriesFromDatabase(preSelected);

        binding.btnSelect.setOnClickListener(v -> {
            if (adapter != null) {
                List<String> selected = adapter.getSelectedCategories();
                if (!selected.isEmpty()) {
                    Bundle result = new Bundle();
                    result.putStringArrayList("selectedThemes", new ArrayList<>(selected));
                    getParentFragmentManager().setFragmentResult("themeRequest", result);
                    NavHostFragment.findNavController(CategorySelectionFragment.this).popBackStack();
                } else {
                    Toast.makeText(requireContext(), "Выберите хотя бы одну тему", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void fetchCategoriesFromDatabase(ArrayList<String> preSelected) {
        NetworkService.getInstance().getApi().getAllCategories().enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    List<String> categoryNames = new ArrayList<>();
                    for (Category c : response.body()) {
                        if (c != null && c.getName() != null && !c.getName().trim().isEmpty()) {
                            categoryNames.add(c.getName());
                        }
                    }
                    updateAdapter(categoryNames, preSelected);
                } else {
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Не удалось загрузить категории из БД", Toast.LENGTH_SHORT).show();
                    }
                    updateAdapter(new ArrayList<>(), preSelected);
                }
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {
                if (isAdded()) {
                    Toast.makeText(requireContext(), "Ошибка соединения с БД: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
                updateAdapter(new ArrayList<>(), preSelected);
            }
        });
    }

    private void updateAdapter(List<String> categories, ArrayList<String> preSelected) {
        adapter = new CategoryAdapter(categories, preSelected);
        binding.recyclerViewCategories.setAdapter(adapter);
    }

    private void setupToolbar() {
        binding.customToolbar.tvToolbarTitle.setText("Выбор категории");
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
