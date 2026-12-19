package com.example.diyproject.ui.authorization;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.diyproject.R;
import com.example.diyproject.service.NetworkService;
import com.example.diyproject.service.SessionManager;
import com.example.diyproject.service.classes.User;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Collections;
import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CodeFragment extends Fragment {

    public static final String ARG_LOGIN = "login";
    public static final String ARG_IS_EMAIL = "is_email";
    private static final int CODE_LENGTH = 6;
    private static final long RESEND_DELAY_MS = 60_000;

    private String generatedCode = "";
    private TextInputLayout tilCode;
    private TextInputEditText etCode;
    private MaterialButton btnConfirm;
    private MaterialButton btnResend;
    private CountDownTimer resendTimer;
    private String login;
    private boolean isEmail;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_code, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = requireArguments();
        login = args.getString(ARG_LOGIN, "");
        isEmail = args.getBoolean(ARG_IS_EMAIL);

        tilCode = view.findViewById(R.id.til_code);
        etCode = view.findViewById(R.id.et_code);
        btnConfirm = view.findViewById(R.id.btn_confirm);
        btnResend = view.findViewById(R.id.btn_resend);
        TextView tvMessage = view.findViewById(R.id.tv_code_message);

        String target = isEmail ? "вашу почту" : "ваш номер телефона";
        tvMessage.setText("Мы прислали " + CODE_LENGTH + "-значный код на " + target
                + ". Введите его в поле ниже для входа в аккаунт");

        if (savedInstanceState != null) {
            generatedCode = savedInstanceState.getString("code", "");
        }
        if (generatedCode.isEmpty()) {
            sendCode();
        } else {
            startResendTimer();
        }

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack());

        btnConfirm.setVisibility(View.GONE);
        btnConfirm.setOnClickListener(v -> onConfirmClick());

        btnResend.setOnClickListener(v -> {
            etCode.setText("");
            sendCode();
        });

        etCode.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                tilCode.setError(null);
                btnConfirm.setVisibility(s.length() == CODE_LENGTH ? View.VISIBLE : View.GONE);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("code", generatedCode);
    }

    private void sendCode() {
        generatedCode = String.format("%06d", new Random().nextInt(1_000_000));
        Snackbar.make(requireView(), "Ваш код: " + generatedCode, 8000).show();
        startResendTimer();
    }

    private void startResendTimer() {
        if (resendTimer != null) resendTimer.cancel();
        btnResend.setEnabled(false);
        resendTimer = new CountDownTimer(RESEND_DELAY_MS, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                btnResend.setText("Отправить код повторно через "
                        + (millisUntilFinished / 1000) + " с");
            }

            @Override
            public void onFinish() {
                btnResend.setText("Отправить код повторно");
                btnResend.setEnabled(true);
            }
        }.start();
    }

    private void onConfirmClick() {
        String code = etCode.getText() == null ? "" : etCode.getText().toString().trim();

        if (code.length() != CODE_LENGTH) {
            tilCode.setError("Введите " + CODE_LENGTH + "-значный код");
            return;
        }
        if (!code.equals(generatedCode)) {
            tilCode.setError("Неверный код");
            return;
        }

        verifyCode(login);
    }

    private void verifyCode(String login) {
        NetworkService.getInstance().getApi()
                .login(Collections.singletonMap("login", login))
                .enqueue(new Callback<User>() {
                    @Override
                    public void onResponse(@NonNull Call<User> call, @NonNull Response<User> response) {
                        if (!isAdded()) return;
                        if (response.isSuccessful() && response.body() != null) {
                            new SessionManager(requireContext()).saveUserId(response.body().getId());
                            NavHostFragment.findNavController(CodeFragment.this)
                                    .navigate(R.id.action_code_to_home);
                        } else {
                            Toast.makeText(requireContext(),
                                    "Ошибка входа: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<User> call, @NonNull Throwable t) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(),
                                "Нет связи с сервером", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (resendTimer != null) resendTimer.cancel();
    }
}