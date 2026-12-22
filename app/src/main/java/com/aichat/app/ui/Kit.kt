package com.aichat.app.ui

import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.LocalIndication
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aichat.app.data.AppLanguage
import com.aichat.app.pick
import com.aichat.app.ui.theme.*

/*
 * 「劍閣」的顯示元件。只放外觀，不讀寫 ViewModel。
 * 形狀取自實物：委角是匾與牌、捲軸桿收住頁首頁尾、竹節是使用者的話、線裝書衣是一段故事。
 */

internal val PageMargin = 16.dp

internal val PanelNotch: Shape = Notched(12.dp)
internal val ButtonNotch: Shape = Notched(8.dp)
internal val SmallNotch: Shape = Notched(5.dp)

// ---------- 畫線 ----------

/**
 * 委角牌面。自己畫路徑、不裁切也不用 `border(shape)`：後者會配置整塊離屏點陣圖，
 * 內容很長時吃記憶體，外層裁切也會影響觸控命中。[inner] 再加一道細內框。
 */
internal fun Modifier.plaque(
    fill: Color,
    line: Color = Color.Transparent,
    corner: Dp = 10.dp,
    width: Dp = 1.dp,
    strip: Color? = null,
    stripAtEnd: Boolean = false,
    stripWidth: Dp = 4.dp,
    inner: Boolean = false,
): Modifier = drawWithCache {
    val stroke = width.toPx()
    val c = corner.toPx()
    val path = notchedPath(size, c, stroke / 2)
    val gap = 4.dp.toPx()
    val inside = if (inner && size.minDimension > gap * 4) notchedPath(size, c, gap) else null
    val hair = Stroke(1.dp.toPx())
    val outer = Stroke(stroke)
    onDrawBehind {
        drawPath(path, fill)
        strip?.let {
            val w = stripWidth.toPx()
            drawRect(it, Offset(if (stripAtEnd) size.width - w else 0f, c), Size(w, (size.height - c * 2).coerceAtLeast(0f)))
        }
        if (line != Color.Transparent) {
            drawPath(path, line, style = outer)
            inside?.let { drawPath(it, line.copy(alpha = line.alpha * 0.55f), style = hair) }
        }
    }
}

/** 書版框：外粗內細的雙線方框。只畫矩形，再長的訊息也便宜。 */
internal fun Modifier.pageFrame(fill: Color, line: Color, width: Dp = 1.5.dp): Modifier = drawBehind {
    val w = width.toPx()
    val hair = 1.dp.toPx()
    val gap = 4.dp.toPx()
    drawRect(fill)
    drawRect(line, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), style = Stroke(w))
    if (size.width > gap * 3 && size.height > gap * 3) {
        drawRect(line.copy(alpha = line.alpha * 0.5f), Offset(gap, gap), Size(size.width - gap * 2, size.height - gap * 2), style = Stroke(hair))
    }
}

/** 竹簡：右緣露出一截竹節，兩道編繩橫過。 */
internal fun Modifier.bambooSlip(fill: Color, node: Color, cord: Color, line: Color, width: Dp = 1.dp): Modifier = drawBehind {
    val w = width.toPx()
    val edge = 11.dp.toPx()
    drawRect(fill)
    drawRect(node, Offset(size.width - edge, 0f), Size(edge, size.height))
    drawRect(line, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), style = Stroke(w))
    val tie = 3.dp.toPx()
    val inset = 12.dp.toPx()
    if (size.height > inset * 2.5f) listOf(inset, size.height - inset - tie).forEach { y ->
        drawRect(cord, Offset(size.width - edge - 3.dp.toPx(), y), Size(edge + 3.dp.toPx(), tie))
    }
}

/** 回紋帶：危險操作的頂緣與透明度預覽的底紋。 */
internal fun Modifier.fret(stripe: Color, base: Color, band: Dp = 7.dp): Modifier = drawBehind {
    drawRect(base)
    clipRect {
        val u = size.height.coerceAtMost(band.toPx() * 2) / 4
        val w = (u * 0.7f).coerceAtLeast(1f)
        val step = u * 6
        var y = u / 2
        while (y < size.height) {
            var x = 0f
            while (x < size.width) {
                val top = y; val low = y + u * 3
                drawLine(stripe, Offset(x, low), Offset(x, top), w)
                drawLine(stripe, Offset(x, top), Offset(x + u * 4, top), w)
                drawLine(stripe, Offset(x + u * 4, top), Offset(x + u * 4, low - u), w)
                drawLine(stripe, Offset(x + u * 4, low - u), Offset(x + u * 2, low - u), w)
                drawLine(stripe, Offset(x, low), Offset(x + step, low), w)
                x += step
            }
            y += u * 5
        }
    }
}

