package com.example.clothesstore.ui.main;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.clothesstore.R;
import com.example.clothesstore.data.StoreRepository;
import com.example.clothesstore.ui.auth.LoginActivity;
import com.example.clothesstore.util.SessionManager;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Главный экран с BottomNavigationView: Каталог, Поиск, Корзина, Профиль.
 * Фрагменты переключаются через FragmentManager; после поворота экрана
 * FragmentManager и BottomNavigationView восстанавливают состояние сами.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });
        bottomNav.setOnItemReselectedListener(item -> { /* не пересоздаём фрагмент */ });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_catalog);
        } else {
            updateTitle(bottomNav.getSelectedItemId());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session.isLoggedIn()) refreshCartBadge();
    }

    /** Открывает вкладку по id пункта меню (используется и из фрагментов). */
    public void selectTab(int menuItemId) {
        bottomNav.setSelectedItemId(menuItemId);
    }

    private void showTab(int itemId) {
        String tag = "tab_" + itemId;
        Fragment fragment = getSupportFragmentManager().findFragmentByTag(tag);
        if (fragment == null) {
            fragment = createFragment(itemId);
        }
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragment_container, fragment, tag)
                .commit();
        updateTitle(itemId);
    }

    @NonNull
    private Fragment createFragment(int itemId) {
        if (itemId == R.id.nav_search) return new SearchFragment();
        if (itemId == R.id.nav_cart) return new CartFragment();
        if (itemId == R.id.nav_profile) return new ProfileFragment();
        return new CatalogFragment();
    }

    private void updateTitle(int itemId) {
        int title;
        if (itemId == R.id.nav_search) title = R.string.nav_search;
        else if (itemId == R.id.nav_cart) title = R.string.nav_cart;
        else if (itemId == R.id.nav_profile) title = R.string.nav_profile;
        else title = R.string.app_name;
        if (getSupportActionBar() != null) getSupportActionBar().setTitle(title);
    }

    /** Обновляет бейдж с количеством товаров в корзине. */
    public void refreshCartBadge() {
        StoreRepository.getInstance(this).getCart(session.getUserId(), items -> {
            if (isFinishing() || bottomNav == null || items == null) return;
            int count = 0;
            for (int i = 0; i < items.size(); i++) count += items.get(i).quantity;
            if (count > 0) {
                BadgeDrawable badge = bottomNav.getOrCreateBadge(R.id.nav_cart);
                badge.setNumber(count);
                badge.setVisible(true);
            } else {
                bottomNav.removeBadge(R.id.nav_cart);
            }
        });
    }
}
