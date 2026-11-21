package com.soiadmahedi.qurantask.domain.model

/**
 * Revelation classification for a Surah in the Quran.
 */
enum class RevelationType {
    MECCAN,
    MEDINAN,
    ;

    companion object {
        fun fromDbValue(raw: String): RevelationType =
            if (raw.equals("medinan", ignoreCase = true)) MEDINAN else MECCAN
    }
}

/**
 * Metadata and localized names for a single Surah displayed on the home screen.
 */
data class SurahSummary(
    val surahNumber: Int,
    val ayahCount: Int,
    val revelationOrder: Int,
    val rukusCount: Int,
    val revelationType: RevelationType,
    val nameArabic: String,
    val nameEnglish: String,
    val meaningEnglish: String,
    val nameBangla: String,
    val meaningBangla: String,
)

