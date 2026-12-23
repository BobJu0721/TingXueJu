package com.aichat.app.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.SettingsViewModel
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.AppThemeId
import com.aichat.app.data.DisplayMode
import com.aichat.app.launcher.LauncherIconCatalog
import com.aichat.app.launcher.LauncherIconError
import com.aichat.app.launcher.LauncherIconSpec
import com.aichat.app.pick
import com.aichat.app.ui.design.AppThemeSpec
import com.aichat.app.ui.design.LocalThemeExtras
import com.aichat.app.ui.design.PreviewNavLayout
import com.aichat.app.ui.design.ThemePreviewPalette
import com.aichat.app.ui.design.ThemeRegistry

/**
 * Global personalization screen:
 * - Six UI themes (lightweight schematic previews, 2 columns / 1 column on narrow or large font)
 * - Display mode (Follow System / Light / Dark)
 * - Launcher icon picker (Original + 15 adaptive icons with confirmation dialog)
 *
 * Completely independent from per-chat background/opacity (`ChatAppearanceScreen`) and API settings.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PersonalizationScreen(
    viewModel: SettingsViewModel,
    language: AppLanguage,
    isDark: Boolean,
    onBack: () -> Unit,
) {
    val appearance by viewModel.appearance.collectAsStateWithLifecycle()
    val appearanceError by viewModel.appearanceError.collectAsStateWithLifecycle()
    val iconState by viewModel.launcherIconState.collectAsStateWithLifecycle()
    val extras = LocalThemeExtras.current
    val colors = MaterialTheme.colorScheme
    val fontScale = LocalDensity.current.fontScale

    var pendingIconConfirm by remember { mutableStateOf<LauncherIconSpec?>(null) }

    val chrome = com.aichat.app.ui.design.LocalAppTheme.current.pageChrome
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            chrome.PageTopBar(
                title = language.pick("外觀與個人化", "外观与个性化"),
                language = language,
                onBack = onBack,
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            if (appearanceError != null) {
                Surface(
                    shape = extras.tileShape,
                    color = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            appearanceError ?: "",
                            Modifier.weight(1f),
                            fontSize = 13.sp,
                        )
                        TextButton(onClick = viewModel::clearAppearanceError) {
                            Text(language.pick("關閉", "关闭"))
                        }
                    }
                }
            }

            // Section 1: Theme selector (6 themes)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(language.pick("介面主題", "界面主题"))
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val useSingleColumn = maxWidth < 330.dp || fontScale >= 1.5f
                    val themes = ThemeRegistry.all
                    if (useSingleColumn) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            themes.forEach { spec ->
                                ThemePreviewCard(
                                    spec = spec,
                                    dark = isDark,
                                    selected = appearance.themeId == spec.id,
                                    language = language,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        if (appearance.themeId != spec.id) {
                                            viewModel.selectTheme(spec.id)
                                        }
                                    },
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            themes.chunked(2).forEach { pair ->
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    pair.forEach { spec ->
                                        ThemePreviewCard(
                                            spec = spec,
                                            dark = isDark,
                                            selected = appearance.themeId == spec.id,
                                            language = language,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                if (appearance.themeId != spec.id) {
                                                    viewModel.selectTheme(spec.id)
                                                }
                                            },
                                        )
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Display mode (System / Light / Dark)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(language.pick("顯示模式", "显示模式"))
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val modes = listOf(
                        DisplayMode.SYSTEM to language.pick("跟隨系統", "跟随系统"),
                        DisplayMode.LIGHT to language.pick("淺色", "浅色"),
                        DisplayMode.DARK to language.pick("深色", "深色"),
                    )
                    modes.forEach { (mode, label) ->
                        val isSelected = appearance.displayMode == mode
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("display-mode-${mode.id}")
                                .semantics { selected = isSelected },
                            shape = extras.buttonShape,
                            color = if (isSelected) extras.accentFill else colors.surface,
                            contentColor = if (isSelected) extras.onAccentFill else colors.onSurface,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) extras.accentFill else colors.outlineVariant,
                            ),
                            onClick = {
                                if (!isSelected) viewModel.selectDisplayMode(mode)
                            },
                        ) {
                            Row(
                                Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Default.Check, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Section 3: Launcher Icon grid (Original + 15 new icons)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        SectionTitle(language.pick("App 圖標", "App 图标"))
                    }
                    if (iconState.isSwitching || iconState.isLoading) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else if (iconState.error != null) {
                        TextButton(onClick = viewModel::reconcileLauncherIcon) {
                            Icon(Icons.Default.Refresh, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(language.pick("重試核對", "重试核对"), fontSize = 12.sp)
                        }
                    }
                }
                iconState.error?.let { err ->
                    Surface(
                        shape = extras.tileShape,
                        color = colors.errorContainer,
                        contentColor = colors.onErrorContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            formatIconError(err, language),
                            Modifier.padding(12.dp),
                            fontSize = 13.sp,
                        )
                    }
                }
                if (iconState.pendingPreferenceSync) {
                    Text(
                        language.pick("系統圖標已切換，偏好紀錄將於下次讀取時自動補齊。", "系统图标已切换，偏好记录将于下次读取时自动补齐。"),
                        fontSize = 12.sp,
                        color = colors.onSurfaceVariant,
                    )
                }
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val columns = when {
                        maxWidth < 300.dp || fontScale >= 1.8f -> 2
                        maxWidth < 420.dp -> 3
                        else -> 4
                    }
                    val icons = LauncherIconCatalog.all
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        icons.chunked(columns).forEach { rowIcons ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                rowIcons.forEach { spec ->
                                    val isSelected = iconState.activeId == spec.id
                                    LauncherIconCell(
                                        spec = spec,
                                        selected = isSelected,
                                        enabled = !iconState.isSwitching,
                                        language = language,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            if (!isSelected && !iconState.isSwitching) {
                                                pendingIconConfirm = spec
                                            }
                                        },
                                    )
                                }
                                repeat(columns - rowIcons.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
                Text(
                    language.pick(
                        "圖標與介面主題彼此獨立。桌面可能需要一點時間更新，部分桌面可能需要重新加入捷徑。",
                        "图标与界面主题彼此独立。桌面可能需要一点时间更新，部分桌面可能需要重新加入快捷方式。",
                    ),
                    fontSize = 12.sp,
                    color = colors.onSurfaceVariant,
                    lineHeight = 18.sp,
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }

    pendingIconConfirm?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingIconConfirm = null },
            shape = extras.dialogShape,
            containerColor = colors.surface,
            title = {
                Text(
                    language.pick("切換 App 圖標", "切换 App 图标"),
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AdaptiveIconPreview(
                        spec = target,
                        modifier = Modifier.size(72.dp).clip(RoundedCornerShape(18.dp)),
                    )
                    Text(
                        language.pick(
                            "確定要切換為「${target.label(language)}」？\n桌面可能需要一點時間更新，部分桌面可能需要重新加入捷徑。",
                            "确定要切换为「${target.label(language)}」？\n桌面可能需要一点时间更新，部分桌面可能需要重新加入快捷方式。",
                        ),
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingIconConfirm = null
                        viewModel.selectLauncherIcon(target.id)
                    },
                    shape = extras.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extras.accentFill,
                        contentColor = extras.onAccentFill,
                    ),
                ) {
                    Text(language.pick("確認切換", "确认切换"), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingIconConfirm = null }) {
                    Text(language.pick("取消", "取消"))
                }
            },
        )
    }
}

@Composable
private fun ThemePreviewCard(
    spec: AppThemeSpec,
    dark: Boolean,
    selected: Boolean,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = remember(spec.id, dark) { spec.previewPalette(dark) }
    val colors = MaterialTheme.colorScheme
    val extras = LocalThemeExtras.current
    Surface(
        modifier = modifier
            .testTag("theme-card-${spec.id.id}")
            .semantics { this.selected = selected },
        shape = extras.tileShape,
        color = colors.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) colors.primary else colors.outlineVariant,
        ),
        onClick = onClick,
    ) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SchematicThemeThumbnail(
                palette = palette,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(0.5.dp, colors.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(8.dp)),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        spec.name(language),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        spec.description(language),
                        fontSize = 11.sp,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 14.sp,
                    )
                }
                if (selected) {
                    Spacer(Modifier.width(4.dp))
                    Box(
                        Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = language.pick("已選用", "已选用"),
                            modifier = Modifier.size(14.dp),
                            tint = colors.onPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SchematicThemeThumbnail(
    palette: ThemePreviewPalette,
    modifier: Modifier = Modifier,
) {
    when (palette.navLayout) {
        PreviewNavLayout.LEFT_SPINE -> {
            // 雪箋：左側書脊 + 梅紅書籤 + 卷首標題 + 細線目錄
            Row(modifier.background(palette.background)) {
                Box(Modifier.width(14.dp).fillMaxHeight().background(palette.surface)) {
                    Box(Modifier.align(Alignment.CenterEnd).width(3.dp).height(18.dp).background(palette.primary))
                }
                Column(
                    Modifier.weight(1f).fillMaxHeight().padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(Modifier.fillMaxWidth(0.72f).height(9.dp).background(palette.ink.copy(alpha = 0.85f)))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(palette.ink.copy(alpha = 0.25f)))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.fillMaxWidth(0.45f).height(5.dp).background(palette.ink.copy(alpha = 0.55f)))
                        Box(Modifier.weight(1f).height(1.dp).background(palette.ink.copy(alpha = 0.2f)))
                        Box(Modifier.width(14.dp).height(4.dp).background(palette.primary.copy(alpha = 0.65f)))
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.fillMaxWidth(0.55f).height(5.dp).background(palette.ink.copy(alpha = 0.55f)))
                        Box(Modifier.weight(1f).height(1.dp).background(palette.ink.copy(alpha = 0.2f)))
                        Box(Modifier.width(14.dp).height(4.dp).background(palette.ink.copy(alpha = 0.25f)))
                    }
                }
            }
        }
        PreviewNavLayout.BOTTOM_DOCK_PLUS -> {
            // 爐邊：最新大磚 + 雙欄色磚 + 中央凸起新增鈕
            Column(modifier.background(palette.background)) {
                Column(
                    Modifier.weight(1f).fillMaxWidth().padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(Modifier.fillMaxWidth().height(26.dp).clip(RoundedCornerShape(6.dp)).background(palette.primary))
                    Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(palette.accent))
                        Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(palette.surface))
                    }
                }
                Row(
                    Modifier.fillMaxWidth().height(16.dp).background(palette.navSurface),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(12.dp).clip(RoundedCornerShape(4.dp)).background(palette.primary))
                }
            }
        }
        PreviewNavLayout.FLOATING_PILL -> {
            // 冰鏡：大海報 + 露出下一張 + 底部懸浮玻璃膠囊
            Box(modifier.background(palette.background)) {
                Row(
                    Modifier.fillMaxSize().padding(start = 8.dp, top = 8.dp, bottom = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(8.dp))
                            .background(palette.accent.copy(alpha = 0.72f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(8.dp)),
                    )
                    Box(
                        Modifier.width(18.dp).fillMaxHeight().clip(RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp))
                            .background(palette.primary.copy(alpha = 0.45f)),
                    )
                }
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 5.dp)
                        .fillMaxWidth(0.7f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(palette.navSurface)
                        .border(0.75.dp, palette.primary.copy(alpha = 0.7f), RoundedCornerShape(99.dp)),
                )
            }
        }
        PreviewNavLayout.SWORD_DECK -> {
            // 劍閣：攤開書本 + 三冊一層書架 + 底部橫放長劍
            Column(modifier.background(palette.background)) {
                Column(
                    Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(Modifier.fillMaxWidth().height(22.dp).background(palette.surface).border(0.5.dp, palette.primary.copy(alpha = 0.6f))) {
                        Box(Modifier.weight(1f).fillMaxHeight())
                        Box(Modifier.width(1.dp).fillMaxHeight().background(palette.primary.copy(alpha = 0.4f)))
                        Box(Modifier.weight(1f).fillMaxHeight())
                    }
                    Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.weight(1f).fillMaxHeight().background(Color(0xFF27475E)))
                        Box(Modifier.weight(1f).fillMaxHeight().background(Color(0xFF35594A)))
                        Box(Modifier.weight(1f).fillMaxHeight().background(Color(0xFF7B4727)))
                    }
                    Box(Modifier.fillMaxWidth().height(4.dp).background(palette.navSurface))
                }
                Row(
                    Modifier.fillMaxWidth().height(13.dp).background(palette.navSurface).padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.width(13.dp).height(7.dp).background(palette.primary))
                    Box(Modifier.weight(1f).height(5.dp).background(palette.accent.copy(alpha = 0.75f)))
                }
            }
        }
        PreviewNavLayout.TOP_OR_BOTTOM_DECK -> {
            // 霓虹：切角任務卡 + 編號列表 + 酸黃分段底欄
            Column(modifier.background(palette.background)) {
                Column(
                    Modifier.weight(1f).fillMaxWidth().padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(Modifier.fillMaxWidth().height(22.dp).background(palette.surface).border(0.75.dp, palette.accent)) {
                        Box(Modifier.width(18.dp).height(6.dp).background(palette.primary))
                    }
                    repeat(2) {
                        Row(Modifier.fillMaxWidth().height(10.dp).background(palette.surface), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.width(3.dp).fillMaxHeight().background(palette.accent))
                            Box(Modifier.padding(start = 4.dp).fillMaxWidth(0.6f).height(4.dp).background(palette.ink.copy(alpha = 0.55f)))
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().height(13.dp).background(palette.navSurface).padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Box(Modifier.weight(1f).fillMaxHeight().background(palette.primary))
                    Box(Modifier.weight(1f).fillMaxHeight().background(palette.surface))
                    Box(Modifier.weight(1f).fillMaxHeight().background(palette.surface))
                }
            }
        }
        PreviewNavLayout.BOTTOM_BAR -> {
            // 原版：經典左右氣泡 + 底部導覽列
            Column(modifier.background(palette.background)) {
                Column(
                    Modifier.weight(1f).fillMaxWidth().padding(8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(Modifier.fillMaxWidth(0.62f).height(14.dp).clip(RoundedCornerShape(7.dp)).background(palette.aiMsg))
                    Box(Modifier.align(Alignment.End).fillMaxWidth(0.55f).height(14.dp).clip(RoundedCornerShape(7.dp)).background(palette.userMsg))
                    Box(Modifier.fillMaxWidth(0.72f).height(10.dp).clip(RoundedCornerShape(5.dp)).background(palette.surface))
                }
                Box(Modifier.fillMaxWidth().height(13.dp).background(palette.navSurface)) {
                    Box(Modifier.align(Alignment.CenterStart).padding(start = 12.dp).size(6.dp).clip(CircleShape).background(palette.primary))
                }
            }
        }
    }
}

@Composable
private fun LauncherIconCell(
    spec: LauncherIconSpec,
    selected: Boolean,
    enabled: Boolean,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalThemeExtras.current
    Surface(
        modifier = modifier
            .testTag("icon-cell-${spec.id}")
            .semantics { this.selected = selected; },
        shape = extras.tileShape,
        color = if (selected) colors.primaryContainer.copy(alpha = 0.55f) else colors.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) colors.primary else colors.outlineVariant,
        ),
        enabled = enabled,
        onClick = onClick,
    ) {
        Column(
            Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                AdaptiveIconPreview(
                    spec = spec,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)),
                )
                if (selected) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Check, null, Modifier.size(12.dp), tint = colors.onPrimary)
                    }
                }
            }
            Text(
                spec.label(language),
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 15.sp,
            )
        }
    }
}

/**
 * Renders Android `<adaptive-icon>` safely into a cached bitmap since Compose's
 * `painterResource` cannot directly decode `AdaptiveIconDrawable` XMLs.
 */
