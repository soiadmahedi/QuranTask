# Database Attribution & Credits

## 1. `quran_core.db`
- **Source Project:** AlfaazPlus / QuranApp (`https://github.com/AlfaazPlus/QuranApp`)
- **Original File Path:** `app/src/main/assets/db/quranapp.db`
- **License:** GNU General Public License v3.0 (GPL-3.0) - see upstream repository `LICENSE`.
- **Contents Included:**
  - `surahs`, `surah_localizations` (multi-language including `ar`, `bn`, `en`), `surah_search_aliases`, `surah_search_aliases_fts`
  - `ayahs`, `ayah_words` (`uthmani`, `kfqpc_v1`, `kfqpc_v2`, `dk_indopak`), `arabic_search` (FTS5)
  - `mushafs`, `mushaf_map`, `navigation_ranges` (`juz`, `hizb`, `rub`, `manzil`)
  - `mutashabihat_phrases`, `mutashabihat_phrase_ayah`, `similar_verses`

## 2. `quran_extras.db`
Built from offline assets (linked to `quran_core.db` via `ayah_id = surah_no * 1000 + ayah_no`):
- **Translations & Transliteration (`ayah_translations`, `translations_fts`):**
  - Source: AlfaazPlus / QuranApp (`https://github.com/AlfaazPlus/QuranApp`)
  - Editions: `bn_mujibur-rahman`, `en_saheeh_v1_1_1` (with footnotes), `en_the_clear_quran` (with footnotes), `en_transliteration`
- **Bangla Tafsir, Word-by-Word & Tajweed (`ayah_tafsirs`, `tafsirs_fts`, `word_by_word`, `ayah_tajweed`, `tajweed_rules`):**
  - Sources: `spa5k/tafsir_api` (`https://github.com/spa5k/tafsir_api`), `fawazahmed0/quran-api` (`https://github.com/fawazahmed0/quran-api`), `AlfaazPlus/QuranApp`, and curated Bangla Tajweed rules metadata.
  - Word-by-Word includes `meaning_bn`, `meaning_en`, and `meaning_in` aligned to 0-based `word_index`.

## Usage Note
Keep credit and link (`https://github.com/AlfaazPlus/QuranApp`) included in open-source releases and in-app About/Credits screen.
