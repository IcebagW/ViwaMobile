# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
# Command-line build (requires Android Studio JDK 21+)
export JAVA_HOME="C:/Program Files/Android/Android Studio/jbr"
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain assembleDebug

# Clean build
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain clean assembleDebug

# Unit tests
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain test

# Lint
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain lint
```

Or open in Android Studio → Sync → Run ▶️. The `gradlew` shell script has quoting issues on Windows Bash; use `java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain` instead.

## Architecture

**Single-Activity, Compose-only MVVM** — no XML layouts remain. Room for structured data, DataStore for key-value preferences. No DI framework; dependencies flow through `ViwaApplication.instance.database` and manual `ViewModelProvider.Factory` implementations.

```
WelcomeScreen (video bg + "进入" button)
  └── MainScreen (Scaffold + BottomNav)
        ├── HomeScreen    — dashboard: days-together counter, mood quick-pick, recent diaries
        ├── DiaryScreen   — internal state machine: list ↔ detail ↔ edit (no NavHost nesting)
        ├── HealthScreen  — custom calendar composable, period marking, cycle stats
        ├── MoodScreen    — date picker, emoji mood selection, history grouped by month
        └── ProfileScreen — avatar/nickname (DataStore), anniversary CRUD, stats
```

**Navigation**: Compose Navigation has only 2 routes (`welcome` → `main`). Tab switching inside MainScreen uses a `mutableIntStateOf` index. Diary tab's list/detail/edit transitions are managed by a `DiaryScreenState` sealed class within the tab's ViewModel — no new NavHost entries pushed.

## Data Layer

3 repository classes (`HomeRepository`, `DiaryRepository`, `HealthRepository`) wrap Room DAOs. Each screen has its own ViewModel exposing `StateFlow<XxxUiState>`, collected via `collectAsState()` in composables.

Room database (`AppDatabase`) — version 2, `fallbackToDestructiveMigration()`. 6 entities: `UserEntity` (unused, leftover from removed auth), `AnniversaryEntity`, `MoodRecordEntity`, `DiaryEntity`, `DiaryPhotoEntity`, `PeriodRecordEntity`. 5 DAOs. `DataSeeder` inserts one default anniversary on cold start if the table is empty.

`PreferencesManager` uses Jetpack DataStore for nickname + avatar path. Constructed per-screen with `PreferencesManager(context)`.

## Theme

Warm pink palette in `ui/theme/Color.kt`:
- Primary: `#FF8BA7`, Light: `#FFC6D0`, Surface: white, Background: `#FEF9F9`
- Card shapes: `RoundedCornerShape(16dp)` or `(20dp)`, buttons: `(12dp)`
- Display font: `FontFamily.Cursive` (Viwa logo). Light color scheme only, no dark mode.

## Version Matrix

| Component | Version |
|-----------|---------|
| AGP | 8.13.0 |
| Kotlin | 2.0.21 (Compose compiler built into plugin) |
| Gradle | 8.14 |
| Compose BOM | 2024.12.01 |
| Room + KSP | 2.6.1 |
| Navigation Compose | 2.8.5 |
| Coil Compose | 2.7.0 |
| Media3 ExoPlayer | 1.5.1 |
| minSdk | 24 |
| compileSdk / targetSdk | 35 |
| Java target | 17 |

## Maven Mirrors

`settings.gradle.kts` has Aliyun mirrors listed before `google()`/`mavenCentral()`. New repositories should follow the same pattern for users in China.

## Conventions

- ViewModels: `viewModel(factory = XxxViewModel.Factory(app.database))` in composables
- Room: suspend functions for writes, `Flow` for reads. No LiveData.
- Compose modifier order: outer-to-inner (fillMaxWidth → padding → content modifiers)
- `UserEntity` exists in schema but is unused — auth module was removed per user request
