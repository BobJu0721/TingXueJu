package com.aichat.app.ui.themes.nihong

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aichat.app.Screen
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.AppThemeId
import com.aichat.app.data.ConversationEntity
import com.aichat.app.data.ProfileEntity
import com.aichat.app.data.ProfileType
import com.aichat.app.pick
import com.aichat.app.ui.chat.MenuEntryUi
import com.aichat.app.ui.chat.MessageActionPlan
import com.aichat.app.ui.chat.SettingsEntryUi
import com.aichat.app.ui.design.ActionMenuRenderer
import com.aichat.app.ui.design.AppThemeSpec
import com.aichat.app.ui.design.ChatPageEvents
import com.aichat.app.ui.design.ChatPageRenderer
import com.aichat.app.ui.design.ChatPageUi
import com.aichat.app.ui.design.ChatRowStyle
import com.aichat.app.ui.design.ConversationsLayoutRenderer
import com.aichat.app.ui.design.LibraryLayoutRenderer
import com.aichat.app.ui.design.LocalThemeExtras
import com.aichat.app.ui.design.MessageActionsRenderer
import com.aichat.app.ui.design.MessageFrameRenderer
import com.aichat.app.ui.design.MessageVisuals
import com.aichat.app.ui.design.PreviewNavLayout
import com.aichat.app.ui.design.ProfilesLayoutRenderer
import com.aichat.app.ui.design.RootNavigationRenderer
import com.aichat.app.ui.design.SettingsLayoutRenderer
import com.aichat.app.ui.design.ThemeExtras
import com.aichat.app.ui.design.ThemePageChrome
import com.aichat.app.ui.design.ThemePreviewPalette
import com.aichat.app.ui.relativeTimeLabel

private val PageMargin = 16.dp
private val Acid = Color(0xFFF5E400)
private val OnAcid = Color(0xFF0A0D0E)
private val SeedColors = listOf(
    Color(0xFF28E0E0), Color(0xFFF5E400), Color(0xFFFF5C8A), Color(0xFF6EF7A5), Color(0xFF6EA8FF), Color(0xFFFFA94D),
)

private fun seedColor(seed: String): Color {
    var h = seed.hashCode()
    h = (h xor (h ushr 16)) * 0x45d9f3b
    return SeedColors[Math.floorMod(h, SeedColors.size)]
}

private fun idxLabel(index: Int): String = (index + 1).toString().padStart(2, '0')

object NihongThemeSpec : AppThemeSpec {
    override val id = AppThemeId.NIHONG
    override val nameTraditional = "霓虹"
    override val nameSimplified = "霓虹"
    override val descriptionTraditional = "切角終端介面、任務板列表、識別證角色與掃描線"
    override val descriptionSimplified = "切角终端界面、任务板列表、识别证角色与扫描线"

    override fun colorScheme(dark: Boolean): ColorScheme = neonColorScheme(dark)
    override val typography: Typography = NeonTypography
    override val shapes: Shapes = NeonShapes

    override fun extras(dark: Boolean): ThemeExtras {
        val scheme = neonColorScheme(dark)
        return ThemeExtras(
            isDark = dark,
            barColor = scheme.surface,
            userBubbleColor = scheme.surfaceVariant,
            userBubbleContentColor = scheme.onBackground,
            aiBubbleColor = scheme.surfaceContainer,
            aiBubbleContentColor = scheme.onBackground,
            noteCardColor = scheme.surfaceVariant,
            accentFill = Acid,
            onAccentFill = OnAcid,
            markColor = if (dark) Acid else scheme.onBackground,
            cardShape = CutCornerShape(topEnd = 16.dp),
            tileShape = CutCornerShape(topEnd = 10.dp),
            buttonShape = CutCornerShape(topEnd = 10.dp, bottomStart = 10.dp),
            fieldShape = CutCornerShape(topEnd = 8.dp),
            dialogShape = CutCornerShape(topEnd = 18.dp),
            userBubbleShape = CutCornerShape(topEnd = 12.dp),
            aiBubbleShape = CutCornerShape(bottomEnd = 12.dp),
            metaFontFamily = FontFamily.Monospace,
            showChatAvatars = false,
            useBorderedCards = true,
            hasTerminalScanlines = true,
            hasCornerNotches = true,
            pageHorizontalPadding = PageMargin,
            cardSpacing = 8.dp,
        )
    }

    override fun previewPalette(dark: Boolean): ThemePreviewPalette {
        val scheme = neonColorScheme(dark)
        return ThemePreviewPalette(
            background = scheme.background,
            surface = scheme.surface,
            navSurface = scheme.surface,
            primary = Acid,
            accent = scheme.primary,
            ink = scheme.onBackground,
            userMsg = scheme.surfaceVariant,
            aiMsg = scheme.surface,
            navLayout = PreviewNavLayout.TOP_OR_BOTTOM_DECK,
        )
    }

    override val rootNavigationRenderer: RootNavigationRenderer = NihongDeckNavigationRenderer
    override val messageFrameRenderer: MessageFrameRenderer = NihongTerminalMessageFrameRenderer
    override val messageActionsRenderer: MessageActionsRenderer = NihongMessageActionsRenderer
    override val actionMenuRenderer: ActionMenuRenderer = NihongMenuRenderer
    override val creativeMenuRenderer: ActionMenuRenderer = NihongMenuRenderer
    override val conversationsLayoutRenderer: ConversationsLayoutRenderer = NihongTaskBoardConversationsRenderer
    override val profilesLayoutRenderer: ProfilesLayoutRenderer = NihongIdCardProfilesRenderer
    override val libraryLayoutRenderer: LibraryLayoutRenderer = NihongDataSlotLibraryRenderer
    override val settingsLayoutRenderer: SettingsLayoutRenderer = NihongSettingsRenderer
    override val chatPageRenderer: ChatPageRenderer = NihongChatPageRenderer
    override val pageChrome: ThemePageChrome = NihongPageChrome

