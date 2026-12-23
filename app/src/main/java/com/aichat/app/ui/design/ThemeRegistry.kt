package com.aichat.app.ui.design

import androidx.compose.runtime.staticCompositionLocalOf
import com.aichat.app.data.AppThemeId
import com.aichat.app.ui.chat.MessageExtraActionHandler
import com.aichat.app.ui.chat.MessageMoreMenuDecorator
import com.aichat.app.ui.chat.SettingsExtraEntriesProvider
import com.aichat.app.ui.themes.bingjing.BingjingThemeSpec
import com.aichat.app.ui.themes.jiange.JiangeThemeSpec
import com.aichat.app.ui.themes.lubian.LubianThemeSpec
import com.aichat.app.ui.themes.nihong.NihongThemeSpec
import com.aichat.app.ui.themes.original.OriginalThemeSpec
import com.aichat.app.ui.themes.xuejian.XuejianThemeSpec

/**
 * Single centralized mapping from [AppThemeId] to [AppThemeSpec].
 * Feature files must NEVER scatter `if (theme == ...)` branches.
 */
object ThemeRegistry {
    val original: AppThemeSpec = OriginalThemeSpec

    val all: List<AppThemeSpec> = listOf(
        OriginalThemeSpec,
        XuejianThemeSpec,
        LubianThemeSpec,
        BingjingThemeSpec,
        NihongThemeSpec,
        JiangeThemeSpec,
    )

    private val byId: Map<AppThemeId, AppThemeSpec> = all.associateBy { it.id }

    fun resolve(id: AppThemeId): AppThemeSpec = byId[id] ?: original
}

val LocalAppTheme = staticCompositionLocalOf<AppThemeSpec> { ThemeRegistry.original }
val LocalThemeExtras = staticCompositionLocalOf<ThemeExtras> { ThemeRegistry.original.extras(dark = false) }
val LocalMessageMenuDecorator = staticCompositionLocalOf<MessageMoreMenuDecorator> { { _, entries -> entries } }
val LocalExtraMessageActionHandler = staticCompositionLocalOf<MessageExtraActionHandler?> { null }
val LocalSettingsExtraEntries = staticCompositionLocalOf<SettingsExtraEntriesProvider> { { emptyList() } }
