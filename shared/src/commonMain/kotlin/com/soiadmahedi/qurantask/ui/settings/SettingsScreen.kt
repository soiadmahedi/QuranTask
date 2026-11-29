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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.domain.model.AppSettings
import com.soiadmahedi.qurantask.domain.model.AppThemeMode
import com.soiadmahedi.qurantask.ui.i18n.LocalAppStrings
import com.soiadmahedi.qurantask.ui.navigation.PlatformBackHandler
import com.soiadmahedi.qurantask.ui.theme.QuranFontFamilies
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import qurantask.shared.generated.resources.Res
import qurantask.shared.generated.resources.ic_arrow_back
import qurantask.shared.generated.resources.ic_dark_mode
import qurantask.shared.generated.resources.ic_info
import qurantask.shared.generated.resources.ic_light_mode
import qurantask.shared.generated.resources.ic_settings
import qurantask.shared.generated.resources.ic_tune

/**
 * Clean, card-free Surface Settings screen for appearance, interface language,
 * and quick access to Quran display & tracking settings.
 */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    fonts: QuranFontFamilies,
    isDarkTheme: Boolean,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenQuranSettings: () -> Unit = {},
    onOpenTajweedGuide: () -> Unit = {},
    onOpenCredits: () -> Unit = {},
    onBack: () -> Unit,
) {
    PlatformBackHandler(enabled = true, onBack = onBack)

    val strings = LocalAppStrings.current
    val pageSurfaceColor = if (isDarkTheme) {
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
    val topBarDividerColor by animateColorAsState(
        targetValue = if (isScrolled) dividerColor else pageSurfaceColor.copy(alpha = 0f),
        animationSpec = tween(durationMillis = 180),
        label = "SettingsTopDivider",
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = pageSurfaceColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        ) {
            // Pinned sleek Top Bar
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

                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            HorizontalDivider(thickness = 0.8.dp, color = topBarDividerColor)

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                ) {
                    // Quran Reader & Tracking Preferences Shortcut
                    item {
                        SettingsSectionTitle(title = strings.quranSettingsTitle)
                        SettingsNavigationRow(
                            title = strings.quranSettingsShortcutTitle,
                            subtitle = strings.quranSettingsShortcutSubtitle,
                            icon = Res.drawable.ic_tune,
                            isRtl = strings.language.isRtl,
                            onClick = onOpenQuranSettings,
                        )
                        InsetSectionDivider(dividerColor)
                        SettingsNavigationRow(
                            title = strings.tajweedGuideTitle,
                            subtitle = strings.tajweedGuideSubtitle,
                            icon = Res.drawable.ic_tune,
                            isRtl = strings.language.isRtl,
                            onClick = onOpenTajweedGuide,
                        )
                        HorizontalDivider(thickness = 0.8.dp, color = dividerColor)
                    }

                    // Theme Section
                    item {
                        SettingsSectionTitle(title = strings.appearanceSectionTitle)
                    }
                    item {
                        SettingsSelectableRow(
                            title = strings.themeSystemTitle,
                            subtitle = strings.themeSystemSubtitle,
                            selected = settings.themeMode == AppThemeMode.SYSTEM,
                            leadingIcon = Res.drawable.ic_settings,
                            onClick = { onSelectThemeMode(AppThemeMode.SYSTEM) },
                        )
                        InsetSectionDivider(dividerColor)
                    }
                    item {
                        SettingsSelectableRow(
                            title = strings.themeLightTitle,
                            subtitle = strings.themeLightSubtitle,
                            selected = settings.themeMode == AppThemeMode.LIGHT,
                            leadingIcon = Res.drawable.ic_light_mode,
                            onClick = { onSelectThemeMode(AppThemeMode.LIGHT) },
                        )
                        InsetSectionDivider(dividerColor)
                    }
                    item {
                        SettingsSelectableRow(
                            title = strings.themeDarkTitle,
                            subtitle = strings.themeDarkSubtitle,
                            selected = settings.themeMode == AppThemeMode.DARK,
                            leadingIcon = Res.drawable.ic_dark_mode,
                            onClick = { onSelectThemeMode(AppThemeMode.DARK) },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(top = 4.dp),
                            thickness = 0.8.dp,
                            color = dividerColor,
                        )
                    }

                    // Language Section
                    item {
                        SettingsSectionTitle(title = strings.languageSectionTitle)
                    }
                    item {
                        SettingsSelectableRow(
                            title = "English",
                            subtitle = strings.languageEnglishSubtitle,
                            selected = settings.language == AppLanguage.ENGLISH,
                            badgeLabel = "EN",
                            titleFontFamily = FontFamily.Default,
                            subtitleFontFamily = FontFamily.Default,
                            onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                        )
                        InsetSectionDivider(dividerColor)
                    }
                    item {
                        SettingsSelectableRow(
                            title = "বাংলা",
                            subtitle = strings.languageBanglaSubtitle,
                            selected = settings.language == AppLanguage.BANGLA,
                            badgeLabel = "বাং",
                            titleFontFamily = fonts.banglaUi,
                            subtitleFontFamily = fonts.banglaUi,
                            onClick = { onSelectLanguage(AppLanguage.BANGLA) },
                        )
                        InsetSectionDivider(dividerColor)
                    }
                    item {
                        SettingsSelectableRow(
                            title = "العربية",
                            subtitle = strings.languageArabicSubtitle,
                            selected = settings.language == AppLanguage.ARABIC,
                            badgeLabel = "ع",
                            titleFontFamily = fonts.arabicUi,
                            subtitleFontFamily = fonts.arabicUi,
                            onClick = { onSelectLanguage(AppLanguage.ARABIC) },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(top = 4.dp),
                            thickness = 0.8.dp,
                            color = dividerColor,
                        )
                    }

                    // App Info & Open-Source Credits Footer directly on Surface
                    item {
                        SettingsSectionTitle(title = strings.appInfoSectionTitle)
                        Text(
                            text = strings.appInfoDescription,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                        InsetSectionDivider(dividerColor)
                        SettingsNavigationRow(
                            title = strings.creditsAndLicensesTitle,
                            subtitle = strings.creditsAndLicensesSubtitle,
                            icon = Res.drawable.ic_info,
                            isRtl = strings.language.isRtl,
                            onClick = onOpenCredits,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.3.sp,
        ),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
    )
}

@Composable
private fun InsetSectionDivider(color: androidx.compose.ui.graphics.Color) {
    HorizontalDivider(
        modifier = Modifier.padding(start = 64.dp, end = 16.dp),
        thickness = 0.7.dp,
        color = color,
    )
}

@Composable
private fun SettingsNavigationRow(
    title: String,
    subtitle: String,
    icon: DrawableResource,
    isRtl: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp),
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            painter = painterResource(Res.drawable.ic_arrow_back),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .size(18.dp)
                .rotate(if (isRtl) 0f else 180f),
        )
    }
}

@Composable
private fun SettingsSelectableRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    leadingIcon: DrawableResource? = null,
    badgeLabel: String? = null,
    titleFontFamily: FontFamily? = null,
    subtitleFontFamily: FontFamily? = null,
) {
    val badgeBg = if (selected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    }
    val badgeFg = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(badgeBg),
            contentAlignment = Alignment.Center,
        ) {
            if (leadingIcon != null) {
                Icon(
                    painter = painterResource(leadingIcon),
                    contentDescription = null,
                    tint = badgeFg,
                    modifier = Modifier.size(18.dp),
                )
            } else if (badgeLabel != null) {
                Text(
                    text = badgeLabel,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = titleFontFamily ?: MaterialTheme.typography.labelLarge.fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    ),
                    color = badgeFg,
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = titleFontFamily ?: MaterialTheme.typography.bodyLarge.fontFamily,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 15.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = subtitleFontFamily ?: MaterialTheme.typography.bodySmall.fontFamily,
                    fontSize = 12.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        RadioButton(
            selected = selected,
            onClick = onClick,
        )
    }
}
