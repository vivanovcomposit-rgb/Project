package com.example.clothesstore.data;

import static com.example.clothesstore.data.DatabaseHelper.*;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.clothesstore.model.CartItem;
import com.example.clothesstore.model.Category;
import com.example.clothesstore.model.Order;
import com.example.clothesstore.model.OrderItem;
import com.example.clothesstore.model.Product;
import com.example.clothesstore.model.ProductSize;
import com.example.clothesstore.model.User;
import com.example.clothesstore.util.PasswordUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Репозиторий — единственная точка доступа к БД.
 * Изолирует SQL-запросы от UI: все операции CRUD выполняются в фоновом потоке
 * (однопоточный ExecutorService), а результат возвращается в главный поток через Handler.
 */
public class StoreRepository {

    private static final String TAG = "StoreRepository";

    /** Результаты оформления заказа. */
    public static final long ORDER_ERROR_EMPTY_CART = -1;
    public static final long ORDER_ERROR_NO_STOCK = -2;
    public static final long ORDER_ERROR_DB = -3;

    /** Колбэк, вызываемый в главном потоке. */
    public interface Callback<T> {
        void onResult(T result);
    }

    private static volatile StoreRepository instance;

    private final DatabaseHelper helper;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static StoreRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (StoreRepository.class) {
                if (instance == null) {
                    instance = new StoreRepository(context);
                }
            }
        }
        return instance;
    }

    private StoreRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /** Выполняет задачу в фоне и передаёт результат в UI-поток. */
    private <T> void run(BackgroundTask<T> task, Callback<T> callback) {
        executor.execute(() -> {
            T result;
            try {
                result = task.execute();
            } catch (Exception e) {
                Log.e(TAG, "DB error", e);
                result = null;
            }
            final T r = result;
            if (callback != null) {
                mainHandler.post(() -> callback.onResult(r));
            }
        });
    }

    private interface BackgroundTask<T> {
        T execute();
    }

    // =====================================================================
    // Пользователи
    // =====================================================================

    /** Возвращает пользователя при верном логине/пароле, иначе null. */
    public void login(String login, String password, Callback<User> callback) {
        run(() -> {
            SQLiteDatabase db = helper.getReadableDatabase();
            try (Cursor c = db.query(T_USERS, null,
                    U_LOGIN + " = ? AND " + U_PASSWORD + " = ?",
                    new String[]{login, PasswordUtils.hash(password)}, null, null, null)) {
                return c.moveToFirst() ? readUser(c) : null;
            }
        }, callback);
    }

    /** Регистрирует клиента. Возвращает id нового пользователя или -1, если логин занят. */
    public void register(String login, String password, String name, String phone, Callback<Long> callback) {
        run(() -> {
            ContentValues cv = new ContentValues();
            cv.put(U_LOGIN, login);
            cv.put(U_PASSWORD, PasswordUtils.hash(password));
            cv.put(U_NAME, name);
            cv.put(U_PHONE, phone);
            cv.put(U_ROLE, User.ROLE_CLIENT);
            try {
                return helper.getWritableDatabase().insertOrThrow(T_USERS, null, cv);
            } catch (SQLiteConstraintException e) {
                return -1L;
            }
        }, callback);
    }

    public void getUser(long userId, Callback<User> callback) {
        run(() -> {
            try (Cursor c = helper.getReadableDatabase().query(T_USERS, null,
                    U_ID + " = ?", new String[]{String.valueOf(userId)}, null, null, null)) {
                return c.moveToFirst() ? readUser(c) : null;
            }
        }, callback);
    }

    public void updateProfile(User user, Callback<Boolean> callback) {
        run(() -> {
            ContentValues cv = new ContentValues();
            cv.put(U_NAME, user.name);
            cv.put(U_PHONE, user.phone);
            cv.put(U_ADDRESS, user.address);
            return helper.getWritableDatabase().update(T_USERS, cv,
                    U_ID + " = ?", new String[]{String.valueOf(user.id)}) > 0;
        }, callback);
    }

    private User readUser(Cursor c) {
        User u = new User();
        u.id = c.getLong(c.getColumnIndexOrThrow(U_ID));
        u.login = c.getString(c.getColumnIndexOrThrow(U_LOGIN));
        u.name = c.getString(c.getColumnIndexOrThrow(U_NAME));
        u.phone = c.getString(c.getColumnIndexOrThrow(U_PHONE));
        u.address = c.getString(c.getColumnIndexOrThrow(U_ADDRESS));
        u.role = c.getString(c.getColumnIndexOrThrow(U_ROLE));
        return u;
    }

    // =====================================================================
    // Категории
    // =====================================================================

    public void getCategories(Callback<List<Category>> callback) {
        run(() -> {
            List<Category> list = new ArrayList<>();
            String sql = "SELECT c." + C_ID + ", c." + C_NAME + ", COUNT(p." + P_ID + ") AS cnt"
                    + " FROM " + T_CATEGORIES + " c LEFT JOIN " + T_PRODUCTS + " p"
                    + " ON p." + P_CATEGORY_ID + " = c." + C_ID
                    + " GROUP BY c." + C_ID + " ORDER BY c." + C_NAME;
            try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
                while (c.moveToNext()) {
                    Category cat = new Category(c.getLong(0), c.getString(1));
                    cat.productCount = c.getInt(2);
                    list.add(cat);
                }
            }
            return list;
        }, callback);
    }

    /** Возвращает id новой категории или -1, если такое название уже есть. */
    public void addCategory(String name, Callback<Long> callback) {
        run(() -> {
            ContentValues cv = new ContentValues();
            cv.put(C_NAME, name);
            try {
                return helper.getWritableDatabase().insertOrThrow(T_CATEGORIES, null, cv);
            } catch (SQLiteConstraintException e) {
                return -1L;
            }
        }, callback);
    }

    /** Возвращает false, если название занято. */
    public void renameCategory(long id, String name, Callback<Boolean> callback) {
        run(() -> {
            ContentValues cv = new ContentValues();
            cv.put(C_NAME, name);
            try {
                return helper.getWritableDatabase().update(T_CATEGORIES, cv,
                        C_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
            } catch (SQLiteConstraintException e) {
                return false;
            }
        }, callback);
    }

    /** Удаление запрещено внешним ключом (ON DELETE RESTRICT), если в категории есть товары. */
    public void deleteCategory(long id, Callback<Boolean> callback) {
        run(() -> {
            try {
                return helper.getWritableDatabase().delete(T_CATEGORIES,
                        C_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
            } catch (SQLiteConstraintException e) {
                return false;
            }
        }, callback);
    }

    // =====================================================================
    // Товары и размеры
    // =====================================================================

    /** Товар + категория + суммарный остаток + размеры в наличии (в порядке добавления). */
    private static final String PRODUCT_SELECT =
            "SELECT p.*, c." + C_NAME + " AS category_name,"
                    + " (SELECT COALESCE(SUM(" + S_STOCK + "), 0) FROM " + T_SIZES
                    + " WHERE " + S_PRODUCT_ID + " = p." + P_ID + ") AS total_stock,"
                    + " (SELECT GROUP_CONCAT(" + S_SIZE + ", ' ') FROM (SELECT " + S_SIZE + " FROM " + T_SIZES
                    + " WHERE " + S_PRODUCT_ID + " = p." + P_ID + " AND " + S_STOCK + " > 0 ORDER BY " + S_ID + ")) AS sizes_in_stock"
                    + " FROM " + T_PRODUCTS + " p"
                    + " JOIN " + T_CATEGORIES + " c ON c." + C_ID + " = p." + P_CATEGORY_ID;

    /**
     * @param categoryId 0 — все категории
     * @param gender     null — для всех; women/men включают также унисекс; kids — только детское
     * @param query      строка поиска (может быть null)
     */
    public void getProducts(long categoryId, String gender, String query, Callback<List<Product>> callback) {
        run(() -> {
            StringBuilder sql = new StringBuilder(PRODUCT_SELECT).append(" WHERE 1=1");
            List<String> args = new ArrayList<>();
            if (categoryId > 0) {
                sql.append(" AND p.").append(P_CATEGORY_ID).append(" = ?");
                args.add(String.valueOf(categoryId));
            }
            if (gender != null) {
                if (Product.GENDER_KIDS.equals(gender)) {
                    sql.append(" AND p.").append(P_GENDER).append(" = ?");
                    args.add(gender);
                } else {
                    sql.append(" AND p.").append(P_GENDER).append(" IN (?, ?)");
                    args.add(gender);
                    args.add(Product.GENDER_UNISEX);
                }
            }
            sql.append(" ORDER BY p.").append(P_NAME);
            List<Product> list = new ArrayList<>();
            try (Cursor c = helper.getReadableDatabase().rawQuery(sql.toString(), args.toArray(new String[0]))) {
                while (c.moveToNext()) {
                    list.add(readProduct(c));
                }
            }
            // Поиск без учёта регистра выполняется в Java: встроенные LIKE/LOWER() в SQLite
            // не учитывают регистр кириллицы ("Худи" != "худи").
            if (query != null && !query.trim().isEmpty()) {
                String q = query.trim().toLowerCase(Locale.ROOT);
                List<Product> filtered = new ArrayList<>();
                for (Product p : list) {
                    if (contains(p.name, q) || contains(p.brand, q) || contains(p.categoryName, q)
                            || contains(p.color, q)) {
                        filtered.add(p);
                    }
                }
                return filtered;
            }
            return list;
        }, callback);
    }

    private static boolean contains(String value, String lowerQuery) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(lowerQuery);
    }

    /** Товар вместе со списком размеров. */
    public void getProduct(long id, Callback<Product> callback) {
        run(() -> {
            SQLiteDatabase db = helper.getReadableDatabase();
            Product p;
            try (Cursor c = db.rawQuery(PRODUCT_SELECT + " WHERE p." + P_ID + " = ?",
                    new String[]{String.valueOf(id)})) {
                if (!c.moveToFirst()) return null;
                p = readProduct(c);
            }
            p.sizes = readSizes(db, id);
            return p;
        }, callback);
    }

    private List<ProductSize> readSizes(SQLiteDatabase db, long productId) {
        List<ProductSize> list = new ArrayList<>();
        try (Cursor c = db.query(T_SIZES, null, S_PRODUCT_ID + " = ?",
                new String[]{String.valueOf(productId)}, null, null, S_ID)) {
            while (c.moveToNext()) {
                ProductSize s = new ProductSize();
                s.id = c.getLong(c.getColumnIndexOrThrow(S_ID));
                s.productId = productId;
                s.size = c.getString(c.getColumnIndexOrThrow(S_SIZE));
                s.stock = c.getInt(c.getColumnIndexOrThrow(S_STOCK));
                list.add(s);
            }
        }
        return list;
    }

    /**
     * Добавляет (id == 0) или обновляет товар и его размерную сетку в одной транзакции.
     * Размеры, которых нет в новом списке, удаляются (вместе с ними — позиции корзин).
     * Возвращает id товара или -1 при ошибке.
     */
    public void saveProduct(Product p, Callback<Long> callback) {
        run(() -> {
            SQLiteDatabase db = helper.getWritableDatabase();
            db.beginTransaction();
            try {
                ContentValues cv = new ContentValues();
                cv.put(P_CATEGORY_ID, p.categoryId);
                cv.put(P_NAME, p.name);
                cv.put(P_BRAND, p.brand);
                cv.put(P_GENDER, p.gender);
                cv.put(P_COLOR, p.color);
                cv.put(P_MATERIAL, p.material);
                cv.put(P_DESCRIPTION, p.description);
                cv.put(P_PRICE, p.price);
                long productId;
                if (p.id == 0) {
                    productId = db.insertOrThrow(T_PRODUCTS, null, cv);
                } else {
                    productId = p.id;
                    if (db.update(T_PRODUCTS, cv, P_ID + " = ?", new String[]{String.valueOf(productId)}) == 0) {
                        return -1L;
                    }
                }

                Set<String> keep = new HashSet<>();
                for (ProductSize s : p.sizes) {
                    keep.add(s.size);
                    ContentValues sv = new ContentValues();
                    sv.put(S_STOCK, s.stock);
                    int updated = db.update(T_SIZES, sv, S_PRODUCT_ID + " = ? AND " + S_SIZE + " = ?",
                            new String[]{String.valueOf(productId), s.size});
                    if (updated == 0) {
                        sv.put(S_PRODUCT_ID, productId);
                        sv.put(S_SIZE, s.size);
                        db.insertOrThrow(T_SIZES, null, sv);
                    }
                }
                for (ProductSize old : readSizes(db, productId)) {
                    if (!keep.contains(old.size)) {
                        db.delete(T_SIZES, S_ID + " = ?", new String[]{String.valueOf(old.id)});
                    }
                }
                db.setTransactionSuccessful();
                return productId;
            } catch (Exception e) {
                Log.e(TAG, "saveProduct failed", e);
                return -1L;
            } finally {
                db.endTransaction();
            }
        }, callback);
    }

    public void deleteProduct(long id, Callback<Boolean> callback) {
        run(() -> helper.getWritableDatabase().delete(T_PRODUCTS,
                P_ID + " = ?", new String[]{String.valueOf(id)}) > 0, callback);
    }

    private Product readProduct(Cursor c) {
        Product p = new Product();
        p.id = c.getLong(c.getColumnIndexOrThrow(P_ID));
        p.categoryId = c.getLong(c.getColumnIndexOrThrow(P_CATEGORY_ID));
        p.categoryName = c.getString(c.getColumnIndexOrThrow("category_name"));
        p.name = c.getString(c.getColumnIndexOrThrow(P_NAME));
        p.brand = c.getString(c.getColumnIndexOrThrow(P_BRAND));
        p.gender = c.getString(c.getColumnIndexOrThrow(P_GENDER));
        p.color = c.getString(c.getColumnIndexOrThrow(P_COLOR));
        p.material = c.getString(c.getColumnIndexOrThrow(P_MATERIAL));
        p.description = c.getString(c.getColumnIndexOrThrow(P_DESCRIPTION));
        p.price = c.getDouble(c.getColumnIndexOrThrow(P_PRICE));
        p.totalStock = c.getInt(c.getColumnIndexOrThrow("total_stock"));
        p.sizesInStock = c.getString(c.getColumnIndexOrThrow("sizes_in_stock"));
        return p;
    }

    // =====================================================================
    // Корзина
    // =====================================================================

    public void getCart(long userId, Callback<List<CartItem>> callback) {
        run(() -> readCart(helper.getReadableDatabase(), userId), callback);
    }

    private List<CartItem> readCart(SQLiteDatabase db, long userId) {
        String sql = "SELECT ca." + CA_ID + ", ca." + CA_SIZE_ID + ", ca." + CA_QUANTITY
                + ", s." + S_SIZE + ", s." + S_STOCK
                + ", p." + P_ID + ", p." + P_NAME + ", p." + P_BRAND + ", p." + P_COLOR + ", p." + P_PRICE
                + ", c." + C_NAME
                + " FROM " + T_CART + " ca"
                + " JOIN " + T_SIZES + " s ON s." + S_ID + " = ca." + CA_SIZE_ID
                + " JOIN " + T_PRODUCTS + " p ON p." + P_ID + " = s." + S_PRODUCT_ID
                + " JOIN " + T_CATEGORIES + " c ON c." + C_ID + " = p." + P_CATEGORY_ID
                + " WHERE ca." + CA_USER_ID + " = ? ORDER BY ca." + CA_ID;
        List<CartItem> list = new ArrayList<>();
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) {
                CartItem item = new CartItem();
                item.id = c.getLong(0);
                item.sizeId = c.getLong(1);
                item.quantity = c.getInt(2);
                item.size = c.getString(3);
                item.stock = c.getInt(4);
                item.productId = c.getLong(5);
                item.productName = c.getString(6);
                item.brand = c.getString(7);
                item.color = c.getString(8);
                item.price = c.getDouble(9);
                item.categoryName = c.getString(10);
                list.add(item);
            }
        }
        return list;
    }

    /**
     * Добавляет выбранный размер товара в корзину (или увеличивает количество).
     * Возвращает false, если суммарное количество превышает остаток этого размера.
     */
    public void addToCart(long userId, long sizeId, int quantity, Callback<Boolean> callback) {
        run(() -> {
            SQLiteDatabase db = helper.getWritableDatabase();
            db.beginTransaction();
            try {
                int stock = 0;
                try (Cursor c = db.query(T_SIZES, new String[]{S_STOCK}, S_ID + " = ?",
                        new String[]{String.valueOf(sizeId)}, null, null, null)) {
                    if (c.moveToFirst()) stock = c.getInt(0);
                }
                int current = 0;
                long cartId = 0;
                try (Cursor c = db.query(T_CART, new String[]{CA_ID, CA_QUANTITY},
                        CA_USER_ID + " = ? AND " + CA_SIZE_ID + " = ?",
                        new String[]{String.valueOf(userId), String.valueOf(sizeId)}, null, null, null)) {
                    if (c.moveToFirst()) {
                        cartId = c.getLong(0);
                        current = c.getInt(1);
                    }
                }
                int total = current + quantity;
                if (total > stock) {
                    return false;
                }
                ContentValues cv = new ContentValues();
                cv.put(CA_QUANTITY, total);
                if (cartId > 0) {
                    db.update(T_CART, cv, CA_ID + " = ?", new String[]{String.valueOf(cartId)});
                } else {
                    cv.put(CA_USER_ID, userId);
                    cv.put(CA_SIZE_ID, sizeId);
                    db.insertOrThrow(T_CART, null, cv);
                }
                db.setTransactionSuccessful();
                return true;
            } finally {
                db.endTransaction();
            }
        }, callback);
    }

    public void updateCartQuantity(long cartId, int quantity, Callback<Boolean> callback) {
        run(() -> {
            ContentValues cv = new ContentValues();
            cv.put(CA_QUANTITY, quantity);
            return helper.getWritableDatabase().update(T_CART, cv,
                    CA_ID + " = ?", new String[]{String.valueOf(cartId)}) > 0;
        }, callback);
    }

    public void removeCartItem(long cartId, Callback<Boolean> callback) {
        run(() -> helper.getWritableDatabase().delete(T_CART,
                CA_ID + " = ?", new String[]{String.valueOf(cartId)}) > 0, callback);
    }

    // =====================================================================
    // Заказы
    // =====================================================================

    /**
     * Оформляет заказ из корзины пользователя в одной транзакции:
     * проверка остатков по размерам → запись orders и order_items → списание остатков → очистка корзины.
     *
     * @return id заказа или один из кодов ORDER_ERROR_*
     */
    public void placeOrder(Order order, Callback<Long> callback) {
        run(() -> {
            SQLiteDatabase db = helper.getWritableDatabase();
            db.beginTransaction();
            try {
                List<CartItem> cart = readCart(db, order.userId);
                if (cart.isEmpty()) return ORDER_ERROR_EMPTY_CART;
                double total = 0;
                for (CartItem item : cart) {
                    if (item.quantity > item.stock) return ORDER_ERROR_NO_STOCK;
                    total += item.getSum();
                }
                ContentValues ov = new ContentValues();
                ov.put(O_USER_ID, order.userId);
                ov.put(O_CREATED_AT, System.currentTimeMillis());
                ov.put(O_STATUS, Order.STATUS_NEW);
                ov.put(O_TOTAL, total);
                ov.put(O_ADDRESS, order.address);
                ov.put(O_PHONE, order.phone);
                ov.put(O_DELIVERY_DATE, order.deliveryDate);
                ov.put(O_DELIVERY_TIME, order.deliveryTime);
                ov.put(O_COMMENT, order.comment);
                long orderId = db.insertOrThrow(T_ORDERS, null, ov);

                for (CartItem item : cart) {
                    ContentValues iv = new ContentValues();
                    iv.put(OI_ORDER_ID, orderId);
                    iv.put(OI_PRODUCT_ID, item.productId);
                    iv.put(OI_SIZE_ID, item.sizeId);
                    iv.put(OI_PRODUCT_NAME, item.productName);
                    iv.put(OI_SIZE, item.size);
                    iv.put(OI_QUANTITY, item.quantity);
                    iv.put(OI_PRICE, item.price);
                    db.insertOrThrow(T_ORDER_ITEMS, null, iv);
                    db.execSQL("UPDATE " + T_SIZES + " SET " + S_STOCK + " = " + S_STOCK + " - ? WHERE " + S_ID + " = ?",
                            new Object[]{item.quantity, item.sizeId});
                }
                db.delete(T_CART, CA_USER_ID + " = ?", new String[]{String.valueOf(order.userId)});
                db.setTransactionSuccessful();
                return orderId;
            } catch (Exception e) {
                Log.e(TAG, "placeOrder failed", e);
                return ORDER_ERROR_DB;
            } finally {
                db.endTransaction();
            }
        }, callback);
    }

    private static final String ORDER_SELECT =
            "SELECT o.*, u." + U_LOGIN + " AS user_login,"
                    + " (SELECT COALESCE(SUM(" + OI_QUANTITY + "), 0) FROM " + T_ORDER_ITEMS
                    + " WHERE " + OI_ORDER_ID + " = o." + O_ID + ") AS item_count"
                    + " FROM " + T_ORDERS + " o JOIN " + T_USERS + " u ON u." + U_ID + " = o." + O_USER_ID;

    /** @param userId id клиента или -1 для всех заказов (панель администратора) */
    public void getOrders(long userId, Callback<List<Order>> callback) {
        run(() -> {
            String sql = ORDER_SELECT
                    + (userId > 0 ? " WHERE o." + O_USER_ID + " = ?" : "")
                    + " ORDER BY o." + O_CREATED_AT + " DESC";
            String[] args = userId > 0 ? new String[]{String.valueOf(userId)} : null;
            List<Order> list = new ArrayList<>();
            try (Cursor c = helper.getReadableDatabase().rawQuery(sql, args)) {
                while (c.moveToNext()) list.add(readOrder(c));
            }
            return list;
        }, callback);
    }

    public void getOrder(long orderId, Callback<Order> callback) {
        run(() -> {
            try (Cursor c = helper.getReadableDatabase().rawQuery(ORDER_SELECT + " WHERE o." + O_ID + " = ?",
                    new String[]{String.valueOf(orderId)})) {
                return c.moveToFirst() ? readOrder(c) : null;
            }
        }, callback);
    }

    public void getOrderItems(long orderId, Callback<List<OrderItem>> callback) {
        run(() -> {
            List<OrderItem> list = new ArrayList<>();
            try (Cursor c = helper.getReadableDatabase().query(T_ORDER_ITEMS, null,
                    OI_ORDER_ID + " = ?", new String[]{String.valueOf(orderId)}, null, null, OI_ID)) {
                while (c.moveToNext()) {
                    OrderItem i = new OrderItem();
                    i.id = c.getLong(c.getColumnIndexOrThrow(OI_ID));
                    i.orderId = c.getLong(c.getColumnIndexOrThrow(OI_ORDER_ID));
                    i.productId = c.isNull(c.getColumnIndexOrThrow(OI_PRODUCT_ID))
                            ? 0 : c.getLong(c.getColumnIndexOrThrow(OI_PRODUCT_ID));
                    i.productName = c.getString(c.getColumnIndexOrThrow(OI_PRODUCT_NAME));
                    i.size = c.getString(c.getColumnIndexOrThrow(OI_SIZE));
                    i.quantity = c.getInt(c.getColumnIndexOrThrow(OI_QUANTITY));
                    i.price = c.getDouble(c.getColumnIndexOrThrow(OI_PRICE));
                    list.add(i);
                }
            }
            return list;
        }, callback);
    }

    /**
     * Меняет статус заказа. При отмене заказа вещи возвращаются на склад (по размерам),
     * при восстановлении из отмены — снова списываются.
     */
    public void updateOrderStatus(long orderId, String newStatus, Callback<Boolean> callback) {
        run(() -> {
            SQLiteDatabase db = helper.getWritableDatabase();
            db.beginTransaction();
            try {
                String oldStatus = null;
                try (Cursor c = db.query(T_ORDERS, new String[]{O_STATUS}, O_ID + " = ?",
                        new String[]{String.valueOf(orderId)}, null, null, null)) {
                    if (c.moveToFirst()) oldStatus = c.getString(0);
                }
                if (oldStatus == null) return false;
                boolean wasCancelled = Order.STATUS_CANCELLED.equals(oldStatus);
                boolean nowCancelled = Order.STATUS_CANCELLED.equals(newStatus);
                if (wasCancelled != nowCancelled) {
                    String sign = nowCancelled ? "+" : "-";
                    db.execSQL("UPDATE " + T_SIZES + " SET " + S_STOCK + " = " + S_STOCK + " " + sign
                            + " (SELECT oi." + OI_QUANTITY + " FROM " + T_ORDER_ITEMS + " oi WHERE oi."
                            + OI_ORDER_ID + " = ? AND oi." + OI_SIZE_ID + " = " + T_SIZES + "." + S_ID + ")"
                            + " WHERE " + S_ID + " IN (SELECT " + OI_SIZE_ID + " FROM " + T_ORDER_ITEMS
                            + " WHERE " + OI_ORDER_ID + " = ?)", new Object[]{orderId, orderId});
                }
                ContentValues cv = new ContentValues();
                cv.put(O_STATUS, newStatus);
                db.update(T_ORDERS, cv, O_ID + " = ?", new String[]{String.valueOf(orderId)});
                db.setTransactionSuccessful();
                return true;
            } catch (SQLiteConstraintException e) {
                // например, остатка не хватает для восстановления отменённого заказа
                return false;
            } finally {
                db.endTransaction();
            }
        }, callback);
    }

    private Order readOrder(Cursor c) {
        Order o = new Order();
        o.id = c.getLong(c.getColumnIndexOrThrow(O_ID));
        o.userId = c.getLong(c.getColumnIndexOrThrow(O_USER_ID));
        o.userLogin = c.getString(c.getColumnIndexOrThrow("user_login"));
        o.createdAt = c.getLong(c.getColumnIndexOrThrow(O_CREATED_AT));
        o.status = c.getString(c.getColumnIndexOrThrow(O_STATUS));
        o.total = c.getDouble(c.getColumnIndexOrThrow(O_TOTAL));
        o.address = c.getString(c.getColumnIndexOrThrow(O_ADDRESS));
        o.phone = c.getString(c.getColumnIndexOrThrow(O_PHONE));
        o.deliveryDate = c.getString(c.getColumnIndexOrThrow(O_DELIVERY_DATE));
        o.deliveryTime = c.getString(c.getColumnIndexOrThrow(O_DELIVERY_TIME));
        o.comment = c.getString(c.getColumnIndexOrThrow(O_COMMENT));
        o.itemCount = c.getInt(c.getColumnIndexOrThrow("item_count"));
        return o;
    }
}