@Composable
private fun AdaptiveIconPreview(
    spec: LauncherIconSpec,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val bitmap = remember(spec.id, spec.iconRes) {
        runCatching {
            val drawable = ContextCompat.getDrawable(context, spec.iconRes) ?: return@runCatching null
            val size = 144
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            drawable.setBounds(0, 0, size, size)
            drawable.draw(canvas)
            bmp.asImageBitmap()
        }.getOrNull()
    }
    if (bitmap != null) {
        Image(bitmap = bitmap, contentDescription = null, modifier = modifier)
    } else {
        Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant))
    }
}

private fun formatIconError(error: LauncherIconError, language: AppLanguage): String = when (error) {
    LauncherIconError.UnknownIcon -> language.pick("未知的圖標選項", "未知的图标选项")
    LauncherIconError.AliasMissing -> language.pick("找不到對應的桌面入口", "找不到对应的桌面入口")
    is LauncherIconError.QueryFailed -> language.pick("無法讀取桌面圖標狀態，請重試。", "无法读取桌面图标状态，请重试。")
    is LauncherIconError.EnableFailed -> language.pick("切換失敗，已保留原本圖標。", "切换失败，已保留原本图标。")
    is LauncherIconError.PartialSwitchRolledBack -> language.pick("切換未完成，已還原原本圖標。", "切换未完成，已还原原本图标。")
    is LauncherIconError.PendingRecovery -> language.pick("偵測到桌面入口狀態異常，請重試核對。", "检测到桌面入口状态异常，请重试核对。")
    is LauncherIconError.PreferenceSyncFailed -> language.pick("圖標已切換，但偏好紀錄寫入失敗。", "图标已切换，但偏好记录写入失败。")
}
