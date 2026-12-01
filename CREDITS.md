# Credits, Attributions & Third-Party Licenses

**QuranTask** is an official open-source project by **Soiad Mahedi** ([soiadmahedi.top](https://soiadmahedi.top/) · [soiadmahedi.github.io](https://soiadmahedi.github.io/)), released under the [GNU General Public License v3.0](LICENSE) (`GPL-3.0`).
This project relies on the work of Islamic scholars, open-source Quran projects, font foundries, and cross-platform libraries. All upstream copyrights and attributions are preserved below.

---

## 1. Upstream Quran Projects & Offline Databases

### AlfaazPlus - QuranApp
- **Repository:** https://github.com/AlfaazPlus/QuranApp
- **License:** GNU General Public License v3.0 (`GPL-3.0`)
- **Used Assets:**
  - `shared/src/commonMain/composeResources/files/db/quran_core.db` (derived from `app/src/main/assets/db/quranapp.db`): Surahs, localizations, Ayahs, scripts (`uthmani`, `dk_indopak`, `kfqpc_v1`, `kfqpc_v2`), `arabic_search` FTS5, `mushaf_map`, `navigation_ranges` (Juz/Hizb/Rub/Manzil), and Mutashabihat/similar verses tables.
  - Translations & transliteration ingested into `quran_extras.db` (`bn_mujibur-rahman`, `en_saheeh_v1_1_1`, `en_the_clear_quran`, `en_transliteration`).
  - Fonts: `uthmanic_hafs.ttf`, `scheherazadenew_regular.ttf`, `suracon.ttf`, `quran_common.ttf`.

### fawazahmed0 - quran-api
- **Repository:** https://github.com/fawazahmed0/quran-api
- **Used Assets:**
  - Supplementary Quran JSON datasets ingested into `quran_extras.db` (Word-by-Word / edition reference data).

### spa5k - tafsir_api
- **Repository:** https://github.com/spa5k/tafsir_api
- **Used Assets:**
  - Bangla Tafsir (`bn_zakaria_tafsir`) by Dr. Abu Bakr Muhammad Zakaria, ingested into `quran_extras.db`.

### Tajweed & Curated Study Metadata
- **Used Assets:**
  - 77,429-entry Word-by-Word meanings (`meaning_bn`, `meaning_en`, `meaning_in`), inline Tajweed annotations across 6,236 Ayahs (`ayah_tajweed`), and 15 Bangla Tajweed rules (`tajweed_rules`) compiled and formatted from open Quranic datasets.

### Upstream Quranic Data Authorities (via upstream acknowledgments)
- **Tanzil Project:** https://tanzil.net/
- **QuranEnc:** https://quranenc.com/
- **Quran.com:** https://quran.com/
- **Tarteel QUL:** https://qul.tarteel.ai/

---

## 2. Translations & Tafsir Editions

| Edition ID | Work / Author | Language |
|---|---|---|
| `bn_mujibur-rahman` | Shaikh Mujibur Rahman | Bangla |
| `bn_zakaria_tafsir` | Tafsir Zakaria - Dr. Abu Bakr Muhammad Zakaria | Bangla |
| `en_saheeh_v1_1_1` | Sahih International (with footnotes) | English |
| `en_the_clear_quran` | The Clear Quran - Dr. Mustafa Khattab (with footnotes) | English |
| `en_transliteration` | Transliteration Guide | English |

---

## 3. Typography & Bundled Fonts

All bundled fonts live under `shared/src/commonMain/composeResources/font/`:

| File | Font / Author / Foundry | License & Notes |
|---|---|---|
| `scheherazadenew_regular.ttf` | Scheherazade New - SIL Global (https://software.sil.org/wstech) | **SIL Open Font License 1.1** (`OFL-1.1`) |
| `cairo_regular.ttf` | Cairo - Mohamed Gaber & The Cairo Project Authors | **SIL Open Font License 1.1** (`OFL-1.1`) |
| `uthmanic_hafs.ttf` | KFGQPC HAFS Uthmanic Script - King Fahd Glorious Quran Printing Complex (https://fonts.qurancomplex.gov.sa/) | KFGQPC Electronic EULA (free non-commercial/non-modified distribution permitted) |
| `suracon.ttf` | Surah Name Calligraphy (`suracon`) | Included via AlfaazPlus/QuranApp (`GPL-3.0`) |
| `quran_common.ttf` | `quran-common` - Tarteel QUL (https://qul.tarteel.ai) | Included via AlfaazPlus/QuranApp / Tarteel QUL |
| `noto_serif_bengali_regular.ttf` | Noto Serif Bengali - Google Fonts (https://github.com/notofonts/bengali) | **SIL Open Font License 1.1** |

---

## 4. Open-Source Libraries & Frameworks

- **Kotlin Multiplatform & Kotlin Coroutines** - Apache License 2.0
- **Compose Multiplatform & Material 3 (JetBrains)** - Apache License 2.0
- **AndroidX Lifecycle, Activity Compose, Core KTX, Core Splashscreen, SQLite Bundled** - Apache License 2.0
