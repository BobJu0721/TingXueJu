package com.aichat.app.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aichat.app.ui.theme.onSealFill
import com.aichat.app.ui.theme.sealFill
import com.aichat.app.data.AppLanguage
import com.aichat.app.ui.theme.BookSerif
import kotlin.math.max

/*
 * 「雪箋」的顯示元件。只放外觀，不讀寫 ViewModel。
 * 沒有卡片與陰影：項目之間用細線，重點用字級，梅紅只留給「現在」與「下一步」。
 */

/** 頁面左右留白。書脊旁的主分頁與子頁面共用，正文起點因此永遠對齊。 */
internal val PageMargin = 22.dp

/** 子頁面頂欄：返回、襯線標題與右側動作；標題下以「短粗線＋細線」收邊。 */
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
            Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(start = 6.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Back(language, onBack)
            Column(Modifier.weight(1f).padding(start = 6.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)) {
                Text(
                    title,
                    Modifier.semantics { heading() },
                    fontFamily = BookSerif,
                    fontSize = 21.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) Text(
                    subtitle,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (actions != null) Row(content = actions)
        }
        HeadRule()
    }
}

/** 天頭線：左端一小段墨線，其餘細線。 */
@Composable
internal fun HeadRule(modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.onBackground
    val line = MaterialTheme.colorScheme.outlineVariant
    Box(
        modifier.fillMaxWidth().height(2.dp).drawBehind {
            drawLine(line, Offset(0f, size.height - 0.5.dp.toPx()), Offset(size.width, size.height - 0.5.dp.toPx()), 1.dp.toPx())
            drawLine(ink, Offset(PageMargin.toPx(), size.height / 2), Offset(PageMargin.toPx() + 28.dp.toPx(), size.height / 2), 2.dp.toPx())
        },
    )
}

@Composable
internal fun BarAction(icon: ImageVector, description: String, onClick: () -> Unit) {
    IconButton(onClick, Modifier.size(48.dp)) {
        Icon(icon, description, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onBackground)
    }
}

/** 固定在頁尾的動作區（地腳）。鍵盤彈出時會跟著上移。 */
@Composable
internal fun BottomActionBar(content: @Composable RowScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).navigationBarsPadding().imePadding()) {
        Hairline()
        Row(
            Modifier.fillMaxWidth().padding(horizontal = PageMargin, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

internal fun appShape(): Shape = RoundedCornerShape(2.dp)

/** 主要動作：梅紅實底。每個畫面最多一個。 */
@Composable
internal fun PrimaryAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    danger: Boolean = false,
) {
    Button(
        onClick, modifier.heightIn(min = 52.dp), enabled = enabled, shape = appShape(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.sealFill,
            contentColor = if (danger) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onSealFill,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    ) { Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center) }
}

/** 次要動作：墨線外框。 */
@Composable
internal fun SecondaryAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    danger: Boolean = false,
) {
    val color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground
    OutlinedButton(
        onClick, modifier.heightIn(min = 52.dp), enabled = enabled, shape = appShape(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        border = BorderStroke(1.dp, if (enabled) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color),
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(19.dp))
            Spacer(Modifier.width(7.dp))
        }
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
    }
}

/** 文字動作：梅紅字，仍保留 48dp 觸控高度。 */
@Composable
internal fun TextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    TextButton(
        onClick, modifier.heightIn(min = 48.dp), enabled = enabled, shape = appShape(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = color),
    ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
}

/** 對話框裡的「取消／關閉」。 */
@Composable
internal fun QuietAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) =
    TextAction(text, onClick, modifier, color = MaterialTheme.colorScheme.onSurfaceVariant)

