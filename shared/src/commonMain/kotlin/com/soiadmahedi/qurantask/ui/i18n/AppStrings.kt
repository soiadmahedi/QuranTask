package com.soiadmahedi.qurantask.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.domain.model.ReadingTrack
import com.soiadmahedi.qurantask.domain.model.RevelationType
import com.soiadmahedi.qurantask.domain.model.progressPercentOf

/**
 * Strongly-typed localized strings for English, Bangla, and Arabic UI across all platforms.
 */
data class AppStrings(
    val language: AppLanguage,
    val appName: String,
    val preparingDatabase: String,
    val offlineLibraryLabel: String,
    val surahCountSubtitle: (total: Int) -> String,
    val searchCountSubtitle: (filtered: Int, total: Int) -> String,
    val searchPlaceholder: String,
    val clearSearchDescription: String,
    val closeSearchDescription: String,
    val searchIconDescription: String,
    val allSurahsSectionTitle: String,
    val loadingSurahs: String,
    val errorLoadTitle: String,
    val errorDefaultMessage: String,
    val retry: String,
    val dismissLabel: String,
    val noSurahsFound: (query: String) -> String,
    val meccan: String,
    val medinan: String,
    val ayahCountLabel: (count: Int) -> String,
    val reportSectionTitle: String,
    val dailyReportTitle: String,
    val monthlyReportTitle: String,
    val yearlyReportTitle: String,
    val allTimeReportTitle: String,
    val periodToggleTodayAndMonth: String,
    val periodToggleYearAndAll: String,
    val recordingDurationLabel: (durationText: String) -> String,
    val recordingSinceLabel: (dateText: String, durationText: String) -> String,
    val recordingStartingToday: String,
    val activeDaysBadge: (days: Int) -> String,
    val streakBadge: (streak: Int) -> String,
    val bestStreakLabel: (best: Int) -> String,
    val dailyGoalLabel: (read: Int, goal: Int) -> String,
    val overallProgressTitle: String,
    val overallProgressLabel: (read: Int, total: Int, percentText: String) -> String,
    val ayahsReadUnit: String,
    val trackArabicShort: String,
    val trackBanglaShort: String,
    val trackEnglishShort: String,
    val trackTafsirShort: String,
    val taskBadgePendingLabel: String,
    val taskBadgeDoneLabel: String,
    val lastReadTitle: String,
    val continueReadingLabel: String,
    val lastReadAyahLabel: (ayahNo: Int) -> String,
    val openSettingsDescription: String,
    val openQuranSettingsDescription: String,
    val navigateBackDescription: String,
    val settingsTitle: String,
    val appearanceSectionTitle: String,
    val themeSystemTitle: String,
    val themeSystemSubtitle: String,
    val themeLightTitle: String,
    val themeLightSubtitle: String,
    val themeDarkTitle: String,
    val themeDarkSubtitle: String,
    val languageSectionTitle: String,
    val languageEnglishSubtitle: String,
    val languageBanglaSubtitle: String,
    val languageArabicSubtitle: String,
    val appInfoSectionTitle: String,
    val appInfoDescription: String,
    val quranSettingsShortcutTitle: String,
    val quranSettingsShortcutSubtitle: String,
    // Quran Reader strings
    val loadingSurahContent: String,
    val errorLoadSurahTitle: String,
    val juzLabel: (juzNo: Int) -> String,
    val sajdahLabel: String,
    val markUpToHereDescription: String,
    val markWholeSurahTrackDescription: (trackLabel: String) -> String,
    val footnotesTitle: String,
    // Quran Settings strings
    val quranSettingsTitle: String,
    val quranPreviewSectionTitle: String,
    val quranScriptSectionTitle: String,
    val scriptUthmaniTitle: String,
    val scriptUthmaniSubtitle: String,
    val scriptIndopakTitle: String,
    val scriptIndopakSubtitle: String,
    val quranFontSubsectionLabel: String,
    val fontScheherazadeTitle: String,
    val fontScheherazadeSubtitle: String,
    val fontUthmaniHafsTitle: String,
    val fontUthmaniHafsSubtitle: String,
    val wordByWordSectionTitle: String,
    val wordByWordSubtitle: String,
    val wbwOffLabel: String,
    val wbwEnglishLabel: String,
    val wbwBanglaLabel: String,
    val wbwIndonesianLabel: String,
    val tajweedColorsTitle: String,
    val tajweedColorsSubtitle: String,
    val tajweedUthmaniNote: String,
    val fontSizesSectionTitle: String,
    val arabicFontSizeLabel: (sizeSp: Int) -> String,
    val translationFontSizeLabel: (sizeSp: Int) -> String,
    val readingTracksSectionTitle: String,
    val readingTracksSubtitle: String,
    val showArabicTrackTitle: String,
    val showArabicTrackSubtitle: String,
    val showBanglaTrackTitle: String,
    val showBanglaTrackSubtitle: String,
    val showEnglishTrackTitle: String,
    val showEnglishTrackSubtitle: String,
    val showTafsirTrackTitle: String,
    val showTafsirTrackSubtitle: String,
    val englishEditionsLabel: String,
    val editionSahihTitle: String,
    val editionClearQuranTitle: String,
    val showTranslitTrackTitle: String,
    val showTranslitTrackSubtitle: String,
    val minimumOneTrackHint: String,
    val dailyGoalSectionTitle: String,
    val dailyGoalValueLabel: (ayahs: Int) -> String,
    val resetQuranSettingsLabel: String,
    // Tafsir, Juz/Hizb Navigation, Tajweed Guide, Full Search strings
    val tafsirEditionTitle: String,
    val tafsirReadMoreLabel: String,
    val tafsirSheetMarkDoneLabel: String,
    val tafsirSheetCompletedLabel: String,
    val homeTabSurahs: String,
    val homeTabJuz: String,
    val homeTabHizb: String,
    val juzUnitTitle: (unitNo: Int) -> String,
    val hizbUnitTitle: (unitNo: Int) -> String,
    val surahAyahRangeText: (surahName: String, startAyah: Int, endAyah: Int) -> String,
    val tajweedGuideTitle: String,
    val tajweedGuideSubtitle: String,
    val openTajweedGuideDescription: String,
    val tajweedExampleLabel: String,
    val tajweedSampleAyahLabel: String,
    val tajweedViewAyahLabel: (ref: String) -> String,
    val searchFullPlaceholder: String,
    val searchScopeAll: String,
    val searchScopeSurahs: String,
    val searchScopeArabic: String,
    val searchScopeTranslations: String,
    val searchScopeTafsir: String,
    val searchSearchingLabel: String,
    val searchDirectJumpTitle: (surahNo: Int, ayahNo: Int) -> String,
    val searchSurahsGroupTitle: (count: Int) -> String,
    val searchArabicGroupTitle: (count: Int) -> String,
    val searchTranslationsGroupTitle: (count: Int) -> String,
    val searchTafsirGroupTitle: (count: Int) -> String,
    val searchMinCharsHint: String,
    val searchNoResults: (query: String) -> String,
    // Page View Modes and Navigation
    val pageViewModeTaskAndTranslation: String,
    val pageViewModeArabicOnly: String,
    val pageViewModeBanglaOnly: String,
    val pageViewModeEnglishOnly: String,
    val pageLabel: (pageNo: Int) -> String,
    val pageOutOfTotalLabel: (pageNo: Int, total: Int) -> String,
    val readerNavigatorTitle: String,
    val readerNavigatorTabSurahs: String,
    val readerNavigatorTabJuz: String,
    val readerNavigatorTabPages: String,
    val previousUnitLabel: String,
    val nextUnitLabel: String,
    val markWholeUnitTrackDescription: (unitName: String, trackLabel: String) -> String,
    val markAllPageAction: (read: Int, total: Int) -> String,
    val allMarkedPageAction: (read: Int, total: Int) -> String,
    val markAllButtonLabel: String,
    val continuedFromAyahLabel: (ayahNo: Int) -> String,
    val goToPageLabel: String,
    // Open Source Credits & Licenses
    val creditsAndLicensesTitle: String,
    val creditsAndLicensesSubtitle: String,
    val creditsSectionLicense: String,
    val creditsSectionDatabases: String,
    val creditsSectionTranslations: String,
    val creditsSectionFonts: String,
    val creditsSectionLibraries: String,
    val creditsTapLinkHint: String,
) {
    val browseTabSurahs: String get() = readerNavigatorTabSurahs
    val browseTabJuz: String get() = readerNavigatorTabJuz
    val searchSurahsPlaceholder: String get() = searchPlaceholder
    val searchActionDescription: String get() = searchIconDescription
    fun revelationLabel(type: RevelationType): String = when (type) {
        RevelationType.MECCAN -> meccan
        RevelationType.MEDINAN -> medinan
    }

    fun trackShortLabel(track: ReadingTrack): String = when (track) {
        ReadingTrack.ARABIC -> trackArabicShort
        ReadingTrack.BANGLA -> trackBanglaShort
        ReadingTrack.ENGLISH -> trackEnglishShort
        ReadingTrack.TAFSIR -> trackTafsirShort
    }

    fun formatNumber(number: Int): String = localizeDigits(number.toString(), language)

    fun formatGroupedNumber(number: Int): String = localizeDigits(formatWithThousandsCommas(number), language)

    fun formatPercent(percent: Int): String = "${formatNumber(percent)}%"

    fun formatOverallPercent(completed: Int, total: Int): String {
        if (completed <= 0 || total <= 0) return formatPercent(0)
        if (completed >= total) return formatPercent(100)
        val tenths = ((completed.toLong() * 1000L) / total.toLong()).toInt()
        return when {
            tenths <= 0 -> "<${formatNumber(0)}.${formatNumber(1)}%"
            tenths % 10 == 0 -> formatPercent(tenths / 10)
            else -> "${formatNumber(tenths / 10)}.${formatNumber(tenths % 10)}%"
        }
    }

    fun formatUsageDuration(years: Int, months: Int, days: Int): String {
        val y = years.coerceAtLeast(0)
        val m = months.coerceAtLeast(0)
        val d = days.coerceAtLeast(0)
        return when (language) {
            AppLanguage.ENGLISH -> buildString {
                val parts = mutableListOf<String>()
                if (y > 0) parts.add("$y ${if (y == 1) "year" else "years"}")
                if (m > 0) parts.add("$m ${if (m == 1) "month" else "months"}")
                if (d > 0 || parts.isEmpty()) parts.add("$d ${if (d == 1) "day" else "days"}")
                append(parts.joinToString(", "))
            }
            AppLanguage.BANGLA -> buildString {
                val parts = mutableListOf<String>()
                if (y > 0) parts.add("${formatNumber(y)} বছর")
                if (m > 0) parts.add("${formatNumber(m)} মাস")
                if (d > 0 || parts.isEmpty()) parts.add("${formatNumber(d)} দিন")
                append(parts.joinToString(" "))
            }
            AppLanguage.ARABIC -> buildString {
                val parts = mutableListOf<String>()
                if (y > 0) parts.add("${formatNumber(y)} سنة")
                if (m > 0) parts.add("${formatNumber(m)} شهر")
                if (d > 0 || parts.isEmpty()) parts.add("${formatNumber(d)} يوم")
                append(parts.joinToString(" و "))
            }
        }
    }

    fun formatReadableIsoDate(iso: String): String {
        val parts = iso.take(10).split('-')
        if (parts.size != 3) return iso
        val y = parts[0].toIntOrNull() ?: return iso
        val m = parts[1].toIntOrNull() ?: return iso
        val d = parts[2].toIntOrNull() ?: return iso
        val monthName = when (language) {
            AppLanguage.ENGLISH -> when (m) {
                1 -> "Jan"; 2 -> "Feb"; 3 -> "Mar"; 4 -> "Apr"; 5 -> "May"; 6 -> "Jun"
                7 -> "Jul"; 8 -> "Aug"; 9 -> "Sep"; 10 -> "Oct"; 11 -> "Nov"; 12 -> "Dec"
                else -> m.toString()
            }
            AppLanguage.BANGLA -> when (m) {
                1 -> "জানুয়ারি"; 2 -> "ফেব্রুয়ারি"; 3 -> "মার্চ"; 4 -> "এপ্রিল"
                5 -> "মে"; 6 -> "জুন"; 7 -> "জুলাই"; 8 -> "আগস্ট"
                9 -> "সেপ্টেম্বর"; 10 -> "অক্টোবর"; 11 -> "নভেম্বর"; 12 -> "ডিসেম্বর"
                else -> m.toString()
            }
            AppLanguage.ARABIC -> when (m) {
                1 -> "يناير"; 2 -> "فبراير"; 3 -> "مارس"; 4 -> "أبريل"
                5 -> "مايو"; 6 -> "يونيو"; 7 -> "يوليو"; 8 -> "أغسطس"
                9 -> "سبتمبر"; 10 -> "أكتوبر"; 11 -> "نوفمبر"; 12 -> "ديسمبر"
                else -> m.toString()
            }
        }
        return when (language) {
            AppLanguage.ENGLISH -> "$d $monthName $y"
            AppLanguage.BANGLA -> "${formatNumber(d)} $monthName ${formatNumber(y)}"
            AppLanguage.ARABIC -> "${formatNumber(d)} $monthName ${formatNumber(y)}"
        }
    }
}

