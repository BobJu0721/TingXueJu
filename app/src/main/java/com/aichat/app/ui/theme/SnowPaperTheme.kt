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
 * 「雪箋」：冷雪白的紙、墨色的字，只有梅紅一種點綴。
 *
 * 層次靠字級、留白與細線，不靠卡片或陰影；紙面（background）與紙片（surface）幾乎同色。
 */
private class PaperInk(
    val sheet: Color,
    val leaf: Color,
    val wash: Color,
    val ink: Color,
    val inkSoft: Color,
    val line: Color,
    val lineStrong: Color,
    val plum: Color,
    val onPlum: Color,
    val plumWash: Color,
    val slate: Color,
    val danger: Color,
)

private val Day = PaperInk(
    sheet = Color(0xFFF3F5F6),
    leaf = Color(0xFFFBFCFC),
    wash = Color(0xFFE6EAED),
    ink = Color(0xFF1C2430),
    inkSoft = Color(0xFF566170),
    line = Color(0xFFD3D9DF),
    lineStrong = Color(0xFF7B8794),
    plum = Color(0xFF9B2C3F),
    onPlum = Color(0xFFFFFFFF),
    plumWash = Color(0xFFF0E1E4),
    slate = Color(0xFF35596E),
    danger = Color(0xFFB3261E),
)

private val Night = PaperInk(
    sheet = Color(0xFF12171E),
    leaf = Color(0xFF1A212A),
    wash = Color(0xFF212A34),
    ink = Color(0xFFDCE2E8),
    inkSoft = Color(0xFF9DA8B4),
    line = Color(0xFF2E3843),
    lineStrong = Color(0xFF6B7785),
    plum = Color(0xFFE58796),
    onPlum = Color(0xFF2B0B12),
    plumWash = Color(0xFF38212A),
    slate = Color(0xFF93BDD1),
    danger = Color(0xFFFFA396),
)

internal fun snowPaperColorScheme(dark: Boolean): ColorScheme {
    val p = if (dark) Night else Day
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = p.plum,
        onPrimary = p.onPlum,
        primaryContainer = p.plumWash,
        onPrimaryContainer = p.ink,
        inversePrimary = p.plum,
        secondary = p.ink,
        onSecondary = p.sheet,
        secondaryContainer = p.wash,
        onSecondaryContainer = p.ink,
        tertiary = p.slate,
        onTertiary = p.sheet,
        tertiaryContainer = p.wash,
        onTertiaryContainer = p.ink,
        background = p.sheet,
        onBackground = p.ink,
        surface = p.sheet,
        onSurface = p.ink,
        surfaceVariant = p.wash,
        onSurfaceVariant = p.inkSoft,
        surfaceTint = Color.Transparent,
        inverseSurface = p.ink,
        inverseOnSurface = p.sheet,
        error = p.danger,
        onError = if (dark) Color(0xFF3A0A06) else Color.White,
        errorContainer = p.wash,
        onErrorContainer = p.danger,
        outline = p.lineStrong,
        outlineVariant = p.line,
        scrim = Color.Black,
        surfaceBright = p.leaf,
        surfaceDim = p.wash,
        surfaceContainerLowest = p.sheet,
        surfaceContainerLow = p.leaf,
        surfaceContainer = p.leaf,
        surfaceContainerHigh = p.leaf,
        surfaceContainerHighest = p.wash,
    )
}

/**
 * 整塊填滿的梅紅（按鈕、書籤、印章）。
 * 夜裡的 primary 為了當文字夠亮，鋪成大片會變成刺眼的粉紅，所以填色改用沉一點的梅紅。
 */
internal val ColorScheme.sealFill: Color
    get() = if (primary == Night.plum) Color(0xFFA33B4F) else primary

internal val ColorScheme.onSealFill: Color
    get() = if (primary == Night.plum) Color(0xFFFFF4F5) else onPrimary

/** 內文與標題用襯線（系統的思源宋體），操作標籤用無襯線。 */
internal val BookSerif: FontFamily = FontFamily.Serif

/** 聊天正文：17sp、約 1.8 倍行高。 */
internal val ProseStyle = TextStyle(fontFamily = BookSerif, fontSize = 17.sp, lineHeight = 30.sp, letterSpacing = 0.2.sp)

internal val SnowPaperTypography = Typography().let { t ->
    fun TextStyle.serif(size: Int, line: Int) =
        copy(fontFamily = BookSerif, fontSize = size.sp, lineHeight = line.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
    t.copy(
        displaySmall = t.displaySmall.serif(34, 46),
        headlineLarge = t.headlineLarge.serif(30, 42),
        headlineMedium = t.headlineMedium.serif(26, 38),
        headlineSmall = t.headlineSmall.serif(21, 31),
        titleLarge = t.titleLarge.serif(20, 30),
        titleMedium = t.titleMedium.serif(17, 26),
        titleSmall = t.titleSmall.serif(15, 23),
        bodyLarge = t.bodyLarge.copy(fontSize = 16.sp, lineHeight = 26.sp, letterSpacing = 0.sp),
        bodyMedium = t.bodyMedium.copy(fontSize = 14.sp, lineHeight = 23.sp, letterSpacing = 0.sp),
        bodySmall = t.bodySmall.copy(fontSize = 13.sp, lineHeight = 20.sp, letterSpacing = 0.sp),
        labelLarge = t.labelLarge.copy(fontSize = 15.sp, lineHeight = 22.sp, letterSpacing = 0.sp),
        labelMedium = t.labelMedium.copy(fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.sp),
        labelSmall = t.labelSmall.copy(fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.sp),
    )
}

internal val SnowPaperShapes = RoundedCornerShape(2.dp).let { Shapes(it, it, it, it, it) }
