package com.soiadmahedi.qurantask.data.repository

import androidx.sqlite.SQLiteConnection
import com.soiadmahedi.qurantask.core.database.UserDatabase
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.domain.model.AppSettings
import com.soiadmahedi.qurantask.domain.model.AppThemeMode
import com.soiadmahedi.qurantask.domain.model.QuranArabicFont
import com.soiadmahedi.qurantask.domain.model.QuranArabicScript
import com.soiadmahedi.qurantask.domain.model.QuranEditionIds
import com.soiadmahedi.qurantask.domain.model.QuranSettings
import com.soiadmahedi.qurantask.domain.model.ReadingReportSummary
import com.soiadmahedi.qurantask.domain.model.WordByWordLanguage

/**
 * Persists and loads offline user preferences (`AppSettings` & `QuranSettings`) from `user_data.db`.
 */
class AppPreferencesRepository {

    suspend fun loadSettings(): AppSettings = UserDatabase.withConnection { conn ->
        val prefs = readAllPreferences(conn)
        AppSettings(
            themeMode = AppThemeMode.fromStorageKey(prefs[KEY_THEME_MODE]),
            language = AppLanguage.fromCode(prefs[KEY_APP_LANGUAGE]),
        )
    }

    suspend fun saveThemeMode(themeMode: AppThemeMode) {
        upsertPreference(KEY_THEME_MODE, themeMode.storageKey)
    }

    suspend fun saveLanguage(language: AppLanguage) {
        upsertPreference(KEY_APP_LANGUAGE, language.code)
    }

    suspend fun loadQuranSettings(): QuranSettings = UserDatabase.withConnection { conn ->
        readQuranSettings(conn)
    }

    suspend fun saveQuranSettings(settings: QuranSettings) {
        UserDatabase.withConnection { conn ->
            writeQuranSettings(conn, settings)
        }
        ReadingProgressEvents.notifyChanged()
    }

    private suspend fun upsertPreference(key: String, value: String) {
        UserDatabase.withConnection { conn ->
            upsertPreference(conn, key, value)
        }
    }

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_APP_LANGUAGE = "app_language"

        private const val KEY_QURAN_ARABIC_SCRIPT = "quran_arabic_script"
        private const val KEY_QURAN_ARABIC_FONT = "quran_arabic_font"
        private const val KEY_QURAN_SHOW_TAJWEED = "quran_show_tajweed"
        private const val KEY_QURAN_WBW_LANGUAGE = "quran_wbw_language"
        private const val KEY_QURAN_ARABIC_FONT_SIZE = "quran_arabic_font_size"
        private const val KEY_QURAN_TRANSLATION_FONT_SIZE = "quran_translation_font_size"
        private const val KEY_QURAN_SHOW_ARABIC = "quran_show_arabic"
        private const val KEY_QURAN_SHOW_BANGLA = "quran_show_bangla"
        private const val KEY_QURAN_SHOW_ENGLISH = "quran_show_english"
        private const val KEY_QURAN_SHOW_TAFSIR = "quran_show_tafsir"
        private const val KEY_QURAN_SHOW_TRANSLITERATION = "quran_show_transliteration"
        private const val KEY_QURAN_ENGLISH_EDITIONS = "quran_english_editions"
        private const val KEY_DAILY_GOAL_AYAHS = "daily_goal_ayahs"

