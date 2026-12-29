package com.example.clothesstore.model;

/** Позиция заказа (таблица order_items). */
public class OrderItem {
    public long id;
    public long orderId;
    public long productId;
    public String productName;
    public String size;
    public int quantity;
    public double price;

    public double getSum() {
        return price * quantity;
    }
}