private fun formatWithThousandsCommas(value: Int): String {
    val negative = value < 0
    val digits = if (negative) (-value.toLong()).toString() else value.toString()
    return buildString(digits.length + digits.length / 3 + 1) {
        if (negative) append('-')
        for (i in digits.indices) {
            if (i > 0 && (digits.length - i) % 3 == 0) append(',')
            append(digits[i])
        }
    }
}

private val BANGLA_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
private val ARABIC_DIGITS = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

fun localizeDigits(input: String, language: AppLanguage): String {
    val targetDigits = when (language) {
        AppLanguage.ENGLISH -> return input
        AppLanguage.BANGLA -> BANGLA_DIGITS
        AppLanguage.ARABIC -> ARABIC_DIGITS
    }
    return buildString(input.length) {
        for (ch in input) {
            if (ch in '0'..'9') {
                append(targetDigits[ch - '0'])
            } else {
                append(ch)
            }
        }
    }
}

private val StringsEn = AppStrings(
    language = AppLanguage.ENGLISH,
    appName = "Quran Task",
    preparingDatabase = "Preparing offline database...",
    offlineLibraryLabel = "Offline Quran Library",
    surahCountSubtitle = { total -> "$total Surahs • The Quran" },
    searchCountSubtitle = { filtered, total -> "$filtered of $total Surahs" },
    searchPlaceholder = "Search Surah (English, বাংলা, العربية, or 1–114)",
    clearSearchDescription = "Clear search",
    closeSearchDescription = "Close search",
    searchIconDescription = "Search",
    allSurahsSectionTitle = "All Surahs",
    loadingSurahs = "Loading Surahs...",
    errorLoadTitle = "Could not load offline Quran data",
    errorDefaultMessage = "Failed to load Surah list from offline database.",
    retry = "Retry",
    dismissLabel = "Close",
    noSurahsFound = { query -> "No Surahs matched \"$query\"" },
    meccan = "Meccan",
    medinan = "Medinan",
    ayahCountLabel = { count -> "$count Ayahs" },
    reportSectionTitle = "Task & Reading Report",
    dailyReportTitle = "Today",
    monthlyReportTitle = "This Month",
    yearlyReportTitle = "This Year",
    allTimeReportTitle = "All-Time",
    periodToggleTodayAndMonth = "Today & Month",
    periodToggleYearAndAll = "Year & All-Time",
    recordingDurationLabel = { durationText -> "Recording for $durationText" },
    recordingSinceLabel = { dateText, durationText -> "Recording for $durationText (since $dateText)" },
    recordingStartingToday = "Started recording today",
    activeDaysBadge = { days -> "$days active ${if (days == 1) "day" else "days"}" },
    streakBadge = { streak -> "$streak day streak" },
    bestStreakLabel = { best -> "Best: $best days" },
    dailyGoalLabel = { read, goal ->
        val pct = progressPercentOf(read, goal)
        "Goal $read/$goal ($pct%)"
    },
    overallProgressTitle = "Overall Quran Progress",
    overallProgressLabel = { read, total, pct ->
        "${formatWithThousandsCommas(read)} / ${formatWithThousandsCommas(total)} ayahs ($pct)"
    },
    ayahsReadUnit = "ayahs",
    trackArabicShort = "Arabic",
    trackBanglaShort = "Bangla",
    trackEnglishShort = "English",
    trackTafsirShort = "Tafsir",
    taskBadgePendingLabel = "Task",
    taskBadgeDoneLabel = "Done",
    lastReadTitle = "Last Read",
    continueReadingLabel = "Continue",
    lastReadAyahLabel = { ayahNo -> "Ayah $ayahNo" },
    openSettingsDescription = "Open settings",
    openQuranSettingsDescription = "Quran display & tracking settings",
    navigateBackDescription = "Back",
    settingsTitle = "Settings",
    appearanceSectionTitle = "Appearance",
    themeSystemTitle = "System Default",
    themeSystemSubtitle = "Match your device appearance",
    themeLightTitle = "Light Mode",
    themeLightSubtitle = "Bright theme for daytime reading",
    themeDarkTitle = "Dark Mode",
    themeDarkSubtitle = "Low-glare theme for comfortable night reading",
    languageSectionTitle = "App Language",
    languageEnglishSubtitle = "Uses system default font",
    languageBanglaSubtitle = "বাংলা ইউআই ও লি আদর নৈঋত ফন্ট",
    languageArabicSubtitle = "واجهة عربية بخط كايرو واتجاه من اليمين لليسار",
    appInfoSectionTitle = "About Offline Library",
    appInfoDescription = "100% offline Quran reading & daily/monthly habit tracker across Android, iOS, and Desktop.",
    quranSettingsShortcutTitle = "Quran Reader & Track Settings",
    quranSettingsShortcutSubtitle = "Arabic script, font size, translations & active home tracks",
    loadingSurahContent = "Loading Surah Ayahs...",
    errorLoadSurahTitle = "Could not load Surah content",
    juzLabel = { juzNo -> "Juz $juzNo" },
    sajdahLabel = "Sajdah",
    markUpToHereDescription = "Mark track read up to this Ayah",
    markWholeSurahTrackDescription = { trackLabel -> "Toggle all for $trackLabel" },
    footnotesTitle = "Footnotes",
    quranSettingsTitle = "Quran Settings",
    quranPreviewSectionTitle = "Live Preview",
    quranScriptSectionTitle = "Arabic Script & Tajweed",
    scriptUthmaniTitle = "Uthmani (Hafs)",
    scriptUthmaniSubtitle = "Standard Madani Uthmani script • uthmanic_hafs",
    scriptIndopakTitle = "IndoPak (Naskh)",
    scriptIndopakSubtitle = "Subcontinent IndoPak style • Scheherazade New",
    quranFontSubsectionLabel = "Arabic Typeface",
    fontScheherazadeTitle = "Scheherazade New",
    fontScheherazadeSubtitle = "Recommended for IndoPak • Full Quranic marks support",
    fontUthmaniHafsTitle = "Uthmanic Hafs (KFGQPC)",
    fontUthmaniHafsSubtitle = "Recommended for Uthmani Madani script",
    wordByWordSectionTitle = "Word-by-Word Meaning",
    wordByWordSubtitle = "Display translated meaning below each Arabic word in Reader.",
    wbwOffLabel = "Off",
    wbwEnglishLabel = "English",
    wbwBanglaLabel = "Bangla",
    wbwIndonesianLabel = "Indonesian",
    tajweedColorsTitle = "Tajweed Color Highlighting",
    tajweedColorsSubtitle = "Highlight Tajweed rules inline inside Arabic verses",
    tajweedUthmaniNote = "Tajweed colors use Uthmani orthography when active.",
    fontSizesSectionTitle = "Typography Size",
    arabicFontSizeLabel = { sizeSp -> "Arabic Text: ${sizeSp}sp" },
    translationFontSizeLabel = { sizeSp -> "Translation & Transliteration: ${sizeSp}sp" },
    readingTracksSectionTitle = "Visible Content & Active Tracks",
    readingTracksSubtitle = "Only enabled tracks appear in the Surah Reader and Home tracking dashboard.",
    showArabicTrackTitle = "Arabic Text",
    showArabicTrackSubtitle = "Show Quran Arabic script & Arabic tilawat checkbox",
    showBanglaTrackTitle = "Bangla Translation",
    showBanglaTrackSubtitle = "শাইখ মুজিবুর রহমান • Bangla reading track",
    showEnglishTrackTitle = "English Translation",
    showEnglishTrackSubtitle = "Show English translations & English reading track",
    showTafsirTrackTitle = "Bangla Tafsir (Zakaria)",
    showTafsirTrackSubtitle = "Dr. Abu Bakr Zakaria • Show Tafsir preview & Tafsir reading track",
    englishEditionsLabel = "English Translation Editions",
    editionSahihTitle = "Sahih International",
    editionClearQuranTitle = "The Clear Quran",
    showTranslitTrackTitle = "Transliteration (Pronunciation)",
    showTranslitTrackSubtitle = "English pronunciation guide (reading aid only, no task checkbox)",
    minimumOneTrackHint = "At least one reading track must remain active.",
    dailyGoalSectionTitle = "Daily Reading Goal",
    dailyGoalValueLabel = { ayahs -> "$ayahs ayahs / day" },
    resetQuranSettingsLabel = "Reset Quran defaults",
    tafsirEditionTitle = "তাফসীর যাকারিয়া (Tafsir Zakaria)",
    tafsirReadMoreLabel = "Read full Tafsir",
    tafsirSheetMarkDoneLabel = "Mark Tafsir as Read",
    tafsirSheetCompletedLabel = "Tafsir Completed",
    homeTabSurahs = "Surahs (114)",
    homeTabJuz = "Para / Juz (30)",
    homeTabHizb = "Hizb (60)",
    juzUnitTitle = { unitNo -> "Juz $unitNo" },
    hizbUnitTitle = { unitNo -> "Hizb $unitNo" },
    surahAyahRangeText = { surahName, start, end -> "$surahName $start–$end" },
    tajweedGuideTitle = "Tajweed Rules Guide",
    tajweedGuideSubtitle = "15 core Tajweed rules with color keys, examples, and Ayah references",
    openTajweedGuideDescription = "Open Tajweed rules guide",
    tajweedExampleLabel = "Example",
    tajweedSampleAyahLabel = "In Ayah",
    tajweedViewAyahLabel = { ref -> "Open $ref" },
    searchFullPlaceholder = "Search Surah, 2:255, Arabic, Translation, or Tafsir...",
    searchScopeAll = "All",
    searchScopeSurahs = "Surahs",
    searchScopeArabic = "Arabic",
    searchScopeTranslations = "Translation",
    searchScopeTafsir = "Tafsir",
    searchSearchingLabel = "Searching Quran offline...",
    searchDirectJumpTitle = { surahNo, ayahNo -> "Jump directly to $surahNo:$ayahNo" },
    searchSurahsGroupTitle = { count -> "Matching Surahs ($count)" },
    searchArabicGroupTitle = { count -> "Arabic Text ($count)" },
    searchTranslationsGroupTitle = { count -> "Translations ($count)" },
    searchTafsirGroupTitle = { count -> "Bangla Tafsir ($count)" },
    searchMinCharsHint = "Type at least 2 characters for Ayah, Translation, or Tafsir search.",
    searchNoResults = { query -> "No Surahs, Ayahs, translations, or Tafsir matched \"$query\"" },
    pageViewModeTaskAndTranslation = "Task & Translation",
    pageViewModeArabicOnly = "Arabic Only",
    pageViewModeBanglaOnly = "Bangla Only",
    pageViewModeEnglishOnly = "English Only",
    pageLabel = { pageNo -> "Page $pageNo" },
    pageOutOfTotalLabel = { pageNo, total -> "Page $pageNo of $total" },
    readerNavigatorTitle = "Quran Navigator",
    readerNavigatorTabSurahs = "Surahs (114)",
    readerNavigatorTabJuz = "Para / Juz (30)",
    readerNavigatorTabPages = "Pages (604)",
    previousUnitLabel = "Previous",
    nextUnitLabel = "Next",
    markWholeUnitTrackDescription = { unitName, trackLabel -> "Mark all $unitName as $trackLabel" },
    markAllPageAction = { read, total -> "Mark all ($read/$total)" },
    allMarkedPageAction = { read, total -> "All marked ($read/$total)" },
    markAllButtonLabel = "Mark all",
    continuedFromAyahLabel = { ayahNo -> "Continued · Ayah $ayahNo" },
    goToPageLabel = "Select page",
    creditsAndLicensesTitle = "Open Source Credits & Licenses",
    creditsAndLicensesSubtitle = "Quran data sources, scholars, fonts, and GPL-3.0 notice",
    creditsSectionLicense = "License & Source Code",
    creditsSectionDatabases = "Quran Databases & Upstream Sources",
    creditsSectionTranslations = "Translations & Tafsir Scholars",
    creditsSectionFonts = "Typography & Fonts",
    creditsSectionLibraries = "Open Source Frameworks",
    creditsTapLinkHint = "Tap link to view source",
)

