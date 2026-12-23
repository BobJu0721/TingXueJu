package com.aichat.app.ui.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Color and typography tokens beyond Material 3 [androidx.compose.material3.ColorScheme].
 */
data class ThemeExtras(
    val isDark: Boolean,
    val barColor: Color,
    val userBubbleColor: Color,
    val userBubbleContentColor: Color,
    val aiBubbleColor: Color,
    val aiBubbleContentColor: Color,
    val noteCardColor: Color,
    val accentFill: Color,
    val onAccentFill: Color,
    val markColor: Color,
    val cardShape: Shape = RoundedCornerShape(20.dp),
    val tileShape: Shape = RoundedCornerShape(14.dp),
    val buttonShape: Shape = RoundedCornerShape(16.dp),
    val fieldShape: Shape = RoundedCornerShape(14.dp),
    val dialogShape: Shape = RoundedCornerShape(22.dp),
    val userBubbleShape: Shape = RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp),
    val aiBubbleShape: Shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp),
    val proseStyle: TextStyle = TextStyle(fontSize = 16.sp, lineHeight = 25.sp),
    val metaFontFamily: FontFamily = FontFamily.Default,
    val showChatAvatars: Boolean = true,
    val useChatBubbles: Boolean = true,
    val useHairlineCards: Boolean = false,
    val useBorderedCards: Boolean = false,
    val useDashedPrivateNote: Boolean = false,
    val useGlassBackdrop: Boolean = false,
    val hasTerminalScanlines: Boolean = false,
    val hasCornerNotches: Boolean = false,
    val hasScrollRoller: Boolean = false,
    val pageHorizontalPadding: Dp = 22.dp,
    val cardSpacing: Dp = 12.dp,
    val headerLargeSizeSp: Float = 34f,
    val headerFontWeightBold: Boolean = true,
)

/**
 * Miniature swatch colors used to draw lightweight schematic theme preview cards
 * inside PersonalizationScreen without instantiating six full screens.
 */
data class ThemePreviewPalette(
    val background: Color,
    val surface: Color,
    val navSurface: Color,
    val primary: Color,
    val accent: Color,
    val ink: Color,
    val userMsg: Color,
    val aiMsg: Color,
    val navLayout: PreviewNavLayout,
)

enum class PreviewNavLayout {
    BOTTOM_BAR,
    LEFT_SPINE,
    BOTTOM_DOCK_PLUS,
    FLOATING_PILL,
    TOP_OR_BOTTOM_DECK,
    SWORD_DECK,
}
