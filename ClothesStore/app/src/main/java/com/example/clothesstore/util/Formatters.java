package com.example.clothesstore.util;

import android.content.Context;

import com.example.clothesstore.R;
import com.example.clothesstore.model.Order;
import com.example.clothesstore.model.Product;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Форматирование цен, дат и статусов заказа для отображения. */
public final class Formatters {

    private static final Locale RU = new Locale("ru", "RU");

    private Formatters() { }

    public static String price(Context context, double value) {
        NumberFormat nf = NumberFormat.getIntegerInstance(RU);
        return context.getString(R.string.price_format, nf.format(Math.round(value)));
    }

    public static String dateTime(long millis) {
        return new SimpleDateFormat("dd.MM.yyyy HH:mm", RU).format(new Date(millis));
    }

    public static String statusLabel(Context context, String status) {
        if (status == null) return "";
        switch (status) {
            case Order.STATUS_NEW: return context.getString(R.string.status_new);
            case Order.STATUS_CONFIRMED: return context.getString(R.string.status_confirmed);
            case Order.STATUS_SHIPPED: return context.getString(R.string.status_shipped);
            case Order.STATUS_DELIVERED: return context.getString(R.string.status_delivered);
            case Order.STATUS_CANCELLED: return context.getString(R.string.status_cancelled);
            default: return status;
        }
    }

    public static String genderLabel(Context context, String gender) {
        if (gender == null) return "";
        switch (gender) {
            case Product.GENDER_WOMEN: return context.getString(R.string.gender_women);
            case Product.GENDER_MEN: return context.getString(R.string.gender_men);
            case Product.GENDER_KIDS: return context.getString(R.string.gender_kids);
            default: return context.getString(R.string.gender_unisex);
        }
    }

    public static int statusColor(String status) {
        if (status == null) return R.color.status_new;
        switch (status) {
            case Order.STATUS_CONFIRMED: return R.color.status_confirmed;
            case Order.STATUS_SHIPPED: return R.color.status_shipped;
            case Order.STATUS_DELIVERED: return R.color.status_delivered;
            case Order.STATUS_CANCELLED: return R.color.status_cancelled;
            default: return R.color.status_new;
        }
    }
}
