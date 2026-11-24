package com.soiadmahedi.qurantask.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.domain.model.LastReadPosition
import com.soiadmahedi.qurantask.domain.model.ReadingReportSummary
import com.soiadmahedi.qurantask.domain.model.ReadingTrack
import com.soiadmahedi.qurantask.domain.model.SurahSummary
import com.soiadmahedi.qurantask.domain.model.TrackReportCounts
import com.soiadmahedi.qurantask.ui.i18n.LocalAppStrings
import org.jetbrains.compose.resources.painterResource
import qurantask.shared.generated.resources.Res
import qurantask.shared.generated.resources.ic_arrow_back
import qurantask.shared.generated.resources.icon_quran_task

/**
 * Track indicator colors shared across the Home report, Surah progress bars, and Reader checkboxes.
 */
object ReadingTrackColors {
    val ArabicLight = Color(0xFF059669)
    val ArabicDark = Color(0xFF10B981)
    val BanglaLight = Color(0xFF0284C7)
    val BanglaDark = Color(0xFF38BDF8)
    val EnglishLight = Color(0xFFD97706)
    val EnglishDark = Color(0xFFFBBF24)
    val TafsirLight = Color(0xFF7C3AED)
    val TafsirDark = Color(0xFFA78BFA)

    fun arabic(isDark: Boolean): Color = if (isDark) ArabicDark else ArabicLight
    fun bangla(isDark: Boolean): Color = if (isDark) BanglaDark else BanglaLight
    fun english(isDark: Boolean): Color = if (isDark) EnglishDark else EnglishLight
    fun tafsir(isDark: Boolean): Color = if (isDark) TafsirDark else TafsirLight

    fun forTrack(track: ReadingTrack, isDark: Boolean): Color = when (track) {
        ReadingTrack.ARABIC -> arabic(isDark)
        ReadingTrack.BANGLA -> bangla(isDark)
        ReadingTrack.ENGLISH -> english(isDark)
        ReadingTrack.TAFSIR -> tafsir(isDark)
    }
}

