package com.example.diyproject.profile;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.diyproject.R;
import com.example.diyproject.databinding.FragmentCreatedPostProfileBinding;
import com.example.diyproject.instructionDetail.InstructionDetailFragment;
import com.example.diyproject.model.PostItemProfile;
import com.example.diyproject.service.NetworkService;
import com.example.diyproject.service.SessionManager;
import com.example.diyproject.service.TestUserSession;
import com.example.diyproject.service.classes.Instruction;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreatedPostProfileFragment extends Fragment {

    private FragmentCreatedPostProfileBinding binding;
    private final List<PostItemProfile> postList = new ArrayList<>();
    private CreatedPostAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentCreatedPostProfileBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        RecyclerView recyclerView = binding.recyclerView;
        recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 2));

        int spacingInDp = 10;
        int spacingInPx = Math.round(spacingInDp * getResources().getDisplayMetrics().density);
        binding.recyclerView.addItemDecoration(new GridSpacingItemDecoration(2, spacingInPx, false));

        adapter = new CreatedPostAdapter(postList, new CreatedPostAdapter.OnPostClickListener() {
            @Override
            public void onPostClick(PostItemProfile item) {
                Bundle args = new Bundle();
                args.putLong(InstructionDetailFragment.ARG_INSTRUCTION_ID, item.getId());
                NavHostFragment.findNavController(CreatedPostProfileFragment.this)
                        .navigate(R.id.instructionDetailFragment, args);
            }

            @Override
            public void onEditClick(PostItemProfile item) {
                Bundle args = new Bundle();
                args.putLong("instruction_id", item.getId());
                NavHostFragment.findNavController(CreatedPostProfileFragment.this)
                        .navigate(R.id.editInstructionFragment, args);
            }
        });

        binding.recyclerView.setAdapter(adapter);

        loadUserInstructions();

        return view;
    }

    private void loadUserInstructions() {
        SessionManager sessionManager = new SessionManager(requireContext());
        long userId = sessionManager.getUserId();
        if (userId == -1L) {
            userId = TestUserSession.getUserId();
        }

        NetworkService.getInstance().getApi().getUserInstructions(userId).enqueue(new Callback<List<Instruction>>() {
            @Override
            public void onResponse(@NonNull Call<List<Instruction>> call, @NonNull Response<List<Instruction>> response) {
                if (!isAdded() || binding == null) return;
                postList.clear();

                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    for (Instruction instruction : response.body()) {
                        postList.add(new PostItemProfile(
                                instruction.getId() != null ? instruction.getId() : 0L,
                                instruction.getImageUri()
                        ));
                    }
                } else {
                    // Fallback to initial placeholder layout if empty
                    postList.add(new PostItemProfile(1, R.drawable.post_image));
                    postList.add(new PostItemProfile(2, R.drawable.post_image));
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(@NonNull Call<List<Instruction>> call, @NonNull Throwable t) {
                if (!isAdded() || binding == null) return;
                postList.clear();
                postList.add(new PostItemProfile(1, R.drawable.post_image));
                postList.add(new PostItemProfile(2, R.drawable.post_image));
                adapter.notifyDataSetChanged();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
