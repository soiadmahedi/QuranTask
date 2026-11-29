package com.soiadmahedi.qurantask

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.domain.model.AppSettings
import com.soiadmahedi.qurantask.domain.model.AppThemeMode
import com.soiadmahedi.qurantask.domain.model.QuranArabicFont
import com.soiadmahedi.qurantask.domain.model.QuranArabicScript
import com.soiadmahedi.qurantask.domain.model.QuranEditionIds
import com.soiadmahedi.qurantask.domain.model.QuranSettings
import com.soiadmahedi.qurantask.domain.model.ReadingTrack
import com.soiadmahedi.qurantask.domain.model.SurahSummary
import com.soiadmahedi.qurantask.domain.model.WordByWordLanguage
import com.soiadmahedi.qurantask.domain.model.JuzMeta
import com.soiadmahedi.qurantask.domain.model.MushafPageSummary
import com.soiadmahedi.qurantask.ui.home.HomeScreen
import com.soiadmahedi.qurantask.ui.i18n.LocalAppStrings
import com.soiadmahedi.qurantask.ui.i18n.stringsForLanguage
import com.soiadmahedi.qurantask.ui.reader.ReaderContentTarget
import com.soiadmahedi.qurantask.ui.reader.SurahReaderScreen
import com.soiadmahedi.qurantask.ui.reader.TajweedGuideScreen
import com.soiadmahedi.qurantask.ui.settings.AppSettingsViewModel
import com.soiadmahedi.qurantask.ui.settings.OpenSourceCreditsScreen
import com.soiadmahedi.qurantask.ui.settings.QuranSettingsScreen
import com.soiadmahedi.qurantask.ui.settings.SettingsScreen
import com.soiadmahedi.qurantask.ui.theme.quranTaskColorScheme
import com.soiadmahedi.qurantask.ui.theme.quranTaskTypography
import com.soiadmahedi.qurantask.ui.theme.rememberQuranFontFamilies

private sealed interface AppRoute {
    data object Splash : AppRoute
    data object Home : AppRoute
    data object Settings : AppRoute
    data class QuranReader(
        val target: ReaderContentTarget,
        val initialAyahNumber: Int? = null,
    ) : AppRoute
    data class QuranSettingsRoute(val returnRoute: AppRoute) : AppRoute
    data class TajweedGuideRoute(val returnRoute: AppRoute) : AppRoute
    data class CreditsRoute(val returnRoute: AppRoute) : AppRoute
}