private val StringsBn = AppStrings(
    language = AppLanguage.BANGLA,
    appName = "কুরআন টাস্ক",
    preparingDatabase = "অফলাইন ডাটাবেজ প্রস্তুত হচ্ছে...",
    offlineLibraryLabel = "অফলাইন কুরআন লাইব্রেরি",
    surahCountSubtitle = { total -> "${localizeDigits(total.toString(), AppLanguage.BANGLA)}টি সূরা • আল-কুরআনুল কারীম" },
    searchCountSubtitle = { filtered, total ->
        "${localizeDigits(total.toString(), AppLanguage.BANGLA)}টির মধ্যে ${localizeDigits(filtered.toString(), AppLanguage.BANGLA)}টি সূরা"
    },
    searchPlaceholder = "সূরা খুঁজুন (বাংলা, English, العربية বা ১–১১৪)",
    clearSearchDescription = "সার্চ মুছুন",
    closeSearchDescription = "সার্চ বন্ধ করুন",
    searchIconDescription = "অনুসন্ধান",
    allSurahsSectionTitle = "সকল সূরা",
    loadingSurahs = "সূরার তালিকা লোড হচ্ছে...",
    errorLoadTitle = "অফলাইন কুরআন ডাটা লোড করা যায়নি",
    errorDefaultMessage = "অফলাইন ডাটাবেজ থেকে সূরার তালিকা লোড করতে সমস্যা হয়েছে।",
    retry = "আবার চেষ্টা করুন",
    dismissLabel = "বন্ধ করুন",
    noSurahsFound = { query -> "\"$query\"-এর সাথে কোনো সূরা পাওয়া যায়নি" },
    meccan = "মক্কী",
    medinan = "মাদানী",
    ayahCountLabel = { count -> "${localizeDigits(count.toString(), AppLanguage.BANGLA)} আয়াত" },
    reportSectionTitle = "টাস্ক ও পড়ার রিপোর্ট",
    dailyReportTitle = "আজকের রিপোর্ট",
    monthlyReportTitle = "মাসিক রিপোর্ট",
    yearlyReportTitle = "বাৎসরিক রিপোর্ট",
    allTimeReportTitle = "সর্বমোট পড়া",
    periodToggleTodayAndMonth = "আজ ও চলতি মাস",
    periodToggleYearAndAll = "এই বছর ও সর্বমোট",
    recordingDurationLabel = { durationText -> "$durationText ধরে অ্যাপে রেকর্ড হচ্ছে" },
    recordingSinceLabel = { dateText, durationText -> "$durationText ধরে রেকর্ড হচ্ছে (শুরু: $dateText)" },
    recordingStartingToday = "আজ প্রথম দিন রেকর্ড শুরু হয়েছে",
    activeDaysBadge = { days -> "${localizeDigits(days.toString(), AppLanguage.BANGLA)} দিন সক্রিয়" },
    streakBadge = { streak -> "${localizeDigits(streak.toString(), AppLanguage.BANGLA)} দিনের ধারাবাহিকতা" },
    bestStreakLabel = { best -> "সর্বোচ্চ: ${localizeDigits(best.toString(), AppLanguage.BANGLA)} দিন" },
    dailyGoalLabel = { read, goal ->
        val pct = localizeDigits(progressPercentOf(read, goal).toString(), AppLanguage.BANGLA)
        "লক্ষ্য ${localizeDigits(read.toString(), AppLanguage.BANGLA)}/${localizeDigits(goal.toString(), AppLanguage.BANGLA)} ($pct%)"
    },
    overallProgressTitle = "মোট কুরআন অগ্রগতি",
    overallProgressLabel = { read, total, pct ->
        "${localizeDigits(formatWithThousandsCommas(read), AppLanguage.BANGLA)} / ${localizeDigits(formatWithThousandsCommas(total), AppLanguage.BANGLA)} আয়াত ($pct)"
    },
    ayahsReadUnit = "আয়াত",
    trackArabicShort = "আরবি",
    trackBanglaShort = "বাংলা",
    trackEnglishShort = "ইংরেজি",
    trackTafsirShort = "তাফসীর",
    taskBadgePendingLabel = "টাস্ক",
    taskBadgeDoneLabel = "সম্পন্ন",
    lastReadTitle = "সর্বশেষ পড়া",
    continueReadingLabel = "চালিয়ে যান",
    lastReadAyahLabel = { ayahNo -> "আয়াত ${localizeDigits(ayahNo.toString(), AppLanguage.BANGLA)}" },
    openSettingsDescription = "সেটিংস খুলুন",
    openQuranSettingsDescription = "কুরআন ডিসপ্লে ও ট্র্যাকিং সেটিংস",
    navigateBackDescription = "পিছনে যান",
    settingsTitle = "সেটিংস",
    appearanceSectionTitle = "অ্যাপ থিম",
    themeSystemTitle = "সিস্টেম ডিফল্ট",
    themeSystemSubtitle = "ডিভাইসের থিম অনুযায়ী স্বয়ংক্রিয়ভাবে বদলাবে",
    themeLightTitle = "লাইট মোড",
    themeLightSubtitle = "দিনের আলোর জন্য উজ্জ্বল থিম",
    themeDarkTitle = "ডার্ক মোড",
    themeDarkSubtitle = "রাতের আরামদায়ক পাঠের জন্য ডার্ক থিম",
    languageSectionTitle = "অ্যাপ্লিকেশনের ভাষা",
    languageEnglishSubtitle = "Uses system default font",
    languageBanglaSubtitle = "Noto Serif Bengali বাংলা ফন্ট ব্যবহৃত হবে",
    languageArabicSubtitle = "واجهة عربية بخط كايرو واتجاه من اليمين لليسار",
    appInfoSectionTitle = "অফলাইন অ্যাপ তথ্য",
    appInfoDescription = "Android, iOS এবং Desktop-এর জন্য সম্পূর্ণ অফলাইন SQLite-ভিত্তিক কুরআন ও দৈনিক/মাসিক টাস্ক ট্র্যাকার।",
    quranSettingsShortcutTitle = "কুরআন ও ট্র্যাকিং সেটিংস",
    quranSettingsShortcutSubtitle = "আরবি স্ক্রিপ্ট, ফন্ট সাইজ, অনুবাদ, উচ্চারণ এবং হোম ট্র্যাক নিয়ন্ত্রণ",
    loadingSurahContent = "সূরার আয়াত লোড হচ্ছে...",
    errorLoadSurahTitle = "সূরার তথ্য লোড করা যায়নি",
    juzLabel = { juzNo -> "পারা ${localizeDigits(juzNo.toString(), AppLanguage.BANGLA)}" },
    sajdahLabel = "সিজদা",
    markUpToHereDescription = "এই আয়াত পর্যন্ত সম্পূর্ণ চিহ্নিত করুন",
    markWholeSurahTrackDescription = { trackLabel -> "$trackLabel-এর সবগুলো টিক দিন/তুলুন" },
    footnotesTitle = "টীকা",
    quranSettingsTitle = "কুরআন সেটিংস",
    quranPreviewSectionTitle = "লাইভ প্রিভিউ",
    quranScriptSectionTitle = "আরবি স্ক্রিপ্ট ও তাজউইদ",
    scriptUthmaniTitle = "উসমানী (হাফস)",
    scriptUthmaniSubtitle = "স্ট্যান্ডার্ড মাদানী উসমানী ফন্ট • uthmanic_hafs",
    scriptIndopakTitle = "ইন্দোপাক (নাসখ)",
    scriptIndopakSubtitle = "উপমহাদেশীয় নাসখ শৈলী • Scheherazade New",
    quranFontSubsectionLabel = "আরবি ফন্ট",
    fontScheherazadeTitle = "Scheherazade New",
    fontScheherazadeSubtitle = "ইন্দোপাক স্ক্রিপ্টের জন্য উপযোগী • পূর্ণ হরকত সাপোর্ট",
    fontUthmaniHafsTitle = "Uthmanic Hafs (KFGQPC)",
    fontUthmaniHafsSubtitle = "উসমানী মাদানী স্ক্রিপ্টের জন্য উপযোগী",
    wordByWordSectionTitle = "শব্দে শব্দে অর্থ (Word-by-Word)",
    wordByWordSubtitle = "রিডারে প্রতিটি আরবি শব্দের নিচে নির্বাচিত ভাষায় অর্থ দেখাবে।",
    wbwOffLabel = "বন্ধ",
    wbwEnglishLabel = "ইংরেজি (English)",
    wbwBanglaLabel = "বাংলা",
    wbwIndonesianLabel = "ইন্দোনেশিয়ান",
    tajweedColorsTitle = "তাজউইদ কালার হাইলাইট",
    tajweedColorsSubtitle = "আরবি আয়াতে তাজউইদের নিয়ম অনুযায়ী রঙ দেখাবে",
    tajweedUthmaniNote = "তাজউইদ রঙ চালু থাকলে উসমানী বানানে প্রদর্শিত হয়।",
    fontSizesSectionTitle = "লেখার আকার (ফন্ট সাইজ)",
    arabicFontSizeLabel = { sizeSp -> "আরবি ফন্ট: ${localizeDigits(sizeSp.toString(), AppLanguage.BANGLA)} sp" },
    translationFontSizeLabel = { sizeSp -> "অর্থ ও উচ্চারণ: ${localizeDigits(sizeSp.toString(), AppLanguage.BANGLA)} sp" },
    readingTracksSectionTitle = "দৃশ্যমান অনুবাদ ও হোম ট্র্যাকিং",
    readingTracksSubtitle = "এখানে যেগুলো চালু রাখবেন, সূরা রিডার ও হোম স্ক্রিনের টাস্ক/রিপোর্টে শুধু সেগুলোই দেখাবে।",
    showArabicTrackTitle = "আরবি পাঠ",
    showArabicTrackSubtitle = "আরবি আয়াত ও আরবি তিলাওয়াত টিক বক্স দেখাবে",
    showBanglaTrackTitle = "বাংলা অর্থ",
    showBanglaTrackSubtitle = "শাইখ মুজিবুর রহমান • বাংলা পাঠ ট্র্যাক",
    showEnglishTrackTitle = "ইংরেজি অর্থ",
    showEnglishTrackSubtitle = "ইংরেজি অনুবাদ ও ইংরেজি পাঠ ট্র্যাক দেখাবে",
    showTafsirTrackTitle = "বাংলা তাফসীর (যাকারিয়া)",
    showTafsirTrackSubtitle = "ড. আবু বকর যাকারিয়া • তাফসীর প্রিভিউ ও তাফসীর পাঠ ট্র্যাক",
    englishEditionsLabel = "ইংরেজি অনুবাদের এডিশন",
    editionSahihTitle = "Sahih International",
    editionClearQuranTitle = "The Clear Quran",
    showTranslitTrackTitle = "উচ্চারণ (ইংরেজি)",
    showTranslitTrackSubtitle = "ইংরেজি উচ্চারণ দেখাবে (শুধু পড়ার জন্য, এতে কোনো টাস্ক মার্ক থাকবে না)",
    minimumOneTrackHint = "কমপক্ষে একটি পাঠ ট্র্যাক সবসময় চালু থাকতে হবে।",
    dailyGoalSectionTitle = "দৈনিক পাঠের লক্ষ্যমাত্রা",
    dailyGoalValueLabel = { ayahs -> "প্রতিদিন ${localizeDigits(ayahs.toString(), AppLanguage.BANGLA)} আয়াত" },
    resetQuranSettingsLabel = "ডিফল্ট সেটিংস ফিরিয়ে আনুন",
    tafsirEditionTitle = "তাফসীর যাকারিয়া",
    tafsirReadMoreLabel = "পূর্ণ তাফসীর পড়ুন",
    tafsirSheetMarkDoneLabel = "তাফসীর পড়া সম্পন্ন মার্ক করুন",
    tafsirSheetCompletedLabel = "তাফসীর সম্পন্ন হয়েছে",
    homeTabSurahs = "সূরা (১১৪)",
    homeTabJuz = "পারা / জুজ (৩০)",
    homeTabHizb = "হিযব (৬০)",
    juzUnitTitle = { unitNo -> "পারা ${localizeDigits(unitNo.toString(), AppLanguage.BANGLA)}" },
    hizbUnitTitle = { unitNo -> "হিযব ${localizeDigits(unitNo.toString(), AppLanguage.BANGLA)}" },
    surahAyahRangeText = { surahName, start, end ->
        "$surahName ${localizeDigits(start.toString(), AppLanguage.BANGLA)}–${localizeDigits(end.toString(), AppLanguage.BANGLA)}"
    },
    tajweedGuideTitle = "তাজউইদ নিয়ম গাইড",
    tajweedGuideSubtitle = "১৫টি মূল তাজউইদ নিয়ম, রঙ, উদাহরণ এবং কুরআনের আয়াত রেফারেন্স",
    openTajweedGuideDescription = "তাজউইদ নিয়ম গাইড দেখুন",
    tajweedExampleLabel = "উদাহরণ",
    tajweedSampleAyahLabel = "আয়াতে প্রয়োগ",
    tajweedViewAyahLabel = { ref -> "আয়াত $ref দেখুন" },
    searchFullPlaceholder = "সূরা, ২:২৫৫, আরবি, অর্থ বা তাফসীর খুঁজুন...",
    searchScopeAll = "সব",
    searchScopeSurahs = "সূরা",
    searchScopeArabic = "আরবি",
    searchScopeTranslations = "অনুবাদ",
    searchScopeTafsir = "তাফসীর",
    searchSearchingLabel = "অফলাইন কুরআনে অনুসন্ধান হচ্ছে...",
    searchDirectJumpTitle = { surahNo, ayahNo ->
        "সরাসরি যান: ${localizeDigits(surahNo.toString(), AppLanguage.BANGLA)}:${localizeDigits(ayahNo.toString(), AppLanguage.BANGLA)}"
    },
    searchSurahsGroupTitle = { count -> "মিলে যাওয়া সূরা (${localizeDigits(count.toString(), AppLanguage.BANGLA)})" },
    searchArabicGroupTitle = { count -> "আরবি আয়াত (${localizeDigits(count.toString(), AppLanguage.BANGLA)})" },
    searchTranslationsGroupTitle = { count -> "অনুবাদ (${localizeDigits(count.toString(), AppLanguage.BANGLA)})" },
    searchTafsirGroupTitle = { count -> "বাংলা তাফসীর (${localizeDigits(count.toString(), AppLanguage.BANGLA)})" },
    searchMinCharsHint = "আয়াত, অনুবাদ বা তাফসীর খুঁজতে অন্তত ২টি অক্ষর লিখুন।",
    searchNoResults = { query -> "\"$query\"-এর জন্য কোনো সূরা, আয়াত, অর্থ বা তাফসীর পাওয়া যায়নি" },
    pageViewModeTaskAndTranslation = "টাস্ক ও অনুবাদ",
    pageViewModeArabicOnly = "শুধু আরবি",
    pageViewModeBanglaOnly = "শুধু বাংলা",
    pageViewModeEnglishOnly = "শুধু ইংলিশ",
    pageLabel = { pageNo -> "পৃষ্ঠা ${localizeDigits(pageNo.toString(), AppLanguage.BANGLA)}" },
    pageOutOfTotalLabel = { pageNo, total -> "পৃষ্ঠা ${localizeDigits(pageNo.toString(), AppLanguage.BANGLA)} / ${localizeDigits(total.toString(), AppLanguage.BANGLA)}" },
    readerNavigatorTitle = "কুরআন নেভিগেটর",
    readerNavigatorTabSurahs = "সূরা (১১৪)",
    readerNavigatorTabJuz = "পারা / জুয (৩০)",
    readerNavigatorTabPages = "পৃষ্ঠা (৬০৪)",
    previousUnitLabel = "পূর্ববর্তী",
    nextUnitLabel = "পরবর্তী",
    markWholeUnitTrackDescription = { unitName, trackLabel -> "$unitName-এর সকল আয়াত $trackLabel হিসেবে মার্ক করুন" },
    markAllPageAction = { read, total ->
        "সবগুলো মার্ক করুন (${localizeDigits(read.toString(), AppLanguage.BANGLA)}/${localizeDigits(total.toString(), AppLanguage.BANGLA)})"
    },
    allMarkedPageAction = { read, total ->
        "সবগুলো সম্পন্ন (${localizeDigits(read.toString(), AppLanguage.BANGLA)}/${localizeDigits(total.toString(), AppLanguage.BANGLA)})"
    },
    markAllButtonLabel = "মার্ক অল",
    continuedFromAyahLabel = { ayahNo ->
        "চলমান · আয়াত ${localizeDigits(ayahNo.toString(), AppLanguage.BANGLA)}"
    },
    goToPageLabel = "পৃষ্ঠা বাছাই করুন",
    creditsAndLicensesTitle = "ওপেন-সোর্স ক্রেডিট ও লাইসেন্স",
    creditsAndLicensesSubtitle = "কুরআন ডাটাবেজ, অনুবাদক, তাফসীর, ফন্ট ও GPL-3.0 লাইসেন্স",
    creditsSectionLicense = "লাইসেন্স ও সোর্স কোড",
    creditsSectionDatabases = "কুরআন ডাটাবেজ ও মূল উৎস",
    creditsSectionTranslations = "অনুবাদ ও তাফসীর",
    creditsSectionFonts = "ফন্ট ও ক্যালিগ্রাফি",
    creditsSectionLibraries = "ওপেন-সোর্স লাইব্রেরি",
    creditsTapLinkHint = "সোর্স দেখতে লিংকে ট্যাপ করুন",
)

