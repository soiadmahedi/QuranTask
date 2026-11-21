package com.soiadmahedi.qurantask.data.repository

import androidx.sqlite.SQLiteConnection
import com.soiadmahedi.qurantask.core.database.QuranCoreDatabase
import com.soiadmahedi.qurantask.domain.model.MushafPageSummary
import com.soiadmahedi.qurantask.domain.model.NavigationSurahRange
import com.soiadmahedi.qurantask.domain.model.NavigationUnitType
import com.soiadmahedi.qurantask.domain.model.QuranNavigationUnit
import com.soiadmahedi.qurantask.domain.model.RevelationType
import com.soiadmahedi.qurantask.domain.model.SurahSummary

/**
 * Provides offline access to Surah metadata and localized names from `quran_core.db`.
 */
class SurahRepository {
    /**
     * Loads all 114 Surahs ordered by Surah number with Arabic, English, and Bangla labels.
     */
    suspend fun getAllSurahs(): List<SurahSummary> = QuranCoreDatabase.withConnection { connection ->
        val sql = """
            SELECT
                s.surah_no,
                s.ayah_count,
                s.revelation_order,
                s.rukus_count,
                s.revelation_type,
                COALESCE(MAX(CASE WHEN l.lang_code = 'ar' THEN l.name END), '') AS name_ar,
                COALESCE(MAX(CASE WHEN l.lang_code = 'en' THEN l.name END), '') AS name_en,
                COALESCE(MAX(CASE WHEN l.lang_code = 'en' THEN l.meaning END), '') AS meaning_en,
                COALESCE(MAX(CASE WHEN l.lang_code = 'bn' THEN l.name END), '') AS name_bn,
                COALESCE(MAX(CASE WHEN l.lang_code = 'bn' THEN l.meaning END), '') AS meaning_bn
            FROM surahs s
            LEFT JOIN surah_localizations l
                ON l.surah_no = s.surah_no
                AND l.lang_code IN ('ar', 'en', 'bn')
            GROUP BY s.surah_no
            ORDER BY s.surah_no ASC
        """.trimIndent()

        val statement = connection.prepare(sql)
        try {
            buildList {
                while (statement.step()) {
                    add(
                        SurahSummary(
                            surahNumber = statement.getLong(0).toInt(),
                            ayahCount = statement.getLong(1).toInt(),
                            revelationOrder = statement.getLong(2).toInt(),
                            rukusCount = statement.getLong(3).toInt(),
                            revelationType = RevelationType.fromDbValue(statement.getText(4)),
                            nameArabic = statement.getText(5),
                            nameEnglish = statement.getText(6),
                            meaningEnglish = statement.getText(7),
                            nameBangla = statement.getText(8),
                            meaningBangla = statement.getText(9),
                        )
                    )
                }
            }
        } finally {
            statement.close()
        }
    }

    /**
     * Loads all Juz (`1..30`) or Hizb (`1..60`) divisions with their Surah/Ayah ranges from `quran_core.db`.
     */
    suspend fun getNavigationUnits(type: NavigationUnitType): List<QuranNavigationUnit> =
        QuranCoreDatabase.withConnection { connection ->
            readNavigationUnits(connection, type)
        }

    suspend fun getPageSummaries(mushafId: Int = 1): List<MushafPageSummary> =
        QuranCoreDatabase.withConnection { connection ->
            readAllPageSummaries(connection, mushafId)
        }

    suspend fun getNavigationRangesForUnit(type: String, unitNo: Int): List<NavigationSurahRange> =
        QuranCoreDatabase.withConnection { connection ->
            readNavigationRangesForUnit(connection, type, unitNo)
        }

    suspend fun getMushafPageRanges(mushafId: Int = 1, pageNumber: Int): List<NavigationSurahRange> =
        QuranCoreDatabase.withConnection { connection ->
            readMushafPageRanges(connection, mushafId, pageNumber)
        }

    suspend fun resolvePageForAyah(ayahId: Int, mushafId: Int = 1): Int =
        QuranCoreDatabase.withConnection { connection ->
            readPageForAyah(connection, ayahId, mushafId)
        }

