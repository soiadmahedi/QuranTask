# Contributing to QuranTask

Thank you for considering contributing to **QuranTask**! Every improvement-whether fixing bugs, refining typography, adding translations, or improving platform support-helps readers build consistent daily Quran habits.

---

## Getting Started

1. **Fork & Clone**
   ```bash
   git clone https://github.com/soiadmahedi/QuranTask.git
   cd QuranTask
   ```
2. **Open in Android Studio / IntelliJ IDEA**
   - Ensure **JDK 21+** and Android SDK (`compileSdk 37`) are configured.
   - Sync Gradle (`./gradlew` wrapper handles Gradle `9.9.0` automatically).
3. **Architecture Guide**
   - Read [`PROJECT_CONTEXT.md`](PROJECT_CONTEXT.md) first for database schemas (`quran_core.db`, `quran_extras.db`, `user_data.db`), canonical `ayah_id` (`surah_no * 1000 + ayah_no`), localization rules (`AppStrings`), and Compose styling conventions.

---

## Code & UI Guidelines

- **Localization**: Every visible UI string must be added to `AppStrings` with translations for **English (`StringsEn`)**, **Bangla (`StringsBn`)**, and **Arabic (`StringsAr`)**. Format visible numbers using `strings.formatNumber(...)` or `localizeDigits(...)`.
- **Storage Invariants**: Never store localized digits inside SQLite columns (`YYYY-MM-DD` date strings must stay ASCII).
- **Card-Free Editorial Design**: Prefer clean, borderless Surface typography and subtle hairline dividers over heavy nested cards.
- **No Unapproved Proprietary Assets**: Do not add proprietary fonts, copyrighted audio/text without explicit FOSS-compatible redistribution permission, API keys, or keystores.
- **Offline Privacy**: Keep the app 100% offline without telemetry or unnecessary Android permissions.

---

## Running Checks Before Opening a PR

Run all compilation checks and unit tests locally:

```bash
./gradlew :shared:compileKotlinJvm :shared:jvmTest :shared:testAndroidHostTest :androidApp:assembleDebug :desktopApp:compileKotlin
```

If you add parsing, search, progress calculation, or pagination logic, add unit tests under `shared/src/commonTest/` (or platform-specific test source sets).

---

## Pull Request Process

1. Create a feature branch from `master`.
2. Keep commits focused and descriptive.
3. Fill out the Pull Request template cleanly, noting what was tested.
4. All contributions submitted to this repository are licensed under **GPL-3.0**.
