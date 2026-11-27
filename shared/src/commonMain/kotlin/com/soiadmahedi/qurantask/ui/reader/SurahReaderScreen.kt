package com.soiadmahedi.qurantask.ui.reader

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.domain.model.AyahTranslationBlock
import com.soiadmahedi.qurantask.domain.model.JuzInfo
import com.soiadmahedi.qurantask.domain.model.JuzMeta
import com.soiadmahedi.qurantask.domain.model.MushafPageSummary
import com.soiadmahedi.qurantask.domain.model.PageViewMode
import com.soiadmahedi.qurantask.domain.model.QuranArabicScript
import com.soiadmahedi.qurantask.domain.model.QuranSettings
import com.soiadmahedi.qurantask.domain.model.ReaderAyahItem
import com.soiadmahedi.qurantask.domain.model.ReadingTrack
import com.soiadmahedi.qurantask.domain.model.RevelationType
import com.soiadmahedi.qurantask.domain.model.SurahSummary
import com.soiadmahedi.qurantask.domain.model.WordByWordLanguage
import com.soiadmahedi.qurantask.ui.home.ReadingTrackColors
import com.soiadmahedi.qurantask.ui.i18n.LocalAppStrings
import com.soiadmahedi.qurantask.ui.i18n.localizeDigits
import com.soiadmahedi.qurantask.ui.navigation.PlatformBackHandler
import com.soiadmahedi.qurantask.ui.theme.QuranFontFamilies
import com.soiadmahedi.qurantask.ui.theme.SurahCalligraphy
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import qurantask.shared.generated.resources.Res
import qurantask.shared.generated.resources.ic_arrow_back
import qurantask.shared.generated.resources.ic_check
import qurantask.shared.generated.resources.ic_done_all
import qurantask.shared.generated.resources.ic_tune

private const val BISMILLAH_UTHMANI = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ"
private const val BISMILLAH_INDOPAK = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ"

/**
 * Clean, card-free Surah Reader screen displaying Arabic script, Word-by-Word interlinear meanings,
 * Tajweed highlights, Bangla & English translations, English transliteration, a top-bar Quran
 * Settings shortcut, and persistent per-Ayah & whole-Surah track completion controls.
 */
