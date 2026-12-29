package com.example.clothesstore.model;

import java.util.ArrayList;
import java.util.List;

/** Товар (таблица products). Остатки хранятся по размерам в таблице product_sizes. */
public class Product {
    public static final String GENDER_WOMEN = "women";
    public static final String GENDER_MEN = "men";
    public static final String GENDER_UNISEX = "unisex";
    public static final String GENDER_KIDS = "kids";

    /** Порядок для выбора в форме товара. */
    public static final String[] ALL_GENDERS = {GENDER_WOMEN, GENDER_MEN, GENDER_UNISEX, GENDER_KIDS};

    public long id;
    public long categoryId;
    public String categoryName;
    public String name;
    public String brand;
    public String gender;
    public String color;
    public String material;
    public String description;
    public double price;

    /** Суммарный остаток по всем размерам (вычисляемое поле). */
    public int totalStock;
    /** Размеры в наличии через пробел, например «S M L» (вычисляемое поле). */
    public String sizesInStock;
    /** Размеры с остатками — заполняются только для экрана деталей и формы редактирования. */
    public List<ProductSize> sizes = new ArrayList<>();
}