/** 清單的一行（或一段）：滿版觸控區，下緣一條細線。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Entry(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    line: Boolean = true,
    verticalPadding: Int = 16,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick) else Modifier),
    ) {
        Column(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = PageMargin, vertical = verticalPadding.dp),
            verticalArrangement = Arrangement.Center,
            content = content,
        )
        if (line) Hairline(Modifier.padding(horizontal = PageMargin))
    }
}

/** 目錄行：標題……（點線引導）……尾註。標題過長時折成兩行，點線留在末行。 */
@Composable
internal fun LeaderRow(
    title: String,
    trailing: String,
    modifier: Modifier = Modifier,
    titleSize: Int = 18,
    emphasized: Boolean = false,
) {
    val dot = MaterialTheme.colorScheme.outline
    Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            Text(
                title,
                fontFamily = BookSerif,
                fontSize = titleSize.sp,
                lineHeight = (titleSize * 1.5f).sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                trailing,
                fontSize = 13.sp,
                lineHeight = (titleSize * 1.5f).sp,
                fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Normal,
                color = if (emphasized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Box(
                Modifier.height(4.dp).drawBehind {
                    drawLine(
                        dot, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 1.5.dp.toPx(), StrokeCap.Round,
                        PathEffect.dashPathEffect(floatArrayOf(0.1f, 6.dp.toPx())),
                    )
                },
            )
        },
    ) { measurables, constraints ->
        val gap = 8.dp.roundToPx()
        val minLeader = 14.dp.roundToPx()
        val width = constraints.maxWidth
        val tail = measurables[1].measure(Constraints(maxWidth = width * 45 / 100))
        val head = measurables[0].measure(Constraints(maxWidth = (width - tail.width - gap * 2 - minLeader).coerceAtLeast(0)))
        val leaderWidth = (width - head.width - tail.width - gap * 2).coerceAtLeast(0)
        val leader = measurables[2].measure(Constraints.fixedWidth(leaderWidth))
        val height = max(head.height, tail.height)
        layout(width, height) {
            head.placeRelative(0, height - head.height)
            tail.placeRelative(width - tail.width, height - tail.height)
            leader.placeRelative(head.width + gap, height - tail.height / 2 - leader.height / 2)
        }
    }
}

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
        Row(Modifier.heightIn(min = if (action != null) 48.dp else 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (required) Text(" *", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.weight(1f))
            if (action != null && onAction != null) TextAction(action, onAction)
        }
        content()
        hint?.let {
            Text(it, Modifier.padding(top = 8.dp), fontSize = 13.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** 稿紙輸入：沒有外框，只有一條底線；聚焦時底線轉梅紅。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PaperField(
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
    textStyle: TextStyle = TextStyle(fontFamily = BookSerif, fontSize = 17.sp, lineHeight = 27.sp),
) {
    val interaction = remember { MutableInteractionSource() }
    val scheme = MaterialTheme.colorScheme
    val colors = TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        errorContainerColor = Color.Transparent,
        focusedIndicatorColor = scheme.primary,
        unfocusedIndicatorColor = scheme.outline,
        disabledIndicatorColor = scheme.outlineVariant,
        focusedLabelColor = scheme.primary,
        unfocusedLabelColor = scheme.onSurfaceVariant,
        focusedPlaceholderColor = scheme.onSurfaceVariant,
        unfocusedPlaceholderColor = scheme.onSurfaceVariant,
    )
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.semantics(mergeDescendants = true) {}.defaultMinSize(minHeight = 48.dp),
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
                placeholder = placeholder?.let { { Text(it, style = textStyle.copy(fontSize = 15.sp, lineHeight = 24.sp)) } },
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                supportingText = supportingText,
                colors = colors,
                contentPadding = PaddingValues(
                    start = if (leadingIcon != null) 4.dp else 0.dp, end = 0.dp,
                    top = if (label != null) 8.dp else 10.dp, bottom = 10.dp,
                ),
            )
        },
    )
}

/** 少量互斥選項：並排文字，選中者加梅紅底線，不必開選單。 */
@Composable
internal fun <T> InkTabs(
    options: List<Pair<T, String>>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: (T) -> Boolean = { true },
) {
    val mark = MaterialTheme.colorScheme.primary
    val line = MaterialTheme.colorScheme.outlineVariant
    val chosen = options.indexOfFirst { it.first == selected }
    val at by animateFloatAsState(chosen.coerceAtLeast(0).toFloat(), tween(240, easing = FastOutSlowInEasing), label = "underline")
    Row(
        modifier.fillMaxWidth().drawBehind {
            val thin = 1.dp.toPx()
            val thick = 3.dp.toPx()
            drawLine(line, Offset(0f, size.height - thin / 2), Offset(size.width, size.height - thin / 2), thin)
            if (chosen >= 0) {
                val slot = size.width / options.size
                drawLine(mark, Offset(slot * at, size.height - thick / 2), Offset(slot * (at + 1), size.height - thick / 2), thick)
            }
        },
    ) {
        options.forEach { (value, title) ->
            val on = value == selected
            val usable = enabled(value)
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .selectable(on, enabled = usable, role = Role.RadioButton) { onSelect(value) }
                    .padding(horizontal = 4.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    title,
                    fontFamily = BookSerif,
                    fontSize = 16.sp,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    color = when {
                        !usable -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        on -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onBackground
                    },
                )
            }
        }
    }
}