@Composable
fun SurahReaderScreen(
    initialTarget: ReaderContentTarget,
    allSurahs: List<SurahSummary> = emptyList(),
    initialAyahNumber: Int? = null,
    quranSettings: QuranSettings,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onOpenQuranSettings: () -> Unit,
    onOpenTajweedGuide: () -> Unit = {},
    onBack: () -> Unit,
) {
    PlatformBackHandler(enabled = true, onBack = onBack)

    val viewModel: SurahReaderViewModel = viewModel { SurahReaderViewModel() }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTarget by remember(initialTarget) { mutableStateOf(initialTarget) }
    var isNavigatorSheetOpen by remember { mutableStateOf(false) }
    var navigatorPreferredTab by remember { mutableStateOf<Int?>(null) }
    var activeTafsirAyahNumber by remember(currentTarget) { mutableStateOf<Int?>(null) }
    var pendingAnchorAyahId by remember { mutableStateOf<Int?>(null) }
    var highlightedAyahId by
        remember(initialTarget, initialAyahNumber) {
            mutableStateOf(
                if (initialAyahNumber != null && initialTarget is ReaderContentTarget.Surah) {
                    initialTarget.surah.surahNumber * 1000 + initialAyahNumber
                } else {
                    null
                }
            )
        }
    val surahsByNumber = remember(allSurahs) { allSurahs.associateBy { it.surahNumber } }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(currentTarget, quranSettings.arabicScript) {
        when (val target = currentTarget) {
            is ReaderContentTarget.Surah -> {
                viewModel.loadSurah(target.surah, quranSettings.arabicScript)
            }
            is ReaderContentTarget.Juz -> {
                viewModel.loadJuz(target.juzNumber, quranSettings.arabicScript)
            }
            is ReaderContentTarget.Page -> {
                viewModel.loadPage(target.pageNumber, quranSettings.arabicScript)
            }
        }
    }

    val resolvedTarget = (uiState as? SurahReaderUiState.Success)?.target ?: currentTarget
    val resolvedPageMode =
        when (val state = uiState) {
            is SurahReaderUiState.Success -> state.pageViewMode
            is SurahReaderUiState.Loading -> state.pageViewMode
            is SurahReaderUiState.Error -> PageViewMode.COMBINED
        }

    val navigateToPage: (Int) -> Unit = { pageNo ->
        val clamped = pageNo.coerceIn(1, 604)
        currentTarget =
            ReaderContentTarget.Page(
                pageNumber = clamped,
                summary = MushafPageSummary(clamped, 1, emptyList()),
            )
    }
    val openNavigatorOnTab: (Int?) -> Unit = { preferredTab ->
        navigatorPreferredTab = preferredTab
        isNavigatorSheetOpen = true
    }

    val strings = LocalAppStrings.current
    val pageSurfaceColor =
        if (isDarkTheme) {
            MaterialTheme.colorScheme.background
        } else {
            MaterialTheme.colorScheme.surface
        }
    val listState = rememberLazyListState()
    val effectiveInitialAyah = if (currentTarget == initialTarget) initialAyahNumber else null
    var hasScrolledToInitial by
        remember(currentTarget, effectiveInitialAyah) { mutableStateOf(false) }

    fun currentAnchorAyah(): ReaderAyahItem? {
        val ready = uiState as? SurahReaderUiState.Success ?: return null
        val visibleIds = listState.layoutInfo.visibleItemsInfo.mapNotNull { it.key as? Int }
        val firstVisible = visibleIds.firstOrNull { id -> ready.ayahs.any { it.ayahId == id } }
        if (firstVisible != null) {
            return ready.ayahs.firstOrNull { it.ayahId == firstVisible }
        }
        val highlighted = highlightedAyahId?.let { id ->
            ready.ayahs.firstOrNull { it.ayahId == id }
        }
        if (highlighted != null) return highlighted
        return ready.ayahs.firstOrNull()
    }

    fun switchToReadingMode(modeIndex: Int) {
        val currentModeIndex =
            when (resolvedTarget) {
                is ReaderContentTarget.Surah -> 0
                is ReaderContentTarget.Juz -> 1
                is ReaderContentTarget.Page -> 2
            }
        if (modeIndex == currentModeIndex) {
            openNavigatorOnTab(modeIndex)
            return
        }
        val anchor = currentAnchorAyah()
        if (anchor == null) {
            openNavigatorOnTab(modeIndex)
            return
        }
        when (modeIndex) {
            0 -> {
                val targetSurah = surahsByNumber[anchor.surahNumber]
                if (targetSurah != null) {
                    pendingAnchorAyahId = anchor.ayahId
                    highlightedAyahId = anchor.ayahId
                    currentTarget = ReaderContentTarget.Surah(targetSurah)
                } else {
                    openNavigatorOnTab(0)
                }
            }
            1 -> {
                pendingAnchorAyahId = anchor.ayahId
                highlightedAyahId = anchor.ayahId
                currentTarget =
                    ReaderContentTarget.Juz(
                        juzNumber = anchor.juzNumber,
                        info = JuzMeta.infoFor(anchor.juzNumber),
                    )
            }
            2 -> {
                coroutineScope.launch {
                    val pageNo = viewModel.resolvePageForAyah(anchor.ayahId)
                    pendingAnchorAyahId = anchor.ayahId
                    highlightedAyahId = anchor.ayahId
                    navigateToPage(pageNo)
                }
            }
        }
    }

    LaunchedEffect(currentTarget) {
        if (effectiveInitialAyah == null && pendingAnchorAyahId == null) {
            listState.scrollToItem(0)
        }
    }

    LaunchedEffect(uiState, effectiveInitialAyah, pendingAnchorAyahId) {
        val ready = uiState as? SurahReaderUiState.Success ?: return@LaunchedEffect
        val anchorId = pendingAnchorAyahId
        if (anchorId != null) {
            val ayahIndex = ready.ayahs.indexOfFirst { it.ayahId == anchorId }
            if (ayahIndex >= 0) {
                pendingAnchorAyahId = null
                listState.scrollToItem(ayahIndex + 1)
                return@LaunchedEffect
            }
        }
        val targetAyah = effectiveInitialAyah ?: return@LaunchedEffect
        if (!hasScrolledToInitial) {
            val ayahIndex = ready.ayahs.indexOfFirst { it.ayahNumber == targetAyah }
            if (ayahIndex >= 0) {
                hasScrolledToInitial = true
                listState.scrollToItem(ayahIndex + 1)
            }
        }
    }

    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = pageSurfaceColor) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier =
                    Modifier.fillMaxHeight()
                        .widthIn(max = 920.dp)
                        .fillMaxWidth()
                        .safeDrawingPadding()
            ) {
                SurahReaderTopBar(
                    target = resolvedTarget,
                    allSurahs = allSurahs,
                    fonts = fonts,
                    showBottomDivider = false,
                    onOpenNavigator = { openNavigatorOnTab(null) },
                    onOpenQuranSettings = onOpenQuranSettings,
                    onOpenTajweedGuide = onOpenTajweedGuide,
                    onBack = onBack,
                )

                ReaderModeTabBar(
                    activeModeIndex =
                        when (resolvedTarget) {
                            is ReaderContentTarget.Surah -> 0
                            is ReaderContentTarget.Juz -> 1
                            is ReaderContentTarget.Page -> 2
                        },
                    showBottomDivider = isScrolled && currentTarget !is ReaderContentTarget.Page,
                    onSelectMode = ::switchToReadingMode,
                )

                if (currentTarget is ReaderContentTarget.Page) {
                    PageViewModeTabBar(
                        selectedMode = resolvedPageMode,
                        onSelectMode = viewModel::setPageViewMode,
                    )
                }
                when (val state = uiState) {
                    is SurahReaderUiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = strings.loadingSurahContent,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    is SurahReaderUiState.Error -> {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = strings.errorLoadSurahTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = state.detailMessage ?: strings.errorDefaultMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = {
                                        when (val target = currentTarget) {
                                            is ReaderContentTarget.Surah ->
                                                viewModel.loadSurah(
                                                    target.surah,
                                                    quranSettings.arabicScript,
                                                    forceReload = true,
                                                )
                                            is ReaderContentTarget.Juz ->
                                                viewModel.loadJuz(
                                                    target.juzNumber,
                                                    quranSettings.arabicScript,
                                                    forceReload = true,
                                                )
                                            is ReaderContentTarget.Page ->
                                                viewModel.loadPage(
                                                    target.pageNumber,
                                                    quranSettings.arabicScript,
                                                    forceReload = true,
                                                )
                                        }
                                    }
                                ) {
                                    Text(strings.retry)
                                }
                            }
                        }
                    }

                    is SurahReaderUiState.Success -> {
                        val pageNo = (resolvedTarget as? ReaderContentTarget.Page)?.pageNumber ?: 1
                        val pageJuz =
                            (resolvedTarget as? ReaderContentTarget.Page)?.summary?.juzNumber ?: 1
                        val pureMode =
                            when {
                                currentTarget !is ReaderContentTarget.Page -> null
                                state.pageViewMode == PageViewMode.ARABIC_ONLY ->
                                    PurePageReadingMode.ARABIC
                                state.pageViewMode == PageViewMode.BANGLA_ONLY ->
                                    PurePageReadingMode.BANGLA
                                state.pageViewMode == PageViewMode.ENGLISH_ONLY ->
                                    PurePageReadingMode.ENGLISH
                                else -> null
                            }

                        if (pureMode != null) {
                            PureFlowingPageView(
                                mode = pureMode,
                                pageNumber = pageNo,
                                juzNumber = pageJuz,
                                ayahs = state.ayahs,
                                surahsByNumber = surahsByNumber,
                                quranSettings = quranSettings,
                                fonts = fonts,
                                isDarkTheme = isDarkTheme,
                                onToggleAyahTrack = { surahNo, ayahNo, track ->
                                    viewModel.toggleAyahTrack(surahNo, ayahNo, track)
                                },
                                onToggleWholeUnitTrack = { track ->
                                    viewModel.toggleWholeSurahTrack(track)
                                },
                                onNavigatePage = navigateToPage,
                                onOpenPagePicker = { openNavigatorOnTab(2) },
                            )
                        } else {
                            UnifiedReaderFeed(
                                target = resolvedTarget,
                                allSurahs = allSurahs,
                                surahsByNumber = surahsByNumber,
                                ayahs = state.ayahs,
                                highlightedAyahNumber = highlightedAyahId,
                                quranSettings = quranSettings,
                                listState = listState,
                                fonts = fonts,
                                isDarkTheme = isDarkTheme,
                                onToggleAyahTrack = { surahNo, ayahNo, track ->
                                    viewModel.toggleAyahTrack(surahNo, ayahNo, track)
                                },
                                onToggleWholeUnitTrack = { track ->
                                    viewModel.toggleWholeSurahTrack(track)
                                },
                                onMarkTracksUpToAyah = { surahNo, ayahNo, tracks ->
                                    viewModel.markTracksUpToAyah(surahNo, ayahNo, tracks)
                                },
                                onOpenTafsirSheet = { ayahId -> activeTafsirAyahNumber = ayahId },
                                onNavigateTarget = { next -> currentTarget = next },
                                onOpenPagePicker = { openNavigatorOnTab(2) },
                            )
                        }

                        val tafsirTarget = activeTafsirAyahNumber?.let { targetKey ->
                            state.ayahs.firstOrNull { it.ayahId == targetKey }
                                ?: state.ayahs.firstOrNull { it.ayahNumber == targetKey }
                        }
                        if (tafsirTarget != null) {
                            val fallbackSurah =
                                (currentTarget as? ReaderContentTarget.Surah)?.surah
                                    ?: SurahSummary(
                                        surahNumber = tafsirTarget.surahNumber,
                                        ayahCount = 0,
                                        revelationOrder = 0,
                                        rukusCount = 0,
                                        revelationType = RevelationType.MECCAN,
                                        nameArabic = "",
                                        nameEnglish = "Surah ${tafsirTarget.surahNumber}",
                                        meaningEnglish = "",
                                        nameBangla = "",
                                        meaningBangla = "",
                                    )
                            val targetSurah =
                                surahsByNumber[tafsirTarget.surahNumber] ?: fallbackSurah
                            TafsirBottomSheet(
                                surah = targetSurah,
                                ayah = tafsirTarget,
                                quranSettings = quranSettings,
                                fonts = fonts,
                                isDarkTheme = isDarkTheme,
                                onToggleTafsirTrack = {
                                    viewModel.toggleAyahTrack(
                                        surahNo = tafsirTarget.surahNumber,
                                        ayahNo = tafsirTarget.ayahNumber,
                                        track = ReadingTrack.TAFSIR,
                                    )
                                },
                                onDismiss = { activeTafsirAyahNumber = null },
                            )
                        }
                    }
                }
            }
        }
    }

    if (isNavigatorSheetOpen) {
        val currentSurah = (currentTarget as? ReaderContentTarget.Surah)?.surah?.surahNumber
        val currentJuz = (currentTarget as? ReaderContentTarget.Juz)?.juzNumber
        val currentPage = (currentTarget as? ReaderContentTarget.Page)?.pageNumber
        val defaultTab =
            when (currentTarget) {
                is ReaderContentTarget.Surah -> 0
                is ReaderContentTarget.Juz -> 1
                is ReaderContentTarget.Page -> 2
            }
        val initialTab = navigatorPreferredTab ?: defaultTab

        ReaderNavigatorSheet(
            initialTab = initialTab,
            allSurahs = allSurahs,
            currentSurahNo = currentSurah,
            currentJuzNo = currentJuz,
            currentPageNo = currentPage,
            fonts = fonts,
            isDarkTheme = isDarkTheme,
            onSelectSurah = { selectedSurah ->
                currentTarget = ReaderContentTarget.Surah(selectedSurah)
                isNavigatorSheetOpen = false
                navigatorPreferredTab = null
            },
            onSelectJuz = { selectedJuzNo ->
                currentTarget =
                    ReaderContentTarget.Juz(selectedJuzNo, JuzMeta.infoFor(selectedJuzNo))
                isNavigatorSheetOpen = false
                navigatorPreferredTab = null
            },
            onSelectPage = { selectedPageNo ->
                navigateToPage(selectedPageNo)
                isNavigatorSheetOpen = false
                navigatorPreferredTab = null
            },
            onDismiss = {
                isNavigatorSheetOpen = false
                navigatorPreferredTab = null
            },
        )
    }
}

