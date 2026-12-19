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
    private boolean isFormatting = false;
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^(\\+375)(29|33|44|25)[0-9]{7}$");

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
            @Override public void afterTextChanged(Editable s) {
                if (isFormatting) return;

                String text = s.toString();
                if (text.isEmpty() || text.charAt(0) != '+') return;

                String formatted = formatPhone(text);
                if (!formatted.equals(text)) {
                    isFormatting = true;
                    s.replace(0, s.length(), formatted);
                    isFormatting = false;
                }
            }
        });
    }

    private void onLoginClick() {
        String value = etLogin.getText() == null ? "" : etLogin.getText().toString().trim();

        if (value.isEmpty()) {
            tilLogin.setError("Введите почту или номер телефона");
            return;
        }

        boolean isEmail = EMAIL_PATTERN.matcher(value).matches();
        boolean isPhone = PHONE_PATTERN.matcher(normalizePhone(value)).matches();

        if (!isEmail && !isPhone) {
            boolean looksLikeEmail = value.contains("@");
            boolean looksLikePhone = !looksLikeEmail && (
                    value.startsWith("+")
                            || value.startsWith("375")
                            || Character.isDigit(value.charAt(0)));

            if (looksLikeEmail) {
                tilLogin.setError("Введите корректный формат почты. Пример: example@gmail.com");
            } else if (looksLikePhone) {
                tilLogin.setError("Введите корректный формат номера телефона. Пример: +375 33 000-00-00");
            } else {
                tilLogin.setError("Введите почту или номер телефона");
            }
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

    private String formatPhone(String text) {
        String digits = text.replaceAll("\\D", "");
        if (digits.length() > 15) digits = digits.substring(0, 15);

        int[] groups = {3, 2, 3, 2, 2};
        String[] seps = {" ", " ", "-", "-", ""};

        StringBuilder sb = new StringBuilder("+");
        int pos = 0;
        for (int i = 0; i < groups.length && pos < digits.length(); i++) {
            int end = Math.min(pos + groups[i], digits.length());
            sb.append(digits, pos, end);
            pos = end;
            if (pos < digits.length()) sb.append(seps[i]);
        }
        return sb.toString();
    }
}