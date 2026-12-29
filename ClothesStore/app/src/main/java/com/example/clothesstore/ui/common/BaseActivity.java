package com.example.clothesstore.ui.common;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

/** Базовая Activity с кнопкой «Назад» в ActionBar. */
public abstract class BaseActivity extends AppCompatActivity {

    protected void setupActionBar(@StringRes int titleRes) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(titleRes);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    protected void setActionBarTitle(CharSequence title) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
