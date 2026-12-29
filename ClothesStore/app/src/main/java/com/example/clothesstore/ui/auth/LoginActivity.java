package com.example.clothesstore.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.clothesstore.R;
import com.example.clothesstore.data.StoreRepository;
import com.example.clothesstore.ui.main.MainActivity;
import com.example.clothesstore.util.SessionManager;
import com.example.clothesstore.util.Validators;
import com.google.android.material.textfield.TextInputEditText;

/** Экран авторизации. При наличии сохранённой сессии сразу открывает главный экран. */
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etLogin;
    private TextInputEditText etPassword;
    private Button btnLogin;
    private ProgressBar progress;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        if (session.isLoggedIn()) {
            openMain();
            return;
        }
        setContentView(R.layout.activity_login);

        etLogin = findViewById(R.id.et_login);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        progress = findViewById(R.id.progress);

        btnLogin.setOnClickListener(v -> attemptLogin());
        findViewById(R.id.tv_to_register).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        boolean ok = Validators.required(etPassword, getString(R.string.error_empty_password));
        ok = Validators.required(etLogin, getString(R.string.error_empty_login)) && ok;
        if (!ok) return;

        setLoading(true);
        StoreRepository.getInstance(this).login(Validators.text(etLogin), Validators.text(etPassword), user -> {
            if (isFinishing()) return;
            setLoading(false);
            if (user == null) {
                Validators.showError(etPassword, getString(R.string.error_wrong_credentials));
                return;
            }
            session.saveUser(user);
            Toast.makeText(this, getString(R.string.welcome_format, user.name), Toast.LENGTH_SHORT).show();
            openMain();
        });
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
    }

    private void openMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
