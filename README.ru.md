<div align="center">
<img width="112" height="112" alt="ptask-icon" src="https://github.com/user-attachments/assets/8f7bc74f-46ea-4ef3-96e9-f1afc629cc28" />
  <h1>PTask</h1>
  <p><a href="README.md">English</a> | <b>Русский</b></p>
  <p>Минималистичный нативный менеджер задач для Android.</p>
  <p>
    <img src="https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 7.0+" />
  </p>
</div>

## О приложении

PTask — лёгкий персональный менеджер задач, разработанный на Kotlin с использованием Jetpack Compose. Приложение ориентировано на повседневные задачи, быстрые действия и лаконичный интерфейс в стиле Material 3 Expressive.

Задачи хранятся локально: для работы не нужны аккаунт и подключение к интернету.

## Возможности

- Создание, редактирование, выполнение и удаление задач.
- Установка необязательных сроков с выбором даты и времени.
- Цветовое выделение сроков в зависимости от срочности.
- Изменение порядка активных задач перетаскиванием (Drag & Drop).
- Раздельные списки активных и выполненных задач.
- Массовое удаление выполненных задач.
- Просмотр и быстрое добавление задач через виджет рабочего стола.
- Локальное хранение задач и их порядка с помощью Room.
- Автоматическая поддержка светлой и тёмной системных тем.
- Динамические цвета Material You на Android 12 и новее.
- Адаптивные и тематические иконки на совместимых устройствах.

## Дизайн

Интерфейс следует принципам Material 3 с элементами Expressive: выразительной типографикой, скруглёнными формами, тональными поверхностями и анимациями. Основное внимание уделено списку задач, без лишних панелей, статистики и навигации.

## Технологии

| Технология | Назначение |
| --- | --- |
| Kotlin | Код приложения и бизнес-логика |
| Jetpack Compose | Декларативный интерфейс Android |
| Material 3 | Компоненты, типографика и динамические темы |
| Room | Локальное хранение данных в SQLite |
| Kotlin Coroutines & Flow | Асинхронные операции и реактивное состояние |
| AndroidX ViewModel | Управление состоянием интерфейса |
| Jetpack Glance | Виджеты рабочего стола |
| KSP | Генерация кода Room |
| Gradle Kotlin DSL | Конфигурация сборки |

## Архитектура

PTask использует MVVM, многослойную архитектуру и отдельные UseCase для разделения интерфейса, бизнес-логики и хранения данных.

```mermaid
flowchart TD
    UI[Интерфейс Compose] --> VM[ViewModel]
    VM --> UC[Use Cases]
    UC --> R[TasksRepository]
    R --> RI[TasksRepositoryImpl]
    RI --> DAO[Room DAO]
    DAO --> DB[(База данных SQLite)]
    RI --> W[Синхронизация виджета]
    W --> G[Виджет Glance]
```

### Структура проекта

```text
app/src/main/java/com/parzival/ptask/
├── data/                 # База Room, DAO, сущности, репозиторий
├── domain/               # Модель задачи, интерфейс репозитория, UseCase
├── presentation/
│   ├── screen/           # Экраны, диалоги, ViewModel
│   ├── ui/theme/         # Material Theme, цвета, типографика
│   └── widgets/          # Виджет Glance и его состояние
└── MainActivity.kt
```

## Начало работы

### Требования

- Android Studio с поддержкой используемой версии Android Gradle Plugin.
- Android SDK, соответствующий `compileSdk` в `app/build.gradle.kts`.
- Устройство или эмулятор с Android 7.0 (API 24) или новее.

### Сборка и запуск

1. Клонируйте репозиторий:

   ```bash
   git clone https://github.com/parzival-2077/PTask.git
   cd PTask
   ```

2. Откройте проект в Android Studio и выполните синхронизацию Gradle.
3. Выберите подключённое устройство или эмулятор и запустите конфигурацию `app`.

Также можно собрать debug APK через терминал:

```bash
./gradlew :app:assembleDebug
```

На Windows используйте `gradlew.bat :app:assembleDebug`.

Готовый APK находится по пути:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Виджет рабочего стола

Нажмите и удерживайте свободную область рабочего стола Android, откройте список виджетов и выберите **PTask**. Виджет показывает активные задачи и обеспечивает быстрый доступ к их редактированию и созданию.

## Автор

Разработчик — [parzival-2077](https://github.com/parzival-2077).

Отзывы и предложения можно оставить в разделе [GitHub Issues](https://github.com/parzival-2077/PTask/issues).
