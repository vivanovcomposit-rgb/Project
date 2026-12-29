package com.example.clothesstore.util;

import android.text.TextUtils;
import android.widget.EditText;

import com.google.android.material.textfield.TextInputLayout;

/** Вспомогательные методы валидации полей ввода. */
public final class Validators {

    private Validators() { }

    public static String text(EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    /**
     * Проверяет, что поле не пустое. Ошибка показывается через setError() у EditText
     * (и дублируется в TextInputLayout, если поле в него вложено).
     */
    public static boolean required(EditText editText, String error) {
        if (TextUtils.isEmpty(text(editText))) {
            showError(editText, error);
            return false;
        }
        clearError(editText);
        return true;
    }

    public static void showError(EditText editText, String error) {
        TextInputLayout til = findLayout(editText);
        if (til != null) {
            til.setError(error);
        } else {
            editText.setError(error);
        }
        editText.requestFocus();
    }

    public static void clearError(EditText editText) {
        TextInputLayout til = findLayout(editText);
        if (til != null) {
            til.setError(null);
        } else {
            editText.setError(null);
        }
    }

    private static TextInputLayout findLayout(EditText editText) {
        android.view.ViewParent p = editText.getParent();
        while (p != null) {
            if (p instanceof TextInputLayout) return (TextInputLayout) p;
            p = p.getParent();
        }
        return null;
    }
}