/** Backward-compatible overload for opening a specific Surah directly. */
@Composable
fun SurahReaderScreen(
    surah: SurahSummary,
    allSurahs: List<SurahSummary> = emptyList(),
    initialAyahNumber: Int? = null,
    quranSettings: QuranSettings,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onOpenQuranSettings: () -> Unit,
    onOpenTajweedGuide: () -> Unit = {},
    onBack: () -> Unit,
) =
    SurahReaderScreen(
        initialTarget = ReaderContentTarget.Surah(surah),
        allSurahs = if (allSurahs.isNotEmpty()) allSurahs else listOf(surah),
        initialAyahNumber = initialAyahNumber,
        quranSettings = quranSettings,
        fonts = fonts,
        isDarkTheme = isDarkTheme,
        onOpenQuranSettings = onOpenQuranSettings,
        onOpenTajweedGuide = onOpenTajweedGuide,
        onBack = onBack,
    )

@Composable
private fun ReaderModeTabBar(
    activeModeIndex: Int,
    showBottomDivider: Boolean,
    onSelectMode: (Int) -> Unit,
) {
    val strings = LocalAppStrings.current
    val tabs =
        listOf(
            0 to strings.readerNavigatorTabSurahs.substringBefore(" ("),
            1 to strings.readerNavigatorTabJuz.substringBefore(" ("),
            2 to strings.readerNavigatorTabPages.substringBefore(" ("),
        )
    val dividerColor by
        animateColorAsState(
            targetValue =
                if (showBottomDivider) {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.52f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                },
            animationSpec = tween(durationMillis = 180),
            label = "ReaderModeTabDivider",
        )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for ((index, label) in tabs) {
                val selected = activeModeIndex == index
                Column(
                    modifier =
                        Modifier.weight(1f)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .clickable { onSelectMode(index) }
                            .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = label,
                        style =
                            MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.5.sp,
                            ),
                        color =
                            if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier =
                            Modifier.fillMaxWidth(0.68f)
                                .height(2.5.dp)
                                .background(
                                    color =
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else Color.Transparent,
                                    shape = RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp),
                                )
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.8.dp, color = dividerColor)
    }
}

@Composable
private fun SurahReaderTopBar(
    target: ReaderContentTarget,
    allSurahs: List<SurahSummary>,
    fonts: QuranFontFamilies,
    showBottomDivider: Boolean,
    onOpenNavigator: () -> Unit,
    onOpenQuranSettings: () -> Unit,
    onOpenTajweedGuide: () -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val dividerColor by
        animateColorAsState(
            targetValue =
                if (showBottomDivider) {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                },
            animationSpec = tween(durationMillis = 180),
            label = "ReaderTopBarDivider",
        )

    val surahCalligraphy =
        remember(target) {
            if (target is ReaderContentTarget.Surah) {
                SurahCalligraphy.glyphFor(target.surah.surahNumber, includeSurahPrefix = true)
            } else ""
        }

    val displayTitle =
        when (target) {
            is ReaderContentTarget.Surah -> {
                val surah = target.surah
                val name =
                    when (strings.language) {
                        AppLanguage.BANGLA ->
                            if (surah.nameBangla.isNotBlank()) surah.nameBangla
                            else surah.nameEnglish
                        AppLanguage.ARABIC ->
                            if (surah.nameArabic.isNotBlank()) surah.nameArabic
                            else surah.nameEnglish
                        AppLanguage.ENGLISH -> surah.nameEnglish
                    }
                "${strings.formatNumber(surah.surahNumber)} · $name"
            }
            is ReaderContentTarget.Juz -> {
                val locName = JuzMeta.localizedName(target.juzNumber, strings.language)
                if (locName.isNotBlank()) {
                    "${strings.juzUnitTitle(target.juzNumber)} • $locName"
                } else {
                    strings.juzUnitTitle(target.juzNumber)
                }
            }
            is ReaderContentTarget.Page -> strings.pageOutOfTotalLabel(target.pageNumber, 604)
        }

    val displaySubtitle =
        when (target) {
            is ReaderContentTarget.Surah ->
                "${strings.revelationLabel(target.surah.revelationType)} · ${strings.ayahCountLabel(target.surah.ayahCount)}"
            is ReaderContentTarget.Juz ->
                "${target.info.nameArabic} · ${strings.juzUnitTitle(target.juzNumber)}"
            is ReaderContentTarget.Page ->
                "${strings.juzUnitTitle(target.summary.juzNumber)} · ${strings.ayahCountLabel(target.summary.totalAyahs)}"
        }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(Res.drawable.ic_arrow_back),
                    contentDescription = strings.navigateBackDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp).rotate(if (strings.language.isRtl) 180f else 0f),
                )
            }

            Column(
                modifier =
                    Modifier.weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenNavigator() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = displayTitle,
                        style =
                            MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp,
                                lineHeight = 20.sp,
                            ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "▾",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = displaySubtitle,
                    style =
                        MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.5.sp,
                            lineHeight = 16.sp,
                        ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (target is ReaderContentTarget.Surah && surahCalligraphy.isNotEmpty()) {
                Text(
                    text = surahCalligraphy,
                    style =
                        TextStyle(
                            fontFamily = fonts.surahCalligraphy,
                            fontSize = 22.sp,
                            lineHeight = 26.sp,
                            textDirection = TextDirection.Ltr,
                        ),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(end = 4.dp),
                )
            } else if (
                target is ReaderContentTarget.Juz && target.info.calligraphyGlyph.isNotBlank()
            ) {
                Text(
                    text = target.info.calligraphyGlyph,
                    style =
                        TextStyle(
                            fontFamily = fonts.quranCommon,
                            fontSize = 22.sp,
                            lineHeight = 26.sp,
                            textDirection = TextDirection.Ltr,
                        ),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(end = 4.dp),
                )
            }

            Surface(
                onClick = onOpenTajweedGuide,
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                modifier = Modifier.padding(end = 2.dp),
            ) {
                Text(
                    text = strings.tajweedGuideTitle,
                    style =
                        MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                        ),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }

            IconButton(onClick = onOpenQuranSettings) {
                Icon(
                    painter = painterResource(Res.drawable.ic_tune),
                    contentDescription = strings.openQuranSettingsDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(21.dp),
                )
            }
        }

        HorizontalDivider(thickness = 0.8.dp, color = dividerColor)
    }
}

