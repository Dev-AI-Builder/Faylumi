# Faylumi: Offline Life Toolkit

![Faylumi app icon](docs/faylumi-icon.png)

**Faylumi** is an open-source, offline-first, privacy-first Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, **DataStore**, and **WorkManager**. It helps people of all ages remember, organize, learn, manage, and accomplish everyday activities from one calm, accessible place—with **zero `INTERNET` permission**.

## Features

- **Adaptive Home Dashboard:** Live greeting and date, offline privacy badge, big colorful **2×2 quick-action icon tiles**, pinned Life Cards, today's tasks, upcoming reminders, routines, and an Everyday Tools icon grid.
- **Life Cards:** Active/Archived tabs, keyword search, category filters, 9 starter templates, dynamic editor (title, description, date, cover color, category, checklist builder, sections builder, notes, photo/PDF attachments), detail view with progress bar, duplicate, pin, favorite, archive, and sanitized JSON share preview.
- **Quick Capture:** Visual **3×2 icon picker** (*Note*, *Task*, *List*, *Remind*, *Idea*, *Card*) with automatic draft persistence in DataStore.
- **Personal Knowledge Library:** *"What was that?"* local keyword search across English & Hindi notes and Life Cards, type filters, favorites, note CRUD, and file attachments.
- **Organize:** Tasks, WorkManager Reminders (with notification channels, boot/time/timezone receiver, repeat rules, and API 33+ permission prompt), Routines step runner, and an offline Monthly Calendar.
- **Google Drive Backup & Restore (Single File, No Clutter):** Pick one `faylumi-backup.json` file in Google Drive via Android's built-in file picker (persistable SAF URI, zero `INTERNET` permission). Faylumi overwrites that exact file in place and restores all 32 Room tables after a preview confirmation.
- **Offline File & Photo Attachments:** Safe app-private storage + `FileProvider` with downsampled inline image previews across Life Cards, Household Items (plus quick-tap location chips), Warranties, Maintenance, Library Notes, Travel Plans, and Safety Docs.
- **Pre-Built Starter Pack:** One-time editable and deletable starter Life Cards, Routines, Tasks, Shopping List, Maintenance tasks, EN–HI vocabulary, Flashcards, Quiz, and Home Emergency Checklist.
- **Everyday Toolkit Modules:** Household, Personal Records (minor-unit money math), Learn & Practice, Travel Planning, Safety & Contacts, Voice Tools (TTS/STT checks & text fallback), Template Studio, and Family Space.
- **Accessibility & Personalization:** Light/Dark/System themes (WCAG AA contrast-verified), Simple/Standard/Custom interface modes, English & Hindi built in offline, text size boost (`90%–140%`), 22+ custom vector icons, gentle transitions, and 48 dp touch targets.

## Installation

### Download Android APK
Grab the latest release from [GitHub Releases](https://github.com/Dev-AI-Builder/Faylumi/releases/latest) (Android 8.0+ / API 26–36):
- **Signed Release APK** (`faylumi-v1.4.0-signed.apk`) — recommended for everyday use (R8-optimized, signed with permanent keystore).
- **Debug APK** (`faylumi-v1.4.0-debug.apk`) — for testing.

### Build from Source
Prerequisites: JDK 17+, Gradle 8.11.1, and Android SDK (`compileSdk 36`).

```bash
git clone https://github.com/Dev-AI-Builder/Faylumi.git
cd Faylumi
gradle assembleDebug testDebugUnitTest lintDebug
```

## Usage

1. Open **Faylumi** — no sign-in, account, or internet connection required.
2. Tap any colorful **Home** tile (*New Life Card*, *Quick Capture*, *Reminders*, or *Voice*) to get started immediately, or explore the pre-built starter cards and routines.
3. Open **More → Backup & Data** once to create or link a single `faylumi-backup.json` file in **Google Drive** so your data stays portable across phones without clutter.
4. Open **More → Settings** to switch themes (Light/Dark/System), **Simple / Standard / Custom** mode, **English / हिन्दी** language, and text size.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Database Schema](docs/DATABASE.md)
- [Privacy & Offline Policy](docs/PRIVACY.md)
- [UI & Accessibility Guidelines](docs/UI_GUIDELINES.md)
- [Testing Strategy](docs/TESTING.md)
- [Roadmap](docs/ROADMAP.md)
- [Development Progress](docs/PROGRESS.md)
- [Changelog](CHANGELOG.md)
- [Security Policy](SECURITY.md)
- [Blood Companion CLI Experiment](experiments/faylumi-blood/README.md)

## Contributing

Contributions are welcome! Please review [CONTRIBUTING.md](CONTRIBUTING.md) and our [Code of Conduct](CODE_OF_CONDUCT.md) before opening an issue or pull request.

## License

This project is licensed under the MIT License — see [LICENSE](LICENSE).
