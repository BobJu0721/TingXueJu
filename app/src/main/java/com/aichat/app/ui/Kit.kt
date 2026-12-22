package com.aichat.app.ui

import androidx.compose.runtime.remember
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aichat.app.data.AppLanguage

/*
 * 全 App 共用的顯示元件。這裡只放外觀，不讀寫任何狀態或 ViewModel；
 * 要整體換風格時改這個檔案與 Glass.kt，各畫面不必各自重寫頂欄、卡片、輸入框與對話框。
 */

/** 懸浮導覽膠囊佔用的高度；沒有導覽時為 0，各根頁用它在底部留白。 */
internal val LocalFloatingBarInset = compositionLocalOf { 0.dp }

/** 子頁面頂欄：左側冰片返回鈕，標題靠左，背景直接透出氛圍底。 */
@Composable
internal fun PageTopBar(
    title: String,
    language: AppLanguage,
    onBack: () -> Unit,
    subtitle: String? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp).icePanel(CircleShape), contentAlignment = Alignment.Center) { Back(language, onBack) }
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (actions != null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), content = actions)
    }
}

/** 頂欄右側的圖示按鈕。 */
@Composable
internal fun BarAction(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        Modifier.size(48.dp).icePanel(CircleShape).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, description, modifier = Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
    }
}

/** 固定在頁面底部的主要動作區；鍵盤彈出時跟著上移。 */
@Composable
internal fun BottomActionBar(content: @Composable BoxScope.() -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .padding(horizontal = 20.dp, vertical = 12.dp),
        content = content,
    )
}

/** 拇指可及處的新增鈕。 */
@Composable
internal fun FloatingAdd(description: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier
            .size(60.dp)
            .yieldTo(source, 0.07f)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            .clickable(source, LocalIndication.current, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(Icons.Default.Add, description, Modifier.size(28.dp), tint = MaterialTheme.colorScheme.onPrimary) }
}

/** 列表項目的冰板容器。 */
@Composable
internal fun ItemCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(24.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.fillMaxWidth().icePanel(shape).then(
            if (onClick != null) Modifier.clippedCombinedClickable(shape, onClick, onLongClick) else Modifier,
        ),
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) { content() }
    }
}

/** 同一組冰板相疊時，只有整組的外緣是大圓角，中間留一道細縫。 */
internal fun stackedShape(index: Int, count: Int, outer: Dp = 24.dp, inner: Dp = 6.dp): Shape {
    val top = if (index == 0) outer else inner
    val bottom = if (index == count - 1) outer else inner
    return RoundedCornerShape(top, top, bottom, bottom)
}

/** 設定頁的一組內容：標題在板外，內容在同一片冰板上。 */
@Composable
internal fun IceGroup(title: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        title?.let { SettingHeading(it) }
        Column(
            Modifier.fillMaxWidth().icePanel().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content,
        )
    }
}

@Composable
internal fun appButtonShape(): Shape = RoundedCornerShape(26.dp)

@Composable
internal fun appFieldShape(): Shape = RoundedCornerShape(18.dp)

@Composable
internal fun appFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = icePanelColor(),
    unfocusedContainerColor = icePanelColor(),
    disabledContainerColor = icePanelColor(),
    errorContainerColor = icePanelColor(),
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
)

/** 全 App 統一的對話框：厚冰，近乎不透明以保證可讀。 */
@Composable
internal fun AppDialog(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(30.dp)
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = Modifier.border(1.dp, icePanelBorder(), shape),
        shape = shape,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        title = { ProvideTextStyle(MaterialTheme.typography.titleLarge) { title() } },
        text = text,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
    )
}

/** 欄位標題；右側可放一個切換用的文字按鈕。 */
@Composable
internal fun FieldLabel(label: String, required: Boolean = false, link: String? = null, onLink: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().heightIn(min = 34.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        if (required) Text("*", Modifier.padding(start = 3.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.weight(1f))
        link?.let {
            TextButton(onClick = onLink, modifier = Modifier.heightIn(min = 48.dp)) { Text(it, style = MaterialTheme.typography.labelMedium) }
        }
    }
}
