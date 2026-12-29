package com.example.clothesstore.model;

/** Категория товаров (таблица categories). */
public class Category {
    public long id;
    public String name;
    /** Количество товаров в категории (вычисляемое поле). */
    public int productCount;

    public Category() { }

    public Category(long id, String name) {
        this.id = id;
        this.name = name;
    }

    /** Используется ArrayAdapter для Spinner. */
    @Override
    public String toString() {
        return name;
    }
}