@Composable
@Preview
fun App(
    showSplash: Boolean = true,
    onDarkThemeChanged: (Boolean) -> Unit = {},
) {
    val isPreview = LocalInspectionMode.current
    val systemIsDark = isSystemInDarkTheme()
    val fonts = rememberQuranFontFamilies()

    var currentRoute by remember {
        mutableStateOf<AppRoute>(if (showSplash) AppRoute.Splash else AppRoute.Home)
    }
    var cachedSurahsByNo by remember { mutableStateOf<Map<Int, SurahSummary>>(emptyMap()) }

    val settings: AppSettings
    val quranSettings: QuranSettings
    val onSelectThemeMode: (AppThemeMode) -> Unit
    val onSelectLanguage: (AppLanguage) -> Unit
    val onSelectArabicScript: (QuranArabicScript) -> Unit
    val onSelectArabicFont: (QuranArabicFont) -> Unit
    val onSelectWordByWordLanguage: (WordByWordLanguage) -> Unit
    val onSetShowTajweed: (Boolean) -> Unit
    val onSetArabicFontSize: (Float) -> Unit
    val onSetTranslationFontSize: (Float) -> Unit
    val onSetTrackEnabled: (ReadingTrack, Boolean) -> Unit
    val onSetEnglishEditionEnabled: (String, Boolean) -> Unit
    val onSetShowTransliteration: (Boolean) -> Unit
    val onSetDailyGoalAyahs: (Int) -> Unit
    val onResetQuranDefaults: () -> Unit

    if (isPreview) {
        var previewSettings by remember { mutableStateOf(AppSettings()) }
        var previewQuranSettings by remember { mutableStateOf(QuranSettings()) }
        settings = previewSettings
        quranSettings = previewQuranSettings
        onSelectThemeMode = { previewSettings = previewSettings.copy(themeMode = it) }
        onSelectLanguage = { previewSettings = previewSettings.copy(language = it) }
        onSelectArabicScript = {
            previewQuranSettings = previewQuranSettings.copy(
                arabicScript = it,
                arabicFont = it.defaultFont,
            )
        }
        onSelectArabicFont = { previewQuranSettings = previewQuranSettings.copy(arabicFont = it) }
        onSelectWordByWordLanguage = { previewQuranSettings = previewQuranSettings.copy(wordByWordLanguage = it) }
        onSetShowTajweed = { previewQuranSettings = previewQuranSettings.copy(showTajweedColors = it) }
        onSetArabicFontSize = { previewQuranSettings = previewQuranSettings.copy(arabicFontSizeSp = it) }
        onSetTranslationFontSize = { previewQuranSettings = previewQuranSettings.copy(translationFontSizeSp = it) }
        onSetTrackEnabled = { track, enabled ->
            if (enabled || previewQuranSettings.canDisableTrack(track)) {
                previewQuranSettings = when (track) {
                    ReadingTrack.ARABIC -> previewQuranSettings.copy(showArabic = enabled)
                    ReadingTrack.BANGLA -> previewQuranSettings.copy(showBanglaTranslation = enabled)
                    ReadingTrack.ENGLISH -> previewQuranSettings.copy(
                        showEnglishTranslation = enabled,
                        enabledEnglishEditions = if (enabled && previewQuranSettings.enabledEnglishEditions.isEmpty()) {
                            setOf(QuranEditionIds.ENGLISH_SAHIH_INTERNATIONAL)
                        } else {
                            previewQuranSettings.enabledEnglishEditions
                        },
                    )
                    ReadingTrack.TAFSIR -> previewQuranSettings.copy(showTafsir = enabled)
                }
            }
        }
        onSetShowTransliteration = { previewQuranSettings = previewQuranSettings.copy(showTransliteration = it) }
        onSetEnglishEditionEnabled = { editionId, enabled ->
            val next = if (enabled) {
                previewQuranSettings.enabledEnglishEditions + editionId
            } else {
                previewQuranSettings.enabledEnglishEditions - editionId
            }
            if (next.isNotEmpty()) {
                previewQuranSettings = previewQuranSettings.copy(
                    showEnglishTranslation = true,
                    enabledEnglishEditions = next,
                )
            } else if (previewQuranSettings.canDisableTrack(ReadingTrack.ENGLISH)) {
                previewQuranSettings = previewQuranSettings.copy(showEnglishTranslation = false)
            }
        }
        onSetDailyGoalAyahs = { previewQuranSettings = previewQuranSettings.copy(dailyGoalAyahs = it) }
        onResetQuranDefaults = { previewQuranSettings = QuranSettings() }
    } else {
        val settingsViewModel: AppSettingsViewModel = viewModel { AppSettingsViewModel() }
        val collectedSettings by settingsViewModel.settings.collectAsStateWithLifecycle()
        val collectedQuran by settingsViewModel.quranSettings.collectAsStateWithLifecycle()
        settings = collectedSettings
        quranSettings = collectedQuran
        onSelectThemeMode = settingsViewModel::setThemeMode
        onSelectLanguage = settingsViewModel::setLanguage
        onSelectArabicScript = settingsViewModel::setArabicScript
        onSelectArabicFont = settingsViewModel::setArabicFont
        onSelectWordByWordLanguage = settingsViewModel::setWordByWordLanguage
        onSetShowTajweed = settingsViewModel::setShowTajweedColors
        onSetArabicFontSize = settingsViewModel::setArabicFontSize
        onSetTranslationFontSize = settingsViewModel::setTranslationFontSize
        onSetTrackEnabled = settingsViewModel::setTrackEnabled
        onSetEnglishEditionEnabled = settingsViewModel::setEnglishEditionEnabled
        onSetShowTransliteration = settingsViewModel::setShowTransliteration
        onSetDailyGoalAyahs = settingsViewModel::setDailyGoalAyahs
        onResetQuranDefaults = settingsViewModel::resetQuranDefaults
    }

    val isDarkTheme = when (settings.themeMode) {
        AppThemeMode.SYSTEM -> systemIsDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    // Synchronize status bar and system navigation bar appearance dynamically
    SystemAppearance(isDark = isDarkTheme)
    LaunchedEffect(isDarkTheme) {
        onDarkThemeChanged(isDarkTheme)
    }

    val strings = remember(settings.language) { stringsForLanguage(settings.language) }
    val layoutDirection = if (settings.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val typography = remember(settings.language, fonts) {
        quranTaskTypography(fonts.uiFontFor(settings.language))
    }

    val colorScheme = quranTaskColorScheme(isDarkTheme = isDarkTheme)
    val animatedBackgroundColor by animateColorAsState(
        targetValue = colorScheme.background,
        animationSpec = tween(durationMillis = 250),
    )

    CompositionLocalProvider(
        LocalAppStrings provides strings,
        LocalLayoutDirection provides layoutDirection,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = animatedBackgroundColor,
            ) {
                AnimatedContent(
                    targetState = currentRoute,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(240)) togetherWith fadeOut(animationSpec = tween(220))
                    },
                    label = "AppRouteTransition",
                ) { route ->
                    when (route) {
                        AppRoute.Splash -> {
                            SplashScreen(
                                isDarkTheme = isDarkTheme,
                                onSplashFinished = { currentRoute = AppRoute.Home },
                            )
                        }

                        AppRoute.Home -> {
                            HomeScreen(
                                fonts = fonts,
                                isDarkTheme = isDarkTheme,
                                enabledTracks = quranSettings.enabledTracks,
                                onOpenSettings = { currentRoute = AppRoute.Settings },
                                onSurahClick = { surah ->
                                    currentRoute = AppRoute.QuranReader(
                                        target = ReaderContentTarget.Surah(surah)
                                    )
                                },
                                onContinueLastRead = { surah, ayahNumber ->
                                    currentRoute = AppRoute.QuranReader(
                                        target = ReaderContentTarget.Surah(surah),
                                        initialAyahNumber = ayahNumber,
                                    )
                                },
                                onJuzClick = { juzNo ->
                                    currentRoute = AppRoute.QuranReader(
                                        target = ReaderContentTarget.Juz(juzNo, JuzMeta.infoFor(juzNo))
                                    )
                                },
                                onPageClick = { pageNo ->
                                    currentRoute = AppRoute.QuranReader(
                                        target = ReaderContentTarget.Page(
                                            pageNumber = pageNo,
                                            summary = MushafPageSummary(pageNo, 1, emptyList())
                                        )
                                    )
                                },
                                onSurahsLoaded = { list ->
                                    cachedSurahsByNo = list.associateBy { it.surahNumber }
                                },
                            )
                        }

                        AppRoute.Settings -> {
                            SettingsScreen(
                                settings = settings,
                                fonts = fonts,
                                isDarkTheme = isDarkTheme,
                                onSelectThemeMode = onSelectThemeMode,
                                onSelectLanguage = onSelectLanguage,
                                onOpenQuranSettings = {
                                    currentRoute = AppRoute.QuranSettingsRoute(returnRoute = AppRoute.Settings)
                                },
                                onOpenTajweedGuide = {
                                    currentRoute = AppRoute.TajweedGuideRoute(returnRoute = AppRoute.Settings)
                                },
                                onOpenCredits = {
                                    currentRoute = AppRoute.CreditsRoute(returnRoute = AppRoute.Settings)
                                },
                                onBack = { currentRoute = AppRoute.Home },
                            )
                        }

                        is AppRoute.QuranReader -> {
                            SurahReaderScreen(
                                initialTarget = route.target,
                                allSurahs = cachedSurahsByNo.values.sortedBy { it.surahNumber },
                                initialAyahNumber = route.initialAyahNumber,
                                quranSettings = quranSettings,
                                fonts = fonts,
                                isDarkTheme = isDarkTheme,
                                onOpenQuranSettings = {
                                    currentRoute = AppRoute.QuranSettingsRoute(returnRoute = route)
                                },
                                onOpenTajweedGuide = {
                                    currentRoute = AppRoute.TajweedGuideRoute(returnRoute = route)
                                },
                                onBack = { currentRoute = AppRoute.Home },
                            )
                        }

                        is AppRoute.QuranSettingsRoute -> {
                            QuranSettingsScreen(
                                quranSettings = quranSettings,
                                fonts = fonts,
                                isDarkTheme = isDarkTheme,
                                onSelectArabicScript = onSelectArabicScript,
                                onSelectArabicFont = onSelectArabicFont,
                                onSelectWordByWordLanguage = onSelectWordByWordLanguage,
                                onSetShowTajweedColors = onSetShowTajweed,
                                onSetArabicFontSize = onSetArabicFontSize,
                                onSetTranslationFontSize = onSetTranslationFontSize,
                                onSetTrackEnabled = onSetTrackEnabled,
                                onSetEnglishEditionEnabled = onSetEnglishEditionEnabled,
                                onSetShowTransliteration = onSetShowTransliteration,
                                onSetDailyGoalAyahs = onSetDailyGoalAyahs,
                                onOpenTajweedGuide = {
                                    currentRoute = AppRoute.TajweedGuideRoute(returnRoute = route)
                                },
                                onResetDefaults = onResetQuranDefaults,
                                onBack = { currentRoute = route.returnRoute },
                            )
                        }

                        is AppRoute.TajweedGuideRoute -> {
                            TajweedGuideScreen(
                                fonts = fonts,
                                isDarkTheme = isDarkTheme,
                                onOpenReferenceAyah = { surahNo, ayahNo ->
                                    val targetSurah = cachedSurahsByNo[surahNo]
                                    if (targetSurah != null) {
                                        currentRoute = AppRoute.QuranReader(
                                            target = ReaderContentTarget.Surah(targetSurah),
                                            initialAyahNumber = ayahNo,
                                        )
                                    }
                                },
                                onBack = { currentRoute = route.returnRoute },
                            )
                        }

                        is AppRoute.CreditsRoute -> {
                            OpenSourceCreditsScreen(
                                fonts = fonts,
                                isDarkTheme = isDarkTheme,
                                onBack = { currentRoute = route.returnRoute },
                            )
                        }
                    }
                }
            }
        }
    }
}
