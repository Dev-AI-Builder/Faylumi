# Contributing to Faylumi

1. Fork the repository and create a branch from `main`.
2. Keep changes small, focused, and strictly offline-first (do not add `INTERNET` permission, analytics, or ads).
3. Follow Kotlin official coding style, Material 3 accessible contrast rules, and put all user-facing strings in `res/values/strings.xml` (and `res/values-hi/strings.xml` when possible).
4. Add unit tests under `app/src/test/` for domain logic and validators.
5. Verify GitHub Actions CI (`assembleDebug`, `testDebugUnitTest`, `lintDebug`) passes on your pull request.
