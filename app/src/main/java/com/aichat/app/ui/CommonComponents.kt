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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

@Composable internal fun Back(language: AppLanguage, onClick: () -> Unit) =
    IconKey(Icons.AutoMirrored.Filled.ArrowBack, language.pick("返回", "返回"), onClick)

/** 細線分隔。 */
@Composable internal fun Hairline(modifier: Modifier = Modifier) =
    Box(modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))

internal fun manualSummaryModeLabel(mode: ManualSummaryMode, language: AppLanguage): String = when (mode) {
    ManualSummaryMode.UN_SUMMARIZED -> language.pick("壓縮未摘要的較早訊息", "压缩未摘要的较早消息")
    ManualSummaryMode.REBUILD_ALL -> language.pick("重新壓縮全部較早訊息", "重新压缩全部较早消息")
}

/** 等待中：回紋帶壓在牌面頂端，不另外閃爍。 */
@Composable internal fun LoadingOverlay(text: String) = Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.width(IntrinsicSize.Max).plaque(scheme.surfaceContainer, scheme.outline, corner = 8.dp, width = 1.5.dp)) {
        Box(Modifier.fillMaxWidth().height(10.dp).fret(scheme.gilt, scheme.onGilt))
        Row(Modifier.padding(horizontal = 24.dp, vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 3.dp)
            Spacer(Modifier.width(14.dp))
            Block(text, 17)
        }
    }
}

/** 空白頁：四角角花，裡面只說現況與下一步。 */
@Composable internal fun EmptyState(title: String, detail: String, modifier: Modifier = Modifier) =
    Box(modifier.appearLate().fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(Modifier.fillMaxWidth().cornerFrets(MaterialTheme.colorScheme.outline, 18.dp).padding(horizontal = 24.dp, vertical = 30.dp)) {
            Block(title, 26)
            Spacer(Modifier.height(10.dp))
            ScrollRod(Modifier.width(120.dp))
            Spacer(Modifier.height(10.dp))
            Text(detail, fontSize = 15.sp, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

@Composable internal fun DeleteConfirmDialog(title: String, message: String, language: AppLanguage, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AppDialog(
        onDismissRequest = onDismiss,
        title = "$title？",
        text = { Text(message, fontSize = 16.sp, lineHeight = 25.sp, fontWeight = FontWeight.Medium) },
        confirmButton = { PrimaryAction(language.pick("刪除", "删除"), onConfirm, danger = true) },
        dismissButton = { QuietAction(language.pick("取消", "取消"), onDismiss) },
        danger = true,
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
        title = error.title,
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
    )
}

/** 主分頁的頁首：兩根銅鏈懸著一塊匾額，數量寫在右側。 */
@Composable
internal fun LargeTitleHeader(title: String, countText: String? = null) {
    val scheme = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(start = PageMargin, end = PageMargin, bottom = 10.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Box(
            Modifier
                .drawBehind {
                    val drop = BoardDrop.toPx() + 4.dp.toPx()
                    listOf(0.2f, 0.8f).forEach { at ->
                        // 往上多畫一截，讓銅鏈看起來從螢幕外垂下。
                        drawLine(Brass, Offset(size.width * at, -60.dp.toPx()), Offset(size.width * at, drop), 2.dp.toPx())
                    }
                }
                .padding(top = BoardDrop)
                .plaque(Color(0xFF221814), Brass, corner = 9.dp, width = 2.dp, inner = true)
                .padding(horizontal = 26.dp, vertical = 9.dp),
        ) { Block(title, 28, Modifier.semantics { heading() }, color = Color(0xFFE9C47A), maxLines = 1) }
        Spacer(Modifier.weight(1f))
        if (countText != null) Annot(countText, Modifier.padding(bottom = 8.dp), size = 15, color = scheme.onBackground)
    }
}

private val BoardDrop = 14.dp

/** 節標題：有順序時標卷次，否則以魚尾起頭；細線拉到頁邊。 */
@Composable
internal fun SectionTitle(text: String, badge: String? = null, modifier: Modifier = Modifier, index: Int? = null) {
    Row(modifier.fillMaxWidth().padding(top = 22.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        if (index != null) IndexBlock(indexLabel(index)) else FishTail()
        Spacer(Modifier.width(10.dp))
        Block(text, 18, Modifier.weight(1f, fill = false).semantics { heading() })
        Hairline(Modifier.widthIn(min = 12.dp).weight(1f).padding(horizontal = 12.dp))
        badge?.let { Annot(it, size = 13) }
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
