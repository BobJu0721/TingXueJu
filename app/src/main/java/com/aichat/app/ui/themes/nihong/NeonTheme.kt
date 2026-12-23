package com.aichat.app.ui.themes.nihong

import androidx.compose.foundation.shape.CutCornerShape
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
 * 「霓虹」：雪夜都市裡的終端機；淺色版是白天的工業標籤。
 * 來源：PR #4 `ui/nihong` (`de847d72f8f16dcc3accaa52b48a1543b9d58c35`)
 */
private class Neon(
    val base: Color,
    val panel: Color,
    val well: Color,
    val line: Color,
    val edge: Color,
    val ink: Color,
    val inkSoft: Color,
    val cyan: Color,
    val cyanWash: Color,
    val alert: Color,
    val onAlert: Color,
)

private val Night = Neon(
    base = Color(0xFF0A0D0E),
    panel = Color(0xFF12181A),
    well = Color(0xFF1B2427),
    line = Color(0xFF2A3639),
    edge = Color(0xFF64797B),
    ink = Color(0xFFD9E4E2),
    inkSoft = Color(0xFF8FA3A3),
    cyan = Color(0xFF28E0E0),
    cyanWash = Color(0xFF0F2B2E),
    alert = Color(0xFFFF3D6E),
    onAlert = Color(0xFF0A0D0E),
)

private val Day = Neon(
    base = Color(0xFFE9EDEC),
    panel = Color(0xFFF8FAF9),
    well = Color(0xFFDCE3E1),
    line = Color(0xFFBCC7C5),
    edge = Color(0xFF667576),
    ink = Color(0xFF101516),
    inkSoft = Color(0xFF465556),
    cyan = Color(0xFF006E73),
    cyanWash = Color(0xFFCFE6E6),
    alert = Color(0xFFC2143F),
    onAlert = Color(0xFFFFFFFF),
)

internal val NeonAcid = Color(0xFFF5E400)
internal val NeonBlack = Color(0xFF0A0D0E)
internal val NeonMono: FontFamily = FontFamily.Monospace

internal fun neonColorScheme(dark: Boolean): ColorScheme {
    val p = if (dark) Night else Day
    val from = if (dark) darkColorScheme() else lightColorScheme()
    return from.copy(
        primary = p.cyan,
        onPrimary = if (dark) NeonBlack else Color.White,
        primaryContainer = p.cyanWash,
        onPrimaryContainer = p.ink,
        inversePrimary = p.cyan,
        secondary = p.ink,
        onSecondary = p.base,
        secondaryContainer = p.well,
        onSecondaryContainer = p.ink,
        tertiary = p.inkSoft,
        onTertiary = p.base,
        tertiaryContainer = p.well,
        onTertiaryContainer = p.ink,
        background = p.base,
        onBackground = p.ink,
        surface = p.panel,
        onSurface = p.ink,
        surfaceVariant = p.well,
        onSurfaceVariant = p.inkSoft,
        surfaceTint = Color.Transparent,
        inverseSurface = p.ink,
        inverseOnSurface = p.base,
        error = p.alert,
        onError = p.onAlert,
        errorContainer = p.well,
        onErrorContainer = p.alert,
        outline = p.edge,
        outlineVariant = p.line,
        scrim = Color.Black,
        surfaceBright = p.panel,
        surfaceDim = p.well,
        surfaceContainerLowest = p.base,
        surfaceContainerLow = p.panel,
        surfaceContainer = p.panel,
        surfaceContainerHigh = p.panel,
        surfaceContainerHighest = p.well,
    )
}

internal fun neonMark(dark: Boolean): Color = if (dark) NeonAcid else Day.ink
internal fun neonUserPanel(dark: Boolean): Color = if (dark) Color(0xFF1B1C10) else Color(0xFFFCF8D2)

private fun neonScatter(seed: String): Int {
    var h = seed.hashCode()
    h = (h xor (h ushr 16)) * 0x45d9f3b
    h = (h xor (h ushr 16)) * 0x45d9f3b
    return h xor (h ushr 16)
}

private val NeonSeedColors = listOf(
    Color(0xFF28E0E0), Color(0xFF7BE3A0), Color(0xFFFF9F43),
    Color(0xFFA9C7D8), Color(0xFFD9E4E2), Color(0xFFD3B27A),
)

internal fun neonSeedColor(seed: String): Color =
    NeonSeedColors[Math.floorMod(neonScatter(seed), NeonSeedColors.size)]

internal val NeonProseStyle = TextStyle(fontSize = 16.sp, lineHeight = 26.5.sp, letterSpacing = 0.sp)

internal val NeonTypography = Typography().let { t ->
    fun TextStyle.block(size: Int, line: Int) =
        copy(fontSize = size.sp, lineHeight = line.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.3).sp)
    t.copy(
        displaySmall = t.displaySmall.block(34, 42),
        headlineLarge = t.headlineLarge.block(30, 38),
        headlineMedium = t.headlineMedium.block(26, 34),
        headlineSmall = t.headlineSmall.block(21, 29),
        titleLarge = t.titleLarge.block(20, 28),
        titleMedium = t.titleMedium.block(17, 25),
        titleSmall = t.titleSmall.block(14, 21),
        bodyLarge = t.bodyLarge.copy(fontSize = 16.sp, lineHeight = 26.sp, letterSpacing = 0.sp),
        bodyMedium = t.bodyMedium.copy(fontSize = 14.sp, lineHeight = 22.sp, letterSpacing = 0.sp),
        bodySmall = t.bodySmall.copy(fontSize = 13.sp, lineHeight = 20.sp, letterSpacing = 0.sp),
        labelLarge = t.labelLarge.copy(fontSize = 15.sp, lineHeight = 21.sp, letterSpacing = 0.sp),
        labelMedium = t.labelMedium.copy(fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.sp),
        labelSmall = t.labelSmall.copy(fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.sp),
    )
}

internal val NeonShapes = Shapes(
    extraSmall = CutCornerShape(topEnd = 8.dp),
    small = CutCornerShape(topEnd = 10.dp),
    medium = CutCornerShape(topEnd = 14.dp),
    large = CutCornerShape(topEnd = 18.dp),
    extraLarge = CutCornerShape(topEnd = 24.dp),
)
