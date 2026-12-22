package com.example.diyproject.ui.home;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.example.diyproject.R;
import com.example.diyproject.instructionDetail.InstructionDetailFragment;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;
import android.widget.Toast;
import com.example.diyproject.service.NetworkService;
import com.example.diyproject.service.SessionManager;
import com.example.diyproject.service.classes.Instruction;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private static final int TAB_FOR_YOU = 0;

    private InstructionHomeAdapter adapter;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rv = view.findViewById(R.id.rv_instructions);
        rv.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        adapter = new InstructionHomeAdapter(instruction -> {
            Bundle args = new Bundle();
            args.putLong(InstructionDetailFragment.ARG_INSTRUCTION_ID, instruction.getId());

            NavHostFragment.findNavController(this)
                    .navigate(R.id.instructionDetailFragment, args);
        });
        rv.setAdapter(adapter);

        TabLayout tabs = view.findViewById(R.id.tabLayout);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                loadInstructions(tab.getPosition());
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        loadInstructions(TAB_FOR_YOU);
    }

    private void loadInstructions(int tab) {
        Call<List<Instruction>> call;
        if (tab == TAB_FOR_YOU) {
            call = NetworkService.getInstance().getApi().getAllInstructions();
        } else {
            long userId = new SessionManager(requireContext()).getUserId();
            if (userId == -1L) {
                adapter.setItems(new ArrayList<>());
                return;
            }
            call = NetworkService.getInstance().getApi().getUserInstructions(userId);
        }

        call.enqueue(new Callback<List<Instruction>>() {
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
                } else {
                    Toast.makeText(requireContext(), "Ошибка загрузки: " + response.code(),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Instruction>> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Нет связи с сервером", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
