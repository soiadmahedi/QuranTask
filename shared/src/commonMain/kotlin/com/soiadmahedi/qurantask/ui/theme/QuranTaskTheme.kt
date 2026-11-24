package com.soiadmahedi.qurantask.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.domain.model.QuranArabicFont
import org.jetbrains.compose.resources.Font
import qurantask.shared.generated.resources.Res
import qurantask.shared.generated.resources.cairo_regular
import qurantask.shared.generated.resources.noto_serif_bengali_regular
import qurantask.shared.generated.resources.quran_common
import qurantask.shared.generated.resources.scheherazadenew_regular
import qurantask.shared.generated.resources.suracon
import qurantask.shared.generated.resources.uthmanic_hafs

object QuranTaskPalette {
    val EmeraldPrimaryLight = Color(0xFF059669)
    val EmeraldPrimaryDark = Color(0xFF10B981)
    val EmeraldContainerLight = Color(0xFFD1FAE5)
    val EmeraldContainerDark = Color(0xFF064E3B)
    val OnEmeraldContainerLight = Color(0xFF065F46)
    val OnEmeraldContainerDark = Color(0xFFA7F3D0)

    val BackgroundLight = Color(0xFFF8FAFC)
    val BackgroundDark = Color(0xFF0F172A)
    val SurfaceLight = Color(0xFFFFFFFF)
    val SurfaceDark = Color(0xFF1E293B)
    val SurfaceVariantLight = Color(0xFFF1F5F9)
    val SurfaceVariantDark = Color(0xFF283548)
    val OutlineLight = Color(0xFFE2E8F0)
    val OutlineDark = Color(0xFF334155)

    val TextPrimaryLight = Color(0xFF0F172A)
    val TextPrimaryDark = Color(0xFFF8FAFC)
    val TextSecondaryLight = Color(0xFF64748B)
    val TextSecondaryDark = Color(0xFF94A3B8)
}

fun quranTaskColorScheme(isDarkTheme: Boolean): ColorScheme =
    if (isDarkTheme) {
        darkColorScheme(
            primary = QuranTaskPalette.EmeraldPrimaryDark,
            onPrimary = Color(0xFF022C22),
            primaryContainer = QuranTaskPalette.EmeraldContainerDark,
            onPrimaryContainer = QuranTaskPalette.OnEmeraldContainerDark,
            background = QuranTaskPalette.BackgroundDark,
            onBackground = QuranTaskPalette.TextPrimaryDark,
            surface = QuranTaskPalette.SurfaceDark,
            onSurface = QuranTaskPalette.TextPrimaryDark,
            surfaceVariant = QuranTaskPalette.SurfaceVariantDark,
            onSurfaceVariant = QuranTaskPalette.TextSecondaryDark,
            outlineVariant = QuranTaskPalette.OutlineDark,
        )
    } else {
        lightColorScheme(
            primary = QuranTaskPalette.EmeraldPrimaryLight,
            onPrimary = Color.White,
            primaryContainer = QuranTaskPalette.EmeraldContainerLight,
            onPrimaryContainer = QuranTaskPalette.OnEmeraldContainerLight,
            background = QuranTaskPalette.BackgroundLight,
            onBackground = QuranTaskPalette.TextPrimaryLight,
            surface = QuranTaskPalette.SurfaceLight,
            onSurface = QuranTaskPalette.TextPrimaryLight,
            surfaceVariant = QuranTaskPalette.SurfaceVariantLight,
            onSurfaceVariant = QuranTaskPalette.TextSecondaryLight,
            outlineVariant = QuranTaskPalette.OutlineLight,
        )
    }

data class QuranFontFamilies(
    val surahCalligraphy: FontFamily,
    val arabicScript: FontFamily,
    val uthmani: FontFamily,
    val banglaUi: FontFamily,
    val arabicUi: FontFamily,
    val quranCommon: FontFamily,
) {
    /**
     * Returns the UI font family for [language]:
     * - English uses the platform system default font (`FontFamily.Default`).
     * - Bangla uses `noto_serif_bengali_regular.ttf`.
     * - Arabic uses `cairo_regular.ttf`.
     */
    fun uiFontFor(language: AppLanguage): FontFamily = when (language) {
        AppLanguage.ENGLISH -> FontFamily.Default
        AppLanguage.BANGLA -> banglaUi
        AppLanguage.ARABIC -> arabicUi
    }

    /**
     * Returns the Arabic Quran script typeface for [font].
     */
    fun quranFontFor(font: QuranArabicFont): FontFamily = when (font) {
        QuranArabicFont.SCHEHERAZADE_NEW -> arabicScript
        QuranArabicFont.UTHMANIC_HAFS -> uthmani
    }
}

fun quranTaskTypography(uiFontFamily: FontFamily): Typography {
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = uiFontFamily),
        displayMedium = base.displayMedium.copy(fontFamily = uiFontFamily),
        displaySmall = base.displaySmall.copy(fontFamily = uiFontFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = uiFontFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = uiFontFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = uiFontFamily),
        titleLarge = base.titleLarge.copy(fontFamily = uiFontFamily),
        titleMedium = base.titleMedium.copy(fontFamily = uiFontFamily),
        titleSmall = base.titleSmall.copy(fontFamily = uiFontFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = uiFontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = uiFontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = uiFontFamily),
        labelLarge = base.labelLarge.copy(fontFamily = uiFontFamily),
        labelMedium = base.labelMedium.copy(fontFamily = uiFontFamily),
        labelSmall = base.labelSmall.copy(fontFamily = uiFontFamily),
    )
}

@Composable
fun rememberQuranFontFamilies(): QuranFontFamilies {
    val suraconFont = Font(Res.font.suracon)
    val scheherazadeFont = Font(Res.font.scheherazadenew_regular)
    val uthmaniFont = Font(Res.font.uthmanic_hafs)
    val banglaUiFont = Font(Res.font.noto_serif_bengali_regular)
    val arabicUiFont = Font(Res.font.cairo_regular)
    val quranCommonFont = Font(Res.font.quran_common)

    return remember(suraconFont, scheherazadeFont, uthmaniFont, banglaUiFont, arabicUiFont, quranCommonFont) {
        QuranFontFamilies(
            surahCalligraphy = FontFamily(suraconFont),
            arabicScript = FontFamily(scheherazadeFont),
            uthmani = FontFamily(uthmaniFont),
            banglaUi = FontFamily(banglaUiFont),
            arabicUi = FontFamily(arabicUiFont),
            quranCommon = FontFamily(quranCommonFont),
        )
    }
}
