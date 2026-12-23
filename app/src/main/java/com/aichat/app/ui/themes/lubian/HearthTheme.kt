package com.aichat.app.ui.themes.lubian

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
 * 「爐邊」色盤：一種中性底，加四塊實色（爐火橘、松綠、奶油黃、冰藍）。
 * 來源：PR #2 `ui/lubian` (`44db891e211a318b85e59885664a8021406fd64a`)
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

    val Gap = 10.dp
    val Edge = 14.dp
    val TileShape = RoundedCornerShape(26.dp)
    val BlockShape = RoundedCornerShape(18.dp)
}

internal fun hearthColorScheme(dark: Boolean): ColorScheme = if (dark) {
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

private fun hStyle(size: Int, line: Int, weight: FontWeight) = TextStyle(
    fontFamily = FontFamily.SansSerif, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = 0.sp,
)

internal val HearthTypography = Typography(
    displayLarge = hStyle(48, 54, FontWeight.Black),
    displayMedium = hStyle(40, 46, FontWeight.Black),
    displaySmall = hStyle(34, 40, FontWeight.Black),
    headlineLarge = hStyle(30, 36, FontWeight.Black),
    headlineMedium = hStyle(26, 32, FontWeight.Black),
    headlineSmall = hStyle(22, 28, FontWeight.Black),
    titleLarge = hStyle(20, 26, FontWeight.ExtraBold),
    titleMedium = hStyle(17, 23, FontWeight.ExtraBold),
    titleSmall = hStyle(15, 20, FontWeight.ExtraBold),
    bodyLarge = hStyle(16, 25, FontWeight.Normal),
    bodyMedium = hStyle(15, 22, FontWeight.Normal),
    bodySmall = hStyle(13, 19, FontWeight.Medium),
    labelLarge = hStyle(16, 22, FontWeight.ExtraBold),
    labelMedium = hStyle(13, 18, FontWeight.Bold),
    labelSmall = hStyle(12, 16, FontWeight.Bold),
)

internal val HearthShapes = Shapes(
    extraSmall = RoundedCornerShape(18.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
