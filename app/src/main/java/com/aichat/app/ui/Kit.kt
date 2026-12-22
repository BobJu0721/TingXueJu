package com.aichat.app.ui

import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CutCornerShape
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
 * 「霓虹」的顯示元件。只放外觀，不讀寫 ViewModel。
 * 形狀一律切角；面板切右上、按鈕切右上與左下、輸入框切右下，看形狀就知道能做什麼。
 */

internal val PageMargin = 16.dp

internal val PanelCut: Shape = CutCornerShape(topEnd = 16.dp)
internal val ButtonCut: Shape = CutCornerShape(topEnd = 11.dp, bottomStart = 11.dp)
internal val SmallCut: Shape = CutCornerShape(topEnd = 6.dp)

// ---------- 畫線 ----------

/**
 * 切角面板。自己畫路徑、不裁切也不用 `border(shape)`：後者遇到切角會配置整塊離屏點陣圖，
 * 超長訊息會吃掉大量記憶體，外層裁切也會影響觸控命中。
 */
internal fun Modifier.cutPanel(
    fill: Color,
    line: Color = Color.Transparent,
    topEnd: Dp = 16.dp,
    bottomStart: Dp = 0.dp,
    bottomEnd: Dp = 0.dp,
    width: Dp = 1.dp,
    strip: Color? = null,
    stripAtEnd: Boolean = false,
    stripWidth: Dp = 4.dp,
    glow: Color? = null,
): Modifier = drawWithCache {
    val half = width.toPx() / 2
    val limit = minOf(size.width, size.height)
    val te = topEnd.toPx().coerceAtMost(limit)
    val bs = bottomStart.toPx().coerceAtMost(limit)
    val be = bottomEnd.toPx().coerceAtMost(limit)
    val path = Path().apply {
        moveTo(half, half)
        lineTo(size.width - te, half)
        lineTo(size.width - half, te.coerceAtLeast(half))
        lineTo(size.width - half, size.height - be.coerceAtLeast(half))
        lineTo(size.width - be.coerceAtLeast(half), size.height - half)
        lineTo(bs.coerceAtLeast(half), size.height - half)
        lineTo(half, size.height - bs.coerceAtLeast(half))
        close()
    }
    onDrawBehind {
        glow?.let {
            drawPath(path, it.copy(alpha = 0.10f), style = Stroke(12.dp.toPx()))
            drawPath(path, it.copy(alpha = 0.18f), style = Stroke(6.dp.toPx()))
        }
        drawPath(path, fill)
        strip?.let {
            val w = stripWidth.toPx()
            if (stripAtEnd) drawRect(it, Offset(size.width - w, te), Size(w, size.height - te - be))
            else drawRect(it, Offset.Zero, Size(w, size.height - bs))
        }
        if (line != Color.Transparent) drawPath(path, line, style = Stroke(width.toPx()))
    }
}

/** 斜紋警示帶。 */
internal fun Modifier.hazard(stripe: Color, base: Color, band: Dp = 7.dp): Modifier = drawBehind {
    drawRect(base)
    clipRect {
        val w = band.toPx()
        var x = -size.height - w
        while (x < size.width + w) {
            drawLine(stripe, Offset(x - w, size.height + w), Offset(x + size.height + w, -w), w)
            x += w * 2.8f
        }
    }
}

/** 四角定位記號。 */
internal fun Modifier.cornerMarks(color: Color, length: Dp = 12.dp, width: Dp = 2.dp): Modifier = drawBehind {
    val l = length.toPx(); val w = width.toPx()
    listOf(0f to 1f, size.width to -1f).forEach { (x, dx) ->
        listOf(0f to 1f, size.height to -1f).forEach { (y, dy) ->
            drawLine(color, Offset(x, y + dy * w / 2), Offset(x + dx * l, y + dy * w / 2), w)
            drawLine(color, Offset(x + dx * w / 2, y), Offset(x + dx * w / 2, y + dy * l), w)
        }
    }
}

