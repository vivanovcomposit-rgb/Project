package com.example.clothesstore.model;

/** Позиция корзины: конкретный размер товара и количество. */
public class CartItem {
    public long id;
    public long productId;
    public long sizeId;
    public String size;
    public String productName;
    public String brand;
    public String color;
    public String categoryName;
    public double price;
    public int quantity;
    /** Остаток выбранного размера. */
    public int stock;

    public double getSum() {
        return price * quantity;
    }
}
