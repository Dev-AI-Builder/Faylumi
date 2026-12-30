# Privacy & Offline Policy

- **No `INTERNET` permission** in `AndroidManifest.xml`.
- **No analytics, tracking, or advertising SDKs.**
- **`android:allowBackup="false"`** prevents silent Android cloud uploads.
- **Permissions used:**
  - `POST_NOTIFICATIONS` (optional, requested only for local reminders).
  - `RECEIVE_BOOT_COMPLETED` (reschedules enabled local reminders after reboot).
  - `RECORD_AUDIO` (optional, requested only when user taps Dictate in Voice Tools).
- **Data control:** Users can export/import validated JSON backups via Android's Storage Access Framework file picker or permanently delete all local data from Backup & Data.
