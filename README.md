# Echo

Паймухина Яна Витальевна, группа 11-407.

Echo — Android-приложение для знакомств через ответы на ежедневные вопросы. После публикации ответа пользователь видит анонимные карточки. Взаимные лайки открывают профили и чат.

## Текущее состояние

На стартовом экране работает Compose-тема со светлой и тёмной схемами. В `:core:common` готова базовая ViewModel для будущих экранов.

| Модуль | Назначение |
| --- | --- |
| `:app` | Android-приложение, запуск Koin в `EchoApplication` и стартовый маршрут Navigation 3 |
| `:core:analytics` | Отправка `screen_view` в Firebase Analytics |
| `:core:common` | Базовая `MviViewModel` для состояния, действий и разовых событий экрана |
| `:core:designsystem` | Общая Compose-тема, палитра и типографика |
| `:core:network` | REST-клиент Supabase на Retrofit, OkHttp и Kotlin Serialization |
| `:core:database` | Room и локальные черновики ответов по аккаунту и дате вопроса |
| `:core:datastore` | Хранение режима темы |
| `:feature:auth:api` | Контракт авторизации и результаты операций |
| `:feature:auth:impl` | Форма входа и регистрации, обновление и локальное хранение сессии |

## Сборка и запуск

Понадобятся Android Studio, JDK 21 и Android SDK Platform 37.0. SDK можно установить через **Tools → SDK Manager**. Для запуска подойдёт устройство или эмулятор с Android 8.0 (API 26) и выше.

Открой корень репозитория в Android Studio, выбери JDK 21 в настройках **Gradle JDK** и выполни Gradle Sync. Затем выбери конфигурацию `app`, устройство и нажми **Run**.

Для сборки из терминала используй JDK 21 через `JAVA_HOME` или `PATH`. Android Studio создаёт локальный `local.properties` с путём к SDK. При сборке без IDE можно указать SDK через `ANDROID_HOME`.

Windows (PowerShell)

```powershell
.\gradlew.bat detekt testDebugUnitTest :app:assembleDebug
```

Linux и macOS

```bash
chmod +x gradlew
./gradlew detekt testDebugUnitTest :app:assembleDebug
```

APK находится в `app/build/outputs/apk/debug/app-debug.apk`. Стартовый экран собирается без настройки Supabase и Firebase.

Задача `detekt` анализирует Kotlin-файлы в `src/` всех модулей, включая тесты. Правила заданы в [`config/detekt/detekt.yml`](config/detekt/detekt.yml). При любом учитываемом нарушении Gradle завершает проверку с ошибкой. HTML-отчёт находится в `build/reports/detekt/detekt.html`.

## Настройка Supabase

Для запросов к существующему проекту Echo добавь `SUPABASE_PUBLISHABLE_KEY=sb_publishable_...` в локальный `local.properties`. Значение возьми в **Connect** в панели проекта. Gradle включит publishable key в APK.

Для регистрации открой форму входа, нажми **Создать аккаунт** и введи почту и пароль. Если проект требует подтверждение почты, открой ссылку из письма в браузере, затем вернись в Echo и войди. Echo хранит токены в зашифрованном файле вне резервных копий и обновляет сессию перед истечением срока действия. Кнопка **Выйти** очищает локальную сессию и черновики аккаунта и запрашивает отзыв текущей сессии в Supabase, если сервер доступен.

## Материалы для сдачи

На этапе интеграции Firebase сюда будут добавлены скриншоты Analytics с `screen_view`, тестового падения в Crashlytics и метрик Performance, а также ссылки на успешный запуск тестов в CI и последнюю сборку в App Distribution.

## GitHub Actions и App Distribution

Workflow `Android CI` запускается при открытии, обновлении и переоткрытии Pull Request, а также при переводе черновика в готовность к ревью. В разделе **Actions** у запуска доступны отчёты `android-reports` и APK `echo-debug`. После успешных проверок отдельная задача раздаёт APK тестировщикам и выводит ссылку в **Summary**. Публикация доступна для PR из веток этого репозитория. PR из форков и от Dependabot проходят проверки без публикации.

Для включения публикации создай группу в Firebase App Distribution и настрой GitHub:

| Где | Имя | Значение |
| --- | --- | --- |
| Secrets репозитория | `FIREBASE_GOOGLE_SERVICES_JSON` | Содержимое `google-services.json` для `com.yana.echo` |
| Secrets репозитория | `FIREBASE_DEBUG_KEYSTORE_BASE64` | Один постоянный отладочный JKS в Base64 с псевдонимом `androiddebugkey` и паролем `android` для хранилища и ключа |
| Secrets окружения `firebase-app-distribution` | `FIREBASE_APP_DISTRIBUTION_SERVICE_ACCOUNT` | JSON-ключ сервисного аккаунта с ролью Firebase App Distribution Admin в проекте Echo |
| Variables репозитория | `FIREBASE_TESTER_GROUPS` | Псевдоним группы тестировщиков или список псевдонимов через запятую. Установка переменной включает публикацию |
| Variables репозитория | `SUPABASE_PUBLISHABLE_KEY` | Публичный ключ Supabase для входа в сборке App Distribution |

Для первой настройки можно взять существующий `debug.keystore` Android Studio. Используй один отладочный ключ для всех сборок, чтобы тестировщики могли устанавливать обновления поверх предыдущей версии. Ссылка в Summary доступна тестировщикам из указанных групп. [Инструкция Firebase](https://firebase.google.com/docs/app-distribution/android/distribute-cli)

## Firebase

1. Зарегистрируй Android-приложение `com.yana.echo` в проекте Firebase с включённым Google Analytics. Скачай `google-services.json` в `app/google-services.json` и пересобери приложение. При наличии файла Gradle подключит плагины Google Services, Crashlytics и Performance. Файл исключён из Git.
2. Для Analytics включи DebugView командой `adb shell setprop debug.firebase.analytics.app com.yana.echo` и открой Echo. В DebugView проверь событие `screen_view` со значением `screen_name = start`. По окончании отключи режим командой `adb shell setprop debug.firebase.analytics.app .none.`.
3. Для Crashlytics выполни [проверочное падение в отладочной сборке](https://firebase.google.com/docs/crashlytics/android/test-implementation), перезапусти приложение и проверь отчёт в консоли. Для Performance несколько раз открой приложение и проверь появление данных о запуске.

Для локальной сборки без `google-services.json` отправка телеметрии отключена. Автоматический `screen_view` Activity отключён в манифесте. События привязаны к смене маршрута Navigation 3.
