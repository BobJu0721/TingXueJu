package com.aichat.app.ui.themes.bingjing

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.UploadFile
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Shapes
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp as floatLerp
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
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

private const val POSTER_COUNT = 4
private val FloatingBarBottomInset = 98.dp

object BingjingThemeSpec : AppThemeSpec {
    override val id = AppThemeId.BINGJING
    override val nameTraditional = "冰鏡"
    override val nameSimplified = "冰镜"
    override val descriptionTraditional = "懸浮玻璃膠囊、極光氛圍底、翻頁海報與冰板卡片"
    override val descriptionSimplified = "悬浮玻璃胶囊、极光氛围底、翻页海报与冰板卡片"

    override fun colorScheme(dark: Boolean): ColorScheme = iceColorScheme(dark)
    override val typography: Typography = IceTypography
    override val shapes: Shapes = IceShapes

    override fun extras(dark: Boolean): ThemeExtras {
        val scheme = iceColorScheme(dark)
        return ThemeExtras(
            isDark = dark,
            barColor = Color.Transparent,
            userBubbleColor = if (dark) Color(0xFF1C5450).copy(alpha = 0.86f) else Color(0xFFD6EEE9).copy(alpha = 0.90f),
            userBubbleContentColor = scheme.onPrimaryContainer,
            aiBubbleColor = if (dark) Color(0xFF16303D).copy(alpha = 0.86f) else Color.White.copy(alpha = 0.86f),
            aiBubbleContentColor = scheme.onSurface,
            noteCardColor = scheme.surfaceVariant.copy(alpha = 0.72f),
            accentFill = scheme.primary,
            onAccentFill = scheme.onPrimary,
            markColor = scheme.primary,
            cardShape = RoundedCornerShape(24.dp),
            tileShape = RoundedCornerShape(20.dp),
            buttonShape = RoundedCornerShape(26.dp),
            fieldShape = RoundedCornerShape(18.dp),
            dialogShape = RoundedCornerShape(30.dp),
            userBubbleShape = RoundedCornerShape(24.dp, 24.dp, 8.dp, 24.dp),
            aiBubbleShape = RoundedCornerShape(24.dp, 24.dp, 24.dp, 8.dp),
            showChatAvatars = false,
            useGlassBackdrop = true,
            pageHorizontalPadding = 20.dp,
            cardSpacing = 10.dp,
        )
    }

    override fun previewPalette(dark: Boolean): ThemePreviewPalette {
        val scheme = iceColorScheme(dark)
        return ThemePreviewPalette(
            background = scheme.background,
            surface = scheme.surface,
            navSurface = if (dark) Color(0xCC132A36) else Color(0xCCF6FBFD),
            primary = scheme.primary,
            accent = scheme.secondary,
            ink = scheme.onBackground,
            userMsg = scheme.primaryContainer,
            aiMsg = scheme.surface,
            navLayout = PreviewNavLayout.FLOATING_PILL,
        )
    }

    override val rootNavigationRenderer: RootNavigationRenderer = BingjingGlassNavigationRenderer
    override val messageFrameRenderer: MessageFrameRenderer = BingjingMessageFrameRenderer
    override val messageActionsRenderer: MessageActionsRenderer = BingjingMessageActionsRenderer
    override val actionMenuRenderer: ActionMenuRenderer = BingjingActionMenuRenderer
    override val creativeMenuRenderer: ActionMenuRenderer = BingjingActionMenuRenderer
    override val conversationsLayoutRenderer: ConversationsLayoutRenderer = BingjingPosterConversationsRenderer
    override val profilesLayoutRenderer: ProfilesLayoutRenderer = BingjingCharacterDeckProfilesRenderer
    override val libraryLayoutRenderer: LibraryLayoutRenderer = BingjingLibraryRenderer
    override val settingsLayoutRenderer: SettingsLayoutRenderer = BingjingSettingsRenderer
    override val chatPageRenderer: ChatPageRenderer = BingjingChatPageRenderer
    override val pageChrome: ThemePageChrome = BingjingPageChrome

    @Composable
    override fun RootBackdrop(modifier: Modifier) {
        IceBackdrop("home", modifier)
    }

    @Composable
    override fun ChatBackdrop(hasBackgroundImage: Boolean, modifier: Modifier) {
        if (!hasBackgroundImage) {
            IceBackdrop("chat", modifier)
        } else {
            Box(modifier)
        }
    }
}

