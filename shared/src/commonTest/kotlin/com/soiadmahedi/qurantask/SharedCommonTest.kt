package com.soiadmahedi.qurantask

import androidx.compose.ui.graphics.Color
import com.soiadmahedi.qurantask.core.time.DateCalculations
import com.soiadmahedi.qurantask.core.time.currentEpochMillis
import com.soiadmahedi.qurantask.core.time.currentLocalDateIso
import com.soiadmahedi.qurantask.data.repository.QuranSearchRepository
import com.soiadmahedi.qurantask.data.repository.SurahRepository
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.domain.model.AppThemeMode
import com.soiadmahedi.qurantask.domain.model.LifetimeUsageReport
import com.soiadmahedi.qurantask.domain.model.QuranArabicFont
import com.soiadmahedi.qurantask.domain.model.QuranArabicScript
import com.soiadmahedi.qurantask.domain.model.QuranEditionIds
import com.soiadmahedi.qurantask.domain.model.QuranSettings
import com.soiadmahedi.qurantask.domain.model.ReadingReportSummary
import com.soiadmahedi.qurantask.domain.model.ReadingTrack
import com.soiadmahedi.qurantask.domain.model.RevelationType
import com.soiadmahedi.qurantask.domain.model.SurahTrackProgress
import com.soiadmahedi.qurantask.domain.model.TrackReportCounts
import com.soiadmahedi.qurantask.domain.model.WordByWordLanguage
import com.soiadmahedi.qurantask.domain.model.progressPercentOf
import com.soiadmahedi.qurantask.ui.i18n.localizeDigits
import com.soiadmahedi.qurantask.ui.i18n.stringsForLanguage
import com.soiadmahedi.qurantask.ui.reader.PagePaginationItem
import com.soiadmahedi.qurantask.ui.reader.PaginationCalculator
import com.soiadmahedi.qurantask.ui.reader.TajweedAndFootnoteParser
import com.soiadmahedi.qurantask.ui.theme.SurahCalligraphy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SharedCommonTest {

    @Test
    fun surahCalligraphyCoversAll114SurahsUniquely() {
        val uniqueBaseGlyphs = (1..114)
            .map { SurahCalligraphy.glyphFor(it, includeSurahPrefix = false) }
            .toSet()
        assertEquals(114, uniqueBaseGlyphs.size)
        assertTrue(uniqueBaseGlyphs.none { it.isEmpty() })

        val fatihahWithPrefix = SurahCalligraphy.glyphFor(1, includeSurahPrefix = true)
        assertEquals(2, fatihahWithPrefix.length)
        assertEquals('\uE903', fatihahWithPrefix[1])

        assertEquals("", SurahCalligraphy.glyphFor(0))
        assertEquals("", SurahCalligraphy.glyphFor(115))
    }

    @Test
    fun filterSurahsSupportsNumberAndMultiLanguageSearch() {
        val sample = SurahRepository.previewSurahs()

        assertEquals(sample, SurahRepository.filterSurahs(sample, "   "))
        assertEquals(listOf(2, 112), SurahRepository.filterSurahs(sample, "2").map { it.surahNumber })
        assertEquals(listOf(112), SurahRepository.filterSurahs(sample, "112").map { it.surahNumber })
        assertEquals(listOf(1), SurahRepository.filterSurahs(sample, "fatihah").map { it.surahNumber })
        assertEquals(listOf(1), SurahRepository.filterSurahs(sample, "opening").map { it.surahNumber })
        assertEquals(listOf(2), SurahRepository.filterSurahs(sample, "বাক্বারাহ").map { it.surahNumber })
        assertEquals(listOf(112), SurahRepository.filterSurahs(sample, "الإخلاص").map { it.surahNumber })
    }

    @Test
    fun revelationTypeMapsDatabaseValues() {
        assertEquals(RevelationType.MECCAN, RevelationType.fromDbValue("meccan"))
        assertEquals(RevelationType.MEDINAN, RevelationType.fromDbValue("Medinan"))
    }

    @Test
    fun localizationSupportsEnglishBanglaAndArabic() {
        assertFalse(AppLanguage.ENGLISH.isRtl)
        assertFalse(AppLanguage.BANGLA.isRtl)
        assertTrue(AppLanguage.ARABIC.isRtl)

        assertEquals("114", localizeDigits("114", AppLanguage.ENGLISH))
        assertEquals("১১৪", localizeDigits("114", AppLanguage.BANGLA))
        assertEquals("١١٤", localizeDigits("114", AppLanguage.ARABIC))

        assertEquals("Settings", stringsForLanguage(AppLanguage.ENGLISH).settingsTitle)
        assertEquals("সেটিংস", stringsForLanguage(AppLanguage.BANGLA).settingsTitle)
        assertEquals("الإعدادات", stringsForLanguage(AppLanguage.ARABIC).settingsTitle)

        assertEquals(AppLanguage.BANGLA, AppLanguage.fromCode("bn"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("unknown"))
        assertEquals(AppThemeMode.DARK, AppThemeMode.fromStorageKey("dark"))
        assertEquals(AppThemeMode.SYSTEM, AppThemeMode.fromStorageKey(null))
    }

    @Test
    fun readingProgressCalculationsAndLocalDateFormatWork() {
        val zeroTotal = SurahTrackProgress(totalAyahs = 0, arabicRead = 5, banglaRead = 2, englishRead = 1)
        assertEquals(0f, zeroTotal.arabicFraction)
        assertEquals(0f, zeroTotal.banglaFraction)
        assertEquals(0f, zeroTotal.englishFraction)

        val partial = SurahTrackProgress(totalAyahs = 10, arabicRead = 5, banglaRead = 15, englishRead = -2)
        assertEquals(0.5f, partial.arabicFraction)
        assertEquals(1f, partial.banglaFraction)
        assertEquals(0f, partial.englishFraction)

        val report = ReadingReportSummary(
            today = TrackReportCounts(arabicCount = 4, banglaCount = 3, englishCount = 1),
            dailyGoalAyahs = 10,
        )
        assertEquals(8, report.today.totalCount)
        assertEquals(0.8f, report.dailyGoalFraction)

        val exceededGoal = ReadingReportSummary(
            today = TrackReportCounts(arabicCount = 12, banglaCount = 4, englishCount = 0),
            dailyGoalAyahs = 10,
        )
        assertEquals(1f, exceededGoal.dailyGoalFraction)
        assertEquals(0f, ReadingReportSummary(today = report.today, dailyGoalAyahs = 0).dailyGoalFraction)

        assertEquals(ReadingTrack.ARABIC, ReadingTrack.fromCode("AR"))
        assertEquals(ReadingTrack.BANGLA, ReadingTrack.fromCode("bn"))
        assertEquals(ReadingTrack.TAFSIR, ReadingTrack.fromCode("tf"))
        assertEquals(null, ReadingTrack.fromCode("unknown"))

        val todayIso = currentLocalDateIso()
        assertTrue(Regex("""\d{4}-\d{2}-\d{2}""").matches(todayIso), "Expected YYYY-MM-DD, got: $todayIso")
        assertTrue(currentEpochMillis() > 0L)
        assertEquals(15, ReadingReportSummary.DEFAULT_DAILY_GOAL_AYAHS)
        assertEquals(6236, ReadingReportSummary.TOTAL_QURAN_AYAHS)
        assertEquals(15, QuranSettings().dailyGoalAyahs)

        assertEquals(0, progressPercentOf(0, 10))
        assertEquals(0, progressPercentOf(0, 0))
        assertEquals(50, progressPercentOf(5, 10))
        assertEquals(100, progressPercentOf(7, 7))
        assertEquals(100, progressPercentOf(15, 10))

        val overallReport = ReadingReportSummary(
            overallCompleted = TrackReportCounts(
                arabicCount = 6236,
                banglaCount = 3118,
            ),
        )
        val arBnTracks = listOf(ReadingTrack.ARABIC, ReadingTrack.BANGLA)
        assertEquals(12472, overallReport.overallTargetFor(arBnTracks))
        assertEquals(0.75f, overallReport.overallFractionFor(arBnTracks))
        assertEquals(0f, overallReport.overallFractionFor(emptyList()))

        val enStrings = stringsForLanguage(AppLanguage.ENGLISH)
        val bnStrings = stringsForLanguage(AppLanguage.BANGLA)
        assertEquals("6,236", enStrings.formatGroupedNumber(6236))
        assertEquals("২৪,৯৪৪", bnStrings.formatGroupedNumber(24944))
        assertEquals("0%", enStrings.formatOverallPercent(0, 6236))
        assertEquals("<০.১%", bnStrings.formatOverallPercent(1, 24944))
        assertEquals("৭৫%", bnStrings.formatOverallPercent(9354, 12472))
        assertEquals("100%", enStrings.formatOverallPercent(6236, 6236))

        // Date calculations and streaks
        val diff1 = DateCalculations.calculateDifference("2025-08-10", "2026-11-14")
        assertEquals(1, diff1.years)
        assertEquals(3, diff1.months)
        assertEquals(4, diff1.days)
        assertTrue(diff1.totalDays > 400)

        val diffSame = DateCalculations.calculateDifference("2026-11-14", "2026-11-14")
        assertEquals(0, diffSame.years)
        assertEquals(0, diffSame.months)
        assertEquals(0, diffSame.days)
        assertEquals(0, diffSame.totalDays)

        val streaks = DateCalculations.calculateStreaks(
            activeDatesDesc = listOf("2026-11-14", "2026-11-13", "2026-11-12", "2026-11-09", "2026-11-08"),
            todayIso = "2026-11-14",
        )
        assertEquals(3, streaks.currentStreak)
        assertEquals(3, streaks.longestStreak)

        val yesterdayStreak = DateCalculations.calculateStreaks(
            activeDatesDesc = listOf("2026-11-13", "2026-11-12"),
            todayIso = "2026-11-14",
        )
        assertEquals(2, yesterdayStreak.currentStreak)

        assertEquals("1 year, 3 months, 4 days", enStrings.formatUsageDuration(1, 3, 4))
        assertEquals("১ বছর ৩ মাস ৪ দিন", bnStrings.formatUsageDuration(1, 3, 4))
        assertEquals("১২ দিন", bnStrings.formatUsageDuration(0, 0, 12))
        assertEquals("14 Nov 2026", enStrings.formatReadableIsoDate("2026-11-14"))
        assertEquals("১৪ নভেম্বর ২০২৬", bnStrings.formatReadableIsoDate("2026-11-14"))
    }

    @Test
    fun quranSettingsEnabledTracksFilterHomeTotalsAndPreventEmptyState() {
        val defaultSettings = QuranSettings()
        assertEquals(QuranArabicScript.INDOPAK, defaultSettings.arabicScript)
        assertEquals(QuranArabicFont.SCHEHERAZADE_NEW, defaultSettings.arabicFont)
        assertFalse(defaultSettings.showTajweedColors)
        assertEquals(WordByWordLanguage.ENGLISH, defaultSettings.wordByWordLanguage)
        assertTrue(defaultSettings.showTafsir)
        assertEquals(
            listOf(ReadingTrack.ARABIC, ReadingTrack.BANGLA, ReadingTrack.ENGLISH, ReadingTrack.TAFSIR),
            defaultSettings.enabledTracks,
        )

        // Enabling transliteration keeps only the 4 reading task tracks (transliteration is reading aid only)
        val arBnWithTranslit = defaultSettings.copy(
            showEnglishTranslation = false,
            showTafsir = false,
            showTransliteration = true,
        )
        assertEquals(listOf(ReadingTrack.ARABIC, ReadingTrack.BANGLA), arBnWithTranslit.enabledTracks)

        val report = ReadingReportSummary(
            today = TrackReportCounts(
                arabicCount = 6,
                banglaCount = 4,
                englishCount = 9,
                tafsirCount = 3,
            ),
            dailyGoalAyahs = 10,
        )
        // Only enabled tracks (6 + 4 = 10) contribute to filtered Home total & daily goal fraction
        assertEquals(10, report.today.totalFor(arBnWithTranslit.enabledTracks))
        assertEquals(1f, report.dailyGoalFractionFor(arBnWithTranslit.enabledTracks))

        val arabicOnly = arBnWithTranslit.copy(showBanglaTranslation = false)
        assertEquals(listOf(ReadingTrack.ARABIC), arabicOnly.enabledTracks)
        assertFalse(arabicOnly.canDisableTrack(ReadingTrack.ARABIC))
        assertTrue(arBnWithTranslit.canDisableTrack(ReadingTrack.BANGLA))
    }

    @Test
    fun searchHelpersSanitizeFtsAndParseLocalizedReferences() {
        assertEquals("\"তাওহীদ\"*", QuranSearchRepository.buildFts5PrefixQuery("তাওহীদ"))
        assertEquals("\"mercy\"* \"AND\"* \"forgiveness\"*", QuranSearchRepository.buildFts5PrefixQuery("mercy (AND)? -> \"forgiveness\""))
        assertEquals("2:255", QuranSearchRepository.normalizeDigitsToAscii("২:২৫৫"))
        val sampleMap = SurahRepository.previewSurahs().associateBy { it.surahNumber }
        assertEquals(2 to 255, QuranSearchRepository.parseDirectAyahReference("২:২৫৫", sampleMap))
        assertEquals(112 to 4, QuranSearchRepository.parseDirectAyahReference("112 4", sampleMap))
        assertEquals(null, QuranSearchRepository.parseDirectAyahReference("2:999", sampleMap))
        assertEquals(
            "the Entirely Merciful, the Especially Merciful.",
            QuranSearchRepository.cleanSnippetText("""the Entirely Merciful,<fn index="1">1</fn> the Especially Merciful."""),
        )
    }

    @Test
    fun tajweedAndFootnoteParsersHandleRealMarkupAndJsonSafely() {
        val sampleMarkup = "بِسْمِ [h:1[ٱ]للَّهِ [h:2[ٱ][l[ل]رَّحْمَ[n[ـٰ]نِ [h:3[ٱ][l[ل]رَّح[p[ِي]مِ"
        val parsedTajweed = TajweedAndFootnoteParser.parseTajweedMarkup(
            markup = sampleMarkup,
            baseColor = Color.Black,
            isDarkTheme = false,
            trailingAyahMarker = "١",
        )
        assertEquals("بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ ١", parsedTajweed.text)
        assertTrue(parsedTajweed.spanStyles.isNotEmpty())

        // Malformed bracket should never throw
        val malformed = TajweedAndFootnoteParser.parseTajweedMarkup(
            markup = "[h:1[ٱ][broken[x",
            baseColor = Color.Black,
            isDarkTheme = true,
        )
        assertTrue(malformed.text.isNotEmpty())

        val rawTranslation = """Allāh - there is no deity except Him.<fn index="1">1</fn>"""
        val footnotesJson = """[{"index": 1, "text": "Eternal life without \"end\"."}]"""
        val parsedTrans = TajweedAndFootnoteParser.parseTranslation(
            rawText = rawTranslation,
            footnotesJson = footnotesJson,
            footnoteColor = Color.Green,
        )
        assertEquals("Allāh - there is no deity except Him.[1]", parsedTrans.text.text)
        assertEquals(1, parsedTrans.footnotes.size)
        assertEquals("1", parsedTrans.footnotes[0].index)
        assertEquals("Eternal life without \"end\".", parsedTrans.footnotes[0].text)
    }

    @Test
    fun paginationCalculatorProducesWebPaginationWithActiveSelectionAndNoSingleGaps() {
        fun labels(items: List<PagePaginationItem>): List<String> = items.map { item ->
            when (item) {
                is PagePaginationItem.PageNumber -> if (item.isSelected) "[${item.page}]" else "${item.page}"
                is PagePaginationItem.Ellipsis -> "..."
            }
        }

        // First pages show nearby choices and end boundary without premature ellipsis
        assertEquals(listOf("[1]", "2", "3", "...", "604"), labels(PaginationCalculator.computeItems(1, 604, 1)))
        assertEquals(listOf("1", "[2]", "3", "...", "604"), labels(PaginationCalculator.computeItems(2, 604, 1)))
        assertEquals(listOf("1", "2", "[3]", "4", "...", "604"), labels(PaginationCalculator.computeItems(3, 604, 1)))
        // Single-page gap between 1 and 3 is filled with 2 instead of '...'
        assertEquals(listOf("1", "2", "3", "[4]", "5", "...", "604"), labels(PaginationCalculator.computeItems(4, 604, 1)))

        // Middle pages bracket current page cleanly
        assertEquals(
            listOf("1", "...", "301", "[302]", "303", "...", "604"),
            labels(PaginationCalculator.computeItems(302, 604, 1)),
        )
        assertEquals(
            listOf("1", "...", "300", "301", "[302]", "303", "304", "...", "604"),
            labels(PaginationCalculator.computeItems(302, 604, 2)),
        )

        // End pages mirror start without single-page ellipsis
        assertEquals(listOf("1", "...", "600", "[601]", "602", "603", "604"), labels(PaginationCalculator.computeItems(601, 604, 1)))
        assertEquals(listOf("1", "...", "602", "603", "[604]"), labels(PaginationCalculator.computeItems(604, 604, 1)))

        // Clamping out-of-range inputs
        assertEquals(listOf("[1]", "2", "3", "...", "604"), labels(PaginationCalculator.computeItems(0, 604, 1)))
        assertEquals(listOf("1", "...", "602", "603", "[604]"), labels(PaginationCalculator.computeItems(999, 604, 1)))

        // Localized mark-all strings
        val enStrings = stringsForLanguage(AppLanguage.ENGLISH)
        val bnStrings = stringsForLanguage(AppLanguage.BANGLA)
        val arStrings = stringsForLanguage(AppLanguage.ARABIC)
        assertEquals("Mark all", enStrings.markAllButtonLabel)
        assertEquals("মার্ক অল", bnStrings.markAllButtonLabel)
        assertEquals("تحديد الكل", arStrings.markAllButtonLabel)
        assertEquals("Open Source Credits & Licenses", enStrings.creditsAndLicensesTitle)
        assertEquals("ওপেন-সোর্স ক্রেডিট ও লাইসেন্স", bnStrings.creditsAndLicensesTitle)
        assertEquals("التراخيص والمصادر المفتوحة", arStrings.creditsAndLicensesTitle)
        assertEquals("সবগুলো মার্ক করুন (৩/১৫)", bnStrings.markAllPageAction(3, 15))
        assertEquals("সবগুলো সম্পন্ন (১৫/১৫)", bnStrings.allMarkedPageAction(15, 15))
    }
}
