package com.aichat.app.ui

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.animateColorAsState
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.aichat.app.data.AppLanguage
import com.aichat.app.pick
import com.aichat.app.ui.theme.Hearth

/*
 * 「爐邊」共用元件：實色磚、貼底面板與大按鈕。
 * 這裡只放外觀，不讀寫任何 ViewModel。
 */

/** 一塊磚的底色與字色，成對使用才能保證對比。 */
internal data class Tone(val container: Color, val content: Color)

@Composable internal fun emberTone() = MaterialTheme.colorScheme.run { Tone(primary, onPrimary) }
@Composable internal fun pineTone() = MaterialTheme.colorScheme.run { Tone(secondary, onSecondary) }
@Composable internal fun butterTone() = MaterialTheme.colorScheme.run { Tone(tertiary, onTertiary) }
@Composable internal fun iceTone() = MaterialTheme.colorScheme.run { Tone(tertiaryContainer, onTertiaryContainer) }
@Composable internal fun plainTone() = MaterialTheme.colorScheme.run { Tone(surface, onSurface) }
@Composable internal fun inkTone() = MaterialTheme.colorScheme.run { Tone(inverseSurface, inverseOnSurface) }
@Composable internal fun mutedTone() = MaterialTheme.colorScheme.run { Tone(surfaceVariant, onSurface) }

/** 磚牆輪替用色，兩欄排列時左右不同色。 */
@Composable
internal fun wallTone(index: Int): Tone = when (Math.floorMod(index, 4)) {
    0 -> pineTone()
    1 -> butterTone()
    2 -> iceTone()
    else -> plainTone()
}

/** 行高隨字級固定的文字，避免粗體大字換行時重疊。 */
@Composable
internal fun HText(
    text: String,
    size: Int,
    modifier: Modifier = Modifier,
    weight: FontWeight = FontWeight.ExtraBold,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    align: TextAlign? = null,
    family: FontFamily? = null,
    line: Float = if (size >= 20) 1.25f else 1.42f,
) = Text(
    text, modifier, color = color, fontSize = size.sp, fontWeight = weight, fontFamily = family, letterSpacing = 0.sp,
    textAlign = align, lineHeight = (size * line).sp, maxLines = maxLines, minLines = minLines, overflow = TextOverflow.Ellipsis,
)

/** 實色磚。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Tile(
    modifier: Modifier = Modifier,
    tone: Tone = plainTone(),
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    shape: Shape = Hearth.TileShape,
    padding: PaddingValues = PaddingValues(18.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides tone.content) {
        val source = remember { MutableInteractionSource() }
        Column(
            modifier
                .then(if (onClick != null) Modifier.sink(source) else Modifier)
                .clip(shape)
                .background(tone.container)
                .then(
                    if (onClick != null) Modifier.combinedClickable(source, LocalIndication.current, enabled = enabled, onClick = onClick, onLongClick = onLongClick)
                    else Modifier,
                )
                .padding(padding),
            verticalArrangement = verticalArrangement,
            content = content,
        )
    }
}

/** 方形圖示磚鈕。 */
@Composable
internal fun IconBlock(
    icon: ImageVector,
    description: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: Tone = plainTone(),
    size: Dp = 48.dp,
    enabled: Boolean = true,
) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier
            .size(size)
            .sink(source, 0.08f)
            .clip(RoundedCornerShape(16.dp))
            .background(tone.container)
            .clickable(source, LocalIndication.current, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, description, Modifier.size(24.dp), tint = if (enabled) tone.content else tone.content.copy(alpha = 0.38f))
    }
}

/** 子頁面頂欄：返回、靠左的大標題與右側動作。 */
@Composable
internal fun PageTopBar(
    title: String,
    language: AppLanguage,
    onBack: () -> Unit,
    subtitle: String? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 68.dp).padding(horizontal = Hearth.Edge, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Back(language, onBack)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            HText(title, 22, weight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
            if (!subtitle.isNullOrBlank()) {
                HText(subtitle, 13, weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
        if (actions != null) {
            Spacer(Modifier.width(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), content = actions)
        }
    }
}

/** 頂欄右側的圖示按鈕。 */
@Composable
internal fun BarAction(icon: ImageVector, description: String, onClick: () -> Unit) = IconBlock(icon, description, onClick)

/** 固定在頁面底部、拇指可及的主要動作區；`root` 表示下方還有分頁列，由分頁列負責系統間距。 */
@Composable
internal fun BottomActionBar(root: Boolean = false, content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .then(if (root) Modifier else Modifier.navigationBarsPadding().imePadding())
            .padding(start = Hearth.Edge, end = Hearth.Edge, top = 8.dp, bottom = if (root) 24.dp else 14.dp),
        horizontalArrangement = Arrangement.spacedBy(Hearth.Gap),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** 主要動作按鈕。 */
@Composable
internal fun PrimaryAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    danger: Boolean = false,
    icon: ImageVector? = null,
) {
    val colors = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    Button(
        onClick, modifier.heightIn(min = 56.dp).sink(source), interactionSource = source, enabled = enabled, shape = appButtonShape(),
        colors = if (danger) ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = colors.onError)
            else ButtonDefaults.buttonColors(),
        elevation = null,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    ) {
        if (icon != null) { Icon(icon, null, Modifier.size(22.dp)); Spacer(Modifier.width(8.dp)) }
        HText(text, 17, align = TextAlign.Center, maxLines = 2)
    }
}

/** 次要動作按鈕：中性實色，不用描邊。 */
@Composable
internal fun SecondaryAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    danger: Boolean = false,
    icon: ImageVector? = null,
) {
    val colors = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    Button(
        onClick, modifier.heightIn(min = 56.dp).sink(source), interactionSource = source, enabled = enabled, shape = appButtonShape(),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (danger) colors.errorContainer else colors.surfaceVariant,
            contentColor = if (danger) colors.onErrorContainer else colors.onSurface,
        ),
        elevation = null,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    ) {
        if (icon != null) { Icon(icon, null, Modifier.size(22.dp)); Spacer(Modifier.width(8.dp)) }
        HText(text, 16, align = TextAlign.Center, maxLines = 2)
    }
}