/** 角花：四角雙線折角。 */
internal fun Modifier.cornerFrets(color: Color, length: Dp = 14.dp, width: Dp = 1.5.dp): Modifier = drawBehind {
    val w = width.toPx()
    listOf(0f to length.toPx(), 5.dp.toPx() to length.toPx() * 0.7f).forEach { (d, l) ->
        listOf(d to 1f, size.width - d to -1f).forEach { (x, dx) ->
            listOf(d to 1f, size.height - d to -1f).forEach { (y, dy) ->
                drawLine(color, Offset(x, y), Offset(x + dx * l, y), w)
                drawLine(color, Offset(x, y), Offset(x, y + dy * l), w)
            }
        }
    }
}

/** 遠山與月：主分頁與聊天頁的底景，靜態、低對比，不搶字。 */
internal fun Modifier.farMountains(night: Boolean): Modifier = drawWithCache {
    val w = size.width; val h = size.height
    fun ridge(base: Float, points: List<Pair<Float, Float>>) = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * (base - points.first().second))
        points.zipWithNext { (x0, y0), (x1, y1) ->
            val mid = (x0 + x1) / 2 * w
            cubicTo(mid, h * (base - y0), mid, h * (base - y1), x1 * w, h * (base - y1))
        }
        lineTo(w, h)
        close()
    }
    val far = ridge(0.80f, listOf(0f to 0.03f, 0.16f to 0.13f, 0.30f to 0.05f, 0.46f to 0.20f, 0.58f to 0.09f, 0.78f to 0.15f, 1f to 0.02f))
    val mid = ridge(0.90f, listOf(0f to 0.12f, 0.20f to 0.03f, 0.40f to 0.08f, 0.62f to 0.01f, 0.84f to 0.15f, 1f to 0.10f))
    val near = ridge(1.00f, listOf(0f to 0.02f, 0.24f to 0.09f, 0.50f to 0.03f, 0.74f to 0.07f, 1f to 0.02f))
    val moon = Offset(w * 0.80f, h * 0.20f)
    val tones = if (night) listOf(Color(0xFF1D1E1D), Color(0xFF232625), Color(0xFF2A2E2C)) else listOf(Color(0xFFD5D8C6), Color(0xFFC8D0BF), Color(0xFFBAC7B8))
    val disc = if (night) Color(0xFF33291F) else Color(0xFFEDE9D8)
    onDrawBehind {
        drawCircle(disc, w * 0.11f, moon)
        drawPath(far, tones[0])
        drawPath(mid, tones[1])
        drawPath(near, tones[2])
    }
}

/** 捲軸桿：木桿兩端套銅箍，收住頁首與輸入區。[lead] 保留給標題下的重點段。 */
@Composable
internal fun ScrollRod(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier.fillMaxWidth().height(9.dp).drawBehind {
            val cap = 12.dp.toPx()
            val rod = 5.dp.toPx()
            val y = (size.height - rod) / 2
            drawRect(scheme.wood, Offset(0f, y), Size(size.width, rod))
            drawRect(scheme.woodShade, Offset(0f, y + rod * 0.62f), Size(size.width, rod * 0.38f))
            listOf(0f, size.width - cap).forEach { x ->
                drawRect(Brass, Offset(x, 0f), Size(cap, size.height))
                drawRect(scheme.woodShade, Offset(x + cap * 0.42f, 0f), Size(1.5.dp.toPx(), size.height))
            }
        },
    )
}

/** 魚尾：古書版心的記號，用在節標題與說話者名字前。 */
@Composable
internal fun FishTail(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.mark, size: Dp = 13.dp) {
    Box(
        modifier.size(size * 0.8f, size).drawWithCache {
            val s = this.size
            val path = Path().apply {
                moveTo(0f, 0f); lineTo(s.width, 0f); lineTo(s.width, s.height)
                lineTo(s.width / 2, s.height * 0.55f); lineTo(0f, s.height); close()
            }
            onDrawBehind { drawPath(path, color) }
        },
    )
}

