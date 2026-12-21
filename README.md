# WaterWatch

Учебное Android-приложение на Kotlin. Показывает погоду и модельный расход воды для точек в районе Воронежа. Есть вход и регистрация через Firebase Authentication и тестовое событие AppMetrica.

## Запуск

1. Открыть папку WaterWatch в Android Studio.
2. Установить Android SDK 35 и Build Tools 35.0.0, использовать JDK 17 или 21.
3. Выполнить Gradle Sync и запустить app на телефоне или эмуляторе с интернетом.

Без настройки облачных сервисов работают погода и выбор точки. Для входа и аналитики нужны свои настройки ниже.

## Где код

- `app/src/main/java/ru/alexender/waterwatch/WeatherApi.kt` — Retrofit, модели и запросы.
- `app/src/main/java/ru/alexender/waterwatch/MainActivity.kt` — экран, загрузка данных и Firebase Auth.
- `app/src/main/java/ru/alexender/waterwatch/WaterWatchApp.kt` — запуск AppMetrica и события.
- `app/src/main/res/layout/activity_main.xml` — экран.

## Данные

Погода берётся из [Open-Meteo](https://open-meteo.com/en/docs). Расход воды берётся из [Flood API](https://open-meteo.com/en/docs/flood-api), модель GloFAS. Разрешение модели около 5 км, поэтому ближайший модельный водоток может отличаться от выбранного места. Расход в м³/с не описывает качество воды. При отсутствии данных приложение показывает сообщение.
