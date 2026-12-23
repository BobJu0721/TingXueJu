package com.aichat.app.data

/**
 * Stable theme identifiers persisted to DataStore.
 * Never store enum ordinals, localized names, or resource IDs.
 */
enum class AppThemeId(val id: String) {
    ORIGINAL("original"),
    XUEJIAN("xuejian"),
    LUBIAN("lubian"),
    BINGJING("bingjing"),
    NIHONG("nihong"),
    JIANGE("jiange");

    companion object {
        fun fromId(raw: String?): AppThemeId =
            entries.firstOrNull { it.id == raw?.trim()?.lowercase() } ?: ORIGINAL
    }
}

/**
 * Display mode preference independent of theme and launcher icon.
 */
enum class DisplayMode(val id: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromId(raw: String?, legacyDarkTheme: Boolean?): DisplayMode {
            val matched = entries.firstOrNull { it.id == raw?.trim()?.lowercase() }
            if (matched != null) return matched
            return if (legacyDarkTheme == true) DARK else LIGHT
        }
    }
}

/**
 * Global visual preferences isolated from [AppSettings] and API endpoint bindings.
 */
data class AppearancePreferences(
    val themeId: AppThemeId = AppThemeId.ORIGINAL,
    val displayMode: DisplayMode = DisplayMode.LIGHT,
)

sealed interface AppearanceLoadState {
    data object Loading : AppearanceLoadState
    data class Loaded(val preferences: AppearancePreferences) : AppearanceLoadState
    data class Failed(val errorMessage: String) : AppearanceLoadState
}

fun resolveIsDark(mode: DisplayMode, systemInDarkTheme: Boolean): Boolean = when (mode) {
    DisplayMode.SYSTEM -> systemInDarkTheme
    DisplayMode.LIGHT -> false
    DisplayMode.DARK -> true
}

fun resolveAppearancePreferences(
    rawThemeId: String?,
    rawDisplayMode: String?,
    legacyDarkTheme: Boolean?,
): AppearancePreferences = AppearancePreferences(
    themeId = AppThemeId.fromId(rawThemeId),
    displayMode = DisplayMode.fromId(rawDisplayMode, legacyDarkTheme),
)
