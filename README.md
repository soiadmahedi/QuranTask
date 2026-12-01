<div align="center">

<img src="shared/src/commonMain/composeResources/drawable/app_icon.png" width="120" alt="QuranTask Logo" />

# QuranTask

**Offline-first Kotlin Multiplatform Quran Reader & Multi-Track Reading Task Tracker**

An official open-source project by **[Soiad Mahedi](https://soiadmahedi.top/)** · [Portfolio](https://soiadmahedi.github.io/)

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-059669.svg)](LICENSE)
[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF.svg)](https://kotlinlang.org/)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.12.2-4285F4.svg)](https://www.jetbrains.com/lp/compose-multiplatform/)

Targeting **Android**, **Desktop (JVM)**, and **iOS** - 100% offline, zero ads, zero tracking, zero network permissions.

</div>

---

## Screenshots

<p align="center">
  <img src="screenshot/1.png" width="200" alt="QuranTask Screenshot 1" />
  <img src="screenshot/2.png" width="200" alt="QuranTask Screenshot 2" />
  <img src="screenshot/3.png" width="200" alt="QuranTask Screenshot 3" />
  <img src="screenshot/4.png" width="200" alt="QuranTask Screenshot 4" />
  <br />
  <img src="screenshot/5.png" width="200" alt="QuranTask Screenshot 5" />
  <img src="screenshot/6.png" width="200" alt="QuranTask Screenshot 6" />
  <img src="screenshot/7.png" width="200" alt="QuranTask Screenshot 7" />
  <img src="screenshot/8.png" width="200" alt="QuranTask Screenshot 8" />
</p>

---

## Key Features

- **4 Independent Reading Task Tracks per Ayah**: Track your daily progress separately across:
  1. **Arabic Tilawat** (`ar`)
  2. **Bangla Translation** (`bn` - Shaikh Mujibur Rahman)
  3. **English Translation** (`en` - Sahih International & The Clear Quran with footnotes)
  4. **Bangla Tafsir** (`tf` - Tafsir Zakaria)
- **Flexible Quran Navigation**:
  - Browse by **114 Surahs**, **30 Juz (Para)**, **60 Hizb**, or **604 Madani Mushaf Pages**
  - Website-style multi-page pagination bar and quick Quran Navigator sheet
- **4 Reading Views in Page Mode**:
  - **Task & Translation** (combined card-free study view with Word-by-Word, Transliteration, Translations & Tafsir)
  - **Arabic Only**, **Bangla Only**, and **English Only** - continuous Mushaf/book flowing prose with inline Ayah task buttons and a one-tap **Mark All** action
- **Quran Typography, Scripts & Tajweed**:
  - Toggle between **IndoPak (`Scheherazade New`)** and **Uthmani (`KFGQPC HAFS`)** scripts
  - Inline color-coded **Tajweed highlighting** + dedicated **15-Rule Tajweed Guide** with live Quranic examples
  - **Word-by-Word (WBW)** interlinear meanings in English, Bangla, and Indonesian
- **Offline Full-Quran Search (SQLite FTS5)**:
  - Instant multi-scope search across Surah names/aliases, direct `Surah:Ayah` references (supporting English, Bangla `২:২৫৫`, and Arabic digits), Arabic Ayahs, Translations, and Bangla Tafsir
- **Daily, Monthly, Yearly & All-Time Progress Reports**:
  - Persistent local tracking with daily reading goal (`15` Ayahs/day default), active days, current/best streaks, and responsive adaptive Home grid
- **Tri-Lingual UI & Theme Support**:
  - Complete **English**, **Bangla (বাংলা)**, and **Arabic (العربية RTL)** localization
  - **System Default**, **Light**, and **Dark** themes

---

## Architecture & Module Structure

| Module / Path | Responsibility |
|---|---|
| `shared/commonMain` | Shared Kotlin Multiplatform business logic, SQLite repositories (`quran_core.db`, `quran_extras.db`, `user_data.db`), ViewModels, Compose UI screens, i18n (`AppStrings`), and bundled fonts/assets |
| `shared/androidMain`, `jvmMain`, `iosMain` | Platform storage paths, locale-safe ISO dates, system bar appearance, and back gesture handlers |
| `androidApp` | Android Jetpack Compose entry point (`MainActivity`), SplashScreen API, adaptive icons |
| `desktopApp` | Compose Desktop JVM entry point and native distribution config (`.dmg`, `.msi`, `.deb`) |
| `iosApp` | Xcode / SwiftUI host wrapper (`ComposeUIViewController`) |

---

## Prerequisites & Setup

- **JDK 21+** (project builds cleanly with OpenJDK 21 / 25; Kotlin JVM target 11)
- **Android Studio** (AGP `9.5.1`, `compileSdk = 37`, `minSdk = 24`)
- **Xcode on macOS** (required only for building/running `:iosApp`)

---

## Building & Running

### Android
```bash
# Assemble debug APK
./gradlew :androidApp:assembleDebug

# Install debug build on a connected device/emulator
./gradlew :androidApp:installDebug
```

### Desktop (JVM)
```bash
# Run Desktop app
./gradlew :desktopApp:run

# Compile Desktop module
./gradlew :desktopApp:compileKotlin
```

### iOS (macOS + Xcode)
Open [`iosApp/`](iosApp) in Xcode and run the `iosApp` scheme, or run simulator tests via Gradle.

### Running Unit Tests
```bash
# JVM tests
./gradlew :shared:jvmTest

# Android host unit tests
./gradlew :shared:testAndroidHostTest

# Full verification check
./gradlew :shared:compileKotlinJvm :shared:jvmTest :shared:testAndroidHostTest :androidApp:assembleDebug :desktopApp:compileKotlin
```

---

## Privacy

QuranTask works **100% offline** with **zero network permissions**, **zero analytics**, and **zero telemetry**. All reading progress and settings remain strictly on your device inside `user_data.db`. See [PRIVACY.md](PRIVACY.md).

---

## Credits & License

QuranTask is licensed under the **GNU General Public License v3.0 (GPL-3.0)** - see [LICENSE](LICENSE).

All Quran databases, translations, Tafsir, Tajweed annotations, and fonts are made possible thanks to [AlfaazPlus/QuranApp](https://github.com/AlfaazPlus/QuranApp), [fawazahmed0/quran-api](https://github.com/fawazahmed0/quran-api), [spa5k/tafsir_api](https://github.com/spa5k/tafsir_api), scholars, Tanzil, QuranEnc, Quran.com, Tarteel QUL, KFGQPC, and SIL Global. Full attributions are listed in [CREDITS.md](CREDITS.md) and inside the app under **Settings → Open Source Credits & Licenses**.

---

## Author & Contact

- **Developer:** Soiad Mahedi
- **Official Website:** https://soiadmahedi.top/
- **GitHub Pages / Portfolio:** https://soiadmahedi.github.io/
- **Email:** [`contactsoiadmahedi@gmail.com`](mailto:contactsoiadmahedi@gmail.com)
- **Issues & Support:** [GitHub Issues](https://github.com/soiadmahedi/QuranTask/issues)