    @Composable
    override fun RootBackdrop(modifier: Modifier) {
        val isDark = LocalThemeExtras.current.isDark
        val scanColor = if (isDark) Color.White.copy(alpha = 0.03f) else Color.Black.copy(alpha = 0.025f)
        Box(
            modifier.drawBehind {
                var y = 0f
                val step = 4.dp.toPx()
                while (y < size.height) {
                    drawLine(scanColor, Offset(0f, y), Offset(size.width, y), 1f)
                    y += step
                }
            },
        )
    }
}

private fun Modifier.cutPanel(
    fill: Color,
    line: Color = Color.Transparent,
    cut: Dp = 18.dp,
    strip: Color? = null,
    strokeWidth: Dp = 1.dp,
): Modifier = drawWithCache {
    val c = cut.toPx().coerceAtMost(size.minDimension / 2)
    val path = Path().apply {
        moveTo(0f, 0f)
        lineTo(size.width - c, 0f)
        lineTo(size.width, c)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    val stroke = strokeWidth.toPx()
    onDrawBehind {
        drawPath(path, fill)
        if (strip != null) {
            drawRect(strip, Offset.Zero, Size(5.dp.toPx(), size.height))
        }
        if (line != Color.Transparent) {
            drawPath(path, line, style = Stroke(stroke))
        }
    }
}

private fun Modifier.hazardBand(stripe: Color, base: Color): Modifier = drawBehind {
    drawRect(base)
    clipRect {
        val w = 8.dp.toPx()
        var x = -size.height
        while (x < size.width + size.height) {
            drawLine(stripe, Offset(x, size.height), Offset(x + size.height, 0f), w * 0.55f)
            x += w * 1.4f
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CutPanel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    cut: Dp = 16.dp,
    fill: Color = MaterialTheme.colorScheme.surfaceContainer,
    line: Color = MaterialTheme.colorScheme.outlineVariant,
    strip: Color? = null,
    padding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .cutPanel(fill, line, cut, strip)
            .then(if (onClick != null) Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick) else Modifier)
            .padding(padding),
        content = content,
    )
}

@Composable
private fun TickRule(modifier: Modifier = Modifier, lead: Dp = 0.dp) {
    val line = MaterialTheme.colorScheme.outline
    Box(
        modifier.fillMaxWidth().height(8.dp).drawBehind {
            val y = size.height / 2
            drawLine(line.copy(alpha = 0.55f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
            var x = lead.toPx()
            while (x < size.width) {
                val tall = ((x / 12.dp.toPx()).toInt() % 4 == 0)
                drawLine(line, Offset(x, y - if (tall) 4.dp.toPx() else 2.dp.toPx()), Offset(x, y + if (tall) 4.dp.toPx() else 2.dp.toPx()), 1.dp.toPx())
                x += 12.dp.toPx()
            }
        },
    )
}

@Composable
private fun Port(modifier: Modifier = Modifier, width: Dp = 26.dp) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier.width(width).drawBehind {
            drawRect(scheme.surfaceVariant)
            val bar = 3.dp.toPx()
            val gap = 5.dp.toPx()
            val pad = size.width * 0.26f
            var y = gap * 2
            while (y + bar < size.height - gap * 1.5f) {
                drawRect(scheme.outline, Offset(pad, y), Size(size.width - pad * 2, bar))
                y += bar + gap
            }
        },
    )
}

@Composable
private fun NeonMono(
    text: String,
    modifier: Modifier = Modifier,
    size: Int = 12,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    weight: FontWeight = FontWeight.Normal,
    maxLines: Int = 1,
) = Text(text, modifier, fontFamily = FontFamily.Monospace, fontSize = size.sp, color = color, fontWeight = weight, maxLines = maxLines, overflow = TextOverflow.Ellipsis)

@Composable
private fun NeonHeader(title: String, countText: String? = null) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().background(scheme.background).statusBarsPadding().padding(start = PageMargin, end = PageMargin, top = 16.dp, bottom = 6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Text(
                title,
                Modifier.weight(1f).semantics { heading() },
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = scheme.onBackground,
                maxLines = 1,
            )
            if (!countText.isNullOrBlank()) NeonMono(countText, size = 12, color = scheme.primary, weight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        TickRule()
    }
}

private object NihongMenuRenderer : ActionMenuRenderer {
    @Composable
    override fun Render(expanded: Boolean, entries: List<MenuEntryUi>, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
        val scheme = MaterialTheme.colorScheme
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismiss,
            shape = CutCornerShape(topEnd = 10.dp),
            containerColor = scheme.surfaceContainer,
            border = BorderStroke(1.dp, scheme.outline),
        ) {
            entries.forEach { entry ->
                val color = if (entry.destructive) scheme.error else scheme.onSurface
                DropdownMenuItem(
                    text = { Text(entry.label, fontFamily = FontFamily.Monospace, fontSize = 14.sp, fontWeight = FontWeight.Bold) },
                    enabled = entry.enabled,
                    leadingIcon = entry.icon?.let { { Icon(it, null, Modifier.size(18.dp)) } },
                    colors = MenuDefaults.itemColors(textColor = color, leadingIconColor = if (entry.destructive) color else scheme.primary),
                    onClick = {
                        onDismiss()
                        onSelect(entry.id)
                    },
                )
            }
        }
    }
}

