package com.soiadmahedi.qurantask.ui.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.ui.i18n.LocalAppStrings
import com.soiadmahedi.qurantask.ui.navigation.PlatformBackHandler
import com.soiadmahedi.qurantask.ui.theme.QuranFontFamilies
import org.jetbrains.compose.resources.painterResource
import qurantask.shared.generated.resources.Res
import qurantask.shared.generated.resources.ic_arrow_back

private data class CreditEntry(
    val title: String,
    val descriptionEn: String,
    val descriptionBn: String,
    val descriptionAr: String,
    val licenseBadge: String? = null,
    val url: String? = null,
) {
    fun descriptionFor(language: AppLanguage): String =
        when (language) {
            AppLanguage.ENGLISH -> descriptionEn
            AppLanguage.BANGLA -> descriptionBn
            AppLanguage.ARABIC -> descriptionAr
        }
}

private data class CreditGroup(
    val headerSelector: (com.soiadmahedi.qurantask.ui.i18n.AppStrings) -> String,
    val items: List<CreditEntry>,
)

private val CreditGroupsCatalog: List<CreditGroup> =
    listOf(
        CreditGroup(
            headerSelector = { it.creditsSectionLicense },
            items =
                listOf(
                    CreditEntry(
                        title = "QuranTask - Soiad Mahedi",
                        descriptionEn =
                            "Official open-source project by Soiad Mahedi (soiadmahedi.top · soiadmahedi.github.io). Offline-first Quran Reader & Reading Task Tracker without ads or tracking.",
                        descriptionBn =
                            "সৈয়দ মেহেদী (soiadmahedi.top · soiadmahedi.github.io) নির্মিত অফিশিয়াল ওপেন-সোর্স প্রজেক্ট। বিজ্ঞাপন ও ট্র্যাকিংমুক্ত ১০০% অফলাইন কুরআন রিডার ও টাস্ক ট্র্যাকার।",
                        descriptionAr =
                            "مشروع مفتوح المصدر رسمي من تطوير سائد مهدي (soiadmahedi.top) لقراءة القرآن ومتابعة المهام اليومية دون اتصال أو إعلانات.",
                        licenseBadge = "GPL-3.0",
                        url = "https://soiadmahedi.top/",
                    ),
                    CreditEntry(
                        title = "Privacy Policy",
                        descriptionEn =
                            "100% offline, zero data collection, zero ads, and zero tracking.",
                        descriptionBn =
                            "১০০% অফলাইন - কোনো ডেটা সংগ্রহ, বিজ্ঞাপন বা ট্র্যাকিং নেই।",
                        descriptionAr =
                            "يعمل دون اتصال بالكامل - بدون جمع بيانات أو إعلانات أو تتبع.",
                        url = "https://github.com/soiadmahedi/QuranTask/blob/main/PRIVACY.md",
                    ),
                ),
        ),
        CreditGroup(
            headerSelector = { it.creditsSectionDatabases },
            items =
                listOf(
                    CreditEntry(
                        title = "AlfaazPlus - QuranApp",
                        descriptionEn =
                            "Core Quran SQLite data (quranapp.db), Surah metadata, Arabic scripts (Uthmani & IndoPak), Mushaf 604-page map, Juz/Hizb ranges, FTS5 search aliases, and base translations.",
                        descriptionBn =
                            "মূল কুরআন ডাটাবেজ (quranapp.db), সূরার তথ্য, উসমানী ও ইন্দোপাক স্ক্রিপ্ট, ৬০৪-পৃষ্ঠার মুসহাফ ম্যাপ, পারা/হিযব রেঞ্জ, সার্চ অ্যালিয়াস ও অনুবাদ।",
                        descriptionAr =
                            "قاعدة البيانات القرآنية الأساسية، النصوص العثمانية والهندية، خريطة الصفحات (٦٠٤)، تقسيمات الأجزاء والأحزاب، والترجمات.",
                        licenseBadge = "GPL-3.0",
                        url = "https://github.com/AlfaazPlus/QuranApp",
                    ),
                    CreditEntry(
                        title = "fawazahmed0 - quran-api",
                        descriptionEn =
                            "Open-source Quran JSON datasets & Word-by-Word reference data.",
                        descriptionBn =
                            "ওপেন-সোর্স কুরআন JSON ডাটা ও শব্দে শব্দে অর্থের রেফারেন্স উৎস।",
                        descriptionAr =
                            "مجموعات بيانات القرآن الكريم ومصادر معاني الكلمات مفتوحة المصدر.",
                        url = "https://github.com/fawazahmed0/quran-api",
                    ),
                    CreditEntry(
                        title = "spa5k - tafsir_api",
                        descriptionEn =
                            "Open-source Tafsir JSON datasets including Bangla Tafsir Zakaria (bn_zakaria_tafsir).",
                        descriptionBn =
                            "ওপেন-সোর্স তাফসীর JSON ডাটা - বাংলা তাফসীর যাকারিয়া (bn_zakaria_tafsir) সহ।",
                        descriptionAr =
                            "مجموعات بيانات التفسير مفتوحة المصدر بما في ذلك التفسير البنغالي.",
                        url = "https://github.com/spa5k/tafsir_api",
                    ),
                    CreditEntry(
                        title = "Word-by-Word & Tajweed Study Data",
                        descriptionEn =
                            "77,429-entry Word-by-Word meanings (bn/en/id), inline Tajweed ayah markups across 6,236 Ayahs, and 15 Bangla Tajweed rules (compiled from open Quranic datasets).",
                        descriptionBn =
                            "৭৭,৪২৯টি শব্দের শব্দে শব্দে অর্থ (বাংলা/ইংরেজি/ইন্দোনেশিয়ান), ৬,২৩৬ আয়াতের তাজউইদ মার্কআপ ও ১৫টি বাংলা তাজউইদ নিয়ম।",
                        descriptionAr =
                            "معاني الكلمات (٧٧٬٤٢٩ كلمة) وعلامات وأحكام التجويد المنسقة من المصادر القرآنية.",
                    ),
                    CreditEntry(
                        title = "Tanzil, QuranEnc, Quran.com & Tarteel QUL",
                        descriptionEn =
                            "Upstream Quran text verification, translation editions, and mushaf glyph standards acknowledged by upstream open-source Quran projects.",
                        descriptionBn =
                            "কুরআনিক টেক্সট যাচাই, অনুবাদ এডিশন ও মুসহাফ গ্লিফ মানদণ্ডের মূল ওপেন-সোর্স প্ল্যাটফর্মসমূহ।",
                        descriptionAr = "المصادر القرآنية الموثوقة للنص القرآني والترجمات والخطوط.",
                        url = "https://tanzil.net/",
                    ),
                ),
        ),
        CreditGroup(
            headerSelector = { it.creditsSectionTranslations },
            items =
                listOf(
                    CreditEntry(
                        title = "Shaikh Mujibur Rahman (bn_mujibur-rahman)",
                        descriptionEn = "Bangla translation of the Quran.",
                        descriptionBn = "পবিত্র কুরআনের বাংলা অনুবাদ - শাইখ মুজিবুর রহমান।",
                        descriptionAr =
                            "الترجمة البنغالية لمعاني القرآن الكريم - الشيخ مجيب الرحمن.",
                    ),
                    CreditEntry(
                        title = "Dr. Abu Bakr Muhammad Zakaria (bn_zakaria_tafsir)",
                        descriptionEn =
                            "Tafsir Zakaria - Comprehensive Bangla Tafsir across all 6,236 Ayahs.",
                        descriptionBn =
                            "তাফসীর যাকারিয়া - সম্পূর্ণ ৬,২৩৬টি আয়াতের বাংলা তাফসীর (ড. আবু বকর মুহাম্মাদ যাকারিয়া)।",
                        descriptionAr = "تفسير زكريا باللغة البنغالية - د. أبو بكر محمد زكريا.",
                    ),
                    CreditEntry(
                        title = "Sahih International, The Clear Quran & Transliteration",
                        descriptionEn =
                            "English translations by Sahih International and Dr. Mustafa Khattab (The Clear Quran) with footnotes, plus English transliteration (via AlfaazPlus/QuranApp).",
                        descriptionBn =
                            "সহীহ ইন্টারন্যাশনাল ও ড. মুস্তাফা খাত্তাব (The Clear Quran) ইংরেজি অনুবাদ, টীকা এবং ইংরেজি উচ্চারণ (AlfaazPlus/QuranApp থেকে)।",
                        descriptionAr =
                            "الترجمة الإنجليزية: صحيح إنترناشونال والقرآن الواضح (د. مصطفى خطاب) مع الحواشي والنقحرة الإنجليزية.",
                    ),
                ),
        ),
        CreditGroup(
            headerSelector = { it.creditsSectionFonts },
            items =
                listOf(
                    CreditEntry(
                        title = "Scheherazade New - SIL Global",
                        descriptionEn =
                            "IndoPak & extended Arabic Quranic script typeface with full diacritic support.",
                        descriptionBn = "ইন্দোপাক নাসখ ও পূর্ণ হরকত সাপোর্টযুক্ত আরবি কুরআন ফন্ট।",
                        descriptionAr =
                            "خط النسخ الواضح للرسم الهندي مع دعم كامل للحركات وعلامات الضبط.",
                        licenseBadge = "SIL OFL-1.1",
                        url = "https://openfontlicense.org/",
                    ),
                    CreditEntry(
                        title = "KFGQPC HAFS Uthmanic Script",
                        descriptionEn =
                            "King Fahd Glorious Quran Printing Complex Madani Uthmani script font.",
                        descriptionBn =
                            "মদিনা মুনাওয়ারা বাদশাহ ফাহদ কুরআন প্রিন্টিং কমপ্লেক্সের উসমানী হাফস ফন্ট।",
                        descriptionAr =
                            "خط مصحف المدينة المنورة بالرسم العثماني - مجمع الملك فهد لطباعة المصحف الشريف.",
                        licenseBadge = "KFGQPC EULA",
                        url = "https://fonts.qurancomplex.gov.sa/",
                    ),
                    CreditEntry(
                        title = "Cairo - The Cairo Project Authors",
                        descriptionEn = "Arabic user-interface typography.",
                        descriptionBn = "আরবি ইউজার ইন্টারফেস ফন্ট।",
                        descriptionAr = "خط واجهة الاستخدام العربية.",
                        licenseBadge = "SIL OFL-1.1",
                        url = "https://openfontlicense.org/",
                    ),
                    CreditEntry(
                        title = "Suracon & Quran Common",
                        descriptionEn =
                            "Calligraphic Surah titles and Juz/Ayah ornament glyphs (via AlfaazPlus/QuranApp & Tarteel QUL).",
                        descriptionBn = "সূরা ও পারার ক্যালিগ্রাফি এবং কুরআনিক অলংকরণ ফন্ট।",
                        descriptionAr = "خطوط زخارف أسماء السور والأجزاء.",
                        url = "https://qul.tarteel.ai/",
                    ),
                    CreditEntry(
                        title = "Noto Serif Bengali - Google Fonts",
                        descriptionEn = "Bangla UI, Surah metadata, and translation typeface.",
                        descriptionBn = "বাংলা ইউআই, সূরা পরিচিতি এবং অনুবাদ ফন্ট।",
                        descriptionAr = "خط واجهة الاستخدام والترجمة البنغالية.",
                        licenseBadge = "SIL OFL-1.1",
                        url = "https://github.com/notofonts/bengali",
                    ),
                ),
        ),
        CreditGroup(
            headerSelector = { it.creditsSectionLibraries },
            items =
                listOf(
                    CreditEntry(
                        title = "Kotlin Multiplatform, Compose Multiplatform & Material 3",
                        descriptionEn =
                            "Cross-platform UI framework and coroutines runtime by JetBrains.",
                        descriptionBn =
                            "Android, Desktop ও iOS শেয়ার্ড UI ও লজিক ফ্রেমওয়ার্ক (JetBrains)।",
                        descriptionAr =
                            "إطار عمل متعدد المنصات للواجهات والمنطق البرمجي من JetBrains.",
                        licenseBadge = "Apache-2.0",
                        url = "https://www.jetbrains.com/lp/compose-multiplatform/",
                    ),
                    CreditEntry(
                        title = "AndroidX SQLite Bundled & Lifecycle",
                        descriptionEn =
                            "Cross-platform SQLite engine with FTS5 full-text indexing and lifecycle-aware ViewModel state.",
                        descriptionBn =
                            "FTS5 সার্চসমর্থিত অফলাইন SQLite ইঞ্জিন এবং লাইফসাইকেল-সচেতন ViewModel।",
                        descriptionAr = "محرك SQLite مع دعم البحث النصي FTS5 وإدارة دورة الحياة.",
                        licenseBadge = "Apache-2.0",
                        url = "https://developer.android.com/jetpack/androidx/releases/sqlite",
                    ),
                ),
        ),
    )

