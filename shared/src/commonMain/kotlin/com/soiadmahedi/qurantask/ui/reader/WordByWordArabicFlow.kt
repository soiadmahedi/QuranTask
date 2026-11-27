package com.soiadmahedi.qurantask.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soiadmahedi.qurantask.domain.model.ReaderWordItem
import com.soiadmahedi.qurantask.domain.model.WordByWordLanguage
import com.soiadmahedi.qurantask.ui.theme.QuranFontFamilies

/**
 * Renders Arabic Ayah words in a right-to-left interlinear flow directly on the surface canvas,
 * pairing each word with its word-by-word translation in English, Bangla, or Indonesian.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordByWordArabicFlow(
    words: List<ReaderWordItem>,
    wbwLanguage: WordByWordLanguage,
    arabicFont: FontFamily,
    arabicFontSizeSp: Float,
    translationFontSizeSp: Float,
    fonts: QuranFontFamilies,
    trailingAyahSymbol: String? = null,
    showArabicWord: Boolean = true,
    arabicTextColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier,
) {
    val meaningFontFamily = when (wbwLanguage) {
        WordByWordLanguage.BANGLA -> fonts.banglaUi
        WordByWordLanguage.ENGLISH, WordByWordLanguage.INDONESIAN, WordByWordLanguage.OFF -> FontFamily.Default
    }
    val meaningSizeSp = (translationFontSizeSp - 3f).coerceIn(10.5f, 14.5f)
    val tileSurfaceColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        FlowRow(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            for (word in words) {
                val meaning = word.meaningFor(wbwLanguage)
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(tileSurfaceColor)
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (showArabicWord) {
                        Text(
                            text = word.arabicText,
                            style = TextStyle(
                                fontFamily = arabicFont,
                                fontSize = arabicFontSizeSp.sp,
                                lineHeight = (arabicFontSizeSp * 1.45f).sp,
                                textDirection = TextDirection.Rtl,
                                textAlign = TextAlign.Center,
                            ),
                            color = arabicTextColor,
                        )
                    }
                    if (meaning.isNotBlank()) {
                        Text(
                            text = meaning,
                            style = TextStyle(
                                fontFamily = meaningFontFamily,
                                fontSize = meaningSizeSp.sp,
                                lineHeight = (meaningSizeSp * 1.3f).sp,
                                textDirection = TextDirection.Ltr,
                                textAlign = TextAlign.Center,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (showArabicWord && !trailingAyahSymbol.isNullOrBlank()) {
                Text(
                    text = trailingAyahSymbol,
                    style = TextStyle(
                        fontFamily = arabicFont,
                        fontSize = arabicFontSizeSp.sp,
                        lineHeight = (arabicFontSizeSp * 1.45f).sp,
                        textDirection = TextDirection.Rtl,
                    ),
                    color = arabicTextColor.copy(alpha = 0.78f),
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .padding(horizontal = 2.dp),
                )
            }
        }
    }
}

