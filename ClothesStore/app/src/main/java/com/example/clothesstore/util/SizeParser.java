package com.example.clothesstore.util;

import com.example.clothesstore.model.ProductSize;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Разбор строки размерной сетки из формы товара.
 * Формат: «размер=остаток» через запятую, например «XS=2, S=5, M=0» или «40=3, 41=4».
 */
public final class SizeParser {

    private SizeParser() { }

    /** @return список размеров или null, если строка некорректна */
    public static List<ProductSize> parse(String text) {
        List<ProductSize> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        if (text == null) return null;
        for (String part : text.split("[,;\\n]")) {
            String item = part.trim();
            if (item.isEmpty()) continue;
            String[] kv = item.split("[=:]");
            if (kv.length != 2) return null;
            String size = kv[0].trim().toUpperCase(Locale.ROOT);
            if (size.isEmpty() || size.length() > 10 || !seen.add(size)) return null;
            int stock;
            try {
                stock = Integer.parseInt(kv[1].trim());
            } catch (NumberFormatException e) {
                return null;
            }
            if (stock < 0) return null;
            result.add(new ProductSize(size, stock));
        }
        return result.isEmpty() ? null : result;
    }

    public static String format(List<ProductSize> sizes) {
        StringBuilder sb = new StringBuilder();
        for (ProductSize s : sizes) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(s.size).append('=').append(s.stock);
        }
        return sb.toString();
    }
}
