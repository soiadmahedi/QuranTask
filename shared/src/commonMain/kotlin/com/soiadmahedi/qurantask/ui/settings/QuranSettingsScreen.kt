package com.soiadmahedi.qurantask.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soiadmahedi.qurantask.domain.model.QuranArabicFont
import com.soiadmahedi.qurantask.domain.model.QuranArabicScript
import com.soiadmahedi.qurantask.domain.model.QuranEditionIds
import com.soiadmahedi.qurantask.domain.model.QuranSettings
import com.soiadmahedi.qurantask.domain.model.ReaderWordItem
import com.soiadmahedi.qurantask.domain.model.ReadingTrack
import com.soiadmahedi.qurantask.domain.model.WordByWordLanguage
import com.soiadmahedi.qurantask.ui.home.ReadingTrackColors
import com.soiadmahedi.qurantask.ui.i18n.LocalAppStrings
import com.soiadmahedi.qurantask.ui.navigation.PlatformBackHandler
import com.soiadmahedi.qurantask.ui.reader.TajweedAndFootnoteParser
import com.soiadmahedi.qurantask.ui.reader.WordByWordArabicFlow
import com.soiadmahedi.qurantask.ui.theme.QuranFontFamilies
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.painterResource
import qurantask.shared.generated.resources.Res
import qurantask.shared.generated.resources.ic_arrow_back

private const val PREVIEW_UTHMANI_PLAIN = "ٱلۡحَمۡدُ لِلَّهِ رَبِّ ٱلۡعَٰلَمِينَ ٢"
private const val PREVIEW_INDOPAK_PLAIN = "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِيْنَ ۝٢"
private const val PREVIEW_TAJWEED_MARKUP = "ٱلْحَمْدُ لِلَّهِ رَبِّ [h:4[ٱ]لْعَ[n[ـٰ]لَم[p[ِي]نَ"
private const val PREVIEW_TRANSLITERATION = "Alhamdu lillahi rabbi al-'alameen"
private const val PREVIEW_BANGLA = "সকল প্রশংসা আল্লাহর জন্য, যিনি সকল সৃষ্টির প্রতিপালক।"
private const val PREVIEW_EN_SAHIH = "[All] praise is [due] to Allāh, Lord of the worlds -"
private const val PREVIEW_EN_CLEAR = "All praise is for Allah-Lord of all worlds,"
private const val PREVIEW_TAFSIR =
    "আরবী ভাষায় ‘হাম্‌দ’ অর্থ নির্মল ও সম্ভমপূর্ণ প্রশংসা - সকল প্রশংসা কেবল আল্লাহরই।"

private val PREVIEW_WBW_WORDS_INDOPAK =
    listOf(
        ReaderWordItem(0, "اَلْحَمْدُ", "সমস্ত প্রশংসা", "All praise", "segala puji"),
        ReaderWordItem(1, "لِلّٰهِ", "আল্লাহর জন্য", "to Allah", "bagi Allah"),
        ReaderWordItem(2, "رَبِّ", "রব/প্রতিপালক", "(the) Lord", "Tuhan"),
        ReaderWordItem(3, "الْعٰلَمِيْنَ", "সকল জগতের", "of the worlds", "semesta alam"),
    )

private val PREVIEW_WBW_WORDS_UTHMANI =
    listOf(
        ReaderWordItem(0, "ٱلۡحَمۡدُ", "সমস্ত প্রশংসা", "All praise", "segala puji"),
        ReaderWordItem(1, "لِلَّهِ", "আল্লাহর জন্য", "to Allah", "bagi Allah"),
        ReaderWordItem(2, "رَبِّ", "রব/প্রতিপালক", "(the) Lord", "Tuhan"),
        ReaderWordItem(3, "ٱلۡعَٰلَمِينَ", "সকল জগতের", "of the worlds", "semesta alam"),
    )

private val DAILY_GOAL_PRESETS = listOf(5, 10, 15, 20, 30, 50)