    companion object {
        fun readNavigationUnits(
            coreConn: SQLiteConnection,
            type: NavigationUnitType,
        ): List<QuranNavigationUnit> {
            val stmt = coreConn.prepare(
                """
                SELECT unit_no, surah_no, start_ayah, end_ayah
                FROM navigation_ranges
                WHERE type = ?
                ORDER BY unit_no ASC, surah_no ASC
                """.trimIndent()
            )
            val grouped = linkedMapOf<Int, MutableList<NavigationSurahRange>>()
            try {
                stmt.bindText(1, type.dbType)
                while (stmt.step()) {
                    val unitNo = stmt.getLong(0).toInt()
                    val surahNo = stmt.getLong(1).toInt()
                    val startAyah = stmt.getLong(2).toInt()
                    val endAyah = stmt.getLong(3).toInt()
                    grouped.getOrPut(unitNo) { mutableListOf() }.add(
                        NavigationSurahRange(
                            surahNumber = surahNo,
                            startAyah = startAyah,
                            endAyah = endAyah,
                        )
                    )
                }
            } finally {
                stmt.close()
            }
            return grouped.entries.map { (unitNo, ranges) ->
                QuranNavigationUnit(
                    type = type,
                    unitNumber = unitNo,
                    ranges = ranges,
                )
            }
        }

        fun readNavigationRangesForUnit(
            coreConn: SQLiteConnection,
            type: String,
            unitNo: Int,
        ): List<NavigationSurahRange> {
            val stmt = coreConn.prepare(
                """
                SELECT surah_no, start_ayah, end_ayah
                FROM navigation_ranges
                WHERE type = ? AND unit_no = ?
                ORDER BY surah_no ASC
                """.trimIndent()
            )
            return try {
                stmt.bindText(1, type)
                stmt.bindLong(2, unitNo.toLong())
                buildList {
                    while (stmt.step()) {
                        add(
                            NavigationSurahRange(
                                surahNumber = stmt.getLong(0).toInt(),
                                startAyah = stmt.getLong(1).toInt(),
                                endAyah = stmt.getLong(2).toInt(),
                            )
                        )
                    }
                }
            } finally {
                stmt.close()
            }
        }

        fun readPageForAyah(
            coreConn: SQLiteConnection,
            ayahId: Int,
            mushafId: Int = 1,
        ): Int {
            val exactStmt = coreConn.prepare(
                """
                SELECT page_number
                FROM mushaf_map
                WHERE mushaf_id = ? AND line_type = 'ayah'
                  AND start_ayah_id <= ? AND end_ayah_id >= ?
                ORDER BY page_number ASC
                LIMIT 1
                """.trimIndent()
            )
            try {
                exactStmt.bindLong(1, mushafId.toLong())
                exactStmt.bindLong(2, ayahId.toLong())
                exactStmt.bindLong(3, ayahId.toLong())
                if (exactStmt.step()) {
                    return exactStmt.getLong(0).toInt().coerceIn(1, 604)
                }
            } finally {
                exactStmt.close()
            }

            val fallbackStmt = coreConn.prepare(
                """
                SELECT page_number
                FROM mushaf_map
                WHERE mushaf_id = ? AND line_type = 'ayah'
                  AND start_ayah_id <= ?
                ORDER BY start_ayah_id DESC
                LIMIT 1
                """.trimIndent()
            )
            return try {
                fallbackStmt.bindLong(1, mushafId.toLong())
                fallbackStmt.bindLong(2, ayahId.toLong())
                if (fallbackStmt.step()) {
                    fallbackStmt.getLong(0).toInt().coerceIn(1, 604)
                } else {
                    1
                }
            } finally {
                fallbackStmt.close()
            }
        }

        fun readMushafPageRanges(
            coreConn: SQLiteConnection,
            mushafId: Int,
            pageNumber: Int,
        ): List<NavigationSurahRange> {
            val stmt = coreConn.prepare(
                """
                SELECT start_ayah_id, end_ayah_id
                FROM mushaf_map
                WHERE mushaf_id = ? AND page_number = ? AND line_type = 'ayah'
                ORDER BY line_number ASC
                """.trimIndent()
            )
            val bySurah = linkedMapOf<Int, IntArray>()
            try {
                stmt.bindLong(1, mushafId.toLong())
                stmt.bindLong(2, pageNumber.toLong())
                while (stmt.step()) {
                    if (stmt.isNull(0) || stmt.isNull(1)) continue
                    val startId = stmt.getLong(0).toInt()
                    val endId = stmt.getLong(1).toInt()
                    val sSurah = startId / 1000
                    val sAyah = startId % 1000
                    val eSurah = endId / 1000
                    val eAyah = endId % 1000
                    if (sSurah == eSurah) {
                        val current = bySurah.getOrPut(sSurah) { intArrayOf(sAyah, eAyah) }
                        current[0] = minOf(current[0], sAyah)
                        current[1] = maxOf(current[1], eAyah)
                    }
                }
            } finally {
                stmt.close()
            }
            return bySurah.map { (surah, range) ->
                NavigationSurahRange(
                    surahNumber = surah,
                    startAyah = range[0],
                    endAyah = range[1],
                )
            }
        }

        fun readAllPageSummaries(
            coreConn: SQLiteConnection,
            mushafId: Int = 1,
        ): List<MushafPageSummary> {
            val stmt = coreConn.prepare(
                """
                SELECT m.page_number, a.juz_no, m.start_ayah_id, m.end_ayah_id
                FROM mushaf_map m
                LEFT JOIN ayahs a ON a.ayah_id = m.start_ayah_id
                WHERE m.mushaf_id = ? AND m.line_type = 'ayah'
                ORDER BY m.page_number ASC, m.line_number ASC
                """.trimIndent()
            )
            val pageJuz = mutableMapOf<Int, Int>()
            val pageRanges = linkedMapOf<Int, LinkedHashMap<Int, IntArray>>()
            try {
                stmt.bindLong(1, mushafId.toLong())
                while (stmt.step()) {
                    val pageNo = stmt.getLong(0).toInt()
                    if (!stmt.isNull(1) && pageNo !in pageJuz) {
                        pageJuz[pageNo] = stmt.getLong(1).toInt()
                    }
                    if (stmt.isNull(2) || stmt.isNull(3)) continue
                    val startId = stmt.getLong(2).toInt()
                    val endId = stmt.getLong(3).toInt()
                    val sSurah = startId / 1000
                    val sAyah = startId % 1000
                    val eSurah = endId / 1000
                    val eAyah = endId % 1000
                    if (sSurah == eSurah) {
                        val bySurah = pageRanges.getOrPut(pageNo) { linkedMapOf() }
                        val current = bySurah.getOrPut(sSurah) { intArrayOf(sAyah, eAyah) }
                        current[0] = minOf(current[0], sAyah)
                        current[1] = maxOf(current[1], eAyah)
                    }
                }
            } finally {
                stmt.close()
            }
            return pageRanges.map { (pageNo, bySurah) ->
                val ranges = bySurah.map { (surah, r) ->
                    NavigationSurahRange(surah, r[0], r[1])
                }
                MushafPageSummary(
                    pageNumber = pageNo,
                    juzNumber = pageJuz[pageNo] ?: 1,
                    ranges = ranges,
                )
            }
        }

        /**
         * Filters [surahs] by Surah number or Arabic, English, or Bangla name/meaning.
         * When searching numerically, an exact Surah number match is placed first.
         */
        fun filterSurahs(surahs: List<SurahSummary>, query: String): List<SurahSummary> {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) return surahs

            val numericQuery = trimmed.toIntOrNull()
            val matches = surahs.filter { surah ->
                (numericQuery != null && surah.surahNumber == numericQuery) ||
                    surah.surahNumber.toString().contains(trimmed) ||
                    surah.nameEnglish.contains(trimmed, ignoreCase = true) ||
                    surah.meaningEnglish.contains(trimmed, ignoreCase = true) ||
                    surah.nameBangla.contains(trimmed, ignoreCase = true) ||
                    surah.meaningBangla.contains(trimmed, ignoreCase = true) ||
                    surah.nameArabic.contains(trimmed)
            }
            return if (numericQuery != null) {
                matches.sortedByDescending { it.surahNumber == numericQuery }
            } else {
                matches
            }
        }

        /**
         * Lightweight sample data used strictly for Compose UI `@Preview`.
         */
        fun previewSurahs(): List<SurahSummary> = listOf(
            SurahSummary(1, 7, 5, 1, RevelationType.MECCAN, "الفاتحة", "Al-Fatihah", "The Opening", "আল ফাতিহা", "সূচনা"),
            SurahSummary(2, 286, 87, 40, RevelationType.MEDINAN, "البقرة", "Al-Baqarah", "The Cow", "আল বাক্বারাহ", "বকনা-বাছুর"),
            SurahSummary(3, 200, 89, 20, RevelationType.MEDINAN, "آل عمران", "Aal-i-Imraan", "The Family of Imraan", "আল ইমরান", "ইমরানের পরিবার"),
            SurahSummary(112, 4, 22, 1, RevelationType.MECCAN, "الإخلاص", "Al-Ikhlas", "Sincerity", "আল ইখলাস", "একত্ব"),
        )
    }
}

