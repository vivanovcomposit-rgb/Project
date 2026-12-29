package com.example.clothesstore.util;

import androidx.annotation.DrawableRes;

import com.example.clothesstore.R;

import java.util.Locale;

/** Подбор иконки товара по названию категории (в учебном проекте фото не хранятся). */
public final class CategoryIcons {

    private CategoryIcons() { }

    @DrawableRes
    public static int forCategory(String categoryName) {
        if (categoryName == null) return R.drawable.ic_hanger;
        String n = categoryName.toLowerCase(Locale.ROOT);
        if (n.contains("футбол") || n.contains("топ") || n.contains("рубаш")) return R.drawable.ic_tshirt;
        if (n.contains("худи") || n.contains("свитш") || n.contains("свитер")
                || n.contains("верхн") || n.contains("куртк")) return R.drawable.ic_jacket;
        if (n.contains("джинс") || n.contains("брюк") || n.contains("штан")) return R.drawable.ic_pants;
        if (n.contains("плать") || n.contains("юбк")) return R.drawable.ic_dress;
        if (n.contains("обув") || n.contains("кроссов") || n.contains("кед")) return R.drawable.ic_shoe;
        if (n.contains("аксесс") || n.contains("сумк")) return R.drawable.ic_bag;
        return R.drawable.ic_hanger;
    }
}
