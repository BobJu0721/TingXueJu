package com.aichat.app.ui.theme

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
 * 「劍閣」：藏劍也藏書的樓閣。深色是夜裡的漆木與銅燈，淺色是攤開的舊絹與石青。
 *
 * 分工固定：鎏金（夜）／石青（日）＝主動作與選中、青鋒＝AI 與資訊、硃紅＝刪除／錯誤／停止。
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

private val Gilt = Color(0xFFD8AC5A)
internal val Azurite = Color(0xFF1D4E63)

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
        surface = p.base,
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

internal val ColorScheme.isNight: Boolean get() = background.luminance() < 0.5f

/** 主動作與選中的填色：夜裡鎏金，白天石青。 */
internal val ColorScheme.gilt: Color get() = if (isNight) Gilt else Azurite

/** [gilt] 上的字與圖示。 */
internal val ColorScheme.onGilt: Color get() = if (isNight) Night.base else Color(0xFFF6F2E2)

/** 銅活：重點線條、角花與小記號。 */
internal val ColorScheme.mark: Color get() = if (isNight) Gilt else Color(0xFF7D4F1C)

/** 使用者台詞的底色：竹簡。 */
internal val ColorScheme.userPanel: Color get() = if (isNight) Color(0xFF2E3222) else Color(0xFFDCDDB2)

/** 竹節與編繩。 */
internal val ColorScheme.bamboo: Color get() = if (isNight) Color(0xFF8C9562) else Color(0xFF7C8344)

/** 可書寫的紙面：比周圍都亮，才不會像停用。 */
internal val ColorScheme.field: Color get() = if (isNight) Night.well else Color(0xFFFBF8EC)

/** 編繩：竹簡、腰牌與劍穗。 */
internal val ColorScheme.cord: Color get() = if (isNight) Color(0xFFB4573F) else Color(0xFF8E3323)

/** 木料：捲軸桿、書架層板、櫃門。 */
internal val ColorScheme.wood: Color get() = if (isNight) Color(0xFF5B3A29) else Color(0xFF7A5034)
internal val ColorScheme.woodShade: Color get() = if (isNight) Color(0xFF37221A) else Color(0xFF573622)
internal val Brass = Color(0xFFCFA661)

/** 書頁與題簽的紙。夜裡壓暗，免得刺眼；紙上的字固定是墨色。 */
internal val ColorScheme.paper: Color get() = if (isNight) Color(0xFFCFBF9A) else Color(0xFFF6F1DF)
internal val ColorScheme.paperLine: Color get() = if (isNight) Color(0xFF9C7A54) else Color(0xFFB98F6B)
internal val PaperInk = Color(0xFF231B12)
internal val PaperInkSoft = Color(0xFF4E3F2B)

/** 印泥。只給「繼續」這一枚章。 */
internal val SealRed = Color(0xFF9E2B20)

/** 把 hashCode 打散；連號的 id 雜湊值也連號，不打散會全部同色。 */
private fun scatter(seed: String): Int {
    var h = seed.hashCode()
    h = (h xor (h ushr 16)) * 0x45d9f3b
    h = (h xor (h ushr 16)) * 0x45d9f3b
    return h xor (h ushr 16)
}

/** 書衣與腰牌的布色：藏青、石綠、赭石、玄青、絳紫、秋香。每一色上面都能放 [OnCloth]。 */
private val Cloths = listOf(Color(0xFF27475E), Color(0xFF35594A), Color(0xFF7B4727), Color(0xFF3A3F49), Color(0xFF5B3448), Color(0xFF5F5426))
internal val OnCloth = Color(0xFFF4ECD8)

internal fun clothColor(seed: String): Color = Cloths[Math.floorMod(scatter(seed), Cloths.size)]

/** 宋體：標題、批註與正文都用它；只有程式碼維持等寬字。 */
internal val Songti: FontFamily = FontFamily.Serif

/** 聊天正文：17sp、約 1.75 倍行高，像直接讀一頁書。 */
internal val ProseStyle = TextStyle(fontFamily = Songti, fontSize = 17.sp, lineHeight = 29.5.sp, letterSpacing = 0.2.sp)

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

/** 委角路徑：四角向內凹一個圓弧，是匾額、牌子與書版框的角。 */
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

/** 委角外形，給裁切點擊波紋與 Material 元件用。 */
internal class Notched(private val corner: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(notchedPath(size, with(density) { corner.toPx() }))
    override fun equals(other: Any?) = other is Notched && other.corner == corner
    override fun hashCode() = corner.hashCode()
}

internal val PavilionShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(3.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
)