/** 開關行：整行可點，右側是開關。 */
@Composable
internal fun ToggleLine(title: String, detail: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Column(Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 14.dp)) {
                Text(title, fontFamily = BookSerif, fontSize = 17.sp, lineHeight = 27.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onBackground)
                if (!detail.isNullOrBlank()) Note(detail)
            }
            Switch(checked, null, colors = minimalSwitchColors())
        }
        Hairline()
    }
}

/** 單選行：選中時左側是實心梅紅印記。 */
@Composable
internal fun RadioCard(
    selected: Boolean,
    title: String,
    subtitle: String?,
    subtitleMaxLines: Int = 1,
    enabled: Boolean = true,
    onClick: () -> Unit,
) = ChoiceRow(title, subtitle, subtitleMaxLines, Modifier.alpha(if (enabled) 1f else 0.5f).selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)) {
    Box(
        Modifier.size(18.dp).border(1.5.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
        contentAlignment = Alignment.Center,
    ) { Stamp(selected) { Box(Modifier.size(10.dp).background(MaterialTheme.colorScheme.primary)) } }
}

/** 複選行：選中時打勾。 */
@Composable
internal fun CheckCard(checked: Boolean, title: String, subtitle: String?, onClick: () -> Unit) =
    ChoiceRow(title, subtitle, 1, Modifier.toggleable(checked, role = Role.Checkbox, onValueChange = { onClick() })) {
        Box(
            Modifier
                .size(18.dp)
                .background(if (checked) MaterialTheme.colorScheme.primary else Color.Transparent)
                .border(1.5.dp, if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
            contentAlignment = Alignment.Center,
        ) { Stamp(checked) { Icon(Icons.Default.Check, null, Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onPrimary) } }
    }

/** 選取記號：像蓋章一樣落下，取消時淡掉。 */
@Composable
private fun Stamp(on: Boolean, content: @Composable () -> Unit) {
    val ink by animateFloatAsState(if (on) 1f else 0f, tween(180, easing = FastOutSlowInEasing), label = "stamp")
    if (on || ink > 0f) Box(
        Modifier.graphicsLayer {
            alpha = ink
            val press = if (on) 1.5f - 0.5f * ink else 1f
            scaleX = press
            scaleY = press
        },
    ) { content() }
}

@Composable
private fun ChoiceRow(title: String, subtitle: String?, subtitleMaxLines: Int, action: Modifier, mark: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().then(action)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(vertical = 13.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.padding(top = 5.dp)) { mark() }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontFamily = BookSerif, fontSize = 17.sp, lineHeight = 27.sp, fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (!subtitle.isNullOrBlank()) Text(subtitle, fontSize = 14.sp, lineHeight = 23.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = subtitleMaxLines, overflow = TextOverflow.Ellipsis)
            }
        }
        Hairline()
    }
}

/** 彈出選單：細框紙片，沒有陰影。 */
@Composable
internal fun PaperMenu(expanded: Boolean, onDismissRequest: () -> Unit, content: @Composable ColumnScope.() -> Unit) = DropdownMenu(
    expanded, onDismissRequest,
    shape = appShape(),
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 0.dp,
    shadowElevation = 0.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    content = content,
)

@Composable
internal fun PaperMenuItem(
    text: String,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    danger: Boolean = false,
    onClick: () -> Unit,
) {
    val color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    DropdownMenuItem(
        text = { Text(text, fontFamily = BookSerif, fontSize = 17.sp, lineHeight = 26.sp) },
        onClick = onClick,
        enabled = enabled,
        leadingIcon = icon?.let { { Icon(it, null, Modifier.size(20.dp)) } },
        colors = MenuDefaults.itemColors(textColor = color, leadingIconColor = if (danger) color else MaterialTheme.colorScheme.onSurfaceVariant),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
    )
}

/** 全 App 統一的對話框：一張有細框的紙。 */
@Composable
internal fun AppDialog(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, appShape()),
        shape = appShape(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        title = title,
        text = text,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
    )
}

@Composable
internal fun DialogTitle(text: String) =
    Text(text, fontFamily = BookSerif, fontSize = 21.sp, lineHeight = 31.sp, fontWeight = FontWeight.SemiBold)

/** 說明文字。 */
@Composable
internal fun Note(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(text, modifier, fontSize = 14.sp, lineHeight = 23.sp, color = color)