// ---------- 字 ----------

@Composable
internal fun Block(
    text: String,
    size: Int,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onBackground,
    maxLines: Int = Int.MAX_VALUE,
    weight: FontWeight = FontWeight.Bold,
    align: TextAlign? = null,
) = Text(
    text, modifier, color = color, fontFamily = Songti, fontSize = size.sp, lineHeight = (size * 1.42f).sp, fontWeight = weight,
    letterSpacing = 0.6.sp, maxLines = maxLines, overflow = TextOverflow.Ellipsis, textAlign = align,
)

/** 批註小字：時間、數量、模型名。 */
@Composable
internal fun Annot(
    text: String,
    modifier: Modifier = Modifier,
    size: Int = 13,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    weight: FontWeight = FontWeight.Normal,
    maxLines: Int = 1,
) = Text(
    text, modifier, color = color, fontFamily = Songti, fontSize = size.sp, lineHeight = (size * 1.45f).sp, fontWeight = weight,
    letterSpacing = 0.sp, maxLines = maxLines, overflow = TextOverflow.Ellipsis,
)

/**
 * 直排字：由右往左排欄，一欄 [perColumn] 字，最多 [columns] 欄，放不下以「…」收尾。
 * 對輔助技術仍是一整句，不會被唸成單字。
 */
@Composable
internal fun VerticalText(
    text: String,
    size: Int,
    perColumn: Int,
    columns: Int,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onBackground,
    weight: FontWeight = FontWeight.Bold,
) {
    val glyphs = remember(text, perColumn, columns) {
        val all = text.trim().codePoints().toArray().map { String(Character.toChars(it)) }.filter { it != "\n" }
        val limit = perColumn * columns
        (if (all.size > limit) all.take(limit - 1) + "︙" else all).map { VerticalForms[it] ?: it }.chunked(perColumn)
    }
    Row(
        modifier.clearAndSetSemantics { this.text = AnnotatedString(text) },
        horizontalArrangement = Arrangement.spacedBy((size * 0.18f).dp),
        verticalAlignment = Alignment.Top,
    ) {
        glyphs.asReversed().forEach { column ->
            Text(
                column.joinToString("\n"), color = color, fontFamily = Songti, fontSize = size.sp, lineHeight = (size * 1.16f).sp,
                fontWeight = weight, letterSpacing = 0.sp, textAlign = TextAlign.Center,
            )
        }
    }
}

/** 標點直排時改用直式字形。 */
private val VerticalForms = mapOf(
    "，" to "︐", "。" to "︒", "、" to "︑", "：" to "︓", "；" to "︔", "！" to "︕", "？" to "︖",
    "「" to "﹁", "」" to "﹂", "『" to "﹃", "』" to "﹄", "（" to "︵", "）" to "︶", "《" to "︽", "》" to "︾", "…" to "︙", "—" to "︱", "-" to "︱",
)

/** 直排只適合中日文；拉丁字母為主的標題維持橫排。 */
internal fun fitsVertical(text: String): Boolean = text.count { it.code < 0x2E80 && !it.isWhitespace() } <= text.length / 4

