package com.aichat.app.data

import com.aichat.app.launcher.LauncherIconCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppearancePreferencesTest {
    @Test
    fun emptyPreferencesDefaultToOriginalLight() {
        val prefs = resolveAppearancePreferences(null, null, null)
        assertEquals(AppThemeId.ORIGINAL, prefs.themeId)
        assertEquals(DisplayMode.LIGHT, prefs.displayMode)
    }

    @Test
    fun legacyDarkThemeFallbackAppliesWhenNewDisplayModeMissing() {
        assertEquals(
            DisplayMode.DARK,
            resolveAppearancePreferences(null, null, true).displayMode,
        )
        assertEquals(
            DisplayMode.LIGHT,
            resolveAppearancePreferences(null, null, false).displayMode,
        )
        assertEquals(
            DisplayMode.DARK,
            resolveAppearancePreferences("xuejian", "invalid_mode", true).displayMode,
        )
    }

    @Test
    fun explicitDisplayModeOverridesLegacyDarkTheme() {
        assertEquals(
            DisplayMode.LIGHT,
            resolveAppearancePreferences("bingjing", "light", true).displayMode,
        )
        assertEquals(
            DisplayMode.SYSTEM,
            resolveAppearancePreferences("nihong", "system", false).displayMode,
        )
        assertEquals(
            DisplayMode.DARK,
            resolveAppearancePreferences("jiange", "dark", false).displayMode,
        )
    }

    @Test
    fun resolveIsDarkRespectsFixedAndSystemModes() {
        assertTrue(resolveIsDark(DisplayMode.SYSTEM, systemInDarkTheme = true))
        assertFalse(resolveIsDark(DisplayMode.SYSTEM, systemInDarkTheme = false))
        assertFalse(resolveIsDark(DisplayMode.LIGHT, systemInDarkTheme = true))
        assertFalse(resolveIsDark(DisplayMode.LIGHT, systemInDarkTheme = false))
        assertTrue(resolveIsDark(DisplayMode.DARK, systemInDarkTheme = false))
        assertTrue(resolveIsDark(DisplayMode.DARK, systemInDarkTheme = true))
    }

    @Test
    fun themeAndIconMatrixIndependence96Combinations() {
        assertEquals(6, AppThemeId.entries.size)
        assertEquals(16, LauncherIconCatalog.all.size)
        var combos = 0
        for (theme in AppThemeId.entries) {
            for (icon in LauncherIconCatalog.all) {
                val prefs = resolveAppearancePreferences(theme.id, DisplayMode.SYSTEM.id, null)
                assertEquals(theme, prefs.themeId)
                assertEquals(icon.id, LauncherIconCatalog.resolveOrOriginal(icon.id).id)
                combos++
            }
        }
        assertEquals(96, combos)
    }
}
