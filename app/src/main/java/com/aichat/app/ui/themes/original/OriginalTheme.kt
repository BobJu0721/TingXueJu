package com.aichat.app.ui.themes.original

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aichat.app.Screen
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.AppThemeId
import com.aichat.app.pick
import com.aichat.app.ui.design.AppThemeSpec
import com.aichat.app.ui.design.ConversationsLayoutRenderer
import com.aichat.app.ui.design.DefaultConversationsLayoutRenderer
import com.aichat.app.ui.design.DefaultLibraryLayoutRenderer
import com.aichat.app.ui.design.DefaultMessageActionsRenderer
import com.aichat.app.ui.design.DefaultMessageFrameRenderer
import com.aichat.app.ui.design.DefaultProfilesLayoutRenderer
import com.aichat.app.ui.design.DefaultSettingsLayoutRenderer
import com.aichat.app.ui.design.LibraryLayoutRenderer
import com.aichat.app.ui.design.MessageActionsRenderer
import com.aichat.app.ui.design.MessageFrameRenderer
import com.aichat.app.ui.design.PreviewNavLayout
import com.aichat.app.ui.design.ProfilesLayoutRenderer
import com.aichat.app.ui.design.RootNavigationRenderer
import com.aichat.app.ui.design.SettingsLayoutRenderer
import com.aichat.app.ui.design.ThemeExtras
import com.aichat.app.ui.design.ThemePreviewPalette
import com.aichat.app.ui.theme.Ios
import com.aichat.app.ui.theme.iosColorScheme

object OriginalThemeSpec : AppThemeSpec {
    override val id = AppThemeId.ORIGINAL
    override val nameTraditional = "原版"
    override val nameSimplified = "原版"
    override val descriptionTraditional = "經典簡約的底部導覽與對話泡泡"
    override val descriptionSimplified = "经典简约的底部导航与对话泡泡"

    override fun colorScheme(dark: Boolean): ColorScheme = iosColorScheme(dark)
    override val typography: Typography = Typography()
    override val shapes: Shapes = Shapes()

    override fun extras(dark: Boolean) = ThemeExtras(
        isDark = dark,
        barColor = Ios.bar(dark),
        userBubbleColor = if (dark) Ios.BlueDark else Ios.BlueLight,
        userBubbleContentColor = Color.White,
        aiBubbleColor = if (dark) Ios.FillDark else Color(0xFFE9E9EB),
        aiBubbleContentColor = if (dark) Color.White else Color.Black,
        noteCardColor = if (dark) Color(0xFF2C2C2E).copy(alpha = 0.72f) else Color(0xFFEFEFF3).copy(alpha = 0.8f),
        accentFill = if (dark) Ios.BlueDark else Ios.BlueLight,
        onAccentFill = Color.White,
        markColor = if (dark) Ios.BlueDark else Ios.BlueLight,
        cardShape = RoundedCornerShape(20.dp),
        userBubbleShape = RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp),
        aiBubbleShape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp),
    )

    override fun previewPalette(dark: Boolean) = ThemePreviewPalette(
        background = if (dark) Ios.GroupedBackgroundDark else Ios.GroupedBackgroundLight,
        surface = if (dark) Ios.CardDark else Ios.CardLight,
        navSurface = if (dark) Ios.BarDark else Ios.BarLight,
        primary = if (dark) Ios.BlueDark else Ios.BlueLight,
        accent = if (dark) Ios.GreenDark else Ios.GreenLight,
        ink = if (dark) Color.White else Color.Black,
        userMsg = if (dark) Ios.BlueDark else Ios.BlueLight,
        aiMsg = if (dark) Ios.FillDark else Color(0xFFE9E9EB),
        navLayout = PreviewNavLayout.BOTTOM_BAR,
    )

    override val rootNavigationRenderer: RootNavigationRenderer = OriginalRootNavigationRenderer
    override val messageFrameRenderer: MessageFrameRenderer = DefaultMessageFrameRenderer
    override val messageActionsRenderer: MessageActionsRenderer = DefaultMessageActionsRenderer
    override val conversationsLayoutRenderer: ConversationsLayoutRenderer = DefaultConversationsLayoutRenderer
    override val profilesLayoutRenderer: ProfilesLayoutRenderer = DefaultProfilesLayoutRenderer
    override val libraryLayoutRenderer: LibraryLayoutRenderer = DefaultLibraryLayoutRenderer
    override val settingsLayoutRenderer: SettingsLayoutRenderer = DefaultSettingsLayoutRenderer
}

private object OriginalRootNavigationRenderer : RootNavigationRenderer {
    @Composable
    override fun Render(
        selected: Screen,
        roots: List<Screen>,
        language: AppLanguage,
        pagerPosition: () -> Float,
        onSelect: (Screen) -> Unit,
        onNewChat: () -> Unit,
        content: @Composable (PaddingValues) -> Unit,
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets(0.dp),
            containerColor = Color.Transparent,
            bottomBar = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 0.dp,
                    color = com.aichat.app.ui.design.LocalThemeExtras.current.barColor,
                ) {
                    Column(Modifier.navigationBarsPadding()) {
                        Box(Modifier.fillMaxWidth().height(0.5.dp).background(MaterialTheme.colorScheme.outlineVariant))
                        Row(
                            modifier = Modifier.fillMaxWidth().height(62.dp).padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            roots.forEach { screen ->
                                val (label, icon) = rootTabMeta(screen, language)
                                OriginalBottomItem(
                                    label = label,
                                    icon = icon,
                                    selected = selected == screen,
                                    onClick = { onSelect(screen) },
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                }
            },
            content = content,
        )
    }
}

private fun rootTabMeta(screen: Screen, language: AppLanguage): Pair<String, ImageVector> = when (screen) {
    Screen.CONVERSATIONS -> language.pick("對話", "对话") to Icons.Default.Chat
    Screen.CHARACTERS -> language.pick("角色", "角色") to Icons.Default.Person
    Screen.LIBRARY -> language.pick("資料庫", "资料库") to Icons.Default.Storage
    else -> language.pick("設定", "设置") to Icons.Default.Settings
}

@Composable
private fun RowScope.OriginalBottomItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxSize()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(26.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, color = color, fontSize = 12.sp, maxLines = 1)
    }
}
