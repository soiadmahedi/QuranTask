package com.soiadmahedi.qurantask.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soiadmahedi.qurantask.data.repository.AppPreferencesRepository
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.domain.model.AppSettings
import com.soiadmahedi.qurantask.domain.model.AppThemeMode
import com.soiadmahedi.qurantask.domain.model.QuranArabicFont
import com.soiadmahedi.qurantask.domain.model.QuranArabicScript
import com.soiadmahedi.qurantask.domain.model.QuranEditionIds
import com.soiadmahedi.qurantask.domain.model.QuranSettings
import com.soiadmahedi.qurantask.domain.model.ReadingTrack
import com.soiadmahedi.qurantask.domain.model.WordByWordLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Manages persisted application preferences (`AppSettings`) and Quran reader/tracking settings (`QuranSettings`).
 */
class AppSettingsViewModel(
    private val repository: AppPreferencesRepository = AppPreferencesRepository(),
) : ViewModel() {

    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _quranSettings = MutableStateFlow(QuranSettings())
    val quranSettings: StateFlow<QuranSettings> = _quranSettings.asStateFlow()

    private val saveQuranMutex = Mutex()

    init {
        viewModelScope.launch {
            runCatching { repository.loadSettings() }
                .onSuccess { loaded -> _settings.value = loaded }
        }
        viewModelScope.launch {
            runCatching { repository.loadQuranSettings() }
                .onSuccess { loaded -> _quranSettings.value = loaded }
        }
    }

    fun setThemeMode(themeMode: AppThemeMode) {
        _settings.update { it.copy(themeMode = themeMode) }
        viewModelScope.launch {
            runCatching { repository.saveThemeMode(themeMode) }
        }
    }

    fun setLanguage(language: AppLanguage) {
        _settings.update { it.copy(language = language) }
        viewModelScope.launch {
            runCatching { repository.saveLanguage(language) }
        }
    }

    fun setArabicScript(script: QuranArabicScript) {
        updateQuranSettings {
            it.copy(
                arabicScript = script,
                arabicFont = script.defaultFont,
            )
        }
    }

    fun setArabicFont(font: QuranArabicFont) {
        updateQuranSettings { it.copy(arabicFont = font) }
    }

    fun setWordByWordLanguage(language: WordByWordLanguage) {
        updateQuranSettings { it.copy(wordByWordLanguage = language) }
    }

    fun setShowTajweedColors(enabled: Boolean) {
        updateQuranSettings { it.copy(showTajweedColors = enabled) }
    }

    fun setArabicFontSize(sizeSp: Float) {
        val clamped = sizeSp.coerceIn(QuranSettings.MIN_ARABIC_FONT_SIZE, QuranSettings.MAX_ARABIC_FONT_SIZE)
        updateQuranSettings { it.copy(arabicFontSizeSp = clamped) }
    }

    fun setTranslationFontSize(sizeSp: Float) {
        val clamped = sizeSp.coerceIn(
            QuranSettings.MIN_TRANSLATION_FONT_SIZE,
            QuranSettings.MAX_TRANSLATION_FONT_SIZE,
        )
        updateQuranSettings { it.copy(translationFontSizeSp = clamped) }
    }

    fun setTrackEnabled(track: ReadingTrack, enabled: Boolean) {
        updateQuranSettings { current ->
            if (!enabled && !current.canDisableTrack(track)) {
                current
            } else {
                when (track) {
                    ReadingTrack.ARABIC -> current.copy(showArabic = enabled)
                    ReadingTrack.BANGLA -> current.copy(showBanglaTranslation = enabled)
                    ReadingTrack.ENGLISH -> {
                        val editions = if (enabled && current.enabledEnglishEditions.isEmpty()) {
                            setOf(QuranEditionIds.ENGLISH_SAHIH_INTERNATIONAL)
                        } else {
                            current.enabledEnglishEditions
                        }
                        current.copy(
                            showEnglishTranslation = enabled,
                            enabledEnglishEditions = editions,
                        )
                    }
                    ReadingTrack.TAFSIR -> current.copy(showTafsir = enabled)
                }
            }
        }
    }

    fun setShowTransliteration(enabled: Boolean) {
        updateQuranSettings { it.copy(showTransliteration = enabled) }
    }

    fun setEnglishEditionEnabled(editionId: String, enabled: Boolean) {
        if (editionId !in QuranEditionIds.ALL_ENGLISH_TRANSLATIONS) return
        updateQuranSettings { current ->
            val nextSet = if (enabled) {
                current.enabledEnglishEditions + editionId
            } else {
                current.enabledEnglishEditions - editionId
            }

            if (nextSet.isEmpty()) {
                if (current.canDisableTrack(ReadingTrack.ENGLISH)) {
                    current.copy(showEnglishTranslation = false)
                } else {
                    current
                }
            } else {
                current.copy(
                    showEnglishTranslation = true,
                    enabledEnglishEditions = nextSet,
                )
            }
        }
    }

    fun setDailyGoalAyahs(goal: Int) {
        val clamped = goal.coerceIn(QuranSettings.MIN_DAILY_GOAL, QuranSettings.MAX_DAILY_GOAL)
        updateQuranSettings { it.copy(dailyGoalAyahs = clamped) }
    }

    fun resetQuranDefaults() {
        updateQuranSettings { QuranSettings() }
    }

    private fun updateQuranSettings(transform: (QuranSettings) -> QuranSettings) {
        _quranSettings.update(transform)
        viewModelScope.launch {
            saveQuranMutex.withLock {
                val latest = _quranSettings.value
                runCatching { repository.saveQuranSettings(latest) }
            }
        }
    }
}
