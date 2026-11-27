package com.soiadmahedi.qurantask.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soiadmahedi.qurantask.data.repository.SurahReaderRepository
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.domain.model.TajweedRuleItem
import com.soiadmahedi.qurantask.ui.i18n.LocalAppStrings
import com.soiadmahedi.qurantask.ui.navigation.PlatformBackHandler
import com.soiadmahedi.qurantask.ui.theme.QuranFontFamilies
import org.jetbrains.compose.resources.painterResource
import qurantask.shared.generated.resources.Res
import qurantask.shared.generated.resources.ic_arrow_back

/**
 * Clean, card-free Surface screen explaining the 15 Tajweed rules from `quran_extras.db`'s
 * `tajweed_rules` table with color keys, Arabic examples, live highlighted sample ayahs,
 * and one-tap navigation to the reference Ayah.
 */
@Composable
fun TajweedGuideScreen(
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onOpenReferenceAyah: (surahNo: Int, ayahNo: Int) -> Unit,
    onBack: () -> Unit,
) {
    PlatformBackHandler(enabled = true, onBack = onBack)

    val strings = LocalAppStrings.current
    val pageSurfaceColor = if (isDarkTheme) {
        MaterialTheme.colorScheme.background
    } else {
        MaterialTheme.colorScheme.surface
    }
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    var rules by remember { mutableStateOf<List<TajweedRuleItem>?>(null) }

    LaunchedEffect(Unit) {
        rules = runCatching { SurahReaderRepository().loadTajweedRules() }.getOrDefault(emptyList())
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = pageSurfaceColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_arrow_back),
                        contentDescription = strings.navigateBackDescription,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(if (strings.language.isRtl) 180f else 0f),
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.tajweedGuideTitle,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            HorizontalDivider(thickness = 0.8.dp, color = dividerColor)

            val loadedRules = rules
            if (loadedRules == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                    ) {
                        item(key = "guide_subtitle") {
                            Text(
                                text = strings.tajweedGuideSubtitle,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            )
                            HorizontalDivider(thickness = 0.8.dp, color = dividerColor)
                        }

                        itemsIndexed(
                            items = loadedRules,
                            key = { _, item -> item.ruleId },
                        ) { index, rule ->
                            TajweedRuleSurfaceRow(
                                rule = rule,
                                fonts = fonts,
                                isDarkTheme = isDarkTheme,
                                showDivider = index < loadedRules.lastIndex,
                                onOpenReferenceAyah = onOpenReferenceAyah,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TajweedRuleSurfaceRow(
    rule: TajweedRuleItem,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    showDivider: Boolean,
    onOpenReferenceAyah: (surahNo: Int, ayahNo: Int) -> Unit,
) {
    val strings = LocalAppStrings.current
    val baseColor = MaterialTheme.colorScheme.onSurface
    val swatchColor = remember(rule.colorHex, baseColor) {
        parseHexColor(rule.colorHex, fallback = baseColor)
    }
    val titleFont = if (strings.language == AppLanguage.BANGLA) fonts.banglaUi else fonts.uiFontFor(strings.language)
    val parsedSample = remember(rule.sampleAyatMarkup, isDarkTheme, baseColor) {
        TajweedAndFootnoteParser.parseTajweedMarkup(
            markup = rule.sampleAyatMarkup,
            baseColor = baseColor,
            isDarkTheme = isDarkTheme,
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(swatchColor),
                )

                Text(
                    text = "${strings.formatNumber(rule.ruleId)}. ${rule.nameFor(strings.language)}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = titleFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )

                val sNo = rule.refSurahNumber
                val aNo = rule.refAyahNumber
                if (sNo != null && aNo != null) {
                    val refDisplay = "${strings.formatNumber(sNo)}:${strings.formatNumber(aNo)}"
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenReferenceAyah(sNo, aNo) },
                    ) {
                        Text(
                            text = strings.tajweedViewAyahLabel(refDisplay),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            Text(
                text = rule.descriptionFor(strings.language),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = titleFont,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (rule.exampleAr.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(swatchColor.copy(alpha = if (isDarkTheme) 0.12f else 0.08f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.tajweedExampleLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Medium,
                        ),
                        color = swatchColor,
                    )
                    Text(
                        text = rule.exampleAr,
                        style = TextStyle(
                            fontFamily = fonts.uthmani,
                            fontSize = 24.sp,
                            lineHeight = 36.sp,
                            textDirection = TextDirection.Rtl,
                            textAlign = TextAlign.Right,
                        ),
                        color = swatchColor,
                    )
                }
            }

            if (rule.sampleAyatMarkup.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = strings.tajweedSampleAyahLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = parsedSample,
                        style = TextStyle(
                            fontFamily = fonts.uthmani,
                            fontSize = 23.sp,
                            lineHeight = 38.sp,
                            textAlign = TextAlign.Right,
                            textDirection = TextDirection.Rtl,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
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

private fun parseHexColor(hex: String, fallback: Color): Color {
    val clean = hex.trim().removePrefix("#")
    val parsed = clean.toLongOrNull(16) ?: return fallback
    return when (clean.length) {
        6 -> Color((0xFF000000L or parsed).toInt())
        8 -> Color(parsed.toInt())
        else -> fallback
    }
}

