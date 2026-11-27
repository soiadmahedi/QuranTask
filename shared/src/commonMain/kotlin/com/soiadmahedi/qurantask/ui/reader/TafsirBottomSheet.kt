package com.soiadmahedi.qurantask.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.domain.model.QuranSettings
import com.soiadmahedi.qurantask.domain.model.ReaderAyahItem
import com.soiadmahedi.qurantask.domain.model.ReadingTrack
import com.soiadmahedi.qurantask.domain.model.SurahSummary
import com.soiadmahedi.qurantask.ui.home.ReadingTrackColors
import com.soiadmahedi.qurantask.ui.i18n.LocalAppStrings
import com.soiadmahedi.qurantask.ui.theme.QuranFontFamilies
import org.jetbrains.compose.resources.painterResource
import qurantask.shared.generated.resources.Res
import qurantask.shared.generated.resources.ic_close

/**
 * Full-text ModalBottomSheet for reading Bangla Tafsir (`bn_zakaria_tafsir`) and toggling
 * the Tafsir reading track right inside the sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TafsirBottomSheet(
    surah: SurahSummary,
    ayah: ReaderAyahItem,
    quranSettings: QuranSettings,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onToggleTafsirTrack: () -> Unit,
    onDismiss: () -> Unit,
) {
    val tafsir = ayah.tafsirBlock ?: return
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val tafsirChecked = ReadingTrack.TAFSIR in ayah.completedTracks
    val tafsirColor = ReadingTrackColors.tafsir(isDarkTheme)
    val surahDisplayName = when (strings.language) {
        AppLanguage.BANGLA -> surah.nameBangla.ifBlank { surah.nameEnglish }
        AppLanguage.ARABIC -> surah.nameArabic.ifBlank { surah.nameEnglish }
        AppLanguage.ENGLISH -> surah.nameEnglish
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isDarkTheme) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .padding(bottom = 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${tafsir.displayName} • ${strings.formatNumber(surah.surahNumber)}:${strings.formatNumber(ayah.ayahNumber)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = fonts.banglaUi,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                        ),
                        color = tafsirColor,
                    )
                    Text(
                        text = surahDisplayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_close),
                        contentDescription = strings.closeSearchDescription,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            HorizontalDivider(
                thickness = 0.8.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
            )

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (ayah.arabicPlainText.isNotBlank()) {
                    Text(
                        text = ayah.arabicPlainText,
                        style = TextStyle(
                            fontFamily = fonts.quranFontFor(quranSettings.arabicFont),
                            fontSize = (quranSettings.arabicFontSizeSp - 4f).coerceAtLeast(18f).sp,
                            lineHeight = ((quranSettings.arabicFontSizeSp - 4f).coerceAtLeast(18f) * 1.65f).sp,
                            textAlign = TextAlign.Right,
                            textDirection = TextDirection.Rtl,
                        ),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = tafsir.rawText,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = fonts.banglaUi,
                            fontSize = (quranSettings.translationFontSizeSp + 0.5f).sp,
                            lineHeight = ((quranSettings.translationFontSizeSp + 0.5f) * 1.62f).sp,
                            textAlign = TextAlign.Left,
                            textDirection = TextDirection.Ltr,
                        ),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.94f),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            HorizontalDivider(
                thickness = 0.8.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (tafsirChecked) strings.tafsirSheetCompletedLabel else strings.tafsirSheetMarkDoneLabel,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Medium,
                    ),
                    color = if (tafsirChecked) tafsirColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(12.dp))
                TrackTaskMarkButton(
                    track = ReadingTrack.TAFSIR,
                    checked = tafsirChecked,
                    isDarkTheme = isDarkTheme,
                    onClick = onToggleTafsirTrack,
                )
            }
        }
    }
}

