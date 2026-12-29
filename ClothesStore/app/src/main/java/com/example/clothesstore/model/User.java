package com.example.clothesstore.model;

/** Пользователь приложения (таблица users). */
public class User {
    public static final String ROLE_CLIENT = "client";
    public static final String ROLE_ADMIN = "admin";

    public long id;
    public String login;
    public String name;
    public String phone;
    public String address;
    public String role;

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }
}