@Composable
private fun PageViewModeTabBar(selectedMode: PageViewMode, onSelectMode: (PageViewMode) -> Unit) {
    val strings = LocalAppStrings.current
    val modes =
        listOf(
            PageViewMode.COMBINED to strings.pageViewModeTaskAndTranslation,
            PageViewMode.ARABIC_ONLY to strings.pageViewModeArabicOnly,
            PageViewMode.BANGLA_ONLY to strings.pageViewModeBanglaOnly,
            PageViewMode.ENGLISH_ONLY to strings.pageViewModeEnglishOnly,
        )

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for ((mode, label) in modes) {
            val isSelected = selectedMode == mode
            Surface(
                onClick = { onSelectMode(mode) },
                shape = RoundedCornerShape(16.dp),
                color =
                    if (isSelected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    },
                border =
                    BorderStroke(
                        width = 1.dp,
                        color =
                            if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    ),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style =
                            MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp,
                            ),
                        color =
                            if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UnitTaskSummaryCard(
    title: String,
    ayahCount: Int,
    ayahs: List<ReaderAyahItem>,
    enabledTracks: List<ReadingTrack>,
    isDarkTheme: Boolean,
    onToggleWholeUnitTrack: (ReadingTrack) -> Unit,
) {
    val strings = LocalAppStrings.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = strings.ayahCountLabel(ayahCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            if (enabledTracks.isNotEmpty() && ayahs.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (track in enabledTracks) {
                        val readCount = ayahs.count { track in it.completedTracks }
                        val allDone = readCount == ayahs.size
                        val trackColor = ReadingTrackColors.forTrack(track, isDarkTheme)

                        Surface(
                            onClick = { onToggleWholeUnitTrack(track) },
                            shape = RoundedCornerShape(16.dp),
                            color =
                                if (allDone) trackColor.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surface,
                            border =
                                BorderStroke(
                                    width = 1.dp,
                                    color =
                                        if (allDone) trackColor
                                        else
                                            MaterialTheme.colorScheme.outlineVariant.copy(
                                                alpha = 0.5f
                                            ),
                                ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                if (allDone) {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_check),
                                        contentDescription = null,
                                        tint = trackColor,
                                        modifier = Modifier.size(13.dp),
                                    )
                                } else {
                                    Box(
                                        modifier =
                                            Modifier.size(6.dp)
                                                .clip(CircleShape)
                                                .background(trackColor)
                                    )
                                }
                                Text(
                                    text =
                                        "${strings.trackShortLabel(track)} ${strings.formatNumber(readCount)}/${strings.formatNumber(ayahs.size)}",
                                    style =
                                        MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp,
                                        ),
                                    color =
                                        if (allDone) trackColor
                                        else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JuzReaderHeaderSection(
    juzNumber: Int,
    info: JuzInfo,
    ayahs: List<ReaderAyahItem>,
    enabledTracks: List<ReadingTrack>,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onToggleWholeUnitTrack: (ReadingTrack) -> Unit,
) {
    val strings = LocalAppStrings.current
    val localizedName = JuzMeta.localizedName(juzNumber, strings.language)
    val title =
        "${strings.juzUnitTitle(juzNumber)}${if (localizedName.isNotBlank()) " • $localizedName" else ""}"

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (info.calligraphyGlyph.isNotBlank()) {
            Text(
                text = info.calligraphyGlyph,
                style =
                    TextStyle(
                        fontFamily = fonts.quranCommon,
                        fontSize = 42.sp,
                        lineHeight = 48.sp,
                        textDirection = TextDirection.Ltr,
                    ),
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Text(
            text = title,
            style =
                MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        if (info.nameArabic.isNotBlank()) {
            Text(
                text = info.nameArabic,
                style =
                    MaterialTheme.typography.titleSmall.copy(
                        fontFamily = fonts.arabicUi,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    ),
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
        }

        Text(
            text = strings.ayahCountLabel(ayahs.size),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        if (enabledTracks.isNotEmpty() && ayahs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (track in enabledTracks) {
                    val readCount = ayahs.count { track in it.completedTracks }
                    val allDone = readCount == ayahs.size
                    val trackColor = ReadingTrackColors.forTrack(track, isDarkTheme)

                    Surface(
                        onClick = { onToggleWholeUnitTrack(track) },
                        shape = RoundedCornerShape(16.dp),
                        color =
                            if (allDone) trackColor.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, if (allDone) trackColor else Color.Transparent),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            if (allDone) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_check),
                                    contentDescription = null,
                                    tint = trackColor,
                                    modifier = Modifier.size(13.dp),
                                )
                            } else {
                                Box(
                                    modifier =
                                        Modifier.size(6.dp).clip(CircleShape).background(trackColor)
                                )
                            }
                            Text(
                                text =
                                    "${strings.trackShortLabel(track)} ${strings.formatNumber(readCount)}/${strings.formatNumber(ayahs.size)}",
                                style =
                                    MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                    ),
                                color =
                                    if (allDone) trackColor else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(
            thickness = 0.8.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
        )
    }
}

@Composable
private fun SurahContinuationBanner(
    surah: SurahSummary?,
    startAyah: Int,
    fonts: QuranFontFamilies,
) {
    val strings = LocalAppStrings.current
    val surahDisplayName =
        surah?.let { s ->
            when (strings.language) {
                AppLanguage.BANGLA -> s.nameBangla.ifBlank { s.nameEnglish }
                AppLanguage.ARABIC -> s.nameArabic.ifBlank { s.nameEnglish }
                AppLanguage.ENGLISH -> s.nameEnglish
            }
        } ?: ""

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text =
                    "$surahDisplayName (${when (strings.language) {
                    AppLanguage.BANGLA -> "চলমান"
                    AppLanguage.ARABIC -> "متابعة"
                    AppLanguage.ENGLISH -> "Continued"
                }})",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )

            Text(
                text = "${strings.ayahsReadUnit} ${strings.formatNumber(startAyah)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SurahTransitionHeader(
    surah: SurahSummary,
    quranSettings: QuranSettings,
    fonts: QuranFontFamilies,
) {
    val strings = LocalAppStrings.current
    val calligraphy =
        remember(surah.surahNumber) {
            SurahCalligraphy.glyphFor(surah.surahNumber, includeSurahPrefix = true)
        }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
        )
        Spacer(modifier = Modifier.height(6.dp))

        if (calligraphy.isNotEmpty()) {
            Text(
                text = calligraphy,
                style =
                    TextStyle(
                        fontFamily = fonts.surahCalligraphy,
                        fontSize = 32.sp,
                        lineHeight = 38.sp,
                        textDirection = TextDirection.Ltr,
                    ),
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Text(
            text =
                if (surah.meaningEnglish.isNotBlank())
                    "${surah.nameEnglish} · ${surah.meaningEnglish}"
                else surah.nameEnglish,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        if (surah.nameBangla.isNotBlank()) {
            Text(
                text =
                    if (surah.meaningBangla.isNotBlank())
                        "${surah.nameBangla} · ${surah.meaningBangla}"
                    else surah.nameBangla,
                style =
                    MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = fonts.banglaUi,
                        fontWeight = FontWeight.Medium,
                    ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        if (surah.surahNumber != 1 && surah.surahNumber != 9 && quranSettings.showArabic) {
            Spacer(modifier = Modifier.height(4.dp))
            val bismillah =
                if (quranSettings.arabicScript == QuranArabicScript.INDOPAK) BISMILLAH_INDOPAK
                else BISMILLAH_UTHMANI
            Text(
                text = bismillah,
                style =
                    TextStyle(
                        fontFamily = fonts.quranFontFor(quranSettings.arabicFont),
                        fontSize = (quranSettings.arabicFontSizeSp - 2f).coerceAtLeast(20f).sp,
                        lineHeight = (quranSettings.arabicFontSizeSp * 1.45f).sp,
                        textDirection = TextDirection.Rtl,
                    ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(
            thickness = 0.8.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        )
    }
}

@Composable
private fun ReaderUnitNavigationFooter(
    target: ReaderContentTarget,
    allSurahs: List<SurahSummary>,
    isDarkTheme: Boolean,
    onNavigateTarget: (ReaderContentTarget) -> Unit,
    onOpenPagePicker: () -> Unit = {},
) {
    if (target is ReaderContentTarget.Page) {
        PagePaginationBar(
            currentPage = target.pageNumber,
            totalPages = 604,
            isDarkTheme = isDarkTheme,
            onSelectPage = { pageNo ->
                onNavigateTarget(
                    ReaderContentTarget.Page(
                        pageNumber = pageNo,
                        summary = MushafPageSummary(pageNo, 1, emptyList()),
                    )
                )
            },
            onOpenPagePicker = onOpenPagePicker,
        )
        return
    }

    val strings = LocalAppStrings.current
    val prevTarget: ReaderContentTarget? =
        when (target) {
            is ReaderContentTarget.Surah -> {
                val prevNo = target.surah.surahNumber - 1
                if (prevNo >= 1)
                    allSurahs
                        .firstOrNull { it.surahNumber == prevNo }
                        ?.let { ReaderContentTarget.Surah(it) }
                else null
            }
            is ReaderContentTarget.Juz -> {
                val prevNo = target.juzNumber - 1
                if (prevNo >= 1) ReaderContentTarget.Juz(prevNo, JuzMeta.infoFor(prevNo)) else null
            }
            is ReaderContentTarget.Page -> null
        }

    val nextTarget: ReaderContentTarget? =
        when (target) {
            is ReaderContentTarget.Surah -> {
                val nextNo = target.surah.surahNumber + 1
                if (nextNo <= 114)
                    allSurahs
                        .firstOrNull { it.surahNumber == nextNo }
                        ?.let { ReaderContentTarget.Surah(it) }
                else null
            }
            is ReaderContentTarget.Juz -> {
                val nextNo = target.juzNumber + 1
                if (nextNo <= 30) ReaderContentTarget.Juz(nextNo, JuzMeta.infoFor(nextNo)) else null
            }
            is ReaderContentTarget.Page -> null
        }

    if (prevTarget == null && nextTarget == null) return

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (prevTarget != null) {
            val prevLabel =
                when (prevTarget) {
                    is ReaderContentTarget.Surah -> {
                        val sName =
                            when (strings.language) {
                                AppLanguage.BANGLA ->
                                    prevTarget.surah.nameBangla.ifBlank {
                                        prevTarget.surah.nameEnglish
                                    }
                                AppLanguage.ARABIC ->
                                    prevTarget.surah.nameArabic.ifBlank {
                                        prevTarget.surah.nameEnglish
                                    }
                                AppLanguage.ENGLISH -> prevTarget.surah.nameEnglish
                            }
                        "${strings.previousUnitLabel}: $sName"
                    }
                    is ReaderContentTarget.Juz ->
                        "${strings.previousUnitLabel}: ${strings.juzUnitTitle(prevTarget.juzNumber)}"
                    is ReaderContentTarget.Page ->
                        "${strings.previousUnitLabel}: ${strings.pageLabel(prevTarget.pageNumber)}"
                }
            Surface(
                onClick = { onNavigateTarget(prevTarget) },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border =
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_arrow_back),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier =
                            Modifier.size(16.dp).rotate(if (strings.language.isRtl) 180f else 0f),
                    )
                    Text(
                        text = prevLabel,
                        style =
                            MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (nextTarget != null) {
            val nextLabel =
                when (nextTarget) {
                    is ReaderContentTarget.Surah -> {
                        val sName =
                            when (strings.language) {
                                AppLanguage.BANGLA ->
                                    nextTarget.surah.nameBangla.ifBlank {
                                        nextTarget.surah.nameEnglish
                                    }
                                AppLanguage.ARABIC ->
                                    nextTarget.surah.nameArabic.ifBlank {
                                        nextTarget.surah.nameEnglish
                                    }
                                AppLanguage.ENGLISH -> nextTarget.surah.nameEnglish
                            }
                        "${strings.nextUnitLabel}: $sName"
                    }
                    is ReaderContentTarget.Juz ->
                        "${strings.nextUnitLabel}: ${strings.juzUnitTitle(nextTarget.juzNumber)}"
                    is ReaderContentTarget.Page ->
                        "${strings.nextUnitLabel}: ${strings.pageLabel(nextTarget.pageNumber)}"
                }
            Surface(
                onClick = { onNavigateTarget(nextTarget) },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border =
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    Text(
                        text = nextLabel,
                        style =
                            MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        painter = painterResource(Res.drawable.ic_arrow_back),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier =
                            Modifier.size(16.dp).rotate(if (strings.language.isRtl) 0f else 180f),
                    )
                }
            }
        }
    }
}

@Composable
private fun UnifiedReaderFeed(
    target: ReaderContentTarget,
    allSurahs: List<SurahSummary>,
    surahsByNumber: Map<Int, SurahSummary>,
    ayahs: List<ReaderAyahItem>,
    highlightedAyahNumber: Int?,
    quranSettings: QuranSettings,
    listState: LazyListState,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onToggleAyahTrack: (surahNo: Int, ayahNo: Int, track: ReadingTrack) -> Unit,
    onToggleWholeUnitTrack: (ReadingTrack) -> Unit,
    onMarkTracksUpToAyah: (surahNo: Int, ayahNo: Int, tracks: List<ReadingTrack>) -> Unit,
    onOpenTafsirSheet: (ayahId: Int) -> Unit,
    onNavigateTarget: (ReaderContentTarget) -> Unit,
    onOpenPagePicker: () -> Unit = {},
) {
    val enabledTracks = quranSettings.enabledTracks

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item(key = "unit_header") {
            when (target) {
                is ReaderContentTarget.Surah -> {
                    SurahReaderHeaderSection(
                        surah = target.surah,
                        ayahs = ayahs,
                        quranSettings = quranSettings,
                        enabledTracks = enabledTracks,
                        fonts = fonts,
                        isDarkTheme = isDarkTheme,
                        onToggleWholeSurahTrack = onToggleWholeUnitTrack,
                    )
                }
                is ReaderContentTarget.Juz -> {
                    JuzReaderHeaderSection(
                        juzNumber = target.juzNumber,
                        info = target.info,
                        ayahs = ayahs,
                        enabledTracks = enabledTracks,
                        fonts = fonts,
                        isDarkTheme = isDarkTheme,
                        onToggleWholeUnitTrack = onToggleWholeUnitTrack,
                    )
                }
                is ReaderContentTarget.Page -> {
                    UnitTaskSummaryCard(
                        title =
                            "${LocalAppStrings.current.pageOutOfTotalLabel(target.pageNumber, 604)} • ${LocalAppStrings.current.juzUnitTitle(target.summary.juzNumber)}",
                        ayahCount = ayahs.size,
                        ayahs = ayahs,
                        enabledTracks = enabledTracks,
                        isDarkTheme = isDarkTheme,
                        onToggleWholeUnitTrack = onToggleWholeUnitTrack,
                    )
                }
            }
        }

        if (
            target !is ReaderContentTarget.Surah &&
                ayahs.isNotEmpty() &&
                ayahs.first().ayahNumber > 1
        ) {
            item(key = "continuation_start") {
                val firstAyah = ayahs.first()
                SurahContinuationBanner(
                    surah = surahsByNumber[firstAyah.surahNumber],
                    startAyah = firstAyah.ayahNumber,
                    fonts = fonts,
                )
            }
        }

        itemsIndexed(items = ayahs, key = { _, item -> item.ayahId }) { index, ayah ->
            if (
                target !is ReaderContentTarget.Surah &&
                    index > 0 &&
                    ayah.surahNumber != ayahs[index - 1].surahNumber
            ) {
                surahsByNumber[ayah.surahNumber]?.let { newSurah ->
                    SurahTransitionHeader(
                        surah = newSurah,
                        quranSettings = quranSettings,
                        fonts = fonts,
                    )
                }
            }

            val prevJuz = if (index > 0) ayahs[index - 1].juzNumber else -1
            val showJuzBadge = index == 0 || ayah.juzNumber != prevJuz

            AyahSurfaceRow(
                surahNo = ayah.surahNumber,
                ayah = ayah,
                isHighlighted =
                    highlightedAyahNumber == ayah.ayahId ||
                        highlightedAyahNumber == ayah.ayahNumber,
                showJuzBadge = showJuzBadge,
                quranSettings = quranSettings,
                enabledTracks = enabledTracks,
                fonts = fonts,
                isDarkTheme = isDarkTheme,
                showDivider = index < ayahs.lastIndex,
                onToggleAyahTrack = { track ->
                    onToggleAyahTrack(ayah.surahNumber, ayah.ayahNumber, track)
                },
                onMarkTracksUpToHere = { tracks ->
                    onMarkTracksUpToAyah(ayah.surahNumber, ayah.ayahNumber, tracks)
                },
                onOpenTafsirSheet = { onOpenTafsirSheet(ayah.ayahId) },
            )
        }

        item(key = "unit_navigation_footer") {
            ReaderUnitNavigationFooter(
                target = target,
                allSurahs = allSurahs,
                isDarkTheme = isDarkTheme,
                onNavigateTarget = onNavigateTarget,
                onOpenPagePicker = onOpenPagePicker,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SurahReaderHeaderSection(
    surah: SurahSummary,
    ayahs: List<ReaderAyahItem>,
    quranSettings: QuranSettings,
    enabledTracks: List<ReadingTrack>,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onToggleWholeSurahTrack: (ReadingTrack) -> Unit,
) {
    val strings = LocalAppStrings.current
    val calligraphy =
        remember(surah.surahNumber) {
            SurahCalligraphy.glyphFor(surah.surahNumber, includeSurahPrefix = true)
        }
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (calligraphy.isNotEmpty()) {
                Text(
                    text = calligraphy,
                    style =
                        TextStyle(
                            fontFamily = fonts.surahCalligraphy,
                            fontSize = 36.sp,
                            lineHeight = 42.sp,
                            textDirection = TextDirection.Ltr,
                        ),
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Text(
                text =
                    if (surah.meaningEnglish.isNotBlank()) {
                        "${surah.nameEnglish} · ${surah.meaningEnglish}"
                    } else {
                        surah.nameEnglish
                    },
                style =
                    MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.SemiBold,
                    ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )

            if (surah.nameBangla.isNotBlank()) {
                Text(
                    text =
                        if (surah.meaningBangla.isNotBlank()) {
                            "${surah.nameBangla} · ${surah.meaningBangla}"
                        } else {
                            surah.nameBangla
                        },
                    style =
                        MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = fonts.banglaUi,
                            fontWeight = FontWeight.Medium,
                        ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            if (surah.surahNumber != 1 && surah.surahNumber != 9 && quranSettings.showArabic) {
                Spacer(modifier = Modifier.height(6.dp))
                val bismillahText =
                    if (quranSettings.arabicScript == QuranArabicScript.INDOPAK) {
                        BISMILLAH_INDOPAK
                    } else {
                        BISMILLAH_UTHMANI
                    }
                Text(
                    text = bismillahText,
                    style =
                        TextStyle(
                            fontFamily = fonts.quranFontFor(quranSettings.arabicFont),
                            fontSize = (quranSettings.arabicFontSizeSp - 2f).coerceAtLeast(20f).sp,
                            lineHeight = (quranSettings.arabicFontSizeSp * 1.45f).sp,
                            textDirection = TextDirection.Rtl,
                        ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }

            if (enabledTracks.isNotEmpty() && ayahs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (track in enabledTracks) {
                        val readCount = ayahs.count { track in it.completedTracks }
                        val allDone = readCount == ayahs.size
                        val trackColor = ReadingTrackColors.forTrack(track, isDarkTheme)

                        Surface(
                            onClick = { onToggleWholeSurahTrack(track) },
                            shape = RoundedCornerShape(16.dp),
                            color =
                                if (allDone) {
                                    trackColor.copy(alpha = 0.16f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                },
                            border =
                                BorderStroke(
                                    width = 1.dp,
                                    color = if (allDone) trackColor else Color.Transparent,
                                ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                if (allDone) {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_check),
                                        contentDescription = null,
                                        tint = trackColor,
                                        modifier = Modifier.size(13.dp),
                                    )
                                } else {
                                    Box(
                                        modifier =
                                            Modifier.size(6.dp)
                                                .clip(CircleShape)
                                                .background(trackColor)
                                    )
                                }
                                Text(
                                    text =
                                        "${strings.trackShortLabel(track)} ${strings.formatNumber(readCount)}/${strings.formatNumber(ayahs.size)}",
                                    style =
                                        MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp,
                                        ),
                                    color =
                                        if (allDone) trackColor
                                        else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = dividerColor)
    }
}

@Composable
private fun AyahSurfaceRow(
    surahNo: Int,
    ayah: ReaderAyahItem,
    isHighlighted: Boolean,
    showJuzBadge: Boolean,
    quranSettings: QuranSettings,
    enabledTracks: List<ReadingTrack>,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    showDivider: Boolean,
    onToggleAyahTrack: (ReadingTrack) -> Unit,
    onMarkTracksUpToHere: (List<ReadingTrack>) -> Unit,
    onOpenTafsirSheet: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val baseArabicColor = MaterialTheme.colorScheme.onSurface
    var showBatchMenu by remember { mutableStateOf(false) }
    val rowHighlightBg =
        if (isHighlighted) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.045f)
        } else {
            Color.Transparent
        }

    Column(modifier = Modifier.fillMaxWidth().background(rowHighlightBg)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top subtle metadata bar: Ayah reference + Juz/Sajdah on left, Mark All batch action
            // on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    ) {
                        Text(
                            text =
                                "${strings.formatNumber(surahNo)}:${strings.formatNumber(ayah.ayahNumber)}",
                            style =
                                MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }

                    if (showJuzBadge) {
                        Text(
                            text = strings.juzLabel(ayah.juzNumber),
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (ayah.sajdahType > 0) {
                        Text(
                            text = "• ${strings.sajdahLabel}",
                            style =
                                MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (enabledTracks.isNotEmpty()) {
                    val allEnabledDoneOnAyah = enabledTracks.all { it in ayah.completedTracks }
                    val accentColor = MaterialTheme.colorScheme.primary
                    Box {
                        Surface(
                            onClick = { showBatchMenu = true },
                            shape = RoundedCornerShape(8.dp),
                            color =
                                if (allEnabledDoneOnAyah) {
                                    accentColor.copy(alpha = 0.13f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                },
                            border =
                                BorderStroke(
                                    width = 0.85.dp,
                                    color =
                                        if (allEnabledDoneOnAyah) {
                                            accentColor.copy(alpha = 0.45f)
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant.copy(
                                                alpha = 0.45f
                                            )
                                        },
                                ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_done_all),
                                    contentDescription = strings.markUpToHereDescription,
                                    tint =
                                        if (allEnabledDoneOnAyah) accentColor
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = strings.markAllButtonLabel,
                                    style =
                                        MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                        ),
                                    color =
                                        if (allEnabledDoneOnAyah) accentColor
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showBatchMenu,
                            onDismissRequest = { showBatchMenu = false },
                        ) {
                            for (track in enabledTracks) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text =
                                                "${strings.trackShortLabel(track)} (${strings.markUpToHereDescription})",
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    },
                                    onClick = {
                                        showBatchMenu = false
                                        onMarkTracksUpToHere(listOf(track))
                                    },
                                )
                            }
                            if (enabledTracks.size > 1) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text =
                                                "${strings.markAllButtonLabel} · ${strings.markUpToHereDescription}",
                                            style =
                                                MaterialTheme.typography.bodySmall.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    },
                                    onClick = {
                                        showBatchMenu = false
                                        onMarkTracksUpToHere(enabledTracks)
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // 1. Arabic Script Row: Arabic starts strictly from the physical RIGHT; Task Mark sits
            // on the physical LEFT.
            if (quranSettings.showArabic) {
                val arabicFont = fonts.quranFontFor(quranSettings.arabicFont)
                val useTajweed =
                    quranSettings.showTajweedColors && !ayah.tajweedMarkup.isNullOrBlank()
                val wbwActive =
                    quranSettings.wordByWordLanguage != WordByWordLanguage.OFF &&
                        ayah.words.isNotEmpty()
                val arabicStyle =
                    TextStyle(
                        fontFamily = arabicFont,
                        fontSize = quranSettings.arabicFontSizeSp.sp,
                        lineHeight = (quranSettings.arabicFontSizeSp * 1.75f).sp,
                        color = baseArabicColor,
                        textAlign = TextAlign.Right,
                        textDirection = TextDirection.Rtl,
                    )

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        TrackTaskMarkButton(
                            track = ReadingTrack.ARABIC,
                            checked = ReadingTrack.ARABIC in ayah.completedTracks,
                            isDarkTheme = isDarkTheme,
                            onClick = { onToggleAyahTrack(ReadingTrack.ARABIC) },
                            modifier = Modifier.padding(bottom = 4.dp),
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (useTajweed) {
                                val easternAyahNo =
                                    remember(ayah.ayahNumber) {
                                        localizeDigits(
                                            ayah.ayahNumber.toString(),
                                            AppLanguage.ARABIC,
                                        )
                                    }
                                val annotatedTajweed =
                                    remember(ayah.tajweedMarkup, isDarkTheme, baseArabicColor) {
                                        TajweedAndFootnoteParser.parseTajweedMarkup(
                                            markup = ayah.tajweedMarkup.orEmpty(),
                                            baseColor = baseArabicColor,
                                            isDarkTheme = isDarkTheme,
                                            trailingAyahMarker = easternAyahNo,
                                        )
                                    }
                                Text(
                                    text = annotatedTajweed,
                                    style = arabicStyle,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                if (wbwActive) {
                                    WordByWordArabicFlow(
                                        words = ayah.words,
                                        wbwLanguage = quranSettings.wordByWordLanguage,
                                        arabicFont = arabicFont,
                                        arabicFontSizeSp = quranSettings.arabicFontSizeSp,
                                        translationFontSizeSp = quranSettings.translationFontSizeSp,
                                        fonts = fonts,
                                        showArabicWord = false,
                                        arabicTextColor = baseArabicColor,
                                    )
                                }
                            } else if (wbwActive) {
                                WordByWordArabicFlow(
                                    words = ayah.words,
                                    wbwLanguage = quranSettings.wordByWordLanguage,
                                    arabicFont = arabicFont,
                                    arabicFontSizeSp = quranSettings.arabicFontSizeSp,
                                    translationFontSizeSp = quranSettings.translationFontSizeSp,
                                    fonts = fonts,
                                    trailingAyahSymbol = ayah.trailingAyahSymbol,
                                    arabicTextColor = baseArabicColor,
                                )
                            } else {
                                Text(
                                    text = ayah.arabicPlainText,
                                    style = arabicStyle,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }

            // 2. Transliteration Helper Block (no task checkbox - reading aid only)
            if (quranSettings.showTransliteration && !ayah.transliterationText.isNullOrBlank()) {
                Text(
                    text = ayah.transliterationText,
                    style =
                        MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Default,
                            fontStyle = FontStyle.Italic,
                            fontSize = (quranSettings.translationFontSizeSp - 0.5f).sp,
                            lineHeight = (quranSettings.translationFontSizeSp * 1.45f).sp,
                            textAlign = TextAlign.Left,
                            textDirection = TextDirection.Ltr,
                        ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // 3. Bangla Translation Row: Text on Left, Task Mark on the physical RIGHT (end of
            // reading).
            if (quranSettings.showBanglaTranslation && ayah.banglaTranslation != null) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            TranslationBlockView(
                                block = ayah.banglaTranslation,
                                fontFamily = fonts.banglaUi,
                                fontSizeSp = quranSettings.translationFontSizeSp,
                                showEditionHeader = false,
                            )
                        }

                        TrackTaskMarkButton(
                            track = ReadingTrack.BANGLA,
                            checked = ReadingTrack.BANGLA in ayah.completedTracks,
                            isDarkTheme = isDarkTheme,
                            onClick = { onToggleAyahTrack(ReadingTrack.BANGLA) },
                        )
                    }
                }
            }

            // 4. English Translation Row(s): Text column on Left, Task Mark on the physical RIGHT
            // (end of reading).
            if (quranSettings.isEnglishEffectivelyEnabled) {
                val visibleEnglish =
                    ayah.englishTranslations.filter {
                        it.editionId in quranSettings.enabledEnglishEditions
                    }
                if (visibleEnglish.isNotEmpty()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                for (block in visibleEnglish) {
                                    TranslationBlockView(
                                        block = block,
                                        fontFamily = FontFamily.Default,
                                        fontSizeSp = quranSettings.translationFontSizeSp,
                                        showEditionHeader = true,
                                    )
                                }
                            }

                            TrackTaskMarkButton(
                                track = ReadingTrack.ENGLISH,
                                checked = ReadingTrack.ENGLISH in ayah.completedTracks,
                                isDarkTheme = isDarkTheme,
                                onClick = { onToggleAyahTrack(ReadingTrack.ENGLISH) },
                            )
                        }
                    }
                }
            }

            // 5. Bangla Tafsir Preview Row: Compact 3-line preview + modal sheet reader on Left,
            // Tafsir Task Mark on RIGHT.
            val tafsirBlock = ayah.tafsirBlock
            if (quranSettings.showTafsir && tafsirBlock != null) {
                val tafsirColor = ReadingTrackColors.tafsir(isDarkTheme)
                val cleanPreview =
                    remember(tafsirBlock.rawText) {
                        tafsirBlock.rawText.replace('\r', ' ').replace('\n', ' ').trim()
                    }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(
                            modifier =
                                Modifier.weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        tafsirColor.copy(alpha = if (isDarkTheme) 0.08f else 0.055f)
                                    )
                                    .clickable(onClick = onOpenTafsirSheet)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = tafsirBlock.displayName,
                                style =
                                    MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = fonts.banglaUi,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                color = tafsirColor,
                            )
                            Text(
                                text = cleanPreview,
                                style =
                                    MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = fonts.banglaUi,
                                        fontSize =
                                            (quranSettings.translationFontSizeSp - 1.5f)
                                                .coerceAtLeast(12f)
                                                .sp,
                                        lineHeight =
                                            ((quranSettings.translationFontSizeSp - 1.5f)
                                                    .coerceAtLeast(12f) * 1.45f)
                                                .sp,
                                        textAlign = TextAlign.Left,
                                        textDirection = TextDirection.Ltr,
                                    ),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${strings.tafsirReadMoreLabel} →",
                                style =
                                    MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                    ),
                                color = tafsirColor,
                            )
                        }

                        TrackTaskMarkButton(
                            track = ReadingTrack.TAFSIR,
                            checked = ReadingTrack.TAFSIR in ayah.completedTracks,
                            isDarkTheme = isDarkTheme,
                            onClick = { onToggleAyahTrack(ReadingTrack.TAFSIR) },
                        )
                    }
                }
            }
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                thickness = 0.8.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f),
            )
        }
    }
}

@Composable
internal fun TrackTaskMarkButton(
    track: ReadingTrack,
    checked: Boolean,
    isDarkTheme: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val trackColor = ReadingTrackColors.forTrack(track, isDarkTheme)
    val bgColor =
        if (checked) {
            trackColor.copy(alpha = 0.15f)
        } else {
            trackColor.copy(alpha = 0.075f)
        }
    val checkTint = if (isDarkTheme) Color(0xFF0F172A) else Color.White

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = null,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier =
                    Modifier.size(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (checked) trackColor else Color.Transparent)
                        .then(
                            if (!checked) {
                                Modifier.border(
                                    width = 1.5.dp,
                                    color = trackColor.copy(alpha = 0.68f),
                                    shape = RoundedCornerShape(4.dp),
                                )
                            } else {
                                Modifier
                            }
                        ),
                contentAlignment = Alignment.Center,
            ) {
                if (checked) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_check),
                        contentDescription = strings.taskBadgeDoneLabel,
                        tint = checkTint,
                        modifier = Modifier.size(11.dp),
                    )
                }
            }

            Text(
                text = if (checked) strings.taskBadgeDoneLabel else strings.taskBadgePendingLabel,
                style =
                    MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        lineHeight = 14.sp,
                        fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                color = if (checked) trackColor else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TranslationBlockView(
    block: AyahTranslationBlock,
    fontFamily: FontFamily,
    fontSizeSp: Float,
    showEditionHeader: Boolean,
) {
    val strings = LocalAppStrings.current
    val footnoteAccent = MaterialTheme.colorScheme.primary
    val parsed =
        remember(block.rawText, block.footnotesJson, footnoteAccent) {
            TajweedAndFootnoteParser.parseTranslation(
                rawText = block.rawText,
                footnotesJson = block.footnotesJson,
                footnoteColor = footnoteAccent,
            )
        }
    var footnotesExpanded by remember(block.editionId, block.rawText) { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        if (showEditionHeader) {
            Text(
                text = block.displayName,
                style =
                    MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Text(
            text = parsed.text,
            style =
                MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = fontFamily,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.52f).sp,
                    textAlign = TextAlign.Left,
                    textDirection = TextDirection.Ltr,
                ),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
        )

        if (parsed.footnotes.isNotEmpty()) {
            Text(
                text =
                    if (footnotesExpanded) {
                        "▾ ${strings.footnotesTitle} (${strings.formatNumber(parsed.footnotes.size)})"
                    } else {
                        "▸ ${strings.footnotesTitle} (${strings.formatNumber(parsed.footnotes.size)})"
                    },
                style =
                    MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                    ),
                color = MaterialTheme.colorScheme.primary,
                modifier =
                    Modifier.clickable { footnotesExpanded = !footnotesExpanded }
                        .padding(vertical = 2.dp),
            )

            if (footnotesExpanded) {
                Column(
                    modifier =
                        Modifier.fillMaxWidth()
                            .background(
                                color =
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(8.dp),
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    for (note in parsed.footnotes) {
                        Text(
                            text = "[${note.index}] ${note.text}",
                            style =
                                MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = fontFamily,
                                    fontSize = (fontSizeSp - 2f).coerceAtLeast(11f).sp,
                                    lineHeight = (fontSizeSp * 1.25f).sp,
                                ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