@Composable
internal fun appButtonShape(): Shape = RoundedCornerShape(20.dp)

@Composable
internal fun appFieldShape(): Shape = RoundedCornerShape(18.dp)

@Composable
internal fun appFieldColors(container: Color = MaterialTheme.colorScheme.surfaceVariant): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = container,
    unfocusedContainerColor = container,
    disabledContainerColor = container.copy(alpha = 0.6f),
    errorContainerColor = container,
    focusedBorderColor = MaterialTheme.colorScheme.onSurface,
    unfocusedBorderColor = Color.Transparent,
    disabledBorderColor = Color.Transparent,
    focusedLabelColor = MaterialTheme.colorScheme.onSurface,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = MaterialTheme.colorScheme.primary,
)

/** 欄位標題：名稱、必填標記與右側的小動作。 */
@Composable
internal fun FieldLabel(label: String, required: Boolean = false, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().heightIn(min = if (action != null) 48.dp else 30.dp), verticalAlignment = Alignment.CenterVertically) {
        HText(label, 16)
        if (required) HText("*", 16, Modifier.padding(start = 3.dp), color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.weight(1f))
        if (action != null && onAction != null) Box(
            Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onAction).padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Tag(action, mutedTone())
        }
    }
}

/** 可單選或複選的磚：選中時整塊變色並出現勾。 */
@Composable
internal fun ChoiceTile(
    selected: Boolean,
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    multi: Boolean = false,
    enabled: Boolean = true,
    subtitleMaxLines: Int = 2,
    container: Color = MaterialTheme.colorScheme.surface,
    onClick: () -> Unit,
) {
    val target = if (selected) pineTone() else Tone(container, MaterialTheme.colorScheme.onSurface)
    val fill by animateColorAsState(target.container, tween(180), label = "fill")
    val ink by animateColorAsState(target.content, tween(180), label = "ink")
    val tone = Tone(fill, ink)
    val source = remember { MutableInteractionSource() }
    Row(
        modifier
            .heightIn(min = 60.dp)
            .sink(source)
            .alpha(if (enabled || selected) 1f else 0.5f)
            .clip(RoundedCornerShape(20.dp))
            .background(tone.container)
            .then(
                if (multi) Modifier.toggleable(selected, source, LocalIndication.current, enabled = enabled, role = Role.Checkbox) { onClick() }
                else Modifier.selectable(selected, source, LocalIndication.current, enabled = enabled, role = Role.RadioButton, onClick = onClick),
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            HText(title, 16, color = tone.content, maxLines = 2)
            if (!subtitle.isNullOrBlank()) HText(
                subtitle, 13, Modifier.padding(top = 2.dp), weight = FontWeight.Medium,
                color = if (selected) tone.content else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = subtitleMaxLines,
            )
        }
        AnimatedVisibility(
            selected,
            enter = expandHorizontally(tween(160)) + scaleIn(spring(dampingRatio = 0.5f, stiffness = 600f), initialScale = 0.3f) + fadeIn(tween(80)),
            exit = shrinkHorizontally(tween(140)) + fadeOut(tween(80)),
        ) {
            Icon(Icons.Default.Check, null, Modifier.padding(start = 8.dp).size(24.dp), tint = tone.content)
        }
    }
}

/** 大顆加減鈕。 */
@Composable
internal fun BigStepper(
    value: String,
    language: AppLanguage,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    minusEnabled: Boolean = true,
    plusEnabled: Boolean = true,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconBlock(Icons.Default.Remove, language.pick("減少", "减少"), onMinus, tone = mutedTone(), size = 60.dp, enabled = minusEnabled)
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            SwapMark(value) { HText(it, 36, weight = FontWeight.Black, align = TextAlign.Center, maxLines = 1) }
        }
        IconBlock(Icons.Default.Add, language.pick("增加", "增加"), onPlus, tone = mutedTone(), size = 60.dp, enabled = plusEnabled)
    }
}

