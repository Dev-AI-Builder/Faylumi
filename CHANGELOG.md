# Changelog

## 1.4.0 — 2026-12-30
- Enabled **R8 code shrinking, optimization, and resource shrinking** (`isMinifyEnabled = true`, `isShrinkResources = true`) on release builds with explicit keep rules for Room entities, `kotlinx.serialization`, backup payloads, and WorkManager `ReminderWorker`.
- First public GitHub Release signed with the **permanent RSA-4096 PKCS12 release keystore** (`SHA-256: 03:78:73:53:B6:E8:39:4F:24:2A:56:12:94:DE:1E:5A:8C:7D:EB:D8:49:F2:FD:66:73:E8:90:5F:DB:8C:5F:EB`) so future updates install smoothly over `v1.4.0`.
- Added experimental standalone `faylumi-blood` companion CLI (`experiments/faylumi-blood`, Blood `v0.0.27`).

## 1.3.0 — 2026-12-30
- Added **offline photo/PDF/file attachments** (`FileProvider`, downsampled inline thumbnails, Open/Replace/Remove) across **Life Cards, Household Items, Warranties, Maintenance, Library Notes, Travel Plans, and Safety Docs**.
- Upgraded Room DB to **`version = 2`** with safe additive `MIGRATION_1_2` (`attachmentPath` on `maintenance_tasks`, `travel_plans`, `safety_info`) — zero destructive migration.
- Added **quick-tap Location chips** (*Kitchen*, *Bedroom*, *Living Room*, *Bathroom*, *Cupboard*, *Store Room*, *Office*, *Bag*) in Household Items.
- Added **one-time pre-built starter pack** (4 Life Cards, 2 Routines, 3 Tasks, 1 Shopping List with 5 items, 3 Maintenance checks, 5 EN–HI vocabulary words, 3 Flashcards, 1 Quiz, and 1 Home Emergency Checklist — zero fake phone numbers or financial records), editable & deletable anytime.
- Extended backup import sanitization to cover all new attachment fields and note `uriOrRef`.
- Added **Signed Release APK + Debug APK** dual build, `apksigner` verification, and publishing to GitHub Releases.

## 1.2.0 — 2026-12-30
- Added **22 custom Material vector icons** (`res/drawable/ic_*.xml`) with zero extra APK bloat.
- Added colorful rounded **icon badges** and **big visual 2×2 / 3×2 action tiles** on Home, More, and Quick Capture so anyone—even with minimal reading experience—can recognize and tap tools immediately.
- Added **custom icons on bottom navigation/rail/drawer**, **Organize tabs**, **Voice Speak/Dictate buttons**, and **Google Drive Backup/Restore buttons**.
- Added **gentle fade + slide screen transitions** and smooth card spring animations (`animateContentSize`).
- Enhanced Simple Mode with even larger (`56 dp`) icon badges and calmer visual hierarchy.

## 1.1.0 — 2026-12-30
- Added **clutter-free single-file Google Drive backup & restore** using persistable Android Storage Access Framework URIs (updates ONE `faylumi-backup.json` file in place with zero duplicate Drive clutter and zero `INTERNET` permission).
- Extended JSON backup & restore to cover **all 32 Room tables** (including Household, Personal Records, Learning, Travel, Safety, and Custom Templates) with v1 backward compatibility.
- Added restore preview showing exact record counts across core and everyday modules before merging transactionally.

## 1.0.0 — 2026-12-30
- Complete offline-first Android app foundation, Room DB (32 entities), DataStore preferences, and WorkManager reminders.
- Life Cards (Active/Archived, search, categories, 9 starter templates, editor, detail, checklists, share preview).
- Quick Capture with draft auto-save and Personal Knowledge Library with keyword search.
- Organize suite: Tasks, Reminders, Routines, and Offline Monthly Calendar.
- Settings: Light/Dark/System themes, Simple/Standard/Custom modes, English & Hindi localization, text size boost, dashboard customization, validated SAF JSON backup export/import, Privacy & About.
- Everyday Toolkit modules: Household, Personal Records, Learn & Practice, Travel Planning, Safety & Contacts, Voice Tools, Template Studio, and Family Space.
- Adaptive launcher icon, JVM unit tests, MIT license, documentation, and GitHub Actions CI + tag-triggered APK Releases.
