package com.aichat.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 「爐邊」色盤：一種中性底，加四塊實色。
 *
 * 色塊只有實色，沒有漸層與陰影；黃與冰藍上一律用墨字。
 */
object Hearth {
    val Mist = Color(0xFFECEEF0)
    val Ink = Color(0xFF191C20)
    val Night = Color(0xFF121416)

    val Ember = Color(0xFFCF4318)
    val EmberNight = Color(0xFFF26B3A)
    val Pine = Color(0xFF1E5B4F)
    val PineNight = Color(0xFF2B7565)
    val Butter = Color(0xFFF2C14E)
    val ButterNight = Color(0xFFD9A93A)
    val Ice = Color(0xFFBFD7E4)
    val IceNight = Color(0xFF35505F)

    /** 磚與磚之間的固定間距。 */
    val Gap = 10.dp
    /** 頁面左右邊界。 */
    val Edge = 14.dp
    val TileShape = RoundedCornerShape(26.dp)
    val BlockShape = RoundedCornerShape(18.dp)
}

/**
 * 把色盤對應到 Material 3 角色：
 *  - primary            -> 爐火橘（主動作、使用者訊息）
 *  - secondary          -> 松綠
 *  - tertiary           -> 奶油黃
 *  - tertiaryContainer  -> 冰藍
 *  - surface            -> 中性磚
 *  - inverseSurface     -> 墨色磚
 */
fun iosColorScheme(dark: Boolean): ColorScheme = if (dark) {
    darkColorScheme(
        primary = Hearth.EmberNight,
        onPrimary = Hearth.Ink,
        primaryContainer = Color(0xFF55291A),
        onPrimaryContainer = Color(0xFFFFE3D8),
        inversePrimary = Hearth.Ember,
        secondary = Hearth.PineNight,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF24463F),
        onSecondaryContainer = Color(0xFFDDF0EA),
        tertiary = Hearth.ButterNight,
        onTertiary = Hearth.Ink,
        tertiaryContainer = Hearth.IceNight,
        onTertiaryContainer = Color.White,
        background = Hearth.Night,
        onBackground = Color(0xFFF1F3F5),
        surface = Color(0xFF1F2327),
        onSurface = Color(0xFFF1F3F5),
        surfaceVariant = Color(0xFF2D3338),
        onSurfaceVariant = Color(0xFFB9C1C8),
        inverseSurface = Color(0xFFE6E9EC),
        inverseOnSurface = Hearth.Ink,
        error = Color(0xFFFF8A80),
        onError = Hearth.Ink,
        errorContainer = Color(0xFF5C1F1B),
        onErrorContainer = Color(0xFFFFDAD6),
        outline = Color(0xFF7C858E),
        outlineVariant = Color(0xFF3A4147),
        scrim = Color.Black,
        surfaceBright = Color(0xFF2D3338),
        surfaceDim = Hearth.Night,
        surfaceContainerLowest = Hearth.Night,
        surfaceContainerLow = Color(0xFF1F2327),
        surfaceContainer = Color(0xFF1F2327),
        surfaceContainerHigh = Color(0xFF262B30),
        surfaceContainerHighest = Color(0xFF2D3338),
    )
} else {
    lightColorScheme(
        primary = Hearth.Ember,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFF9D9CB),
        onPrimaryContainer = Hearth.Ink,
        inversePrimary = Hearth.EmberNight,
        secondary = Hearth.Pine,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFCDE2DB),
        onSecondaryContainer = Hearth.Ink,
        tertiary = Hearth.Butter,
        onTertiary = Hearth.Ink,
        tertiaryContainer = Hearth.Ice,
        onTertiaryContainer = Hearth.Ink,
        background = Hearth.Mist,
        onBackground = Hearth.Ink,
        surface = Color.White,
        onSurface = Hearth.Ink,
        surfaceVariant = Color(0xFFDCE0E4),
        onSurfaceVariant = Color(0xFF474E55),
        inverseSurface = Hearth.Ink,
        inverseOnSurface = Hearth.Mist,
        error = Color(0xFFB3261E),
        onError = Color.White,
        errorContainer = Color(0xFFF7D5D2),
        onErrorContainer = Color(0xFF5C120D),
        outline = Color(0xFF7D868E),
        outlineVariant = Color(0xFFC9CFD5),
        scrim = Color.Black,
        surfaceBright = Color.White,
        surfaceDim = Color(0xFFDCE0E4),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color.White,
        surfaceContainer = Color.White,
        surfaceContainerHigh = Color.White,
        surfaceContainerHighest = Color(0xFFDCE0E4),
    )
}

private fun style(size: Int, line: Int, weight: FontWeight) = TextStyle(
    fontFamily = FontFamily.SansSerif, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = 0.sp,
)

val HearthTypography = Typography(
    displayLarge = style(48, 54, FontWeight.Black),
    displayMedium = style(40, 46, FontWeight.Black),
    displaySmall = style(34, 40, FontWeight.Black),
    headlineLarge = style(30, 36, FontWeight.Black),
    headlineMedium = style(26, 32, FontWeight.Black),
    headlineSmall = style(22, 28, FontWeight.Black),
    titleLarge = style(20, 26, FontWeight.ExtraBold),
    titleMedium = style(17, 23, FontWeight.ExtraBold),
    titleSmall = style(15, 20, FontWeight.ExtraBold),
    bodyLarge = style(16, 25, FontWeight.Normal),
    bodyMedium = style(15, 22, FontWeight.Normal),
    bodySmall = style(13, 19, FontWeight.Medium),
    labelLarge = style(16, 22, FontWeight.ExtraBold),
    labelMedium = style(13, 18, FontWeight.Bold),
    labelSmall = style(12, 16, FontWeight.Bold),
)

val HearthShapes = Shapes(
    extraSmall = RoundedCornerShape(18.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
