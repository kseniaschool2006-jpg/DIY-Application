package com.example.diyproject.ui.search;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.example.diyproject.R;
import com.example.diyproject.instructionDetail.InstructionDetailFragment;
import com.example.diyproject.service.NetworkService;
import com.example.diyproject.service.classes.Instruction;
import com.example.diyproject.ui.home.InstructionHome;
import com.example.diyproject.ui.home.InstructionHomeAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchResultFragment extends Fragment {

    private String query = "";
    private InstructionHomeAdapter adapter;
    private TextView tvEmpty;
    public SearchResultFragment() {
        super(R.layout.fragment_search_result);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = getArguments();
        if (args != null) {
            query = args.getString("query", "");
        }

        TextView tvQuery = view.findViewById(R.id.tv_query);
        tvEmpty = view.findViewById(R.id.tv);
        tvQuery.setText(query);

        tvQuery.setOnClickListener(v -> {
            Bundle out = new Bundle();
            out.putString("query", query);
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_searchResult_to_searchHistory, out);
        });

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack());

        RecyclerView rv = view.findViewById(R.id.rv_results);
        rv.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        adapter = new InstructionHomeAdapter(instruction -> {
            Bundle navArgs = new Bundle();
            navArgs.putLong(InstructionDetailFragment.ARG_INSTRUCTION_ID, instruction.getId());
            NavHostFragment.findNavController(this)
                    .navigate(R.id.instructionDetailFragment, navArgs);
        });
        rv.setAdapter(adapter);

        search();
    }

    private void search() {
        NetworkService.getInstance().getApi().searchInstructions(query)
                .enqueue(new Callback<List<Instruction>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<Instruction>> call,
                                           @NonNull Response<List<Instruction>> response) {
                        if (!isAdded()) return;
                        if (response.isSuccessful() && response.body() != null) {
                            List<InstructionHome> list = new ArrayList<>();
                            for (Instruction i : response.body()) {
                                list.add(new InstructionHome(i.getId(), i.getTitle(), i.getImageUri()));
                            }
                            adapter.setItems(list);

                            if (list.isEmpty()) {
                                tvEmpty.setVisibility(View.VISIBLE);
                                Toast.makeText(requireContext(), "Ничего не найдено",
                                        Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(requireContext(), "Ошибка поиска: " + response.code(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<Instruction>> call, @NonNull Throwable t) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Нет связи с сервером",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
