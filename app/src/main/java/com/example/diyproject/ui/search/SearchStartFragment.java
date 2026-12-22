package com.example.diyproject.ui.search;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.diyproject.R;
import com.example.diyproject.service.NetworkService;
import com.example.diyproject.service.classes.Category;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchStartFragment extends Fragment {

    private SearchIdeaAdapter adapter;

    public SearchStartFragment() {
        super(R.layout.fragment_search_start);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.search_bar).setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_searchStart_to_searchHistory));

        RecyclerView rv = view.findViewById(R.id.rv_ideas);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 2));

        adapter = new SearchIdeaAdapter(idea -> {
            Bundle args = new Bundle();
            String str = idea.getTitle();
            args.putString("query", str);
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_searchStart_to_searchResult, args);
        });
        rv.setAdapter(adapter);

        loadIdeas();
    }

    private void loadIdeas() {
        NetworkService.getInstance().getApi()
                .getAllCategories()
                .enqueue(new Callback<List<Category>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<Category>> call,
                                           @NonNull Response<List<Category>> response) {
                        if (!isAdded()) return;

                        if (response.isSuccessful() && response.body() != null) {
                            List<SearchIdea> list = new ArrayList<>();
                            for (Category c : response.body()) {
                                list.add(new SearchIdea(
                                        c.getName(),
                                        getImageResForCategory(c.getName())
                                ));
                            }
                            adapter.setItems(list);
                        } else {
                            Toast.makeText(requireContext(),
                                    "Ошибка загрузки идей: " + response.code(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<Category>> call,
                                          @NonNull Throwable t) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(),
                                "Нет связи с сервером",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private int getImageResForCategory(String name) {
        switch (name) {
            case "Рукоделие":   return R.drawable.instruction_3;
            case "Ремонт":     return R.drawable.instruction_1;
            case "Сад и огород": return R.drawable.instruction_2;
            case "Кулинария":    return R.drawable.instruction_5;
            case "Поделки":  return R.drawable.instruction_7;
            case "Интерьер":  return R.drawable.instruction_10;
            case "Электроника":    return R.drawable.instruction_6;
            case "Разное": return R.drawable.instruction_4;
            default:          return R.drawable.instruction_1;
        }
    }
}