/** 刻度尺：一條細線、每 8dp 一刻，左端一段重點色。 */
@Composable
internal fun TickRule(modifier: Modifier = Modifier, lead: Dp = 44.dp, inset: Dp = 0.dp) {
    val line = MaterialTheme.colorScheme.outline
    val mark = MaterialTheme.colorScheme.mark
    Box(
        modifier.fillMaxWidth().height(8.dp).drawBehind {
            val hair = 1.dp.toPx()
            drawLine(line, Offset(0f, hair / 2), Offset(size.width, hair / 2), hair)
            val step = 8.dp.toPx()
            var i = 0
            while (i * step < size.width) {
                val x = i * step + hair / 2
                drawLine(line, Offset(x, 0f), Offset(x, (if (i % 5 == 0) 7.dp else 3.dp).toPx()), hair)
                i++
            }
            if (lead > 0.dp) drawRect(mark, Offset(inset.toPx(), 0f), Size(lead.toPx(), 3.dp.toPx()))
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
    weight: FontWeight = FontWeight.Black,
    align: TextAlign? = null,
) = Text(
    text, modifier, color = color, fontSize = size.sp, lineHeight = (size * 1.34f).sp, fontWeight = weight,
    letterSpacing = (-0.3).sp, maxLines = maxLines, overflow = TextOverflow.Ellipsis, textAlign = align,
)

@Composable
internal fun MonoText(
    text: String,
    modifier: Modifier = Modifier,
    size: Int = 13,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    weight: FontWeight = FontWeight.Medium,
    maxLines: Int = 1,
) = Text(
    text, modifier, color = color, fontSize = size.sp, lineHeight = (size * 1.45f).sp, fontFamily = Mono, fontWeight = weight,
    letterSpacing = 0.sp, maxLines = maxLines, overflow = TextOverflow.Ellipsis,
)

/** 說明文字。 */
@Composable
internal fun Note(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(text, modifier, fontSize = 14.sp, lineHeight = 22.sp, color = color)

internal fun indexLabel(index: Int): String = (index + 1).toString().padStart(2, '0')

/** 小標籤：狀態、關鍵詞、計數。[filled] 為重點。 */
@Composable
internal fun Tag(text: String, modifier: Modifier = Modifier, filled: Boolean = false, tone: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    val scheme = MaterialTheme.colorScheme
    Text(
        text,
        modifier
            .cutPanel(
                fill = if (filled) scheme.acid else scheme.surfaceVariant,
                line = if (filled) (if (scheme.isNight) Color.Transparent else scheme.onBackground) else Color.Transparent,
                topEnd = 6.dp,
            )
            .padding(start = 8.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
        color = if (filled) scheme.onAcid else tone,
        fontSize = 12.sp, lineHeight = 17.sp, fontFamily = Mono, fontWeight = FontWeight.Bold,
        maxLines = 1, overflow = TextOverflow.Ellipsis,
    )
}

/** 編號方塊：反白的等寬數字。編號都來自真實順序。 */
@Composable
internal fun IndexBlock(label: String, modifier: Modifier = Modifier) = Text(
    label,
    modifier.background(MaterialTheme.colorScheme.onBackground).padding(horizontal = 6.dp, vertical = 1.dp),
    color = MaterialTheme.colorScheme.background, fontFamily = Mono, fontSize = 13.sp, lineHeight = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1,
)

/** 首字方塊：由 id 決定識別色。名字在旁邊會再出現一次，所以對輔助技術隱藏。 */
@Composable
internal fun GlyphBlock(name: String, seed: String, size: Dp, modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.onAcid
    Box(
        modifier.size(size).cutPanel(seedColor(seed), topEnd = 0.dp, bottomEnd = size / 5).clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(name.trim().take(1).ifEmpty { "?" }, color = ink, fontSize = (size.value * 0.5f).sp, lineHeight = (size.value * 0.62f).sp, fontWeight = FontWeight.Black)
    }
}

// ---------- 頁面骨架 ----------

/** 子頁面頂欄：切角返回鍵、粗黑標題、右側動作，下緣是刻度尺。 */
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
                Block(title, 20, Modifier.semantics { heading() }, maxLines = 1)
                if (!subtitle.isNullOrBlank()) MonoText(subtitle, size = 12)
            }
            if (actions != null) Row(content = actions)
        }
        TickRule(inset = PageMargin)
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
internal fun BottomActionBar(content: @Composable RowScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).navigationBarsPadding().imePadding()) {
        Hairline()
        Row(
            Modifier.fillMaxWidth().padding(horizontal = PageMargin, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/** 切角面板。左側可帶一條識別色帶。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun CutPanel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    strip: Color? = null,
    fill: Color = MaterialTheme.colorScheme.surfaceContainer,
    line: Color = MaterialTheme.colorScheme.outlineVariant,
    cut: Dp = 16.dp,
    padding: PaddingValues = PaddingValues(start = 16.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val edge by animateColorAsState(if (pressed) MaterialTheme.colorScheme.primary else line, tween(if (pressed) 40 else 180), label = "edge")
    Column(
        modifier
            .fillMaxWidth()
            .clip(CutCornerShape(topEnd = cut))
            .cutPanel(fill, edge, topEnd = cut, strip = strip)
            .then(if (onClick != null) Modifier.combinedClickable(source, LocalIndication.current, onClick = onClick, onLongClick = onLongClick) else Modifier)
            .padding(padding),
        content = content,
    )
}

/** 帶編號標頭的一區。表單頁用它把欄位分組，像在填檔案表。 */
@Composable
internal fun FormSection(index: Int, title: String, modifier: Modifier = Modifier, badge: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth()) {
        SectionTitle(title, badge, index = index)
        CutPanel(padding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp), content = content)
        }
    }
}

// ---------- 按鈕 ----------

/** 主要動作：酸黃黑字。每個畫面最多一個。 */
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
        onClick, modifier.keyTravel(source).heightIn(min = 54.dp), interactionSource = source, enabled = enabled, shape = ButtonCut,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
        border = if (enabled && !scheme.isNight && !danger) BorderStroke(1.5.dp, scheme.onBackground) else null,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (danger) scheme.error else scheme.acid,
            contentColor = if (danger) scheme.onError else scheme.onAcid,
            disabledContainerColor = scheme.surfaceVariant,
            disabledContentColor = scheme.onSurfaceVariant,
        ),
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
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
        onClick, modifier.keyTravel(source).heightIn(min = minHeight), interactionSource = source, enabled = enabled, shape = ButtonCut,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        border = BorderStroke(1.5.dp, if (!enabled) scheme.outlineVariant else if (danger) scheme.error else scheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color, disabledContentColor = scheme.onSurfaceVariant.copy(alpha = 0.6f)),
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(19.dp))
            Spacer(Modifier.width(7.dp))
        }
        Text(text, fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

/** 文字動作：青色字，仍保留 48dp 觸控高度。 */
@Composable
internal fun TextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    TextButton(
        onClick, modifier.heightIn(min = 48.dp), enabled = enabled, shape = SmallCut,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = color),
    ) { Text(text, fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold) }
}

