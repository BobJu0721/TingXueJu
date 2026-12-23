package com.aichat.app.ui.themes.jiange

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 「劍閣」：藏劍也藏書的樓閣。深色是夜裡的漆木與銅燈，淺色是舊絹與石青。
 * 來源：PR #5 `ui/jiange` (`d3070b0959e7d724a0b1f7721f6bcaecba2a8282`)
 */
private class Pavilion(
    val base: Color,
    val panel: Color,
    val well: Color,
    val line: Color,
    val edge: Color,
    val ink: Color,
    val inkSoft: Color,
    val steel: Color,
    val steelWash: Color,
    val alert: Color,
    val onAlert: Color,
)

private val Night = Pavilion(
    base = Color(0xFF191210),
    panel = Color(0xFF261B17),
    well = Color(0xFF33251F),
    line = Color(0xFF4B392F),
    edge = Color(0xFF947A5F),
    ink = Color(0xFFECE1CB),
    inkSoft = Color(0xFFBBAA91),
    steel = Color(0xFF9CC8C1),
    steelWash = Color(0xFF1F302E),
    alert = Color(0xFFEE7D63),
    onAlert = Color(0xFF191210),
)

private val Day = Pavilion(
    base = Color(0xFFE2DECA),
    panel = Color(0xFFF2EFE0),
    well = Color(0xFFD4CFB6),
    line = Color(0xFFBAB294),
    edge = Color(0xFF756C51),
    ink = Color(0xFF221E15),
    inkSoft = Color(0xFF534B39),
    steel = Color(0xFF1C5263),
    steelWash = Color(0xFFC6D6D1),
    alert = Color(0xFFA12E1F),
    onAlert = Color(0xFFFBF7EA),
)

internal val Gilt = Color(0xFFD8AC5A)
internal val Azurite = Color(0xFF1D4E63)
internal val Brass = Color(0xFFCFA661)
internal val OnCloth = Color(0xFFF4ECD8)
internal val PaperInk = Color(0xFF231B12)
internal val PaperInkSoft = Color(0xFF4E3F2B)
internal val SealRed = Color(0xFF9E2B20)
internal val Songti: FontFamily = FontFamily.Serif

private val Cloths = listOf(
    Color(0xFF27475E), Color(0xFF35594A), Color(0xFF7B4727),
    Color(0xFF3A3F49), Color(0xFF5B3448), Color(0xFF5F5426),
)

private fun pavilionScatter(seed: String): Int {
    var h = seed.hashCode()
    h = (h xor (h ushr 16)) * 0x45d9f3b
    h = (h xor (h ushr 16)) * 0x45d9f3b
    return h xor (h ushr 16)
}

internal fun clothColor(seed: String): Color = Cloths[Math.floorMod(pavilionScatter(seed), Cloths.size)]
internal fun pavilionGilt(dark: Boolean): Color = if (dark) Gilt else Azurite
internal fun pavilionOnGilt(dark: Boolean): Color = if (dark) Night.base else Color(0xFFF6F2E2)
internal fun pavilionUserPanel(dark: Boolean): Color = if (dark) Color(0xFF2E3222) else Color(0xFFDCDDB2)
internal fun pavilionWood(dark: Boolean): Color = if (dark) Color(0xFF5B3A29) else Color(0xFF7A5034)
internal fun pavilionPaper(dark: Boolean): Color = if (dark) Color(0xFFCFBF9A) else Color(0xFFF6F1DF)

