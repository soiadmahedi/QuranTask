package com.soiadmahedi.qurantask.ui.reader

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soiadmahedi.qurantask.data.repository.SurahRepository
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.domain.model.JuzInfo
import com.soiadmahedi.qurantask.domain.model.JuzMeta
import com.soiadmahedi.qurantask.domain.model.SurahSummary
import com.soiadmahedi.qurantask.ui.i18n.LocalAppStrings
import com.soiadmahedi.qurantask.ui.theme.QuranFontFamilies
import com.soiadmahedi.qurantask.ui.theme.SurahCalligraphy
import org.jetbrains.compose.resources.painterResource
import qurantask.shared.generated.resources.Res
import qurantask.shared.generated.resources.ic_close
import qurantask.shared.generated.resources.ic_search

/**
 * Modal BottomSheet for quick navigation across Surahs, Juz (30), and Pages (604).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderNavigatorSheet(
    initialTab: Int = 0,
    allSurahs: List<SurahSummary>,
    currentSurahNo: Int? = null,
    currentJuzNo: Int? = null,
    currentPageNo: Int? = null,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onSelectSurah: (SurahSummary) -> Unit,
    onSelectJuz: (Int) -> Unit,
    onSelectPage: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTabIndex by rememberSaveable(initialTab) { mutableIntStateOf(initialTab) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val allJuz = remember { JuzMeta.allJuz() }
    val allPages = remember { (1..604).toList() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isDarkTheme) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.surface,
        contentWindowInsets = { WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = strings.readerNavigatorTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )

                IconButton(onClick = onDismiss) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_close),
                        contentDescription = strings.closeSearchDescription,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Tabs: Surahs (0) | Juz (1) | Pages (2)
            SecondaryTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0; searchQuery = "" },
                    text = {
                        Text(
                            text = strings.readerNavigatorTabSurahs,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        )
                    },
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1; searchQuery = "" },
                    text = {
                        Text(
                            text = strings.readerNavigatorTabJuz,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        )
                    },
                )
                Tab(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2; searchQuery = "" },
                    text = {
                        Text(
                            text = strings.readerNavigatorTabPages,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        )
                    },
                )
            }

            // Filter Field
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = when (selectedTabIndex) {
                                0 -> strings.searchSurahsPlaceholder
                                1 -> when (strings.language) {
                                    AppLanguage.BANGLA -> "পারা খুঁজুন..."
                                    AppLanguage.ARABIC -> "بحث في الأجزاء..."
                                    AppLanguage.ENGLISH -> "Search Juz..."
                                }
                                else -> when (strings.language) {
                                    AppLanguage.BANGLA -> "পৃষ্ঠা নম্বর লিখুন (১-৬০৪)..."
                                    AppLanguage.ARABIC -> "رقم الصفحة (١-٦٠٤)..."
                                    AppLanguage.ENGLISH -> "Enter page number (1-604)..."
                                }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(Res.drawable.ic_search),
                            contentDescription = strings.searchActionDescription,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    ),
                )
            }

            HorizontalDivider(
                thickness = 0.8.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
            )

            // Content List based on active tab
            when (selectedTabIndex) {
                0 -> {
                    val filteredSurahs = remember(allSurahs, searchQuery) {
                        SurahRepository.filterSurahs(allSurahs, searchQuery)
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(filteredSurahs, key = { it.surahNumber }) { surah ->
                            val isSelected = surah.surahNumber == currentSurahNo
                            val calligraphy = remember(surah.surahNumber) {
                                SurahCalligraphy.glyphFor(surah.surahNumber, includeSurahPrefix = true)
                            }
                            val surahDisplayName = when (strings.language) {
                                AppLanguage.BANGLA -> if (surah.nameBangla.isNotBlank()) surah.nameBangla else surah.nameEnglish
                                AppLanguage.ARABIC -> if (surah.nameArabic.isNotBlank()) surah.nameArabic else surah.nameEnglish
                                AppLanguage.ENGLISH -> surah.nameEnglish
                            }

                            Surface(
                                onClick = { onSelectSurah(surah); onDismiss() },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                else Color.Transparent,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier.size(32.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .rotate(45f)
                                                .background(
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                                    shape = RoundedCornerShape(5.dp),
                                                )
                                        )
                                        Text(
                                            text = strings.formatNumber(surah.surahNumber),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = surahDisplayName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "${strings.revelationLabel(surah.revelationType)} · ${strings.ayahCountLabel(surah.ayahCount)}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }

                                    if (calligraphy.isNotEmpty()) {
                                        Text(
                                            text = calligraphy,
                                            style = TextStyle(
                                                fontFamily = fonts.surahCalligraphy,
                                                fontSize = 20.sp,
                                                textDirection = TextDirection.Ltr,
                                            ),
                                            color = if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    val filteredJuz = remember(allJuz, searchQuery) {
                        val q = searchQuery.trim().lowercase()
                        if (q.isEmpty()) allJuz
                        else allJuz.filter {
                            it.juzNumber.toString().startsWith(q) ||
                                it.nameArabic.contains(q) ||
                                it.nameBangla.lowercase().contains(q) ||
                                it.nameEnglish.lowercase().contains(q)
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(filteredJuz, key = { it.juzNumber }) { juz ->
                            val isSelected = juz.juzNumber == currentJuzNo
                            val localizedJuzTitle = strings.juzUnitTitle(juz.juzNumber)
                            val localizedJuzName = JuzMeta.localizedName(juz.juzNumber, strings.language)

                            Surface(
                                onClick = { onSelectJuz(juz.juzNumber); onDismiss() },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                else Color.Transparent,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier.size(32.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .rotate(45f)
                                                .background(
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                                    shape = RoundedCornerShape(5.dp),
                                                )
                                        )
                                        Text(
                                            text = strings.formatNumber(juz.juzNumber),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "$localizedJuzTitle • $localizedJuzName",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = juz.nameArabic,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = fonts.arabicUi,
                                                fontSize = 12.sp,
                                            ),
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }

                                    // Right: Calligraphy glyph from quran_common.ttf
                                    if (juz.calligraphyGlyph.isNotEmpty()) {
                                        Text(
                                            text = juz.calligraphyGlyph,
                                            style = TextStyle(
                                                fontFamily = fonts.quranCommon,
                                                fontSize = 20.sp,
                                                textDirection = TextDirection.Ltr,
                                            ),
                                            color = if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    val filteredPages = remember(allPages, searchQuery) {
                        val q = searchQuery.trim()
                        if (q.isEmpty()) allPages
                        else allPages.filter { it.toString().startsWith(q) }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 64.dp),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(filteredPages, key = { it }) { pageNo ->
                            val isSelected = pageNo == currentPageNo
                            Surface(
                                onClick = { onSelectPage(pageNo); onDismiss() },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else if (isDarkTheme) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                ),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = strings.formatNumber(pageNo),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 13.sp,
                                        ),
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
