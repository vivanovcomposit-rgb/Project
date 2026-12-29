package com.example.clothesstore.model;

/** Размер товара и его остаток на складе (таблица product_sizes). */
public class ProductSize {
    public long id;
    public long productId;
    public String size;
    public int stock;

    public ProductSize() { }

    public ProductSize(String size, int stock) {
        this.size = size;
        this.stock = stock;
    }
}
