package com.soiadmahedi.qurantask.ui.reader

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.domain.model.QuranArabicScript
import com.soiadmahedi.qurantask.domain.model.QuranSettings
import com.soiadmahedi.qurantask.domain.model.ReaderAyahItem
import com.soiadmahedi.qurantask.domain.model.ReadingTrack
import com.soiadmahedi.qurantask.domain.model.SurahSummary
import com.soiadmahedi.qurantask.ui.home.ReadingTrackColors
import com.soiadmahedi.qurantask.ui.i18n.LocalAppStrings
import com.soiadmahedi.qurantask.ui.i18n.localizeDigits
import com.soiadmahedi.qurantask.ui.theme.QuranFontFamilies
import com.soiadmahedi.qurantask.ui.theme.SurahCalligraphy
import org.jetbrains.compose.resources.painterResource
import qurantask.shared.generated.resources.Res
import qurantask.shared.generated.resources.ic_arrow_back
import qurantask.shared.generated.resources.ic_check

private const val PURE_BISMILLAH_UTHMANI = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ"
private const val PURE_BISMILLAH_INDOPAK = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ"
private const val PURE_BISMILLAH_BANGLA = "পরম করুণাময়, অসীম দয়ালু আল্লাহর নামে (শুরু করছি)।"
private const val PURE_BISMILLAH_ENGLISH =
    "In the Name of Allah-the Most Compassionate, Most Merciful."

/** Pure single-language Page view modes rendered in continuous Mushaf / book prose flow. */
internal enum class PurePageReadingMode(val track: ReadingTrack) {
    ARABIC(ReadingTrack.ARABIC),
    BANGLA(ReadingTrack.BANGLA),
    ENGLISH(ReadingTrack.ENGLISH),
}

/** Contiguous slice of Ayahs belonging to a single Surah on the current Mushaf page. */
private data class PageSurahChunk(val surahNumber: Int, val ayahs: List<ReaderAyahItem>)

/** Website-style pagination item descriptor for navigating across Mushaf pages (`1..604`). */
internal sealed interface PagePaginationItem {
    data class PageNumber(val page: Int, val isSelected: Boolean) : PagePaginationItem

    data class Ellipsis(val jumpHintPage: Int) : PagePaginationItem
}

/** Computes compact, gap-free website pagination items keeping active page clearly bracketed. */
internal object PaginationCalculator {
    fun computeItems(
        currentPage: Int,
        totalPages: Int = 604,
        siblingCount: Int = 1,
    ): List<PagePaginationItem> {
        if (totalPages <= 0) return emptyList()
        val current = currentPage.coerceIn(1, totalPages)
        val siblings = siblingCount.coerceAtLeast(1)

        val startWindowEnd = minOf(totalPages, 2 + siblings)
        val endWindowStart = maxOf(1, totalPages - (1 + siblings))

        var windowStart = maxOf(1, current - siblings)
        var windowEnd = minOf(totalPages, current + siblings)

        if (current <= 1 + siblings) {
            windowStart = 1
            windowEnd = maxOf(windowEnd, startWindowEnd)
        }
        if (current >= totalPages - siblings) {
            windowEnd = totalPages
            windowStart = minOf(windowStart, endWindowStart)
        }

        val items = mutableListOf<PagePaginationItem>()
        if (windowStart > 1) {
            items.add(PagePaginationItem.PageNumber(1, isSelected = current == 1))
            if (windowStart == 3) {
                items.add(PagePaginationItem.PageNumber(2, isSelected = current == 2))
            } else if (windowStart > 3) {
                items.add(
                    PagePaginationItem.Ellipsis(jumpHintPage = maxOf(2, (1 + windowStart) / 2))
                )
            }
        }

        for (page in windowStart..windowEnd) {
            items.add(PagePaginationItem.PageNumber(page, isSelected = page == current))
        }

        if (windowEnd < totalPages) {
            if (windowEnd == totalPages - 2) {
                items.add(
                    PagePaginationItem.PageNumber(
                        totalPages - 1,
                        isSelected = current == totalPages - 1,
                    )
                )
            } else if (windowEnd < totalPages - 2) {
                items.add(
                    PagePaginationItem.Ellipsis(
                        jumpHintPage = minOf(totalPages - 1, (windowEnd + totalPages) / 2)
                    )
                )
            }
            items.add(PagePaginationItem.PageNumber(totalPages, isSelected = current == totalPages))
        }

        return items
    }
}

