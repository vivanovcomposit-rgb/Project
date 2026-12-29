package com.example.clothesstore.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.clothesstore.model.Product;
import com.example.clothesstore.model.User;
import com.example.clothesstore.BuildConfig;

/**
 * Управление локальной базой данных SQLite: создание схемы, обновление версий
 * и начальное наполнение (категории, товары с размерами, учётная запись администратора).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "stylestore.db";
    public static final int DB_VERSION = 1;

    // ---------- users ----------
    public static final String T_USERS = "users";
    public static final String U_ID = "_id";
    public static final String U_LOGIN = "login";
    public static final String U_PASSWORD = "password_hash";
    public static final String U_NAME = "name";
    public static final String U_PHONE = "phone";
    public static final String U_ADDRESS = "address";
    public static final String U_ROLE = "role";

    // ---------- categories ----------
    public static final String T_CATEGORIES = "categories";
    public static final String C_ID = "_id";
    public static final String C_NAME = "name";

    // ---------- products ----------
    public static final String T_PRODUCTS = "products";
    public static final String P_ID = "_id";
    public static final String P_CATEGORY_ID = "category_id";
    public static final String P_NAME = "name";
    public static final String P_BRAND = "brand";
    public static final String P_GENDER = "gender";
    public static final String P_COLOR = "color";
    public static final String P_MATERIAL = "material";
    public static final String P_DESCRIPTION = "description";
    public static final String P_PRICE = "price";

    // ---------- product_sizes ----------
    public static final String T_SIZES = "product_sizes";
    public static final String S_ID = "_id";
    public static final String S_PRODUCT_ID = "product_id";
    public static final String S_SIZE = "size";
    public static final String S_STOCK = "stock";

    // ---------- cart ----------
    public static final String T_CART = "cart";
    public static final String CA_ID = "_id";
    public static final String CA_USER_ID = "user_id";
    public static final String CA_SIZE_ID = "size_id";
    public static final String CA_QUANTITY = "quantity";

    // ---------- orders ----------
    public static final String T_ORDERS = "orders";
    public static final String O_ID = "_id";
    public static final String O_USER_ID = "user_id";
    public static final String O_CREATED_AT = "created_at";
    public static final String O_STATUS = "status";
    public static final String O_TOTAL = "total";
    public static final String O_ADDRESS = "address";
    public static final String O_PHONE = "phone";
    public static final String O_DELIVERY_DATE = "delivery_date";
    public static final String O_DELIVERY_TIME = "delivery_time";
    public static final String O_COMMENT = "comment";

    // ---------- order_items ----------
    public static final String T_ORDER_ITEMS = "order_items";
    public static final String OI_ID = "_id";
    public static final String OI_ORDER_ID = "order_id";
    public static final String OI_PRODUCT_ID = "product_id";
    public static final String OI_SIZE_ID = "size_id";
    public static final String OI_PRODUCT_NAME = "product_name";
    public static final String OI_SIZE = "size";
    public static final String OI_QUANTITY = "quantity";
    public static final String OI_PRICE = "price";

    private static final String SQL_CREATE_USERS =
            "CREATE TABLE " + T_USERS + " ("
                    + U_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + U_LOGIN + " TEXT NOT NULL UNIQUE, "
                    + U_PASSWORD + " TEXT NOT NULL, "
                    + U_NAME + " TEXT NOT NULL, "
                    + U_PHONE + " TEXT, "
                    + U_ADDRESS + " TEXT, "
                    + U_ROLE + " TEXT NOT NULL DEFAULT '" + User.ROLE_CLIENT + "' "
                    + "CHECK (" + U_ROLE + " IN ('" + User.ROLE_CLIENT + "','" + User.ROLE_ADMIN + "')))";

    private static final String SQL_CREATE_CATEGORIES =
            "CREATE TABLE " + T_CATEGORIES + " ("
                    + C_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + C_NAME + " TEXT NOT NULL UNIQUE)";

    private static final String SQL_CREATE_PRODUCTS =
            "CREATE TABLE " + T_PRODUCTS + " ("
                    + P_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + P_CATEGORY_ID + " INTEGER NOT NULL, "
                    + P_NAME + " TEXT NOT NULL, "
                    + P_BRAND + " TEXT, "
                    + P_GENDER + " TEXT NOT NULL DEFAULT '" + Product.GENDER_UNISEX + "' CHECK (" + P_GENDER
                    + " IN ('" + Product.GENDER_WOMEN + "','" + Product.GENDER_MEN + "','"
                    + Product.GENDER_UNISEX + "','" + Product.GENDER_KIDS + "')), "
                    + P_COLOR + " TEXT, "
                    + P_MATERIAL + " TEXT, "
                    + P_DESCRIPTION + " TEXT, "
                    + P_PRICE + " REAL NOT NULL CHECK (" + P_PRICE + " >= 0), "
                    + "FOREIGN KEY (" + P_CATEGORY_ID + ") REFERENCES " + T_CATEGORIES + "(" + C_ID + ") "
                    + "ON UPDATE CASCADE ON DELETE RESTRICT)";

    private static final String SQL_CREATE_SIZES =
            "CREATE TABLE " + T_SIZES + " ("
                    + S_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + S_PRODUCT_ID + " INTEGER NOT NULL, "
                    + S_SIZE + " TEXT NOT NULL, "
                    + S_STOCK + " INTEGER NOT NULL DEFAULT 0 CHECK (" + S_STOCK + " >= 0), "
                    + "UNIQUE (" + S_PRODUCT_ID + ", " + S_SIZE + "), "
                    + "FOREIGN KEY (" + S_PRODUCT_ID + ") REFERENCES " + T_PRODUCTS + "(" + P_ID + ") ON DELETE CASCADE)";

    private static final String SQL_CREATE_CART =
            "CREATE TABLE " + T_CART + " ("
                    + CA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + CA_USER_ID + " INTEGER NOT NULL, "
                    + CA_SIZE_ID + " INTEGER NOT NULL, "
                    + CA_QUANTITY + " INTEGER NOT NULL DEFAULT 1 CHECK (" + CA_QUANTITY + " > 0), "
                    + "UNIQUE (" + CA_USER_ID + ", " + CA_SIZE_ID + "), "
                    + "FOREIGN KEY (" + CA_USER_ID + ") REFERENCES " + T_USERS + "(" + U_ID + ") ON DELETE CASCADE, "
                    + "FOREIGN KEY (" + CA_SIZE_ID + ") REFERENCES " + T_SIZES + "(" + S_ID + ") ON DELETE CASCADE)";

    private static final String SQL_CREATE_ORDERS =
            "CREATE TABLE " + T_ORDERS + " ("
                    + O_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + O_USER_ID + " INTEGER NOT NULL, "
                    + O_CREATED_AT + " INTEGER NOT NULL, "
                    + O_STATUS + " TEXT NOT NULL DEFAULT 'NEW', "
                    + O_TOTAL + " REAL NOT NULL, "
                    + O_ADDRESS + " TEXT NOT NULL, "
                    + O_PHONE + " TEXT NOT NULL, "
                    + O_DELIVERY_DATE + " TEXT NOT NULL, "
                    + O_DELIVERY_TIME + " TEXT NOT NULL, "
                    + O_COMMENT + " TEXT, "
                    + "FOREIGN KEY (" + O_USER_ID + ") REFERENCES " + T_USERS + "(" + U_ID + ") ON DELETE CASCADE)";

    private static final String SQL_CREATE_ORDER_ITEMS =
            "CREATE TABLE " + T_ORDER_ITEMS + " ("
                    + OI_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + OI_ORDER_ID + " INTEGER NOT NULL, "
                    + OI_PRODUCT_ID + " INTEGER, "
                    + OI_SIZE_ID + " INTEGER, "
                    + OI_PRODUCT_NAME + " TEXT NOT NULL, "
                    + OI_SIZE + " TEXT NOT NULL, "
                    + OI_QUANTITY + " INTEGER NOT NULL CHECK (" + OI_QUANTITY + " > 0), "
                    + OI_PRICE + " REAL NOT NULL, "
                    + "FOREIGN KEY (" + OI_ORDER_ID + ") REFERENCES " + T_ORDERS + "(" + O_ID + ") ON DELETE CASCADE, "
                    + "FOREIGN KEY (" + OI_PRODUCT_ID + ") REFERENCES " + T_PRODUCTS + "(" + P_ID + ") ON DELETE SET NULL, "
                    + "FOREIGN KEY (" + OI_SIZE_ID + ") REFERENCES " + T_SIZES + "(" + S_ID + ") ON DELETE SET NULL)";

    private static final String[] CLOTHES_SIZES = {"XS", "S", "M", "L", "XL"};

    private static volatile DatabaseHelper instance;

    public static DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (DatabaseHelper.class) {
                if (instance == null) {
                    instance = new DatabaseHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // Без этого SQLite игнорирует FOREIGN KEY
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_USERS);
        db.execSQL(SQL_CREATE_CATEGORIES);
        db.execSQL(SQL_CREATE_PRODUCTS);
        db.execSQL(SQL_CREATE_SIZES);
        db.execSQL(SQL_CREATE_CART);
        db.execSQL(SQL_CREATE_ORDERS);
        db.execSQL(SQL_CREATE_ORDER_ITEMS);
        db.execSQL("CREATE INDEX idx_products_category ON " + T_PRODUCTS + "(" + P_CATEGORY_ID + ")");
        db.execSQL("CREATE INDEX idx_sizes_product ON " + T_SIZES + "(" + S_PRODUCT_ID + ")");
        db.execSQL("CREATE INDEX idx_orders_user ON " + T_ORDERS + "(" + O_USER_ID + ")");
        db.execSQL("CREATE INDEX idx_order_items_order ON " + T_ORDER_ITEMS + "(" + OI_ORDER_ID + ")");
        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Простая стратегия миграции для учебного проекта: пересоздание схемы.
        db.execSQL("DROP TABLE IF EXISTS " + T_ORDER_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + T_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + T_CART);
        db.execSQL("DROP TABLE IF EXISTS " + T_SIZES);
        db.execSQL("DROP TABLE IF EXISTS " + T_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + T_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + T_USERS);
        onCreate(db);
    }

    /** Начальные данные: администратор, категории, товары и остатки по размерам. */
    private void seed(SQLiteDatabase db) {
        // The administrator is provisioned only when a local build password is configured.
        if (!BuildConfig.INITIAL_ADMIN_PASSWORD_HASH.isEmpty()) {
            ContentValues admin = new ContentValues();
            admin.put(U_LOGIN, "admin");
            admin.put(U_PASSWORD, BuildConfig.INITIAL_ADMIN_PASSWORD_HASH);
            admin.put(U_NAME, "Администратор");
            admin.put(U_PHONE, "+7 900 000-00-00");
            admin.put(U_ADDRESS, "Склад магазина");
            admin.put(U_ROLE, User.ROLE_ADMIN);
            db.insert(T_USERS, null, admin);
        }

        long tees = insertCategory(db, "Футболки");
        long hoodies = insertCategory(db, "Худи и свитшоты");
        long pants = insertCategory(db, "Джинсы и брюки");
        long outer = insertCategory(db, "Верхняя одежда");
        long dresses = insertCategory(db, "Платья и юбки");
        long shoes = insertCategory(db, "Обувь");
        long acc = insertCategory(db, "Аксессуары");

        String W = Product.GENDER_WOMEN, M = Product.GENDER_MEN, U = Product.GENDER_UNISEX, K = Product.GENDER_KIDS;
        String[] std = CLOTHES_SIZES;

        insertProduct(db, tees, "Футболка оверсайз", "Basic Line", U, "Белый", "100% хлопок",
                "Свободный крой, плотный трикотаж 220 г/м², спущенное плечо.", 1490, std, 6, 10, 12, 8, 4);
        insertProduct(db, tees, "Футболка с принтом «Город»", "Urban Wave", M, "Чёрный", "95% хлопок, 5% эластан",
                "Прямой крой, принт шелкографией на груди.", 1990, std, 0, 5, 7, 6, 3);
        insertProduct(db, tees, "Топ в рубчик", "Mira", W, "Молочный", "92% хлопок, 8% эластан",
                "Облегающий укороченный топ из трикотажа в рубчик.", 1290, std, 5, 8, 6, 3, 0);

        insertProduct(db, hoodies, "Худи на флисе", "North Peak", U, "Серый меланж", "80% хлопок, 20% полиэстер",
                "Тёплое худи с капюшоном и карманом-кенгуру, внутри мягкий флис.", 3990, std, 3, 6, 9, 7, 5);
        insertProduct(db, hoodies, "Свитшот базовый", "Basic Line", W, "Пудровый", "100% хлопок",
                "Свитшот свободного кроя с манжетами в рубчик.", 2790, std, 4, 6, 6, 2, 0);

        insertProduct(db, pants, "Джинсы straight fit", "Denim Co.", M, "Синий", "99% хлопок, 1% эластан",
                "Классические прямые джинсы средней посадки.", 4490,
                new String[]{"30", "32", "34", "36"}, 5, 8, 6, 3);
        insertProduct(db, pants, "Джинсы mom fit", "Denim Co.", W, "Голубой", "100% хлопок",
                "Высокая посадка, свободные в бёдрах, зауженные к низу.", 4290,
                new String[]{"26", "28", "30", "32"}, 4, 7, 5, 2);
        insertProduct(db, pants, "Брюки карго", "Urban Wave", U, "Хаки", "100% хлопок",
                "Брюки с объёмными карманами и регулируемыми манжетами.", 3590, std, 2, 5, 6, 4, 2);

        insertProduct(db, outer, "Пуховик укороченный", "North Peak", W, "Чёрный", "Нейлон, наполнитель — пух 80%",
                "Тёплый пуховик с воротником-стойкой, до −25 °C.", 11990, std, 2, 4, 4, 2, 0);
        insertProduct(db, outer, "Куртка-бомбер", "Urban Wave", M, "Оливковый", "100% полиэстер",
                "Лёгкий бомбер на подкладке, манжеты и низ в рубчик.", 6490, std, 0, 3, 5, 4, 2);

        insertProduct(db, dresses, "Платье миди", "Mira", W, "Изумрудный", "100% вискоза",
                "Струящееся платье с запахом и поясом.", 4990, std, 3, 5, 4, 2, 1);
        insertProduct(db, dresses, "Юбка плиссе", "Mira", W, "Бежевый", "100% полиэстер",
                "Юбка миди на эластичном поясе.", 2990, std, 4, 6, 5, 3, 0);

        insertProduct(db, shoes, "Кеды низкие", "Step", U, "Белый", "Натуральная кожа",
                "Классические кеды на вулканизированной подошве.", 5490,
                new String[]{"37", "38", "39", "40", "41", "42", "43"}, 2, 3, 4, 5, 5, 4, 2);
        insertProduct(db, shoes, "Детские кроссовки", "Step Kids", K, "Синий", "Текстиль, синтетика",
                "Лёгкие кроссовки на липучках.", 2990,
                new String[]{"28", "29", "30", "31", "32"}, 3, 4, 4, 3, 2);

        insertProduct(db, acc, "Шапка бини", "North Peak", U, "Горчичный", "50% шерсть, 50% акрил",
                "Тёплая вязаная шапка с отворотом.", 1190, new String[]{"ONE SIZE"}, 20);
        insertProduct(db, acc, "Детский комбинезон", "Step Kids", K, "Розовый", "Мембрана, утеплитель 200 г",
                "Зимний комбинезон с капюшоном, до −30 °C.", 6990,
                new String[]{"98", "104", "110", "116"}, 2, 3, 3, 2);
    }

    private long insertCategory(SQLiteDatabase db, String name) {
        ContentValues cv = new ContentValues();
        cv.put(C_NAME, name);
        return db.insert(T_CATEGORIES, null, cv);
    }

    /** Добавляет товар и остатки: sizes[i] → stocks[i]. */
    private void insertProduct(SQLiteDatabase db, long categoryId, String name, String brand, String gender,
                               String color, String material, String description, double price,
                               String[] sizes, int... stocks) {
        ContentValues cv = new ContentValues();
        cv.put(P_CATEGORY_ID, categoryId);
        cv.put(P_NAME, name);
        cv.put(P_BRAND, brand);
        cv.put(P_GENDER, gender);
        cv.put(P_COLOR, color);
        cv.put(P_MATERIAL, material);
        cv.put(P_DESCRIPTION, description);
        cv.put(P_PRICE, price);
        long productId = db.insert(T_PRODUCTS, null, cv);
        for (int i = 0; i < sizes.length && i < stocks.length; i++) {
            ContentValues sv = new ContentValues();
            sv.put(S_PRODUCT_ID, productId);
            sv.put(S_SIZE, sizes[i]);
            sv.put(S_STOCK, stocks[i]);
            db.insert(T_SIZES, null, sv);
        }
    }
}