/**
 * Clean, interactive reading report section with a prominent Daily Goal bar,
 * collapsible detailed period breakdown, overall progress, and one-tap Last Read continuation.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReadingReportSection(
    report: ReadingReportSummary,
    lastRead: LastReadPosition?,
    lastReadSurah: SurahSummary?,
    enabledTracks: List<ReadingTrack>,
    isDarkTheme: Boolean,
    onContinueLastRead: (SurahSummary, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val todayFilteredTotal = report.today.totalFor(enabledTracks)
    val filteredGoalFraction = report.dailyGoalFractionFor(enabledTracks)
    val overallFilteredRead = report.overallCompleted.totalFor(enabledTracks)
    val overallTarget = report.overallTargetFor(enabledTracks)
    val overallFraction = report.overallFractionFor(enabledTracks)
    val overallPercentText = strings.formatOverallPercent(overallFilteredRead, overallTarget)

    val lifetime = report.lifetime
    var showDetails by rememberSaveable { mutableStateOf(false) }
    var showYearlyAndAllTime by rememberSaveable { mutableStateOf(false) }

    val durationText = strings.formatUsageDuration(
        years = lifetime.yearsSpan,
        months = lifetime.monthsSpan,
        days = lifetime.daysSpan,
    )
    val recordSummaryText = if (lifetime.firstRecordedDate != null) {
        val dateFormatted = strings.formatReadableIsoDate(lifetime.firstRecordedDate)
        strings.recordingSinceLabel(dateFormatted, durationText)
    } else {
        strings.recordingStartingToday
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.reportSectionTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                ) {
                    Text(
                        text = strings.dailyGoalLabel(todayFilteredTotal, report.dailyGoalAyahs),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            ReadingProgressBar(
                fraction = filteredGoalFraction,
                height = 8.dp,
            )

            // Compact interactive stats + expand/collapse trigger
            Surface(
                onClick = { showDetails = !showDetails },
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDarkTheme) 0.36f else 0.52f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.icon_quran_task),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = recordSummaryText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = strings.activeDaysBadge(lifetime.totalActiveDays),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                            )

                            if (lifetime.currentStreakDays > 0) {
                                Text(
                                    text = "• ${strings.streakBadge(lifetime.currentStreakDays)}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            if (lifetime.longestStreakDays > 1) {
                                Text(
                                    text = "• ${strings.bestStreakLabel(lifetime.longestStreakDays)}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = if (showDetails) "▲" else "▼",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            AnimatedVisibility(
                visible = showDetails,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (!showYearlyAndAllTime) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            },
                            onClick = { showYearlyAndAllTime = false },
                        ) {
                            Text(
                                text = strings.periodToggleTodayAndMonth,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (!showYearlyAndAllTime) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.5.sp,
                                ),
                                color = if (!showYearlyAndAllTime) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (showYearlyAndAllTime) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            },
                            onClick = { showYearlyAndAllTime = true },
                        ) {
                            Text(
                                text = strings.periodToggleYearAndAll,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (showYearlyAndAllTime) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.5.sp,
                                ),
                                color = if (showYearlyAndAllTime) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val col1Title = if (showYearlyAndAllTime) strings.yearlyReportTitle else strings.dailyReportTitle
                        val col1Counts = if (showYearlyAndAllTime) lifetime.thisYear else report.today

                        val col2Title = if (showYearlyAndAllTime) strings.allTimeReportTitle else strings.monthlyReportTitle
                        val col2Counts = if (showYearlyAndAllTime) lifetime.allTimeLogs else report.thisMonth

                        PeriodReportColumn(
                            title = col1Title,
                            counts = col1Counts,
                            enabledTracks = enabledTracks,
                            isDarkTheme = isDarkTheme,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp),
                        )

                        VerticalDivider(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(vertical = 4.dp),
                            thickness = 1.dp,
                            color = dividerColor,
                        )

                        PeriodReportColumn(
                            title = col2Title,
                            counts = col2Counts,
                            enabledTracks = enabledTracks,
                            isDarkTheme = isDarkTheme,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp),
                        )
                    }

                    if (overallTarget > 0) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = strings.overallProgressTitle,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.overallProgressLabel(
                                        overallFilteredRead,
                                        overallTarget,
                                        overallPercentText,
                                    ),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                )
                            }

                            ReadingProgressBar(
                                fraction = overallFraction,
                                height = 7.dp,
                            )
                        }
                    }
                }
            }
        }

        if (lastRead != null && lastReadSurah != null) {
            HorizontalDivider(thickness = 0.8.dp, color = dividerColor)
            LastReadQuickRow(
                lastRead = lastRead,
                surah = lastReadSurah,
                isDarkTheme = isDarkTheme,
                onClick = { onContinueLastRead(lastReadSurah, lastRead.ayahNumber) },
            )
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = dividerColor,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = strings.allSurahsSectionTitle,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (track in enabledTracks) {
                    TrackLegendDot(
                        label = strings.trackShortLabel(track),
                        dotColor = ReadingTrackColors.forTrack(track, isDarkTheme),
                    )
                }
            }
        }
    }
}

@Composable
private fun LastReadQuickRow(
    lastRead: LastReadPosition,
    surah: SurahSummary,
    isDarkTheme: Boolean,
    onClick: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val trackColor = ReadingTrackColors.forTrack(lastRead.track, isDarkTheme)
    val surahDisplayName = when (strings.language) {
        AppLanguage.BANGLA -> if (surah.nameBangla.isNotBlank()) surah.nameBangla else surah.nameEnglish
        AppLanguage.ARABIC -> if (surah.nameArabic.isNotBlank()) surah.nameArabic else surah.nameEnglish
        AppLanguage.ENGLISH -> surah.nameEnglish
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.06f))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(trackColor),
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "${strings.lastReadTitle} • ${strings.trackShortLabel(lastRead.track)}",
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "$surahDisplayName · ${strings.lastReadAyahLabel(lastRead.ayahNumber)}",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = strings.continueReadingLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                    ),
                    color = MaterialTheme.colorScheme.primary,
                )
                Icon(
                    painter = painterResource(Res.drawable.ic_arrow_back),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(15.dp)
                        .rotate(if (strings.language.isRtl) 0f else 180f),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PeriodReportColumn(
    title: String,
    counts: TrackReportCounts,
    enabledTracks: List<ReadingTrack>,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val filteredTotal = counts.totalFor(enabledTracks)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = strings.formatNumber(filteredTotal),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    lineHeight = 24.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = strings.ayahsReadUnit,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 2.dp),
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            for (track in enabledTracks) {
                TrackCountInline(
                    label = strings.trackShortLabel(track),
                    count = strings.formatNumber(counts.countFor(track)),
                    dotColor = ReadingTrackColors.forTrack(track, isDarkTheme),
                )
            }
        }
    }
}

@Composable
private fun TrackCountInline(
    label: String,
    count: String,
    dotColor: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.5.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$label $count",
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun TrackLegendDot(
    label: String,
    dotColor: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
internal fun ReadingProgressBar(
    fraction: Float,
    height: Dp,
    barColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
) {
    val safeFraction = fraction.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
    ) {
        if (safeFraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(safeFraction)
                    .clip(RoundedCornerShape(50))
                    .background(barColor),
            )
        }
    }
}