private val StringsAr = AppStrings(
    language = AppLanguage.ARABIC,
    appName = "مهام القرآن",
    preparingDatabase = "جارٍ تجهيز قاعدة البيانات...",
    offlineLibraryLabel = "مكتبة القرآن دون اتصال",
    surahCountSubtitle = { total -> "${localizeDigits(total.toString(), AppLanguage.ARABIC)} سورة • القرآن الكريم" },
    searchCountSubtitle = { filtered, total ->
        "${localizeDigits(filtered.toString(), AppLanguage.ARABIC)} من ${localizeDigits(total.toString(), AppLanguage.ARABIC)} سورة"
    },
    searchPlaceholder = "ابحث عن سورة (العربية، বাংলা، English، أو ١–١١٤)",
    clearSearchDescription = "مسح البحث",
    closeSearchDescription = "إغلاق البحث",
    searchIconDescription = "بحث",
    allSurahsSectionTitle = "جميع السور",
    loadingSurahs = "جارٍ تحميل السور...",
    errorLoadTitle = "تعذر تحميل بيانات القرآن",
    errorDefaultMessage = "حدث خطأ أثناء تحميل قائمة السور من قاعدة البيانات المحلية.",
    retry = "إعادة المحاولة",
    dismissLabel = "إغلاق",
    noSurahsFound = { query -> "لم يتم العثور على سورة مطابقة لـ \"$query\"" },
    meccan = "مكية",
    medinan = "مدنية",
    ayahCountLabel = { count -> "${localizeDigits(count.toString(), AppLanguage.ARABIC)} آيات" },
    reportSectionTitle = "تقرير المهام والقراءة",
    dailyReportTitle = "تقرير اليوم",
    monthlyReportTitle = "التقرير الشهري",
    yearlyReportTitle = "التقرير السنوي",
    allTimeReportTitle = "إجمالي القراءة",
    periodToggleTodayAndMonth = "اليوم والشهر",
    periodToggleYearAndAll = "السنة والكل",
    recordingDurationLabel = { durationText -> "يتم التسجيل منذ $durationText" },
    recordingSinceLabel = { dateText, durationText -> "يتم التسجيل منذ $durationText (البداية: $dateText)" },
    recordingStartingToday = "بدأ التسجيل اليوم",
    activeDaysBadge = { days -> "${localizeDigits(days.toString(), AppLanguage.ARABIC)} يوماً نشطاً" },
    streakBadge = { streak -> "سلسلة ${localizeDigits(streak.toString(), AppLanguage.ARABIC)} أيام" },
    bestStreakLabel = { best -> "الأفضل: ${localizeDigits(best.toString(), AppLanguage.ARABIC)} أيام" },
    dailyGoalLabel = { read, goal ->
        val pct = localizeDigits(progressPercentOf(read, goal).toString(), AppLanguage.ARABIC)
        "الهدف ${localizeDigits(read.toString(), AppLanguage.ARABIC)}/${localizeDigits(goal.toString(), AppLanguage.ARABIC)} ($pct%)"
    },
    overallProgressTitle = "التقدم الإجمالي للقرآن",
    overallProgressLabel = { read, total, pct ->
        "${localizeDigits(formatWithThousandsCommas(read), AppLanguage.ARABIC)} / ${localizeDigits(formatWithThousandsCommas(total), AppLanguage.ARABIC)} آية ($pct)"
    },
    ayahsReadUnit = "آية",
    trackArabicShort = "عربي",
    trackBanglaShort = "بنغالي",
    trackEnglishShort = "إنجليزي",
    trackTafsirShort = "تفسير",
    taskBadgePendingLabel = "مهمة",
    taskBadgeDoneLabel = "تم",
    lastReadTitle = "آخر قراءة",
    continueReadingLabel = "متابعة",
    lastReadAyahLabel = { ayahNo -> "آية ${localizeDigits(ayahNo.toString(), AppLanguage.ARABIC)}" },
    openSettingsDescription = "فتح الإعدادات",
    openQuranSettingsDescription = "إعدادات المصحف والمتابعة",
    navigateBackDescription = "رجوع",
    settingsTitle = "الإعدادات",
    appearanceSectionTitle = "المظهر",
    themeSystemTitle = "افتراضي النظام",
    themeSystemSubtitle = "يتبع مظهر الجهاز تلقائياً",
    themeLightTitle = "الوضع الفاتح",
    themeLightSubtitle = "مظهر مشرق للقراءة النهارية",
    themeDarkTitle = "الوضع الداكن",
    themeDarkSubtitle = "مظهر مريح للقراءة الليلية",
    languageSectionTitle = "لغة التطبيق",
    languageEnglishSubtitle = "Uses system default font",
    languageBanglaSubtitle = "বাংলা ইউআই ও লি আদর নৈঋত ফন্ট",
    languageArabicSubtitle = "يستخدم خط القاهرة واتجاه من اليمين إلى اليسار",
    appInfoSectionTitle = "حول المكتبة المحلية",
    appInfoDescription = "تطبيق يعمل بالكامل دون إنترنت مع قاعدة بيانات SQLite مدمجة لمتابعة القراءة اليومية والشهرية.",
    quranSettingsShortcutTitle = "إعدادات القراءة والتتبع",
    quranSettingsShortcutSubtitle = "الخط العربي، حجم الخط، الترجمات، ومسارات التتبع بالرئيسية",
    loadingSurahContent = "جارٍ تحميل آيات السورة...",
    errorLoadSurahTitle = "تعذر تحميل محتوى السورة",
    juzLabel = { juzNo -> "الجزء ${localizeDigits(juzNo.toString(), AppLanguage.ARABIC)}" },
    sajdahLabel = "سجدة",
    markUpToHereDescription = "تحديد القراءة حتى هذه الآية",
    markWholeSurahTrackDescription = { trackLabel -> "تحديد الكل لمسار $trackLabel" },
    footnotesTitle = "الحواشي",
    quranSettingsTitle = "إعدادات القرآن",
    quranPreviewSectionTitle = "معاينة مباشرة",
    quranScriptSectionTitle = "الرسم العربي والتجويد",
    scriptUthmaniTitle = "الرسم العثماني (حفص)",
    scriptUthmaniSubtitle = "الخط العثماني القياسي • uthmanic_hafs",
    scriptIndopakTitle = "الرسم الهندي (نسخ)",
    scriptIndopakSubtitle = "خط النسخ الواضح • Scheherazade New",
    quranFontSubsectionLabel = "الخط العربي",
    fontScheherazadeTitle = "Scheherazade New",
    fontScheherazadeSubtitle = "مناسب للرسم الهندي • دعم كامل لجميع العلامات",
    fontUthmaniHafsTitle = "Uthmanic Hafs (KFGQPC)",
    fontUthmaniHafsSubtitle = "مناسب للرسم العثماني المديني",
    wordByWordSectionTitle = "معاني الكلمات (كلمة بكلمة)",
    wordByWordSubtitle = "عرض معنى كل كلمة أسفل الكلمة العربية أثناء القراءة.",
    wbwOffLabel = "إيقاف",
    wbwEnglishLabel = "الإنجليزية",
    wbwBanglaLabel = "البنغالية",
    wbwIndonesianLabel = "الإندونيسية",
    tajweedColorsTitle = "ألوان أحكام التجويد",
    tajweedColorsSubtitle = "تمييز أحكام التجويد بالألوان داخل الآيات",
    tajweedUthmaniNote = "تظهر ألوان التجويد بالرسم العثماني عند تفعيلها.",
    fontSizesSectionTitle = "حجم الخط",
    arabicFontSizeLabel = { sizeSp -> "النص العربي: ${localizeDigits(sizeSp.toString(), AppLanguage.ARABIC)} sp" },
    translationFontSizeLabel = { sizeSp -> "الترجمة والنطق: ${localizeDigits(sizeSp.toString(), AppLanguage.ARABIC)} sp" },
    readingTracksSectionTitle = "المحتوى المعروض ومسارات التتبع",
    readingTracksSubtitle = "المسارات المفعلة هنا فقط هي التي تظهر في القارئ وفي تقارير الصفحة الرئيسية.",
    showArabicTrackTitle = "النص العربي",
    showArabicTrackSubtitle = "عرض النص العربي وخانة تتبع التلاوة",
    showBanglaTrackTitle = "الترجمة البنغالية",
    showBanglaTrackSubtitle = "شايخ مجيب الرحمن • مسار القراءة البنغالية",
    showEnglishTrackTitle = "الترجمة الإنجليزية",
    showEnglishTrackSubtitle = "عرض الترجمة الإنجليزية ومسار القراءة الإنجليزية",
    showTafsirTrackTitle = "التفسير البنغالي (زكريا)",
    showTafsirTrackSubtitle = "د. أبو بكر زكريا • عرض التفسير ومسار القراءة",
    englishEditionsLabel = "نسخ الترجمة الإنجليزية",
    editionSahihTitle = "صحيح إنترناشونال (Sahih International)",
    editionClearQuranTitle = "القرآن الواضح (The Clear Quran)",
    showTranslitTrackTitle = "النطق اللاتيني (Transliteration)",
    showTranslitTrackSubtitle = "دليل النطق الإنجليزي (للقراءة فقط دون خانة مهمة)",
    minimumOneTrackHint = "يجب إبقاء مسار قراءة واحد مفعلاً على الأقل.",
    dailyGoalSectionTitle = "الهدف اليومي للقراءة",
    dailyGoalValueLabel = { ayahs -> "${localizeDigits(ayahs.toString(), AppLanguage.ARABIC)} آية / يوم" },
    resetQuranSettingsLabel = "استعادة الإعدادات الافتراضية",
    tafsirEditionTitle = "تفسير زكريا (البنغالي)",
    tafsirReadMoreLabel = "قراءة التفسير كاملاً",
    tafsirSheetMarkDoneLabel = "تحديد التفسير كمقروء",
    tafsirSheetCompletedLabel = "تمت قراءة التفسير",
    homeTabSurahs = "السور (١١٤)",
    homeTabJuz = "الأجزاء (٣٠)",
    homeTabHizb = "الأحزاب (٦٠)",
    juzUnitTitle = { unitNo -> "الجزء ${localizeDigits(unitNo.toString(), AppLanguage.ARABIC)}" },
    hizbUnitTitle = { unitNo -> "الحزب ${localizeDigits(unitNo.toString(), AppLanguage.ARABIC)}" },
    surahAyahRangeText = { surahName, start, end ->
        "$surahName ${localizeDigits(start.toString(), AppLanguage.ARABIC)}–${localizeDigits(end.toString(), AppLanguage.ARABIC)}"
    },
    tajweedGuideTitle = "دليل أحكام التجويد",
    tajweedGuideSubtitle = "١٥ حكماً أساسياً بألوانها وأمثلتها ومراجعها من القرآن",
    openTajweedGuideDescription = "فتح دليل أحكام التجويد",
    tajweedExampleLabel = "مثال",
    tajweedSampleAyahLabel = "في الآية",
    tajweedViewAyahLabel = { ref -> "فتح $ref" },
    searchFullPlaceholder = "ابحث عن سورة، ٢:٢٥٥، نص عربي، ترجمة، أو تفسير...",
    searchScopeAll = "الكل",
    searchScopeSurahs = "السور",
    searchScopeArabic = "العربية",
    searchScopeTranslations = "الترجمات",
    searchScopeTafsir = "التفسير",
    searchSearchingLabel = "جارٍ البحث في القرآن محلياً...",
    searchDirectJumpTitle = { surahNo, ayahNo ->
        "انتقال مباشر إلى ${localizeDigits(surahNo.toString(), AppLanguage.ARABIC)}:${localizeDigits(ayahNo.toString(), AppLanguage.ARABIC)}"
    },
    searchSurahsGroupTitle = { count -> "السور المطابقة (${localizeDigits(count.toString(), AppLanguage.ARABIC)})" },
    searchArabicGroupTitle = { count -> "النص العربي (${localizeDigits(count.toString(), AppLanguage.ARABIC)})" },
    searchTranslationsGroupTitle = { count -> "الترجمات (${localizeDigits(count.toString(), AppLanguage.ARABIC)})" },
    searchTafsirGroupTitle = { count -> "التفسير البنغالي (${localizeDigits(count.toString(), AppLanguage.ARABIC)})" },
    searchMinCharsHint = "أدخل حرفين على الأقل للبحث في الآيات أو الترجمات أو التفسير.",
    searchNoResults = { query -> "لم يتم العثور على نتائج مطابقة لـ \"$query\"" },
    pageViewModeTaskAndTranslation = "المهام والترجمة",
    pageViewModeArabicOnly = "عربي فقط",
    pageViewModeBanglaOnly = "بنغالي فقط",
    pageViewModeEnglishOnly = "إنجليزي فقط",
    pageLabel = { pageNo -> "صفحة ${localizeDigits(pageNo.toString(), AppLanguage.ARABIC)}" },
    pageOutOfTotalLabel = { pageNo, total -> "صفحة ${localizeDigits(pageNo.toString(), AppLanguage.ARABIC)} من ${localizeDigits(total.toString(), AppLanguage.ARABIC)}" },
    readerNavigatorTitle = "فهرس القرآن",
    readerNavigatorTabSurahs = "السور (١١٤)",
    readerNavigatorTabJuz = "الأجزاء (٣٠)",
    readerNavigatorTabPages = "الصفحات (٦٠٤)",
    previousUnitLabel = "السابق",
    nextUnitLabel = "التالي",
    markWholeUnitTrackDescription = { unitName, trackLabel -> "تحديد الكل في $unitName لمسار $trackLabel" },
    markAllPageAction = { read, total ->
        "تحديد الكل (${localizeDigits(read.toString(), AppLanguage.ARABIC)}/${localizeDigits(total.toString(), AppLanguage.ARABIC)})"
    },
    allMarkedPageAction = { read, total ->
        "تم تحديد الكل (${localizeDigits(read.toString(), AppLanguage.ARABIC)}/${localizeDigits(total.toString(), AppLanguage.ARABIC)})"
    },
    markAllButtonLabel = "تحديد الكل",
    continuedFromAyahLabel = { ayahNo ->
        "متابعة · آية ${localizeDigits(ayahNo.toString(), AppLanguage.ARABIC)}"
    },
    goToPageLabel = "اختر صفحة",
    creditsAndLicensesTitle = "التراخيص والمصادر المفتوحة",
    creditsAndLicensesSubtitle = "مصادر بيانات القرآن والترجمات والتفسير والخطوط ورخصة GPL-3.0",
    creditsSectionLicense = "الرخصة والشفرة المصدرية",
    creditsSectionDatabases = "قواعد البيانات والمصادر الأساسية",
    creditsSectionTranslations = "الترجمات والتفسير",
    creditsSectionFonts = "الخطوط والزخارف",
    creditsSectionLibraries = "المكتبات مفتوحة المصدر",
    creditsTapLinkHint = "اضغط على الرابط لعرض المصدر",
)

fun stringsForLanguage(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ENGLISH -> StringsEn
    AppLanguage.BANGLA -> StringsBn
    AppLanguage.ARABIC -> StringsAr
}

val LocalAppStrings = staticCompositionLocalOf { StringsEn }
