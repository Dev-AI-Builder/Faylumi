# Faylumi: Offline Life Toolkit

<p>
  <img src="docs/faylumi-icon.png" width="96" height="96" alt="Faylumi app icon" />
</p>

*A little help for everyday life.*

Faylumi is an open-source, offline-first, privacy-first Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, **DataStore**, and **WorkManager**. It helps people of all generations remember, organize, learn, manage, and accomplish everyday activities from one calm, accessible app—with **zero `INTERNET` permission**.

## Implemented Features (`v1.1.0`)

- **Adaptive Home Dashboard:** Live greeting & date, offline badge, Quick Capture card & FAB, pinned Life Cards, today's tasks, upcoming reminders, routine shortcuts, everyday tool shortcuts, customizable sections, density, and completed-task visibility.
- **Life Cards:** Active/Archived tabs, keyword search, category filter chips, 9 editable starter templates, dynamic editor (title, description, date, cover color, category, checklist builder, sections builder, notes), detail view with checklist progress bar, pin/favorite/duplicate/archive/share preview, and delete confirmation.
- **Quick Capture:** Note, Task, Checklist, Reminder, Idea, and Card Draft with automatic draft persistence in DataStore.
- **Personal Knowledge Library:** *"What was that?"* local keyword search across notes & Life Cards, type filters, favorites, and note CRUD.
- **Organize:** Tasks (priority & due dates), Reminders (WorkManager + notification channels + boot/time/timezone/update receiver + API 33+ permission rationale + repeat rules), Routines (step runner & reset), and an offline Monthly Calendar overview.
- **Personalization & Accessibility:** Light / Dark / System theme (WCAG AA contrast-verified), Simple / Standard / Custom interface modes, English & Hindi built-in offline (`values/` + `values-hi/`), in-app text size boost (`90%–140%`), and 48 dp minimum touch targets.
- **Google Drive Backup & Restore (Single File, No Clutter):** Pick one `faylumi-backup.json` file in Google Drive via Android's built-in file picker (persistable SAF URI, zero `INTERNET` permission). Faylumi overwrites that exact same file in place on updates and restores all 32 tables with a validation preview. Also supports one-off export/import and explicit "Delete all local data" reset.
- **Everyday Toolkit Modules:**
  - **Household:** Inventory, warranties, recurring maintenance, and multi-list shopping lists.
  - **Personal Records:** Local expenses, income, monthly budgets (remaining math in minor integer units), and savings goals.
  - **Learn & Practice:** Flashcards (study & shuffle), True/False quizzes with scoring, vocabulary glossary, and study sessions.
  - **Travel Planning:** Trips, itineraries, reservation notes, and packing/document checklists.
  - **Safety & Contacts:** Emergency/household contacts and user-written instructions with honest non-medical disclaimer.
  - **Voice Tools:** Device Text-to-Speech, Speech-to-Text availability checks, optional microphone permission, and text fallback.
  - **Template Studio:** Custom reusable templates and one-tap Life Card generation.
  - **Family Space:** User-initiated Life Card JSON sharing & validated import preview (excludes private records and strips local file paths).

## Compatibility

- **Minimum SDK:** API 26 (Android 8.0)
- **Target / Compile SDK:** API 36
- **Application ID:** `app.faylumi.mobile`

## Build & Download APK

Compilation, unit tests, and Android Lint run automatically on **GitHub Actions** (`.github/workflows/android-ci.yml`).
- Every push to `main` publishes the **`faylumi-debug-apk`** artifact under Actions.
- Pushing a version tag (e.g. `v1.0.0`) publishes a **GitHub Release** with the APK attached.

Local build command (JDK 17+, Gradle 8.11.1):
```bash
gradle assembleDebug testDebugUnitTest lintDebug
```

## License

MIT License — see [LICENSE](LICENSE).
