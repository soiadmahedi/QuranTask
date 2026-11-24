package com.soiadmahedi.qurantask.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soiadmahedi.qurantask.data.repository.QuranSearchRepository
import com.soiadmahedi.qurantask.data.repository.SurahRepository
import com.soiadmahedi.qurantask.domain.model.LastReadPosition
import com.soiadmahedi.qurantask.domain.model.NavigationUnitType
import com.soiadmahedi.qurantask.domain.model.QuranNavigationUnit
import com.soiadmahedi.qurantask.domain.model.QuranSearchResults
import com.soiadmahedi.qurantask.domain.model.QuranSearchScope
import com.soiadmahedi.qurantask.domain.model.ReadingReportSummary
import com.soiadmahedi.qurantask.domain.model.ReadingTrack
import com.soiadmahedi.qurantask.domain.model.SurahSummary
import com.soiadmahedi.qurantask.domain.model.SurahTrackProgress
import com.soiadmahedi.qurantask.domain.model.TrackReportCounts
import com.soiadmahedi.qurantask.ui.i18n.LocalAppStrings
import com.soiadmahedi.qurantask.ui.navigation.PlatformBackHandler
import com.soiadmahedi.qurantask.ui.theme.QuranFontFamilies
import org.jetbrains.compose.resources.painterResource
import qurantask.shared.generated.resources.Res
import qurantask.shared.generated.resources.ic_arrow_back
import qurantask.shared.generated.resources.ic_close
import qurantask.shared.generated.resources.ic_search
import qurantask.shared.generated.resources.ic_settings
import qurantask.shared.generated.resources.icon_quran_task

