# WaterWatch

Учебное Android-приложение на Kotlin. Показывает погоду и модельный расход воды для точек в районе Воронежа. Есть вход и регистрация через Firebase Authentication и тестовое событие AppMetrica.

## Запуск

1. Открыть папку WaterWatch в Android Studio.
2. Установить Android SDK 35 и Build Tools 35.0.0, использовать JDK 17 или 21.
3. Выполнить Gradle Sync и запустить app на телефоне или эмуляторе с интернетом.

Без настройки облачных сервисов работают погода и выбор точки. Для входа и аналитики нужны свои настройки ниже.

## Firebase

1. В [Firebase Console](https://console.firebase.google.com/) создать проект и добавить Android-приложение с package name `ru.alexender.waterwatch`.
2. Скачать `google-services.json` и положить в папку `app/`.
3. В Authentication → Sign-in method включить Email/Password.
4. Выполнить Gradle Sync и заново запустить приложение.
5. Нажать «Вход / регистрация», зарегистрировать тестовый аккаунт. После регистрации в карточке появится email. Для проверки входа нажать «Выйти» и войти снова.

## AppMetrica

1. Создать приложение в [AppMetrica](https://appmetrica.yandex.com/) и скопировать API key приложения.
2. Добавить в корневой `local.properties` строку `appmetrica.apiKey=ВАШ_КЛЮЧ`. Существующую строку `sdk.dir` оставить. Ключ должен содержать только буквы, цифры и дефисы.
3. Пересобрать приложение. Нажать «Включить аналитику», затем «Тестовое событие».
4. В кабинете открыть отчёт Events и найти `waterwatch_demo`. Данные могут появиться с задержкой. Уведомление в приложении означает передачу события SDK.

Файл local.properties и google-services.json исключены из Git.

## Что показать в видео

- Выбрать точку, нажать «Обновить данные» и показать погоду.
- Открыть `WeatherApi.kt` и показать настройку Retrofit и методы запросов.
- Зарегистрировать тестовый аккаунт, показать email и запись в Firebase Authentication → Users.
- Включить аналитику, отправить тестовое событие и показать его в отчёте AppMetrica.

Пароль и ключи в запись не включать.

## Где код

- `app/src/main/java/ru/alexender/waterwatch/WeatherApi.kt` — Retrofit, модели и запросы.
- `app/src/main/java/ru/alexender/waterwatch/MainActivity.kt` — экран, загрузка данных и Firebase Auth.
- `app/src/main/java/ru/alexender/waterwatch/WaterWatchApp.kt` — запуск AppMetrica и события.
- `app/src/main/res/layout/activity_main.xml` — экран.

## Данные

Погода берётся из [Open-Meteo](https://open-meteo.com/en/docs). Расход воды берётся из [Flood API](https://open-meteo.com/en/docs/flood-api), модель GloFAS. Разрешение модели около 5 км, поэтому ближайший модельный водоток может отличаться от выбранного места. Расход в м³/с не описывает качество воды. При отсутствии данных приложение показывает сообщение.
