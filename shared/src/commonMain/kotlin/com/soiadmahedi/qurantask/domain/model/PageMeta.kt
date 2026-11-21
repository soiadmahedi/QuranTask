package com.soiadmahedi.qurantask.domain.model

/**
 * Summary metadata for one of the 604 pages of the standard Madani/Hafs Mushaf.
 */
data class MushafPageSummary(
    val pageNumber: Int,
    val juzNumber: Int,
    val ranges: List<NavigationSurahRange>,
) {
    val totalAyahs: Int
        get() = ranges.sumOf { it.ayahCount }

    val primarySurahNumber: Int
        get() = ranges.firstOrNull()?.surahNumber ?: 1

    val startAyahId: Int
        get() = ranges.firstOrNull()?.let { it.surahNumber * 1000 + it.startAyah } ?: 1001

    val endAyahId: Int
        get() = ranges.lastOrNull()?.let { it.surahNumber * 1000 + it.endAyah } ?: 1007
}

/**
 * Distinct reading modes supported when viewing Quran in Page mode.
 */
enum class PageViewMode {
    /** Combined view showing Arabic + all active Translations + Task checkboxes. */
    COMBINED,
    /** Continuous traditional Mushaf flow showing only Arabic text with Ayah end glyphs. */
    ARABIC_ONLY,
    /** Editorial book layout showing only Bangla translation. */
    BANGLA_ONLY,
    /** Editorial book layout showing only English translation. */
    ENGLISH_ONLY,
}

/**
 * Reading scope/type for the reader.
 */
enum class ReaderType {
    SURAH,
    JUZ,
    PAGE,
}