/** 說明文字。 */
@Composable
internal fun Note(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(text, modifier, fontFamily = Songti, fontSize = 14.sp, lineHeight = 23.sp, color = color)

private const val Numerals = "一二三四五六七八九"

/** 中文序號，到九十九；再多就用阿拉伯數字。 */
internal fun indexLabel(index: Int): String {
    val n = index + 1
    return when {
        n < 10 -> Numerals[n - 1].toString()
        n < 100 -> (if (n / 10 > 1) Numerals[n / 10 - 1].toString() else "") + "十" + (if (n % 10 > 0) Numerals[n % 10 - 1].toString() else "")
        else -> n.toString()
    }
}

/** 小標籤：狀態、關鍵詞、計數。[filled] 為重點。 */
@Composable
internal fun Tag(text: String, modifier: Modifier = Modifier, filled: Boolean = false, tone: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    val scheme = MaterialTheme.colorScheme
    Text(
        text,
        modifier
            .plaque(if (filled) scheme.gilt else scheme.surfaceVariant, if (filled) Color.Transparent else scheme.outlineVariant, corner = 4.dp)
            .padding(horizontal = 9.dp, vertical = 3.dp),
        color = if (filled) scheme.onGilt else tone,
        fontSize = 12.sp, lineHeight = 17.sp, fontFamily = Songti, fontWeight = FontWeight.Bold,
        maxLines = 1, overflow = TextOverflow.Ellipsis,
    )
}

/** 卷次：序號都來自真實順序。 */
@Composable
internal fun IndexBlock(label: String, modifier: Modifier = Modifier) = Text(
    "卷$label",
    modifier.plaque(MaterialTheme.colorScheme.mark, corner = 4.dp).padding(horizontal = 9.dp, vertical = 2.dp),
    color = if (MaterialTheme.colorScheme.isNight) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.surfaceContainer,
    fontFamily = Songti, fontSize = 13.sp, lineHeight = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1,
)

/** 首字玉佩：圓形雙環，布色由 id 決定。名字在旁邊會再出現一次，所以對輔助技術隱藏。 */
@Composable
internal fun JadeSeal(name: String, seed: String, size: Dp, modifier: Modifier = Modifier) {
    val cloth = clothColor(seed)
    Box(
        modifier.size(size).drawBehind {
            val r = this.size.minDimension / 2
            drawCircle(Brass, r)
            drawCircle(cloth, r - 2.dp.toPx())
            drawCircle(Brass.copy(alpha = 0.7f), r - 6.dp.toPx(), style = Stroke(1.dp.toPx()))
        }.clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(name.trim().take(1).ifEmpty { "？" }, color = OnCloth, fontFamily = Songti, fontSize = (size.value * 0.42f).sp, lineHeight = (size.value * 0.54f).sp, fontWeight = FontWeight.Bold)
    }
}

/** 線裝書衣：布面、左側四眼線訂、右上貼題簽。題簽上的書名直排；拉丁書名橫排。 */
internal fun Modifier.boundCover(cloth: Color, paper: Color): Modifier = drawBehind {
    val spine = 13.dp.toPx()
    drawRect(paper, Offset(3.dp.toPx(), 3.dp.toPx()), Size(size.width, size.height - 3.dp.toPx()))
    drawRect(cloth)
    val thread = OnCloth.copy(alpha = 0.75f)
    val hair = 1.dp.toPx()
    drawLine(thread, Offset(spine, 0f), Offset(spine, size.height), hair)
    for (i in 1..4) {
        val y = size.height * (i * 2 - 1) / 8f
        drawLine(thread, Offset(0f, y), Offset(spine, y), hair)
    }
    drawRect(Color.Black.copy(alpha = 0.22f), style = Stroke(hair))
}

@Composable
internal fun BookTitleSlip(title: String, size: Int, perColumn: Int, columns: Int, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Box(modifier.background(scheme.paper).border(1.dp, scheme.paperLine).padding(horizontal = 5.dp, vertical = 7.dp), contentAlignment = Alignment.TopCenter) {
        if (fitsVertical(title)) VerticalText(title, size, perColumn, columns, color = PaperInk)
        else Block(title, size - 3, Modifier.widthIn(max = 78.dp), color = PaperInk, maxLines = 6)
    }
}

// ---------- 頁面骨架 ----------

/** 子頁面頂欄：返回、宋體標題、右側動作，下緣是捲軸桿。 */
@Composable
internal fun PageTopBar(
    title: String,
    language: AppLanguage,
    onBack: () -> Unit,
    subtitle: String? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 62.dp).padding(start = 8.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Back(language, onBack)
            Column(Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 8.dp)) {
                Block(title, 21, Modifier.semantics { heading() }, maxLines = 1)
                if (!subtitle.isNullOrBlank()) Annot(subtitle, size = 12)
            }
            if (actions != null) Row(content = actions)
        }
        ScrollRod()
    }
}

@Composable
internal fun BarAction(icon: ImageVector, description: String, onClick: () -> Unit) {
    IconButton(onClick, Modifier.size(48.dp)) {
        Icon(icon, description, Modifier.size(23.dp), tint = MaterialTheme.colorScheme.onBackground)
    }
}