        fun readQuranSettings(conn: SQLiteConnection): QuranSettings {
            val prefs = readAllPreferences(conn)
            val parsedEnglishEditions = prefs[KEY_QURAN_ENGLISH_EDITIONS]
                ?.split(',')
                ?.map { it.trim() }
                ?.filter { it in QuranEditionIds.ALL_ENGLISH_TRANSLATIONS }
                ?.toSet()
                ?.ifEmpty { setOf(QuranEditionIds.ENGLISH_SAHIH_INTERNATIONAL) }
                ?: setOf(QuranEditionIds.ENGLISH_SAHIH_INTERNATIONAL)

            val arabicSize = prefs[KEY_QURAN_ARABIC_FONT_SIZE]?.toFloatOrNull()
                ?.coerceIn(QuranSettings.MIN_ARABIC_FONT_SIZE, QuranSettings.MAX_ARABIC_FONT_SIZE)
                ?: QuranSettings.DEFAULT_ARABIC_FONT_SIZE

            val translationSize = prefs[KEY_QURAN_TRANSLATION_FONT_SIZE]?.toFloatOrNull()
                ?.coerceIn(QuranSettings.MIN_TRANSLATION_FONT_SIZE, QuranSettings.MAX_TRANSLATION_FONT_SIZE)
                ?: QuranSettings.DEFAULT_TRANSLATION_FONT_SIZE

            val dailyGoal = prefs[KEY_DAILY_GOAL_AYAHS]?.toIntOrNull()
                ?.coerceIn(QuranSettings.MIN_DAILY_GOAL, QuranSettings.MAX_DAILY_GOAL)
                ?: ReadingReportSummary.DEFAULT_DAILY_GOAL_AYAHS

            val script = QuranArabicScript.fromStorageKey(prefs[KEY_QURAN_ARABIC_SCRIPT])
            val font = prefs[KEY_QURAN_ARABIC_FONT]?.let { QuranArabicFont.fromStorageKey(it) }
                ?: script.defaultFont

            val loaded = QuranSettings(
                arabicScript = script,
                arabicFont = font,
                showTajweedColors = prefs[KEY_QURAN_SHOW_TAJWEED]?.toBooleanStrictOrNull() ?: false,
                wordByWordLanguage = WordByWordLanguage.fromStorageKey(prefs[KEY_QURAN_WBW_LANGUAGE]),
                arabicFontSizeSp = arabicSize,
                translationFontSizeSp = translationSize,
                showArabic = prefs[KEY_QURAN_SHOW_ARABIC]?.toBooleanStrictOrNull() ?: true,
                showBanglaTranslation = prefs[KEY_QURAN_SHOW_BANGLA]?.toBooleanStrictOrNull() ?: true,
                showEnglishTranslation = prefs[KEY_QURAN_SHOW_ENGLISH]?.toBooleanStrictOrNull() ?: true,
                showTafsir = prefs[KEY_QURAN_SHOW_TAFSIR]?.toBooleanStrictOrNull() ?: true,
                showTransliteration = prefs[KEY_QURAN_SHOW_TRANSLITERATION]?.toBooleanStrictOrNull() ?: false,
                enabledEnglishEditions = parsedEnglishEditions,
                dailyGoalAyahs = dailyGoal,
            )

            return if (loaded.enabledTracks.isEmpty()) {
                loaded.copy(showArabic = true)
            } else {
                loaded
            }
        }

        fun writeQuranSettings(conn: SQLiteConnection, settings: QuranSettings) {
            val safeSettings = if (settings.enabledTracks.isEmpty()) {
                settings.copy(showArabic = true)
            } else {
                settings
            }
            val safeEnglishEditions = safeSettings.enabledEnglishEditions
                .filter { it in QuranEditionIds.ALL_ENGLISH_TRANSLATIONS }
                .ifEmpty { listOf(QuranEditionIds.ENGLISH_SAHIH_INTERNATIONAL) }

            val pairs = listOf(
                KEY_QURAN_ARABIC_SCRIPT to safeSettings.arabicScript.storageKey,
                KEY_QURAN_ARABIC_FONT to safeSettings.arabicFont.storageKey,
                KEY_QURAN_SHOW_TAJWEED to safeSettings.showTajweedColors.toString(),
                KEY_QURAN_WBW_LANGUAGE to safeSettings.wordByWordLanguage.storageKey,
                KEY_QURAN_ARABIC_FONT_SIZE to safeSettings.arabicFontSizeSp
                    .coerceIn(QuranSettings.MIN_ARABIC_FONT_SIZE, QuranSettings.MAX_ARABIC_FONT_SIZE)
                    .toString(),
                KEY_QURAN_TRANSLATION_FONT_SIZE to safeSettings.translationFontSizeSp
                    .coerceIn(QuranSettings.MIN_TRANSLATION_FONT_SIZE, QuranSettings.MAX_TRANSLATION_FONT_SIZE)
                    .toString(),
                KEY_QURAN_SHOW_ARABIC to safeSettings.showArabic.toString(),
                KEY_QURAN_SHOW_BANGLA to safeSettings.showBanglaTranslation.toString(),
                KEY_QURAN_SHOW_ENGLISH to safeSettings.showEnglishTranslation.toString(),
                KEY_QURAN_SHOW_TAFSIR to safeSettings.showTafsir.toString(),
                KEY_QURAN_SHOW_TRANSLITERATION to safeSettings.showTransliteration.toString(),
                KEY_QURAN_ENGLISH_EDITIONS to safeEnglishEditions.joinToString(","),
                KEY_DAILY_GOAL_AYAHS to safeSettings.dailyGoalAyahs
                    .coerceIn(QuranSettings.MIN_DAILY_GOAL, QuranSettings.MAX_DAILY_GOAL)
                    .toString(),
            )

            UserDatabase.executeSql(conn, "BEGIN IMMEDIATE")
            var committed = false
            try {
                for ((k, v) in pairs) {
                    upsertPreference(conn, k, v)
                }
                UserDatabase.executeSql(conn, "COMMIT")
                committed = true
            } finally {
                if (!committed) {
                    runCatching { UserDatabase.executeSql(conn, "ROLLBACK") }
                }
            }
        }

        private fun readAllPreferences(conn: SQLiteConnection): Map<String, String> {
            val stmt = conn.prepare("SELECT key, value FROM app_preferences")
            val result = mutableMapOf<String, String>()
            try {
                while (stmt.step()) {
                    result[stmt.getText(0)] = stmt.getText(1)
                }
            } finally {
                stmt.close()
            }
            return result
        }

        private fun upsertPreference(conn: SQLiteConnection, key: String, value: String) {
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
    }
}
