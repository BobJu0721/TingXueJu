package com.aichat.app.ui.design

import com.aichat.app.data.AppLanguage
import com.aichat.app.data.AppThemeId
import com.aichat.app.launcher.LauncherIconCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeRegistryTest {
    @Test
    fun hasExactlySixUniqueThemesWithOriginalDefault() {
        val themes = ThemeRegistry.all
        assertEquals(6, themes.size)
        assertEquals(AppThemeId.ORIGINAL, ThemeRegistry.original.id)
        val ids = themes.map { it.id.id }
        assertEquals(ids.size, ids.toSet().size)
        assertEquals(
            setOf("original", "xuejian", "lubian", "bingjing", "nihong", "jiange"),
            ids.toSet(),
        )
    }

    @Test
    fun unknownThemeIdFallsBackToOriginal() {
        assertEquals(AppThemeId.ORIGINAL, AppThemeId.fromId("unknown_theme"))
        assertEquals(AppThemeId.ORIGINAL, AppThemeId.fromId(null))
        assertEquals(AppThemeId.ORIGINAL, AppThemeId.fromId(""))
        assertSame(ThemeRegistry.original, ThemeRegistry.resolve(AppThemeId.fromId("missing")))
    }

    @Test
    fun everyThemeProvidesCompleteLightAndDarkPalettesAndNames() {
        ThemeRegistry.all.forEach { spec ->
            assertTrue(spec.name(AppLanguage.TRADITIONAL_CHINESE).isNotBlank())
            assertTrue(spec.name(AppLanguage.SIMPLIFIED_CHINESE).isNotBlank())
            assertTrue(spec.description(AppLanguage.TRADITIONAL_CHINESE).isNotBlank())
            assertTrue(spec.description(AppLanguage.SIMPLIFIED_CHINESE).isNotBlank())

            val light = spec.colorScheme(false)
            val dark = spec.colorScheme(true)
            assertNotEquals("Light and dark background should differ for ${spec.id}", light.background, dark.background)

            val lightExtras = spec.extras(false)
            val darkExtras = spec.extras(true)
            assertEquals(false, lightExtras.isDark)
            assertEquals(true, darkExtras.isDark)

            // Verify distinct preview palettes exist for both appearances
            val pLight = spec.previewPalette(false)
            val pDark = spec.previewPalette(true)
            assertNotEquals(pLight.background, pDark.background)
        }
    }

    @Test
    fun xuejianThemeIdAndIconIdAreDistinctTypes() {
        val theme = AppThemeId.fromId("xuejian")
        val icon = LauncherIconCatalog.findById("xuejian")
        assertEquals(AppThemeId.XUEJIAN, theme)
        assertEquals("xuejian", icon?.id)
        assertEquals("雪箋", ThemeRegistry.resolve(theme).name(AppLanguage.TRADITIONAL_CHINESE))
        assertEquals("雪見燈", icon?.label(AppLanguage.TRADITIONAL_CHINESE))
    }
}
