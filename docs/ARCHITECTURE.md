# Architecture

Faylumi uses a single-module (`:app`), package-separated MVVM + Repository architecture with manual dependency injection (`AppContainer` inside `FaylumiApplication`).

- **UI (`design/`, `features/*/`):** Jetpack Compose screens observing Room `Flow` and DataStore `Flow` via `collectAsStateWithLifecycle()`.
- **Domain (`domain/usecase/`):** Pure Kotlin logic (`FaylumiLogic` validators/math/search/recurrence and `BackupManager` schema-validated JSON import/export).
- **Data (`data/database/`, `data/preferences/`, `data/repository/`):** Room SQLite (32 tables, UUID primary keys, exported schemas), DataStore Preferences, and unified `FaylumiRepository` running writes on `Dispatchers.IO`.
- **Platform (`core/`):** Manual DI, adaptive navigation (`NavigationBar` / `NavigationRail` / `PermanentNavigationDrawer`), WorkManager reminders + `ReminderBootReceiver`, SAF `FileStorageManager`, and `LocaleHelper`.