/** 貼底的大圓角面板；本身是 Dialog，返回鍵與點擊外側都會關閉。 */
@Composable
internal fun BottomPanel(
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val dismiss by rememberUpdatedState(onDismissRequest)
    val shown = remember { MutableTransitionState(false).apply { targetState = true } }
    // 先把面板收下去再通知關閉；呼叫端若不接受關閉，面板會再升回來。
    val close = { shown.targetState = false }
    LaunchedEffect(shown.currentState, shown.isIdle, shown.targetState) {
        if (shown.isIdle && !shown.targetState) {
            dismiss()
            shown.targetState = true
        }
    }
    // 內容要照視窗的實際大小排版；usePlatformDefaultWidth 設 false 時會改照整個螢幕的高度量，
    // 視窗一旦被挖孔或系統列縮短，多出來的最後一排就掉到畫面外。寬度由下面的 setLayout 撐滿。
    Dialog(close, DialogProperties(usePlatformDefaultWidth = true, decorFitsSystemWindows = false)) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            window?.apply {
                setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
                // 不讓系統再替視窗扣一次狀態列，否則整塊面板會往下偏、最後一排被切掉。
                attributes = attributes.apply {
                    fitInsetsTypes = 0
                    layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                }
                setGravity(Gravity.BOTTOM)
                // 視窗延伸到狀態列後，讓那一條跟著背景一起變暗，不要蓋成純黑。
                addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
                @Suppress("DEPRECATION")
                statusBarColor = android.graphics.Color.TRANSPARENT
                setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
                addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                setDimAmount(0.55f)
            }
        }
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) { detectTapGestures { close() } }
                .statusBarsPadding()
                .imePadding()
                .padding(top = 24.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            AnimatedVisibility(
                shown,
                enter = slideInVertically(tween(260, easing = LinearOutSlowInEasing)) { it },
                exit = slideOutVertically(tween(170, easing = FastOutLinearInEasing)) { it },
            ) {
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                    Column(
                        Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .pointerInput(Unit) { detectTapGestures { } }
                            .navigationBarsPadding()
                            .padding(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 18.dp),
                        content = content,
                    )
                }
            }
        }
    }
}

/** 面板標題。 */
@Composable
internal fun PanelTitle(text: String, icon: ImageVector? = null) {
    Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) { Icon(icon, null, Modifier.size(26.dp)); Spacer(Modifier.width(10.dp)) }
        HText(text, 24, weight = FontWeight.Black, maxLines = 3)
    }
}

/** 全 App 統一的對話框：貼底，按鈕整排在拇指位置。按鈕請自行填滿寬度。 */
@Composable
internal fun AppDialog(
    onDismissRequest: () -> Unit,
    title: String,
    icon: ImageVector? = null,
    confirmButton: (@Composable () -> Unit)? = null,
    dismissButton: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    BottomPanel(onDismissRequest) {
        PanelTitle(title, icon)
        Spacer(Modifier.height(14.dp))
        Column(
            Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
        if (confirmButton != null || dismissButton != null) {
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Hearth.Gap), verticalAlignment = Alignment.CenterVertically) {
                if (dismissButton != null) Box(Modifier.weight(1f)) { dismissButton() }
                if (confirmButton != null) Box(Modifier.weight(if (dismissButton != null) 1.35f else 1f)) { confirmButton() }
            }
        }
    }
}

/** 面板裡的大動作磚；`description` 有值時由圖示提供語意，標籤不重複朗讀。 */
@Composable
internal fun ActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: Tone = mutedTone(),
    detail: String? = null,
) {
    Tile(modifier.heightIn(min = 96.dp), tone, onClick, padding = PaddingValues(16.dp), shape = RoundedCornerShape(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, Modifier.size(28.dp))
        Column {
            HText(label, 17, maxLines = 2)
            if (detail != null) HText(detail, 13, weight = FontWeight.Medium, maxLines = 2)
        }
    }
}

/** 圖示＋可見短標籤的行內操作鈕。語意只留完整描述，短標籤不另外朗讀。 */
@Composable
internal fun LabeledAction(
    icon: ImageVector,
    label: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tone: Tone = mutedTone(),
) {
    val content = if (enabled) tone.content else tone.content.copy(alpha = 0.38f)
    val source = remember { MutableInteractionSource() }
    Column(
        modifier
            .heightIn(min = 62.dp)
            .sink(source, 0.06f)
            .clip(Hearth.BlockShape)
            .background(tone.container)
            .clickable(source, LocalIndication.current, enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, description, Modifier.size(22.dp), tint = content)
        HText(label, 13, Modifier.padding(top = 3.dp).clearAndSetSemantics { }, color = content, align = TextAlign.Center, maxLines = 1)
    }
}
