package com.example.clothesstore.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.clothesstore.model.User;

/** Хранение сессии пользователя и настроек темы в SharedPreferences. */
public class SessionManager {

    private static final String PREFS = "stylestore_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_LOGIN = "login";
    private static final String KEY_NAME = "name";
    private static final String KEY_ROLE = "role";
    private static final String KEY_NIGHT_MODE = "night_mode";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void saveUser(User user) {
        prefs.edit()
                .putLong(KEY_USER_ID, user.id)
                .putString(KEY_LOGIN, user.login)
                .putString(KEY_NAME, user.name)
                .putString(KEY_ROLE, user.role)
                .apply();
    }

    public void updateName(String name) {
        prefs.edit().putString(KEY_NAME, name).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getLong(KEY_USER_ID, -1) > 0;
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, -1);
    }

    public String getLogin() {
        return prefs.getString(KEY_LOGIN, "");
    }

    public String getName() {
        return prefs.getString(KEY_NAME, "");
    }

    public boolean isAdmin() {
        return User.ROLE_ADMIN.equals(prefs.getString(KEY_ROLE, User.ROLE_CLIENT));
    }

    public void logout() {
        prefs.edit()
                .remove(KEY_USER_ID)
                .remove(KEY_LOGIN)
                .remove(KEY_NAME)
                .remove(KEY_ROLE)
                .apply();
    }

    /** Режим темы: MODE_NIGHT_FOLLOW_SYSTEM / MODE_NIGHT_NO / MODE_NIGHT_YES. */
    public int getNightMode() {
        return prefs.getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    public void setNightMode(int mode) {
        prefs.edit().putInt(KEY_NIGHT_MODE, mode).apply();
    }
}