@Composable
fun HomeScreen(
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    enabledTracks: List<ReadingTrack> = ReadingTrack.entries,
    refreshKey: Int = 0,
    onOpenSettings: () -> Unit,
    onSurahClick: (SurahSummary) -> Unit = {},
    onContinueLastRead: (SurahSummary, Int) -> Unit = { surah, _ -> onSurahClick(surah) },
    onJuzClick: (Int) -> Unit = {},
    onPageClick: (Int) -> Unit = {},
    onSurahsLoaded: (List<SurahSummary>) -> Unit = {},
) {
    if (LocalInspectionMode.current) {
        val sample = SurahRepository.previewSurahs()
        HomeContent(
            uiState = HomeUiState.Success(
                allSurahs = sample,
                filteredSurahs = sample,
                progressBySurah = mapOf(
                    1 to SurahTrackProgress(totalAyahs = 7, arabicRead = 7, banglaRead = 5, englishRead = 2, tafsirRead = 1),
                    2 to SurahTrackProgress(totalAyahs = 286, arabicRead = 24, banglaRead = 12, englishRead = 0, tafsirRead = 3),
                ),
                reportSummary = ReadingReportSummary(
                    today = TrackReportCounts(arabicCount = 10, banglaCount = 12, englishCount = 0, tafsirCount = 4),
                    thisMonth = TrackReportCounts(arabicCount = 140, banglaCount = 96, englishCount = 24, tafsirCount = 18),
                ),
                lastRead = LastReadPosition(surahNumber = 2, ayahNumber = 255, track = ReadingTrack.ARABIC),
                searchQuery = "",
            ),
            enabledTracks = enabledTracks,
            fonts = fonts,
            isDarkTheme = isDarkTheme,
            onOpenSettings = onOpenSettings,
            onSelectBrowseTab = {},
            onSearchQueryChange = {},
            onSelectSearchScope = {},
            onRetry = {},
            onSurahClick = onSurahClick,
            onContinueLastRead = onContinueLastRead,
            onJuzClick = onJuzClick,
            onPageClick = onPageClick,
        )
        return
    }

    val viewModel: HomeViewModel = viewModel { HomeViewModel() }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(refreshKey) {
        if (refreshKey > 0) {
            viewModel.refreshProgress()
        }
    }

    LaunchedEffect((uiState as? HomeUiState.Success)?.allSurahs) {
        val ready = uiState as? HomeUiState.Success
        if (ready != null && ready.allSurahs.isNotEmpty()) {
            onSurahsLoaded(ready.allSurahs)
        }
    }

    HomeContent(
        uiState = uiState,
        enabledTracks = enabledTracks,
        fonts = fonts,
        isDarkTheme = isDarkTheme,
        onOpenSettings = onOpenSettings,
        onSelectBrowseTab = viewModel::onBrowseTabChange,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onSelectSearchScope = viewModel::onSearchScopeChange,
        onRetry = viewModel::retry,
        onSurahClick = onSurahClick,
        onContinueLastRead = onContinueLastRead,
        onJuzClick = onJuzClick,
        onPageClick = onPageClick,
    )
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    enabledTracks: List<ReadingTrack>,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onOpenSettings: () -> Unit,
    onSelectBrowseTab: (HomeBrowseTab) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectSearchScope: (QuranSearchScope) -> Unit,
    onRetry: () -> Unit,
    onSurahClick: (SurahSummary) -> Unit,
    onContinueLastRead: (SurahSummary, Int) -> Unit,
    onJuzClick: (Int) -> Unit = {},
    onPageClick: (Int) -> Unit = {},
) {
    val strings = LocalAppStrings.current
    val pageSurfaceColor = if (isDarkTheme) {
        MaterialTheme.colorScheme.background
    } else {
        MaterialTheme.colorScheme.surface
    }

    val searchQuery = (uiState as? HomeUiState.Success)?.searchQuery.orEmpty()
    var isSearchExpanded by rememberSaveable { mutableStateOf(false) }
    val searchActive = isSearchExpanded || searchQuery.isNotEmpty()

    val closeSearch: () -> Unit = {
        isSearchExpanded = false
        if (searchQuery.isNotEmpty()) {
            onSearchQueryChange("")
        }
    }

    PlatformBackHandler(enabled = searchActive, onBack = closeSearch)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = pageSurfaceColor,
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val columnCount = when {
                maxWidth >= 980.dp -> 3
                maxWidth >= 640.dp -> 2
                else -> 1
            }
            val gridState = rememberLazyGridState()
            val searchGridState = rememberLazyGridState()

            val isScrolled by remember(uiState, searchActive) {
                derivedStateOf {
                    if (uiState !is HomeUiState.Success) {
                        false
                    } else if (searchActive) {
                        searchGridState.firstVisibleItemIndex > 0 || searchGridState.firstVisibleItemScrollOffset > 0
                    } else {
                        gridState.firstVisibleItemIndex > 0 || gridState.firstVisibleItemScrollOffset > 0
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 1240.dp)
                    .fillMaxWidth()
                    .safeDrawingPadding(),
            ) {
                HomeTopBar(
                    uiState = uiState,
                    searchQuery = searchQuery,
                    isSearchExpanded = searchActive,
                    showBottomDivider = isScrolled || searchActive,
                    onOpenSearch = { isSearchExpanded = true },
                    onCloseSearch = closeSearch,
                    onSearchQueryChange = onSearchQueryChange,
                    onOpenSettings = onOpenSettings,
                )

                when (uiState) {
                    HomeUiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = strings.loadingSurahs,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    is HomeUiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = strings.errorLoadTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = uiState.detailMessage ?: strings.errorDefaultMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(onClick = onRetry) {
                                    Text(strings.retry)
                                }
                            }
                        }
                    }

                    is HomeUiState.Success -> {
                        val surahsByNumber = remember(uiState.allSurahs) {
                            uiState.allSurahs.associateBy { it.surahNumber }
                        }

                        if (searchActive) {
                            SearchScopeChipRow(
                                selectedScope = uiState.searchScope,
                                onSelectScope = onSelectSearchScope,
                            )
                        }

                        if (uiState.isSearching) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp),
                            )
                        }

                        if (searchActive && uiState.searchQuery.isNotBlank()) {
                            val results = uiState.searchResults ?: QuranSearchResults(
                                query = uiState.searchQuery,
                                scope = uiState.searchScope,
                                matchingSurahs = uiState.filteredSurahs,
                            )
                            val trimmedLen = uiState.searchQuery.trim().length
                            if (results.isEmpty && !uiState.isSearching) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (trimmedLen < QuranSearchRepository.MIN_FTS_QUERY_LENGTH &&
                                            uiState.searchScope != QuranSearchScope.SURAHS
                                        ) {
                                            strings.searchMinCharsHint
                                        } else {
                                            strings.searchNoResults(uiState.searchQuery)
                                        },
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            } else {
                                FullSearchResultsFeed(
                                    results = results,
                                    surahsByNumber = surahsByNumber,
                                    progressBySurah = uiState.progressBySurah,
                                    enabledTracks = enabledTracks,
                                    columnCount = columnCount,
                                    gridState = searchGridState,
                                    fonts = fonts,
                                    isDarkTheme = isDarkTheme,
                                    onSurahClick = onSurahClick,
                                    onAyahHitClick = { surahNo, ayahNo ->
                                        surahsByNumber[surahNo]?.let { s ->
                                            onContinueLastRead(s, ayahNo)
                                        }
                                    },
                                )
                            }
                        } else {
                            val lastReadSurah = uiState.lastRead?.let { pos ->
                                surahsByNumber[pos.surahNumber]
                            }
                            SurahSurfaceFeed(
                                surahs = uiState.allSurahs,
                                juzUnits = uiState.juzUnits,
                                hizbUnits = uiState.hizbUnits,
                                surahsByNumber = surahsByNumber,
                                activeBrowseTab = uiState.activeBrowseTab,
                                progressBySurah = uiState.progressBySurah,
                                reportSummary = uiState.reportSummary,
                                lastRead = uiState.lastRead,
                                lastReadSurah = lastReadSurah,
                                enabledTracks = enabledTracks,
                                showReportSection = !searchActive,
                                showBrowseTabs = !searchActive,
                                columnCount = columnCount,
                                gridState = gridState,
                                fonts = fonts,
                                isDarkTheme = isDarkTheme,
                                onSelectBrowseTab = onSelectBrowseTab,
                                onSurahClick = onSurahClick,
                                onContinueLastRead = onContinueLastRead,
                                onJuzClick = onJuzClick,
                                onPageClick = onPageClick,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    uiState: HomeUiState,
    searchQuery: String,
    isSearchExpanded: Boolean,
    showBottomDivider: Boolean,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val dividerColor by animateColorAsState(
        targetValue = if (showBottomDivider) {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0f)
        },
        animationSpec = tween(durationMillis = 180),
        label = "TopBarDivider",
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        AnimatedContent(
            targetState = isSearchExpanded,
            transitionSpec = {
                fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(140))
            },
            label = "HomeTopBarSearchTransition",
        ) { expanded ->
            if (expanded) {
                InlineSearchBarRow(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    onCloseSearch = onCloseSearch,
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .padding(start = 16.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.icon_quran_task),
                            contentDescription = "Quran Task",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp),
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = "QURAN",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    lineHeight = 16.sp,
                                    letterSpacing = 1.2.sp,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                            Text(
                                text = "TASK",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    lineHeight = 13.sp,
                                    letterSpacing = 2.sp,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (uiState is HomeUiState.Success) {
                            IconButton(onClick = onOpenSearch) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_search),
                                    contentDescription = strings.searchIconDescription,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                        }

                        IconButton(onClick = onOpenSettings) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_settings),
                                contentDescription = strings.openSettingsDescription,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(
            thickness = 0.8.dp,
            color = dividerColor,
        )
    }
}

