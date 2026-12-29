package com.example.clothesstore.ui.admin;

import android.os.Bundle;
import android.widget.Toast;

import androidx.viewpager2.widget.ViewPager2;

import com.example.clothesstore.R;
import com.example.clothesstore.ui.common.BaseActivity;
import com.example.clothesstore.util.SessionManager;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/** Панель администратора: вкладки «Товары», «Категории», «Заказы» (ViewPager2 + TabLayout). */
public class AdminActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!new SessionManager(this).isAdmin()) {
            Toast.makeText(this, R.string.error_access_denied, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        setContentView(R.layout.activity_admin);
        setupActionBar(R.string.title_admin);

        TabLayout tabs = findViewById(R.id.tab_layout);
        ViewPager2 pager = findViewById(R.id.view_pager);
        pager.setAdapter(new AdminPagerAdapter(this));
        new TabLayoutMediator(tabs, pager, (tab, position) -> {
            switch (position) {
                case AdminPagerAdapter.TAB_CATEGORIES:
                    tab.setText(R.string.tab_categories);
                    break;
                case AdminPagerAdapter.TAB_ORDERS:
                    tab.setText(R.string.tab_orders);
                    break;
                default:
                    tab.setText(R.string.tab_products);
            }
        }).attach();
    }
}
