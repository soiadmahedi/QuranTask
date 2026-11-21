package com.soiadmahedi.qurantask.data.repository

import androidx.sqlite.SQLiteConnection
import com.soiadmahedi.qurantask.core.database.UserDatabase
import com.soiadmahedi.qurantask.core.time.DateCalculations
import com.soiadmahedi.qurantask.core.time.DateSpan
import com.soiadmahedi.qurantask.core.time.currentEpochMillis
import com.soiadmahedi.qurantask.core.time.currentLocalDateIso
import com.soiadmahedi.qurantask.domain.model.LastReadPosition
import com.soiadmahedi.qurantask.domain.model.LifetimeUsageReport
import com.soiadmahedi.qurantask.domain.model.NavigationSurahRange
import com.soiadmahedi.qurantask.domain.model.ReadingProgressSnapshot
import com.soiadmahedi.qurantask.domain.model.ReadingReportSummary
import com.soiadmahedi.qurantask.domain.model.ReadingTrack
import com.soiadmahedi.qurantask.domain.model.SurahTrackProgress
import com.soiadmahedi.qurantask.domain.model.TrackReportCounts
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Broadcasts monotonic revision increments whenever `user_data.db` reading progress or goals change.
 */
object ReadingProgressEvents {
    private val _revision = MutableStateFlow(0L)
    val revision: StateFlow<Long> = _revision.asStateFlow()

    fun notifyChanged() {
        _revision.update { it + 1L }
    }
}

/**
 * Reads and updates per-Ayah reading progress, last-read position, and daily/monthly reports in `user_data.db`.
 */
class ReadingProgressRepository {

    suspend fun getProgressSnapshot(
        surahTotals: Map<Int, Int>,
        todayIso: String = currentLocalDateIso(),
    ): ReadingProgressSnapshot = UserDatabase.withConnection { conn ->
        readProgressSnapshot(conn, surahTotals, todayIso)
    }

    suspend fun getSurahCompletedTracks(surahNo: Int): Map<Int, Set<ReadingTrack>> =
        UserDatabase.withConnection { conn ->
            readSurahCompletedTracks(conn, surahNo)
        }

    suspend fun getRangesCompletedTracks(ranges: List<NavigationSurahRange>): Map<Int, Set<ReadingTrack>> =
        UserDatabase.withConnection { conn ->
            readRangesCompletedTracks(conn, ranges)
        }

    suspend fun setAyahsCompleted(
        track: ReadingTrack,
        surahNo: Int,
        ayahNumbers: List<Int>,
        completed: Boolean,
        dateIso: String = currentLocalDateIso(),
        timestampMs: Long = currentEpochMillis(),
    ) {
        if (ayahNumbers.isEmpty()) return
        UserDatabase.withConnection { conn ->
            writeAyahsCompleted(
                conn = conn,
                track = track,
                surahNo = surahNo,
                ayahNumbers = ayahNumbers,
                completed = completed,
                dateIso = dateIso,
                timestampMs = timestampMs,
            )
        }
        ReadingProgressEvents.notifyChanged()
    }

