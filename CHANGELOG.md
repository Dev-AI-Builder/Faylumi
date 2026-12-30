# Changelog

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
