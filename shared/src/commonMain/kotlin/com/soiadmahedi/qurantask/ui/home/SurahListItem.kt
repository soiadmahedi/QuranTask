package com.soiadmahedi.qurantask.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soiadmahedi.qurantask.domain.model.ReadingTrack
import com.soiadmahedi.qurantask.domain.model.SurahSummary
import com.soiadmahedi.qurantask.domain.model.SurahTrackProgress
import com.soiadmahedi.qurantask.domain.model.progressPercentOf
import com.soiadmahedi.qurantask.ui.i18n.LocalAppStrings
import com.soiadmahedi.qurantask.ui.theme.QuranFontFamilies
import com.soiadmahedi.qurantask.ui.theme.SurahCalligraphy

/**
 * Shared flat card container for Home feed items: clean rounded corners, thin hairline border,
 * and zero shadow/tonal elevation.
 */
@Composable
internal fun HomeListCard(
    isDarkTheme: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val containerColor = if (isDarkTheme) {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(
        alpha = if (isDarkTheme) 0.72f else 0.85f,
    )
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(width = 0.85.dp, color = borderColor),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content,
        )
    }
}

/**
 * Clean, uncluttered Surah card showing localized names, `suracon.ttf` calligraphy,
 * and a single segmented multi-track progress bar + readable percentage summary.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SurahListItem(
    surah: SurahSummary,
    progress: SurahTrackProgress,
    enabledTracks: List<ReadingTrack>,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onClick: (SurahSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val calligraphy = remember(surah.surahNumber) {
        SurahCalligraphy.glyphFor(surah.surahNumber, includeSurahPrefix = true)
    }
    val revelationLabel = strings.revelationLabel(surah.revelationType)
    val ayahLabel = strings.ayahCountLabel(surah.ayahCount)

    val englishHeader = buildAnnotatedString {
        withStyle(
            SpanStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
            )
        ) {
            append(surah.nameEnglish)
        }
        if (surah.meaningEnglish.isNotBlank()) {
            withStyle(
                SpanStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            ) {
                append(" · ")
                append(surah.meaningEnglish)
            }
        }
    }

    HomeListCard(
        isDarkTheme = isDarkTheme,
        onClick = { onClick(surah) },
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SurahNumberEmblem(displayNumber = strings.formatNumber(surah.surahNumber))

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = englishHeader,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (surah.nameBangla.isNotBlank()) {
                        val banglaLine = if (surah.meaningBangla.isNotBlank()) {
                            "${surah.nameBangla} · ${surah.meaningBangla}"
                        } else {
                            surah.nameBangla
                        }
                        Text(
                            text = banglaLine,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = fonts.banglaUi,
                                fontSize = 13.5.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Text(
                        text = "$revelationLabel · $ayahLabel",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                if (calligraphy.isNotEmpty()) {
                    Text(
                        text = calligraphy,
                        style = TextStyle(
                            fontFamily = fonts.surahCalligraphy,
                            fontSize = 28.sp,
                            lineHeight = 32.sp,
                            textDirection = TextDirection.Ltr,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.End,
                    )
                }
            }

            if (enabledTracks.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (track in enabledTracks) {
                            ReadingProgressBar(
                                fraction = progress.fractionFor(track),
                                height = 5.5.dp,
                                barColor = ReadingTrackColors.forTrack(track, isDarkTheme),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        for (track in enabledTracks) {
                            val readCount = progress.readFor(track)
                            val percent = progressPercentOf(readCount, progress.totalAyahs)
                            TrackCompactBadge(
                                label = strings.trackShortLabel(track),
                                percentText = strings.formatPercent(percent),
                                dotColor = ReadingTrackColors.forTrack(track, isDarkTheme),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackCompactBadge(
    label: String,
    percentText: String,
    dotColor: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Text(
            text = "$label $percentText",
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                lineHeight = 15.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun SurahNumberEmblem(displayNumber: String) {
    Box(
        modifier = Modifier.size(38.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(27.dp)
                .rotate(45f)
                .background(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(6.dp),
                ),
        )
        Text(
            text = displayNumber,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
            ),
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
