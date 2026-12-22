package com.aichat.app.ui

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.Rect
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.Hearth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

@Composable internal fun hearthSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = MaterialTheme.colorScheme.onSecondary,
    checkedTrackColor = MaterialTheme.colorScheme.secondary,
    checkedBorderColor = Color.Transparent,
    uncheckedThumbColor = MaterialTheme.colorScheme.surface,
    uncheckedTrackColor = MaterialTheme.colorScheme.outline,
    uncheckedBorderColor = Color.Transparent,
)

/** 標題、說明與開關；整列都可以點。 */
@Composable
internal fun ToggleLine(title: String, detail: String?, checked: Boolean, onCheck: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(Hearth.BlockShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .toggleable(checked, role = Role.Switch, onValueChange = onCheck)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            HText(title, 16)
            if (detail != null) HText(detail, 13, weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(10.dp))
        Switch(checked, null, colors = hearthSwitchColors())
    }
}

@Composable
internal fun Back(language: AppLanguage, onClick: () -> Unit) =
    IconBlock(Icons.AutoMirrored.Filled.ArrowBack, language.pick("返回", "返回"), onClick)

internal fun manualSummaryModeLabel(mode: ManualSummaryMode, language: AppLanguage): String = when (mode) {
    ManualSummaryMode.UN_SUMMARIZED -> language.pick("壓縮未摘要的較早訊息", "压缩未摘要的较早消息")
    ManualSummaryMode.REBUILD_ALL -> language.pick("重新壓縮全部較早訊息", "重新压缩全部较早消息")
}

@Composable
internal fun LoadingOverlay(text: String) = Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
    val tone = inkTone()
    Tile(tone = tone, padding = PaddingValues(horizontal = 24.dp, vertical = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(28.dp), color = tone.content, strokeWidth = 4.dp)
            Spacer(Modifier.width(16.dp))
            HText(text, 18)
        }
    }
}

/** 空畫面：靠下的大字，讓下一步離拇指近一點。 */
@Composable
internal fun EmptyState(title: String, detail: String, modifier: Modifier = Modifier, icon: ImageVector? = null) =
    Box(modifier.appearLate().fillMaxSize().padding(Hearth.Edge), contentAlignment = Alignment.BottomCenter) {
        Tile(Modifier.fillMaxWidth(), iceTone(), padding = PaddingValues(24.dp)) {
            if (icon != null) {
                Icon(icon, null, Modifier.size(44.dp))
                Spacer(Modifier.height(28.dp))
            }
            HText(title, 30, weight = FontWeight.Black)
            Spacer(Modifier.height(8.dp))
            HText(detail, 16, weight = FontWeight.Medium)
        }
    }

@Composable
internal fun DeleteConfirmDialog(title: String, message: String, language: AppLanguage, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AppDialog(
        onDismissRequest = onDismiss,
        title = "$title？",
        icon = Icons.Default.Delete,
        confirmButton = { PrimaryAction(language.pick("刪除", "删除"), onConfirm, Modifier.fillMaxWidth(), danger = true) },
        dismissButton = { SecondaryAction(language.pick("取消", "取消"), onDismiss, Modifier.fillMaxWidth()) },
    ) { HText(message, 17, weight = FontWeight.Medium) }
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
        Box(Modifier.fillMaxSize().background(if (darkTheme) Color.Black.copy(alpha = 0.48f) else Color.White.copy(alpha = 0.54f)))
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
    BottomPanel(onDismiss) {
        PanelTitle(error.title, Icons.Default.Warning)
        Spacer(Modifier.height(14.dp))
        Column(
            Modifier.fillMaxWidth().weight(1f, fill = false).heightIn(max = 300.dp).verticalScroll(rememberScrollState()).padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SelectionContainer { HText(error.message, 15, weight = FontWeight.Normal) }
            HText(error.suggestion, 16)
        }
        Spacer(Modifier.height(18.dp))
        Column(verticalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
            if (error.kind == ErrorKind.CONTEXT_LENGTH && error.retryId != null) {
                PrimaryAction(language.pick("裁切較早訊息並重試", "裁切较早消息并重试"), onTrim, Modifier.fillMaxWidth())
                SecondaryAction(language.pick("建立新對話", "建立新对话"), onNew, Modifier.fillMaxWidth())
                SecondaryAction(language.pick("取消", "取消"), onDismiss, Modifier.fillMaxWidth())
            } else {
                PrimaryAction(when (error.kind) {
                    ErrorKind.MODEL_SELECTION -> language.pick("調整思考模式", "调整思考模式")
                    ErrorKind.CHAT_OPTIONS -> language.pick("調整回覆設定", "调整回复设置")
                    else -> language.pick("前往設定", "前往设置")
                }, onSettings, Modifier.fillMaxWidth())
                SecondaryAction(language.pick("關閉", "关闭"), onDismiss, Modifier.fillMaxWidth())
            }
        }
    }
}

/** 分頁首頁的大標題，數量直接用大字接在後面。 */
@Composable
internal fun LargeTitleHeader(title: String, countText: String? = null) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(start = Hearth.Edge + 4.dp, end = Hearth.Edge, top = 12.dp, bottom = 10.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        HText(title, 36, Modifier.semantics { heading() }, weight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
        if (countText != null) {
            Spacer(Modifier.width(10.dp))
            HText(countText, 16, Modifier.padding(bottom = 6.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

/** 段落標題與右側補充。 */
@Composable
internal fun SectionTitle(text: String, badge: String? = null) {
    Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 2.dp), verticalAlignment = Alignment.Bottom) {
        HText(text, 20, Modifier.weight(1f).semantics { heading() }, weight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground)
        badge?.let { HText(it, 14, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
internal fun RadioCard(selected: Boolean, title: String, subtitle: String?, subtitleMaxLines: Int = 2, onClick: () -> Unit) =
    ChoiceTile(selected, title, subtitle, Modifier.fillMaxWidth(), subtitleMaxLines = subtitleMaxLines, onClick = onClick)

@Composable
internal fun CheckCard(checked: Boolean, title: String, subtitle: String?, onClick: () -> Unit) =
    ChoiceTile(checked, title, subtitle, Modifier.fillMaxWidth(), multi = true, onClick = onClick)

/** 小標記。 */
@Composable
internal fun Tag(text: String, tone: Tone, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(10.dp)).background(tone.container).padding(horizontal = 9.dp, vertical = 4.dp)) {
        HText(text, 12, color = tone.content, maxLines = 1)
    }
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