/** 固定在頁尾的動作區。鍵盤彈出時跟著上移。 */
@Composable
internal fun BottomActionBar(rod: Boolean = true, content: @Composable RowScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().then(if (rod) Modifier.background(MaterialTheme.colorScheme.background) else Modifier).navigationBarsPadding().imePadding(),
    ) {
        if (rod) ScrollRod()
        Row(
            Modifier.fillMaxWidth().padding(horizontal = PageMargin, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/** 委角牌面容器。左側可帶一條識別色帶。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Plaque(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    strip: Color? = null,
    fill: Color = MaterialTheme.colorScheme.surfaceContainer,
    line: Color = MaterialTheme.colorScheme.outlineVariant,
    corner: Dp = 10.dp,
    inner: Boolean = false,
    padding: PaddingValues = PaddingValues(start = 16.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    Column(
        modifier
            .fillMaxWidth()
            .sink(source, 0.015f)
            .clip(Notched(corner))
            .plaque(fill, line, corner = corner, strip = strip, inner = inner)
            .then(if (onClick != null) Modifier.combinedClickable(source, LocalIndication.current, onClick = onClick, onLongClick = onLongClick) else Modifier)
            .padding(padding),
        content = content,
    )
}

/** 帶卷次標頭的一區。表單頁用它把欄位分卷。 */
@Composable
internal fun FormSection(index: Int, title: String, modifier: Modifier = Modifier, badge: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth()) {
        SectionTitle(title, badge, index = index)
        Column(
            Modifier.fillMaxWidth().pageFrame(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.colorScheme.outline).padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp), content = content,
        )
    }
}

// ---------- 按鈕 ----------

/** 主要動作：夜裡鎏金、白天石青。每個畫面最多一個。 */
@Composable
internal fun PrimaryAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    danger: Boolean = false,
    icon: ImageVector? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    Button(
        onClick, modifier.sink(source).heightIn(min = 54.dp), interactionSource = source, enabled = enabled, shape = ButtonNotch,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
        border = null,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (danger) scheme.error else scheme.gilt,
            contentColor = if (danger) scheme.onError else scheme.onGilt,
            disabledContainerColor = scheme.surfaceVariant,
            disabledContentColor = scheme.onSurfaceVariant,
        ),
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontFamily = Songti, fontSize = 17.sp, lineHeight = 24.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

/** 次要動作：只有外框。 */
@Composable
internal fun SecondaryAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    danger: Boolean = false,
    minHeight: Dp = 54.dp,
) {
    val scheme = MaterialTheme.colorScheme
    val color = if (danger) scheme.error else scheme.onBackground
    val source = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick, modifier.sink(source).heightIn(min = minHeight), interactionSource = source, enabled = enabled, shape = ButtonNotch,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        border = BorderStroke(1.5.dp, if (!enabled) scheme.outlineVariant else if (danger) scheme.error else scheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color, disabledContentColor = scheme.onSurfaceVariant.copy(alpha = 0.6f)),
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(19.dp))
            Spacer(Modifier.width(7.dp))
        }
        Text(text, fontFamily = Songti, fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

/** 文字動作：青鋒色字，仍保留 48dp 觸控高度。 */
@Composable
internal fun TextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    TextButton(
        onClick, modifier.heightIn(min = 48.dp), enabled = enabled, shape = SmallNotch,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = color),
    ) { Text(text, fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold) }
}

/** 對話框裡的「取消／關閉」。 */
@Composable
internal fun QuietAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) =
    TextAction(text, onClick, modifier, color = MaterialTheme.colorScheme.onSurfaceVariant)

/** 小圖示鍵：委角方牌。 */
@Composable
internal fun IconKey(icon: ImageVector, description: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    Box(
        modifier
            .size(48.dp)
            .sink(source, 0.08f)
            .clip(ButtonNotch)
            .plaque(scheme.surfaceVariant, if (enabled) scheme.outline else scheme.outlineVariant, corner = 8.dp)
            .clickable(source, LocalIndication.current, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, description, Modifier.size(22.dp), tint = if (enabled) scheme.onBackground else scheme.onSurfaceVariant.copy(alpha = 0.5f)) }
}

/** 加減鍵。 */
@Composable
internal fun Stepper(value: String, language: AppLanguage, onMinus: () -> Unit, onPlus: () -> Unit, minusEnabled: Boolean = true, plusEnabled: Boolean = true) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconKey(Icons.Default.Remove, language.pick("減少", "减少"), onMinus, enabled = minusEnabled)
        SwapMark(value, Modifier.widthIn(min = 68.dp)) {
            Text(
                it, textAlign = TextAlign.Center, fontFamily = Songti, fontSize = 24.sp, lineHeight = 32.sp,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground,
            )
        }
        IconKey(Icons.Default.Add, language.pick("增加", "增加"), onPlus, enabled = plusEnabled)
    }
}

