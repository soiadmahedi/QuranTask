# Offline Data & Font Credits (QuranTask)

When publishing **QuranTask** as open-source, retain the following upstream attributions:

## 1. AlfaazPlus - QuranApp
- **Repository:** https://github.com/AlfaazPlus/QuranApp
- **License:** GNU General Public License v3.0 (GPL-3.0)
- **Imported Assets:**
  - `files/db/quran_core.db` (from `app/src/main/assets/db/quranapp.db`)
  - `files/db/quran_extras.db` (`ayah_translations` for `bn_mujibur-rahman`, `en_saheeh_v1_1_1`, `en_the_clear_quran`, `en_transliteration`)
  - `font/uthmanic_hafs.ttf`, `font/scheherazadenew_regular.ttf`, `font/suracon.ttf`, `font/quran_common.ttf`
- **Upstream Quran Data Acknowledgments (per QuranApp README):**
  - Tanzil (`https://tanzil.net/`), QuranEnc (`https://quranenc.com/`), Quran.com (`https://quran.com/`), KFGQPC (`uthmanic_hafs.ttf`), SIL International (`scheherazadenew_regular.ttf` - SIL Open Font License).

## 2. fawazahmed0/quran-api & spa5k/tafsir_api
- **Repositories:**
  - `https://github.com/fawazahmed0/quran-api`
  - `https://github.com/spa5k/tafsir_api`
- **Imported into `files/db/quran_extras.db`:**
  - `ayah_tafsirs` (`bn_zakaria_tafsir` - Bangla Tafsir by Dr. Abu Bakr Muhammad Zakaria)
  - `word_by_word` (77,429 words with `meaning_bn`, `meaning_en`, `meaning_in`)
  - `ayah_tajweed` & `tajweed_rules` (6,236 annotated verses + 15 Bangla Tajweed rules, compiled and structured for offline study)
