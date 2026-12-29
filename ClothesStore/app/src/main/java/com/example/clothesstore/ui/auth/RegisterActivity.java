package com.example.clothesstore.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.clothesstore.R;
import com.example.clothesstore.data.StoreRepository;
import com.example.clothesstore.model.User;
import com.example.clothesstore.ui.main.MainActivity;
import com.example.clothesstore.util.SessionManager;
import com.example.clothesstore.util.Validators;
import com.google.android.material.textfield.TextInputEditText;

/** Экран регистрации нового клиента. */
public class RegisterActivity extends AppCompatActivity {

    private static final int MIN_LOGIN = 3;
    private static final int MIN_PASSWORD = 6;

    private TextInputEditText etName, etLogin, etPhone, etPassword, etPasswordConfirm;
    private Button btnRegister;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.title_register);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etName = findViewById(R.id.et_name);
        etLogin = findViewById(R.id.et_login);
        etPhone = findViewById(R.id.et_phone);
        etPassword = findViewById(R.id.et_password);
        etPasswordConfirm = findViewById(R.id.et_password_confirm);
        btnRegister = findViewById(R.id.btn_register);
        progress = findViewById(R.id.progress);

        btnRegister.setOnClickListener(v -> attemptRegister());
        findViewById(R.id.tv_to_login).setOnClickListener(v -> finish());
    }

    private boolean validate() {
        boolean ok = true;
        String login = Validators.text(etLogin);
        String password = Validators.text(etPassword);
        String phone = Validators.text(etPhone);

        if (!password.equals(Validators.text(etPasswordConfirm))) {
            Validators.showError(etPasswordConfirm, getString(R.string.error_password_mismatch));
            ok = false;
        } else {
            Validators.clearError(etPasswordConfirm);
        }
        if (password.length() < MIN_PASSWORD) {
            Validators.showError(etPassword, getString(R.string.error_password_short, MIN_PASSWORD));
            ok = false;
        } else {
            Validators.clearError(etPassword);
        }
        if (!phone.isEmpty() && !Patterns.PHONE.matcher(phone).matches()) {
            Validators.showError(etPhone, getString(R.string.error_phone));
            ok = false;
        } else {
            Validators.clearError(etPhone);
        }
        if (login.length() < MIN_LOGIN || !login.matches("[A-Za-z0-9_.]+")) {
            Validators.showError(etLogin, getString(R.string.error_login_format, MIN_LOGIN));
            ok = false;
        } else {
            Validators.clearError(etLogin);
        }
        if (!Validators.required(etName, getString(R.string.error_required))) ok = false;
        return ok;
    }

    private void attemptRegister() {
        if (!validate()) return;
        setLoading(true);
        String login = Validators.text(etLogin);
        String name = Validators.text(etName);
        StoreRepository repo = StoreRepository.getInstance(this);
        repo.register(login, Validators.text(etPassword), name, Validators.text(etPhone), id -> {
            if (isFinishing()) return;
            setLoading(false);
            if (id == null || id <= 0) {
                Validators.showError(etLogin, getString(R.string.error_login_taken));
                return;
            }
            User user = new User();
            user.id = id;
            user.login = login;
            user.name = name;
            user.role = User.ROLE_CLIENT;
            new SessionManager(this).saveUser(user);
            Toast.makeText(this, R.string.register_success, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
