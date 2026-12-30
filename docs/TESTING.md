# Testing Strategy & Status

## Automated Checks (GitHub Actions)
- `gradle --no-daemon assembleDebug`
- `gradle --no-daemon testDebugUnitTest`
  - `DateGreetingTest`
  - `FaylumiDestinationTest`
  - `FaylumiLogicTest` (validation, money math, search, progress, recurrence, path-traversal guard)
  - `BackupManagerTest` (schema validation, malformed JSON rejection, media path stripping, shared card round-trip)
- `gradle --no-daemon lintDebug`

## Device Verification Checklist (Requires Emulator / Physical Device)
- Airplane mode end-to-end persistence across app restart.
- Display sizes: `320×640`, `360×800`, `393×873`, `432×960`, `600×960`, `840×1200` in portrait and landscape.
- Light / Dark / System themes, English & Hindi locales, font scaling up to `2.0×`, and TalkBack focus traversal.
- Actual WorkManager reminder notification delivery on API 26 and API 33+.
- Room migration tests once schema advances past `v1`.
