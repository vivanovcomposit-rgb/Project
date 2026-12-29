package com.example.clothesstore;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.clothesstore.util.SessionManager;

/** Класс приложения: применяет сохранённую тему (светлая/тёмная/системная) при запуске. */
public class ShopApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(new SessionManager(this).getNightMode());
    }
}