/** 對話框裡的「取消／關閉」。 */
@Composable
internal fun QuietAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) =
    TextAction(text, onClick, modifier, color = MaterialTheme.colorScheme.onSurfaceVariant)

/** 小圖示鍵：切角方塊。 */
@Composable
internal fun IconKey(icon: ImageVector, description: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    Box(
        modifier
            .size(48.dp)
            .keyTravel(source)
            .clip(ButtonCut)
            .cutPanel(scheme.surfaceVariant, if (enabled) scheme.outline else scheme.outlineVariant, topEnd = 11.dp, bottomStart = 11.dp)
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
                it, textAlign = TextAlign.Center, fontFamily = Mono, fontSize = 24.sp, lineHeight = 32.sp,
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
            Text(label, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            if (required) Text(" *", fontSize = 14.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.weight(1f))
            if (action != null && onAction != null) TextAction(action, onAction)
        }
        content()
        hint?.let {
            Text(it, Modifier.padding(top = 8.dp), fontSize = 13.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** 輸入槽：切右下角；聚焦時外框轉青並透出一圈靜態光。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NeonField(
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
    textStyle: TextStyle = TextStyle(fontSize = 16.sp, lineHeight = 25.sp),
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
        tween(110), label = "edge",
    )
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
                placeholder = placeholder?.let { { Text(it, style = textStyle.copy(fontSize = 15.sp, lineHeight = 23.sp)) } },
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
                        Modifier.cutPanel(
                            fill = scheme.surfaceVariant, line = edge, topEnd = 0.dp, bottomEnd = 12.dp,
                            width = if (focused || isError) 2.dp else 1.dp,
                            glow = scheme.primary.takeIf { focused && !isError && scheme.isNight },
                        ),
                    )
                },
            )
        },
    )
}