    companion object {
        private const val KEY_DAILY_GOAL_AYAHS = "daily_goal_ayahs"
        private const val KEY_LAST_READ_SURAH = "last_read_surah"
        private const val KEY_LAST_READ_AYAH = "last_read_ayah"
        private const val KEY_LAST_READ_TRACK = "last_read_track"
        private const val KEY_LAST_READ_AT_MS = "last_read_at_ms"

        /**
         * Loads completed [ReadingTrack]s grouped by `ayah_no` for [surahNo].
         */
        fun readSurahCompletedTracks(
            conn: SQLiteConnection,
            surahNo: Int,
        ): Map<Int, Set<ReadingTrack>> {
            val stmt = conn.prepare(
                "SELECT ayah_no, track FROM ayah_reading_progress WHERE surah_no = ?"
            )
            val result = mutableMapOf<Int, MutableSet<ReadingTrack>>()
            try {
                stmt.bindLong(1, surahNo.toLong())
                while (stmt.step()) {
                    val ayahNo = stmt.getLong(0).toInt()
                    val track = ReadingTrack.fromCode(stmt.getText(1)) ?: continue
                    result.getOrPut(ayahNo) { mutableSetOf() }.add(track)
                }
            } finally {
                stmt.close()
            }
            return result
        }

        /**
         * Loads completed [ReadingTrack]s grouped by `ayah_id` for given [ranges].
         */
        fun readRangesCompletedTracks(
            conn: SQLiteConnection,
            ranges: List<NavigationSurahRange>,
        ): Map<Int, Set<ReadingTrack>> {
            if (ranges.isEmpty()) return emptyMap()
            val result = mutableMapOf<Int, MutableSet<ReadingTrack>>()
            val stmt = conn.prepare(
                "SELECT ayah_id, track FROM ayah_reading_progress WHERE ayah_id BETWEEN ? AND ?"
            )
            try {
                for (range in ranges) {
                    val startId = range.surahNumber * 1000 + range.startAyah
                    val endId = range.surahNumber * 1000 + range.endAyah
                    stmt.reset()
                    stmt.bindLong(1, startId.toLong())
                    stmt.bindLong(2, endId.toLong())
                    while (stmt.step()) {
                        val ayahId = stmt.getLong(0).toInt()
                        val track = ReadingTrack.fromCode(stmt.getText(1)) ?: continue
                        result.getOrPut(ayahId) { mutableSetOf() }.add(track)
                    }
                }
            } finally {
                stmt.close()
            }
            return result
        }

        /**
         * Reads per-Surah track progress, last-read bookmark, and daily/monthly aggregates from [conn].
         */
        fun readProgressSnapshot(
            conn: SQLiteConnection,
            surahTotals: Map<Int, Int>,
            todayIso: String,
        ): ReadingProgressSnapshot {
            val monthPrefix = if (todayIso.length >= 7) "${todayIso.substring(0, 7)}-%" else "$todayIso%"
            val trackCount = ReadingTrack.entries.size

            val countsBySurah = mutableMapOf<Int, IntArray>()
            val perSurahStmt = conn.prepare(
                "SELECT surah_no, track, COUNT(*) FROM ayah_reading_progress GROUP BY surah_no, track"
            )
            try {
                while (perSurahStmt.step()) {
                    val surahNo = perSurahStmt.getLong(0).toInt()
                    val track = ReadingTrack.fromCode(perSurahStmt.getText(1)) ?: continue
                    val count = perSurahStmt.getLong(2).toInt()
                    val arr = countsBySurah.getOrPut(surahNo) { IntArray(trackCount) }
                    arr[track.ordinal] = count
                }
            } finally {
                perSurahStmt.close()
            }

            var totalArabic = 0
            var totalBangla = 0
            var totalEnglish = 0
            var totalTafsir = 0
            val perSurah = buildMap {
                for ((surahNo, totalAyahs) in surahTotals) {
                    val arr = countsBySurah[surahNo]
                    val ar = (arr?.get(ReadingTrack.ARABIC.ordinal) ?: 0).coerceIn(0, totalAyahs)
                    val bn = (arr?.get(ReadingTrack.BANGLA.ordinal) ?: 0).coerceIn(0, totalAyahs)
                    val en = (arr?.get(ReadingTrack.ENGLISH.ordinal) ?: 0).coerceIn(0, totalAyahs)
                    val tf = (arr?.get(ReadingTrack.TAFSIR.ordinal) ?: 0).coerceIn(0, totalAyahs)
                    totalArabic += ar
                    totalBangla += bn
                    totalEnglish += en
                    totalTafsir += tf
                    put(
                        surahNo,
                        SurahTrackProgress(
                            totalAyahs = totalAyahs,
                            arabicRead = ar,
                            banglaRead = bn,
                            englishRead = en,
                            tafsirRead = tf,
                        ),
                    )
                }
            }

            val todayCounts = queryLogCounts(
                conn = conn,
                sql = "SELECT track, COALESCE(SUM(ayahs_read), 0) FROM daily_reading_logs WHERE log_date = ? GROUP BY track",
                param = todayIso,
            )
            val monthCounts = queryLogCounts(
                conn = conn,
                sql = "SELECT track, COALESCE(SUM(ayahs_read), 0) FROM daily_reading_logs WHERE log_date LIKE ? GROUP BY track",
                param = monthPrefix,
            )
            val yearPrefix = if (todayIso.length >= 4) "${todayIso.substring(0, 4)}-%" else "$todayIso%"
            val yearCounts = queryLogCounts(
                conn = conn,
                sql = "SELECT track, COALESCE(SUM(ayahs_read), 0) FROM daily_reading_logs WHERE log_date LIKE ? GROUP BY track",
                param = yearPrefix,
            )
            val allTimeLogCounts = queryLogCounts(
                conn = conn,
                sql = "SELECT track, COALESCE(SUM(ayahs_read), 0) FROM daily_reading_logs GROUP BY track",
                param = null,
            )
            val firstDate = queryFirstRecordedDate(conn)
            val activeDates = queryActiveLogDatesDesc(conn)
            val streakInfo = DateCalculations.calculateStreaks(activeDates, todayIso)
            val dateSpan = if (firstDate != null) {
                DateCalculations.calculateDifference(firstDate, todayIso)
            } else {
                DateSpan(0, 0, 0, 0)
            }
            val lifetime = LifetimeUsageReport(
                firstRecordedDate = firstDate,
                totalActiveDays = activeDates.size,
                currentStreakDays = streakInfo.currentStreak,
                longestStreakDays = streakInfo.longestStreak,
                totalDaysSinceFirst = dateSpan.totalDays,
                yearsSpan = dateSpan.years,
                monthsSpan = dateSpan.months,
                daysSpan = dateSpan.days,
                thisYear = yearCounts,
                allTimeLogs = allTimeLogCounts,
            )
            val dailyGoal = queryDailyGoal(conn)
            val lastRead = queryLastRead(conn)

            return ReadingProgressSnapshot(
                perSurah = perSurah,
                report = ReadingReportSummary(
                    today = todayCounts,
                    thisMonth = monthCounts,
                    overallCompleted = TrackReportCounts(
                        arabicCount = totalArabic,
                        banglaCount = totalBangla,
                        englishCount = totalEnglish,
                        tafsirCount = totalTafsir,
                    ),
                    dailyGoalAyahs = dailyGoal,
                    lifetime = lifetime,
                ),
                lastRead = lastRead,
            )
        }

        /**
         * Atomically marks or unmarks [ayahNumbers] for [track] in [surahNo], updates
         * `daily_reading_logs`, and maintains the most recent `last_read_*` position.
         */
        fun writeAyahsCompleted(
            conn: SQLiteConnection,
            track: ReadingTrack,
            surahNo: Int,
            ayahNumbers: List<Int>,
            completed: Boolean,
            dateIso: String,
            timestampMs: Long,
        ) {
            val distinctAyahs = ayahNumbers.distinct()
            if (distinctAyahs.isEmpty()) return

            UserDatabase.executeSql(conn, "BEGIN IMMEDIATE")
            var committed = false
            try {
                if (completed) {
                    var addedCount = 0
                    val insertStmt = conn.prepare(
                        """
                        INSERT OR IGNORE INTO ayah_reading_progress (
                            track, ayah_id, surah_no, ayah_no, completed_at_epoch_ms, completed_date
                        ) VALUES (?, ?, ?, ?, ?, ?)
                        """.trimIndent()
                    )
                    try {
                        for (ayahNo in distinctAyahs) {
                            val ayahId = surahNo * 1000 + ayahNo
                            if (findAyahCompletedDate(conn, track, ayahId) == null) {
                                insertStmt.reset()
                                insertStmt.bindText(1, track.code)
                                insertStmt.bindLong(2, ayahId.toLong())
                                insertStmt.bindLong(3, surahNo.toLong())
                                insertStmt.bindLong(4, ayahNo.toLong())
                                insertStmt.bindLong(5, timestampMs)
                                insertStmt.bindText(6, dateIso)
                                insertStmt.step()
                                addedCount++
                            }
                        }
                    } finally {
                        insertStmt.close()
                    }
                    if (addedCount > 0) {
                        adjustDailyLog(conn, dateIso, track, addedCount, timestampMs)
                    }
                    val targetAyah = distinctAyahs.max()
                    saveLastRead(
                        conn = conn,
                        position = LastReadPosition(
                            surahNumber = surahNo,
                            ayahNumber = targetAyah,
                            track = track,
                            updatedAtEpochMs = timestampMs,
                        ),
                    )
                } else {
                    val decrementsByDate = mutableMapOf<String, Int>()
                    val deletedSet = distinctAyahs.toSet()
                    val deleteStmt = conn.prepare(
                        "DELETE FROM ayah_reading_progress WHERE track = ? AND ayah_id = ?"
                    )
                    try {
                        for (ayahNo in distinctAyahs) {
                            val ayahId = surahNo * 1000 + ayahNo
                            val recordedDate = findAyahCompletedDate(conn, track, ayahId)
                            if (recordedDate != null) {
                                deleteStmt.reset()
                                deleteStmt.bindText(1, track.code)
                                deleteStmt.bindLong(2, ayahId.toLong())
                                deleteStmt.step()
                                decrementsByDate[recordedDate] = (decrementsByDate[recordedDate] ?: 0) - 1
                            }
                        }
                    } finally {
                        deleteStmt.close()
                    }
                    for ((affectedDate, delta) in decrementsByDate) {
                        if (delta != 0) {
                            adjustDailyLog(conn, affectedDate, track, delta, timestampMs)
                        }
                    }

                    val existingLast = queryLastRead(conn)
                    if (existingLast != null &&
                        existingLast.track == track &&
                        existingLast.surahNumber == surahNo &&
                        existingLast.ayahNumber in deletedSet
                    ) {
                        val fallback = queryLatestCompletedFromProgress(conn)
                        if (fallback != null) {
                            saveLastRead(conn, fallback)
                        } else {
                            clearLastRead(conn)
                        }
                    }
                }

                UserDatabase.executeSql(conn, "COMMIT")
                committed = true
            } finally {
                if (!committed) {
                    runCatching { UserDatabase.executeSql(conn, "ROLLBACK") }
                }
            }
        }

        private fun saveLastRead(conn: SQLiteConnection, position: LastReadPosition) {
            upsertPref(conn, KEY_LAST_READ_SURAH, position.surahNumber.toString())
            upsertPref(conn, KEY_LAST_READ_AYAH, position.ayahNumber.toString())
            upsertPref(conn, KEY_LAST_READ_TRACK, position.track.code)
            upsertPref(conn, KEY_LAST_READ_AT_MS, position.updatedAtEpochMs.toString())
        }

        private fun clearLastRead(conn: SQLiteConnection) {
            val stmt = conn.prepare(
                "DELETE FROM app_preferences WHERE key IN (?, ?, ?, ?)"
            )
            try {
                stmt.bindText(1, KEY_LAST_READ_SURAH)
                stmt.bindText(2, KEY_LAST_READ_AYAH)
                stmt.bindText(3, KEY_LAST_READ_TRACK)
                stmt.bindText(4, KEY_LAST_READ_AT_MS)
                stmt.step()
            } finally {
                stmt.close()
            }
        }

        private fun queryLastRead(conn: SQLiteConnection): LastReadPosition? {
            val stmt = conn.prepare(
                "SELECT key, value FROM app_preferences WHERE key IN (?, ?, ?, ?)"
            )
            val map = mutableMapOf<String, String>()
            try {
                stmt.bindText(1, KEY_LAST_READ_SURAH)
                stmt.bindText(2, KEY_LAST_READ_AYAH)
                stmt.bindText(3, KEY_LAST_READ_TRACK)
                stmt.bindText(4, KEY_LAST_READ_AT_MS)
                while (stmt.step()) {
                    map[stmt.getText(0)] = stmt.getText(1)
                }
            } finally {
                stmt.close()
            }

            val surah = map[KEY_LAST_READ_SURAH]?.toIntOrNull()?.takeIf { it in 1..114 }
            val ayah = map[KEY_LAST_READ_AYAH]?.toIntOrNull()?.takeIf { it >= 1 }
            val track = map[KEY_LAST_READ_TRACK]?.let { ReadingTrack.fromCode(it) }
            val atMs = map[KEY_LAST_READ_AT_MS]?.toLongOrNull() ?: 0L
            if (surah != null && ayah != null && track != null) {
                return LastReadPosition(
                    surahNumber = surah,
                    ayahNumber = ayah,
                    track = track,
                    updatedAtEpochMs = atMs,
                )
            }
            return queryLatestCompletedFromProgress(conn)
        }

        private fun queryLatestCompletedFromProgress(conn: SQLiteConnection): LastReadPosition? {
            val stmt = conn.prepare(
                """
                SELECT surah_no, ayah_no, track, completed_at_epoch_ms
                FROM ayah_reading_progress
                ORDER BY completed_at_epoch_ms DESC, ayah_id DESC
                LIMIT 1
                """.trimIndent()
            )
            try {
                if (stmt.step()) {
                    val surah = stmt.getLong(0).toInt()
                    val ayah = stmt.getLong(1).toInt()
                    val track = ReadingTrack.fromCode(stmt.getText(2)) ?: ReadingTrack.ARABIC
                    val atMs = stmt.getLong(3)
                    return LastReadPosition(
                        surahNumber = surah,
                        ayahNumber = ayah,
                        track = track,
                        updatedAtEpochMs = atMs,
                    )
                }
            } finally {
                stmt.close()
            }
            return null
        }

        private fun upsertPref(conn: SQLiteConnection, key: String, value: String) {
            val stmt = conn.prepare(
                """
                INSERT INTO app_preferences (key, value)
                VALUES (?, ?)
                ON CONFLICT(key) DO UPDATE SET value = excluded.value
                """.trimIndent()
            )
            try {
                stmt.bindText(1, key)
                stmt.bindText(2, value)
                stmt.step()
            } finally {
                stmt.close()
            }
        }

        private fun findAyahCompletedDate(
            conn: SQLiteConnection,
            track: ReadingTrack,
            ayahId: Int,
        ): String? {
            val stmt = conn.prepare(
                "SELECT completed_date FROM ayah_reading_progress WHERE track = ? AND ayah_id = ? LIMIT 1"
            )
            try {
                stmt.bindText(1, track.code)
                stmt.bindLong(2, ayahId.toLong())
                return if (stmt.step()) stmt.getText(0) else null
            } finally {
                stmt.close()
            }
        }

        private fun adjustDailyLog(
            conn: SQLiteConnection,
            dateIso: String,
            track: ReadingTrack,
            delta: Int,
            timestampMs: Long,
        ) {
            val currentStmt = conn.prepare(
                "SELECT ayahs_read FROM daily_reading_logs WHERE log_date = ? AND track = ?"
            )
            val current = try {
                currentStmt.bindText(1, dateIso)
                currentStmt.bindText(2, track.code)
                if (currentStmt.step()) currentStmt.getLong(0).toInt() else 0
            } finally {
                currentStmt.close()
            }
            val updated = (current + delta).coerceAtLeast(0)
            val upsertStmt = conn.prepare(
                """
                INSERT INTO daily_reading_logs (log_date, track, ayahs_read, updated_at_epoch_ms)
                VALUES (?, ?, ?, ?)
                ON CONFLICT(log_date, track) DO UPDATE SET
                    ayahs_read = excluded.ayahs_read,
                    updated_at_epoch_ms = excluded.updated_at_epoch_ms
                """.trimIndent()
            )
            try {
                upsertStmt.bindText(1, dateIso)
                upsertStmt.bindText(2, track.code)
                upsertStmt.bindLong(3, updated.toLong())
                upsertStmt.bindLong(4, timestampMs)
                upsertStmt.step()
            } finally {
                upsertStmt.close()
            }
        }

        private fun queryLogCounts(
            conn: SQLiteConnection,
            sql: String,
            param: String? = null,
        ): TrackReportCounts {
            val stmt = conn.prepare(sql)
            var ar = 0
            var bn = 0
            var en = 0
            var tf = 0
            try {
                if (param != null) {
                    stmt.bindText(1, param)
                }
                while (stmt.step()) {
                    val track = ReadingTrack.fromCode(stmt.getText(0)) ?: continue
                    val count = stmt.getLong(1).toInt()
                    when (track) {
                        ReadingTrack.ARABIC -> ar = count
                        ReadingTrack.BANGLA -> bn = count
                        ReadingTrack.ENGLISH -> en = count
                        ReadingTrack.TAFSIR -> tf = count
                    }
                }
            } finally {
                stmt.close()
            }
            return TrackReportCounts(
                arabicCount = ar,
                banglaCount = bn,
                englishCount = en,
                tafsirCount = tf,
            )
        }

        private fun queryFirstRecordedDate(conn: SQLiteConnection): String? {
            var first: String? = null
            val stmt = conn.prepare("SELECT MIN(log_date) FROM daily_reading_logs WHERE ayahs_read > 0")
            try {
                if (stmt.step() && !stmt.isNull(0)) {
                    first = stmt.getText(0)
                }
            } finally {
                stmt.close()
            }
            if (first.isNullOrBlank()) {
                val altStmt = conn.prepare("SELECT MIN(completed_date) FROM ayah_reading_progress")
                try {
                    if (altStmt.step() && !altStmt.isNull(0)) {
                        first = altStmt.getText(0)
                    }
                } finally {
                    altStmt.close()
                }
            }
            return first?.takeIf { it.isNotBlank() }
        }

        private fun queryActiveLogDatesDesc(conn: SQLiteConnection): List<String> {
            val dates = mutableListOf<String>()
            val stmt = conn.prepare("SELECT DISTINCT log_date FROM daily_reading_logs WHERE ayahs_read > 0 ORDER BY log_date DESC")
            try {
                while (stmt.step()) {
                    val d = stmt.getText(0)
                    if (d.isNotBlank()) dates.add(d)
                }
            } finally {
                stmt.close()
            }
            return dates
        }

        private fun queryDailyGoal(conn: SQLiteConnection): Int {
            val stmt = conn.prepare("SELECT value FROM app_preferences WHERE key = ? LIMIT 1")
            try {
                stmt.bindText(1, KEY_DAILY_GOAL_AYAHS)
                if (stmt.step()) {
                    return stmt.getText(0).toIntOrNull()?.takeIf { it > 0 }
                        ?: ReadingReportSummary.DEFAULT_DAILY_GOAL_AYAHS
                }
            } finally {
                stmt.close()
            }
            return ReadingReportSummary.DEFAULT_DAILY_GOAL_AYAHS
        }
    }
}
