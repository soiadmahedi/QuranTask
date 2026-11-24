package com.soiadmahedi.qurantask.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.domain.model.AyahSearchHit
import com.soiadmahedi.qurantask.domain.model.AyahSearchHitSource
import com.soiadmahedi.qurantask.domain.model.JuzMeta
import com.soiadmahedi.qurantask.domain.model.NavigationUnitType
import com.soiadmahedi.qurantask.domain.model.QuranNavigationUnit
import com.soiadmahedi.qurantask.domain.model.QuranSearchScope
import com.soiadmahedi.qurantask.domain.model.SurahSummary
import com.soiadmahedi.qurantask.ui.i18n.LocalAppStrings
import com.soiadmahedi.qurantask.ui.theme.QuranFontFamilies

/** Clean Surface segmented tab bar switching between Surahs (114), Para/Juz (30), and Hizb (60). */
@Composable
fun HomeBrowseTabBar(
    activeTab: HomeBrowseTab,
    onSelectTab: (HomeBrowseTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val tabs =
        listOf(
            HomeBrowseTab.SURAHS to strings.homeTabSurahs,
            HomeBrowseTab.JUZ to strings.homeTabJuz,
            HomeBrowseTab.HIZB to strings.homeTabHizb,
        )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for ((tab, label) in tabs) {
                val selected = activeTab == tab
                Column(
                    modifier =
                        Modifier.weight(1f)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .clickable { onSelectTab(tab) }
                            .padding(top = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = label,
                        style =
                            MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp,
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
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier =
                            Modifier.fillMaxWidth(0.7f)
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
        HorizontalDivider(
            thickness = 0.8.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
        )
    }
}

/**
 * Bordered flat card for a Juz (1..30) or Hizb (1..60).
 * - Shows calligraphy glyph only (no duplicate Arabic text).
 * - No surah range chips; an ℹ button opens a dialog with the ranges.
 */
@Composable
fun NavigationUnitSurfaceRow(
    unit: QuranNavigationUnit,
    surahsByNumber: Map<Int, SurahSummary>,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onJumpToSurahAyah: (SurahSummary, Int) -> Unit,
    onSelectNavigationUnit: ((QuranNavigationUnit) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val unitTitle =
        when (unit.type) {
            NavigationUnitType.JUZ -> {
                val localizedName = JuzMeta.localizedName(unit.unitNumber, strings.language)
                if (localizedName.isNotBlank()) {
                    "${strings.juzUnitTitle(unit.unitNumber)} • $localizedName"
                } else {
                    strings.juzUnitTitle(unit.unitNumber)
                }
            }
            NavigationUnitType.HIZB -> strings.hizbUnitTitle(unit.unitNumber)
        }
    val primarySurah = surahsByNumber[unit.primarySurahNumber]
    var showInfoDialog by remember { mutableStateOf(false) }

    HomeListCard(
        isDarkTheme = isDarkTheme,
        enabled = onSelectNavigationUnit != null || primarySurah != null,
        onClick = {
            if (onSelectNavigationUnit != null) {
                onSelectNavigationUnit(unit)
            } else if (primarySurah != null) {
                onJumpToSurahAyah(primarySurah, unit.primaryStartAyah)
            }
        },
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(modifier = Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                Box(
                    modifier =
                        Modifier.size(27.dp)
                            .rotate(45f)
                            .background(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(6.dp),
                            )
                )
                Text(
                    text = strings.formatNumber(unit.unitNumber),
                    style =
                        MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                        ),
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = unitTitle,
                    style =
                        MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.5.sp,
                        ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = strings.ayahCountLabel(unit.totalAyahs),
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            if (unit.type == NavigationUnitType.JUZ && unit.calligraphyGlyph.isNotEmpty()) {
                Text(
                    text = unit.calligraphyGlyph,
                    style =
                        TextStyle(
                            fontFamily = fonts.quranCommon,
                            fontSize = 24.sp,
                            textDirection = TextDirection.Ltr,
                        ),
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            if (unit.ranges.isNotEmpty()) {
                IconButton(onClick = { showInfoDialog = true }, modifier = Modifier.size(32.dp)) {
                    Text(
                        text = "ℹ",
                        style =
                            MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }

    if (showInfoDialog) {
        val rangeText = buildString {
            unit.ranges.forEachIndexed { index, range ->
                val surah = surahsByNumber[range.surahNumber]
                val surahLabel =
                    when (strings.language) {
                        AppLanguage.BANGLA ->
                            surah?.nameBangla?.ifBlank { surah.nameEnglish }
                                ?: range.surahNumber.toString()
                        AppLanguage.ARABIC ->
                            surah?.nameArabic?.ifBlank { surah.nameEnglish }
                                ?: range.surahNumber.toString()
                        AppLanguage.ENGLISH -> surah?.nameEnglish ?: range.surahNumber.toString()
                    }
                if (index > 0) append("\n")
                append(strings.formatNumber(range.surahNumber))
                append(". ")
                append(surahLabel)
                append("  (")
                append(strings.formatNumber(range.startAyah))
                append("–")
                append(strings.formatNumber(range.endAyah))
                append(")")
            }
        }

        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = {
                Text(
                    text = unitTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            },
            text = {
                Text(
                    text = rangeText,
                    style =
                        MaterialTheme.typography.bodyMedium.copy(
                            fontFamily =
                                if (strings.language == AppLanguage.BANGLA) fonts.banglaUi
                                else fonts.uiFontFor(strings.language),
                            lineHeight = 22.sp,
                        ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) { Text(strings.dismissLabel) }
            },
            shape = RoundedCornerShape(16.dp),
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.padding(horizontal = 24.dp),
        )
    }
}

/**
 * Horizontal scope filter strip shown inside Search mode for filtering across All, Surahs, Arabic
 * text, Translations, and Bangla Tafsir.
 */
@Composable
fun SearchScopeChipRow(selectedScope: QuranSearchScope, onSelectScope: (QuranSearchScope) -> Unit) {
    val strings = LocalAppStrings.current
    val items =
        listOf(
            QuranSearchScope.ALL to strings.searchScopeAll,
            QuranSearchScope.SURAHS to strings.searchScopeSurahs,
            QuranSearchScope.ARABIC to strings.searchScopeArabic,
            QuranSearchScope.TRANSLATION to strings.searchScopeTranslations,
            QuranSearchScope.TAFSIR to strings.searchScopeTafsir,
        )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for ((scope, label) in items) {
                val selected = selectedScope == scope
                Surface(
                    onClick = { onSelectScope(scope) },
                    shape = RoundedCornerShape(18.dp),
                    color =
                        if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        },
                    border =
                        BorderStroke(
                            width = 1.dp,
                            color =
                                if (selected) MaterialTheme.colorScheme.primary
                                else Color.Transparent,
                        ),
                ) {
                    Text(
                        text = label,
                        style =
                            MaterialTheme.typography.labelMedium.copy(
                                fontWeight =
                                    if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 12.sp,
                            ),
                        color =
                            if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
        HorizontalDivider(
            thickness = 0.8.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        )
    }
}

@Composable
fun SearchSectionHeader(title: String) {
    Text(
        text = title,
        style =
            MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
            ),
        color = MaterialTheme.colorScheme.primary,
        modifier =
            Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
                .padding(horizontal = 16.dp, vertical = 7.dp),
    )
}

@Composable
fun AyahSearchHitSurfaceRow(
    hit: AyahSearchHit,
    surah: SurahSummary?,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val surahName =
        when (strings.language) {
            AppLanguage.BANGLA -> surah?.nameBangla?.ifBlank { surah.nameEnglish }
            AppLanguage.ARABIC -> surah?.nameArabic?.ifBlank { surah.nameEnglish }
            AppLanguage.ENGLISH -> surah?.nameEnglish
        } ?: hit.sourceLabel

    val badgeColor =
        when (hit.source) {
            AyahSearchHitSource.DIRECT_REF -> MaterialTheme.colorScheme.primary
            AyahSearchHitSource.ARABIC -> ReadingTrackColors.arabic(isDarkTheme)
            AyahSearchHitSource.TRANSLATION -> ReadingTrackColors.bangla(isDarkTheme)
            AyahSearchHitSource.TAFSIR -> ReadingTrackColors.tafsir(isDarkTheme)
        }

    HomeListCard(isDarkTheme = isDarkTheme, onClick = onClick, modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = badgeColor.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text =
                                "${strings.formatNumber(hit.surahNumber)}:${strings.formatNumber(hit.ayahNumber)}",
                            style =
                                MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                ),
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Text(
                        text = surahName,
                        style =
                            MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (
                    hit.sourceLabel.isNotBlank() &&
                        hit.source != AyahSearchHitSource.DIRECT_REF &&
                        hit.source != AyahSearchHitSource.ARABIC
                ) {
                    Text(
                        text = hit.sourceLabel,
                        style =
                            MaterialTheme.typography.labelSmall.copy(
                                fontFamily =
                                    if (hit.isBanglaText) fonts.banglaUi else FontFamily.Default,
                                fontSize = 10.5.sp,
                            ),
                        color = badgeColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (hit.arabicText.isNotBlank()) {
                Text(
                    text = hit.arabicText,
                    style =
                        TextStyle(
                            fontFamily = fonts.arabicScript,
                            fontSize = 20.sp,
                            lineHeight = 34.sp,
                            textAlign = TextAlign.Right,
                            textDirection = TextDirection.Rtl,
                        ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (hit.snippetText.isNotBlank()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = hit.snippetText,
                        style =
                            MaterialTheme.typography.bodyMedium.copy(
                                fontFamily =
                                    if (hit.isBanglaText) fonts.banglaUi else FontFamily.Default,
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp,
                                textAlign = TextAlign.Left,
                                textDirection = TextDirection.Ltr,
                            ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