private object BingjingActionMenuRenderer : ActionMenuRenderer {
    @Composable
    override fun Render(
        expanded: Boolean,
        entries: List<MenuEntryUi>,
        onSelect: (String) -> Unit,
        onDismiss: () -> Unit,
    ) {
        DropdownMenu(expanded = expanded, onDismissRequest = onDismiss, border = iceMenuBorder()) {
            entries.forEach { entry ->
                DropdownMenuItem(
                    text = {
                        Text(
                            entry.label,
                            color = if (entry.destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    leadingIcon = entry.icon?.let { icon ->
                        {
                            Icon(
                                icon, null,
                                tint = if (entry.destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    },
                    enabled = entry.enabled,
                    onClick = {
                        onDismiss()
                        onSelect(entry.id)
                    },
                )
            }
        }
    }
}

private object BingjingGlassNavigationRenderer : RootNavigationRenderer {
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
        val glass = rememberGlassSource()
        val primary = MaterialTheme.colorScheme.primary
        val slots = remember { mutableStateListOf(Offset.Zero, Offset.Zero, Offset.Zero, Offset.Zero) }
        val labels = roots.map {
            when (it) {
                Screen.CONVERSATIONS -> language.pick("對話", "对话")
                Screen.CHARACTERS -> language.pick("角色", "角色")
                Screen.LIBRARY -> language.pick("資料庫", "资料库")
                else -> language.pick("設定", "设置")
            }
        }
        val icons = roots.map {
            when (it) {
                Screen.CONVERSATIONS -> Icons.Default.Forum
                Screen.CHARACTERS -> Icons.Default.TheaterComedy
                Screen.LIBRARY -> Icons.AutoMirrored.Filled.MenuBook
                else -> Icons.Default.Tune
            }
        }
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().glassSource(glass)) {
                content(PaddingValues(0.dp))
            }
            CompositionLocalProvider(LocalGlassSource provides glass) {
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    GlassPane(radius = 34.dp) {
                        Row(
                            Modifier
                                .padding(7.dp)
                                .selectableGroup()
                                .drawBehind {
                                    if (slots.size < roots.size) return@drawBehind
                                    val at = pagerPosition().coerceIn(0f, (roots.size - 1).toFloat())
                                    val from = slots[at.toInt()]
                                    val to = slots[minOf(at.toInt() + 1, roots.lastIndex)]
                                    val part = at - at.toInt()
                                    val left = floatLerp(from.x, to.x, part * part)
                                    val right = floatLerp(from.y, to.y, 1f - (1f - part) * (1f - part))
                                    if (right > left) drawGlassPill(primary, left, right)
                                },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            roots.forEachIndexed { index, screen ->
                                GlassTab(
                                    label = labels[index],
                                    icon = icons[index],
                                    selected = selected == screen,
                                    near = { (1f - abs(pagerPosition() - index)).coerceIn(0f, 1f) },
                                    onPlace = { left, right ->
                                        if (index < slots.size) slots[index] = Offset(left, right)
                                    },
                                    onClick = { onSelect(screen) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawGlassPill(tint: Color, left: Float, right: Float) {
    val radius = CornerRadius(size.height / 2)
    val line = 1.dp.toPx()
    drawRoundRect(
        Brush.verticalGradient(listOf(tint.copy(alpha = 0.24f), tint.copy(alpha = 0.13f))),
        Offset(left, 0f), Size(right - left, size.height), radius,
    )
    drawRoundRect(
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.08f))),
        Offset(left + line / 2, line / 2), Size(right - left - line, size.height - line), radius, style = Stroke(line),
    )
}

@Composable
private fun GlassTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    near: () -> Float,
    onPlace: (Float, Float) -> Unit,
    onClick: () -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary
    val plain = MaterialTheme.colorScheme.onSurface
    val painter = rememberVectorPainter(icon)
    Row(
        Modifier
            .height(54.dp)
            .widthIn(min = 58.dp)
            .onPlaced { onPlace(it.positionInParent().x, it.positionInParent().x + it.size.width) }
            .clip(CircleShape)
            .selectable(selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(25.dp).semantics { contentDescription = label; role = Role.Image }.drawBehind {
                with(painter) { draw(size, colorFilter = ColorFilter.tint(lerp(plain, primary, near()))) }
            },
        )
        Text(
            label,
            Modifier
                .clearAndSetSemantics { }
                .clipToBounds()
                .layout { measurable, constraints ->
                    val text = measurable.measure(constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity))
                    layout((text.width * near()).roundToInt(), text.height) { text.place(0, 0) }
                }
                .graphicsLayer { alpha = near() * near() }
                .padding(start = 9.dp, end = 3.dp),
            color = primary,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun IceLargeTitleHeader(
    title: String,
    countText: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(start = 22.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
            if (!countText.isNullOrBlank()) {
                Text(countText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        trailing?.invoke()
    }
}

@Composable
private fun IceAvatar(name: String, seed: String, size: androidx.compose.ui.unit.Dp) {
    Box(
        Modifier.size(size).clip(CircleShape).iceSurface(seed),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            iceMonogram(name),
            color = Color.White,
            fontSize = (size.value * 0.42f).sp,
            fontWeight = FontWeight.Light,
        )
    }
}

private object BingjingPosterConversationsRenderer : ConversationsLayoutRenderer {
    @Composable
    override fun Render(
        conversations: List<ConversationEntity>,
        language: AppLanguage,
        onNewChat: () -> Unit,
        onOpenConversation: (String) -> Unit,
        onRequestDelete: (ConversationEntity) -> Unit,
    ) {
        Box(Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0.dp),
                topBar = {
                    IceLargeTitleHeader(
                        title = language.pick("對話", "对话"),
                        countText = if (conversations.isEmpty()) null
                        else language.pick("${conversations.size} 則對話", "${conversations.size} 则对话"),
                    )
                },
            ) { padding ->
                if (conversations.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(padding).padding(bottom = FloatingBarBottomInset), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                            Text(language.pick("尚無對話記錄", "尚无对话记录"), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                language.pick("點右下角「＋」開啟新對話，\n或先到「角色」挑一位角色。", "点右下角「＋」开启新对话，\n或先到「角色」挑一位角色。"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                } else {
                    val recent = conversations.take(POSTER_COUNT)
                    val others = conversations.drop(POSTER_COUNT)
                    LazyColumn(
                        Modifier.fillMaxSize().padding(padding),
                        contentPadding = PaddingValues(top = 4.dp, bottom = FloatingBarBottomInset + 86.dp),
                    ) {
                        item(key = "posters") {
                            val pager = rememberPagerState { recent.size }
                            HorizontalPager(
                                state = pager,
                                contentPadding = PaddingValues(start = 20.dp, end = if (recent.size > 1) 84.dp else 20.dp),
                                pageSpacing = 14.dp,
                                key = { recent.getOrNull(it)?.id ?: it },
                            ) { page ->
                                recent.getOrNull(page)?.let { conversation ->
                                    ConversationPoster(
                                        conversation = conversation,
                                        drift = { page - pager.currentPage - pager.currentPageOffsetFraction },
                                        onClick = { onOpenConversation(conversation.id) },
                                        onLongClick = { onRequestDelete(conversation) },
                                    )
                                }
                            }
                        }
                        if (others.isNotEmpty()) {
                            item(key = "others-title") {
                                Text(
                                    language.pick("更早的對話", "更早的对话"),
                                    Modifier.padding(start = 24.dp, end = 20.dp, top = 20.dp, bottom = 10.dp),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            itemsIndexed(others, key = { _, it -> it.id }) { index, conversation ->
                                val shape = iceStackedShape(index, others.size)
                                @OptIn(ExperimentalFoundationApi::class)
                                Box(
                                    Modifier
                                        .padding(start = 20.dp, end = 20.dp, bottom = 3.dp)
                                        .fillMaxWidth()
                                        .icePanel(shape)
                                        .clip(shape)
                                        .combinedClickable(
                                            onClick = { onOpenConversation(conversation.id) },
                                            onLongClick = { onRequestDelete(conversation) },
                                        ),
                                ) {
                                    Row(
                                        Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(horizontal = 16.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        IceAvatar(conversation.title, conversation.id, size = 46.dp)
                                        Text(
                                            conversation.title,
                                            Modifier.weight(1f).padding(horizontal = 14.dp),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            relativeTimeLabel(conversation.updatedAt),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                        item(key = "hint") {
                            Text(
                                language.pick("點擊開啟對話，長按刪除", "点击开启对话，长按删除"),
                                Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 18.dp),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 20.dp, bottom = FloatingBarBottomInset)
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                    .clickable(role = Role.Button, onClick = onNewChat),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Add, language.pick("新增對話", "新增对话"), Modifier.size(28.dp), tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ConversationPoster(
    conversation: ConversationEntity,
    drift: () -> Float,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val shape = RoundedCornerShape(32.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .height(336.dp)
            .clip(shape)
            .iceSurface(conversation.id)
            .border(1.dp, Color.White.copy(alpha = 0.32f), shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        Text(
            iceMonogram(conversation.title),
            Modifier
                .align(Alignment.TopStart)
                .graphicsLayer { translationX = drift().coerceIn(-1f, 1f) * 56.dp.toPx() }
                .padding(start = 24.dp, top = 18.dp)
                .clearAndSetSemantics { },
            color = Color.White.copy(alpha = 0.88f),
            fontSize = 104.sp,
            lineHeight = 124.sp,
            fontWeight = FontWeight.Thin,
        )
        Column(Modifier.align(Alignment.BottomStart).padding(24.dp)) {
            Text(
                conversation.title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                relativeTimeLabel(conversation.updatedAt),
                Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.86f),
                maxLines = 1,
            )
        }
    }
}

private object BingjingCharacterDeckProfilesRenderer : ProfilesLayoutRenderer {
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
        val countLabel = if (isCharacter) language.pick("${profiles.size} 位角色", "${profiles.size} 位角色") else "${profiles.size} 個"
        val addLabel = language.pick("新增$title", "新增$title")
        Box(Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0.dp),
                topBar = {
                    IceLargeTitleHeader(
                        title = title,
                        countText = if (profiles.isEmpty()) null else countLabel,
                        trailing = {
                            Box(
                                Modifier.size(48.dp).icePanel(CircleShape).clip(CircleShape).clickable(onClick = onImport),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.UploadFile, language.pick("匯入文件", "导入文件"), Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
                            }
                        },
                    )
                },
            ) { padding ->
                if (profiles.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(padding).padding(bottom = FloatingBarBottomInset), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                            Text(language.pick("還沒有$title", "还没有$title"), style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                language.pick("按右下角＋手動建立，或從右上角匯入 TXT、JSON、DOCX 文件交給 AI 整理。", "按右下角＋手动建立，或从右上角导入 TXT、JSON、DOCX 文件交给 AI 整理。"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = onAdd, shape = RoundedCornerShape(26.dp)) { Text(addLabel) }
                        }
                    }
                } else {
                    CharacterDeck(
                        profiles = profiles,
                        canChat = isCharacter,
                        language = language,
                        addLabel = addLabel,
                        onAdd = onAdd,
                        onEdit = onEdit,
                        onStartChat = onStartChat,
                        onRequestDelete = onRequestDelete,
                        modifier = Modifier.fillMaxSize().padding(padding).navigationBarsPadding().padding(bottom = FloatingBarBottomInset),
                    )
                }
            }
        }
    }
}

@Composable
private fun CharacterDeck(
    profiles: List<ProfileEntity>,
    canChat: Boolean,
    language: AppLanguage,
    addLabel: String,
    onAdd: () -> Unit,
    onEdit: (ProfileEntity) -> Unit,
    onStartChat: (String) -> Unit,
    onRequestDelete: (ProfileEntity) -> Unit,
    modifier: Modifier,
) {
    var selectedProfileId by remember { mutableStateOf<String?>(profiles.firstOrNull()?.id) }
    val pager = rememberPagerState(initialPage = profiles.indexOfFirst { it.id == selectedProfileId }.coerceAtLeast(0)) { profiles.size }
    val strip = rememberLazyListState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(profiles) {
        val targetIndex = profiles.indexOfFirst { it.id == selectedProfileId }
        if (targetIndex >= 0 && targetIndex != pager.currentPage) {
            pager.scrollToPage(targetIndex)
        } else if (targetIndex < 0 && profiles.isNotEmpty()) {
            selectedProfileId = profiles[pager.currentPage.coerceIn(0, profiles.lastIndex)].id
        }
    }
    LaunchedEffect(pager.settledPage, profiles) {
        profiles.getOrNull(pager.settledPage)?.let { selectedProfileId = it.id }
        if (profiles.isNotEmpty()) strip.animateScrollToItem(pager.settledPage.coerceIn(0, profiles.lastIndex))
    }
    BoxWithConstraints(modifier) {
        val posterHeight = (maxHeight - 104.dp).coerceIn(320.dp, 620.dp)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            HorizontalPager(
                state = pager,
                modifier = Modifier.fillMaxWidth().height(posterHeight),
                contentPadding = PaddingValues(horizontal = 34.dp),
                pageSpacing = 12.dp,
                key = { profiles.getOrNull(it)?.id ?: it },
            ) { page ->
                profiles.getOrNull(page)?.let { profile ->
                    CharacterPoster(
                        profile = profile,
                        canChat = canChat,
                        language = language,
                        onEdit = { onEdit(profile) },
                        onChat = { onStartChat(profile.id) },
                        onLongClick = { onRequestDelete(profile) },
                        drift = { page - pager.currentPage - pager.currentPageOffsetFraction },
                        modifier = Modifier.fillMaxSize().graphicsLayer {
                            val away = ((pager.currentPage - page) + pager.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                            scaleX = 1f - 0.05f * away
                            scaleY = 1f - 0.08f * away
                        },
                    )
                }
            }
            val ring = MaterialTheme.colorScheme.primary
            LazyRow(
                state = strip,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .drawWithContent {
                        drawContent()
                        val layout = strip.layoutInfo
                        val first = layout.visibleItemsInfo.firstOrNull { it.index < profiles.size } ?: return@drawWithContent
                        val line = 2.dp.toPx()
                        val stride = first.size + layout.mainAxisItemSpacing
                        val x = first.offset - layout.viewportStartOffset +
                            (pager.currentPage + pager.currentPageOffsetFraction - first.index) * stride
                        drawRoundRect(
                            ring,
                            Offset(x + line / 2, (size.height - first.size + line) / 2),
                            Size(first.size - line, first.size - line),
                            CornerRadius(20.dp.toPx()),
                            Stroke(line),
                        )
                    },
                contentPadding = PaddingValues(horizontal = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                itemsIndexed(profiles, key = { _, it -> it.id }) { index, profile ->
                    val shape = RoundedCornerShape(21.dp)
                    Box(
                        Modifier
                            .size(62.dp)
                            .clip(shape)
                            .clickable {
                                selectedProfileId = profile.id
                                scope.launch { pager.animateScrollToPage(index) }
                            }
                            .semantics { contentDescription = language.pick("看${profile.name}", "看${profile.name}") },
                        contentAlignment = Alignment.Center,
                    ) { IceAvatar(profile.name, profile.id, size = 52.dp) }
                }
                item(key = "add") {
                    Box(
                        Modifier.size(48.dp).icePanel(CircleShape).clip(CircleShape).clickable(onClick = onAdd),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Default.Add, addLabel, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary) }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CharacterPoster(
    profile: ProfileEntity,
    canChat: Boolean,
    language: AppLanguage,
    onEdit: () -> Unit,
    onChat: () -> Unit,
    onLongClick: () -> Unit,
    drift: () -> Float,
    modifier: Modifier,
) {
    val shape = RoundedCornerShape(36.dp)
    BoxWithConstraints(
        modifier
            .clip(shape)
            .iceSurface(profile.id)
            .border(1.dp, Color.White.copy(alpha = 0.32f), shape)
            .combinedClickable(onClick = onEdit, onLongClick = onLongClick),
    ) {
        if (maxHeight > 380.dp) {
            val sizeSp = maxHeight.value * 0.25f
            Text(
                iceMonogram(profile.name),
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = maxHeight * 0.06f)
                    .graphicsLayer { translationX = drift().coerceIn(-1f, 1f) * 72.dp.toPx() }
                    .clearAndSetSemantics { },
                color = Color.White.copy(alpha = 0.85f),
                fontSize = sizeSp.sp,
                lineHeight = (sizeSp * 1.2f).sp,
                fontWeight = FontWeight.Thin,
            )
        }
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(24.dp)) {
            Text(
                profile.name,
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (profile.summary.isNotBlank()) {
                Text(
                    profile.summary,
                    Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (canChat) {
                    Button(
                        onClick = onChat,
                        modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(Color(0xFFDDF1F7), Color(0xFF0B1A24)),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, language.pick("開始聊天", "开始聊天"), Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(language.pick("聊天", "聊天"), style = MaterialTheme.typography.titleMedium)
                    }
                }
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                        .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                        .clickable(onClick = onEdit),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Default.Edit, language.pick("編輯", "编辑"), Modifier.size(22.dp), tint = Color.White) }
            }
        }
    }
}

private object BingjingLibraryRenderer : LibraryLayoutRenderer {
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
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0.dp),
            topBar = { IceLargeTitleHeader(language.pick("資料庫", "资料库")) },
        ) { padding ->
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 20.dp, top = 4.dp, end = 20.dp, bottom = FloatingBarBottomInset + 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "worlds") {
                    val shape = RoundedCornerShape(32.dp)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 188.dp)
                            .clip(shape)
                            .clickable(onClick = onOpenWorldSets)
                            .iceSurface("world-sets", 200f)
                            .border(1.dp, Color.White.copy(alpha = 0.32f), shape)
                            .padding(24.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.align(Alignment.TopStart).size(38.dp), tint = Color.White)
                        Row(Modifier.align(Alignment.BottomStart).padding(top = 62.dp), verticalAlignment = Alignment.Bottom) {
                            Column(Modifier.weight(1f)) {
                                Text(language.pick("世界設定集", "世界设定集"), style = MaterialTheme.typography.headlineMedium, color = Color.White)
                                Text(language.pick("地點、人物關係與規則", "地点、人物关系与规则"), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.88f))
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(26.dp), tint = Color.White)
                        }
                    }
                }
                item(key = "persona-title") {
                    Row(
                        Modifier.padding(start = 4.dp, top = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Persona", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                            Text(
                                language.pick("Persona 可以不存在，不影響一般聊天。", "Persona 可以不存在，不影响一般聊天。"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Box(Modifier.size(48.dp).icePanel(CircleShape).clip(CircleShape).clickable(onClick = onImportPersona), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.UploadFile, language.pick("匯入 Persona", "导入 Persona"), Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                        Box(Modifier.size(48.dp).icePanel(CircleShape).clip(CircleShape).clickable(onClick = onAddPersona), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Add, language.pick("新增 Persona", "新增 Persona"), Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                if (personas.isEmpty()) {
                    item(key = "persona-empty") {
                        Box(Modifier.fillMaxWidth().icePanel()) {
                            Text(
                                language.pick("尚未建立 Persona。你仍然可以不指定身份直接聊天。", "尚未建立 Persona。你仍然可以不指定身份直接聊天。"),
                                Modifier.padding(20.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                itemsIndexed(personas, key = { _, it -> it.id }) { index, persona ->
                    val shape = iceStackedShape(index, personas.size)
                    @OptIn(ExperimentalFoundationApi::class)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .icePanel(shape)
                            .clip(shape)
                            .combinedClickable(
                                onClick = { onEditPersona(persona) },
                                onLongClick = { onRequestDeletePersona(persona) },
                            )
                            .heightIn(min = 76.dp)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IceAvatar(persona.name, persona.id, size = 48.dp)
                        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                            Text(persona.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (persona.summary.isNotBlank()) {
                                Text(persona.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

private object BingjingSettingsRenderer : SettingsLayoutRenderer {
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
            contentWindowInsets = WindowInsets(0.dp),
            topBar = { IceLargeTitleHeader(language.pick("設定", "设置")) },
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = FloatingBarBottomInset + 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (apiEntry != null) {
                    val shape = RoundedCornerShape(32.dp)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 156.dp)
                            .clip(shape)
                            .clickable(enabled = apiEntry.enabled, onClick = apiEntry.onClick)
                            .iceSurface("connection", 176f)
                            .background(Color(0x40061219))
                            .border(1.dp, Color.White.copy(alpha = 0.32f), shape)
                            .padding(24.dp),
                        contentAlignment = Alignment.BottomStart,
                    ) {
                        Icon(Icons.Default.Hub, null, Modifier.align(Alignment.TopEnd).size(34.dp), tint = Color.White)
                        Column(Modifier.padding(top = 44.dp)) {
                            Text(apiEntry.title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                            if (!apiEntry.subtitle.isNullOrBlank()) {
                                Text(apiEntry.subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.92f))
                            }
                        }
                    }
                }
                Text(
                    language.pick("一般", "一般"),
                    Modifier.padding(start = 4.dp, top = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val groupCount = otherEntries.size + 1
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    otherEntries.forEachIndexed { idx, entry ->
                        val shape = iceStackedShape(idx, groupCount)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .icePanel(shape)
                                .clip(shape)
                                .clickable(enabled = entry.enabled, onClick = entry.onClick)
                                .heightIn(min = 76.dp)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) { Icon(entry.icon, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer) }
                            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                                Text(entry.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                if (!entry.subtitle.isNullOrBlank()) {
                                    Text(entry.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                }
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Box {
                        val shape = iceStackedShape(otherEntries.size, groupCount)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .icePanel(shape)
                                .clip(shape)
                                .clickable { languageMenu = true }
                                .heightIn(min = 76.dp)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) { Icon(Icons.Default.Public, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer) }
                            Text(language.pick("語言", "语言"), Modifier.weight(1f).padding(horizontal = 14.dp), style = MaterialTheme.typography.titleMedium)
                            Surface(shape = RoundedCornerShape(99.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)) {
                                Text(pendingLanguage.label, Modifier.padding(horizontal = 12.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        DropdownMenu(languageMenu, { languageMenu = false }, border = iceMenuBorder()) {
                            AppLanguage.entries.forEach { option ->
                                DropdownMenuItem({ Text(option.label) }, { onSelectPendingLanguage(option); languageMenu = false })
                            }
                        }
                    }
                }
                Button(
                    onClick = onApplyLanguage,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).heightIn(min = 54.dp),
                    enabled = pendingLanguage != language,
                    shape = RoundedCornerShape(26.dp),
                ) { Text(language.pick("套用語言", "应用语言"), style = MaterialTheme.typography.titleMedium) }
                Row(Modifier.padding(horizontal = 6.dp, vertical = 10.dp)) {
                    Icon(Icons.Default.Lock, null, Modifier.padding(top = 2.dp).size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        footerNote,
                        Modifier.padding(start = 10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private object BingjingChatPageRenderer : ChatPageRenderer {
    @Composable
    override fun Render(
        state: ChatPageUi,
        events: ChatPageEvents,
        backgroundLayer: @Composable () -> Unit,
        timeline: @Composable (modifier: Modifier, contentPadding: PaddingValues, rowStyle: ChatRowStyle) -> Unit,
    ) {
        val scheme = MaterialTheme.colorScheme
        val density = LocalDensity.current
        val glass = rememberGlassSource()
        var topBarHeightPx by remember { mutableIntStateOf(0) }
        var bottomBarHeightPx by remember { mutableIntStateOf(0) }
        val topInset = with(density) { topBarHeightPx.toDp() }
        val bottomInset = with(density) { bottomBarHeightPx.toDp() }

        Box(Modifier.fillMaxSize().background(scheme.background)) {
            // Content layer sampled by floating glass top bar & bottom composer.
            Box(Modifier.fillMaxSize().glassSource(glass)) {
                if (!state.hasBackgroundImage) {
                    IceBackdrop(state.characterSeed.ifBlank { "chat" })
                }
                backgroundLayer()
                timeline(
                    Modifier.fillMaxSize(),
                    PaddingValues(
                        start = 14.dp,
                        top = topInset + if (state.legacyIncomplete) 56.dp else 14.dp,
                        end = 14.dp,
                        bottom = bottomInset + 14.dp,
                    ),
                    ChatRowStyle(itemSpacing = 12.dp, horizontalPadding = 14.dp),
                )
            }
            // Floating glass top bar.
            CompositionLocalProvider(LocalGlassSource provides glass) {
                GlassPane(
                    Modifier
                        .align(Alignment.TopCenter)
                        .onSizeChanged { topBarHeightPx = it.height }
                        .statusBarsPadding()
                        .padding(start = 12.dp, end = 12.dp, top = 6.dp)
                        .fillMaxWidth(),
                    radius = 32.dp,
                ) {
                    Column {
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = events.onBack, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, state.language.pick("返回", "返回"), tint = scheme.onSurface)
                            }
                            Column(
                                Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(onClick = events.onRequestRename)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(state.title, style = MaterialTheme.typography.titleMedium, color = scheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Box {
                                IconButton(onClick = { events.onToggleMoreMenu(true) }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Default.MoreVert, state.language.pick("更多對話功能", "更多对话功能"), tint = scheme.primary)
                                }
                                BingjingActionMenuRenderer.Render(
                                    expanded = state.moreMenuExpanded,
                                    entries = state.headerActions.map { MenuEntryUi(id = it.id, label = it.label, icon = it.icon) },
                                    onDismiss = { events.onToggleMoreMenu(false) },
                                    onSelect = { id -> state.headerActions.firstOrNull { it.id == id }?.let(events.onSelectHeaderAction) },
                                )
                            }
                        }
                        AnimatedVisibility(state.searchActive) {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = state.searchQuery,
                                        onValueChange = events.onSearchQueryChange,
                                        modifier = Modifier.weight(1f).focusRequester(state.searchFocusRequester),
                                        placeholder = { Text(state.language.pick("搜尋目前分支的訊息…", "搜索当前分支的消息…")) },
                                        leadingIcon = { Icon(Icons.Default.Search, null) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(18.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = icePanelColor(),
                                            unfocusedContainerColor = icePanelColor(),
                                            focusedBorderColor = scheme.primary,
                                            unfocusedBorderColor = scheme.outline.copy(alpha = 0.55f),
                                        ),
                                    )
                                    IconButton(onClick = events.onCloseSearch) {
                                        Icon(Icons.Default.Close, state.language.pick("關閉搜尋", "关闭搜索"))
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        if (state.searchQuery.isNotBlank() && state.searchHits.isEmpty()) {
                                            state.language.pick("找不到符合的訊息", "找不到符合的消息")
                                        } else {
                                            state.language.pick(
                                                "第 ${if (state.searchHits.isEmpty()) 0 else state.searchCurrentIndex + 1} / ${state.searchHits.size} 則",
                                                "第 ${if (state.searchHits.isEmpty()) 0 else state.searchCurrentIndex + 1} / ${state.searchHits.size} 则",
                                            )
                                        },
                                        Modifier.weight(1f).padding(start = 6.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = scheme.onSurface,
                                    )
                                    IconButton(onClick = events.onPreviousSearchResult, enabled = state.searchHits.isNotEmpty()) {
                                        Icon(Icons.Default.KeyboardArrowUp, state.language.pick("上一則", "上一则"))
                                    }
                                    IconButton(onClick = events.onNextSearchResult, enabled = state.searchHits.isNotEmpty()) {
                                        Icon(Icons.Default.KeyboardArrowDown, state.language.pick("下一則", "下一则"))
                                    }
                                    Box {
                                        TextButton(
                                            onClick = { events.onToggleSearchResultsMenu(state.searchHits.isNotEmpty()) },
                                            enabled = state.searchHits.isNotEmpty(),
                                        ) { Text(state.language.pick("結果", "结果")) }
                                        DropdownMenu(
                                            expanded = state.searchActive && state.searchResultsMenuExpanded,
                                            onDismissRequest = { events.onToggleSearchResultsMenu(false) },
                                            border = iceMenuBorder(),
                                        ) {
                                            LazyColumn(Modifier.width(state.searchMenuWidth).height(state.searchMenuHeight)) {
                                                itemsIndexed(state.searchHits, key = { _, hit -> hit.messageId }) { index, hit ->
                                                    DropdownMenuItem(
                                                        text = { Text(hit.snippet, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                                                        onClick = { events.onSelectSearchResult(index) },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // Floating glass bottom composer: input on top, creative + model + send below.
                GlassPane(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .onSizeChanged { bottomBarHeightPx = it.height }
                        .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                        .padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
                        .fillMaxWidth(),
                    radius = 32.dp,
                ) {
                    Column(Modifier.padding(6.dp)) {
                        OutlinedTextField(
                            value = state.input,
                            onValueChange = events.onInputChange,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text(state.language.pick("輸入訊息", "输入消息")) },
                            maxLines = 5,
                            textStyle = MaterialTheme.typography.bodyLarge,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedPlaceholderColor = scheme.onSurfaceVariant,
                                unfocusedPlaceholderColor = scheme.onSurfaceVariant,
                            ),
                        )
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box {
                                IconButton(
                                    onClick = { events.onToggleCreativeMenu(true) },
                                    enabled = !state.streaming,
                                    modifier = Modifier.size(48.dp),
                                ) { Icon(Icons.Default.AutoAwesome, state.language.pick("創作", "创作"), Modifier.size(23.dp)) }
                                BingjingActionMenuRenderer.Render(
                                    expanded = state.creativeMenuExpanded,
                                    entries = state.creativeEntries,
                                    onDismiss = { events.onToggleCreativeMenu(false) },
                                    onSelect = events.onSelectCreativeAction,
                                )
                            }
                            Box(Modifier.weight(1f)) {
                                Row(
                                    Modifier.clip(CircleShape).clickable(onClick = events.onOpenModels).heightIn(min = 48.dp).padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Default.Bolt, null, Modifier.size(17.dp), tint = scheme.primary)
                                    Text(
                                        state.modelName,
                                        Modifier.padding(start = 6.dp).weight(1f, fill = false),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = scheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Box(
                                Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (state.streaming) scheme.error else scheme.primary)
                                    .clickable { if (state.streaming) events.onStopStreaming() else events.onSend() },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    if (state.streaming) Icons.Default.Stop else Icons.AutoMirrored.Filled.Send,
                                    if (state.streaming) state.language.pick("停止", "停止") else state.language.pick("送出", "发送"),
                                    tint = if (state.streaming) scheme.onError else scheme.onPrimary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private object BingjingMessageFrameRenderer : MessageFrameRenderer {
    @Composable
    override fun Render(
        visuals: MessageVisuals,
        canExpandActions: Boolean,
        onToggleActions: () -> Unit,
        content: @Composable () -> Unit,
    ) {
        val scheme = MaterialTheme.colorScheme
        val extras = LocalThemeExtras.current
        val shape = RoundedCornerShape(24.dp)
        val panelBg = when {
            visuals.isUser -> userPanelColor(visuals.bubbleOpacity)
            visuals.isPrivateNote -> scheme.surfaceVariant.copy(alpha = 0.65f)
            else -> messagePanelColor(visuals.bubbleOpacity)
        }
        val baseModifier = Modifier
            .fillMaxWidth()
            .padding(
                start = if (visuals.isUser) 36.dp else 0.dp,
                end = if (!visuals.isUser && !visuals.isNarration) 12.dp else 0.dp,
            )
            .let { mod ->
                when {
                    visuals.isNarration -> mod
                    visuals.isPrivateNote -> mod.background(panelBg, shape).dashedIce(24.dp)
                    else -> mod.icePanel(shape, panelBg)
                }
            }
            .let { mod ->
                if (visuals.highlighted) mod.border(2.dp, scheme.primary, shape) else mod
            }
            .clickable(enabled = canExpandActions, onClick = onToggleActions)

        Surface(
            modifier = baseModifier,
            shape = androidx.compose.ui.graphics.RectangleShape,
            color = Color.Transparent,
            contentColor = if (visuals.isUser) extras.userBubbleContentColor else scheme.onSurface,
        ) {
            Column {
                if (!visuals.isUser && !visuals.isNarration && !visuals.isPrivateNote) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = scheme.primary.copy(alpha = 0.14f),
                        ) {
                            Text(
                                if (visuals.isAuthored) visuals.authorLabel.orEmpty() else visuals.characterName ?: "AI",
                                Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.primary,
                                maxLines = 1,
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Text(relativeTimeLabel(visuals.createdAt), style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                    }
                }
                content()
            }
        }
    }
}

private object BingjingMessageActionsRenderer : MessageActionsRenderer {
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
            Modifier.fillMaxWidth().padding(top = 6.dp, start = if (visuals.isUser) 36.dp else 0.dp),
            horizontalAlignment = if (visuals.isUser) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                Modifier.icePanel(CircleShape).padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                primaryEntries.forEach { entry ->
                    IconButton(onClick = { onSelectAction(entry.id) }, enabled = entry.enabled, modifier = Modifier.size(40.dp)) {
                        if (entry.icon != null) {
                            Icon(entry.icon, entry.label, Modifier.size(18.dp), tint = if (entry.enabled) scheme.onSurface else scheme.onSurfaceVariant.copy(alpha = 0.4f))
                        } else {
                            Text(entry.shortLabel, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                if (moreEntries.isNotEmpty()) {
                    Box {
                        IconButton(onClick = { onToggleMore(true) }, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.MoreHoriz, language.pick("更多", "更多"), Modifier.size(19.dp), tint = scheme.onSurface)
                        }
                        BingjingActionMenuRenderer.Render(
                            expanded = moreExpanded,
                            entries = moreEntries,
                            onDismiss = { onToggleMore(false) },
                            onSelect = onSelectAction,
                        )
                    }
                }
            }
            if (versionCount > 1 || !versionBadge.isNullOrBlank() || !metricsLine.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (versionCount > 1) {
                        Row(Modifier.icePanel(CircleShape).padding(horizontal = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onSelectPrevVersion, enabled = versionIndex > 0, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Default.ChevronLeft, language.pick("上一版", "上一版"), Modifier.size(16.dp))
                            }
                            Text("${versionIndex + 1}/$versionCount", style = MaterialTheme.typography.labelSmall, color = scheme.primary)
                            IconButton(onClick = onSelectNextVersion, enabled = versionIndex < versionCount - 1, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Default.ChevronRight, language.pick("下一版", "下一版"), Modifier.size(16.dp))
                            }
                        }
                    }
                    if (!versionBadge.isNullOrBlank()) {
                        Surface(shape = CircleShape, color = scheme.primary.copy(alpha = 0.14f)) {
                            Text(versionBadge, Modifier.padding(horizontal = 8.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall, color = scheme.primary)
                        }
                    }
                    if (!metricsLine.isNullOrBlank()) {
                        Text(metricsLine, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

private object BingjingPageChrome : ThemePageChrome {
    @Composable
    override fun PageTopBar(
        title: String,
        language: AppLanguage,
        onBack: () -> Unit,
        subtitle: String?,
        actions: (@Composable RowScope.() -> Unit)?,
    ) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(48.dp).icePanel(CircleShape).clip(CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, language.pick("返回", "返回"), tint = MaterialTheme.colorScheme.onSurface)
            }
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (actions != null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), content = actions)
        }
    }

    @Composable
    override fun BottomActionBar(content: @Composable RowScope.() -> Unit) {
        Row(
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }

    @Composable
    override fun SectionHeader(title: String, badge: String?, index: Int?, modifier: Modifier) {
        Row(modifier.fillMaxWidth().padding(start = 4.dp, top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            if (!badge.isNullOrBlank()) Tag(badge)
        }
    }

    @Composable
    override fun FormCard(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
        Column(modifier.fillMaxWidth().icePanel().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
    }

    @Composable
    override fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean, danger: Boolean, icon: ImageVector?) {
        val scheme = MaterialTheme.colorScheme
        Button(
            onClick = onClick,
            modifier = modifier.heightIn(min = 52.dp),
            enabled = enabled,
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (danger) scheme.error else scheme.primary,
                contentColor = if (danger) scheme.onError else scheme.onPrimary,
            ),
        ) {
            if (icon != null) { Icon(icon, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
            Text(text, style = MaterialTheme.typography.titleMedium)
        }
    }

    @Composable
    override fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean, danger: Boolean, icon: ImageVector?) {
        val scheme = MaterialTheme.colorScheme
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.heightIn(min = 52.dp),
            enabled = enabled,
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.dp, if (danger) scheme.error else scheme.outline.copy(alpha = 0.6f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = if (danger) scheme.error else scheme.onSurface),
        ) {
            if (icon != null) { Icon(icon, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
            Text(text, style = MaterialTheme.typography.titleMedium)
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
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            isError = isError,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            label = label?.let { { Text(it) } },
            placeholder = placeholder?.let { { Text(it) } },
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = icePanelColor(),
                unfocusedContainerColor = icePanelColor(),
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
            ),
        )
    }

    @Composable
    override fun <T> SegmentPicker(options: List<Pair<T, String>>, selected: T?, onSelect: (T) -> Unit, modifier: Modifier) {
        SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
            options.forEachIndexed { idx, (value, title) ->
                SegmentedButton(
                    selected = value == selected,
                    onClick = { onSelect(value) },
                    shape = SegmentedButtonDefaults.itemShape(idx, options.size),
                ) { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
        }
    }

    @Composable
    override fun ToggleRow(title: String, detail: String?, checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier) {
        Row(
            modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                if (!detail.isNullOrBlank()) Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }

    @Composable
    override fun StepperRow(value: String, language: AppLanguage, onMinus: () -> Unit, onPlus: () -> Unit, minusEnabled: Boolean, plusEnabled: Boolean) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(44.dp).icePanel(CircleShape).clip(CircleShape).clickable(enabled = minusEnabled, onClick = onMinus), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Remove, language.pick("減少", "减少"))
            }
            Text(value, Modifier.widthIn(min = 56.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleLarge)
            Box(Modifier.size(44.dp).icePanel(CircleShape).clip(CircleShape).clickable(enabled = plusEnabled, onClick = onPlus), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Add, language.pick("增加", "增加"))
            }
        }
    }

    @Composable
    override fun RadioRow(selected: Boolean, title: String, subtitle: String?, enabled: Boolean, onClick: () -> Unit) {
        Row(Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = onClick, enabled = enabled)
            Column(Modifier.weight(1f).padding(start = 6.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    @Composable
    override fun CheckRow(checked: Boolean, title: String, subtitle: String?, onClick: () -> Unit) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = checked, onCheckedChange = { onClick() })
            Column(Modifier.weight(1f).padding(start = 6.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
        val shape = RoundedCornerShape(30.dp)
        AlertDialog(
            onDismissRequest = onDismissRequest,
            modifier = Modifier.border(1.dp, icePanelBorder(), shape),
            shape = shape,
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            title = { ProvideTextStyle(MaterialTheme.typography.titleLarge) { Text(title) } },
            text = text,
            confirmButton = { confirmButton?.invoke() },
            dismissButton = dismissButton,
        )
    }

    @Composable
    override fun Tag(text: String, modifier: Modifier, filled: Boolean, tone: Color) {
        val scheme = MaterialTheme.colorScheme
        Surface(
            modifier = modifier,
            shape = CircleShape,
            color = if (filled) scheme.primary else scheme.primary.copy(alpha = 0.14f),
        ) {
            Text(
                text,
                Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall,
                color = if (filled) scheme.onPrimary else tone,
                maxLines = 1,
            )
        }
    }
}
