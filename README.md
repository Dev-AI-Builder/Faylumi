# Faylumi: Offline Life Toolkit

*A little help for everyday life.*

Faylumi is an open-source, offline-first, privacy-first Android application built with Kotlin, Jetpack Compose, and Material 3. It is designed to help people of all ages remember, organize, learn, manage, and accomplish everyday activities from one calm, accessible place.

## Current Status

**Phase 1 — Foundation (Initial Shell)**
- Gradle Kotlin DSL project with version catalog (`gradle/libs.versions.toml`)
- Strictly offline manifest (no `INTERNET` permission, `android:allowBackup="false"`)
- Brand Material 3 theme (Light, Dark, System default) with WCAG AA-verified contrast tokens
- English (`values/strings.xml`) and Hindi (`values-hi/strings.xml`) string resources
- Adaptive navigation shell:
  - Bottom `NavigationBar` on compact screens (`< 600 dp`)
  - `NavigationRail` on medium screens (`600–839 dp`)
  - `PermanentNavigationDrawer` on expanded screens (`>= 840 dp`)
- Initial destinations: Home, Life Cards, Organize, Library, More (with live theme switching, Privacy promise, and About cards)
- JVM unit tests for `DateGreeting` and `FaylumiDestination`
- GitHub Actions CI building the debug APK, running unit tests, and running Android Lint

## Compatibility

- **Minimum SDK:** API 26 (Android 8.0)
- **Target / Compile SDK:** API 36
- **Package ID:** `app.faylumi.mobile`

## Privacy

- No `INTERNET` permission requested in the app manifest
- No analytics, advertising SDKs, or cloud accounts
- `android:allowBackup="false"` so Android does not silently back up local data to the cloud

## Build & Verify

Compilation and checks run automatically via **GitHub Actions** (`.github/workflows/android-ci.yml`). To build locally with Gradle 8.11.1 and JDK 17+:

```bash
gradle assembleDebug
gradle testDebugUnitTest
gradle lintDebug
```

## License

MIT License — see [LICENSE](LICENSE).
