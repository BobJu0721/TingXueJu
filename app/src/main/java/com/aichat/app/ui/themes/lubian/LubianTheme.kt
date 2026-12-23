package com.aichat.app.ui.themes.lubian

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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

private const val WALL_COUNT = 6

object LubianThemeSpec : AppThemeSpec {
    override val id = AppThemeId.LUBIAN
    override val nameTraditional = "爐邊"
    override val nameSimplified = "炉边"
    override val descriptionTraditional = "大色塊磚牆、中央新增鍵、底部色磚面板與文字動作列"
    override val descriptionSimplified = "大色块砖墙、中央新增键、底部色砖面板与文字动作列"

    override fun colorScheme(dark: Boolean): ColorScheme = hearthColorScheme(dark)
    override val typography: Typography = HearthTypography
    override val shapes: Shapes = HearthShapes

    override fun extras(dark: Boolean): ThemeExtras {
        val scheme = hearthColorScheme(dark)
        return ThemeExtras(
            isDark = dark,
            barColor = scheme.background,
            userBubbleColor = scheme.primary,
            userBubbleContentColor = scheme.onPrimary,
            aiBubbleColor = scheme.surface,
            aiBubbleContentColor = scheme.onSurface,
            noteCardColor = scheme.surfaceVariant,
            accentFill = scheme.secondary,
            onAccentFill = scheme.onSecondary,
            markColor = scheme.primary,
            cardShape = Hearth.TileShape,
            tileShape = Hearth.BlockShape,
            buttonShape = RoundedCornerShape(18.dp),
            fieldShape = RoundedCornerShape(18.dp),
            dialogShape = RoundedCornerShape(26.dp),
            userBubbleShape = RoundedCornerShape(22.dp),
            aiBubbleShape = RoundedCornerShape(22.dp),
            showChatAvatars = false,
            pageHorizontalPadding = Hearth.Edge,
            cardSpacing = Hearth.Gap,
        )
    }

    override fun previewPalette(dark: Boolean): ThemePreviewPalette {
        val scheme = hearthColorScheme(dark)
        return ThemePreviewPalette(
            background = scheme.background,
            surface = scheme.surface,
            navSurface = scheme.surface,
            primary = scheme.primary,
            accent = scheme.secondary,
            ink = scheme.onBackground,
            userMsg = scheme.primary,
            aiMsg = scheme.surface,
            navLayout = PreviewNavLayout.BOTTOM_DOCK_PLUS,
        )
    }

    override val rootNavigationRenderer: RootNavigationRenderer = LubianDockNavigationRenderer
    override val messageFrameRenderer: MessageFrameRenderer = LubianMessageFrameRenderer
    override val messageActionsRenderer: MessageActionsRenderer = LubianMessageActionsRenderer
    override val actionMenuRenderer: ActionMenuRenderer = LubianPanelWallMenuRenderer
    override val creativeMenuRenderer: ActionMenuRenderer = LubianPanelWallMenuRenderer
    override val conversationsLayoutRenderer: ConversationsLayoutRenderer = LubianTileWallConversationsRenderer
    override val profilesLayoutRenderer: ProfilesLayoutRenderer = LubianProfilesRenderer
    override val libraryLayoutRenderer: LibraryLayoutRenderer = LubianLibraryRenderer
    override val settingsLayoutRenderer: SettingsLayoutRenderer = LubianSettingsRenderer
    override val chatPageRenderer: ChatPageRenderer = LubianChatPageRenderer
    override val pageChrome: ThemePageChrome = LubianPageChrome
}

private data class HearthTone(val container: Color, val content: Color)

