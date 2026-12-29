# StyleShop — интернет-магазин одежды для Android

Учебный индивидуальный проект (блок 2 «Электронная коммерция»). Нативное Android-приложение на Java с локальной базой SQLite: каталог одежды с фильтрами по полу и категориям, выбор размера, корзина, оформление заказа со сменой статуса и панель администратора.

## Возможности

**Клиент**
- регистрация и вход, сессия в `SharedPreferences`;
- каталог: вкладки «Все / Женское / Мужское / Детское» (`TabLayout`), категории (`Spinner`), сетка карточек (`RecyclerView`);
- поиск в реальном времени (`SearchView`) по названию, бренду, категории и цвету;
- карточка товара: цвет, состав, **выбор размера** (`ChipGroup`), остаток выбранного размера;
- корзина по размерам: изменение количества, удаление с отменой (`Snackbar`), подсчёт суммы;
- оформление заказа: адрес, телефон, дата (`DatePicker`) и время (`TimePicker`) доставки;
- история заказов, отмена нового заказа; профиль; светлая / тёмная / системная тема.

**Администратор** (`admin`, пароль задаётся локально)
- товары с размерной сеткой и остатками по каждому размеру;
- категории (удаление непустой категории запрещено);
- все заказы и смена статусов (Новый → Подтверждён → Передан в доставку → Доставлен / Отменён).

## Соответствие требованиям

| Требование | Реализация |
|---|---|
| SQLiteOpenHelper | `data/DatabaseHelper.java` — схема, `onUpgrade`, начальные данные |
| Repository | `data/StoreRepository.java` — весь SQL изолирован от UI |
| CRUD в фоновом потоке | `ExecutorService` + `Handler(MainLooper)` |
| 3–4+ связанные таблицы с FOREIGN KEY | 7 таблиц: `users`, `categories`, `products`, `product_sizes`, `cart`, `orders`, `order_items` |
| Каталог с категориями (Spinner / TabLayout) | вкладки по полу — TabLayout, категория — Spinner |
| Корзина, количество, сумма | `CartFragment`, `CartAdapter` |
| Заказ со сменой статуса | `CheckoutActivity`, `OrderDetailActivity`, транзакции в репозитории |
| ConstraintLayout / LinearLayout | основные экраны — ConstraintLayout, вложенные элементы — LinearLayout |
| RecyclerView + кастомные адаптеры | `ProductAdapter`, `CartAdapter`, `OrderAdapter`, `OrderItemAdapter`, `AdminProductAdapter`, `CategoryAdapter` |
| ViewPager2 + TabLayout / фрагменты | панель администратора; фрагменты главного экрана |
| BottomNavigationView | главный экран: Главная, Поиск, Корзина, Профиль |
| Две ориентации с сохранением состояния | `layout-land` для входа, товара, корзины, оформления; 3 колонки каталога; `onSaveInstanceState` |
| strings / colors / dimens | все строки, цвета и размеры вынесены в ресурсы |
| Светлая и тёмная тема | `values/themes.xml`, `values-night/themes.xml`, переключатель в профиле |

## Технологии

Java 17 · Android SDK 35 (minSdk 24, Android 7.0+) · AndroidX AppCompat · Material Components 3 · ConstraintLayout · RecyclerView · ViewPager2 · SQLite

## Запуск

1. Разместить проект в пути **без кириллицы и пробелов**, например `C:\Projects\ClothesStore`.
2. Открыть папку в Android Studio (`File → Open`), дождаться Gradle Sync.
3. Создать эмулятор в Device Manager (или подключить телефон) и нажать **Run ▶**.

### Настройка администратора

Чтобы использовать панель администратора, до сборки добавьте в корневой файл `local.properties` строку `styleshop.adminPassword=ВАШ_ПАРОЛЬ` (замените значение на собственный пароль длиной от 8 символов). Вместо файла можно задать переменную окружения `STYLESHOP_ADMIN_PASSWORD`. Не публикуйте пароль или `local.properties`.

В новой локальной базе при первом запуске будет создан пользователь `admin` с указанным паролем. Без настройки приложение работает в режиме клиента. Для уже созданной базы новая настройка применяется после очистки данных приложения, при которой удаляются сохранённые данные.

Сборка APK: `./gradlew assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`.

## Структура проекта

```
app/src/main/java/com/example/clothesstore
├── data      — DatabaseHelper, StoreRepository
├── model     — сущности (в т.ч. ProductSize)
├── util      — сессия, валидация, форматирование, разбор размерной сетки
└── ui        — auth, main, product, order, admin, common
doc/          — документация
```

## Скриншоты

<!-- Добавьте скриншоты в doc/screenshots/ и раскомментируйте строки ниже -->
<!--
| Вход | Каталог | Товар и размер | Корзина |
|---|---|---|---|
| ![](doc/screenshots/login.png) | ![](doc/screenshots/catalog.png) | ![](doc/screenshots/product.png) | ![](doc/screenshots/cart.png) |

| Оформление | Заказ | Админ-панель | Тёмная тема |
|---|---|---|---|
| ![](doc/screenshots/checkout.png) | ![](doc/screenshots/order.png) | ![](doc/screenshots/admin.png) | ![](doc/screenshots/dark.png) |
-->

## Документация

- [Анализ предметной области и схема БД](doc/01_analysis.md)
- [Руководство пользователя](doc/02_user_guide.md)
- [Руководство системного администратора](doc/03_admin_guide.md)
- [План тестирования](doc/04_test_plan.md)
- [Этапы и канбан на GitHub](doc/05_github_plan.md)
