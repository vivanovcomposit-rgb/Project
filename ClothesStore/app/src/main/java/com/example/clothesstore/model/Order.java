package com.example.clothesstore.model;

/** Заказ (таблица orders). */
public class Order {
    public static final String STATUS_NEW = "NEW";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_SHIPPED = "SHIPPED";
    public static final String STATUS_DELIVERED = "DELIVERED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    /** Порядок статусов для выбора администратором. */
    public static final String[] ALL_STATUSES = {
            STATUS_NEW, STATUS_CONFIRMED, STATUS_SHIPPED, STATUS_DELIVERED, STATUS_CANCELLED
    };

    public long id;
    public long userId;
    public String userLogin;
    public long createdAt;
    public String status;
    public double total;
    public String address;
    public String phone;
    public String deliveryDate;
    public String deliveryTime;
    public String comment;
    public int itemCount;
}
