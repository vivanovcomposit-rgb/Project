package com.example.clothesstore.ui.admin;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/** Адаптер вкладок панели администратора. */
public class AdminPagerAdapter extends FragmentStateAdapter {

    public static final int TAB_PRODUCTS = 0;
    public static final int TAB_CATEGORIES = 1;
    public static final int TAB_ORDERS = 2;

    public AdminPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case TAB_CATEGORIES:
                return new AdminCategoriesFragment();
            case TAB_ORDERS:
                return new AdminOrdersFragment();
            default:
                return new AdminProductsFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
