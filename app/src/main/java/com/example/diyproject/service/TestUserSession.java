package com.example.diyproject.service;

import com.example.diyproject.service.classes.User;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TestUserSession {

    public interface UserCallback {
        void onUserLoaded(Long userId);
    }

    private static Long currentUserId = 1L; // По умолчанию для юзера "test"

    public static Long getUserId() {
        return currentUserId;
    }

    public static void setUserId(Long id) {
        if (id != null) {
            currentUserId = id;
        }
    }

    public static void ensureTestUserId(UserCallback callback) {
        NetworkService.getInstance().getApi().getUserByUsername("test").enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getId() != null) {
                    currentUserId = response.body().getId();
                }
                if (callback != null) callback.onUserLoaded(currentUserId);
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                if (callback != null) callback.onUserLoaded(currentUserId);
            }
        });
    }
}
