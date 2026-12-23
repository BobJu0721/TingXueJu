package com.aichat.app.ui.design

import android.view.WindowInsetsController
import androidx.activity.compose.LocalActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import com.aichat.app.data.AppThemeId
import com.aichat.app.ui.chat.MessageExtraActionHandler
import com.aichat.app.ui.chat.MessageMoreMenuDecorator
import com.aichat.app.ui.chat.SettingsExtraEntriesProvider

/**
 * Single root theme wrapper. Updating [themeId] or [darkTheme] swaps color scheme,
 * typography, shapes, extras, and system bar icons in place without recreating the
 * Activity or discarding NavHost / Pager / ViewModel state.
 */
@Composable
fun AppTheme(
    themeId: AppThemeId,
    darkTheme: Boolean,
    messageMenuDecorator: MessageMoreMenuDecorator = LocalMessageMenuDecorator.current,
    extraMessageActionHandler: MessageExtraActionHandler? = LocalExtraMessageActionHandler.current,
    settingsExtraEntries: SettingsExtraEntriesProvider = LocalSettingsExtraEntries.current,
    content: @Composable () -> Unit,
) {
    val spec = remember(themeId) { ThemeRegistry.resolve(themeId) }
    val colorScheme = remember(themeId, darkTheme) { spec.colorScheme(darkTheme) }
    val extras = remember(themeId, darkTheme) { spec.extras(darkTheme) }

    val window = LocalActivity.current?.window
    SideEffect {
        window?.insetsController?.let { controller ->
            val lightStatus = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
            val lightNav = WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            controller.setSystemBarsAppearance(if (darkTheme) 0 else lightStatus, lightStatus)
            controller.setSystemBarsAppearance(if (darkTheme) 0 else lightNav, lightNav)
        }
    }

    CompositionLocalProvider(
        LocalAppTheme provides spec,
        LocalThemeExtras provides extras,
        LocalMessageMenuDecorator provides messageMenuDecorator,
        LocalExtraMessageActionHandler provides extraMessageActionHandler,
        LocalSettingsExtraEntries provides settingsExtraEntries,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = spec.typography,
            shapes = spec.shapes,
            content = content,
        )
    }
}
