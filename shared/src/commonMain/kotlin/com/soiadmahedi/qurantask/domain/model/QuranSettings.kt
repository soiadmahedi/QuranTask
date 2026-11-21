package com.soiadmahedi.qurantask.domain.model

/**
 * Bundled Arabic Quran typefaces aligned with script orthographies.
 */
enum class QuranArabicFont(val storageKey: String) {
    SCHEHERAZADE_NEW("scheherazade_new"),
    UTHMANIC_HAFS("uthmanic_hafs"),
    ;

    companion object {
        fun fromStorageKey(key: String?): QuranArabicFont =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: SCHEHERAZADE_NEW
    }
}

/**
 * Unicode Arabic Quran script variants supported by `quran_core.db` and bundled fonts.
 */
enum class QuranArabicScript(
    val scriptId: Int,
    val storageKey: String,
    val defaultFont: QuranArabicFont,
) {
    INDOPAK(
        scriptId = 4,
        storageKey = "indopak",
        defaultFont = QuranArabicFont.SCHEHERAZADE_NEW,
    ),
    UTHMANI(
        scriptId = 1,
        storageKey = "uthmani",
        defaultFont = QuranArabicFont.UTHMANIC_HAFS,
    ),
    ;

    companion object {
        fun fromStorageKey(key: String?): QuranArabicScript =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: INDOPAK
    }
}

/**
 * Word-by-word interlinear translation language options from `quran_extras.db`.
 */
enum class WordByWordLanguage(val storageKey: String) {
    OFF("off"),
    ENGLISH("en"),
    BANGLA("bn"),
    INDONESIAN("in"),
    ;

    companion object {
        fun fromStorageKey(key: String?): WordByWordLanguage =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: ENGLISH
    }
}

/**
 * Offline edition identifiers stored in `quran_extras.db`.
 */
object QuranEditionIds {
    const val BANGLA_MUJIBUR_RAHMAN = "bn_mujibur-rahman"
    const val ENGLISH_SAHIH_INTERNATIONAL = "en_saheeh_v1_1_1"
    const val ENGLISH_THE_CLEAR_QURAN = "en_the_clear_quran"
    const val ENGLISH_TRANSLITERATION = "en_transliteration"
    const val BANGLA_ZAKARIA_TAFSIR = "bn_zakaria_tafsir"

    val ALL_ENGLISH_TRANSLATIONS: List<String> = listOf(
        ENGLISH_SAHIH_INTERNATIONAL,
        ENGLISH_THE_CLEAR_QURAN,
    )
}

/**
 * User-configurable Quran reading & task-tracking preferences persisted in `user_data.db`.
 * Note: `showTransliteration` and `wordByWordLanguage` are reading aids and do not create
 * separate task checkboxes or Home progress tracks.
 */
data class QuranSettings(
    val arabicScript: QuranArabicScript = QuranArabicScript.INDOPAK,
    val arabicFont: QuranArabicFont = QuranArabicFont.SCHEHERAZADE_NEW,
    val showTajweedColors: Boolean = false,
    val wordByWordLanguage: WordByWordLanguage = WordByWordLanguage.ENGLISH,
    val arabicFontSizeSp: Float = DEFAULT_ARABIC_FONT_SIZE,
    val translationFontSizeSp: Float = DEFAULT_TRANSLATION_FONT_SIZE,
    val showArabic: Boolean = true,
    val showBanglaTranslation: Boolean = true,
    val showEnglishTranslation: Boolean = true,
    val showTafsir: Boolean = true,
    val showTransliteration: Boolean = false,
    val enabledEnglishEditions: Set<String> = setOf(QuranEditionIds.ENGLISH_SAHIH_INTERNATIONAL),
    val dailyGoalAyahs: Int = ReadingReportSummary.DEFAULT_DAILY_GOAL_AYAHS,
) {
    val isEnglishEffectivelyEnabled: Boolean
        get() = showEnglishTranslation && enabledEnglishEditions.isNotEmpty()

    /**
     * Ordered list of active reading task tracks visible on both Home Dashboard and Surah Reader.
     */
    val enabledTracks: List<ReadingTrack>
        get() = buildList {
            if (showArabic) add(ReadingTrack.ARABIC)
            if (showBanglaTranslation) add(ReadingTrack.BANGLA)
            if (isEnglishEffectivelyEnabled) add(ReadingTrack.ENGLISH)
            if (showTafsir) add(ReadingTrack.TAFSIR)
        }

    fun isTrackEnabled(track: ReadingTrack): Boolean = when (track) {
        ReadingTrack.ARABIC -> showArabic
        ReadingTrack.BANGLA -> showBanglaTranslation
        ReadingTrack.ENGLISH -> isEnglishEffectivelyEnabled
        ReadingTrack.TAFSIR -> showTafsir
    }

    /**
     * Prevents turning off the last remaining active track so Reader & Home always have a track.
     */
    fun canDisableTrack(track: ReadingTrack): Boolean {
        val current = enabledTracks
        return current.size > 1 || track !in current
    }

    companion object {
        const val MIN_ARABIC_FONT_SIZE = 20f
        const val MAX_ARABIC_FONT_SIZE = 44f
        const val DEFAULT_ARABIC_FONT_SIZE = 28f

        const val MIN_TRANSLATION_FONT_SIZE = 12f
        const val MAX_TRANSLATION_FONT_SIZE = 24f
        const val DEFAULT_TRANSLATION_FONT_SIZE = 15f

        const val MIN_DAILY_GOAL = 1
        const val MAX_DAILY_GOAL = 200
    }
}
