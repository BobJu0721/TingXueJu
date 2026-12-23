package com.aichat.app.ui.themes.bingjing

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 「冰鏡」色票：深色是夜裡的冰川，淺色是清晨的薄冰，強調色取自極光。
 * 來源：PR #3 `ui/bingjing` (`31c26a801ce9e074dd4df9ddded22bcc803fb99a`)
 */
object Ice {
    val Glacier = Color(0xFF0B1A24)
    val GlacierRaised = Color(0xFF132A36)
    val GlacierLift = Color(0xFF1E3A47)
    val Aurora = Color(0xFF6FE0D0)
    val Frost = Color(0xFFDDF1F7)

    val ThinIce = Color(0xFFE4EFF4)
    val ThinIceRaised = Color(0xFFF6FBFD)
    val ThinIceLift = Color(0xFFD0E1E9)
    val DeepWater = Color(0xFF0E2430)
    val Lagoon = Color(0xFF075650)
}

internal fun iceColorScheme(dark: Boolean): ColorScheme = if (dark) {
    darkColorScheme(
        primary = Ice.Aurora,
        onPrimary = Color(0xFF05241F),
        primaryContainer = Color(0xFF1C5450),
        onPrimaryContainer = Color(0xFFDDFBF5),
        inversePrimary = Ice.Lagoon,
        secondary = Color(0xFF9CCBDD),
        onSecondary = Color(0xFF0A2632),
        secondaryContainer = Ice.GlacierLift,
        onSecondaryContainer = Ice.Frost,
        tertiary = Ice.Aurora,
        onTertiary = Color(0xFF05241F),
        tertiaryContainer = Ice.GlacierLift,
        onTertiaryContainer = Ice.Frost,
        background = Ice.Glacier,
        onBackground = Ice.Frost,
        surface = Ice.GlacierRaised,
        onSurface = Ice.Frost,
        surfaceVariant = Ice.GlacierLift,
        onSurfaceVariant = Color(0xFFB4CFD9),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFF06121A),
        inverseOnSurface = Color(0xFFC9E6EE),
        error = Color(0xFFFFBDB5),
        onError = Color(0xFF410E0A),
        errorContainer = Color(0xFF5A2320),
        onErrorContainer = Color(0xFFFFDAD6),
        outline = Color(0xFF6E8E9B),
        outlineVariant = Color(0xFF2F4D5A),
        scrim = Color.Black,
        surfaceBright = Ice.GlacierLift,
        surfaceDim = Ice.Glacier,
        surfaceContainerLowest = Ice.Glacier,
        surfaceContainerLow = Ice.GlacierRaised,
        surfaceContainer = Ice.GlacierRaised,
        surfaceContainerHigh = Color(0xFF18323F),
        surfaceContainerHighest = Ice.GlacierLift,
    )
} else {
    lightColorScheme(
        primary = Ice.Lagoon,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFBCE6DF),
        onPrimaryContainer = Color(0xFF07332F),
        inversePrimary = Ice.Aurora,
        secondary = Color(0xFF2E5B6E),
        onSecondary = Color.White,
        secondaryContainer = Ice.ThinIceLift,
        onSecondaryContainer = Ice.DeepWater,
        tertiary = Ice.Lagoon,
        onTertiary = Color.White,
        tertiaryContainer = Ice.ThinIceLift,
        onTertiaryContainer = Ice.DeepWater,
        background = Ice.ThinIce,
        onBackground = Ice.DeepWater,
        surface = Ice.ThinIceRaised,
        onSurface = Ice.DeepWater,
        surfaceVariant = Ice.ThinIceLift,
        onSurfaceVariant = Color(0xFF344E5A),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFF143341),
        inverseOnSurface = Color(0xFFE2F2F7),
        error = Color(0xFF9A1F18),
        onError = Color.White,
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410E0A),
        outline = Color(0xFF66828E),
        outlineVariant = Color(0xFFB4CAD4),
        scrim = Color.Black,
        surfaceBright = Color.White,
        surfaceDim = Ice.ThinIceLift,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Ice.ThinIceRaised,
        surfaceContainer = Ice.ThinIceRaised,
        surfaceContainerHigh = Color(0xFFEBF4F8),
        surfaceContainerHighest = Ice.ThinIceLift,
    )
}

internal val IceTypography = Typography(
    displayMedium = TextStyle(fontSize = 40.sp, lineHeight = 50.sp, fontWeight = FontWeight.Light, letterSpacing = 2.sp),
    headlineLarge = TextStyle(fontSize = 34.sp, lineHeight = 44.sp, fontWeight = FontWeight.Light, letterSpacing = 2.sp),
    headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 35.sp, fontWeight = FontWeight.Normal, letterSpacing = 1.sp),
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.2.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 27.sp, letterSpacing = 0.2.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 22.sp, letterSpacing = 0.1.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp),
    labelMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp),
    labelSmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.3.sp),
)

internal val IceShapes = Shapes(
    extraSmall = RoundedCornerShape(14.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)