/** 少量互斥選項：相連的硬鍵，選中的那格是酸黃。 */
@Composable
internal fun <T> SegmentSwitch(
    options: List<Pair<T, String>>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: (T) -> Boolean = { true },
) {
    val scheme = MaterialTheme.colorScheme
    val chosen = options.indexOfFirst { it.first == selected }
    val slide = animateFloatAsState(chosen.coerceAtLeast(0).toFloat(), tween(130, easing = LinearOutSlowInEasing), label = "segment")
    Row(
        modifier.fillMaxWidth().height(IntrinsicSize.Min).clip(ButtonCut)
            .cutPanel(scheme.surfaceVariant, scheme.outline, topEnd = 11.dp, bottomStart = 11.dp).padding(4.dp)
            .drawBehind {
                if (chosen < 0) return@drawBehind
                val gap = 3.dp.toPx()
                val w = (size.width - gap * options.lastIndex) / options.size
                val x = (w + gap) * slide.value
                // 停在頭尾兩格時，切角才跟外框一起切。
                val topEnd = 9.dp.toPx() * (slide.value - options.lastIndex + 1f).coerceIn(0f, 1f)
                val bottomStart = 9.dp.toPx() * (1f - slide.value).coerceIn(0f, 1f)
                drawPath(Path().apply {
                    moveTo(x, 0f); lineTo(x + w - topEnd, 0f); lineTo(x + w, topEnd); lineTo(x + w, size.height)
                    lineTo(x + bottomStart, size.height); lineTo(x, size.height - bottomStart); close()
                }, scheme.acid)
            },
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        options.forEach { (value, title) ->
            val on = value == selected
            val usable = enabled(value)
            val ink by animateColorAsState(
                when {
                    on -> scheme.onAcid
                    !usable -> scheme.onSurfaceVariant.copy(alpha = 0.5f)
                    else -> scheme.onBackground
                },
                tween(90), label = "ink",
            )
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = 48.dp)
                    .selectable(on, enabled = usable, role = Role.RadioButton) { onSelect(value) }
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    title, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = if (on) FontWeight.Black else FontWeight.Medium, textAlign = TextAlign.Center,
                    color = ink,
                )
            }
        }
    }
}

/** 硬開關。整行可點時 [onChange] 傳 null，由外層負責切換。 */
@Composable
internal fun HardSwitch(checked: Boolean, onChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val scheme = MaterialTheme.colorScheme
    val position by animateFloatAsState(if (checked) 1f else 0f, tween(110), label = "switch")
    Box(
        modifier
            .then(if (onChange != null) Modifier.toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange) else Modifier)
            .size(64.dp, 48.dp)
            .alpha(if (enabled) 1f else 0.5f),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(60.dp, 30.dp)
                .cutPanel(if (checked) scheme.acid else scheme.surfaceVariant, if (checked && scheme.isNight) scheme.acid else scheme.outline, topEnd = 8.dp, bottomStart = 8.dp, width = 1.5.dp)
                .drawBehind {
                    val gap = 4.dp.toPx()
                    val w = 24.dp.toPx()
                    val x = gap + (size.width - w - gap * 2) * position
                    val knob = if (checked) scheme.onAcid else scheme.outline
                    drawRect(knob, Offset(x, gap), Size(w, size.height - gap * 2))
                    val grip = if (checked) scheme.acid else scheme.surfaceVariant
                    listOf(0.35f, 0.5f, 0.65f).forEach {
                        drawLine(grip, Offset(x + w * it, gap * 2), Offset(x + w * it, size.height - gap * 2), 1.5.dp.toPx())
                    }
                },
        )
    }
}

/** 開關行：整行可點。 */
@Composable
internal fun ToggleLine(title: String, detail: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange).heightIn(min = 60.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 14.dp)) {
            Text(title, fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            if (!detail.isNullOrBlank()) Text(detail, fontSize = 13.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        HardSwitch(checked, null)
    }
}

/** 單選：選中時整格外框加重，左側亮起酸黃色帶。 */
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
    Box(Modifier.size(20.dp).cutPanel(Color.Transparent, if (selected) scheme.mark else scheme.outline, topEnd = 6.dp, bottomStart = 6.dp, width = 2.dp), contentAlignment = Alignment.Center) {
        val dot by animateDpAsState(if (selected) 8.dp else 0.dp, tween(110), label = "dot")
        Box(Modifier.size(dot).background(scheme.mark))
    }
}