private object NihongDeckNavigationRenderer : RootNavigationRenderer {
    @Composable
    override fun Render(
        selected: Screen,
        roots: List<Screen>,
        language: AppLanguage,
        pagerPosition: () -> Float,
        onSelect: (Screen) -> Unit,
        onNewChat: () -> Unit,
        content: @Composable (PaddingValues) -> Unit,
    ) {
        val scheme = MaterialTheme.colorScheme
        Scaffold(
            contentWindowInsets = WindowInsets(0.dp),
            containerColor = Color.Transparent,
            bottomBar = {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(scheme.background)
                        .navigationBarsPadding()
                        .padding(horizontal = PageMargin, vertical = 10.dp),
                ) {
                    BoxWithConstraints(
                        Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .cutPanel(scheme.surfaceContainer, scheme.outline, cut = 14.dp),
                    ) {
                        val segWidth = maxWidth / roots.size.coerceAtLeast(1)
                        val pos = pagerPosition().coerceIn(0f, (roots.size - 1).coerceAtLeast(0).toFloat())
                        Box(
                            Modifier
                                .offset(x = segWidth * pos)
                                .width(segWidth)
                                .fillMaxHeight()
                                .padding(4.dp)
                                .background(Acid),
                        )
                        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                            roots.forEachIndexed { idx, root ->
                                val on = root == selected
                                val label = when (root) {
                                    Screen.CONVERSATIONS -> language.pick("對話", "对话")
                                    Screen.CHARACTERS -> language.pick("角色", "角色")
                                    Screen.LIBRARY -> language.pick("資料", "资料")
                                    else -> language.pick("設定", "设置")
                                }
                                Box(
                                    Modifier.weight(1f).fillMaxHeight().selectable(on, role = Role.Tab) { onSelect(root) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        "${idxLabel(idx)} $label",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (on) OnAcid else scheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            content = content,
        )
    }
}

private object NihongTaskBoardConversationsRenderer : ConversationsLayoutRenderer {
    @Composable
    override fun Render(
        conversations: List<ConversationEntity>,
        language: AppLanguage,
        onNewChat: () -> Unit,
        onOpenConversation: (String) -> Unit,
        onRequestDelete: (ConversationEntity) -> Unit,
    ) {
        val scheme = MaterialTheme.colorScheme
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                NeonHeader(
                    language.pick("對話", "对话"),
                    if (conversations.isEmpty()) null else "[${conversations.size}]",
                )
            },
            bottomBar = {
                NihongPageChrome.BottomActionBar {
                    NihongPageChrome.PrimaryButton(
                        language.pick("新增對話", "新增对话"), onNewChat, Modifier.fillMaxWidth(), icon = Icons.Default.Add,
                    )
                }
            },
        ) { padding ->
            if (conversations.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(padding).padding(28.dp), contentAlignment = Alignment.Center) {
                    CutPanel(cut = 20.dp, line = scheme.outline) {
                        Text(language.pick("尚無對話記錄", "尚无对话记录"), fontSize = 20.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(6.dp))
                        NeonMono(language.pick("按下方「新增對話」開始，或先到「角色」挑一位角色。", "按下方「新增对话」开始，或先到「角色」挑一位角色。"), size = 12, maxLines = 3)
                    }
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(start = PageMargin, end = PageMargin, top = 14.dp, bottom = 24.dp),
                ) {
                    itemsIndexed(conversations, key = { _, it -> it.id }) { index, conversation ->
                        if (index == 0) {
                            CutPanel(
                                onClick = { onOpenConversation(conversation.id) },
                                onLongClick = { onRequestDelete(conversation) },
                                cut = 28.dp,
                                line = scheme.outline,
                                padding = PaddingValues(0.dp),
                            ) {
                                Row(Modifier.fillMaxWidth().padding(end = 36.dp), verticalAlignment = Alignment.CenterVertically) {
                                    NihongPageChrome.Tag(language.pick("繼續", "继续"), filled = true)
                                    Spacer(Modifier.width(12.dp))
                                    NeonMono(relativeTimeLabel(conversation.updatedAt))
                                }
                                Text(
                                    conversation.title,
                                    Modifier.padding(start = 18.dp, end = 22.dp, top = 22.dp, bottom = 26.dp),
                                    fontSize = 27.sp,
                                    lineHeight = 35.sp,
                                    fontWeight = FontWeight.Black,
                                    color = scheme.onBackground,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                TickRule(lead = 64.dp)
                                Spacer(Modifier.height(6.dp))
                            }
                            Spacer(Modifier.height(14.dp))
                        } else {
                            val isDark = scheme.background.luminance() < 0.5f
                            @OptIn(ExperimentalFoundationApi::class)
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 3.dp)
                                    .height(IntrinsicSize.Min)
                                    .background(scheme.surfaceContainer)
                                    .combinedClickable(
                                        onClick = { onOpenConversation(conversation.id) },
                                        onLongClick = { onRequestDelete(conversation) },
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(Modifier.width(7.dp).fillMaxHeight().background(if (isDark) seedColor(conversation.id) else scheme.onBackground))
                                NeonMono(idxLabel(index), Modifier.padding(start = 12.dp).widthIn(min = 26.dp), size = 13)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    conversation.title,
                                    Modifier.weight(1f).padding(vertical = 15.dp),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onBackground,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.width(10.dp))
                                NeonMono(relativeTimeLabel(conversation.updatedAt), Modifier.padding(end = 12.dp), size = 11)
                            }
                        }
                    }
                    item(key = "hint") {
                        NeonMono(language.pick("點擊開啟對話，長按刪除", "点击开启对话，长按删除"), Modifier.padding(vertical = 16.dp), size = 12)
                    }
                }
            }
        }
    }
}

private object NihongIdCardProfilesRenderer : ProfilesLayoutRenderer {
    @Composable
    override fun Render(
        profiles: List<ProfileEntity>,
        type: ProfileType,
        language: AppLanguage,
        onImport: () -> Unit,
        onAdd: () -> Unit,
        onEdit: (ProfileEntity) -> Unit,
        onStartChat: (String) -> Unit,
        onRequestDelete: (ProfileEntity) -> Unit,
    ) {
        val isCharacter = type == ProfileType.CHARACTER
        val title = if (isCharacter) language.pick("角色", "角色") else "Persona"
        val countLabel = if (isCharacter) "[${profiles.size}]" else "[${profiles.size}]"
        val scheme = MaterialTheme.colorScheme
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { NeonHeader(title, if (profiles.isEmpty()) null else countLabel) },
            bottomBar = {
                NihongPageChrome.BottomActionBar {
                    NihongPageChrome.SecondaryButton(language.pick("匯入文件", "导入文件"), onImport, Modifier.weight(1f))
                    NihongPageChrome.PrimaryButton(language.pick("新增$title", "新增$title"), onAdd, Modifier.weight(1f))
                }
            },
        ) { padding ->
            if (profiles.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(padding).padding(28.dp), contentAlignment = Alignment.Center) {
                    CutPanel(cut = 18.dp, line = scheme.outline) {
                        Text(language.pick("還沒有$title", "还没有$title"), fontSize = 19.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(6.dp))
                        NeonMono(language.pick("支援匯入 TXT / JSON / DOCX 角色卡", "支援导入 TXT / JSON / DOCX 角色卡"), maxLines = 2)
                    }
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(start = PageMargin, end = PageMargin, top = 14.dp, bottom = 24.dp),
                ) {
                    itemsIndexed(profiles, key = { _, it -> it.id }) { index, profile ->
                        if (isCharacter) {
                            CutPanel(
                                modifier = Modifier.padding(bottom = 12.dp),
                                onClick = { onEdit(profile) },
                                onLongClick = { onRequestDelete(profile) },
                                cut = 22.dp,
                                line = scheme.outline,
                                padding = PaddingValues(0.dp),
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().background(scheme.surfaceVariant).padding(start = 14.dp, end = 32.dp, top = 5.dp, bottom = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    NeonMono("ID-${idxLabel(index)}", color = scheme.onBackground, weight = FontWeight.Bold)
                                    Spacer(Modifier.width(10.dp))
                                    Box(Modifier.weight(1f).height(1.dp).background(scheme.outline))
                                }
                                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier.size(64.dp).background(seedColor(profile.id)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(profile.name.trim().take(1).ifEmpty { "?" }, fontSize = 28.sp, fontWeight = FontWeight.Black, color = OnAcid)
                                    }
                                    Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                                        Text(profile.name, fontSize = 19.sp, fontWeight = FontWeight.Black, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        if (profile.summary.isNotBlank()) {
                                            Spacer(Modifier.height(3.dp))
                                            Text(profile.summary, fontSize = 13.sp, lineHeight = 19.sp, color = scheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    NihongPageChrome.SecondaryButton(language.pick("聊天", "聊天"), { onStartChat(profile.id) })
                                }
                            }
                        } else {
                            NihongPersonaSlot(profile, index, { onEdit(profile) }, { onRequestDelete(profile) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NihongPersonaSlot(profile: ProfileEntity, index: Int, onEdit: () -> Unit, onDelete: () -> Unit) {
    CutPanel(modifier = Modifier.padding(bottom = 6.dp), onClick = onEdit, onLongClick = onDelete, cut = 12.dp, padding = PaddingValues(0.dp)) {
        Row(Modifier.height(IntrinsicSize.Min).heightIn(min = 60.dp), verticalAlignment = Alignment.CenterVertically) {
            Port(Modifier.fillMaxHeight())
            NeonMono(idxLabel(index), Modifier.padding(start = 12.dp), size = 13)
            Column(Modifier.weight(1f).padding(start = 12.dp, end = 18.dp, top = 10.dp, bottom = 10.dp)) {
                Text(profile.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (profile.summary.isNotBlank()) {
                    Text(profile.summary, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

private object NihongDataSlotLibraryRenderer : LibraryLayoutRenderer {
    @Composable
    override fun Render(
        personas: List<ProfileEntity>,
        language: AppLanguage,
        onOpenWorldSets: () -> Unit,
        onImportPersona: () -> Unit,
        onAddPersona: () -> Unit,
        onEditPersona: (ProfileEntity) -> Unit,
        onRequestDeletePersona: (ProfileEntity) -> Unit,
    ) {
        val scheme = MaterialTheme.colorScheme
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { NeonHeader(language.pick("資料庫", "资料库")) },
            bottomBar = {
                NihongPageChrome.BottomActionBar {
                    NihongPageChrome.SecondaryButton(language.pick("匯入 Persona", "导入 Persona"), onImportPersona, Modifier.weight(1f))
                    NihongPageChrome.PrimaryButton(language.pick("新增 Persona", "新增 Persona"), onAddPersona, Modifier.weight(1f))
                }
            },
        ) { padding ->
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = PageMargin, end = PageMargin, top = 16.dp, bottom = 24.dp),
            ) {
                item {
                    CutPanel(onClick = onOpenWorldSets, cut = 24.dp, line = scheme.outline, padding = PaddingValues(0.dp)) {
                        Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                            Port(Modifier.fillMaxHeight(), width = 46.dp)
                            Column(Modifier.weight(1f).padding(start = 18.dp, top = 26.dp, bottom = 26.dp)) {
                                Text(language.pick("世界設定集", "世界设定集"), fontSize = 24.sp, fontWeight = FontWeight.Black)
                                Spacer(Modifier.height(6.dp))
                                NeonMono(language.pick("地點、人物關係與規則", "地点、人物关系与规则"), size = 12, maxLines = 2)
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.padding(horizontal = 18.dp).size(24.dp), tint = scheme.primary)
                        }
                    }
                }
                item { NihongPageChrome.SectionHeader("Persona", badge = if (personas.isEmpty()) null else "[${personas.size}]") }
                if (personas.isEmpty()) {
                    item {
                        NeonMono(
                            language.pick("尚未建立 Persona。你仍然可以不指定身份直接聊天。", "尚未建立 Persona。你仍然可以不指定身份直接聊天。"),
                            Modifier.fillMaxWidth().border(1.dp, scheme.outline).padding(16.dp),
                            maxLines = 3,
                        )
                    }
                }
                itemsIndexed(personas, key = { _, it -> it.id }) { index, persona ->
                    NihongPersonaSlot(persona, index, { onEditPersona(persona) }, { onRequestDeletePersona(persona) })
                }
            }
        }
    }
}

private object NihongSettingsRenderer : SettingsLayoutRenderer {
    @Composable
    override fun Render(
        language: AppLanguage,
        pendingLanguage: AppLanguage,
        onSelectPendingLanguage: (AppLanguage) -> Unit,
        onApplyLanguage: () -> Unit,
        entries: List<SettingsEntryUi>,
        footerNote: String,
    ) {
        val scheme = MaterialTheme.colorScheme
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { NeonHeader(language.pick("設定", "设置")) },
            bottomBar = {
                NihongPageChrome.BottomActionBar {
                    NihongPageChrome.PrimaryButton(
                        language.pick("套用語言", "应用语言"),
                        onApplyLanguage,
                        Modifier.fillMaxWidth(),
                        enabled = pendingLanguage != language,
                    )
                }
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
                Column(Modifier.padding(start = PageMargin, end = PageMargin, top = 16.dp, bottom = 28.dp)) {
                    entries.forEachIndexed { idx, entry ->
                        if (idx > 0) Spacer(Modifier.height(10.dp))
                        CutPanel(
                            onClick = if (entry.enabled) entry.onClick else null,
                            cut = if (idx == 0) 24.dp else 16.dp,
                            line = if (idx == 0) scheme.outline else scheme.outlineVariant,
                            strip = when (entry.id) {
                                "api_settings" -> scheme.primary
                                "personalization" -> Acid
                                else -> scheme.outline
                            },
                            padding = PaddingValues(start = 20.dp, end = 16.dp, top = 18.dp, bottom = 18.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(entry.title, fontSize = if (idx == 0) 21.sp else 18.sp, fontWeight = FontWeight.Black)
                                    if (!entry.subtitle.isNullOrBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        NeonMono(entry.subtitle, size = 12, color = if (idx == 0) scheme.primary else scheme.onSurfaceVariant, maxLines = 2)
                                    }
                                }
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.padding(start = 12.dp).size(22.dp), tint = scheme.primary)
                            }
                        }
                    }
                    NihongPageChrome.SectionHeader(language.pick("語言", "语言"))
                    NihongPageChrome.SegmentPicker(AppLanguage.entries.map { it to it.label }, pendingLanguage, onSelectPendingLanguage)
                    Spacer(Modifier.height(22.dp))
                    TickRule()
                    NeonMono(footerNote, Modifier.padding(top = 12.dp), size = 12, maxLines = 4)
                }
            }
        }
    }
}

private object NihongChatPageRenderer : ChatPageRenderer {
    @Composable
    override fun Render(
        state: ChatPageUi,
        events: ChatPageEvents,
        backgroundLayer: @Composable () -> Unit,
        timeline: @Composable (modifier: Modifier, contentPadding: PaddingValues, rowStyle: ChatRowStyle) -> Unit,
    ) {
        val scheme = MaterialTheme.colorScheme
        Box(Modifier.fillMaxSize().background(scheme.background)) {
            backgroundLayer()
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0.dp),
                topBar = {
                    Column(Modifier.fillMaxWidth().background(scheme.surface).statusBarsPadding()) {
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = events.onBack, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, state.language.pick("返回", "返回"), tint = scheme.onBackground)
                            }
                            Column(
                                Modifier.weight(1f).clickable(onClick = events.onRequestRename).padding(horizontal = 8.dp),
                            ) {
                                Text(state.title, fontSize = 17.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                NeonMono("REC // ${state.messageCount} MSG", size = 11, color = scheme.primary)
                            }
                            Box {
                                IconButton(onClick = { events.onToggleMoreMenu(true) }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Default.MoreVert, state.language.pick("更多對話功能", "更多对话功能"), tint = scheme.primary)
                                }
                                NihongMenuRenderer.Render(
                                    expanded = state.moreMenuExpanded,
                                    entries = state.headerActions.map { MenuEntryUi(id = it.id, label = it.label, icon = it.icon) },
                                    onDismiss = { events.onToggleMoreMenu(false) },
                                    onSelect = { id -> state.headerActions.firstOrNull { it.id == id }?.let(events.onSelectHeaderAction) },
                                )
                            }
                        }
                        AnimatedVisibility(state.searchActive) {
                            Column(Modifier.fillMaxWidth().padding(horizontal = PageMargin, vertical = 6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    NihongPageChrome.StyledField(
                                        value = state.searchQuery,
                                        onValueChange = events.onSearchQueryChange,
                                        modifier = Modifier.weight(1f).focusRequester(state.searchFocusRequester),
                                        placeholder = state.language.pick("搜尋目前分支的訊息…", "搜索当前分支的消息…"),
                                        singleLine = true,
                                    )
                                    IconButton(onClick = events.onCloseSearch) {
                                        Icon(Icons.Default.Close, state.language.pick("關閉搜尋", "关闭搜索"))
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    NeonMono(
                                        if (state.searchQuery.isNotBlank() && state.searchHits.isEmpty()) "0 / 0"
                                        else "${if (state.searchHits.isEmpty()) 0 else state.searchCurrentIndex + 1} / ${state.searchHits.size}",
                                        Modifier.weight(1f),
                                    )
                                    IconButton(onClick = events.onPreviousSearchResult, enabled = state.searchHits.isNotEmpty()) {
                                        Icon(Icons.Default.KeyboardArrowUp, state.language.pick("上一則", "上一则"))
                                    }
                                    IconButton(onClick = events.onNextSearchResult, enabled = state.searchHits.isNotEmpty()) {
                                        Icon(Icons.Default.KeyboardArrowDown, state.language.pick("下一則", "下一则"))
                                    }
                                    Box {
                                        Text(
                                            state.language.pick("結果", "结果"),
                                            Modifier.clickable(enabled = state.searchHits.isNotEmpty()) { events.onToggleSearchResultsMenu(true) }.padding(8.dp),
                                            fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = scheme.primary,
                                        )
                                        DropdownMenu(state.searchActive && state.searchResultsMenuExpanded, { events.onToggleSearchResultsMenu(false) }) {
                                            LazyColumn(Modifier.width(state.searchMenuWidth).height(state.searchMenuHeight)) {
                                                itemsIndexed(state.searchHits, key = { _, hit -> hit.messageId }) { index, hit ->
                                                    DropdownMenuItem(text = { Text(hit.snippet, maxLines = 2, overflow = TextOverflow.Ellipsis) }, onClick = { events.onSelectSearchResult(index) })
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        TickRule()
                    }
                },
                bottomBar = {
                    Column(Modifier.fillMaxWidth().background(scheme.surface).navigationBarsPadding().imePadding()) {
                        TickRule()
                        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box {
                                Row(
                                    Modifier.heightIn(min = 42.dp).cutPanel(scheme.surfaceVariant, scheme.outlineVariant, cut = 8.dp)
                                        .clickable(enabled = !state.streaming) { events.onToggleCreativeMenu(true) }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Default.AutoAwesome, state.language.pick("創作", "创作"), Modifier.size(16.dp), tint = scheme.primary)
                                    NeonMono(state.language.pick("創作", "创作"), color = scheme.onSurface, weight = FontWeight.Bold)
                                }
                                NihongMenuRenderer.Render(
                                    expanded = state.creativeMenuExpanded,
                                    entries = state.creativeEntries,
                                    onDismiss = { events.onToggleCreativeMenu(false) },
                                    onSelect = events.onSelectCreativeAction,
                                )
                            }
                            Row(
                                Modifier.weight(1f).heightIn(min = 42.dp).cutPanel(scheme.surfaceVariant, scheme.outlineVariant, cut = 8.dp)
                                    .clickable(onClick = events.onOpenModels)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Default.Memory, null, Modifier.size(16.dp), tint = scheme.primary)
                                NeonMono(state.modelName, Modifier.weight(1f), color = scheme.primary, weight = FontWeight.Bold)
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 10.dp), verticalAlignment = Alignment.Bottom) {
                            NeonMono(">", Modifier.padding(end = 6.dp, bottom = 14.dp), size = 18, color = scheme.primary, weight = FontWeight.Black)
                            NihongPageChrome.StyledField(
                                value = state.input,
                                onValueChange = events.onInputChange,
                                modifier = Modifier.weight(1f),
                                placeholder = state.language.pick("輸入訊息", "输入消息"),
                                maxLines = 5,
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(
                                Modifier.size(54.dp, 48.dp)
                                    .cutPanel(if (state.streaming) scheme.error else Acid, Color.Transparent, cut = 10.dp)
                                    .clickable { if (state.streaming) events.onStopStreaming() else events.onSend() },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    if (state.streaming) Icons.Default.Stop else Icons.AutoMirrored.Filled.Send,
                                    if (state.streaming) state.language.pick("停止", "停止") else state.language.pick("送出", "发送"),
                                    tint = if (state.streaming) scheme.onError else OnAcid,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                },
            ) { padding ->
                timeline(
                    Modifier.fillMaxSize().padding(padding),
                    PaddingValues(start = 12.dp, top = if (state.legacyIncomplete) 46.dp else 12.dp, end = 12.dp, bottom = 24.dp),
                    ChatRowStyle(itemSpacing = 12.dp, horizontalPadding = 12.dp),
                )
            }
        }
    }
}

private object NihongTerminalMessageFrameRenderer : MessageFrameRenderer {
    @Composable
    override fun Render(
        visuals: MessageVisuals,
        canExpandActions: Boolean,
        onToggleActions: () -> Unit,
        content: @Composable () -> Unit,
    ) {
        val scheme = MaterialTheme.colorScheme
        val opacity = visuals.bubbleOpacity.coerceIn(0.25f, 1f)
        val railColor = when {
            visuals.highlighted -> Acid
            visuals.isPrivateNote -> scheme.error
            visuals.isUser -> Acid
            else -> scheme.primary
        }
        val bg = when {
            visuals.isUser -> scheme.surfaceVariant.copy(alpha = opacity)
            visuals.isPrivateNote -> scheme.surfaceContainer.copy(alpha = opacity)
            else -> scheme.surfaceContainer.copy(alpha = opacity)
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(bg)
                    drawRect(railColor, Offset.Zero, Size(4.dp.toPx(), size.height))
                    if (visuals.highlighted) {
                        drawRect(Acid, style = Stroke(2.dp.toPx()))
                    } else {
                        drawRect(scheme.outlineVariant, style = Stroke(1.dp.toPx()))
                    }
                }
                .clickable(enabled = canExpandActions, onClick = onToggleActions),
            shape = RectangleShape,
            color = Color.Transparent,
            contentColor = scheme.onBackground,
        ) {
            Column {
                if (visuals.isPrivateNote) {
                    Box(Modifier.fillMaxWidth().height(8.dp).hazardBand(scheme.error.copy(alpha = 0.6f), scheme.surfaceVariant))
                }
                Row(
                    Modifier.fillMaxWidth().padding(start = 14.dp, end = 12.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val tag = when {
                        visuals.isUser -> "USER"
                        visuals.isNarration -> "NARR"
                        visuals.isPrivateNote -> "NOTE"
                        visuals.isAuthored -> visuals.authorLabel.orEmpty().ifBlank { "CHAR" }
                        else -> visuals.characterName ?: "AI"
                    }
                    NeonMono(tag, Modifier.weight(1f), size = 11, color = if (visuals.isUser) scheme.onBackground else scheme.primary, weight = FontWeight.Bold)
                    NeonMono(relativeTimeLabel(visuals.createdAt), size = 10)
                }
                content()
            }
        }
    }
}

private object NihongMessageActionsRenderer : MessageActionsRenderer {
    @Composable
    override fun Render(
        visuals: MessageVisuals,
        language: AppLanguage,
        plan: MessageActionPlan,
        primaryEntries: List<MenuEntryUi>,
        moreEntries: List<MenuEntryUi>,
        moreExpanded: Boolean,
        onToggleMore: (Boolean) -> Unit,
        onSelectAction: (String) -> Unit,
        versionIndex: Int,
        versionCount: Int,
        onSelectPrevVersion: () -> Unit,
        onSelectNextVersion: () -> Unit,
        versionBadge: String?,
        metricsLine: String?,
    ) {
        val scheme = MaterialTheme.colorScheme
        Column(Modifier.fillMaxWidth().padding(top = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                primaryEntries.forEach { entry ->
                    IconButton(onClick = { onSelectAction(entry.id) }, enabled = entry.enabled, modifier = Modifier.size(40.dp)) {
                        if (entry.icon != null) Icon(entry.icon, entry.label, Modifier.size(18.dp), tint = if (entry.enabled) scheme.primary else scheme.outlineVariant)
                        else NeonMono(entry.shortLabel, size = 11)
                    }
                }
                if (moreEntries.isNotEmpty()) {
                    Box {
                        IconButton(onClick = { onToggleMore(true) }, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.MoreHoriz, language.pick("更多", "更多"), Modifier.size(19.dp), tint = scheme.primary)
                        }
                        NihongMenuRenderer.Render(expanded = moreExpanded, entries = moreEntries, onDismiss = { onToggleMore(false) }, onSelect = onSelectAction)
                    }
                }
                if (versionCount > 1) {
                    Spacer(Modifier.width(4.dp))
                    IconButton(onClick = onSelectPrevVersion, enabled = versionIndex > 0, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.ChevronLeft, language.pick("上一版", "上一版"), Modifier.size(16.dp))
                    }
                    NeonMono("${versionIndex + 1}/$versionCount", size = 11, color = scheme.primary, weight = FontWeight.Bold)
                    IconButton(onClick = onSelectNextVersion, enabled = versionIndex < versionCount - 1, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.ChevronRight, language.pick("下一版", "下一版"), Modifier.size(16.dp))
                    }
                }
            }
            if (!versionBadge.isNullOrBlank() || !metricsLine.isNullOrBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!versionBadge.isNullOrBlank()) NihongPageChrome.Tag(versionBadge)
                    if (!metricsLine.isNullOrBlank()) NeonMono(metricsLine, size = 10)
                }
            }
        }
    }
}

private object NihongPageChrome : ThemePageChrome {
    @Composable
    override fun PageTopBar(title: String, language: AppLanguage, onBack: () -> Unit, subtitle: String?, actions: (@Composable RowScope.() -> Unit)?) {
        val scheme = MaterialTheme.colorScheme
        Column(Modifier.fillMaxWidth().background(scheme.surface).statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, language.pick("返回", "返回"), tint = scheme.onBackground)
                }
                Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    Text(title, fontSize = 18.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (!subtitle.isNullOrBlank()) NeonMono(subtitle, size = 11, color = scheme.primary)
                }
                actions?.invoke(this)
            }
            TickRule()
        }
    }

    @Composable
    override fun BottomActionBar(content: @Composable RowScope.() -> Unit) {
        Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).navigationBarsPadding().imePadding()) {
            TickRule()
            Row(
                Modifier.fillMaxWidth().padding(horizontal = PageMargin, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }

    @Composable
    override fun SectionHeader(title: String, badge: String?, index: Int?, modifier: Modifier) {
        Column(modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (index != null) NeonMono("[${idxLabel(index)}] ", size = 12, color = MaterialTheme.colorScheme.primary, weight = FontWeight.Bold)
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                if (!badge.isNullOrBlank()) NeonMono(badge, size = 12, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(4.dp))
            TickRule()
        }
    }

    @Composable
    override fun FormCard(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
        CutPanel(modifier.fillMaxWidth(), cut = 14.dp, line = MaterialTheme.colorScheme.outlineVariant, padding = PaddingValues(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
        }
    }

    @Composable
    override fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean, danger: Boolean, icon: ImageVector?) {
        val scheme = MaterialTheme.colorScheme
        Button(
            onClick = onClick, modifier = modifier.heightIn(min = 50.dp), enabled = enabled,
            shape = CutCornerShape(topEnd = 10.dp, bottomStart = 10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (danger) scheme.error else Acid, contentColor = if (danger) scheme.onError else OnAcid),
        ) {
            if (icon != null) { Icon(icon, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)) }
            Text(text, fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
    }

    @Composable
    override fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean, danger: Boolean, icon: ImageVector?) {
        val scheme = MaterialTheme.colorScheme
        OutlinedButton(
            onClick = onClick, modifier = modifier.heightIn(min = 50.dp), enabled = enabled,
            shape = CutCornerShape(topEnd = 10.dp, bottomStart = 10.dp),
            border = BorderStroke(1.dp, if (danger) scheme.error else scheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = if (danger) scheme.error else scheme.onBackground),
        ) {
            if (icon != null) { Icon(icon, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)) }
            Text(text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }

    @Composable
    override fun StyledField(
        value: String, onValueChange: (String) -> Unit, modifier: Modifier, label: String?, placeholder: String?,
        singleLine: Boolean, minLines: Int, maxLines: Int, isError: Boolean, enabled: Boolean,
        keyboardOptions: KeyboardOptions, visualTransformation: VisualTransformation,
    ) {
        val scheme = MaterialTheme.colorScheme
        OutlinedTextField(
            value = value, onValueChange = onValueChange, modifier = modifier.fillMaxWidth(),
            enabled = enabled, isError = isError, singleLine = singleLine, minLines = minLines, maxLines = maxLines,
            label = label?.let { { Text(it, fontFamily = FontFamily.Monospace) } },
            placeholder = placeholder?.let { { Text(it, fontFamily = FontFamily.Monospace) } },
            keyboardOptions = keyboardOptions, visualTransformation = visualTransformation,
            shape = CutCornerShape(topEnd = 8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = scheme.surfaceContainer,
                unfocusedContainerColor = scheme.surfaceContainer,
                focusedBorderColor = scheme.primary,
                unfocusedBorderColor = scheme.outline,
            ),
        )
    }

    @Composable
    override fun <T> SegmentPicker(options: List<Pair<T, String>>, selected: T?, onSelect: (T) -> Unit, modifier: Modifier) {
        val scheme = MaterialTheme.colorScheme
        Row(modifier.fillMaxWidth().height(IntrinsicSize.Min).border(1.dp, scheme.outline)) {
            options.forEachIndexed { idx, (value, title) ->
                val on = value == selected
                Box(
                    Modifier.weight(1f).fillMaxHeight().heightIn(min = 48.dp)
                        .background(if (on) Acid else scheme.surfaceContainer)
                        .selectable(on, role = Role.RadioButton) { onSelect(value) }
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(title, fontFamily = FontFamily.Monospace, fontSize = 13.sp, fontWeight = FontWeight.Black, color = if (on) OnAcid else scheme.onSurface, textAlign = TextAlign.Center)
                }
                if (idx < options.lastIndex) Box(Modifier.width(1.dp).fillMaxHeight().background(scheme.outline))
            }
        }
    }

    @Composable
    override fun ToggleRow(title: String, detail: String?, checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier) {
        Row(modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                if (!detail.isNullOrBlank()) NeonMono(detail, size = 11, maxLines = 2)
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }

    @Composable
    override fun StepperRow(value: String, language: AppLanguage, onMinus: () -> Unit, onPlus: () -> Unit, minusEnabled: Boolean, plusEnabled: Boolean) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = onMinus, enabled = minusEnabled, modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outline)) {
                Icon(Icons.Default.Remove, language.pick("減少", "减少"))
            }
            NeonMono(value, Modifier.widthIn(min = 52.dp), size = 18, color = MaterialTheme.colorScheme.primary, weight = FontWeight.Black)
            IconButton(onClick = onPlus, enabled = plusEnabled, modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outline)) {
                Icon(Icons.Default.Add, language.pick("增加", "增加"))
            }
        }
    }

    @Composable
    override fun RadioRow(selected: Boolean, title: String, subtitle: String?, enabled: Boolean, onClick: () -> Unit) {
        Row(Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = onClick, enabled = enabled)
            Column(Modifier.weight(1f).padding(start = 6.dp)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                if (!subtitle.isNullOrBlank()) NeonMono(subtitle, size = 11, maxLines = 2)
            }
        }
    }

    @Composable
    override fun CheckRow(checked: Boolean, title: String, subtitle: String?, onClick: () -> Unit) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = checked, onCheckedChange = { onClick() })
            Column(Modifier.weight(1f).padding(start = 6.dp)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                if (!subtitle.isNullOrBlank()) NeonMono(subtitle, size = 11, maxLines = 2)
            }
        }
    }

    @Composable
    override fun DialogFrame(
        onDismissRequest: () -> Unit, title: String, text: @Composable () -> Unit,
        confirmButton: (@Composable () -> Unit)?, dismissButton: (@Composable () -> Unit)?, danger: Boolean,
    ) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            modifier = Modifier.border(1.dp, if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline),
            shape = CutCornerShape(topEnd = 16.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text(title, fontWeight = FontWeight.Black, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface) },
            text = text,
            confirmButton = { confirmButton?.invoke() },
            dismissButton = dismissButton,
        )
    }

    @Composable
    override fun Tag(text: String, modifier: Modifier, filled: Boolean, tone: Color) {
        val scheme = MaterialTheme.colorScheme
        Box(
            modifier.background(if (filled) Acid else scheme.surfaceVariant)
                .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
            NeonMono(text, size = 11, color = if (filled) OnAcid else tone, weight = FontWeight.Black)
        }
    }
}
