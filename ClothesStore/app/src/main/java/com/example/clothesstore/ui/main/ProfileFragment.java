package com.example.clothesstore.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.clothesstore.R;
import com.example.clothesstore.data.StoreRepository;
import com.example.clothesstore.ui.admin.AdminActivity;
import com.example.clothesstore.ui.auth.LoginActivity;
import com.example.clothesstore.ui.order.OrdersActivity;
import com.example.clothesstore.util.SessionManager;

/** Профиль: данные пользователя, мои заказы, выбор темы, панель администратора, выход. */
public class ProfileFragment extends Fragment {

    private TextView tvName, tvLogin, tvRole, tvPhone, tvAddress;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        session = new SessionManager(requireContext());
        tvName = view.findViewById(R.id.tv_name);
        tvLogin = view.findViewById(R.id.tv_login);
        tvRole = view.findViewById(R.id.tv_role);
        tvPhone = view.findViewById(R.id.tv_phone);
        tvAddress = view.findViewById(R.id.tv_address);

        View btnAdmin = view.findViewById(R.id.btn_admin);
        btnAdmin.setVisibility(session.isAdmin() ? View.VISIBLE : View.GONE);
        btnAdmin.setOnClickListener(v -> startActivity(new Intent(requireContext(), AdminActivity.class)));
        view.findViewById(R.id.btn_edit_profile).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), EditProfileActivity.class)));
        view.findViewById(R.id.btn_my_orders).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), OrdersActivity.class)));
        view.findViewById(R.id.btn_logout).setOnClickListener(v -> confirmLogout());

        RadioGroup rgTheme = view.findViewById(R.id.rg_theme);
        int mode = session.getNightMode();
        rgTheme.check(mode == AppCompatDelegate.MODE_NIGHT_NO ? R.id.rb_theme_light
                : mode == AppCompatDelegate.MODE_NIGHT_YES ? R.id.rb_theme_dark
                : R.id.rb_theme_system);
        rgTheme.setOnCheckedChangeListener((group, checkedId) -> {
            int newMode = checkedId == R.id.rb_theme_light ? AppCompatDelegate.MODE_NIGHT_NO
                    : checkedId == R.id.rb_theme_dark ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            if (newMode != session.getNightMode()) {
                session.setNightMode(newMode);
                AppCompatDelegate.setDefaultNightMode(newMode);
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        StoreRepository.getInstance(requireContext()).getUser(session.getUserId(), user -> {
            if (!isAdded() || user == null) return;
            tvName.setText(user.name);
            tvLogin.setText(getString(R.string.profile_login_format, user.login));
            tvRole.setText(user.isAdmin() ? R.string.role_admin : R.string.role_client);
            tvPhone.setText(TextUtils.isEmpty(user.phone) ? getString(R.string.not_specified) : user.phone);
            tvAddress.setText(TextUtils.isEmpty(user.address) ? getString(R.string.not_specified) : user.address);
        });
    }

    private void confirmLogout() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.action_logout)
                .setMessage(R.string.dialog_logout_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_logout, (d, w) -> {
                    session.logout();
                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .show();
    }
}