/**
 * Clean, card-free Surface screen displaying open-source licenses, upstream Quran databases,
 * scholarly translation/tafsir attributions, bundled fonts, and library notices.
 */
@Composable
fun OpenSourceCreditsScreen(fonts: QuranFontFamilies, isDarkTheme: Boolean, onBack: () -> Unit) {
    PlatformBackHandler(enabled = true, onBack = onBack)

    val strings = LocalAppStrings.current
    val uriHandler = LocalUriHandler.current
    val pageSurfaceColor =
        if (isDarkTheme) {
            MaterialTheme.colorScheme.background
        } else {
            MaterialTheme.colorScheme.surface
        }
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f)
    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }
    val topBarDividerColor by
        animateColorAsState(
            targetValue = if (isScrolled) dividerColor else pageSurfaceColor.copy(alpha = 0f),
            animationSpec = tween(durationMillis = 180),
            label = "CreditsTopDivider",
        )

    Surface(modifier = Modifier.fillMaxSize(), color = pageSurfaceColor) {
        Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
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
                    text = strings.creditsAndLicensesTitle,
                    style =
                        MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            HorizontalDivider(thickness = 0.8.dp, color = topBarDividerColor)

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
                    contentPadding = PaddingValues(bottom = 32.dp),
                ) {
                    item(key = "credits_intro") {
                        Text(
                            text = strings.creditsTapLinkHint,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }

                    CreditGroupsCatalog.forEachIndexed { groupIdx, group ->
                        item(key = "group_header_$groupIdx") {
                            Text(
                                text = group.headerSelector(strings),
                                style =
                                    MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.3.sp,
                                    ),
                                color = MaterialTheme.colorScheme.primary,
                                modifier =
                                    Modifier.padding(
                                        start = 16.dp,
                                        end = 16.dp,
                                        top = 14.dp,
                                        bottom = 6.dp,
                                    ),
                            )
                        }

                        itemsIndexed(
                            items = group.items,
                            key = { idx, item -> "credit_${groupIdx}_${idx}_${item.title}" },
                        ) { idx, entry ->
                            CreditEntryRow(
                                entry = entry,
                                language = strings.language,
                                fonts = fonts,
                                onOpenUrl = { url -> runCatching { uriHandler.openUri(url) } },
                            )
                            if (idx < group.items.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    thickness = 0.6.dp,
                                    color = dividerColor,
                                )
                            } else {
                                HorizontalDivider(
                                    modifier = Modifier.padding(top = 6.dp),
                                    thickness = 0.8.dp,
                                    color = dividerColor,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreditEntryRow(
    entry: CreditEntry,
    language: AppLanguage,
    fonts: QuranFontFamilies,
    onOpenUrl: (String) -> Unit,
) {
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .then(
                    if (entry.url != null) {
                        Modifier.clickable { onOpenUrl(entry.url) }
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = entry.title,
                style =
                    MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                    ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
            )

            if (!entry.licenseBadge.isNullOrBlank()) {
                Box(
                    modifier =
                        Modifier.clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = entry.licenseBadge,
                        style =
                            MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                            ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        Text(
            text = entry.descriptionFor(language),
            style =
                MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = fonts.uiFontFor(language),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (!entry.url.isNullOrBlank()) {
            Text(
                text = entry.url,
                style =
                    MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        textDecoration = TextDecoration.Underline,
                    ),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