@Composable private fun emberTone() = HearthTone(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
@Composable private fun pineTone() = HearthTone(MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.onSecondary)
@Composable private fun butterTone() = HearthTone(MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.onTertiary)
@Composable private fun iceTone() = HearthTone(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
@Composable private fun plainTone() = HearthTone(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.onSurface)
@Composable private fun mutedTone() = HearthTone(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurface)
@Composable private fun inkTone() = HearthTone(MaterialTheme.colorScheme.inverseSurface, MaterialTheme.colorScheme.inverseOnSurface)

@Composable
private fun wallTone(index: Int): HearthTone = when (index % 5) {
    0 -> pineTone()
    1 -> butterTone()
    2 -> iceTone()
    3 -> plainTone()
    else -> mutedTone()
}

@Composable
private fun Modifier.hearthSink(source: MutableInteractionSource, depth: Float = 0.03f): Modifier {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 1f - depth else 1f, spring(dampingRatio = 0.7f, stiffness = 480f), label = "hearthSink")
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
private fun HText(
    text: String,
    size: Int,
    modifier: Modifier = Modifier,
    weight: FontWeight = FontWeight.ExtraBold,
    color: Color = LocalContentColor.current,
    line: Float = 1.25f,
    maxLines: Int = Int.MAX_VALUE,
    align: TextAlign? = null,
) = Text(
    text = text,
    modifier = modifier,
    fontSize = size.sp,
    lineHeight = (size * line).sp,
    fontWeight = weight,
    color = color,
    maxLines = maxLines,
    overflow = TextOverflow.Ellipsis,
    textAlign = align,
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HearthTile(
    modifier: Modifier = Modifier,
    tone: HearthTone = plainTone(),
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    shape: Shape = Hearth.TileShape,
    padding: PaddingValues = PaddingValues(16.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .hearthSink(source, if (onClick != null) 0.025f else 0f)
            .clip(shape)
            .background(tone.container)
            .then(
                if (onClick != null) {
                    Modifier.combinedClickable(source, LocalIndication.current, onClick = onClick, onLongClick = onLongClick)
                } else Modifier,
            )
            .padding(padding),
        verticalArrangement = verticalArrangement,
    ) {
        CompositionLocalProvider(LocalContentColor provides tone.content) { content() }
    }
}

@Composable
private fun HearthActionTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    tone: HearthTone = plainTone(),
    onClick: () -> Unit,
) {
    HearthTile(
        modifier = modifier,
        tone = tone,
        onClick = onClick,
        padding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(icon, null, Modifier.size(28.dp))
        HText(label, 15, weight = FontWeight.Black, maxLines = 2)
    }
}

@Composable
private fun HearthLargeHeader(title: String, countText: String? = null) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(start = Hearth.Edge + 2.dp, end = Hearth.Edge + 2.dp, top = 16.dp, bottom = 10.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        HText(title, 34, Modifier.weight(1f), weight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
        if (!countText.isNullOrBlank()) {
            HText(countText, 14, weight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun HearthIconBlock(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 48.dp,
    enabled: Boolean = true,
    tone: HearthTone = plainTone(),
) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier
            .size(size)
            .hearthSink(source, 0.06f)
            .clip(RoundedCornerShape(16.dp))
            .background(tone.container)
            .alpha(if (enabled) 1f else 0.45f)
            .clickable(source, LocalIndication.current, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, description, Modifier.size(22.dp), tint = tone.content) }
}

private object LubianDockNavigationRenderer : RootNavigationRenderer {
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
                        .padding(horizontal = Hearth.Edge, vertical = 10.dp),
                ) {
                    BoxWithConstraints(
                        Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(scheme.surface)
                            .padding(6.dp),
                    ) {
                        val centerGap = 62.dp
                        val sideWidth = (maxWidth - centerGap) / 4f
                        val pos = pagerPosition().coerceIn(0f, 3f)
                        val indicatorOffset = if (pos < 1.5f) {
                            sideWidth * pos
                        } else {
                            sideWidth * pos + centerGap
                        }
                        Box(
                            Modifier
                                .offset(x = indicatorOffset)
                                .width(sideWidth)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(16.dp))
                                .background(scheme.secondary),
                        )
                        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                            roots.take(2).forEach { root ->
                                LubianDockTab(root, selected == root, language, Modifier.width(sideWidth).fillMaxHeight()) { onSelect(root) }
                            }
                            Spacer(Modifier.width(centerGap))
                            roots.drop(2).forEach { root ->
                                LubianDockTab(root, selected == root, language, Modifier.width(sideWidth).fillMaxHeight()) { onSelect(root) }
                            }
                        }
                        val addSource = remember { MutableInteractionSource() }
                        Box(
                            Modifier
                                .align(Alignment.Center)
                                .size(54.dp)
                                .hearthSink(addSource, 0.08f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(scheme.primary)
                                .clickable(addSource, LocalIndication.current, role = Role.Button, onClick = onNewChat),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Default.Add, language.pick("新增對話", "新增对话"), tint = scheme.onPrimary, modifier = Modifier.size(28.dp)) }
                    }
                }
            },
            content = content,
        )
    }
}

