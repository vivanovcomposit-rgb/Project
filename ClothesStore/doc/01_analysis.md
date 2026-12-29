# Раздел 1. Анализ предметной области

## 1.1. Назначение приложения

**StyleShop** — мобильное приложение интернет-магазина одежды и обуви для ОС Android. Оно автоматизирует продажу одежды с мобильных устройств: просмотр каталога по полу и категориям, выбор размера, формирование корзины, оформление заказа и его обработку сотрудниками магазина.

Цель — повысить эффективность взаимодействия покупателя с магазином за счёт автономного мобильного интерфейса с локальным хранением данных (SQLite). Сеть не требуется: все данные хранятся в локальной базе на устройстве.

**Особенность предметной области:** у одной модели одежды несколько размеров, и остаток на складе ведётся отдельно по каждому размеру. Поэтому в корзину и в заказ попадает не просто товар, а конкретный размер.

## 1.2. Роли пользователей

| Роль | Возможности |
|---|---|
| **Клиент** | Регистрация и вход; просмотр каталога с фильтрами по полу (вкладки) и категории (выпадающий список); поиск; карточка товара с выбором размера; корзина (изменение количества, удаление, подсчёт суммы); оформление заказа с датой и временем доставки; история заказов и отмена нового заказа; редактирование профиля; выбор темы |
| **Администратор** | Всё, что доступно клиенту, а также: справочник категорий (добавление, переименование, удаление); товары (добавление, редактирование, удаление, размерная сетка и остатки); все заказы магазина и смена их статусов |

Учётная запись администратора создаётся при первом запуске, если настроен локальный пароль сборки: логин `admin`, пароль задаётся владельцем проекта через `local.properties`.

## 1.3. Бизнес-процессы

1. **Регистрация / авторизация.** Пароль хранится только в виде хеша SHA-256. После входа сессия сохраняется в `SharedPreferences`.
2. **Выбор товара.** Вкладки «Все / Женское / Мужское / Детское» (TabLayout) и категория (Spinner). Вещи «унисекс» показываются и в женской, и в мужской вкладке. Поиск в реальном времени (SearchView) по названию, бренду, категории и цвету.
3. **Выбор размера.** На экране товара размеры показаны чипами; размеры без остатка недоступны. Без выбранного размера товар в корзину не добавляется.
4. **Корзина.** Одна строка — один размер одного товара. Количество не может превысить остаток этого размера.
5. **Оформление заказа.** В одной транзакции: проверка остатков по размерам → создание заказа → перенос позиций (с фиксацией названия, размера и цены) → списание остатков → очистка корзины.
6. **Обработка заказа.** Статусы: *Новый → Подтверждён → Передан в доставку → Доставлен* или *Отменён*. Клиент может отменить только новый заказ; администратор может установить любой статус. При отмене вещи возвращаются на склад по размерам.

## 1.4. Структура базы данных

База `stylestore.db` содержит **7 связанных таблиц**. Целостность обеспечивается внешними ключами (`FOREIGN KEY`, включаются в `onConfigure()` через `setForeignKeyConstraintsEnabled(true)`).

```mermaid
erDiagram
    users ||--o{ cart : "имеет"
    users ||--o{ orders : "оформляет"
    categories ||--o{ products : "содержит"
    products ||--|{ product_sizes : "выпускается в"
    product_sizes ||--o{ cart : "лежит в"
    orders ||--|{ order_items : "состоит из"
    products |o--o{ order_items : "продан в"
    product_sizes |o--o{ order_items : "размер"

    users {
        INTEGER _id PK
        TEXT login UK
        TEXT password_hash
        TEXT name
        TEXT phone
        TEXT address
        TEXT role "client / admin"
    }
    categories {
        INTEGER _id PK
        TEXT name UK
    }
    products {
        INTEGER _id PK
        INTEGER category_id FK
        TEXT name
        TEXT brand
        TEXT gender "women / men / unisex / kids"
        TEXT color
        TEXT material
        TEXT description
        REAL price
    }
    product_sizes {
        INTEGER _id PK
        INTEGER product_id FK
        TEXT size
        INTEGER stock "CHECK >= 0"
    }
    cart {
        INTEGER _id PK
        INTEGER user_id FK
        INTEGER size_id FK
        INTEGER quantity
    }
    orders {
        INTEGER _id PK
        INTEGER user_id FK
        INTEGER created_at
        TEXT status
        REAL total
        TEXT address
        TEXT phone
        TEXT delivery_date
        TEXT delivery_time
        TEXT comment
    }
    order_items {
        INTEGER _id PK
        INTEGER order_id FK
        INTEGER product_id FK
        INTEGER size_id FK
        TEXT product_name
        TEXT size
        INTEGER quantity
        REAL price
    }
```

### Описание таблиц

**users** — пользователи.

| Поле | Тип | Ограничения | Описание |
|---|---|---|---|
| _id | INTEGER | PK, AUTOINCREMENT | Идентификатор |
| login | TEXT | NOT NULL, UNIQUE | Логин |
| password_hash | TEXT | NOT NULL | Хеш пароля SHA-256 |
| name | TEXT | NOT NULL | Имя |
| phone, address | TEXT | | Контакты по умолчанию |
| role | TEXT | NOT NULL, CHECK IN ('client','admin') | Роль |

