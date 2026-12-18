

<div align="center">
<img width="112" height="112" alt="ptask-icon" src="https://github.com/user-attachments/assets/8f7bc74f-46ea-4ef3-96e9-f1afc629cc28" />
  <h1>PTask</h1>
  <p><b>English</b> | <a href="README.ru.md">Русский</a></p>
  <p>A minimal, native Android task manager.</p>
  <p>
    <img src="https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 7.0+" />
  </p>
</div>

## About

PTask is a lightweight personal task manager built with Kotlin and Jetpack Compose. It focuses on everyday tasks, quick interactions, and a clean interface inspired by Material 3 Expressive.

Tasks are stored locally, so no account or internet connection is required to manage your list.

## Features

- Create, edit, complete, and delete tasks.
- Set optional deadlines with dates and times.
- Highlight deadlines according to their urgency.
- Reorder active tasks using drag and drop.
- Keep active and completed tasks in separate sections.
- Delete completed tasks in bulk.
- Access tasks and quickly add new ones from a home screen widget.
- Preserve tasks and their order using local Room storage.
- Automatically follow the system light or dark theme.
- Support dynamic Material You colors on Android 12 and later.
- Support adaptive and themed launcher icons on compatible devices.

## Design

The interface follows Material 3 principles, with an Expressive-inspired approach to typography, rounded shapes, tonal surfaces, and motion. The focus is on the task list rather than dashboards, statistics, or unnecessary navigation.

## Tech stack

| Technology | Purpose |
| --- | --- |
| Kotlin | Application and business logic |
| Jetpack Compose | Declarative Android UI |
| Material 3 | Components, typography, and dynamic theming |
| Room | Local SQLite persistence |
| Kotlin Coroutines & Flow | Asynchronous operations and reactive state |
| AndroidX ViewModel | UI state management |
| Jetpack Glance | Home screen widgets |
| KSP | Room code generation |
| Gradle Kotlin DSL | Build configuration |

## Architecture

PTask uses MVVM with a layered architecture and dedicated use cases to separate UI, business logic, and persistence.

```mermaid
flowchart TD
    UI[Compose UI] --> VM[ViewModel]
    VM --> UC[Use Cases]
    UC --> R[TasksRepository]
    R --> RI[TasksRepositoryImpl]
    RI --> DAO[Room DAO]
    DAO --> DB[(SQLite Database)]
    RI --> W[Widget synchronization]
    W --> G[Glance Widget]
```

### Project structure

```text
app/src/main/java/com/parzival/ptask/
├── data/                 # Room database, DAO, entities, repository
├── domain/               # Task model, repository interface, use cases
├── presentation/
│   ├── screen/           # Screens, dialogs, ViewModel
│   ├── ui/theme/         # Material theme, colors, typography
│   └── widgets/          # Glance widget and widget state
└── MainActivity.kt
```

## Getting started

### Requirements

- Android Studio with support for the project's Android Gradle Plugin.
- Android SDK matching `compileSdk` in `app/build.gradle.kts`.
- A device or emulator running Android 7.0 (API 24) or later.

### Build and run

1. Clone the repository:

   ```bash
   git clone https://github.com/parzival-2077/PTask.git
   cd PTask
   ```

2. Open the project in Android Studio and sync Gradle.
3. Select a connected Android device or emulator and run the `app` configuration.

Alternatively, build the debug APK from the terminal:

```bash
./gradlew :app:assembleDebug
```

On Windows, use `gradlew.bat :app:assembleDebug`.

The generated APK is located at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Home screen widget

Long-press an empty area of the Android home screen, open the widget picker, and select **PTask**. The widget displays active tasks and provides quick access to the task editor and task creation.

## Author

Developed by [parzival-2077](https://github.com/parzival-2077).

Feedback and suggestions are welcome through [GitHub Issues](https://github.com/parzival-2077/PTask/issues).