// ---------- 輸入與選擇 ----------

/** 欄位標籤：小字、可帶必填記號與右側文字動作。 */
@Composable
internal fun LabeledField(
    label: String,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    hint: String? = null,
    action: String? = null,
    onAction: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.heightIn(min = if (action != null) 48.dp else 30.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontFamily = Songti, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            if (required) Text(" *", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.weight(1f))
            if (action != null && onAction != null) TextAction(action, onAction)
        }
        content()
        hint?.let {
            Text(it, Modifier.padding(top = 8.dp), fontFamily = Songti, fontSize = 13.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** 輸入欄：平放的紙面，下緣墨線；聚焦時墨線轉青鋒色並加粗。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun InkField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
    placeholder: String? = null,
    supportingText: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    textStyle: TextStyle = TextStyle(fontFamily = Songti, fontSize = 16.sp, lineHeight = 25.sp),
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val scheme = MaterialTheme.colorScheme
    val clear = Color.Transparent
    val colors = TextFieldDefaults.colors(
        focusedContainerColor = clear, unfocusedContainerColor = clear, disabledContainerColor = clear, errorContainerColor = clear,
        focusedLabelColor = scheme.primary, unfocusedLabelColor = scheme.onSurfaceVariant,
        focusedPlaceholderColor = scheme.onSurfaceVariant, unfocusedPlaceholderColor = scheme.onSurfaceVariant,
    )
    val edge by animateColorAsState(
        when {
            isError -> scheme.error
            focused -> scheme.primary
            enabled -> scheme.outline
            else -> scheme.outlineVariant
        },
        tween(180), label = "edge",
    )
    // 聚焦時一筆墨線由左畫到右。
    val stroke = animateFloatAsState(if (focused || isError) 1f else 0f, tween(260), label = "stroke")
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.semantics(mergeDescendants = true) {}.defaultMinSize(minHeight = 50.dp),
        enabled = enabled,
        textStyle = textStyle.copy(color = if (enabled) scheme.onBackground else scheme.onSurfaceVariant),
        cursorBrush = SolidColor(if (isError) scheme.error else scheme.primary),
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        interactionSource = interaction,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        decorationBox = { inner ->
            TextFieldDefaults.DecorationBox(
                value = value,
                innerTextField = inner,
                enabled = enabled,
                singleLine = singleLine,
                visualTransformation = visualTransformation,
                interactionSource = interaction,
                isError = isError,
                label = label?.let { { Text(it) } },
                placeholder = placeholder?.let { { Text(it, style = textStyle.copy(fontFamily = Songti, fontSize = 15.sp, lineHeight = 23.sp)) } },
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                supportingText = supportingText,
                colors = colors,
                contentPadding = PaddingValues(
                    start = if (leadingIcon != null) 4.dp else 14.dp, end = 14.dp,
                    top = if (label != null) 8.dp else 12.dp, bottom = if (label != null) 10.dp else 12.dp,
                ),
                container = {
                    Box(
                        Modifier.drawBehind {
                            val w = 2.5.dp.toPx()
                            drawRect(scheme.field)
                            drawRect(edge.copy(alpha = edge.alpha * 0.55f), style = Stroke(1.dp.toPx()))
                            drawRect(edge, Offset(0f, size.height - 1.dp.toPx()), Size(size.width, 1.dp.toPx()))
                            drawRect(edge, Offset(0f, size.height - w), Size(size.width * stroke.value, w))
                        },
                    )
                },
            )
        },
    )
}

/** 少量互斥選項：並排的竹簡，選中的那片填色。 */
@Composable
internal fun <T> SegmentSwitch(
    options: List<Pair<T, String>>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: (T) -> Boolean = { true },
) {
    val scheme = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        options.forEach { (value, title) ->
            val on = value == selected
            val usable = enabled(value)
            val brush = animateFloatAsState(if (on) 1f else 0f, tween(if (on) 220 else 140), label = "slip")
            val ink by animateColorAsState(
                when {
                    on -> scheme.onGilt
                    !usable -> scheme.onSurfaceVariant.copy(alpha = 0.5f)
                    else -> scheme.onBackground
                },
                tween(160), label = "ink",
            )
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = 52.dp)
                    .drawBehind {
                        drawRect(scheme.surfaceVariant)
                        drawRect(scheme.gilt, size = Size(size.width * brush.value, size.height))
                        // 上下兩道編繩把竹簡串在一起，畫過縫隙。
                        val cord = lerp(scheme.outline, scheme.onGilt.copy(alpha = 0.5f), brush.value)
                        listOf(5.dp.toPx(), size.height - 7.dp.toPx()).forEach { y ->
                            drawRect(cord, Offset(0f, y), Size(size.width, 2.dp.toPx()))
                        }
                    }
                    .selectable(on, enabled = usable, role = Role.RadioButton) { onSelect(value) }
                    .padding(horizontal = 4.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    title, fontFamily = Songti, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal, textAlign = TextAlign.Center,
                    color = ink,
                )
            }
        }
    }
}

