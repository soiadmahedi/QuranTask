package com.soiadmahedi.qurantask

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.soiadmahedi.qurantask.core.database.UserDatabase
import com.soiadmahedi.qurantask.data.repository.AppPreferencesRepository
import com.soiadmahedi.qurantask.data.repository.QuranSearchRepository
import com.soiadmahedi.qurantask.data.repository.ReadingProgressRepository
import com.soiadmahedi.qurantask.data.repository.SurahReaderRepository
import com.soiadmahedi.qurantask.data.repository.SurahRepository
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.domain.model.NavigationUnitType
import com.soiadmahedi.qurantask.domain.model.QuranArabicFont
import com.soiadmahedi.qurantask.domain.model.QuranArabicScript
import com.soiadmahedi.qurantask.domain.model.QuranEditionIds
import com.soiadmahedi.qurantask.domain.model.QuranSearchScope
import com.soiadmahedi.qurantask.domain.model.QuranSettings
import com.soiadmahedi.qurantask.domain.model.ReadingTrack
import com.soiadmahedi.qurantask.domain.model.WordByWordLanguage
import com.soiadmahedi.qurantask.ui.reader.TajweedAndFootnoteParser
import androidx.compose.ui.graphics.Color
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SharedLogicDesktopTest {

    @Test
    fun bundledSqliteReadsAll114SurahsWithLocalizations() {
        val dbFile = File("src/commonMain/composeResources/files/db/quran_core.db")
        assertTrue(dbFile.isFile, "Expected core DB at ${dbFile.absolutePath}")
        val tempDb = File.createTempFile("quran_core_test_", ".db")
        dbFile.copyTo(tempDb, overwrite = true)

        val connection = BundledSQLiteDriver().open(tempDb.absolutePath)
        try {
            val statement = connection.prepare(
                """
                SELECT
                    s.surah_no,
                    s.ayah_count,
                    s.revelation_type,
                    COALESCE(MAX(CASE WHEN l.lang_code = 'ar' THEN l.name END), ''),
                    COALESCE(MAX(CASE WHEN l.lang_code = 'en' THEN l.name END), ''),
                    COALESCE(MAX(CASE WHEN l.lang_code = 'bn' THEN l.name END), '')
                FROM surahs s
                LEFT JOIN surah_localizations l
                    ON l.surah_no = s.surah_no AND l.lang_code IN ('ar', 'en', 'bn')
                GROUP BY s.surah_no
                ORDER BY s.surah_no ASC
                """.trimIndent()
            )
            var count = 0
            try {
                while (statement.step()) {
                    count++
                    val surahNo = statement.getLong(0).toInt()
                    val ayahCount = statement.getLong(1).toInt()
                    val revType = statement.getText(2)
                    val ar = statement.getText(3)
                    val en = statement.getText(4)
                    val bn = statement.getText(5)
                    assertEquals(count, surahNo)
                    assertTrue(ayahCount > 0)
                    assertTrue(revType == "meccan" || revType == "medinan")
                    assertTrue(ar.isNotBlank(), "Arabic name blank for surah $surahNo")
                    assertTrue(en.isNotBlank(), "English name blank for surah $surahNo")
                    assertTrue(bn.isNotBlank(), "Bangla name blank for surah $surahNo")
                }
            } finally {
                statement.close()
            }
            assertEquals(114, count)
        } finally {
            connection.close()
            tempDb.delete()
        }
    }

    @Test
    fun preferencesUpsertAndReadRoundTripWorks() {
        val tempDb = File.createTempFile("user_prefs_test_", ".db")
        val connection = BundledSQLiteDriver().open(tempDb.absolutePath)
        try {
            val createStmt = connection.prepare(
                "CREATE TABLE IF NOT EXISTS app_preferences (key TEXT NOT NULL PRIMARY KEY, value TEXT NOT NULL)"
            )
            try {
                createStmt.step()
            } finally {
                createStmt.close()
            }

            fun upsert(key: String, value: String) {
                val stmt = connection.prepare(
                    "INSERT INTO app_preferences (key, value) VALUES (?, ?) ON CONFLICT(key) DO UPDATE SET value = excluded.value"
                )
                try {
                    stmt.bindText(1, key)
                    stmt.bindText(2, value)
                    stmt.step()
                } finally {
                    stmt.close()
                }
            }

            upsert("app_language", "bn")
            upsert("theme_mode", "dark")
            upsert("app_language", "ar")

            val readStmt = connection.prepare("SELECT key, value FROM app_preferences")
            val result = mutableMapOf<String, String>()
            try {
                while (readStmt.step()) {
                    result[readStmt.getText(0)] = readStmt.getText(1)
                }
            } finally {
                readStmt.close()
            }
            assertEquals("ar", result["app_language"])
            assertEquals("dark", result["theme_mode"])
        } finally {
            connection.close()
            tempDb.delete()
        }
    }

    @Test
    fun readingProgressWriteAndSnapshotTracksDailyMonthlyAndPerSurah() {
        val tempDb = File.createTempFile("user_progress_test_", ".db")
        val connection = BundledSQLiteDriver().open(tempDb.absolutePath)
        try {
            UserDatabase.ensureSchema(connection)

            // Day 10 in Nov 2026: read 10 Arabic ayahs of Surah 2
            ReadingProgressRepository.writeAyahsCompleted(
                conn = connection,
                track = ReadingTrack.ARABIC,
                surahNo = 2,
                ayahNumbers = (1..10).toList(),
                completed = true,
                dateIso = "2026-11-10",
                timestampMs = 1_000L,
            )

            // Day 11 in Nov 2026: read 12 Bangla ayahs of Surah 2
            ReadingProgressRepository.writeAyahsCompleted(
                conn = connection,
                track = ReadingTrack.BANGLA,
                surahNo = 2,
                ayahNumbers = (1..12).toList(),
                completed = true,
                dateIso = "2026-11-11",
                timestampMs = 2_000L,
            )

            // Re-tick already completed Arabic ayahs 1..5 -> idempotent, must not double count
            ReadingProgressRepository.writeAyahsCompleted(
                conn = connection,
                track = ReadingTrack.ARABIC,
                surahNo = 2,
                ayahNumbers = (1..5).toList(),
                completed = true,
                dateIso = "2026-11-11",
                timestampMs = 2_500L,
            )

            // Untick 2 Bangla ayahs -> day 11 Bangla count drops from 12 to 10
            ReadingProgressRepository.writeAyahsCompleted(
                conn = connection,
                track = ReadingTrack.BANGLA,
                surahNo = 2,
                ayahNumbers = listOf(11, 12),
                completed = false,
                dateIso = "2026-11-11",
                timestampMs = 3_000L,
            )

            // Previous month: 3 English ayahs of Surah 1
            ReadingProgressRepository.writeAyahsCompleted(
                conn = connection,
                track = ReadingTrack.ENGLISH,
                surahNo = 1,
                ayahNumbers = listOf(1, 2, 3),
                completed = true,
                dateIso = "2026-10-25",
                timestampMs = 500L,
            )

            val snapshot = ReadingProgressRepository.readProgressSnapshot(
                conn = connection,
                surahTotals = mapOf(1 to 7, 2 to 286),
                todayIso = "2026-11-11",
            )

            val fatihah = snapshot.perSurah.getValue(1)
            assertEquals(7, fatihah.totalAyahs)
            assertEquals(0, fatihah.arabicRead)
            assertEquals(0, fatihah.banglaRead)
            assertEquals(3, fatihah.englishRead)

            val baqarah = snapshot.perSurah.getValue(2)
            assertEquals(286, baqarah.totalAyahs)
            assertEquals(10, baqarah.arabicRead)
            assertEquals(10, baqarah.banglaRead)
            assertEquals(0, baqarah.englishRead)

            assertEquals(0, snapshot.report.today.arabicCount)
            assertEquals(10, snapshot.report.today.banglaCount)
            assertEquals(0, snapshot.report.today.englishCount)
            assertEquals(10, snapshot.report.today.totalCount)

            assertEquals(10, snapshot.report.thisMonth.arabicCount)
            assertEquals(10, snapshot.report.thisMonth.banglaCount)
            assertEquals(0, snapshot.report.thisMonth.englishCount)
            assertEquals(20, snapshot.report.thisMonth.totalCount)

            assertEquals(10, snapshot.report.overallCompleted.arabicCount)
            assertEquals(10, snapshot.report.overallCompleted.banglaCount)
            assertEquals(3, snapshot.report.overallCompleted.englishCount)
            assertEquals(23, snapshot.report.overallCompleted.totalCount)
            assertEquals(15, snapshot.report.dailyGoalAyahs)
            assertEquals(10f / 15f, snapshot.report.dailyGoalFraction)
        } finally {
            connection.close()
            tempDb.delete()
        }
    }

    @Test
    fun quranSettingsRoundTripPersistsAcrossDatabaseReopen() {
        val tempDb = File.createTempFile("quran_settings_test_", ".db")
        val custom = QuranSettings(
            arabicScript = QuranArabicScript.UTHMANI,
            arabicFont = QuranArabicFont.UTHMANIC_HAFS,
            showTajweedColors = true,
            wordByWordLanguage = WordByWordLanguage.INDONESIAN,
            arabicFontSizeSp = 33f,
            translationFontSizeSp = 17f,
            showArabic = true,
            showBanglaTranslation = true,
            showEnglishTranslation = false,
            showTafsir = false,
            showTransliteration = true,
            enabledEnglishEditions = setOf(QuranEditionIds.ENGLISH_THE_CLEAR_QURAN),
            dailyGoalAyahs = 25,
        )

        val conn1 = BundledSQLiteDriver().open(tempDb.absolutePath)
        try {
            UserDatabase.ensureSchema(conn1)
            val initialDefaults = AppPreferencesRepository.readQuranSettings(conn1)
            assertEquals(QuranArabicScript.INDOPAK, initialDefaults.arabicScript)
            assertEquals(QuranArabicFont.SCHEHERAZADE_NEW, initialDefaults.arabicFont)
            assertFalse(initialDefaults.showTajweedColors)
            assertEquals(WordByWordLanguage.ENGLISH, initialDefaults.wordByWordLanguage)
            assertTrue(initialDefaults.showTafsir)

            AppPreferencesRepository.writeQuranSettings(conn1, custom)
        } finally {
            conn1.close()
        }

        val conn2 = BundledSQLiteDriver().open(tempDb.absolutePath)
        try {
            val loaded = AppPreferencesRepository.readQuranSettings(conn2)
            assertEquals(custom, loaded)

            val banglaWbw = custom.copy(
                arabicScript = QuranArabicScript.INDOPAK,
                arabicFont = QuranArabicFont.SCHEHERAZADE_NEW,
                wordByWordLanguage = WordByWordLanguage.BANGLA,
            )
            AppPreferencesRepository.writeQuranSettings(conn2, banglaWbw)
            assertEquals(banglaWbw, AppPreferencesRepository.readQuranSettings(conn2))

            val offWbw = banglaWbw.copy(wordByWordLanguage = WordByWordLanguage.OFF)
            AppPreferencesRepository.writeQuranSettings(conn2, offWbw)
            assertEquals(offWbw, AppPreferencesRepository.readQuranSettings(conn2))
        } finally {
            conn2.close()
            tempDb.delete()
        }
    }

    @Test
    fun untickingPreviousDayAyahDecrementsOriginalDateLogNotToday() {
        val tempDb = File.createTempFile("user_untick_date_test_", ".db")
        val connection = BundledSQLiteDriver().open(tempDb.absolutePath)
        try {
            UserDatabase.ensureSchema(connection)

            // Tick 3 Arabic ayahs on 2026-11-10
            ReadingProgressRepository.writeAyahsCompleted(
                conn = connection,
                track = ReadingTrack.ARABIC,
                surahNo = 1,
                ayahNumbers = listOf(1, 2, 3),
                completed = true,
                dateIso = "2026-11-10",
                timestampMs = 1_000L,
            )
            // Tick 2 more Arabic ayahs and 2 Bangla ayahs on 2026-11-11
            ReadingProgressRepository.writeAyahsCompleted(
                conn = connection,
                track = ReadingTrack.ARABIC,
                surahNo = 1,
                ayahNumbers = listOf(4, 5),
                completed = true,
                dateIso = "2026-11-11",
                timestampMs = 2_000L,
            )
            ReadingProgressRepository.writeAyahsCompleted(
                conn = connection,
                track = ReadingTrack.BANGLA,
                surahNo = 1,
                ayahNumbers = listOf(1, 2),
                completed = true,
                dateIso = "2026-11-11",
                timestampMs = 2_500L,
            )

            // Untick Ayah 2 (completed on 2026-11-10) while app's current date is 2026-11-11
            ReadingProgressRepository.writeAyahsCompleted(
                conn = connection,
                track = ReadingTrack.ARABIC,
                surahNo = 1,
                ayahNumbers = listOf(2),
                completed = false,
                dateIso = "2026-11-11",
                timestampMs = 3_000L,
            )

            val snapshot = ReadingProgressRepository.readProgressSnapshot(
                conn = connection,
                surahTotals = mapOf(1 to 7),
                todayIso = "2026-11-11",
            )
            // Today (Nov 11) must stay 2 Arabic ayahs; monthly total drops from 5 -> 4
            assertEquals(2, snapshot.report.today.arabicCount)
            assertEquals(4, snapshot.report.thisMonth.arabicCount)
            assertEquals(2, snapshot.report.today.banglaCount)

            val completedByAyah = ReadingProgressRepository.readSurahCompletedTracks(connection, 1)
            assertEquals(setOf(ReadingTrack.ARABIC, ReadingTrack.BANGLA), completedByAyah[1])
            assertEquals(setOf(ReadingTrack.BANGLA), completedByAyah[2])
            assertEquals(setOf(ReadingTrack.ARABIC), completedByAyah[5])
        } finally {
            connection.close()
            tempDb.delete()
        }
    }

    @Test
    fun surahReaderRepositoryJoinsCoreExtrasAndProgressForRealSurahs() {
        val coreFile = File("src/commonMain/composeResources/files/db/quran_core.db")
        val extrasFile = File("src/commonMain/composeResources/files/db/quran_extras.db")
        assertTrue(coreFile.isFile, "Expected core DB at ${coreFile.absolutePath}")
        assertTrue(extrasFile.isFile, "Expected extras DB at ${extrasFile.absolutePath}")

        val tempCore = File.createTempFile("reader_core_", ".db")
        val tempExtras = File.createTempFile("reader_extras_", ".db")
        val tempUser = File.createTempFile("reader_user_", ".db")
        coreFile.copyTo(tempCore, overwrite = true)
        extrasFile.copyTo(tempExtras, overwrite = true)

        val coreConn = BundledSQLiteDriver().open(tempCore.absolutePath)
        val extrasConn = BundledSQLiteDriver().open(tempExtras.absolutePath)
        val userConn = BundledSQLiteDriver().open(tempUser.absolutePath)
        try {
            UserDatabase.ensureSchema(userConn)
            ReadingProgressRepository.writeAyahsCompleted(
                conn = userConn,
                track = ReadingTrack.ARABIC,
                surahNo = 2,
                ayahNumbers = listOf(255),
                completed = true,
                dateIso = "2026-11-11",
                timestampMs = 5_000L,
            )

            // Surah 1 (Uthmani + IndoPak word-by-word & BiDi safety)
            val surah1 = SurahReaderRepository.assembleReaderItems(
                coreAyahs = SurahReaderRepository.readCoreAyahs(coreConn, 1, QuranArabicScript.UTHMANI),
                extras = SurahReaderRepository.readExtrasForSurah(extrasConn, 1),
                completedByAyah = ReadingProgressRepository.readSurahCompletedTracks(userConn, 1),
                arabicScript = QuranArabicScript.UTHMANI,
            )
            assertEquals(7, surah1.size)
            assertTrue(surah1[0].arabicPlainText.contains("بِسۡمِ"))
            assertTrue(!surah1[1].tajweedMarkup.isNullOrBlank())
            assertTrue(surah1[1].banglaTranslation?.rawText?.isNotBlank() == true)
            assertEquals(2, surah1[1].englishTranslations.size)
            assertTrue(!surah1[1].transliterationText.isNullOrBlank())
            assertEquals(4, surah1[1].words.size)
            assertTrue(surah1[1].words[0].meaningBn.isNotBlank())
            assertTrue(surah1[1].words[0].meaningEn.isNotBlank())
            assertTrue(surah1[1].words[0].meaningIn.isNotBlank())
            assertEquals("", surah1[1].words[0].meaningFor(WordByWordLanguage.OFF))
            assertEquals(surah1[1].words[0].meaningEn, surah1[1].words[0].meaningFor(WordByWordLanguage.ENGLISH))
            assertEquals(surah1[1].words[0].meaningBn, surah1[1].words[0].meaningFor(WordByWordLanguage.BANGLA))
            assertEquals(surah1[1].words[0].meaningIn, surah1[1].words[0].meaningFor(WordByWordLanguage.INDONESIAN))

            val surah1IndoPak = SurahReaderRepository.assembleReaderItems(
                coreAyahs = SurahReaderRepository.readCoreAyahs(coreConn, 1, QuranArabicScript.INDOPAK),
                extras = SurahReaderRepository.readExtrasForSurah(extrasConn, 1),
                completedByAyah = emptyMap(),
                arabicScript = QuranArabicScript.INDOPAK,
            )
            assertTrue(
                surah1IndoPak[6].words.all { word ->
                    word.arabicText.count { it == '\u202E' } == word.arabicText.count { it == '\u202C' }
                },
            )
            assertTrue(
                surah1IndoPak[6].words.any { word ->
                    '\u202E' in word.arabicText && '\u202C' in word.arabicText
                },
            )

            // Surah 2 (IndoPak) including Ayat al-Kursi (2:255)
            val surah2 = SurahReaderRepository.assembleReaderItems(
                coreAyahs = SurahReaderRepository.readCoreAyahs(coreConn, 2, QuranArabicScript.INDOPAK),
                extras = SurahReaderRepository.readExtrasForSurah(extrasConn, 2),
                completedByAyah = ReadingProgressRepository.readSurahCompletedTracks(userConn, 2),
            )
            assertEquals(286, surah2.size)
            val kursi = surah2[254]
            assertEquals(255, kursi.ayahNumber)
            assertTrue(kursi.arabicPlainText.contains("\u06DD٢٥٥"))
            assertTrue(kursi.trailingAyahSymbol.contains("\u06DD"))
            assertEquals(50, kursi.words.size)
            assertTrue(
                kursi.words.all {
                    it.arabicText.isNotBlank() &&
                        it.meaningBn.isNotBlank() &&
                        it.meaningEn.isNotBlank() &&
                        it.meaningIn.isNotBlank()
                },
            )
            assertEquals(setOf(ReadingTrack.ARABIC), kursi.completedTracks)
            assertEquals(QuranEditionIds.BANGLA_ZAKARIA_TAFSIR, surah1[0].tafsirBlock?.editionId)
            assertTrue(surah1[0].tafsirBlock?.rawText?.isNotBlank() == true)
            assertTrue(kursi.tafsirBlock?.rawText?.isNotBlank() == true)
            val sahihKursi = kursi.englishTranslations.first {
                it.editionId == QuranEditionIds.ENGLISH_SAHIH_INTERNATIONAL
            }
            assertTrue(!sahihKursi.footnotesJson.isNullOrBlank())
        } finally {
            coreConn.close()
            extrasConn.close()
            userConn.close()
            tempCore.delete()
            tempExtras.delete()
            tempUser.delete()
        }
    }

    @Test
    fun lastReadPositionPersistsAndFallsBackCleanlyOnUntick() {
        val tempDb = File.createTempFile("user_last_read_test_", ".db")
        val conn1 = BundledSQLiteDriver().open(tempDb.absolutePath)
        try {
            UserDatabase.ensureSchema(conn1)

            // Mark 1:7 Arabic at t=1000
            ReadingProgressRepository.writeAyahsCompleted(
                conn = conn1,
                track = ReadingTrack.ARABIC,
                surahNo = 1,
                ayahNumbers = listOf(7),
                completed = true,
                dateIso = "2026-11-11",
                timestampMs = 1_000L,
            )

            // Mark 2:255 Bangla at t=2000
            ReadingProgressRepository.writeAyahsCompleted(
                conn = conn1,
                track = ReadingTrack.BANGLA,
                surahNo = 2,
                ayahNumbers = listOf(255),
                completed = true,
                dateIso = "2026-11-11",
                timestampMs = 2_000L,
            )
        } finally {
            conn1.close()
        }

        // Reopen database to simulate app restart
        val conn2 = BundledSQLiteDriver().open(tempDb.absolutePath)
        try {
            val snap1 = ReadingProgressRepository.readProgressSnapshot(
                conn = conn2,
                surahTotals = mapOf(1 to 7, 2 to 286),
                todayIso = "2026-11-11",
            )
            assertEquals(2, snap1.lastRead?.surahNumber)
            assertEquals(255, snap1.lastRead?.ayahNumber)
            assertEquals(ReadingTrack.BANGLA, snap1.lastRead?.track)

            // Untick 2:255 -> falls back to 1:7 Arabic
            ReadingProgressRepository.writeAyahsCompleted(
                conn = conn2,
                track = ReadingTrack.BANGLA,
                surahNo = 2,
                ayahNumbers = listOf(255),
                completed = false,
                dateIso = "2026-11-11",
                timestampMs = 3_000L,
            )
            val snap2 = ReadingProgressRepository.readProgressSnapshot(
                conn = conn2,
                surahTotals = mapOf(1 to 7, 2 to 286),
                todayIso = "2026-11-11",
            )
            assertEquals(1, snap2.lastRead?.surahNumber)
            assertEquals(7, snap2.lastRead?.ayahNumber)
            assertEquals(ReadingTrack.ARABIC, snap2.lastRead?.track)

            // Untick 1:7 -> no read ayahs left, lastRead clears to null
            ReadingProgressRepository.writeAyahsCompleted(
                conn = conn2,
                track = ReadingTrack.ARABIC,
                surahNo = 1,
                ayahNumbers = listOf(7),
                completed = false,
                dateIso = "2026-11-11",
                timestampMs = 4_000L,
            )
            val snap3 = ReadingProgressRepository.readProgressSnapshot(
                conn = conn2,
                surahTotals = mapOf(1 to 7, 2 to 286),
                todayIso = "2026-11-11",
            )
            assertEquals(null, snap3.lastRead)

            // Mark 2:255 Tafsir track and verify daily, per-Surah, and LastRead persistence
            ReadingProgressRepository.writeAyahsCompleted(
                conn = conn2,
                track = ReadingTrack.TAFSIR,
                surahNo = 2,
                ayahNumbers = listOf(255),
                completed = true,
                dateIso = "2026-11-12",
                timestampMs = 5_000L,
            )
            val snap4 = ReadingProgressRepository.readProgressSnapshot(
                conn = conn2,
                surahTotals = mapOf(1 to 7, 2 to 286),
                todayIso = "2026-11-12",
            )
            assertEquals(1, snap4.perSurah[2]?.tafsirRead)
            assertEquals(1, snap4.report.today.tafsirCount)
            assertEquals(ReadingTrack.TAFSIR, snap4.lastRead?.track)
            assertEquals(255, snap4.lastRead?.ayahNumber)
        } finally {
            conn2.close()
            tempDb.delete()
        }
    }

    @Test
    fun navigationRangesLoadAll30JuzAnd60Hizb() {
        val coreFile = File("src/commonMain/composeResources/files/db/quran_core.db")
        val tempCore = File.createTempFile("nav_core_", ".db")
        coreFile.copyTo(tempCore, overwrite = true)
        val conn = BundledSQLiteDriver().open(tempCore.absolutePath)
        try {
            val juzUnits = SurahRepository.readNavigationUnits(conn, NavigationUnitType.JUZ)
            val hizbUnits = SurahRepository.readNavigationUnits(conn, NavigationUnitType.HIZB)
            assertEquals(30, juzUnits.size)
            assertEquals(60, hizbUnits.size)
            assertEquals(6236, juzUnits.sumOf { it.totalAyahs })
            assertEquals(6236, hizbUnits.sumOf { it.totalAyahs })
            assertEquals(78, juzUnits[29].primarySurahNumber)
            assertEquals(1, juzUnits[29].primaryStartAyah)
        } finally {
            conn.close()
            tempCore.delete()
        }
    }

    @Test
    fun tajweedRulesLoad15RulesWithLocalizedStringsAndMarkup() {
        val extrasFile = File("src/commonMain/composeResources/files/db/quran_extras.db")
        val tempExtras = File.createTempFile("tajweed_extras_", ".db")
        extrasFile.copyTo(tempExtras, overwrite = true)
        val conn = BundledSQLiteDriver().open(tempExtras.absolutePath)
        try {
            val rules = SurahReaderRepository.readTajweedRules(conn)
            assertEquals(15, rules.size)
            for (rule in rules) {
                assertTrue(rule.nameFor(AppLanguage.BANGLA).isNotBlank())
                assertTrue(rule.descriptionFor(AppLanguage.BANGLA).isNotBlank())
                assertTrue(rule.nameFor(AppLanguage.ENGLISH).isNotBlank())
                assertTrue(rule.descriptionFor(AppLanguage.ENGLISH).isNotBlank())
                assertTrue(rule.nameFor(AppLanguage.ARABIC).isNotBlank())
                assertTrue(rule.descriptionFor(AppLanguage.ARABIC).isNotBlank())
                assertTrue(rule.exampleAr.isNotBlank())
                assertTrue(rule.refSurahNumber != null && rule.refAyahNumber != null)
                val parsedSample = TajweedAndFootnoteParser.parseTajweedMarkup(
                    markup = rule.sampleAyatMarkup,
                    baseColor = Color.Black,
                    isDarkTheme = false,
                )
                assertTrue(parsedSample.text.isNotBlank())
                assertTrue(parsedSample.spanStyles.isNotEmpty())
            }
        } finally {
            conn.close()
            tempExtras.delete()
        }
    }

    @Test
    fun fullQuranSearchQueriesAliasesDirectRefArabicTranslationsAndTafsir() {
        val coreFile = File("src/commonMain/composeResources/files/db/quran_core.db")
        val extrasFile = File("src/commonMain/composeResources/files/db/quran_extras.db")
        val tempCore = File.createTempFile("search_core_", ".db")
        val tempExtras = File.createTempFile("search_extras_", ".db")
        coreFile.copyTo(tempCore, overwrite = true)
        extrasFile.copyTo(tempExtras, overwrite = true)

        val coreConn = BundledSQLiteDriver().open(tempCore.absolutePath)
        val extrasConn = BundledSQLiteDriver().open(tempExtras.absolutePath)
        try {
            val surah2 = SurahRepository.previewSurahs().first { it.surahNumber == 2 }
            val allSampleMap = SurahRepository.previewSurahs().associateBy { it.surahNumber }

            // Alias FTS (`surah_search_aliases_fts`) finds Surah 2 from alternate phonetic spelling
            val aliasCore = QuranSearchRepository.searchCore(
                coreConn = coreConn,
                rawQuery = "bakara",
                scope = QuranSearchScope.SURAHS,
                allSurahs = SurahRepository.previewSurahs(),
                surahsByNumber = allSampleMap,
            )
            assertTrue(aliasCore.matchingSurahs.any { it.surahNumber == surah2.surahNumber })

            // Direct Bangla numeral reference (`২:২৫৫`)
            val refCore = QuranSearchRepository.searchCore(
                coreConn = coreConn,
                rawQuery = "২:২৫৫",
                scope = QuranSearchScope.ALL,
                allSurahs = SurahRepository.previewSurahs(),
                surahsByNumber = allSampleMap,
            )
            assertEquals(2, refCore.directRefHit?.surahNumber)
            assertEquals(255, refCore.directRefHit?.ayahNumber)

            // Arabic FTS (`arabic_search`)
            val arabicCore = QuranSearchRepository.searchCore(
                coreConn = coreConn,
                rawQuery = "الحمد",
                scope = QuranSearchScope.ARABIC,
                allSurahs = SurahRepository.previewSurahs(),
                surahsByNumber = allSampleMap,
            )
            assertTrue(arabicCore.arabicHits.any { it.surahNumber == 1 && it.ayahNumber == 2 })

            // Translations FTS (`translations_fts`) & Tafsir FTS (`tafsirs_fts`)
            val transExtras = QuranSearchRepository.searchExtras(
                extrasConn = extrasConn,
                rawQuery = "merciful",
                scope = QuranSearchScope.TRANSLATION,
            )
            assertTrue(transExtras.translationHits.isNotEmpty())
            assertTrue(transExtras.translationHits.none { "<fn" in it.snippetText })

            val tafsirExtras = QuranSearchRepository.searchExtras(
                extrasConn = extrasConn,
                rawQuery = "তাওহীদ",
                scope = QuranSearchScope.TAFSIR,
            )
            assertTrue(tafsirExtras.tafsirHits.isNotEmpty())
        } finally {
            coreConn.close()
            extrasConn.close()
            tempCore.delete()
            tempExtras.delete()
        }
    }
}