**categories** — справочник категорий (Футболки, Худи и свитшоты, Джинсы и брюки, Верхняя одежда, Платья и юбки, Обувь, Аксессуары).

| Поле | Тип | Ограничения | Описание |
|---|---|---|---|
| _id | INTEGER | PK | Идентификатор |
| name | TEXT | NOT NULL, UNIQUE | Название |

**products** — модели одежды.

| Поле | Тип | Ограничения | Описание |
|---|---|---|---|
| _id | INTEGER | PK | Идентификатор |
| category_id | INTEGER | NOT NULL, FK → categories ON DELETE RESTRICT | Категория |
| name | TEXT | NOT NULL | Название |
| brand | TEXT | | Бренд |
| gender | TEXT | NOT NULL, CHECK IN ('women','men','unisex','kids') | Для кого |
| color | TEXT | | Цвет |
| material | TEXT | | Состав ткани |
| description | TEXT | | Описание |
| price | REAL | NOT NULL, CHECK ≥ 0 | Цена, ₽ |

**product_sizes** — размерная сетка и остатки.

| Поле | Тип | Ограничения | Описание |
|---|---|---|---|
| _id | INTEGER | PK | Идентификатор |
| product_id | INTEGER | NOT NULL, FK → products ON DELETE CASCADE | Товар |
| size | TEXT | NOT NULL | Размер (XS…XL, 26…36, 37…43, ONE SIZE) |
| stock | INTEGER | NOT NULL, CHECK ≥ 0 | Остаток |
| | | UNIQUE(product_id, size) | Размер у товара не повторяется |

**cart** — корзины.

| Поле | Тип | Ограничения | Описание |
|---|---|---|---|
| _id | INTEGER | PK | Идентификатор |
| user_id | INTEGER | FK → users ON DELETE CASCADE | Владелец |
| size_id | INTEGER | FK → product_sizes ON DELETE CASCADE | Выбранный размер товара |
| quantity | INTEGER | CHECK > 0 | Количество |
| | | UNIQUE(user_id, size_id) | Один размер — одна строка |

**orders** — заказы: `user_id` (FK → users), `created_at`, `status` (NEW / CONFIRMED / SHIPPED / DELIVERED / CANCELLED), `total`, `address`, `phone`, `delivery_date`, `delivery_time`, `comment`.

**order_items** — позиции заказа.

| Поле | Тип | Ограничения | Описание |
|---|---|---|---|
| order_id | INTEGER | FK → orders ON DELETE CASCADE | Заказ |
| product_id | INTEGER | FK → products ON DELETE SET NULL | Товар |
| size_id | INTEGER | FK → product_sizes ON DELETE SET NULL | Размер (для возврата на склад) |
| product_name, size | TEXT | NOT NULL | Название и размер на момент покупки |
| quantity | INTEGER | CHECK > 0 | Количество |
| price | REAL | NOT NULL | Цена на момент покупки |

### Обоснование решений

- **Размеры вынесены в отдельную таблицу** `product_sizes`: это нормализация связи «товар — много размеров» и учёт остатка по каждому размеру. Суммарный остаток товара не хранится, а вычисляется запросом.
- **Название, размер и цена в `order_items`** копируются намеренно — это исторический снимок: изменение или удаление товара не меняет старые заказы.
- **RESTRICT** не даёт удалить непустую категорию; **CASCADE** удаляет размеры вместе с товаром и строки корзин вместе с размером; **SET NULL** сохраняет позиции заказов после удаления товара.
- Индексы: `products(category_id)`, `product_sizes(product_id)`, `orders(user_id)`, `order_items(order_id)`.

## 1.5. Архитектура приложения

```
com.example.clothesstore
├── ShopApp                 — Application: применяет сохранённую тему
├── data
│   ├── DatabaseHelper      — SQLiteOpenHelper: схема, версия, начальные данные
│   └── StoreRepository     — Repository: все SQL-запросы, фоновый ExecutorService
├── model                   — User, Category, Product, ProductSize, CartItem, Order, OrderItem
├── util                    — SessionManager, PasswordUtils, Validators, Formatters, SizeParser, CategoryIcons
└── ui
    ├── auth                — LoginActivity, RegisterActivity
    ├── main                — MainActivity (BottomNavigationView) + фрагменты Catalog / Search / Cart / Profile
    ├── product             — ProductDetailActivity (выбор размера), ProductEditActivity, ProductAdapter
    ├── order               — CheckoutActivity, OrdersActivity, OrderDetailActivity, адаптеры
    └── admin               — AdminActivity (ViewPager2 + TabLayout), фрагменты товаров, категорий, заказов
```

- **Repository.** UI не содержит SQL. Каждый метод выполняется в однопоточном `ExecutorService`, результат возвращается в главный поток через `Handler(Looper.getMainLooper())`.
- **Транзакции:** оформление заказа, добавление в корзину, сохранение товара с размерной сеткой, смена статуса заказа.
- **Поворот экрана:** `onSaveInstanceState` хранит вкладку пола, категорию и позицию списка каталога, строку поиска, выбранный размер и количество, категорию в форме товара; поля ввода восстанавливаются системой. Для ключевых экранов есть макеты `layout-land`.
