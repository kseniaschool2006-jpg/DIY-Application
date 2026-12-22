package com.example.diyproject.profile;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;

import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.diyproject.R;
import com.example.diyproject.databinding.FragmentProfileBinding;
import com.example.diyproject.service.NetworkService;
import com.example.diyproject.service.SessionManager;
import com.example.diyproject.service.classes.User;
import com.google.android.material.tabs.TabLayoutMediator;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        setupHeaderListeners();
        setupTabsAndViewPager();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserProfile();
    }

    private void loadUserProfile() {
        SessionManager sessionManager = new SessionManager(requireContext());
        long userId = sessionManager.getUserId();
        if (userId == -1L) {
            userId = 1L;
        }

        NetworkService.getInstance()
                .getApi()
                .getUserById(userId)
                .enqueue(new Callback<User>() {
            @Override
            public void onResponse(@NonNull Call<User> call, @NonNull Response<User> response) {
                if (!isAdded() || binding == null) return;

                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    bindUserData(user);
                } else {
                    Toast.makeText(requireContext(), "Не удалось загрузить данные профиля", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<User> call, @NonNull Throwable t) {
                if (!isAdded() || binding == null) return;
                Toast.makeText(requireContext(), "Ошибка сети при загрузке профиля", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindUserData(User user) {
        String displayName = user.getDisplayName();
        if (displayName == null || displayName.trim().isEmpty()) {
            displayName = user.getUsername();
        }
        if (displayName == null || displayName.trim().isEmpty()) {
            displayName = "Пользователь";
        }
        binding.profileHeader.tvProfileName.setText(displayName);

        String username = user.getUsername() != null ? user.getUsername() : "";
        if (!username.startsWith("@") && !username.isEmpty()) {
            username = "@" + username;
        }
        binding.profileHeader.tvProfileUsername.setText(username);

        String stats = user.getFollowersCount() + " подписчиков • " + user.getFollowingCount() + " подписок";
        binding.profileHeader.tvProfileStats.setText(stats);

        String avatarUrl = user.getPhotoUri();
        if (avatarUrl != null && !avatarUrl.trim().isEmpty()) {
            Glide.with(this)
                    .load(avatarUrl)
                    .placeholder(R.drawable.profile_img)
                    .error(R.drawable.profile_img)
                    .into(binding.profileHeader.ivProfileAvatar);
        } else {
            binding.profileHeader.ivProfileAvatar.setImageResource(R.drawable.profile_img);
        }
    }

    private void setupHeaderListeners() {
        binding.profileHeader.btnEditProfile.setOnClickListener(v ->
                Navigation.findNavController(requireActivity(), R.id.nav_host_fragment)
                        .navigate(R.id.action_profileFragment_to_editProfileFragment)
        );

        binding.profileHeader.btnShareProfile.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Мой профиль: " + binding.profileHeader.tvProfileUsername.getText());
            startActivity(Intent.createChooser(shareIntent, "Поделиться профилем"));
        });

        binding.profileHeader.btnMore.setOnClickListener(v -> {
            ContextThemeWrapper wrapper = new ContextThemeWrapper(requireContext(), R.style.PopupMenuTheme);
            PopupMenu popupMenu = new PopupMenu(wrapper, v, Gravity.END);
            popupMenu.getMenu().add("Выход");
            popupMenu.setOnMenuItemClickListener(item -> {
                new SessionManager(requireContext()).logout();
                NavHostFragment.findNavController(this)
                        .navigate(R.id.loginFragment);
                return true;
            });
            popupMenu.show();
        });
    }

    private void setupTabsAndViewPager() {
        ProfilePagerAdapter pagerAdapter = new ProfilePagerAdapter(this);
        binding.viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(binding.tabLayout, binding.viewPager, (tab, position) -> {
            if (position == 0) {
                tab.setText("Созданные");
            } else {
                tab.setText("Сохраненные");
            }
        }).attach();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
