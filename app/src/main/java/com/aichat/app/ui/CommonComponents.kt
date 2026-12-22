package com.aichat.app.ui

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.Rect
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aichat.app.ui.theme.onSealFill
import com.aichat.app.ui.theme.sealFill
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.BookSerif
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

@Composable internal fun minimalSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = MaterialTheme.colorScheme.onSealFill,
    checkedTrackColor = MaterialTheme.colorScheme.sealFill,
    checkedBorderColor = MaterialTheme.colorScheme.sealFill,
    uncheckedThumbColor = MaterialTheme.colorScheme.outline,
    uncheckedTrackColor = Color.Transparent,
    uncheckedBorderColor = MaterialTheme.colorScheme.outline,
)

@Composable internal fun Back(language: AppLanguage, onClick: () -> Unit) = IconButton(onClick, Modifier.size(48.dp)) {
    Icon(Icons.AutoMirrored.Filled.ArrowBack, language.pick("返回", "返回"), tint = MaterialTheme.colorScheme.onBackground)
}

/** 細線分隔。 */
@Composable internal fun Hairline(modifier: Modifier = Modifier) =
    Box(modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))

internal fun manualSummaryModeLabel(mode: ManualSummaryMode, language: AppLanguage): String = when (mode) {
    ManualSummaryMode.UN_SUMMARIZED -> language.pick("壓縮未摘要的較早訊息", "压缩未摘要的较早消息")
    ManualSummaryMode.REBUILD_ALL -> language.pick("重新壓縮全部較早訊息", "重新压缩全部较早消息")
}

@Composable internal fun LoadingOverlay(text: String) = Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    Row(
        Modifier
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, MaterialTheme.colorScheme.outline)
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
        Spacer(Modifier.width(14.dp))
        Text(text, fontFamily = BookSerif, fontSize = 17.sp, color = MaterialTheme.colorScheme.onBackground)
    }
}

/** 空白頁：像一張還沒寫字的紙，只有一句題字與下一步。 */
@Composable internal fun EmptyState(title: String, detail: String, modifier: Modifier = Modifier) =
    Box(modifier.appearLate().fillMaxSize(), contentAlignment = Alignment.CenterStart) {
        Column(Modifier.padding(horizontal = PageMargin + 10.dp, vertical = 28.dp)) {
            Box(Modifier.width(28.dp).height(2.dp).background(MaterialTheme.colorScheme.primary))
            Spacer(Modifier.height(18.dp))
            Text(title, fontFamily = BookSerif, fontSize = 26.sp, lineHeight = 38.sp, fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(10.dp))
            Text(detail, fontSize = 15.sp, lineHeight = 26.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

@Composable internal fun DeleteConfirmDialog(title: String, message: String, language: AppLanguage, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AppDialog(
        onDismissRequest = onDismiss,
        title = { DialogTitle("$title？") },
        text = { Text(message, fontFamily = BookSerif, fontSize = 17.sp, lineHeight = 28.sp) },
        confirmButton = { PrimaryAction(language.pick("刪除", "删除"), onConfirm, danger = true) },
        dismissButton = { QuietAction(language.pick("取消", "取消"), onDismiss) },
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
    AppDialog(
        onDismissRequest = onDismiss,
        title = { DialogTitle(error.title) },
        text = {
            Column {
                Column(Modifier.weight(1f, fill = false).heightIn(max = 260.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SelectionContainer {
                        Text(error.message, fontSize = 15.sp, lineHeight = 25.sp)
                    }
                    Text(error.suggestion, fontSize = 15.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(18.dp))
                if (error.kind == ErrorKind.CONTEXT_LENGTH && error.retryId != null) {
                    PrimaryAction(language.pick("裁切較早訊息並重試", "裁切较早消息并重试"), onTrim, Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    SecondaryAction(language.pick("建立新對話", "建立新对话"), onNew, Modifier.fillMaxWidth())
                    QuietAction(language.pick("取消", "取消"), onDismiss, Modifier.fillMaxWidth())
                } else {
                    PrimaryAction(when (error.kind) {
                        ErrorKind.MODEL_SELECTION -> language.pick("調整思考模式", "调整思考模式")
                        ErrorKind.CHAT_OPTIONS -> language.pick("調整回覆設定", "调整回复设置")
                        else -> language.pick("前往設定", "前往设置")
                    }, onSettings, Modifier.fillMaxWidth())
                    QuietAction(language.pick("關閉", "关闭"), onDismiss, Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {},
    )
}

/** 主分頁的頁首：大字標題，數量放在標題後面的小字。動作一律在頁尾，拇指構得到。 */
@Composable
internal fun LargeTitleHeader(title: String, countText: String? = null) {
    Column(Modifier.fillMaxWidth().statusBarsPadding().padding(top = 22.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = PageMargin), verticalAlignment = Alignment.Bottom) {
            Text(title, Modifier.alignByBaseline().semantics { heading() }, fontFamily = BookSerif, fontSize = 34.sp, lineHeight = 46.sp,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
            if (countText != null) {
                Spacer(Modifier.width(12.dp))
                Text(countText, Modifier.alignByBaseline(), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
        Spacer(Modifier.height(12.dp))
        HeadRule()
    }
}

/** 節標題：襯線小標，右側細線拉到頁邊，可附註記。 */
@Composable
internal fun SectionTitle(text: String, badge: String? = null, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(top = 26.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, Modifier.semantics { heading() }, fontFamily = BookSerif, fontSize = 16.sp, lineHeight = 24.sp,
            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Hairline(Modifier.weight(1f).padding(horizontal = 12.dp))
        badge?.let { Text(it, fontSize = 13.sp, textAlign = TextAlign.End, color = MaterialTheme.colorScheme.onSurfaceVariant) }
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
