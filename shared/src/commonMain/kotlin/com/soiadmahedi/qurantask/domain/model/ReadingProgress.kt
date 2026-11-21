package com.soiadmahedi.qurantask.domain.model

import kotlin.math.roundToInt

/**
 * Independent reading task tracks a user can tick off for each Ayah (Arabic, Bangla, English, Tafsir).
 */
enum class ReadingTrack(val code: String) {
    ARABIC("ar"),
    BANGLA("bn"),
    ENGLISH("en"),
    TAFSIR("tf"),
    ;

    companion object {
        fun fromCode(code: String): ReadingTrack? =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
    }
}

/**
 * Per-Surah completion counts across Arabic, Bangla, English, and Tafsir tracks.
 */
data class SurahTrackProgress(
    val totalAyahs: Int,
    val arabicRead: Int = 0,
    val banglaRead: Int = 0,
    val englishRead: Int = 0,
    val tafsirRead: Int = 0,
) {
    val arabicFraction: Float get() = ratioOf(arabicRead, totalAyahs)
    val banglaFraction: Float get() = ratioOf(banglaRead, totalAyahs)
    val englishFraction: Float get() = ratioOf(englishRead, totalAyahs)
    val tafsirFraction: Float get() = ratioOf(tafsirRead, totalAyahs)

    fun readFor(track: ReadingTrack): Int = when (track) {
        ReadingTrack.ARABIC -> arabicRead
        ReadingTrack.BANGLA -> banglaRead
        ReadingTrack.ENGLISH -> englishRead
        ReadingTrack.TAFSIR -> tafsirRead
    }

    fun fractionFor(track: ReadingTrack): Float = when (track) {
        ReadingTrack.ARABIC -> arabicFraction
        ReadingTrack.BANGLA -> banglaFraction
        ReadingTrack.ENGLISH -> englishFraction
        ReadingTrack.TAFSIR -> tafsirFraction
    }

    private fun ratioOf(read: Int, total: Int): Float =
        if (total <= 0) 0f else (read.toFloat() / total.toFloat()).coerceIn(0f, 1f)
}

/**
 * Aggregated read counts per track for a given period (day, month, or all-time).
 */
data class TrackReportCounts(
    val arabicCount: Int = 0,
    val banglaCount: Int = 0,
    val englishCount: Int = 0,
    val tafsirCount: Int = 0,
) {
    val totalCount: Int
        get() = arabicCount + banglaCount + englishCount + tafsirCount

    fun countFor(track: ReadingTrack): Int = when (track) {
        ReadingTrack.ARABIC -> arabicCount
        ReadingTrack.BANGLA -> banglaCount
        ReadingTrack.ENGLISH -> englishCount
        ReadingTrack.TAFSIR -> tafsirCount
    }

    fun totalFor(tracks: Collection<ReadingTrack>): Int =
        tracks.sumOf { countFor(it) }
}

/**
 * Records the most recently read Surah and Ayah for one-tap continuation from Home.
 */
data class LastReadPosition(
    val surahNumber: Int,
    val ayahNumber: Int,
    val track: ReadingTrack,
    val updatedAtEpochMs: Long = 0L,
)

/**
 * Detailed report of lifetime app usage, active reading days, streaks, and all-time/yearly logs.
 */
data class LifetimeUsageReport(
    val firstRecordedDate: String? = null,
    val totalActiveDays: Int = 0,
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val totalDaysSinceFirst: Int = 0,
    val yearsSpan: Int = 0,
    val monthsSpan: Int = 0,
    val daysSpan: Int = 0,
    val thisYear: TrackReportCounts = TrackReportCounts(),
    val allTimeLogs: TrackReportCounts = TrackReportCounts(),
)

/**
 * Daily, monthly, and overall reading report summary shown on the home dashboard.
 */
data class ReadingReportSummary(
    val today: TrackReportCounts = TrackReportCounts(),
    val thisMonth: TrackReportCounts = TrackReportCounts(),
    val overallCompleted: TrackReportCounts = TrackReportCounts(),
    val dailyGoalAyahs: Int = DEFAULT_DAILY_GOAL_AYAHS,
    val lifetime: LifetimeUsageReport = LifetimeUsageReport(),
) {
    val dailyGoalFraction: Float
        get() = dailyGoalFractionFor(ReadingTrack.entries)

    fun dailyGoalFractionFor(tracks: Collection<ReadingTrack>): Float {
        if (dailyGoalAyahs <= 0) return 0f
        return (today.totalFor(tracks).toFloat() / dailyGoalAyahs.toFloat()).coerceIn(0f, 1f)
    }

    fun overallTargetFor(tracks: Collection<ReadingTrack>): Int =
        if (tracks.isEmpty()) 0 else TOTAL_QURAN_AYAHS * tracks.size

    fun overallFractionFor(tracks: Collection<ReadingTrack>): Float {
        val target = overallTargetFor(tracks)
        if (target <= 0) return 0f
        return (overallCompleted.totalFor(tracks).toFloat() / target.toFloat()).coerceIn(0f, 1f)
    }

    companion object {
        const val DEFAULT_DAILY_GOAL_AYAHS = 15
        const val TOTAL_QURAN_AYAHS = 6236
    }
}

/**
 * Computes integer completion percentage `[0..100]` safely for display badges.
 */
fun progressPercentOf(completed: Int, total: Int): Int {
    if (total <= 0) return 0
    return ((completed.coerceAtLeast(0).toFloat() / total.toFloat()) * 100f)
        .roundToInt()
        .coerceIn(0, 100)
}

/**
 * Combined progress state loaded from `user_data.db`.
 */
data class ReadingProgressSnapshot(
    val perSurah: Map<Int, SurahTrackProgress> = emptyMap(),
    val report: ReadingReportSummary = ReadingReportSummary(),
    val lastRead: LastReadPosition? = null,
)