internal val ColorScheme.isNight: Boolean get() = background.luminance() < 0.5f
internal val ColorScheme.gilt: Color get() = if (isNight) Gilt else Azurite
internal val ColorScheme.onGilt: Color get() = if (isNight) Night.base else Color(0xFFF6F2E2)
internal val ColorScheme.mark: Color get() = if (isNight) Gilt else Color(0xFF7D4F1C)
internal val ColorScheme.userPanel: Color get() = if (isNight) Color(0xFF2E3222) else Color(0xFFDCDDB2)
internal val ColorScheme.bamboo: Color get() = if (isNight) Color(0xFF8C9562) else Color(0xFF7C8344)
internal val ColorScheme.field: Color get() = if (isNight) Night.well else Color(0xFFFBF8EC)
internal val ColorScheme.cord: Color get() = if (isNight) Color(0xFFB4573F) else Color(0xFF8E3323)
internal val ColorScheme.wood: Color get() = if (isNight) Color(0xFF5B3A29) else Color(0xFF7A5034)
internal val ColorScheme.woodShade: Color get() = if (isNight) Color(0xFF37221A) else Color(0xFF573622)
internal val ColorScheme.paper: Color get() = if (isNight) Color(0xFFCFBF9A) else Color(0xFFF6F1DF)
internal val ColorScheme.paperLine: Color get() = if (isNight) Color(0xFF9C7A54) else Color(0xFFB98F6B)

internal fun pavilionColorScheme(dark: Boolean): ColorScheme {
    val p = if (dark) Night else Day
    val from = if (dark) darkColorScheme() else lightColorScheme()
    return from.copy(
        primary = p.steel,
        onPrimary = if (dark) p.base else p.panel,
        primaryContainer = p.steelWash,
        onPrimaryContainer = p.ink,
        inversePrimary = p.steel,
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

internal val PavilionProseStyle = TextStyle(fontFamily = Songti, fontSize = 17.sp, lineHeight = 29.5.sp, letterSpacing = 0.2.sp)

internal val PavilionTypography = Typography().let { t ->
    fun TextStyle.title(size: Int, line: Int) =
        copy(fontFamily = Songti, fontSize = size.sp, lineHeight = line.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    fun TextStyle.text(size: Int, line: Int) = copy(fontFamily = Songti, fontSize = size.sp, lineHeight = line.sp, letterSpacing = 0.sp)
    t.copy(
        displaySmall = t.displaySmall.title(34, 44),
        headlineLarge = t.headlineLarge.title(30, 40),
        headlineMedium = t.headlineMedium.title(26, 36),
        headlineSmall = t.headlineSmall.title(21, 30),
        titleLarge = t.titleLarge.title(20, 29),
        titleMedium = t.titleMedium.title(17, 26),
        titleSmall = t.titleSmall.title(14, 21),
        bodyLarge = t.bodyLarge.text(16, 26),
        bodyMedium = t.bodyMedium.text(14, 22),
        bodySmall = t.bodySmall.text(13, 20),
        labelLarge = t.labelLarge.text(15, 21),
        labelMedium = t.labelMedium.text(13, 18),
        labelSmall = t.labelSmall.text(12, 17),
    )
}

internal fun notchedPath(size: Size, corner: Float, inset: Float = 0f): Path = Path().apply {
    val r = corner.coerceIn(0f, minOf(size.width, size.height) / 2)
    val l = inset; val t = inset; val rgt = size.width - inset; val b = size.height - inset
    if (r <= 0f) {
        addRect(Rect(l, t, rgt.coerceAtLeast(l), b.coerceAtLeast(t)))
        return@apply
    }
    moveTo(l + r, t)
    lineTo(rgt - r, t)
    arcTo(Rect(rgt - r, t - r, rgt + r, t + r), 180f, -90f, false)
    lineTo(rgt, b - r)
    arcTo(Rect(rgt - r, b - r, rgt + r, b + r), 270f, -90f, false)
    lineTo(l + r, b)
    arcTo(Rect(l - r, b - r, l + r, b + r), 0f, -90f, false)
    lineTo(l, t + r)
    arcTo(Rect(l - r, t - r, l + r, t + r), 90f, -90f, false)
    close()
}

internal class Notched(private val corner: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(notchedPath(size, with(density) { corner.toPx() }))
    override fun equals(other: Any?) = other is Notched && other.corner == corner
    override fun hashCode() = corner.hashCode()
}

internal val PavilionShapes = Shapes(
    extraSmall = RoundedCornerShape(3.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(10.dp),
)