/**
 * Unified card-free Page reader for Pure Arabic, Pure Bangla, and Pure English modes. Renders
 * continuous Mushaf/book flowing prose where subsequent Ayahs continue on the same line, with
 * inline interactive Task buttons, a clean top "Mark All" bar, and website-style bottom pagination.
 */
@Composable
internal fun PureFlowingPageView(
    mode: PurePageReadingMode,
    pageNumber: Int,
    juzNumber: Int,
    ayahs: List<ReaderAyahItem>,
    surahsByNumber: Map<Int, SurahSummary>,
    quranSettings: QuranSettings,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onToggleAyahTrack: (surahNo: Int, ayahNo: Int, track: ReadingTrack) -> Unit,
    onToggleWholeUnitTrack: (ReadingTrack) -> Unit,
    onNavigatePage: (Int) -> Unit,
    onOpenPagePicker: () -> Unit,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(pageNumber) { listState.scrollToItem(0) }

    val surahChunks =
        remember(ayahs) {
            if (ayahs.isEmpty()) {
                emptyList()
            } else {
                buildList {
                    var currentSurah = ayahs.first().surahNumber
                    var currentList = mutableListOf<ReaderAyahItem>()
                    for (ayah in ayahs) {
                        if (ayah.surahNumber != currentSurah) {
                            add(PageSurahChunk(currentSurah, currentList))
                            currentSurah = ayah.surahNumber
                            currentList = mutableListOf()
                        }
                        currentList.add(ayah)
                    }
                    if (currentList.isNotEmpty()) {
                        add(PageSurahChunk(currentSurah, currentList))
                    }
                }
            }
        }

    val effectiveJuz = ayahs.firstOrNull()?.juzNumber ?: juzNumber

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp),
    ) {
        item(key = "page_top_action_header") {
            PurePageTopActionHeader(
                mode = mode,
                pageNumber = pageNumber,
                juzNumber = effectiveJuz,
                ayahs = ayahs,
                isDarkTheme = isDarkTheme,
                onToggleWholeUnitTrack = onToggleWholeUnitTrack,
            )
        }

        itemsIndexed(
            items = surahChunks,
            key = { _, chunk ->
                "chunk_${chunk.surahNumber}_${chunk.ayahs.firstOrNull()?.ayahId ?: 0}"
            },
        ) { chunkIndex, chunk ->
            val firstAyah = chunk.ayahs.firstOrNull() ?: return@itemsIndexed
            val surah = surahsByNumber[chunk.surahNumber]

            if (firstAyah.ayahNumber == 1) {
                if (surah != null) {
                    PureSurahHeader(
                        mode = mode,
                        surah = surah,
                        quranSettings = quranSettings,
                        fonts = fonts,
                        showTopDivider = chunkIndex > 0,
                    )
                }
            } else if (chunkIndex == 0) {
                PureSurahContinuationHeader(
                    mode = mode,
                    surah = surah,
                    surahNumber = chunk.surahNumber,
                    startAyah = firstAyah.ayahNumber,
                    fonts = fonts,
                )
            }

            PureSurahFlowingParagraph(
                mode = mode,
                ayahs = chunk.ayahs,
                quranSettings = quranSettings,
                fonts = fonts,
                isDarkTheme = isDarkTheme,
                onToggleAyahTrack = onToggleAyahTrack,
            )
        }

        item(key = "page_pagination_footer") {
            PagePaginationBar(
                currentPage = pageNumber,
                totalPages = 604,
                isDarkTheme = isDarkTheme,
                onSelectPage = onNavigatePage,
                onOpenPagePicker = onOpenPagePicker,
            )
        }
    }
}

