package com.soiadmahedi.qurantask.domain.model

/**
 * Supported division types inside `quran_core.db`'s `navigation_ranges` table.
 */
enum class NavigationUnitType(val dbType: String) {
    JUZ("juz"),
    HIZB("hizb"),
}

/**
 * Contiguous range of Ayahs within a single Surah belonging to a Juz or Hizb.
 */
data class NavigationSurahRange(
    val surahNumber: Int,
    val startAyah: Int,
    val endAyah: Int,
) {
    val ayahCount: Int
        get() = (endAyah - startAyah + 1).coerceAtLeast(0)
}

/**
 * Aggregated Juz (1..30) or Hizb (1..60) division spanning one or more Surahs.
 */
data class QuranNavigationUnit(
    val type: NavigationUnitType,
    val unitNumber: Int,
    val ranges: List<NavigationSurahRange>,
) {
    val totalAyahs: Int
        get() = ranges.sumOf { it.ayahCount }

    val primarySurahNumber: Int
        get() = ranges.firstOrNull()?.surahNumber ?: 1

    val primaryStartAyah: Int
        get() = ranges.firstOrNull()?.startAyah ?: 1

    val calligraphyGlyph: String
        get() = if (type == NavigationUnitType.JUZ) JuzMeta.glyphFor(unitNumber) else ""

    val arabicName: String
        get() = if (type == NavigationUnitType.JUZ) JuzMeta.nameArabicFor(unitNumber) else ""

    val banglaName: String
        get() = if (type == NavigationUnitType.JUZ) JuzMeta.nameBanglaFor(unitNumber) else ""

    val englishName: String
        get() = if (type == NavigationUnitType.JUZ) JuzMeta.nameEnglishFor(unitNumber) else ""

    val juzInfo: JuzInfo?
        get() = if (type == NavigationUnitType.JUZ) JuzMeta.infoFor(unitNumber) else null
}

/**
 * Tajweed rule entry from `quran_extras.db`'s `tajweed_rules`, enriched with localized strings.
 */
data class TajweedRuleItem(
    val ruleId: Int,
    val ruleNameBn: String,
    val descriptionBn: String,
    val ruleNameEn: String,
    val descriptionEn: String,
    val ruleNameAr: String,
    val descriptionAr: String,
    val exampleAr: String,
    val quranReference: String,
    val refSurahNumber: Int?,
    val refAyahNumber: Int?,
    val colorHex: String,
    val sampleAyatMarkup: String,
) {
    fun nameFor(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> ruleNameBn.ifBlank { ruleNameEn }
        AppLanguage.ARABIC -> ruleNameAr.ifBlank { ruleNameEn }
        AppLanguage.ENGLISH -> ruleNameEn.ifBlank { ruleNameBn }
    }

    fun descriptionFor(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> descriptionBn.ifBlank { descriptionEn }
        AppLanguage.ARABIC -> descriptionAr.ifBlank { descriptionEn }
        AppLanguage.ENGLISH -> descriptionEn.ifBlank { descriptionBn }
    }
}

/**
 * Search filter scope in the Full Quran Search UI.
 */
enum class QuranSearchScope {
    ALL,
    SURAHS,
    ARABIC,
    TRANSLATION,
    TAFSIR,
}

/**
 * Origin index for an Ayah search result.
 */
enum class AyahSearchHitSource {
    DIRECT_REF,
    ARABIC,
    TRANSLATION,
    TAFSIR,
}

/**
 * Single Ayah/Translation/Tafsir match returned by `QuranSearchRepository`.
 */
data class AyahSearchHit(
    val source: AyahSearchHitSource,
    val surahNumber: Int,
    val ayahNumber: Int,
    val sourceLabel: String,
    val arabicText: String,
    val snippetText: String,
    val isBanglaText: Boolean,
    val isRtlText: Boolean,
)

/**
 * Grouped Full Quran search response across Surah metadata/aliases, direct `S:A` references,
 * Arabic text, translations, and Tafsir.
 */
data class QuranSearchResults(
    val query: String,
    val scope: QuranSearchScope,
    val matchingSurahs: List<SurahSummary> = emptyList(),
    val directRefHit: AyahSearchHit? = null,
    val arabicHits: List<AyahSearchHit> = emptyList(),
    val translationHits: List<AyahSearchHit> = emptyList(),
    val tafsirHits: List<AyahSearchHit> = emptyList(),
) {
    val totalAyahHits: Int
        get() = (if (directRefHit != null) 1 else 0) +
            arabicHits.size + translationHits.size + tafsirHits.size

    val isEmpty: Boolean
        get() = matchingSurahs.isEmpty() && totalAyahHits == 0
}