@Composable
private fun InlineSearchBarRow(
    query: String,
    onQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = {
                keyboardController?.hide()
                onCloseSearch()
            },
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_arrow_back),
                contentDescription = strings.closeSearchDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .size(21.dp)
                    .rotate(if (strings.language.isRtl) 180f else 0f),
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (query.isEmpty()) {
                Text(
                    text = strings.searchFullPlaceholder,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = { keyboardController?.hide() },
                ),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
            )
        }

        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
                Icon(
                    painter = painterResource(Res.drawable.ic_close),
                    contentDescription = strings.clearSearchDescription,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

private val HOME_CARD_GAP = 10.dp

private fun Modifier.gridCardHorizontalPadding(
    indexInSection: Int,
    columnCount: Int,
    gap: Dp = HOME_CARD_GAP,
): Modifier {
    val safeCols = columnCount.coerceAtLeast(1)
    val col = indexInSection % safeCols
    val start = gap * (safeCols - col).toFloat() / safeCols.toFloat()
    val end = gap * (col + 1).toFloat() / safeCols.toFloat()
    return padding(start = start, end = end)
}

@Composable
private fun FullSearchResultsFeed(
    results: QuranSearchResults,
    surahsByNumber: Map<Int, SurahSummary>,
    progressBySurah: Map<Int, SurahTrackProgress>,
    enabledTracks: List<ReadingTrack>,
    columnCount: Int,
    gridState: LazyGridState,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onSurahClick: (SurahSummary) -> Unit,
    onAyahHitClick: (surahNo: Int, ayahNo: Int) -> Unit,
) {
    val strings = LocalAppStrings.current
    val safeCols = columnCount.coerceAtLeast(1)

    LazyVerticalGrid(
        columns = GridCells.Fixed(safeCols),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(HOME_CARD_GAP),
        contentPadding = PaddingValues(bottom = 20.dp),
    ) {
        val directHit = results.directRefHit
        if (directHit != null) {
            item(
                key = "direct_ref_header",
                span = { GridItemSpan(safeCols) },
            ) {
                SearchSectionHeader(strings.searchDirectJumpTitle(directHit.surahNumber, directHit.ayahNumber))
            }
            item(key = "direct_ref_item") {
                AyahSearchHitSurfaceRow(
                    hit = directHit,
                    surah = surahsByNumber[directHit.surahNumber],
                    fonts = fonts,
                    isDarkTheme = isDarkTheme,
                    onClick = { onAyahHitClick(directHit.surahNumber, directHit.ayahNumber) },
                    modifier = Modifier.gridCardHorizontalPadding(0, safeCols),
                )
            }
        }

        if (results.matchingSurahs.isNotEmpty()) {
            item(
                key = "search_surahs_header",
                span = { GridItemSpan(safeCols) },
            ) {
                SearchSectionHeader(strings.searchSurahsGroupTitle(results.matchingSurahs.size))
            }
            itemsIndexed(
                items = results.matchingSurahs,
                key = { _, surah -> "search_surah_${surah.surahNumber}" },
            ) { index, surah ->
                SurahListItem(
                    surah = surah,
                    progress = progressBySurah[surah.surahNumber]
                        ?: SurahTrackProgress(totalAyahs = surah.ayahCount),
                    enabledTracks = enabledTracks,
                    fonts = fonts,
                    isDarkTheme = isDarkTheme,
                    onClick = onSurahClick,
                    modifier = Modifier.gridCardHorizontalPadding(index, safeCols),
                )
            }
        }

        if (results.arabicHits.isNotEmpty()) {
            item(
                key = "search_arabic_header",
                span = { GridItemSpan(safeCols) },
            ) {
                SearchSectionHeader(strings.searchArabicGroupTitle(results.arabicHits.size))
            }
            itemsIndexed(
                items = results.arabicHits,
                key = { idx, hit -> "ar_${hit.surahNumber}_${hit.ayahNumber}_$idx" },
            ) { index, hit ->
                AyahSearchHitSurfaceRow(
                    hit = hit,
                    surah = surahsByNumber[hit.surahNumber],
                    fonts = fonts,
                    isDarkTheme = isDarkTheme,
                    onClick = { onAyahHitClick(hit.surahNumber, hit.ayahNumber) },
                    modifier = Modifier.gridCardHorizontalPadding(index, safeCols),
                )
            }
        }

        if (results.translationHits.isNotEmpty()) {
            item(
                key = "search_trans_header",
                span = { GridItemSpan(safeCols) },
            ) {
                SearchSectionHeader(strings.searchTranslationsGroupTitle(results.translationHits.size))
            }
            itemsIndexed(
                items = results.translationHits,
                key = { idx, hit -> "tr_${hit.surahNumber}_${hit.ayahNumber}_${hit.sourceLabel}_$idx" },
            ) { index, hit ->
                AyahSearchHitSurfaceRow(
                    hit = hit,
                    surah = surahsByNumber[hit.surahNumber],
                    fonts = fonts,
                    isDarkTheme = isDarkTheme,
                    onClick = { onAyahHitClick(hit.surahNumber, hit.ayahNumber) },
                    modifier = Modifier.gridCardHorizontalPadding(index, safeCols),
                )
            }
        }

        if (results.tafsirHits.isNotEmpty()) {
            item(
                key = "search_tafsir_header",
                span = { GridItemSpan(safeCols) },
            ) {
                SearchSectionHeader(strings.searchTafsirGroupTitle(results.tafsirHits.size))
            }
            itemsIndexed(
                items = results.tafsirHits,
                key = { idx, hit -> "tf_${hit.surahNumber}_${hit.ayahNumber}_$idx" },
            ) { index, hit ->
                AyahSearchHitSurfaceRow(
                    hit = hit,
                    surah = surahsByNumber[hit.surahNumber],
                    fonts = fonts,
                    isDarkTheme = isDarkTheme,
                    onClick = { onAyahHitClick(hit.surahNumber, hit.ayahNumber) },
                    modifier = Modifier.gridCardHorizontalPadding(index, safeCols),
                )
            }
        }
    }
}

@Composable
private fun SurahSurfaceFeed(
    surahs: List<SurahSummary>,
    juzUnits: List<QuranNavigationUnit>,
    hizbUnits: List<QuranNavigationUnit>,
    surahsByNumber: Map<Int, SurahSummary>,
    activeBrowseTab: HomeBrowseTab,
    progressBySurah: Map<Int, SurahTrackProgress>,
    reportSummary: ReadingReportSummary,
    lastRead: LastReadPosition?,
    lastReadSurah: SurahSummary?,
    enabledTracks: List<ReadingTrack>,
    showReportSection: Boolean,
    showBrowseTabs: Boolean,
    columnCount: Int,
    gridState: LazyGridState,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onSelectBrowseTab: (HomeBrowseTab) -> Unit,
    onSurahClick: (SurahSummary) -> Unit,
    onContinueLastRead: (SurahSummary, Int) -> Unit,
    onJuzClick: (Int) -> Unit = {},
    onPageClick: (Int) -> Unit = {},
) {
    val contentPadding = PaddingValues(bottom = 16.dp)
    val effectiveTab = if (showBrowseTabs) activeBrowseTab else HomeBrowseTab.SURAHS
    val safeCols = columnCount.coerceAtLeast(1)
    val navUnits = when (effectiveTab) {
        HomeBrowseTab.JUZ -> juzUnits
        HomeBrowseTab.HIZB -> hizbUnits
        HomeBrowseTab.SURAHS -> emptyList()
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(safeCols),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(HOME_CARD_GAP),
        contentPadding = contentPadding,
    ) {
        if (showReportSection || showBrowseTabs) {
            item(
                key = "report_and_tabs",
                span = { GridItemSpan(safeCols) },
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (showReportSection) {
                        ReadingReportSection(
                            report = reportSummary,
                            lastRead = lastRead,
                            lastReadSurah = lastReadSurah,
                            enabledTracks = enabledTracks,
                            isDarkTheme = isDarkTheme,
                            onContinueLastRead = onContinueLastRead,
                        )
                    }
                    if (showBrowseTabs) {
                        HomeBrowseTabBar(
                            activeTab = activeBrowseTab,
                            onSelectTab = onSelectBrowseTab,
                        )
                    }
                }
            }
        }

        if (effectiveTab == HomeBrowseTab.SURAHS) {
            itemsIndexed(
                items = surahs,
                key = { _, surah -> surah.surahNumber },
            ) { index, surah ->
                SurahListItem(
                    surah = surah,
                    progress = progressBySurah[surah.surahNumber]
                        ?: SurahTrackProgress(totalAyahs = surah.ayahCount),
                    enabledTracks = enabledTracks,
                    fonts = fonts,
                    isDarkTheme = isDarkTheme,
                    onClick = onSurahClick,
                    modifier = Modifier.gridCardHorizontalPadding(index, safeCols),
                )
            }
        } else {
            itemsIndexed(
                items = navUnits,
                key = { _, unit -> "${unit.type.dbType}_${unit.unitNumber}" },
            ) { index, unit ->
                NavigationUnitSurfaceRow(
                    unit = unit,
                    surahsByNumber = surahsByNumber,
                    fonts = fonts,
                    isDarkTheme = isDarkTheme,
                    onJumpToSurahAyah = onContinueLastRead,
                    onSelectNavigationUnit = { selectedUnit ->
                        if (selectedUnit.type == NavigationUnitType.JUZ) {
                            onJuzClick(selectedUnit.unitNumber)
                        } else {
                            val surah = surahsByNumber[selectedUnit.primarySurahNumber]
                            if (surah != null) {
                                onContinueLastRead(surah, selectedUnit.primaryStartAyah)
                            }
                        }
                    },
                    modifier = Modifier.gridCardHorizontalPadding(index, safeCols),
                )
            }
        }
    }
}