@Composable
private fun PurePageTopActionHeader(
    mode: PurePageReadingMode,
    pageNumber: Int,
    juzNumber: Int,
    ayahs: List<ReaderAyahItem>,
    isDarkTheme: Boolean,
    onToggleWholeUnitTrack: (ReadingTrack) -> Unit,
) {
    val strings = LocalAppStrings.current
    val track = mode.track
    val trackColor = ReadingTrackColors.forTrack(track, isDarkTheme)
    val readCount = ayahs.count { track in it.completedTracks }
    val allDone = ayahs.isNotEmpty() && readCount == ayahs.size
    val checkTint = if (isDarkTheme) Color(0xFF0F172A) else Color.White

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.pageOutOfTotalLabel(pageNumber, 604),
                    style =
                        MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                        "${strings.juzUnitTitle(juzNumber)} · ${strings.ayahCountLabel(ayahs.size)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (ayahs.isNotEmpty()) {
                Surface(
                    onClick = { onToggleWholeUnitTrack(track) },
                    shape = RoundedCornerShape(10.dp),
                    color =
                        if (allDone) trackColor.copy(alpha = 0.16f)
                        else trackColor.copy(alpha = 0.085f),
                    border =
                        BorderStroke(
                            width = 1.dp,
                            color =
                                if (allDone) trackColor.copy(alpha = 0.72f)
                                else trackColor.copy(alpha = 0.35f),
                        ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier.size(15.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (allDone) trackColor else Color.Transparent)
                                    .then(
                                        if (!allDone) {
                                            Modifier.border(
                                                width = 1.4.dp,
                                                color = trackColor.copy(alpha = 0.72f),
                                                shape = RoundedCornerShape(4.dp),
                                            )
                                        } else {
                                            Modifier
                                        }
                                    ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (allDone) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_check),
                                    contentDescription = null,
                                    tint = checkTint,
                                    modifier = Modifier.size(10.dp),
                                )
                            }
                        }

                        Text(
                            text =
                                if (allDone) {
                                    strings.allMarkedPageAction(readCount, ayahs.size)
                                } else {
                                    strings.markAllPageAction(readCount, ayahs.size)
                                },
                            style =
                                MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp,
                                ),
                            color = trackColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            thickness = 0.6.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.32f),
        )
    }
}

@Composable
private fun PureSurahContinuationHeader(
    mode: PurePageReadingMode,
    surah: SurahSummary?,
    surahNumber: Int,
    startAyah: Int,
    fonts: QuranFontFamilies,
) {
    val strings = LocalAppStrings.current
    val surahTitle =
        when (mode) {
            PurePageReadingMode.ARABIC ->
                surah?.nameArabic?.ifBlank { surah.nameEnglish } ?: "سورة $surahNumber"
            PurePageReadingMode.BANGLA ->
                surah?.nameBangla?.ifBlank { surah.nameEnglish }
                    ?: "সূরা ${strings.formatNumber(surahNumber)}"
            PurePageReadingMode.ENGLISH -> surah?.nameEnglish ?: "Surah $surahNumber"
        }

    Column(
        modifier =
            Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = surahTitle,
                style =
                    MaterialTheme.typography.labelLarge.copy(
                        fontFamily =
                            when (mode) {
                                PurePageReadingMode.ARABIC -> fonts.arabicUi
                                PurePageReadingMode.BANGLA -> fonts.banglaUi
                                PurePageReadingMode.ENGLISH -> FontFamily.Default
                            },
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    ),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = strings.continuedFromAyahLabel(startAyah),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
        )
    }
}

