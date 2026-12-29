package com.example.clothesstore.ui.main;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.Toast;

import com.example.clothesstore.R;
import com.example.clothesstore.data.StoreRepository;
import com.example.clothesstore.model.User;
import com.example.clothesstore.ui.common.BaseActivity;
import com.example.clothesstore.util.SessionManager;
import com.example.clothesstore.util.Validators;
import com.google.android.material.textfield.TextInputEditText;

/** Редактирование профиля: имя, телефон, адрес доставки по умолчанию. */
public class EditProfileActivity extends BaseActivity {

    private TextInputEditText etName, etPhone, etAddress;
    private Button btnSave;
    private User user;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);
        setupActionBar(R.string.title_edit_profile);
        session = new SessionManager(this);
        etName = findViewById(R.id.et_name);
        etPhone = findViewById(R.id.et_phone);
        etAddress = findViewById(R.id.et_address);
        btnSave = findViewById(R.id.btn_save);
        btnSave.setEnabled(false);
        btnSave.setOnClickListener(v -> save());

        final boolean restored = savedInstanceState != null;
        StoreRepository.getInstance(this).getUser(session.getUserId(), u -> {
            if (isFinishing() || u == null) return;
            user = u;
            if (!restored) { // после поворота текст уже восстановлен системой
                etName.setText(u.name);
                etPhone.setText(u.phone);
                etAddress.setText(u.address);
            }
            btnSave.setEnabled(true);
        });
    }

    private void save() {
        boolean ok = true;
        String phone = Validators.text(etPhone);
        if (!phone.isEmpty() && !Patterns.PHONE.matcher(phone).matches()) {
            Validators.showError(etPhone, getString(R.string.error_phone));
            ok = false;
        } else {
            Validators.clearError(etPhone);
        }
        if (!Validators.required(etName, getString(R.string.error_required))) ok = false;
        if (!ok || user == null) return;

        user.name = Validators.text(etName);
        user.phone = phone;
        user.address = Validators.text(etAddress);
        StoreRepository.getInstance(this).updateProfile(user, success -> {
            if (isFinishing()) return;
            if (Boolean.TRUE.equals(success)) {
                session.updateName(user.name);
                Toast.makeText(this, R.string.profile_saved, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, R.string.error_save, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
