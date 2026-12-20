package com.example.diyproject.profile;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.diyproject.R;
import com.example.diyproject.databinding.FragmentUserAccountBinding;
import com.example.diyproject.instructionDetail.InstructionDetailFragment;
import com.example.diyproject.model.PostItemProfile;
import com.example.diyproject.service.NetworkService;
import com.example.diyproject.service.SessionManager;
import com.example.diyproject.service.classes.Instruction;
import com.example.diyproject.service.classes.User;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserAccountFragment extends Fragment {

    private FragmentUserAccountBinding binding;
    private User targetUser;
    private long targetUserId = -1L;
    private long currentUserId = -1L;
    private final List<PostItemProfile> postList = new ArrayList<>();
    private UserCreatedAdapter createdAdapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentUserAccountBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SessionManager sessionManager = new SessionManager(requireContext());
        currentUserId = sessionManager.getUserId();
        if (currentUserId == -1L) {
            currentUserId = 1L;
        }

        if (getArguments() != null) {
            targetUserId = getArguments().getLong("user_id", -1L);
        }
        if (targetUserId == -1L) {
            targetUserId = 1L;
        }

        setupListeners();
        setupCreatedItems();
        loadUserData();
    }

    private void loadUserData() {
        binding.topbarUserAccount.tvTopBarTitle.setText("");
        binding.topbarUserAccount.tvTopBarTitle.setVisibility(View.GONE);

        NetworkService.getInstance().getApi().getUserById(targetUserId, currentUserId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(@NonNull Call<User> call, @NonNull Response<User> response) {
                if (!isAdded() || binding == null) return;
                if (response.isSuccessful() && response.body() != null) {
                    targetUser = response.body();
                    bindUserProfile(targetUser);
                }
            }

            @Override
            public void onFailure(@NonNull Call<User> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Не удалось загрузить профиль", Toast.LENGTH_SHORT).show();
            }
        });

        NetworkService.getInstance().getApi().isSubscribed(currentUserId, targetUserId).enqueue(new Callback<Boolean>() {
            @Override
            public void onResponse(@NonNull Call<Boolean> call, @NonNull Response<Boolean> response) {
                if (!isAdded() || binding == null) return;
                if (response.isSuccessful() && response.body() != null) {
                    boolean subscribed = response.body();
                    if (targetUser != null) {
                        targetUser.setSubscribed(subscribed);
                        updateFollowUi(targetUser);
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<Boolean> call, @NonNull Throwable t) {}
        });

        NetworkService.getInstance().getApi().getUserInstructions(targetUserId).enqueue(new Callback<List<Instruction>>() {
            @Override
            public void onResponse(@NonNull Call<List<Instruction>> call, @NonNull Response<List<Instruction>> response) {
                if (!isAdded() || binding == null) return;
                postList.clear();
                if (response.isSuccessful() && response.body() != null) {
                    List<Instruction> instructions = response.body();
                    instructions.sort(Comparator.comparingLong(inst -> inst.getId() != null ? inst.getId() : 0L));
                    for (Instruction inst : instructions) {
                        postList.add(new PostItemProfile(
                                inst.getId() != null ? inst.getId() : 0L,
                                inst.getImageUri()
                        ));
                    }
                }
                createdAdapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(@NonNull Call<List<Instruction>> call, @NonNull Throwable t) {}
        });
    }

    private void bindUserProfile(User user) {
        if (binding == null || user == null) return;

        String name = user.getDisplayName() != null && !user.getDisplayName().isEmpty() ? user.getDisplayName() : user.getUsername();
        binding.tvUserName.setText(name != null ? name : "Пользователь");

        String username = user.getUsername() != null ? user.getUsername() : "";
        if (!username.startsWith("@") && !username.isEmpty()) {
            username = "@" + username;
        }
        binding.tvUserHandle.setText(username);

        String avatarUrl = user.getPhotoUri();
        if (avatarUrl != null && !avatarUrl.trim().isEmpty()) {
            Glide.with(this)
                    .load(avatarUrl)
                    .placeholder(R.drawable.profile_img)
                    .error(R.drawable.profile_img)
                    .centerCrop()
                    .into(binding.ivUserAvatar);
        } else {
            binding.ivUserAvatar.setImageResource(R.drawable.profile_img);
        }

        updateFollowUi(user);
    }

    private void updateFollowUi(User user) {
        String stats = user.getFollowersCount() + " подписчиков • " + user.getFollowingCount() + " подписок";
        binding.tvFollowStats.setText(stats);

        MaterialButton btnFollow = binding.btnFollow;

        int greenColor = ContextCompat.getColor(requireContext(), R.color.color_green);
        int whiteColor = ContextCompat.getColor(requireContext(), R.color.color_white);
        int strokePx = (int) (1 * getResources().getDisplayMetrics().density);

        if (user.isSubscribed()) {
            btnFollow.setText("Вы подписаны");
            btnFollow.setBackgroundTintList(ColorStateList.valueOf(whiteColor));
            btnFollow.setTextColor(greenColor);
            btnFollow.setStrokeWidth(strokePx);
            btnFollow.setStrokeColor(ColorStateList.valueOf(greenColor));
        } else {
            btnFollow.setText("Подписаться");
            btnFollow.setBackgroundTintList(ColorStateList.valueOf(greenColor));
            btnFollow.setTextColor(whiteColor);
            btnFollow.setStrokeWidth(0);
        }
    }

    private void setupListeners() {
        binding.topbarUserAccount.btnBack.setOnClickListener(v ->
                Navigation.findNavController(requireActivity(), R.id.nav_host_fragment).navigateUp()
        );

        binding.topbarUserAccount.btnShare.setOnClickListener(v -> {
            String handle = targetUser != null ? targetUser.getUsername() : "";
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Профиль пользователя: @" + handle);
            startActivity(Intent.createChooser(shareIntent, "Поделиться профилем"));
        });

        binding.btnFollow.setOnClickListener(v -> {
            if (targetUser == null) return;

            boolean nextSubscribed = !targetUser.isSubscribed();
            if (nextSubscribed) {
                NetworkService.getInstance()
                        .getApi()
                        .followUser(currentUserId, targetUserId).enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                        if (!isAdded() || targetUser == null) return;
                        if (response.isSuccessful()) {
                            targetUser.setSubscribed(true);
                            targetUser.setFollowersCount(targetUser.getFollowersCount() + 1);
                            updateFollowUi(targetUser);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {}
                });
            } else {
                NetworkService.getInstance().getApi().unfollowUser(currentUserId, targetUserId).enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                        if (!isAdded() || targetUser == null) return;
                        if (response.isSuccessful()) {
                            targetUser.setSubscribed(false);
                            targetUser.setFollowersCount(Math.max(0, targetUser.getFollowersCount() - 1));
                            updateFollowUi(targetUser);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {}
                });
            }
        });
    }

    private void setupCreatedItems() {
        createdAdapter = new UserCreatedAdapter(postList, item -> {
            Bundle args = new Bundle();
            args.putLong(InstructionDetailFragment.ARG_INSTRUCTION_ID, item.getId());
            NavHostFragment.findNavController(UserAccountFragment.this)
                    .navigate(R.id.instructionDetailFragment, args);
        });

        binding.rvCreatedItems.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        int spacingInDp = 10;
        int spacingInPx = Math.round(spacingInDp * getResources().getDisplayMetrics().density);

        binding.rvCreatedItems.addItemDecoration(new GridSpacingItemDecoration(2, spacingInPx, false));
        binding.rvCreatedItems.setAdapter(createdAdapter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