/** 複選：選中時打勾。 */
@Composable
internal fun CheckCard(checked: Boolean, title: String, subtitle: String?, onClick: () -> Unit) =
    ChoiceRow(checked, title, subtitle, 1, Modifier.toggleable(checked, role = Role.Checkbox, onValueChange = { onClick() }), Modifier) {
        val scheme = MaterialTheme.colorScheme
        val fill by animateColorAsState(if (checked) scheme.acid else scheme.acid.copy(alpha = 0f), tween(90), label = "check")
        Box(
            Modifier.size(20.dp).cutPanel(fill, if (checked) scheme.mark else scheme.outline, topEnd = 0.dp, width = 2.dp),
            contentAlignment = Alignment.Center,
        ) { if (checked) Icon(Icons.Default.Check, null, Modifier.size(16.dp), tint = scheme.onAcid) }
    }

@Composable
private fun ChoiceRow(on: Boolean, title: String, subtitle: String?, subtitleMaxLines: Int, action: Modifier, look: Modifier, marker: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val strip by animateDpAsState(if (on) 5.dp else 0.dp, tween(120, easing = LinearOutSlowInEasing), label = "strip")
    val edge by animateColorAsState(if (on) scheme.mark else scheme.outlineVariant, tween(120), label = "edge")
    Row(
        look
            .padding(vertical = 4.dp)
            .fillMaxWidth()
            .clip(CutCornerShape(topEnd = 12.dp))
            .cutPanel(scheme.surfaceContainer, edge, topEnd = 12.dp, width = if (on) 1.5.dp else 1.dp, strip = scheme.acid.takeIf { strip > 0.dp }, stripWidth = strip)
            .then(action)
            .heightIn(min = 56.dp)
            .padding(start = 16.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = if (subtitleMaxLines > 2) Alignment.Top else Alignment.CenterVertically,
    ) {
        marker()
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold, color = scheme.onBackground, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) Text(subtitle, fontSize = 14.sp, lineHeight = 22.sp, color = scheme.onSurfaceVariant, maxLines = subtitleMaxLines, overflow = TextOverflow.Ellipsis)
        }
    }
}

// ---------- 浮層 ----------

/** 彈出選單：一定有青色外框，否則深色時會和背景糊在一起。 */
@Composable
internal fun NeonMenu(expanded: Boolean, onDismissRequest: () -> Unit, content: @Composable ColumnScope.() -> Unit) = DropdownMenu(
    expanded, onDismissRequest,
    shape = CutCornerShape(topEnd = 14.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 0.dp,
    shadowElevation = 0.dp,
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
    content = content,
)

@Composable
internal fun MenuRow(text: String, icon: ImageVector? = null, enabled: Boolean = true, danger: Boolean = false, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val color = if (danger) scheme.error else scheme.onSurface
    DropdownMenuItem(
        text = { Text(text, fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold) },
        onClick = onClick,
        enabled = enabled,
        leadingIcon = icon?.let { { Icon(it, null, Modifier.size(20.dp)) } },
        colors = MenuDefaults.itemColors(textColor = color, leadingIconColor = if (danger) color else scheme.primary),
        contentPadding = PaddingValues(start = 14.dp, end = 22.dp, top = 4.dp, bottom = 4.dp),
    )
}

/** 全 App 統一的對話框：系統視窗。[danger] 時頂端是斜紋警示帶。 */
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
                .clip(CutCornerShape(topEnd = 22.dp))
                .cutPanel(scheme.surfaceContainer, if (danger) scheme.error else scheme.outline, topEnd = 22.dp, width = 1.5.dp),
        ) {
            Box(
                Modifier.padding(start = 1.dp, end = 24.dp).fillMaxWidth().height(8.dp)
                    .then(if (danger) Modifier.hazard(scheme.error, scheme.surfaceContainer) else Modifier.padding(end = 180.dp).background(scheme.mark).padding(top = 4.dp)),
            )
            Block(title, 20, Modifier.padding(start = 20.dp, end = 28.dp, top = 14.dp, bottom = 12.dp).semantics { heading() }, color = scheme.onSurface)
            Box(Modifier.weight(1f, fill = false).fillMaxWidth().padding(horizontal = 20.dp)) {
                ProvideTextStyle(TextStyle(color = scheme.onSurface, fontSize = 15.sp, lineHeight = 24.sp)) { text() }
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
        }
    }
}