/**
 * Dedicated Quran reading display, Word-by-Word meaning language, Arabic script/typeface, and
 * Home/Reader track-visibility settings screen.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuranSettingsScreen(
    quranSettings: QuranSettings,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onSelectArabicScript: (QuranArabicScript) -> Unit,
    onSelectArabicFont: (QuranArabicFont) -> Unit,
    onSelectWordByWordLanguage: (WordByWordLanguage) -> Unit,
    onSetShowTajweedColors: (Boolean) -> Unit,
    onSetArabicFontSize: (Float) -> Unit,
    onSetTranslationFontSize: (Float) -> Unit,
    onSetTrackEnabled: (ReadingTrack, Boolean) -> Unit,
    onSetEnglishEditionEnabled: (String, Boolean) -> Unit,
    onSetShowTransliteration: (Boolean) -> Unit,
    onSetDailyGoalAyahs: (Int) -> Unit,
    onOpenTajweedGuide: () -> Unit = {},
    onResetDefaults: () -> Unit,
    onBack: () -> Unit,
) {
    PlatformBackHandler(enabled = true, onBack = onBack)

    val strings = LocalAppStrings.current
    val pageSurfaceColor =
        if (isDarkTheme) {
            MaterialTheme.colorScheme.background
        } else {
            MaterialTheme.colorScheme.surface
        }
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    Surface(modifier = Modifier.fillMaxSize(), color = pageSurfaceColor) {
        Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_arrow_back),
                        contentDescription = strings.navigateBackDescription,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier =
                            Modifier.size(22.dp).rotate(if (strings.language.isRtl) 180f else 0f),
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = strings.quranSettingsTitle,
                    style =
                        MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                        ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            HorizontalDivider(thickness = 0.8.dp, color = dividerColor)

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                ) {
                    // Live Preview Section
                    item {
                        SectionLabel(title = strings.quranPreviewSectionTitle)
                        QuranLivePreviewBlock(
                            quranSettings = quranSettings,
                            fonts = fonts,
                            isDarkTheme = isDarkTheme,
                        )
                        HorizontalDivider(thickness = 0.8.dp, color = dividerColor)
                    }

                    // Word-by-Word Language Section
                    item {
                        SectionLabel(
                            title = strings.wordByWordSectionTitle,
                            subtitle = strings.wordByWordSubtitle,
                        )

                        val options =
                            listOf(
                                WordByWordLanguage.OFF to strings.wbwOffLabel,
                                WordByWordLanguage.ENGLISH to strings.wbwEnglishLabel,
                                WordByWordLanguage.BANGLA to strings.wbwBanglaLabel,
                                WordByWordLanguage.INDONESIAN to strings.wbwIndonesianLabel,
                            )

                        FlowRow(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            for ((wbwLang, label) in options) {
                                val selected = quranSettings.wordByWordLanguage == wbwLang
                                Surface(
                                    onClick = { onSelectWordByWordLanguage(wbwLang) },
                                    shape = RoundedCornerShape(10.dp),
                                    color =
                                        if (selected) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(
                                                alpha = 0.55f
                                            )
                                        },
                                    border =
                                        if (selected) {
                                            BorderStroke(
                                                1.dp,
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                            )
                                        } else {
                                            null
                                        },
                                ) {
                                    Text(
                                        text = label,
                                        style =
                                            MaterialTheme.typography.labelLarge.copy(
                                                fontWeight =
                                                    if (selected) FontWeight.SemiBold
                                                    else FontWeight.Medium,
                                                fontSize = 12.5.sp,
                                            ),
                                        color =
                                            if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                        modifier =
                                            Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(top = 6.dp),
                            thickness = 0.8.dp,
                            color = dividerColor,
                        )
                    }

                    // Active Reading Tracks & Home Sync Section
                    item {
                        SectionLabel(
                            title = strings.readingTracksSectionTitle,
                            subtitle = strings.readingTracksSubtitle,
                        )

                        TrackToggleRow(
                            title = strings.showArabicTrackTitle,
                            subtitle = strings.showArabicTrackSubtitle,
                            dotColor = ReadingTrackColors.arabic(isDarkTheme),
                            checked = quranSettings.showArabic,
                            enabled =
                                !quranSettings.showArabic ||
                                    quranSettings.canDisableTrack(ReadingTrack.ARABIC),
                            onCheckedChange = { onSetTrackEnabled(ReadingTrack.ARABIC, it) },
                        )

                        TrackToggleRow(
                            title = strings.showBanglaTrackTitle,
                            subtitle = strings.showBanglaTrackSubtitle,
                            dotColor = ReadingTrackColors.bangla(isDarkTheme),
                            checked = quranSettings.showBanglaTranslation,
                            enabled =
                                !quranSettings.showBanglaTranslation ||
                                    quranSettings.canDisableTrack(ReadingTrack.BANGLA),
                            onCheckedChange = { onSetTrackEnabled(ReadingTrack.BANGLA, it) },
                        )

                        TrackToggleRow(
                            title = strings.showEnglishTrackTitle,
                            subtitle = strings.showEnglishTrackSubtitle,
                            dotColor = ReadingTrackColors.english(isDarkTheme),
                            checked = quranSettings.isEnglishEffectivelyEnabled,
                            enabled =
                                !quranSettings.isEnglishEffectivelyEnabled ||
                                    quranSettings.canDisableTrack(ReadingTrack.ENGLISH),
                            onCheckedChange = { onSetTrackEnabled(ReadingTrack.ENGLISH, it) },
                        )

                        if (quranSettings.isEnglishEffectivelyEnabled) {
                            Column(
                                modifier =
                                    Modifier.fillMaxWidth()
                                        .padding(start = 32.dp, end = 16.dp, bottom = 6.dp)
                            ) {
                                Text(
                                    text = strings.englishEditionsLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 2.dp),
                                )
                                EnglishEditionCheckboxRow(
                                    title = strings.editionSahihTitle,
                                    checked =
                                        QuranEditionIds.ENGLISH_SAHIH_INTERNATIONAL in
                                            quranSettings.enabledEnglishEditions,
                                    enabled =
                                        !(quranSettings.enabledEnglishEditions ==
                                            setOf(QuranEditionIds.ENGLISH_SAHIH_INTERNATIONAL) &&
                                            !quranSettings.canDisableTrack(ReadingTrack.ENGLISH)),
                                    onCheckedChange = {
                                        onSetEnglishEditionEnabled(
                                            QuranEditionIds.ENGLISH_SAHIH_INTERNATIONAL,
                                            it,
                                        )
                                    },
                                )
                                EnglishEditionCheckboxRow(
                                    title = strings.editionClearQuranTitle,
                                    checked =
                                        QuranEditionIds.ENGLISH_THE_CLEAR_QURAN in
                                            quranSettings.enabledEnglishEditions,
                                    enabled =
                                        !(quranSettings.enabledEnglishEditions ==
                                            setOf(QuranEditionIds.ENGLISH_THE_CLEAR_QURAN) &&
                                            !quranSettings.canDisableTrack(ReadingTrack.ENGLISH)),
                                    onCheckedChange = {
                                        onSetEnglishEditionEnabled(
                                            QuranEditionIds.ENGLISH_THE_CLEAR_QURAN,
                                            it,
                                        )
                                    },
                                )
                            }
                        }

                        TrackToggleRow(
                            title = strings.showTafsirTrackTitle,
                            subtitle = strings.showTafsirTrackSubtitle,
                            dotColor = ReadingTrackColors.tafsir(isDarkTheme),
                            checked = quranSettings.showTafsir,
                            enabled =
                                !quranSettings.showTafsir ||
                                    quranSettings.canDisableTrack(ReadingTrack.TAFSIR),
                            onCheckedChange = { onSetTrackEnabled(ReadingTrack.TAFSIR, it) },
                        )

                        TrackToggleRow(
                            title = strings.showTranslitTrackTitle,
                            subtitle = strings.showTranslitTrackSubtitle,
                            dotColor =
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                            checked = quranSettings.showTransliteration,
                            enabled = true,
                            onCheckedChange = onSetShowTransliteration,
                        )

                        if (quranSettings.enabledTracks.size == 1) {
                            Text(
                                text = strings.minimumOneTrackHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(top = 6.dp),
                            thickness = 0.8.dp,
                            color = dividerColor,
                        )
                    }

                    // Arabic Script, Typeface & Tajweed Section
                    item {
                        SectionLabel(title = strings.quranScriptSectionTitle)

                        ScriptRadioRow(
                            title = strings.scriptIndopakTitle,
                            subtitle = strings.scriptIndopakSubtitle,
                            selected = quranSettings.arabicScript == QuranArabicScript.INDOPAK,
                            onClick = { onSelectArabicScript(QuranArabicScript.INDOPAK) },
                        )
                        ScriptRadioRow(
                            title = strings.scriptUthmaniTitle,
                            subtitle = strings.scriptUthmaniSubtitle,
                            selected = quranSettings.arabicScript == QuranArabicScript.UTHMANI,
                            onClick = { onSelectArabicScript(QuranArabicScript.UTHMANI) },
                        )

                        Text(
                            text = strings.quranFontSubsectionLabel,
                            style =
                                MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier =
                                Modifier.padding(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 8.dp,
                                    bottom = 2.dp,
                                ),
                        )

                        ScriptRadioRow(
                            title = strings.fontScheherazadeTitle,
                            subtitle = strings.fontScheherazadeSubtitle,
                            selected = quranSettings.arabicFont == QuranArabicFont.SCHEHERAZADE_NEW,
                            onClick = { onSelectArabicFont(QuranArabicFont.SCHEHERAZADE_NEW) },
                        )
                        ScriptRadioRow(
                            title = strings.fontUthmaniHafsTitle,
                            subtitle = strings.fontUthmaniHafsSubtitle,
                            selected = quranSettings.arabicFont == QuranArabicFont.UTHMANIC_HAFS,
                            onClick = { onSelectArabicFont(QuranArabicFont.UTHMANIC_HAFS) },
                        )

                        Row(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .clickable {
                                        onSetShowTajweedColors(!quranSettings.showTajweedColors)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.tajweedColorsTitle,
                                    style =
                                        MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Medium
                                        ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text =
                                        if (
                                            quranSettings.arabicScript == QuranArabicScript.INDOPAK
                                        ) {
                                            "${strings.tajweedColorsSubtitle} (${strings.tajweedUthmaniNote})"
                                        } else {
                                            strings.tajweedColorsSubtitle
                                        },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = quranSettings.showTajweedColors,
                                onCheckedChange = onSetShowTajweedColors,
                            )
                        }

                        Row(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .clickable(onClick = onOpenTajweedGuide)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.tajweedGuideTitle,
                                    style =
                                        MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = strings.tajweedGuideSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                painter = painterResource(Res.drawable.ic_arrow_back),
                                contentDescription = strings.openTajweedGuideDescription,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier =
                                    Modifier.size(16.dp)
                                        .rotate(if (strings.language.isRtl) 0f else 180f),
                            )
                        }

                        HorizontalDivider(thickness = 0.8.dp, color = dividerColor)
                    }

                    // Typography Sizes Section
                    item {
                        SectionLabel(title = strings.fontSizesSectionTitle)

                        Column(
                            modifier =
                                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text =
                                    strings.arabicFontSizeLabel(
                                        quranSettings.arabicFontSizeSp.roundToInt()
                                    ),
                                style =
                                    MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Slider(
                                value = quranSettings.arabicFontSizeSp,
                                onValueChange = onSetArabicFontSize,
                                valueRange =
                                    QuranSettings.MIN_ARABIC_FONT_SIZE..QuranSettings
                                            .MAX_ARABIC_FONT_SIZE,
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text =
                                    strings.translationFontSizeLabel(
                                        quranSettings.translationFontSizeSp.roundToInt()
                                    ),
                                style =
                                    MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Slider(
                                value = quranSettings.translationFontSizeSp,
                                onValueChange = onSetTranslationFontSize,
                                valueRange =
                                    QuranSettings.MIN_TRANSLATION_FONT_SIZE..QuranSettings
                                            .MAX_TRANSLATION_FONT_SIZE,
                            )
                        }

                        HorizontalDivider(thickness = 0.8.dp, color = dividerColor)
                    }

                    // Daily Reading Goal Section
                    item {
                        SectionLabel(title = strings.dailyGoalSectionTitle)

                        Row(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = strings.dailyGoalValueLabel(quranSettings.dailyGoalAyahs),
                                style =
                                    MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    onClick = {
                                        onSetDailyGoalAyahs(quranSettings.dailyGoalAyahs - 1)
                                    },
                                    enabled =
                                        quranSettings.dailyGoalAyahs > QuranSettings.MIN_DAILY_GOAL,
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Text(
                                        text = " − ",
                                        style =
                                            MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                        modifier =
                                            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Surface(
                                    onClick = {
                                        onSetDailyGoalAyahs(quranSettings.dailyGoalAyahs + 1)
                                    },
                                    enabled =
                                        quranSettings.dailyGoalAyahs < QuranSettings.MAX_DAILY_GOAL,
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Text(
                                        text = " + ",
                                        style =
                                            MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                        modifier =
                                            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }

                        FlowRow(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            for (preset in DAILY_GOAL_PRESETS) {
                                val selected = quranSettings.dailyGoalAyahs == preset
                                Surface(
                                    onClick = { onSetDailyGoalAyahs(preset) },
                                    shape = RoundedCornerShape(20.dp),
                                    color =
                                        if (selected) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(
                                                alpha = 0.55f
                                            )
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
                                        text = strings.formatNumber(preset),
                                        style =
                                            MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                        color =
                                            if (selected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        modifier =
                                            Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(top = 8.dp),
                            thickness = 0.8.dp,
                            color = dividerColor,
                        )
                    }

                    // Reset action
                    item {
                        Box(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            TextButton(onClick = onResetDefaults) {
                                Text(strings.resetQuranSettingsLabel)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuranLivePreviewBlock(
    quranSettings: QuranSettings,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
) {
    val strings = LocalAppStrings.current
    val baseColor = MaterialTheme.colorScheme.onSurface
    val arabicFont = fonts.quranFontFor(quranSettings.arabicFont)
    val useTajweed = quranSettings.showTajweedColors
    val wbwActive = quranSettings.wordByWordLanguage != WordByWordLanguage.OFF

    val tajweedAnnotated =
        remember(useTajweed, isDarkTheme, baseColor) {
            if (useTajweed) {
                TajweedAndFootnoteParser.parseTajweedMarkup(
                    markup = PREVIEW_TAJWEED_MARKUP,
                    baseColor = baseColor,
                    isDarkTheme = isDarkTheme,
                    trailingAyahMarker = "٢",
                )
            } else {
                null
            }
        }

    Column(
        modifier =
            Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (quranSettings.showArabic) {
            val previewWords =
                if (quranSettings.arabicScript == QuranArabicScript.INDOPAK) {
                    PREVIEW_WBW_WORDS_INDOPAK
                } else {
                    PREVIEW_WBW_WORDS_UTHMANI
                }
            val trailingSymbol =
                if (quranSettings.arabicScript == QuranArabicScript.INDOPAK) "۝٢" else "٢"
            val arabicStyle =
                TextStyle(
                    fontFamily = arabicFont,
                    fontSize = quranSettings.arabicFontSizeSp.sp,
                    lineHeight = (quranSettings.arabicFontSizeSp * 1.7f).sp,
                    color = baseColor,
                    textAlign = TextAlign.Right,
                    textDirection = TextDirection.Rtl,
                )

            if (tajweedAnnotated != null) {
                Text(
                    text = tajweedAnnotated,
                    style = arabicStyle,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (wbwActive) {
                    WordByWordArabicFlow(
                        words = previewWords,
                        wbwLanguage = quranSettings.wordByWordLanguage,
                        arabicFont = arabicFont,
                        arabicFontSizeSp = quranSettings.arabicFontSizeSp,
                        translationFontSizeSp = quranSettings.translationFontSizeSp,
                        fonts = fonts,
                        showArabicWord = false,
                    )
                }
            } else if (wbwActive) {
                WordByWordArabicFlow(
                    words = previewWords,
                    wbwLanguage = quranSettings.wordByWordLanguage,
                    arabicFont = arabicFont,
                    arabicFontSizeSp = quranSettings.arabicFontSizeSp,
                    translationFontSizeSp = quranSettings.translationFontSizeSp,
                    fonts = fonts,
                    trailingAyahSymbol = trailingSymbol,
                )
            } else {
                val plainText =
                    if (quranSettings.arabicScript == QuranArabicScript.UTHMANI) {
                        PREVIEW_UTHMANI_PLAIN
                    } else {
                        PREVIEW_INDOPAK_PLAIN
                    }
                Text(text = plainText, style = arabicStyle, modifier = Modifier.fillMaxWidth())
            }
        }

        if (quranSettings.showTransliteration) {
            Text(
                text = PREVIEW_TRANSLITERATION,
                style =
                    MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Default,
                        fontStyle = FontStyle.Italic,
                        fontSize = (quranSettings.translationFontSizeSp - 0.5f).sp,
                        lineHeight = (quranSettings.translationFontSizeSp * 1.4f).sp,
                    ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (quranSettings.showBanglaTranslation) {
            Text(
                text = PREVIEW_BANGLA,
                style =
                    MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = fonts.banglaUi,
                        fontSize = quranSettings.translationFontSizeSp.sp,
                        lineHeight = (quranSettings.translationFontSizeSp * 1.48f).sp,
                    ),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
            )
        }

        if (quranSettings.isEnglishEffectivelyEnabled) {
            if (
                QuranEditionIds.ENGLISH_SAHIH_INTERNATIONAL in quranSettings.enabledEnglishEditions
            ) {
                PreviewEnglishLine(
                    editionLabel = strings.editionSahihTitle,
                    text = PREVIEW_EN_SAHIH,
                    fontSizeSp = quranSettings.translationFontSizeSp,
                )
            }
            if (QuranEditionIds.ENGLISH_THE_CLEAR_QURAN in quranSettings.enabledEnglishEditions) {
                PreviewEnglishLine(
                    editionLabel = strings.editionClearQuranTitle,
                    text = PREVIEW_EN_CLEAR,
                    fontSizeSp = quranSettings.translationFontSizeSp,
                )
            }
        }

        if (quranSettings.showTafsir) {
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = strings.tafsirEditionTitle,
                    style =
                        MaterialTheme.typography.labelSmall.copy(
                            fontFamily = fonts.banglaUi,
                            fontSize = 10.sp,
                        ),
                    color = ReadingTrackColors.tafsir(isDarkTheme),
                )
                Text(
                    text = PREVIEW_TAFSIR,
                    style =
                        MaterialTheme.typography.bodySmall.copy(
                            fontFamily = fonts.banglaUi,
                            fontSize =
                                (quranSettings.translationFontSizeSp - 1.5f).coerceAtLeast(12f).sp,
                            lineHeight =
                                ((quranSettings.translationFontSizeSp - 1.5f).coerceAtLeast(12f) *
                                        1.42f)
                                    .sp,
                        ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PreviewEnglishLine(editionLabel: String, text: String, fontSizeSp: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = editionLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = text,
            style =
                MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FontFamily.Default,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.45f).sp,
                ),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
        )
    }
}

@Composable
private fun SectionLabel(title: String, subtitle: String? = null) {
    Column(
        modifier =
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = title,
            style =
                MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.3.sp,
                ),
            color = MaterialTheme.colorScheme.primary,
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TrackToggleRow(
    title: String,
    subtitle: String,
    dotColor: Color,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clickable(enabled = enabled) { onCheckedChange(!checked) }
                .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(dotColor))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(checked = checked, enabled = enabled, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun EnglishEditionCheckboxRow(
    title: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clickable(enabled = enabled) { onCheckedChange(!checked) }
                .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, enabled = enabled, onCheckedChange = onCheckedChange)
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ScriptRadioRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
