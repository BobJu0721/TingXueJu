package com.aichat.app.ui

import androidx.compose.animation.core.tween
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.Rect
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.relocation.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

internal fun Modifier.clippedClickable(shape: Shape, onClick: () -> Unit): Modifier =
    clip(shape).clickable(onClick = onClick)

@OptIn(ExperimentalFoundationApi::class)
internal fun Modifier.clippedCombinedClickable(
    shape: Shape,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
): Modifier = clip(shape).combinedClickable(onClick = onClick, onLongClick = onLongClick)

/** 海報用：同 [clippedCombinedClickable]，按住時整片冰面微微下陷。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Modifier.posterClickable(shape: Shape, onClick: () -> Unit, onLongClick: (() -> Unit)? = null): Modifier {
    val source = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    return yieldTo(source).clip(shape).combinedClickable(source, LocalIndication.current, onClick = onClick, onLongClick = onLongClick)
}

@Composable internal fun minimalSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
    checkedTrackColor = MaterialTheme.colorScheme.primary,
    checkedBorderColor = Color.Transparent,
    uncheckedThumbColor = MaterialTheme.colorScheme.outline,
    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
    uncheckedBorderColor = MaterialTheme.colorScheme.outline,
)

@Composable internal fun Back(language: AppLanguage, onClick: () -> Unit) = IconButton(onClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, language.pick("返回", "返回"), tint = MaterialTheme.colorScheme.primary) }

internal fun manualSummaryModeLabel(mode: ManualSummaryMode, language: AppLanguage): String = when (mode) {
    ManualSummaryMode.UN_SUMMARIZED -> language.pick("壓縮未摘要的較早訊息", "压缩未摘要的较早消息")
    ManualSummaryMode.REBUILD_ALL -> language.pick("重新壓縮全部較早訊息", "重新压缩全部较早消息")
}

@Composable internal fun LoadingOverlay(text: String) = Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    val shape = RoundedCornerShape(28.dp)
    Row(
        Modifier.background(MaterialTheme.colorScheme.surface, shape).border(1.dp, icePanelBorder(), shape).padding(horizontal = 24.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.5.dp)
        Spacer(Modifier.width(14.dp))
        Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable internal fun EmptyState(title: String, detail: String, modifier: Modifier = Modifier, icon: ImageVector? = null) = Box(modifier.appearLate().fillMaxSize(), contentAlignment = Alignment.Center) {
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (icon != null) {
            Box(Modifier.size(104.dp).icePanel(CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, Modifier.size(42.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(8.dp))
        }
        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        Text(detail, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** 對話框標題：圖示加文字。 */
@Composable internal fun DialogTitle(icon: ImageVector, text: String, tint: Color = MaterialTheme.colorScheme.primary) =
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(22.dp), tint = tint)
        Spacer(Modifier.width(10.dp))
        Text(text)
    }