@Composable
private fun LubianDockTab(
    screen: Screen,
    selected: Boolean,
    language: AppLanguage,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val label = when (screen) {
        Screen.CONVERSATIONS -> language.pick("對話", "对话")
        Screen.CHARACTERS -> language.pick("角色", "角色")
        Screen.LIBRARY -> language.pick("資料庫", "资料库")
        else -> language.pick("設定", "设置")
    }
    val tint by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
        tween(150),
        label = "lubianTab",
    )
    Box(
        modifier.clip(RoundedCornerShape(16.dp)).selectable(selected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { HText(label, 14, weight = FontWeight.Black, color = tint, maxLines = 1) }
}

private object LubianTileWallConversationsRenderer : ConversationsLayoutRenderer {
    @Composable
    override fun Render(
        conversations: List<ConversationEntity>,
        language: AppLanguage,
        onNewChat: () -> Unit,
        onOpenConversation: (String) -> Unit,
        onRequestDelete: (ConversationEntity) -> Unit,
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                HearthLargeHeader(
                    title = language.pick("對話", "对话"),
                    countText = if (conversations.isEmpty()) null else language.pick("${conversations.size} 則對話", "${conversations.size} 则对话"),
                )
            },
        ) { padding ->
            if (conversations.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(padding).padding(28.dp), contentAlignment = Alignment.Center) {
                    HearthTile(Modifier.fillMaxWidth(), plainTone(), padding = PaddingValues(24.dp)) {
                        HText(language.pick("尚無對話記錄", "尚无对话记录"), 22, weight = FontWeight.Black)
                        Spacer(Modifier.height(8.dp))
                        HText(
                            language.pick("按下方的「＋」開啟新對話，或先到「角色」挑一位角色。", "按下方的「＋」开启新对话，或先到「角色」挑一位角色。"),
                            14, weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                val latest = conversations.first()
                val wall = remember(conversations) { conversations.drop(1).take(WALL_COUNT).chunked(2) }
                val older = remember(conversations) { conversations.drop(1 + WALL_COUNT) }
                LazyColumn(
                    Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(start = Hearth.Edge, top = 4.dp, end = Hearth.Edge, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(Hearth.Gap),
                ) {
                    item(key = latest.id) {
                        val tone = emberTone()
                        HearthTile(
                            Modifier.fillMaxWidth(), tone,
                            onClick = { onOpenConversation(latest.id) },
                            onLongClick = { onRequestDelete(latest) },
                            padding = PaddingValues(12.dp),
                        ) {
                            Column(Modifier.padding(start = 10.dp, end = 10.dp, top = 10.dp)) {
                                HText(relativeTimeLabel(latest.updatedAt), 15, maxLines = 1)
                                HText(latest.title, 30, Modifier.padding(top = 6.dp, bottom = 26.dp), weight = FontWeight.Black, maxLines = 3)
                            }
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 58.dp).clip(Hearth.BlockShape).background(tone.content).padding(horizontal = 18.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                HText(language.pick("繼續", "继续"), 19, Modifier.weight(1f), weight = FontWeight.Black, color = tone.container)
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(26.dp), tint = tone.container)
                            }
                        }
                    }
                    items(wall.size, key = { "wall-" + wall[it].first().id }) { rowIndex ->
                        val row = wall[rowIndex]
                        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
                            row.forEachIndexed { column, conversation ->
                                val tone = wallTone(rowIndex * 2 + column)
                                HearthTile(
                                    Modifier.weight(1f).fillMaxHeight().heightIn(min = 132.dp), tone,
                                    onClick = { onOpenConversation(conversation.id) },
                                    onLongClick = { onRequestDelete(conversation) },
                                    verticalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    HText(conversation.title, 18, weight = FontWeight.Black, line = 1.3f, maxLines = 3)
                                    HText(relativeTimeLabel(conversation.updatedAt), 13, Modifier.padding(top = 14.dp), weight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                    items(older, key = { it.id }) { conversation ->
                        HearthTile(
                            Modifier.fillMaxWidth(), plainTone(),
                            onClick = { onOpenConversation(conversation.id) },
                            onLongClick = { onRequestDelete(conversation) },
                            shape = Hearth.BlockShape,
                            padding = PaddingValues(0.dp),
                        ) {
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 54.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                HText(conversation.title, 16, Modifier.weight(1f), maxLines = 1)
                                Spacer(Modifier.width(12.dp))
                                HText(relativeTimeLabel(conversation.updatedAt), 13, weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                    }
                    item(key = "hint") {
                        HText(
                            language.pick("點擊開啟對話，長按刪除", "点击开启对话，长按删除"),
                            13, Modifier.fillMaxWidth().padding(top = 4.dp),
                            weight = FontWeight.Medium, align = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private object LubianProfilesRenderer : ProfilesLayoutRenderer {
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
        val countLabel = if (isCharacter) language.pick("${profiles.size} 位角色", "${profiles.size} 位角色") else language.pick("${profiles.size} 個", "${profiles.size} 个")
        val rows = remember(profiles) { profiles.chunked(2) }
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { HearthLargeHeader(title, if (profiles.isEmpty()) null else countLabel) },
            bottomBar = {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = Hearth.Edge, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(Hearth.Gap),
                ) {
                    LubianPageChrome.SecondaryButton(language.pick("匯入文件", "导入文件"), onImport, Modifier.weight(1f), icon = Icons.Default.UploadFile)
                    LubianPageChrome.PrimaryButton(language.pick("新增$title", "新增$title"), onAdd, Modifier.weight(1f), icon = Icons.Default.PersonAdd)
                }
            },
        ) { padding ->
            if (profiles.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(padding).padding(28.dp), contentAlignment = Alignment.Center) {
                    HearthTile(Modifier.fillMaxWidth(), plainTone(), padding = PaddingValues(24.dp)) {
                        HText(language.pick("還沒有$title", "还没有$title"), 22, weight = FontWeight.Black)
                        Spacer(Modifier.height(8.dp))
                        HText(
                            language.pick("用下方按鈕手動建立，或從 TXT、JSON、DOCX 文件交給 AI 整理。", "用下方按钮手动建立，或从 TXT、JSON、DOCX 文件交给 AI 整理。"),
                            14, weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(start = Hearth.Edge, top = 4.dp, end = Hearth.Edge, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(Hearth.Gap),
                ) {
                    itemsIndexed(rows, key = { _, row -> row.first().id }) { index, row ->
                        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
                            row.forEachIndexed { column, profile ->
                                LubianProfileTile(
                                    profile = profile,
                                    canChat = isCharacter,
                                    language = language,
                                    tone = wallTone(index * 2 + column),
                                    onEdit = { onEdit(profile) },
                                    onChat = { onStartChat(profile.id) },
                                    onDelete = { onRequestDelete(profile) },
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                )
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                    if (isCharacter) {
                        item(key = "hint") {
                            HText(
                                language.pick("支援匯入 TXT / JSON / DOCX 角色卡", "支援导入 TXT / JSON / DOCX 角色卡"),
                                13, Modifier.fillMaxWidth().padding(top = 2.dp),
                                weight = FontWeight.Medium, align = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LubianProfileTile(
    profile: ProfileEntity,
    canChat: Boolean,
    language: AppLanguage,
    tone: HearthTone,
    onEdit: () -> Unit,
    onChat: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HearthTile(
        modifier = modifier,
        tone = tone,
        onClick = onEdit,
        onLongClick = onDelete,
        padding = PaddingValues(10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 6.dp, bottom = 10.dp)) {
            HText(profile.name.trim().take(1).ifEmpty { "?" }, if (canChat) 48 else 36, weight = FontWeight.Black, line = 1.15f, maxLines = 1)
            HText(profile.name, 19, Modifier.padding(top = 8.dp), weight = FontWeight.Black, maxLines = 2)
            if (profile.summary.isNotBlank()) {
                HText(profile.summary, 13, Modifier.padding(top = 3.dp), weight = FontWeight.Medium, maxLines = 2)
            }
        }
        if (canChat) {
            val source = remember { MutableInteractionSource() }
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .hearthSink(source)
                    .clip(Hearth.BlockShape)
                    .background(tone.content)
                    .clickable(source, LocalIndication.current, role = Role.Button, onClick = onChat)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.AutoMirrored.Filled.Chat, language.pick("開始聊天", "开始聊天"), Modifier.size(20.dp), tint = tone.container)
                Spacer(Modifier.width(8.dp))
                HText(language.pick("聊天", "聊天"), 16, color = tone.container, maxLines = 1)
            }
        }
    }
}

private object LubianLibraryRenderer : LibraryLayoutRenderer {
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
        val rows = remember(personas) { personas.chunked(2) }
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { HearthLargeHeader(language.pick("資料庫", "资料库")) },
        ) { padding ->
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = Hearth.Edge, top = 4.dp, end = Hearth.Edge, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(Hearth.Gap),
            ) {
                item {
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
                        HearthTile(
                            Modifier.weight(1.45f).fillMaxHeight().heightIn(min = 216.dp), pineTone(), onOpenWorldSets,
                            padding = PaddingValues(20.dp), verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.size(46.dp))
                            Column(Modifier.padding(top = 20.dp)) {
                                HText(language.pick("世界設定集", "世界设定集"), 25, weight = FontWeight.Black)
                                HText(language.pick("地點、人物關係與規則", "地点、人物关系与规则"), 14, Modifier.padding(top = 4.dp), weight = FontWeight.Medium)
                            }
                        }
                        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
                            HearthActionTile(Icons.Default.PersonAdd, language.pick("新增 Persona", "新增 Persona"), Modifier.fillMaxWidth().weight(1f), butterTone(), onAddPersona)
                            HearthActionTile(Icons.Default.UploadFile, language.pick("匯入 Persona", "导入 Persona"), Modifier.fillMaxWidth().weight(1f), iceTone(), onImportPersona)
                        }
                    }
                }
                item {
                    LubianPageChrome.SectionHeader("Persona", badge = if (personas.isEmpty()) null else "${personas.size}")
                }
                if (personas.isEmpty()) {
                    item {
                        HearthTile(Modifier.fillMaxWidth(), plainTone()) {
                            HText(language.pick("尚未建立 Persona。你仍然可以不指定身份直接聊天。", "尚未建立 Persona。你仍然可以不指定身份直接聊天。"), 15, weight = FontWeight.Medium)
                        }
                    }
                }
                itemsIndexed(rows, key = { _, row -> row.first().id }) { index, row ->
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
                        row.forEachIndexed { column, profile ->
                            val wide = (index + column) % 2 == 0
                            LubianProfileTile(
                                profile = profile,
                                canChat = false,
                                language = language,
                                tone = if (wide) plainTone() else mutedTone(),
                                onEdit = { onEditPersona(profile) },
                                onChat = {},
                                onDelete = { onRequestDeletePersona(profile) },
                                modifier = Modifier.weight(if (wide) 1.45f else 1f).fillMaxHeight(),
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                item(key = "hint") {
                    HText(
                        language.pick("Persona 可以不存在，不影響一般聊天。", "Persona 可以不存在，不影响一般聊天。"),
                        13, Modifier.padding(horizontal = 4.dp), weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private object LubianSettingsRenderer : SettingsLayoutRenderer {
    @Composable
    override fun Render(
        language: AppLanguage,
        pendingLanguage: AppLanguage,
        onSelectPendingLanguage: (AppLanguage) -> Unit,
        onApplyLanguage: () -> Unit,
        entries: List<SettingsEntryUi>,
        footerNote: String,
    ) {
        var languageMenu by remember { mutableStateOf(false) }
        val apiEntry = entries.firstOrNull { it.id == "api_settings" }
        val otherEntries = entries.filter { it.id != "api_settings" }
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { HearthLargeHeader(language.pick("設定", "设置")) },
            bottomBar = {
                Row(Modifier.fillMaxWidth().padding(horizontal = Hearth.Edge, vertical = 8.dp)) {
                    LubianPageChrome.PrimaryButton(
                        language.pick("套用語言", "应用语言"),
                        onApplyLanguage,
                        Modifier.fillMaxWidth().heightIn(min = 58.dp),
                        enabled = pendingLanguage != language,
                        icon = Icons.Default.Check,
                    )
                }
            },
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(start = Hearth.Edge, end = Hearth.Edge, top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(Hearth.Gap),
            ) {
                if (apiEntry != null) {
                    HearthTile(
                        Modifier.fillMaxWidth().heightIn(min = 176.dp), iceTone(),
                        onClick = if (apiEntry.enabled) apiEntry.onClick else null,
                        padding = PaddingValues(22.dp), verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Icon(apiEntry.icon, null, Modifier.size(44.dp))
                        Column(Modifier.padding(top = 20.dp)) {
                            HText(apiEntry.title, 26, weight = FontWeight.Black)
                            if (!apiEntry.subtitle.isNullOrBlank()) {
                                HText(apiEntry.subtitle, 15, Modifier.padding(top = 2.dp), weight = FontWeight.Medium)
                            }
                        }
                    }
                }
                val tileItems: List<@Composable (Modifier) -> Unit> = buildList {
                    add { mod ->
                        Box(mod) {
                            HearthTile(
                                Modifier.fillMaxSize().heightIn(min = 148.dp), butterTone(),
                                onClick = { languageMenu = true },
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Icon(Icons.Default.Public, null, Modifier.size(34.dp))
                                Column(Modifier.padding(top = 18.dp)) {
                                    HText(language.pick("語言", "语言"), 14, weight = FontWeight.Bold)
                                    HText(pendingLanguage.label, 20, weight = FontWeight.Black)
                                }
                            }
                            DropdownMenu(languageMenu, { languageMenu = false }) {
                                AppLanguage.entries.forEach { option ->
                                    DropdownMenuItem({ Text(option.label) }, { onSelectPendingLanguage(option); languageMenu = false })
                                }
                            }
                        }
                    }
                    otherEntries.forEachIndexed { idx, entry ->
                        add { mod ->
                            val tone = if (idx == 0) pineTone() else if (idx % 2 == 1) plainTone() else mutedTone()
                            HearthTile(
                                mod.fillMaxSize().heightIn(min = 148.dp), tone,
                                onClick = if (entry.enabled) entry.onClick else null,
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Icon(entry.icon, null, Modifier.size(34.dp))
                                Column(Modifier.padding(top = 18.dp)) {
                                    HText(entry.title, 18, weight = FontWeight.Black, maxLines = 2)
                                    if (!entry.subtitle.isNullOrBlank()) {
                                        HText(entry.subtitle, 12, Modifier.padding(top = 2.dp), weight = FontWeight.Medium, maxLines = 2)
                                    }
                                }
                            }
                        }
                    }
                }
                tileItems.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
                        row.forEach { cell -> cell(Modifier.weight(1f).fillMaxHeight()) }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                HText(footerNote, 13, Modifier.padding(horizontal = 4.dp, vertical = 4.dp), weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
private object LubianPanelWallMenuRenderer : ActionMenuRenderer {
    @Composable
    override fun Render(
        expanded: Boolean,
        entries: List<MenuEntryUi>,
        onSelect: (String) -> Unit,
        onDismiss: () -> Unit,
    ) {
        if (!expanded) return
        val scheme = MaterialTheme.colorScheme
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = scheme.background,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = Hearth.Edge, end = Hearth.Edge, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(Hearth.Gap),
            ) {
                entries.chunked(2).forEachIndexed { rowIdx, row ->
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
                        row.forEachIndexed { colIdx, entry ->
                            val tone = if (entry.destructive) HearthTone(scheme.error, scheme.onError) else wallTone(rowIdx * 2 + colIdx)
                            HearthTile(
                                modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 108.dp).alpha(if (entry.enabled) 1f else 0.45f),
                                tone = tone,
                                onClick = if (entry.enabled) {
                                    {
                                        onDismiss()
                                        onSelect(entry.id)
                                    }
                                } else null,
                                padding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                if (entry.icon != null) Icon(entry.icon, null, Modifier.size(28.dp))
                                Column(Modifier.padding(top = 8.dp)) {
                                    HText(entry.label, 16, weight = FontWeight.Black, maxLines = 2)
                                    if (!entry.subtitle.isNullOrBlank()) {
                                        HText(entry.subtitle, 12, Modifier.padding(top = 3.dp), weight = FontWeight.Medium, maxLines = 2)
                                    }
                                }
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private object LubianChatPageRenderer : ChatPageRenderer {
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
                    Column(Modifier.fillMaxWidth().background(scheme.background).statusBarsPadding()) {
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = Hearth.Edge, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HearthIconBlock(Icons.AutoMirrored.Filled.ArrowBack, state.language.pick("返回", "返回"), events.onBack)
                            Box(
                                Modifier
                                    .weight(1f)
                                    .padding(horizontal = 6.dp)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(onClick = events.onRequestRename)
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) { HText(state.title, 20, weight = FontWeight.Black, color = scheme.onBackground, maxLines = 1) }
                            HearthIconBlock(Icons.Default.GridView, state.language.pick("更多對話功能", "更多对话功能"), { events.onToggleMoreMenu(true) })
                        }
                        AnimatedVisibility(state.searchActive) {
                            Column(
                                Modifier.fillMaxWidth().padding(start = Hearth.Edge, end = Hearth.Edge, bottom = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = state.searchQuery,
                                        onValueChange = events.onSearchQueryChange,
                                        modifier = Modifier.weight(1f).focusRequester(state.searchFocusRequester),
                                        placeholder = { Text(state.language.pick("搜尋目前分支的訊息…", "搜索当前分支的消息…"), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        leadingIcon = { Icon(Icons.Default.Search, null) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(18.dp),
                                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = scheme.surface, unfocusedContainerColor = scheme.surface, focusedBorderColor = scheme.primary, unfocusedBorderColor = Color.Transparent),
                                    )
                                    HearthIconBlock(Icons.Default.Close, state.language.pick("關閉搜尋", "关闭搜索"), events.onCloseSearch, size = 54.dp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    HText(
                                        if (state.searchQuery.isNotBlank() && state.searchHits.isEmpty()) {
                                            state.language.pick("找不到符合的訊息", "找不到符合的消息")
                                        } else {
                                            state.language.pick(
                                                "第 ${if (state.searchHits.isEmpty()) 0 else state.searchCurrentIndex + 1} / ${state.searchHits.size} 則",
                                                "第 ${if (state.searchHits.isEmpty()) 0 else state.searchCurrentIndex + 1} / ${state.searchHits.size} 则",
                                            )
                                        },
                                        14, Modifier.weight(1f).padding(start = 4.dp), color = scheme.onBackground, maxLines = 2,
                                    )
                                    Box {
                                        val hasHits = state.searchHits.isNotEmpty()
                                        Box(
                                            Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(16.dp)).background(scheme.tertiary)
                                                .clickable(enabled = hasHits, role = Role.Button) { events.onToggleSearchResultsMenu(true) }
                                                .padding(horizontal = 16.dp),
                                            contentAlignment = Alignment.Center,
                                        ) { HText(state.language.pick("結果", "结果"), 15, color = scheme.onTertiary.copy(alpha = if (hasHits) 1f else 0.45f)) }
                                        DropdownMenu(state.searchActive && state.searchResultsMenuExpanded, { events.onToggleSearchResultsMenu(false) }) {
                                            LazyColumn(Modifier.width(state.searchMenuWidth).height(state.searchMenuHeight)) {
                                                itemsIndexed(state.searchHits, key = { _, hit -> hit.messageId }) { index, hit ->
                                                    DropdownMenuItem(text = { Text(hit.snippet, maxLines = 2, overflow = TextOverflow.Ellipsis) }, onClick = { events.onSelectSearchResult(index) })
                                                }
                                            }
                                        }
                                    }
                                    HearthIconBlock(Icons.Default.KeyboardArrowUp, state.language.pick("上一則", "上一则"), events.onPreviousSearchResult, enabled = state.searchHits.isNotEmpty())
                                    HearthIconBlock(Icons.Default.KeyboardArrowDown, state.language.pick("下一則", "下一则"), events.onNextSearchResult, enabled = state.searchHits.isNotEmpty())
                                }
                            }
                        }
                    }
                },
                bottomBar = {
                    Column(
                        Modifier.fillMaxWidth().background(scheme.background).navigationBarsPadding().imePadding()
                            .padding(start = Hearth.Edge, end = Hearth.Edge, top = 8.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val creative = butterTone()
                            Row(
                                Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(16.dp)).background(creative.container)
                                    .alpha(if (state.streaming) 0.45f else 1f)
                                    .clickable(enabled = !state.streaming, role = Role.Button) { events.onToggleCreativeMenu(true) }
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Default.AutoAwesome, state.language.pick("創作", "创作"), Modifier.size(18.dp), tint = creative.content)
                                HText(state.language.pick("創作", "创作"), 14, color = creative.content, maxLines = 1)
                            }
                            Row(
                                Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(16.dp)).background(scheme.surface)
                                    .clickable(role = Role.Button, onClick = events.onOpenModels)
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Default.SwapHoriz, null, Modifier.size(18.dp), tint = scheme.onSurface)
                                HText(state.modelName, 14, Modifier.weight(1f), color = scheme.onSurface, maxLines = 1)
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                            OutlinedTextField(
                                value = state.input,
                                onValueChange = events.onInputChange,
                                modifier = Modifier.weight(1f).heightIn(min = 58.dp),
                                placeholder = { Text(state.language.pick("輸入訊息", "输入消息")) },
                                maxLines = 5,
                                shape = RoundedCornerShape(22.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = scheme.surface, unfocusedContainerColor = scheme.surface, focusedBorderColor = scheme.primary, unfocusedBorderColor = Color.Transparent),
                            )
                            val sendFill by animateColorAsState(if (state.streaming) scheme.inverseSurface else scheme.primary, tween(180), label = "lubianSend")
                            val source = remember { MutableInteractionSource() }
                            Box(
                                Modifier.size(58.dp).hearthSink(source, 0.08f).clip(RoundedCornerShape(22.dp)).background(sendFill)
                                    .clickable(source, LocalIndication.current, role = Role.Button) {
                                        if (state.streaming) events.onStopStreaming() else events.onSend()
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    if (state.streaming) Icons.Default.Stop else Icons.AutoMirrored.Filled.Send,
                                    if (state.streaming) state.language.pick("停止", "停止") else state.language.pick("送出", "发送"),
                                    tint = if (state.streaming) scheme.inverseOnSurface else scheme.onPrimary,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                },
            ) { padding ->
                timeline(
                    Modifier.fillMaxSize().padding(padding),
                    PaddingValues(start = Hearth.Edge, top = if (state.legacyIncomplete) 46.dp else 8.dp, end = Hearth.Edge, bottom = 20.dp),
                    ChatRowStyle(itemSpacing = 6.dp, horizontalPadding = Hearth.Edge, groupConsecutiveSpeakers = true),
                )
            }
            LubianPanelWallMenuRenderer.Render(
                expanded = state.moreMenuExpanded,
                entries = state.headerActions.map { MenuEntryUi(id = it.id, label = it.label, icon = it.icon) },
                onDismiss = { events.onToggleMoreMenu(false) },
                onSelect = { id -> state.headerActions.firstOrNull { it.id == id }?.let(events.onSelectHeaderAction) },
            )
            LubianPanelWallMenuRenderer.Render(
                expanded = state.creativeMenuExpanded,
                entries = state.creativeEntries,
                onDismiss = { events.onToggleCreativeMenu(false) },
                onSelect = events.onSelectCreativeAction,
            )
        }
    }
}

private object LubianMessageFrameRenderer : MessageFrameRenderer {
    @Composable
    override fun Render(
        visuals: MessageVisuals,
        canExpandActions: Boolean,
        onToggleActions: () -> Unit,
        content: @Composable () -> Unit,
    ) {
        val scheme = MaterialTheme.colorScheme
        val extras = LocalThemeExtras.current
        val opacity = visuals.bubbleOpacity.coerceIn(0.3f, 1f)
        val topPad = if (visuals.sameSpeakerAsPrev) 0.dp else 6.dp
        val bg = when {
            visuals.isUser -> scheme.primary.copy(alpha = opacity)
            visuals.isPrivateNote -> scheme.tertiaryContainer.copy(alpha = opacity)
            visuals.isNarration -> scheme.surfaceVariant.copy(alpha = opacity * 0.85f)
            else -> scheme.surface.copy(alpha = opacity)
        }
        val fg = when {
            visuals.isUser -> extras.userBubbleContentColor
            visuals.isPrivateNote -> scheme.onTertiaryContainer
            else -> scheme.onSurface
        }
        val shape = RoundedCornerShape(
            topStart = if (visuals.sameSpeakerAsPrev && !visuals.isUser) 8.dp else 22.dp,
            topEnd = if (visuals.sameSpeakerAsPrev && visuals.isUser) 8.dp else 22.dp,
            bottomStart = if (visuals.sameSpeakerAsNext && !visuals.isUser) 8.dp else 22.dp,
            bottomEnd = if (visuals.sameSpeakerAsNext && visuals.isUser) 8.dp else 22.dp,
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topPad, start = if (visuals.isUser) 32.dp else 0.dp, end = if (!visuals.isUser && !visuals.isNarration) 12.dp else 0.dp)
                .background(bg, shape)
                .let { if (visuals.highlighted) it.border(2.5.dp, scheme.tertiary, shape) else it }
                .clickable(enabled = canExpandActions, onClick = onToggleActions),
            shape = RectangleShape,
            color = Color.Transparent,
            contentColor = fg,
        ) {
            Column {
                if (!visuals.sameSpeakerAsPrev && !visuals.isUser && !visuals.isNarration && !visuals.isPrivateNote) {
                    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        HText(
                            if (visuals.isAuthored) visuals.authorLabel.orEmpty() else visuals.characterName ?: "AI",
                            13, Modifier.weight(1f), weight = FontWeight.Black, color = scheme.secondary, maxLines = 1,
                        )
                        HText(relativeTimeLabel(visuals.createdAt), 11, weight = FontWeight.Medium, color = scheme.onSurfaceVariant)
                    }
                }
                content()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
private object LubianMessageActionsRenderer : MessageActionsRenderer {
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
        Column(
            Modifier.fillMaxWidth().padding(top = 6.dp, start = if (visuals.isUser) 32.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                primaryEntries.forEach { entry ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = scheme.surface,
                        onClick = { onSelectAction(entry.id) },
                        enabled = entry.enabled,
                    ) {
                        HText(
                            entry.shortLabel, 13,
                            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            weight = FontWeight.Bold,
                            color = if (entry.enabled) scheme.onSurface else scheme.onSurfaceVariant.copy(alpha = 0.45f),
                        )
                    }
                }
                if (moreEntries.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (moreExpanded) scheme.tertiary else scheme.surfaceVariant,
                        onClick = { onToggleMore(!moreExpanded) },
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            HText(
                                language.pick("更多", "更多"), 13,
                                weight = FontWeight.Bold,
                                color = if (moreExpanded) scheme.onTertiary else scheme.onSurface,
                            )
                            Icon(
                                if (moreExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                null, Modifier.size(16.dp),
                                tint = if (moreExpanded) scheme.onTertiary else scheme.onSurface,
                            )
                        }
                    }
                }
            }
            AnimatedVisibility(moreExpanded && moreEntries.isNotEmpty()) {
                FlowRow(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(scheme.surface).padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    moreEntries.forEach { entry ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (entry.destructive) scheme.errorContainer else scheme.surfaceVariant,
                            onClick = {
                                onToggleMore(false)
                                onSelectAction(entry.id)
                            },
                            enabled = entry.enabled,
                        ) {
                            HText(
                                entry.label, 13,
                                Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                weight = FontWeight.Bold,
                                color = when {
                                    !entry.enabled -> scheme.onSurfaceVariant.copy(alpha = 0.45f)
                                    entry.destructive -> scheme.onErrorContainer
                                    else -> scheme.onSurface
                                },
                            )
                        }
                    }
                }
            }
            if (versionCount > 1 || !versionBadge.isNullOrBlank() || !metricsLine.isNullOrBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (versionCount > 1) {
                        Row(Modifier.clip(RoundedCornerShape(12.dp)).background(scheme.surface).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onSelectPrevVersion, enabled = versionIndex > 0, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Default.ChevronLeft, language.pick("上一版", "上一版"), Modifier.size(16.dp))
                            }
                            HText("${versionIndex + 1}/$versionCount", 12, color = scheme.primary)
                            IconButton(onClick = onSelectNextVersion, enabled = versionIndex < versionCount - 1, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Default.ChevronRight, language.pick("下一版", "下一版"), Modifier.size(16.dp))
                            }
                        }
                    }
                    if (!versionBadge.isNullOrBlank()) LubianPageChrome.Tag(versionBadge)
                    if (!metricsLine.isNullOrBlank()) HText(metricsLine, 11, weight = FontWeight.Medium, color = scheme.onSurfaceVariant)
                }
            }
        }
    }
}

private object LubianPageChrome : ThemePageChrome {
    @Composable
    override fun PageTopBar(
        title: String,
        language: AppLanguage,
        onBack: () -> Unit,
        subtitle: String?,
        actions: (@Composable RowScope.() -> Unit)?,
    ) {
        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).statusBarsPadding()
                .padding(horizontal = Hearth.Edge, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HearthIconBlock(Icons.AutoMirrored.Filled.ArrowBack, language.pick("返回", "返回"), onBack)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                HText(title, 20, weight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
                if (!subtitle.isNullOrBlank()) HText(subtitle, 12, weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            if (actions != null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), content = actions)
        }
    }

    @Composable
    override fun BottomActionBar(content: @Composable RowScope.() -> Unit) {
        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).navigationBarsPadding().imePadding()
                .padding(horizontal = Hearth.Edge, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(Hearth.Gap),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }

    @Composable
    override fun SectionHeader(title: String, badge: String?, index: Int?, modifier: Modifier) {
        Row(modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp, start = 4.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            HText(title, 18, Modifier.weight(1f), weight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground)
            if (!badge.isNullOrBlank()) Tag(badge, filled = true)
        }
    }

    @Composable
    override fun FormCard(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
        HearthTile(modifier.fillMaxWidth(), plainTone(), padding = PaddingValues(18.dp), content = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
        })
    }

    @Composable
    override fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean, danger: Boolean, icon: ImageVector?) {
        val scheme = MaterialTheme.colorScheme
        Button(
            onClick = onClick,
            modifier = modifier.heightIn(min = 52.dp),
            enabled = enabled,
            shape = Hearth.BlockShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (danger) scheme.error else scheme.primary,
                contentColor = if (danger) scheme.onError else scheme.onPrimary,
            ),
        ) {
            if (icon != null) { Icon(icon, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
            HText(text, 16, weight = FontWeight.Black)
        }
    }

    @Composable
    override fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean, danger: Boolean, icon: ImageVector?) {
        val scheme = MaterialTheme.colorScheme
        Button(
            onClick = onClick,
            modifier = modifier.heightIn(min = 52.dp),
            enabled = enabled,
            shape = Hearth.BlockShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (danger) scheme.errorContainer else scheme.surface,
                contentColor = if (danger) scheme.onErrorContainer else scheme.onSurface,
            ),
        ) {
            if (icon != null) { Icon(icon, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
            HText(text, 15, weight = FontWeight.ExtraBold)
        }
    }

    @Composable
    override fun StyledField(
        value: String,
        onValueChange: (String) -> Unit,
        modifier: Modifier,
        label: String?,
        placeholder: String?,
        singleLine: Boolean,
        minLines: Int,
        maxLines: Int,
        isError: Boolean,
        enabled: Boolean,
        keyboardOptions: KeyboardOptions,
        visualTransformation: VisualTransformation,
    ) {
        val scheme = MaterialTheme.colorScheme
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            isError = isError,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            label = label?.let { { Text(it, fontWeight = FontWeight.Bold) } },
            placeholder = placeholder?.let { { Text(it) } },
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = scheme.surfaceVariant.copy(alpha = 0.45f),
                unfocusedContainerColor = scheme.surfaceVariant.copy(alpha = 0.45f),
                focusedBorderColor = scheme.primary,
                unfocusedBorderColor = Color.Transparent,
            ),
        )
    }

    @Composable
    override fun <T> SegmentPicker(options: List<Pair<T, String>>, selected: T?, onSelect: (T) -> Unit, modifier: Modifier) {
        val scheme = MaterialTheme.colorScheme
        Row(modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { (value, title) ->
                val on = value == selected
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (on) scheme.secondary else scheme.surfaceVariant)
                        .selectable(on, role = Role.RadioButton) { onSelect(value) }
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) { HText(title, 14, weight = FontWeight.Black, color = if (on) scheme.onSecondary else scheme.onSurface, align = TextAlign.Center) }
            }
        }
    }

    @Composable
    override fun ToggleRow(title: String, detail: String?, checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier) {
        Row(modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                HText(title, 16, weight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                if (!detail.isNullOrBlank()) HText(detail, 13, weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }

    @Composable
    override fun StepperRow(value: String, language: AppLanguage, onMinus: () -> Unit, onPlus: () -> Unit, minusEnabled: Boolean, plusEnabled: Boolean) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HearthIconBlock(Icons.Default.Remove, language.pick("減少", "减少"), onMinus, enabled = minusEnabled, tone = mutedTone())
            HText(value, 22, Modifier.widthIn(min = 56.dp), weight = FontWeight.Black, align = TextAlign.Center)
            HearthIconBlock(Icons.Default.Add, language.pick("增加", "增加"), onPlus, enabled = plusEnabled, tone = mutedTone())
        }
    }

    @Composable
    override fun RadioRow(selected: Boolean, title: String, subtitle: String?, enabled: Boolean, onClick: () -> Unit) {
        Row(Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = onClick, enabled = enabled)
            Column(Modifier.weight(1f).padding(start = 6.dp)) {
                HText(title, 16, weight = FontWeight.Black)
                if (!subtitle.isNullOrBlank()) HText(subtitle, 13, weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    @Composable
    override fun CheckRow(checked: Boolean, title: String, subtitle: String?, onClick: () -> Unit) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = checked, onCheckedChange = { onClick() })
            Column(Modifier.weight(1f).padding(start = 6.dp)) {
                HText(title, 16, weight = FontWeight.Black)
                if (!subtitle.isNullOrBlank()) HText(subtitle, 13, weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    @Composable
    override fun DialogFrame(
        onDismissRequest: () -> Unit,
        title: String,
        text: @Composable () -> Unit,
        confirmButton: (@Composable () -> Unit)?,
        dismissButton: (@Composable () -> Unit)?,
        danger: Boolean,
    ) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            shape = RoundedCornerShape(26.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = { HText(title, 20, weight = FontWeight.Black, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface) },
            text = text,
            confirmButton = { confirmButton?.invoke() },
            dismissButton = dismissButton,
        )
    }

    @Composable
    override fun Tag(text: String, modifier: Modifier, filled: Boolean, tone: Color) {
        val scheme = MaterialTheme.colorScheme
        Surface(modifier = modifier, shape = RoundedCornerShape(10.dp), color = if (filled) scheme.secondary else scheme.surfaceVariant) {
            HText(text, 12, Modifier.padding(horizontal = 9.dp, vertical = 4.dp), weight = FontWeight.Black, color = if (filled) scheme.onSecondary else tone)
        }
    }
}