/** 門閂開關：銅環沿木槽滑動。整行可點時 [onChange] 傳 null，由外層負責切換。 */
@Composable
internal fun BoltSwitch(checked: Boolean, onChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val scheme = MaterialTheme.colorScheme
    val position by animateFloatAsState(if (checked) 1f else 0f, tween(160), label = "switch")
    Box(
        modifier
            .then(if (onChange != null) Modifier.toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange) else Modifier)
            .size(64.dp, 48.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .drawBehind {
                val h = 16.dp.toPx()
                val r = 14.dp.toPx()
                val y = size.height / 2
                val corner = androidx.compose.ui.geometry.CornerRadius(h / 2)
                drawRoundRect(if (checked) scheme.gilt else scheme.surfaceVariant, Offset(2.dp.toPx(), y - h / 2), Size(size.width - 4.dp.toPx(), h), corner)
                if (!checked) drawRoundRect(scheme.outline, Offset(2.dp.toPx(), y - h / 2), Size(size.width - 4.dp.toPx(), h), corner, style = Stroke(1.dp.toPx()))
                val x = r + 1.dp.toPx() + (size.width - r * 2 - 2.dp.toPx()) * position
                drawCircle(scheme.background, r + 1.5.dp.toPx(), Offset(x, y))
                drawCircle(if (checked) Brass else scheme.outline, r, Offset(x, y))
                drawCircle(if (checked) scheme.woodShade else scheme.surfaceContainer, r * 0.48f, Offset(x, y))
            },
    )
}

/** 開關行：整行可點。 */
@Composable
internal fun ToggleLine(title: String, detail: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange).heightIn(min = 60.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 14.dp)) {
            Text(title, fontFamily = Songti, fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            if (!detail.isNullOrBlank()) Text(detail, fontFamily = Songti, fontSize = 13.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        BoltSwitch(checked, null)
    }
}

/** 單選：選中時外框加重，左側亮起色帶。 */
@Composable
internal fun RadioCard(
    selected: Boolean,
    title: String,
    subtitle: String?,
    subtitleMaxLines: Int = 1,
    enabled: Boolean = true,
    onClick: () -> Unit,
) = ChoiceRow(selected, title, subtitle, subtitleMaxLines, Modifier.selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick), Modifier.alpha(if (enabled) 1f else 0.5f)) {
    val scheme = MaterialTheme.colorScheme
    val dot = animateFloatAsState(if (selected) 1f else 0f, tween(180), label = "dot")
    Box(
        Modifier.size(20.dp).drawBehind {
            val r = size.minDimension / 2
            drawCircle(lerp(scheme.outline, scheme.mark, dot.value), r - 1.dp.toPx(), style = Stroke(2.dp.toPx()))
            if (dot.value > 0f) drawCircle(scheme.mark, r * 0.5f * dot.value)
        },
    )
}

/** 複選：選中時打勾。 */
@Composable
internal fun CheckCard(checked: Boolean, title: String, subtitle: String?, onClick: () -> Unit) =
    ChoiceRow(checked, title, subtitle, 1, Modifier.toggleable(checked, role = Role.Checkbox, onValueChange = { onClick() }), Modifier) {
        val scheme = MaterialTheme.colorScheme
        val fill by animateColorAsState(if (checked) scheme.gilt else scheme.gilt.copy(alpha = 0f), tween(140), label = "check")
        Box(
            Modifier.size(20.dp).plaque(fill, if (checked) scheme.mark else scheme.outline, corner = 0.dp, width = 2.dp),
            contentAlignment = Alignment.Center,
        ) { if (checked) Icon(Icons.Default.Check, null, Modifier.size(16.dp), tint = scheme.onGilt) }
    }

