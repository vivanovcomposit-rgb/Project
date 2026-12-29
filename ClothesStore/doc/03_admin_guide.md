# Раздел 3. Руководство системного администратора

## Системные требования

| Параметр | Значение |
|---|---|
| ОС | Android 7.0 (API 24) и выше |
| Оперативная память | от 2 ГБ |
| Свободное место | от 50 МБ |
| Сеть | не требуется (данные хранятся локально) |

## Требования для сборки

- Android Studio Ladybug (2024.2) или новее;
- JDK 17 (встроен в Android Studio);
- Android SDK Platform 35;
- Gradle 8.9 (скачивается автоматически через Gradle Wrapper), Android Gradle Plugin 8.7.3.

## Установка

**Через Android Studio**

1. `File → Open` → выбрать папку проекта `ClothesStore`.
2. Важно: путь к папке проекта должен состоять только из латиницы, без пробелов (например, `C:\Projects\ClothesStore`). Иначе на Windows сборка падает.
3. Дождаться синхронизации Gradle (Sync).
4. Выбрать эмулятор или подключённое устройство и нажать **Run ▶**.

**Через APK**

1. Собрать файл: `Build → Build App Bundle(s) / APK(s) → Build APK(s)` или в терминале `./gradlew assembleDebug`.
2. Готовый файл: `app/build/outputs/apk/debug/app-debug.apk`.
3. Скопировать APK на устройство, разрешить установку из неизвестных источников и запустить файл.
   Либо установить через ADB: `adb install app-debug.apk`.

## Хранение данных

- База данных SQLite: `/data/data/com.example.clothesstore/databases/stylestore.db`.
- Сессия и настройки темы: `/data/data/com.example.clothesstore/shared_prefs/stylestore_session.xml`.

Просмотр БД на эмуляторе: **Android Studio → View → Tool Windows → App Inspection → Database Inspector**.

## Учётная запись администратора

Перед сборкой укажите собственный пароль администратора (не менее 8 символов) в корневом `local.properties`: `styleshop.adminPassword=ВАШ_ПАРОЛЬ`. Альтернатива — переменная окружения `STYLESHOP_ADMIN_PASSWORD`. Файл `local.properties` не публикуется в Git.

При первом создании БД автоматически добавляются 7 категорий и 16 товаров с размерной сеткой, а при наличии локальной настройки — администратор с логином `admin`. Пароли хранятся в виде хеша SHA-256. Без настройки доступна клиентская часть.

## Сброс данных

`Настройки Android → Приложения → StyleShop → Хранилище → Очистить данные` (или удалить и заново установить приложение). При следующем запуске БД будет создана заново с начальными данными.

## Обновление схемы БД

Номер версии задаётся константой `DatabaseHelper.DB_VERSION`. При её увеличении вызывается `onUpgrade()`, который пересоздаёт таблицы.

## Типичные проблемы

| Проблема | Решение |
|---|---|
| «Your project path contains non-ASCII characters» | Перенести проект в путь без кириллицы и пробелов |
| «No target device found» | Создать эмулятор в Device Manager или подключить телефон с включённой отладкой по USB |
| Содержимое заезжает под заголовок на Android 15 | Уже исправлено: в темах задан `android:windowOptOutEdgeToEdgeEnforcement` |