@Composable
private fun PureSurahHeader(
    mode: PurePageReadingMode,
    surah: SurahSummary,
    quranSettings: QuranSettings,
    fonts: QuranFontFamilies,
    showTopDivider: Boolean,
) {
    val strings = LocalAppStrings.current
    val calligraphy =
        remember(surah.surahNumber) {
            SurahCalligraphy.glyphFor(surah.surahNumber, includeSurahPrefix = true)
        }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (showTopDivider) {
            HorizontalDivider(
                thickness = 0.8.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        when (mode) {
            PurePageReadingMode.ARABIC -> {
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
                } else {
                    Text(
                        text = surah.nameArabic.ifBlank { surah.nameEnglish },
                        style =
                            MaterialTheme.typography.titleMedium.copy(
                                fontFamily = fonts.arabicUi,
                                fontWeight = FontWeight.Bold,
                            ),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                    )
                }

                if (surah.surahNumber != 1 && surah.surahNumber != 9) {
                    val bismillah =
                        if (quranSettings.arabicScript == QuranArabicScript.INDOPAK) {
                            PURE_BISMILLAH_INDOPAK
                        } else {
                            PURE_BISMILLAH_UTHMANI
                        }
                    Text(
                        text = bismillah,
                        style =
                            TextStyle(
                                fontFamily = fonts.quranFontFor(quranSettings.arabicFont),
                                fontSize =
                                    (quranSettings.arabicFontSizeSp - 2f).coerceAtLeast(20f).sp,
                                lineHeight = (quranSettings.arabicFontSizeSp * 1.45f).sp,
                                textDirection = TextDirection.Rtl,
                            ),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            PurePageReadingMode.BANGLA -> {
                val bnName = surah.nameBangla.ifBlank { surah.nameEnglish }
                Text(
                    text =
                        if (surah.meaningBangla.isNotBlank()) {
                            "${strings.formatNumber(surah.surahNumber)}. $bnName · ${surah.meaningBangla}"
                        } else {
                            "${strings.formatNumber(surah.surahNumber)}. $bnName"
                        },
                    style =
                        MaterialTheme.typography.titleMedium.copy(
                            fontFamily = fonts.banglaUi,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                        ),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
                if (surah.surahNumber != 1 && surah.surahNumber != 9) {
                    Text(
                        text = PURE_BISMILLAH_BANGLA,
                        style =
                            MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = fonts.banglaUi,
                                fontWeight = FontWeight.Medium,
                                fontSize = quranSettings.translationFontSizeSp.sp,
                            ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            PurePageReadingMode.ENGLISH -> {
                Text(
                    text =
                        if (surah.meaningEnglish.isNotBlank()) {
                            "${surah.surahNumber}. ${surah.nameEnglish} · ${surah.meaningEnglish}"
                        } else {
                            "${surah.surahNumber}. ${surah.nameEnglish}"
                        },
                    style =
                        MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                        ),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
                if (surah.surahNumber != 1 && surah.surahNumber != 9) {
                    Text(
                        text = PURE_BISMILLAH_ENGLISH,
                        style =
                            MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = quranSettings.translationFontSizeSp.sp,
                            ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
        HorizontalDivider(
            thickness = 0.6.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
        )
    }
}

@Composable
private fun PureSurahFlowingParagraph(
    mode: PurePageReadingMode,
    ayahs: List<ReaderAyahItem>,
    quranSettings: QuranSettings,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onToggleAyahTrack: (surahNo: Int, ayahNo: Int, track: ReadingTrack) -> Unit,
) {
    val strings = LocalAppStrings.current
    val track = mode.track
    val trackColor = ReadingTrackColors.forTrack(track, isDarkTheme)
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val footnoteAccent = MaterialTheme.colorScheme.primary
    val checkTint = if (isDarkTheme) Color(0xFF0F172A) else Color.White
    val density = LocalDensity.current

    val pillTextFontSp =
        remember(mode, quranSettings.arabicFontSizeSp, quranSettings.translationFontSizeSp) {
            when (mode) {
                PurePageReadingMode.ARABIC ->
                    (quranSettings.arabicFontSizeSp * 0.42f).coerceIn(11f, 14f)
                PurePageReadingMode.BANGLA,
                PurePageReadingMode.ENGLISH ->
                    (quranSettings.translationFontSizeSp * 0.72f).coerceIn(10.5f, 13.5f)
            }
        }
    val pillHeightSp =
        remember(mode, pillTextFontSp) {
            when (mode) {
                PurePageReadingMode.ARABIC -> pillTextFontSp + 12f
                PurePageReadingMode.BANGLA,
                PurePageReadingMode.ENGLISH -> pillTextFontSp + 11f
            }
        }
    val checkBoxDp = with(density) { (pillTextFontSp * 0.90f).sp.toDp() }
    val checkIconDp = with(density) { (pillTextFontSp * 0.62f).sp.toDp() }

    if (mode == PurePageReadingMode.ARABIC) {
        val badgeFontSp = (quranSettings.arabicFontSizeSp * 0.44f).coerceIn(11.5f, 14.5f)
        val doneSet =
            remember(ayahs, track) {
                ayahs.filter { track in it.completedTracks }.map { "ayah_${it.ayahId}" }.toSet()
            }
        val arabicProse =
            remember(
                ayahs,
                quranSettings,
                isDarkTheme,
                onSurfaceColor,
                trackColor,
                checkTint,
                badgeFontSp,
            ) {
                buildAnnotatedString {
                    ayahs.forEachIndexed { idx, ayah ->
                        val isDone = track in ayah.completedTracks
                        val highlightBg =
                            if (isDone) {
                                trackColor.copy(alpha = if (isDarkTheme) 0.14f else 0.085f)
                            } else {
                                Color.Transparent
                            }
                        if (idx > 0) {
                            append("  ")
                        }

                        val useTajweed =
                            quranSettings.showTajweedColors && !ayah.tajweedMarkup.isNullOrBlank()
                        if (useTajweed) {
                            val easternDigits =
                                localizeDigits(ayah.ayahNumber.toString(), AppLanguage.ARABIC)
                            val marker =
                                if (quranSettings.arabicScript == QuranArabicScript.INDOPAK) {
                                    "\u06DD$easternDigits"
                                } else {
                                    easternDigits
                                }
                            val tajweedText =
                                TajweedAndFootnoteParser.parseTajweedMarkup(
                                    markup = ayah.tajweedMarkup.orEmpty(),
                                    baseColor = onSurfaceColor,
                                    isDarkTheme = isDarkTheme,
                                    trailingAyahMarker = marker,
                                )
                            withStyle(SpanStyle(background = highlightBg)) { append(tajweedText) }
                        } else {
                            val tintedColor =
                                if (isDone) {
                                    lerp(onSurfaceColor, trackColor, 0.25f)
                                } else {
                                    onSurfaceColor
                                }
                            withStyle(SpanStyle(color = tintedColor, background = highlightBg)) {
                                append(ayah.arabicPlainText)
                            }
                        }

                        append("\u200F\u00A0")

                        val badgeFg = if (isDone) checkTint else trackColor
                        val badgeSymbol = if (isDone) "✓" else "○"
                        val badgeText = "\u200F\u00A0$badgeSymbol\u00A0${ayah.ayahNumber}\u00A0"

                        withLink(
                            LinkAnnotation.Clickable(
                                tag = "ayah_${ayah.ayahId}",
                                styles =
                                    TextLinkStyles(
                                        style =
                                            SpanStyle(
                                                fontFamily = FontFamily.Default,
                                                fontSize = badgeFontSp.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = badgeFg,
                                                background = Color.Transparent,
                                                baselineShift = BaselineShift(0.32f),
                                            )
                                    ),
                                linkInteractionListener = {
                                    onToggleAyahTrack(ayah.surahNumber, ayah.ayahNumber, track)
                                },
                            )
                        ) {
                            append(badgeText)
                        }
                    }
                }
            }

        val arabicStyle =
            TextStyle(
                fontFamily = fonts.quranFontFor(quranSettings.arabicFont),
                fontSize = quranSettings.arabicFontSizeSp.sp,
                lineHeight = (quranSettings.arabicFontSizeSp * 1.9f).sp,
                color = onSurfaceColor,
                textAlign = TextAlign.Right,
                textDirection = TextDirection.Rtl,
            )

        var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
        val pillHeightPx = with(density) { (badgeFontSp * 1.85f).sp.toPx() }
        val pillCornerPx = with(density) { 8.dp.toPx() }
        val pillStrokePx = with(density) { 0.9.dp.toPx() }
        val pendingPillBg = trackColor.copy(alpha = if (isDarkTheme) 0.14f else 0.085f)
        val pendingPillBorder = trackColor.copy(alpha = 0.36f)
        val donePillBorder = trackColor.copy(alpha = 0.85f)

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = arabicProse,
                style = arabicStyle,
                onTextLayout = { textLayoutResult = it },
                modifier =
                    Modifier.fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .drawBehind {
                            val layout = textLayoutResult ?: return@drawBehind
                            val links = arabicProse.getLinkAnnotations(0, arabicProse.length)
                            for (link in links) {
                                val clickable = link.item as? LinkAnnotation.Clickable ?: continue
                                if (link.start >= link.end) continue
                                val bounds =
                                    layout.getPathForRange(link.start, link.end).getBounds()
                                if (bounds.width <= 0f || bounds.height <= 0f) continue
                                val isPillDone = clickable.tag in doneSet
                                val topY = bounds.center.y - (pillHeightPx / 2f)
                                val topLeft = Offset(bounds.left, topY)
                                val pillSize = Size(bounds.width, pillHeightPx)
                                val radius = CornerRadius(pillCornerPx, pillCornerPx)

                                drawRoundRect(
                                    color = if (isPillDone) trackColor else pendingPillBg,
                                    topLeft = topLeft,
                                    size = pillSize,
                                    cornerRadius = radius,
                                )
                                drawRoundRect(
                                    color = if (isPillDone) donePillBorder else pendingPillBorder,
                                    topLeft = topLeft,
                                    size = pillSize,
                                    cornerRadius = radius,
                                    style = Stroke(width = pillStrokePx),
                                )
                            }
                        },
            )
        }
        return
    }

    val (annotatedProse, inlineContent) =
        remember(
            mode,
            ayahs,
            quranSettings,
            isDarkTheme,
            onSurfaceColor,
            trackColor,
            footnoteAccent,
            strings.language,
            pillTextFontSp,
            pillHeightSp,
            checkBoxDp,
            checkIconDp,
        ) {
            val inlineMap = linkedMapOf<String, InlineTextContent>()
            val built = buildAnnotatedString {
                ayahs.forEachIndexed { idx, ayah ->
                    val isDone = track in ayah.completedTracks
                    val highlightBg =
                        if (isDone) {
                            trackColor.copy(alpha = if (isDarkTheme) 0.14f else 0.085f)
                        } else {
                            Color.Transparent
                        }

                    if (idx > 0) {
                        append("  ")
                    }

                    when (mode) {
                        PurePageReadingMode.ARABIC -> {
                            val useTajweed =
                                quranSettings.showTajweedColors &&
                                    !ayah.tajweedMarkup.isNullOrBlank()
                            if (useTajweed) {
                                val easternDigits =
                                    localizeDigits(ayah.ayahNumber.toString(), AppLanguage.ARABIC)
                                val marker =
                                    if (quranSettings.arabicScript == QuranArabicScript.INDOPAK) {
                                        "\u06DD$easternDigits"
                                    } else {
                                        easternDigits
                                    }
                                val tajweedText =
                                    TajweedAndFootnoteParser.parseTajweedMarkup(
                                        markup = ayah.tajweedMarkup.orEmpty(),
                                        baseColor = onSurfaceColor,
                                        isDarkTheme = isDarkTheme,
                                        trailingAyahMarker = marker,
                                    )
                                withStyle(SpanStyle(background = highlightBg)) {
                                    append(tajweedText)
                                }
                            } else {
                                val tintedColor =
                                    if (isDone) {
                                        lerp(onSurfaceColor, trackColor, 0.25f)
                                    } else {
                                        onSurfaceColor
                                    }
                                withStyle(
                                    SpanStyle(color = tintedColor, background = highlightBg)
                                ) {
                                    append(ayah.arabicPlainText)
                                }
                            }
                            append("\u200F\u00A0")
                        }

                        PurePageReadingMode.BANGLA,
                        PurePageReadingMode.ENGLISH -> {
                            val rawText =
                                if (mode == PurePageReadingMode.BANGLA) {
                                    ayah.banglaTranslation?.rawText.orEmpty()
                                } else {
                                    val chosen =
                                        ayah.englishTranslations.firstOrNull {
                                            it.editionId in quranSettings.enabledEnglishEditions
                                        } ?: ayah.englishTranslations.firstOrNull()
                                    chosen?.rawText.orEmpty()
                                }
                            val cleanRaw = normalizeInlineProse(rawText)
                            val parsed =
                                TajweedAndFootnoteParser.parseTranslation(
                                    rawText = cleanRaw,
                                    footnotesJson = null,
                                    footnoteColor = footnoteAccent,
                                )
                            val textColor =
                                if (isDone) {
                                    lerp(onSurfaceColor, trackColor, 0.18f)
                                } else {
                                    onSurfaceColor.copy(alpha = 0.94f)
                                }
                            withStyle(SpanStyle(color = textColor, background = highlightBg)) {
                                append(parsed.text)
                            }
                            append("\u00A0")
                        }
                    }

                    val pillLabel =
                        when (mode) {
                            PurePageReadingMode.ARABIC -> ayah.ayahNumber.toString()
                            PurePageReadingMode.BANGLA ->
                                "${localizeDigits(ayah.ayahNumber.toString(), AppLanguage.BANGLA)}·${ayah.ayahNumber}"
                            PurePageReadingMode.ENGLISH -> ayah.ayahNumber.toString()
                        }
                    val charWidthFactor = if (mode == PurePageReadingMode.BANGLA) 0.74f else 0.68f
                    val pillWidthSp =
                        (pillTextFontSp * 0.90f) +
                            17f +
                            (pillLabel.length * pillTextFontSp * charWidthFactor) +
                            4f
                    val inlineKey = "ayah_task_${ayah.ayahId}"

                    appendInlineContent(inlineKey, "[$pillLabel]")
                    inlineMap[inlineKey] =
                        InlineTextContent(
                            placeholder =
                                Placeholder(
                                    width = pillWidthSp.sp,
                                    height = pillHeightSp.sp,
                                    placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter,
                                )
                        ) {
                            InlineAyahTaskPill(
                                label = pillLabel,
                                checked = isDone,
                                trackColor = trackColor,
                                checkTint = checkTint,
                                textFontFamily =
                                    if (mode == PurePageReadingMode.BANGLA) fonts.banglaUi
                                    else FontFamily.Default,
                                textFontSp = pillTextFontSp,
                                checkBoxSize = checkBoxDp,
                                checkIconSize = checkIconDp,
                                isDarkTheme = isDarkTheme,
                                onClick = {
                                    onToggleAyahTrack(ayah.surahNumber, ayah.ayahNumber, track)
                                },
                            )
                        }
                }
            }
            built to inlineMap
        }

    val targetDirection =
        if (mode == PurePageReadingMode.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
    val textStyle =
        when (mode) {
            PurePageReadingMode.ARABIC ->
                TextStyle(
                    fontFamily = fonts.quranFontFor(quranSettings.arabicFont),
                    fontSize = quranSettings.arabicFontSizeSp.sp,
                    lineHeight = (quranSettings.arabicFontSizeSp * 1.85f).sp,
                    color = onSurfaceColor,
                    textAlign = TextAlign.Right,
                    textDirection = TextDirection.Rtl,
                )
            PurePageReadingMode.BANGLA ->
                MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = fonts.banglaUi,
                    fontSize = quranSettings.translationFontSizeSp.sp,
                    lineHeight = maxOf(quranSettings.translationFontSizeSp * 1.75f, 27f).sp,
                    color = onSurfaceColor,
                    textAlign = TextAlign.Left,
                    textDirection = TextDirection.Ltr,
                )
            PurePageReadingMode.ENGLISH ->
                MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = FontFamily.Default,
                    fontSize = quranSettings.translationFontSizeSp.sp,
                    lineHeight = maxOf(quranSettings.translationFontSizeSp * 1.75f, 27f).sp,
                    color = onSurfaceColor,
                    textAlign = TextAlign.Left,
                    textDirection = TextDirection.Ltr,
                )
        }

    CompositionLocalProvider(LocalLayoutDirection provides targetDirection) {
        Text(
            text = annotatedProse,
            inlineContent = inlineContent,
            style = textStyle,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        )
    }
}

@Composable
private fun InlineAyahTaskPill(
    label: String,
    checked: Boolean,
    trackColor: Color,
    checkTint: Color,
    textFontFamily: FontFamily,
    textFontSp: Float,
    checkBoxSize: androidx.compose.ui.unit.Dp,
    checkIconSize: androidx.compose.ui.unit.Dp,
    isDarkTheme: Boolean,
    onClick: () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 1.dp, vertical = 1.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                onClick = onClick,
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(7.dp),
                color =
                    if (checked) {
                        trackColor.copy(alpha = if (isDarkTheme) 0.24f else 0.16f)
                    } else {
                        trackColor.copy(alpha = if (isDarkTheme) 0.12f else 0.08f)
                    },
                border =
                    BorderStroke(
                        width = if (checked) 1.dp else 0.85.dp,
                        color =
                            if (checked) trackColor.copy(alpha = 0.72f)
                            else trackColor.copy(alpha = 0.35f),
                    ),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier =
                            Modifier.size(checkBoxSize)
                                .clip(RoundedCornerShape(3.5.dp))
                                .background(if (checked) trackColor else Color.Transparent)
                                .then(
                                    if (!checked) {
                                        Modifier.border(
                                            width = 1.2.dp,
                                            color = trackColor.copy(alpha = 0.72f),
                                            shape = RoundedCornerShape(3.5.dp),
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
                                contentDescription = null,
                                tint = checkTint,
                                modifier = Modifier.size(checkIconSize),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(3.dp))

                    Text(
                        text = label,
                        style =
                            MaterialTheme.typography.labelSmall.copy(
                                fontFamily = textFontFamily,
                                fontSize = textFontSp.sp,
                                lineHeight = (textFontSp + 2f).sp,
                                fontWeight = if (checked) FontWeight.Bold else FontWeight.SemiBold,
                            ),
                        color = if (checked) trackColor else trackColor.copy(alpha = 0.88f),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

/**
 * Clean, card-free website-style multi-page pagination bar (`‹ 1 … 4 [5] 6 … 604 ›`) keeping the
 * currently active page clearly selected and allowing direct page jumps.
 */
@Composable
internal fun PagePaginationBar(
    currentPage: Int,
    totalPages: Int = 604,
    isDarkTheme: Boolean,
    onSelectPage: (Int) -> Unit,
    onOpenPagePicker: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val activeTextColor = if (isDarkTheme) Color(0xFF0F172A) else Color.White

    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalDivider(
            thickness = 0.6.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.32f),
        )

        Spacer(modifier = Modifier.height(14.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
            val siblingCount = if (maxWidth >= 500.dp) 2 else 1
            val items =
                remember(currentPage, totalPages, siblingCount) {
                    PaginationCalculator.computeItems(
                        currentPage = currentPage,
                        totalPages = totalPages,
                        siblingCount = siblingCount,
                    )
                }
            val hasPrev = currentPage > 1
            val hasNext = currentPage < totalPages

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).widthIn(min = maxWidth),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
            ) {
                // Previous page arrow button
                Box(
                    modifier =
                        Modifier.size(width = 30.dp, height = 34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = hasPrev) { onSelectPage(currentPage - 1) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_arrow_back),
                        contentDescription = strings.previousUnitLabel,
                        tint =
                            if (hasPrev) {
                                primaryColor
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            },
                        modifier =
                            Modifier.size(16.dp).rotate(if (strings.language.isRtl) 180f else 0f),
                    )
                }

                for (item in items) {
                    when (item) {
                        is PagePaginationItem.PageNumber -> {
                            val selected = item.isSelected
                            Box(
                                modifier =
                                    Modifier.widthIn(min = 30.dp)
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            color =
                                                if (selected) primaryColor else Color.Transparent
                                        )
                                        .clickable(enabled = !selected) { onSelectPage(item.page) }
                                        .padding(horizontal = 7.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = strings.formatNumber(item.page),
                                    style =
                                        MaterialTheme.typography.labelMedium.copy(
                                            fontWeight =
                                                if (selected) FontWeight.Bold
                                                else FontWeight.Medium,
                                            fontSize = 12.5.sp,
                                        ),
                                    color =
                                        if (selected) {
                                            activeTextColor
                                        } else {
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f)
                                        },
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }

                        is PagePaginationItem.Ellipsis -> {
                            Box(
                                modifier =
                                    Modifier.widthIn(min = 24.dp)
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(onClick = onOpenPagePicker)
                                        .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "…",
                                    style =
                                        MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                        ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                // Next page arrow button
                Box(
                    modifier =
                        Modifier.size(width = 30.dp, height = 34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = hasNext) { onSelectPage(currentPage + 1) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_arrow_back),
                        contentDescription = strings.nextUnitLabel,
                        tint =
                            if (hasNext) {
                                primaryColor
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            },
                        modifier =
                            Modifier.size(16.dp).rotate(if (strings.language.isRtl) 0f else 180f),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text =
                "${strings.pageOutOfTotalLabel(currentPage, totalPages)} · ${strings.goToPageLabel}",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = primaryColor.copy(alpha = 0.85f),
            modifier =
                Modifier.clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpenPagePicker)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

private fun normalizeInlineProse(raw: String): String =
    raw.replace('\r', ' ').replace('\n', ' ').trim()
