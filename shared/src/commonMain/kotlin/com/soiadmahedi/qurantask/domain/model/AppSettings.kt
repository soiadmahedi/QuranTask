package com.soiadmahedi.qurantask.domain.model

/**
 * Supported application interface languages.
 */
enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    BANGLA("bn"),
    ARABIC("ar"),
    ;

    val isRtl: Boolean
        get() = this == ARABIC

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

/**
 * Application color theme modes.
 */
enum class AppThemeMode(val storageKey: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
    ;

    companion object {
        fun fromStorageKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: SYSTEM
    }
}

/**
 * Persisted user preferences for appearance and localization.
 */
data class AppSettings(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.ENGLISH,
)