@Composable
private fun ChoiceRow(on: Boolean, title: String, subtitle: String?, subtitleMaxLines: Int, action: Modifier, look: Modifier, marker: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val strip by animateDpAsState(if (on) 4.dp else 0.dp, tween(180), label = "strip")
    val edge by animateColorAsState(if (on) scheme.mark else scheme.outlineVariant, tween(180), label = "edge")
    Row(
        look
            .padding(vertical = 4.dp)
            .fillMaxWidth()
            .clip(Notched(8.dp))
            .plaque(scheme.surfaceContainer, edge, corner = 8.dp, width = if (on) 1.5.dp else 1.dp, strip = scheme.gilt.takeIf { strip > 0.dp }, stripWidth = strip)
            .then(action)
            .heightIn(min = 56.dp)
            .padding(start = 16.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = if (subtitleMaxLines > 2) Alignment.Top else Alignment.CenterVertically,
    ) {
        marker()
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontFamily = Songti, fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold, color = scheme.onBackground, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) Text(subtitle, fontFamily = Songti, fontSize = 14.sp, lineHeight = 22.sp, color = scheme.onSurfaceVariant, maxLines = subtitleMaxLines, overflow = TextOverflow.Ellipsis)
        }
    }
}

// ---------- 浮層 ----------

/** 彈出選單：一張冊頁。一定有外框，否則深色時會和背景糊在一起。 */
@Composable
internal fun LeafMenu(expanded: Boolean, onDismissRequest: () -> Unit, content: @Composable ColumnScope.() -> Unit) = DropdownMenu(
    expanded, onDismissRequest,
    shape = RoundedCornerShape(3.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 0.dp,
    shadowElevation = 0.dp,
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
    content = content,
)

@Composable
internal fun MenuRow(text: String, icon: ImageVector? = null, enabled: Boolean = true, danger: Boolean = false, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val color = if (danger) scheme.error else scheme.onSurface
    DropdownMenuItem(
        text = { Text(text, fontFamily = Songti, fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold) },
        onClick = onClick,
        enabled = enabled,
        leadingIcon = icon?.let { { Icon(it, null, Modifier.size(20.dp)) } },
        colors = MenuDefaults.itemColors(textColor = color, leadingIconColor = if (danger) color else scheme.mark),
        contentPadding = PaddingValues(start = 14.dp, end = 22.dp, top = 4.dp, bottom = 4.dp),
    )
}

/** 全 App 統一的對話框：上下各一根捲軸桿的展開短卷。[danger] 時頂端是硃紅回紋。 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AppDialog(
    onDismissRequest: () -> Unit,
    title: String,
    text: @Composable () -> Unit,
    confirmButton: (@Composable () -> Unit)? = null,
    dismissButton: (@Composable () -> Unit)? = null,
    danger: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    Dialog(onDismissRequest, DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier
                .padding(horizontal = 18.dp, vertical = 20.dp)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .background(scheme.surfaceContainer)
                .border(1.dp, if (danger) scheme.error else scheme.outline),
        ) {
            ScrollRod()
            if (danger) Box(Modifier.padding(horizontal = 12.dp).fillMaxWidth().height(12.dp).fret(scheme.error, scheme.surfaceContainer))
            Block(title, 21, Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 12.dp).semantics { heading() }, color = scheme.onSurface)
            Box(Modifier.weight(1f, fill = false).fillMaxWidth().padding(horizontal = 20.dp)) {
                ProvideTextStyle(TextStyle(color = scheme.onSurface, fontFamily = Songti, fontSize = 16.sp, lineHeight = 26.sp)) { text() }
            }
            if (confirmButton != null || dismissButton != null) {
                // 字體放大時按鈕放不下就換行，不擠壓文字。
                FlowRow(
                    Modifier.fillMaxWidth().padding(start = 12.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                ) {
                    dismissButton?.invoke()
                    confirmButton?.invoke()
                }
            } else Spacer(Modifier.height(18.dp))
            ScrollRod()
        }
    }
}
