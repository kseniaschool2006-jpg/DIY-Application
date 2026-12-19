package com.example.diyproject.ui.authorization;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.diyproject.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.regex.Pattern;

public class LoginFragment extends Fragment {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");

    // TODO: вставь свою регулярку для телефона.
    // Пока заглушка: необязательный +, затем от 10 до 15 цифр.
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^\\+?[0-9]{10,15}$");

    private TextInputLayout tilLogin;
    private TextInputEditText etLogin;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tilLogin = view.findViewById(R.id.til_login);
        etLogin = view.findViewById(R.id.et_login);

        view.findViewById(R.id.btn_login).setOnClickListener(v -> onLoginClick());

        view.findViewById(R.id.btn_google).setOnClickListener(v -> showStub());
        view.findViewById(R.id.btn_instagram).setOnClickListener(v -> showStub());
        view.findViewById(R.id.btn_tiktok).setOnClickListener(v -> showStub());
        view.findViewById(R.id.btn_pinterest).setOnClickListener(v -> showStub());

        etLogin.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                tilLogin.setError(null);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void onLoginClick() {
        String value = etLogin.getText() == null ? "" : etLogin.getText().toString().trim();

        boolean isEmail = EMAIL_PATTERN.matcher(value).matches();
        boolean isPhone = PHONE_PATTERN.matcher(normalizePhone(value)).matches();

        if (!isEmail && !isPhone) {
            tilLogin.setError("Введите почту или номер телефона");
            return;
        }

        Bundle args = new Bundle();
        args.putString(CodeFragment.ARG_LOGIN, value);
        args.putBoolean(CodeFragment.ARG_IS_EMAIL, isEmail);

        NavHostFragment.findNavController(this)
                .navigate(R.id.action_login_to_code, args);
    }

    private String normalizePhone(String value) {
        return value.replaceAll("[\\s()\\-]", "");
    }

    private void showStub() {
        Toast.makeText(requireContext(), "Скоро будет доступно", Toast.LENGTH_SHORT).show();
    }
}