@Composable internal fun DeleteConfirmDialog(title: String, message: String, language: AppLanguage, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AppDialog(
        onDismissRequest = onDismiss,
        title = { DialogTitle(Icons.Default.DeleteOutline, "$title？", MaterialTheme.colorScheme.error) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.heightIn(min = 48.dp),
                shape = appButtonShape(),
                colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.onError),
            ) { Text(language.pick("刪除", "删除")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text(language.pick("取消", "取消"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        },
    )
}


@Composable
internal fun ChatBackground(path: String, darkTheme: Boolean, targetWidthPx: Int, targetHeightPx: Int) {
    var bitmap by remember(path, targetWidthPx, targetHeightPx) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(path, targetWidthPx, targetHeightPx) {
        bitmap = if (path.isBlank() || targetWidthPx <= 0 || targetHeightPx <= 0) {
            null
        } else {
            withContext(Dispatchers.IO) { decodeChatBackground(path, targetWidthPx, targetHeightPx) }
        }
    }
    val image = remember(bitmap) { bitmap?.asImageBitmap() }
    if (image != null) {
        Image(
            bitmap = image,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(Modifier.fillMaxSize().background(if (darkTheme) Color(0xFF06121A).copy(alpha = 0.72f) else Color(0xFFEFF7FA).copy(alpha = 0.78f)))
    }
}

private fun decodeChatBackground(path: String, targetWidthPx: Int, targetHeightPx: Int): Bitmap? = runCatching {
    ImageDecoder.decodeBitmap(ImageDecoder.createSource(File(path))) { decoder, info, _ ->
        val (width, height) = fittedImageSize(info.size.width, info.size.height, targetWidthPx, targetHeightPx)
        if (width != info.size.width || height != info.size.height) decoder.setTargetSize(width, height)
        // Crop in scaled coordinates so wide images do not retain off-screen bitmap pixels.
        val cropScale = minOf(1f, width.toFloat() / targetWidthPx, height.toFloat() / targetHeightPx)
        val cropWidth = (targetWidthPx * cropScale).roundToInt().coerceIn(1, width)
        val cropHeight = (targetHeightPx * cropScale).roundToInt().coerceIn(1, height)
        val left = (width - cropWidth) / 2
        val top = (height - cropHeight) / 2
        decoder.setCrop(Rect(left, top, left + cropWidth, top + cropHeight))
        decoder.allocator = ImageDecoder.ALLOCATOR_HARDWARE
    }
}.getOrNull()

internal fun fittedImageSize(sourceWidth: Int, sourceHeight: Int, targetWidth: Int, targetHeight: Int): Pair<Int, Int> {
    if (sourceWidth <= 0 || sourceHeight <= 0 || targetWidth <= 0 || targetHeight <= 0) return 1 to 1
    val scale = max(targetWidth.toFloat() / sourceWidth, targetHeight.toFloat() / sourceHeight).coerceAtMost(1f)
    return (sourceWidth * scale).roundToInt().coerceAtLeast(1) to
        (sourceHeight * scale).roundToInt().coerceAtLeast(1)
}


@Composable
internal fun ErrorDialog(error: UiError, language: AppLanguage, onDismiss: () -> Unit, onSettings: () -> Unit, onTrim: () -> Unit, onNew: () -> Unit) {
    AppDialog(
        onDismissRequest = onDismiss,
        title = {
            DialogTitle(Icons.Default.WarningAmber, error.title, MaterialTheme.colorScheme.error)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(Modifier.heightIn(max = 260.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SelectionContainer {
                        Text(error.message, fontSize = 14.sp, lineHeight = 21.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Text(error.suggestion, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (error.kind == ErrorKind.CONTEXT_LENGTH && error.retryId != null) {
                        Button(
                            onClick = onTrim,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                            shape = appButtonShape(),
                        ) { Text(language.pick("裁切較早訊息並重試", "裁切较早消息并重试"), fontWeight = FontWeight.Bold) }
                        OutlinedButton(
                            onClick = onNew,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                            shape = appButtonShape(),
                        ) { Text(language.pick("建立新對話", "建立新对话"), fontWeight = FontWeight.Bold) }
                        TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(language.pick("取消", "取消"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    } else {
                        Button(
                            onClick = onSettings,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                            shape = appButtonShape(),
                        ) { Text(when (error.kind) {
                            ErrorKind.MODEL_SELECTION -> language.pick("調整思考模式", "调整思考模式")
                            ErrorKind.CHAT_OPTIONS -> language.pick("調整回覆設定", "调整回复设置")
                            else -> language.pick("前往設定", "前往设置")
                        }, fontWeight = FontWeight.Bold) }
                        TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(language.pick("關閉", "关闭"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {},
    )
}

/** 根頁大標：細字大標題，數量以小字跟在後面；次要動作放右側。 */
@Composable
internal fun LargeTitleHeader(
    title: String,
    countText: String? = null,
    importAction: (() -> Unit)? = null,
    importDescription: String = "匯入",
) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(start = 24.dp, end = 20.dp, top = 14.dp, bottom = 10.dp).heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
        Text(
            countText.orEmpty(),
            Modifier.weight(1f).padding(start = 14.dp, top = 12.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (importAction != null) BarAction(Icons.Default.UploadFile, importDescription, importAction)
    }
}

/** 列表用的圖示冰片。 */
@Composable
internal fun IconTile(icon: ImageVector, modifier: Modifier = Modifier) {
    Box(
        modifier.size(46.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(23.dp)) }
}

/** 半透明狀態籤。 */
@Composable
internal fun StatusChip(text: String, color: Color = MaterialTheme.colorScheme.onSurfaceVariant, icon: ImageVector? = null) {
    Row(
        Modifier.background(color.copy(alpha = 0.08f), CircleShape).padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon?.let { Icon(it, null, Modifier.padding(end = 4.dp).size(14.dp), tint = color) }
        Text(text, style = MaterialTheme.typography.labelSmall, color = color, maxLines = 1)
    }
}

/** 區段標題與尾端標籤。 */
@Composable
internal fun SectionTitle(text: String, badge: String? = null) {
    Row(Modifier.fillMaxWidth().padding(start = 4.dp, top = 12.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        badge?.let { StatusChip(it) }
    }
}

/** 單選冰板：選中時整片透出極光色。 */
@Composable
internal fun RadioCard(
    selected: Boolean,
    title: String,
    subtitle: String?,
    subtitleMaxLines: Int = 1,
    onClick: () -> Unit,
) = ChoicePanel(selected, title, subtitle, subtitleMaxLines, if (selected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked, onClick)

/** 複選冰板。 */
@Composable
internal fun CheckCard(checked: Boolean, title: String, subtitle: String?, onClick: () -> Unit) =
    ChoicePanel(checked, title, subtitle, 1, if (checked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank, onClick)

@Composable
private fun ChoicePanel(selected: Boolean, title: String, subtitle: String?, subtitleMaxLines: Int, mark: ImageVector, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    val fill by animateColorAsState(if (selected) colors.primary.copy(alpha = 0.11f) else icePanelColor(), tween(240), label = "fill")
    Row(
        Modifier
            .fillMaxWidth()
            .icePanel(shape, fill)
            .clippedClickable(shape, onClick)
            .heightIn(min = 60.dp)
            .padding(start = 18.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) Text(
                subtitle,
                Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = subtitleMaxLines,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(14.dp))
        SwapMark(selected to mark) { (on, icon) -> Icon(icon, null, Modifier.size(24.dp), tint = if (on) colors.primary else colors.outline) }
    }
}

/** 冰面頭像：由 seed 決定冷色光影，中央是名字首字。 */
@Composable
internal fun AvatarCircle(
    text: String,
    seed: String = text,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(size * 0.34f)
    Box(
        modifier
            .size(size)
            .clip(shape)
            .iceSurface(seed)
            .border(1.dp, Color.White.copy(alpha = 0.40f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            monogram(text),
            Modifier.clearAndSetSemantics { },
            color = Color.White,
            fontWeight = FontWeight.Medium,
            fontSize = (size.value * 0.4f).sp,
            lineHeight = (size.value * 0.5f).sp,
        )
    }
}

internal fun monogram(text: String): String {
    val trimmed = text.trim().ifEmpty { return "?" }
    return trimmed.substring(0, trimmed.offsetByCodePoints(0, 1)).uppercase()
}

/** "今天 14:32 / 昨天 22:10 / 3 天前 / 5月8日" relative time label. */
internal fun relativeTimeLabel(epochMillis: Long): String {
    if (epochMillis <= 0L) return ""
    val zone = java.time.ZoneId.systemDefault()
    val dateTime = java.time.Instant.ofEpochMilli(epochMillis).atZone(zone)
    val diff = java.time.temporal.ChronoUnit.DAYS.between(dateTime.toLocalDate(), java.time.LocalDate.now(zone))
    val hhmm = dateTime.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
    return when {
        diff <= 0L -> "今天 $hhmm"
        diff == 1L -> "昨天 $hhmm"
        diff < 7L -> "$diff 天前"
        else -> "${dateTime.monthValue}月${dateTime.dayOfMonth}日"
    }
}
