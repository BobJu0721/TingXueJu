package com.aichat.app.ui.themes.jiange

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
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
import kotlin.math.abs

private const val BooksPerShelf = 3
private val TokenCord = 24.dp
private val DoorTop = 112.dp
private val SwordHiltWidth = 82.dp
private val SwordTipWidth = 26.dp
private val BladeHeight = 54.dp

object JiangeThemeSpec : AppThemeSpec {
    override val id = AppThemeId.JIANGE
    override val nameTraditional = "劍閣"
    override val nameSimplified = "剑阁"
    override val descriptionTraditional = "橫劍導覽、開卷書架、腰牌人物與木軸捲軸"
    override val descriptionSimplified = "横剑导航、开卷书架、腰牌人物与木轴卷轴"

    override fun colorScheme(dark: Boolean): ColorScheme = pavilionColorScheme(dark)
    override val typography: Typography = PavilionTypography
    override val shapes: Shapes = PavilionShapes

    override fun extras(dark: Boolean): ThemeExtras {
        val scheme = pavilionColorScheme(dark)
        return ThemeExtras(
            isDark = dark,
            barColor = scheme.background,
            userBubbleColor = pavilionUserPanel(dark),
            userBubbleContentColor = scheme.onBackground,
            aiBubbleColor = scheme.surfaceContainer,
            aiBubbleContentColor = scheme.onBackground,
            noteCardColor = scheme.surfaceVariant,
            accentFill = pavilionGilt(dark),
            onAccentFill = pavilionOnGilt(dark),
            markColor = if (dark) Gilt else Color(0xFF7D4F1C),
            cardShape = RoundedCornerShape(6.dp),
            tileShape = RoundedCornerShape(4.dp),
            buttonShape = RoundedCornerShape(4.dp),
            fieldShape = RoundedCornerShape(4.dp),
            dialogShape = RoundedCornerShape(2.dp),
            userBubbleShape = RoundedCornerShape(0.dp),
            aiBubbleShape = RoundedCornerShape(0.dp),
            proseStyle = PavilionProseStyle,
            showChatAvatars = false,
            useBorderedCards = true,
            useDashedPrivateNote = true,
            hasScrollRoller = true,
            pageHorizontalPadding = PageMargin,
            cardSpacing = 10.dp,
        )
    }

    override fun previewPalette(dark: Boolean): ThemePreviewPalette {
        val scheme = pavilionColorScheme(dark)
        return ThemePreviewPalette(
            background = scheme.background,
            surface = scheme.surface,
            navSurface = pavilionWood(dark),
            primary = pavilionGilt(dark),
            accent = scheme.primary,
            ink = scheme.onBackground,
            userMsg = pavilionUserPanel(dark),
            aiMsg = scheme.surface,
            navLayout = PreviewNavLayout.SWORD_DECK,
        )
    }

    override val rootNavigationRenderer: RootNavigationRenderer = JiangeSwordNavigationRenderer
    override val messageFrameRenderer: MessageFrameRenderer = JiangeScrollMessageFrameRenderer
    override val messageActionsRenderer: MessageActionsRenderer = JiangeMessageActionsRenderer
    override val actionMenuRenderer: ActionMenuRenderer = JiangeActionMenuRenderer
    override val creativeMenuRenderer: ActionMenuRenderer = JiangeActionMenuRenderer
    override val conversationsLayoutRenderer: ConversationsLayoutRenderer = JiangeBookshelfConversationsRenderer
    override val profilesLayoutRenderer: ProfilesLayoutRenderer = JiangeTokenProfilesRenderer
    override val libraryLayoutRenderer: LibraryLayoutRenderer = JiangeSutraLibraryRenderer
    override val settingsLayoutRenderer: SettingsLayoutRenderer = JiangeSettingsRenderer
    override val chatPageRenderer: ChatPageRenderer = JiangeChatPageRenderer
    override val pageChrome: ThemePageChrome = JiangePageChrome

    @Composable
    override fun RootBackdrop(modifier: Modifier) {
        val night = LocalThemeExtras.current.isDark
        Box(modifier.farMountains(night))
    }

    @Composable
    override fun ChatBackdrop(hasBackgroundImage: Boolean, modifier: Modifier) {
        if (!hasBackgroundImage) {
            Box(modifier.farMountains(LocalThemeExtras.current.isDark))
        } else {
            Box(modifier)
        }
    }
}

private object JiangeActionMenuRenderer : ActionMenuRenderer {
    @Composable
    override fun Render(
        expanded: Boolean,
        entries: List<MenuEntryUi>,
        onSelect: (String) -> Unit,
        onDismiss: () -> Unit,
    ) {
        LeafMenu(expanded = expanded, onDismissRequest = onDismiss) {
            entries.forEach { entry ->
                MenuRow(
                    text = entry.label,
                    icon = entry.icon,
                    enabled = entry.enabled,
                    danger = entry.destructive,
                    onClick = {
                        onDismiss()
                        onSelect(entry.id)
                    },
                )
            }
        }
    }
}

private object JiangeSwordNavigationRenderer : RootNavigationRenderer {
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
        val night = LocalThemeExtras.current.isDark
        val steel = remember(night) { SwordSteel(night) }
        val hilt = remember { MutableInteractionSource() }
        val gripped by hilt.collectIsPressedAsState()
        val flash = animateFloatAsState(
            if (gripped) 1f else 0f,
            if (gripped) tween(260, easing = FastOutSlowInEasing) else snap(),
            label = "swordFlash",
        )
        Scaffold(
            contentWindowInsets = WindowInsets(0.dp),
            containerColor = Color.Transparent,
            bottomBar = {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(scheme.woodShade)
                        .drawBehind { drawRect(Brass, size = Size(size.width, 1.5.dp.toPx())) }
                        .navigationBarsPadding()
                        .padding(top = 10.dp, bottom = 9.dp)
                        .height(BladeHeight),
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        drawSword(
                            steel = steel,
                            position = pagerPosition().coerceIn(0f, (roots.size - 1).coerceAtLeast(0).toFloat()),
                            flash = flash.value,
                            tabCount = roots.size,
                        )
                    }
                    Row(Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .width(SwordHiltWidth - 14.dp)
                                .fillMaxHeight()
                                .clickable(hilt, LocalIndication.current, role = Role.Button, onClick = onNewChat),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Default.Add,
                                language.pick("新增對話", "新增对话"),
                                Modifier.padding(start = 10.dp).sink(hilt, 0.18f).size(27.dp),
                                tint = Color(0xFF241812),
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        roots.forEachIndexed { index, root ->
                            val label = when (root) {
                                Screen.CONVERSATIONS -> language.pick("對話", "对话")
                                Screen.CHARACTERS -> language.pick("角色", "角色")
                                Screen.LIBRARY -> language.pick("資料庫", "资料库")
                                else -> language.pick("設定", "设置")
                            }
                            Box(
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .selectable(selected == root, role = Role.Tab) { onSelect(root) },
                                contentAlignment = Alignment.Center,
                            ) {
                                BasicText(
                                    label,
                                    style = TextStyle(
                                        fontFamily = Songti,
                                        fontSize = 16.sp,
                                        lineHeight = 23.sp,
                                        letterSpacing = 1.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                    ),
                                    maxLines = 1,
                                    softWrap = false,
                                    color = {
                                        lerp(steel.ink, steel.litInk, ((1f - abs(pagerPosition() - index)) * 2f - 0.5f).coerceIn(0f, 1f))
                                    },
                                )
                            }
                        }
                        Spacer(Modifier.width(SwordTipWidth - 8.dp))
                    }
                }
            },
            content = content,
        )
    }
}

private class SwordSteel(night: Boolean) {
    val upper = if (night) Color(0xFF4A5B59) else Color(0xFFB6C3BE)
    val lower = if (night) Color(0xFF364543) else Color(0xFFA3B2AD)
    val edge = if (night) Color(0xFFA9BDB7) else Color(0xFFE9F0EC)
    val light = if (night) Color(0xFFE2ECE6) else Color(0xFFFCFEFB)
    val ink = if (night) Color(0xFFE3EAE5) else Color(0xFF1C2826)
    val litInk = if (night) Color(0xFF16201F) else Azurite
}

private fun DrawScope.drawSword(steel: SwordSteel, position: Float, flash: Float, tabCount: Int) {
    val h = size.height
    val mid = h / 2
    val from = SwordHiltWidth.toPx()
    val tip = SwordTipWidth.toPx()
    val thin = 5.dp.toPx()
    val blade = Path().apply {
        moveTo(from, thin)
        lineTo(size.width - tip - 4.dp.toPx(), thin)
        lineTo(size.width - 4.dp.toPx(), mid)
        lineTo(size.width - tip - 4.dp.toPx(), h - thin)
        lineTo(from, h - thin)
        close()
    }
    clipPath(blade) {
        drawRect(steel.upper, Offset(from, 0f), Size(size.width - from, mid))
        drawRect(steel.lower, Offset(from, mid), Size(size.width - from, mid))
        val slot = (size.width - from - tip + 8.dp.toPx()) / tabCount.coerceAtLeast(1)
        val left = from + slot * position - 10.dp.toPx()
        val width = slot + 20.dp.toPx()
        drawRect(
            Brush.horizontalGradient(
                0f to Color.Transparent, 0.20f to steel.light, 0.80f to steel.light, 1f to Color.Transparent,
                startX = left, endX = left + width,
            ),
            Offset(left, 0f),
            Size(width, h),
        )
        if (flash > 0f && flash < 1f) {
            val glint = 46.dp.toPx()
            val x = from - glint + (size.width - from + glint) * flash
            drawRect(
                Brush.horizontalGradient(listOf(Color.Transparent, steel.light.copy(alpha = 0.75f), Color.Transparent), x, x + glint),
                Offset(x, 0f), Size(glint, h),
            )
        }
        drawLine(steel.edge.copy(alpha = 0.5f), Offset(size.width - tip * 1.6f, mid), Offset(size.width, mid), 1.dp.toPx())
    }
    drawPath(blade, steel.edge, style = Stroke(1.5.dp.toPx()))
    val grip = 34.dp.toPx()
    val gripFrom = 14.dp.toPx()
    val guard = from - 14.dp.toPx()
    drawRoundRect(Color(0xFFB98A47), Offset(gripFrom, mid - grip / 2), Size(guard - gripFrom, grip), CornerRadius(5.dp.toPx()))
    clipRect(gripFrom, mid - grip / 2, guard, mid + grip / 2) {
        var x = gripFrom - grip
        while (x < guard) {
            drawLine(Color(0x33241812), Offset(x, mid + grip / 2), Offset(x + grip, mid - grip / 2), 2.dp.toPx())
            x += 9.dp.toPx()
        }
    }
    drawCircle(Brass, 10.dp.toPx(), Offset(12.dp.toPx(), mid))
    drawCircle(Color(0xFF3A241A), 4.dp.toPx(), Offset(12.dp.toPx(), mid))
    val wing = Path().apply {
        moveTo(guard, mid - grip / 2 - 2.dp.toPx())
        quadraticTo(guard + 2.dp.toPx(), 0f, from + 7.dp.toPx(), 0f)
        quadraticTo(from - 1.dp.toPx(), mid * 0.5f, from + 9.dp.toPx(), mid)
        quadraticTo(from - 1.dp.toPx(), mid * 1.5f, from + 7.dp.toPx(), h)
        quadraticTo(guard + 2.dp.toPx(), h, guard, mid + grip / 2 + 2.dp.toPx())
        close()
    }
    drawPath(wing, Brass)
    drawPath(wing, Color(0xFF6E4A22), style = Stroke(1.dp.toPx()))
}

private object JiangeBookshelfConversationsRenderer : ConversationsLayoutRenderer {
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
                LargeTitleHeader(
                    title = language.pick("對話", "对话"),
                    countText = if (conversations.isEmpty()) null
                    else language.pick("${conversations.size} 則對話", "${conversations.size} 则对话"),
                )
            },
        ) { padding ->
            if (conversations.isEmpty()) {
                JiangeEmptyState(
                    language.pick("尚無對話記錄", "尚无对话记录"),
                    language.pick("按左下角劍柄上的「＋」開始，\n或先到「角色」挑一位角色。", "按左下角剑柄上的「＋」开始，\n或先到「角色」挑一位角色。"),
                    Modifier.padding(padding),
                )
            } else {
                val shelves = remember(conversations) { conversations.drop(1).chunked(BooksPerShelf) }
                LazyColumn(
                    Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                ) {
                    item(key = "open-book") {
                        val latest = conversations.first()
                        OpenBook(settle(), latest, language, { onOpenConversation(latest.id) }, { onRequestDelete(latest) })
                    }
                    itemsIndexed(shelves, key = { index, _ -> "shelf$index" }) { _, books ->
                        Shelf(settle(), books, { onOpenConversation(it.id) }, onRequestDelete)
                    }
                    item(key = "hint") {
                        Note(
                            language.pick("點擊開啟對話，長按刪除", "点击开启对话，长按删除"),
                            settle().padding(horizontal = PageMargin, vertical = 16.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OpenBook(
    modifier: Modifier,
    conversation: ConversationEntity,
    language: AppLanguage,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val cloth = clothColor(conversation.id)
    val source = remember { MutableInteractionSource() }
    Row(
        modifier
            .padding(horizontal = PageMargin)
            .padding(bottom = 22.dp)
            .fillMaxWidth()
            .sink(source, 0.018f)
            .drawBehind {
                val rim = 6.dp.toPx()
                drawRect(cloth, Offset(0f, rim), Size(size.width, size.height))
                val page = Size(size.width - rim * 2, size.height - rim)
                drawRect(scheme.paper, Offset(rim, 0f), page)
                val fold = 22.dp.toPx()
                val mid = size.width / 2
                val shade = Color.Black.copy(alpha = 0.20f)
                drawRect(Brush.horizontalGradient(listOf(Color.Transparent, shade), mid - fold, mid), Offset(mid - fold, 0f), Size(fold, page.height))
                drawRect(Brush.horizontalGradient(listOf(shade, Color.Transparent), mid, mid + fold), Offset(mid, 0f), Size(fold, page.height))
                val rule = scheme.paperLine
                val hair = 1.dp.toPx()
                val inset = 12.dp.toPx()
                listOf(rim + inset to mid - inset, mid + inset to size.width - rim - inset).forEach { (from, to) ->
                    drawRect(rule, Offset(from, inset), Size(to - from, page.height - inset * 2), style = Stroke(hair * 1.5f))
                }
            }
            .combinedClickable(source, LocalIndication.current, onClick = onOpen, onLongClick = onDelete)
            .padding(horizontal = 6.dp)
            .heightIn(min = 206.dp)
            .height(IntrinsicSize.Min),
    ) {
        Column(
            Modifier.weight(1f).fillMaxHeight().padding(start = 26.dp, end = 22.dp, top = 26.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Annot(relativeTimeLabel(conversation.updatedAt), size = 15, color = PaperInkSoft, maxLines = 2)
            Block(
                language.pick("繼續", "继续"), 17,
                Modifier.background(SealRed).padding(horizontal = 14.dp, vertical = 7.dp),
                color = OnCloth,
            )
        }
        Box(
            Modifier.weight(1f).fillMaxHeight().padding(start = 18.dp, end = 26.dp, top = 24.dp, bottom = 24.dp),
            contentAlignment = Alignment.TopEnd,
        ) {
            if (fitsVertical(conversation.title)) VerticalText(conversation.title, 25, 5, 3, color = PaperInk)
            else Block(conversation.title, 22, Modifier.fillMaxWidth(), color = PaperInk, maxLines = 5)
        }
    }
}

@Composable
private fun Shelf(
    modifier: Modifier,
    books: List<ConversationEntity>,
    onOpen: (ConversationEntity) -> Unit,
    onDelete: (ConversationEntity) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().padding(bottom = 20.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = PageMargin + 4.dp).height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            repeat(BooksPerShelf) { slot ->
                SwapMark(books.getOrNull(slot), Modifier.weight(1f).fillMaxHeight(), key = { it?.id }) { book ->
                    if (book == null) Spacer(Modifier.fillMaxWidth())
                    else Volume(book, Modifier.fillMaxWidth(), { onOpen(book) }, { onDelete(book) })
                }
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(scheme.wood)
                    drawRect(Color.White.copy(alpha = 0.14f), size = Size(size.width, 1.5.dp.toPx()))
                    drawRect(scheme.woodShade, Offset(0f, size.height - 5.dp.toPx()), Size(size.width, 5.dp.toPx()))
                }
                .padding(start = PageMargin + 4.dp, end = PageMargin + 4.dp, top = 4.dp, bottom = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            books.forEach {
                Text(
                    relativeTimeLabel(it.updatedAt), Modifier.weight(1f), color = OnCloth, fontFamily = Songti,
                    style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, maxLines = 1,
                )
            }
            repeat(BooksPerShelf - books.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Volume(conversation: ConversationEntity, modifier: Modifier, onOpen: () -> Unit, onDelete: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier
            .fillMaxHeight()
            .pulled(source)
            .heightIn(min = 158.dp)
            .boundCover(clothColor(conversation.id), MaterialTheme.colorScheme.paper)
            .combinedClickable(source, LocalIndication.current, onClick = onOpen, onLongClick = onDelete)
            .padding(start = 19.dp, end = 9.dp, top = 9.dp, bottom = 12.dp),
        contentAlignment = Alignment.TopEnd,
    ) { BookTitleSlip(conversation.title, 16, 6, 2) }
}

private object JiangeTokenProfilesRenderer : ProfilesLayoutRenderer {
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
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { LargeTitleHeader(title, if (profiles.isEmpty()) null else countLabel) },
            bottomBar = {
                JiangeBottomActionBar(rod = false) {
                    SecondaryAction(language.pick("匯入文件", "导入文件"), onImport, Modifier.weight(1f))
                    PrimaryAction(language.pick("新增$title", "新增$title"), onAdd, Modifier.weight(1f))
                }
            },
        ) { padding ->
            if (profiles.isEmpty()) {
                JiangeEmptyState(
                    language.pick("還沒有$title", "还没有$title"),
                    language.pick("按下方「新增$title」手動建立，或從 TXT、JSON、DOCX 文件交給 AI 整理。", "按下方「新增$title」手动建立，或从 TXT、JSON、DOCX 文件交给 AI 整理。"),
                    Modifier.padding(padding),
                )
            } else {
                LazyVerticalGrid(
                    GridCells.Fixed(if (isCharacter) 2 else 1),
                    Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(start = PageMargin, end = PageMargin, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    itemsIndexed(profiles, key = { _, it -> it.id }) { index, profile ->
                        if (isCharacter) {
                            WaistToken(settle(), profile, language, { onEdit(profile) }, { onRequestDelete(profile) }, { onStartChat(profile.id) })
                        } else {
                            PersonaSlip(settle(), profile, index, { onEdit(profile) }, { onRequestDelete(profile) })
                        }
                    }
                    if (isCharacter) {
                        item(key = "hint", span = { GridItemSpan(maxLineSpan) }) {
                            Note(
                                language.pick("支援匯入 TXT / JSON / DOCX 角色卡", "支援导入 TXT / JSON / DOCX 角色卡"),
                                settle().padding(vertical = 16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun WaistToken(
    modifier: Modifier,
    profile: ProfileEntity,
    language: AppLanguage,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onChat: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val cloth = clothColor(profile.id)
    val source = remember { MutableInteractionSource() }
    val chat = remember { MutableInteractionSource() }
    Column(
        modifier
            .padding(bottom = 18.dp)
            .fillMaxWidth()
            .hanging(source)
            .drawWithCache {
                val drop = TokenCord.toPx()
                val board = Size(size.width, size.height - drop)
                val corner = 16.dp.toPx()
                val path = notchedPath(board, corner)
                val rim = notchedPath(board, corner, 5.dp.toPx())
                val hole = Offset(size.width / 2, drop + 15.dp.toPx())
                val knot = 5.dp.toPx()
                onDrawBehind {
                    val cord = 2.5.dp.toPx()
                    listOf(-1f, 1f).forEach { drawLine(scheme.cord, Offset(hole.x + it * knot * 0.6f, 0f), Offset(hole.x, drop - knot), cord) }
                    drawLine(scheme.cord, Offset(hole.x, drop - knot), hole, cord * 1.6f)
                    translate(top = drop) {
                        drawPath(path, cloth)
                        drawPath(path, Brass, style = Stroke(2.5.dp.toPx()))
                        drawPath(rim, Brass.copy(alpha = 0.55f), style = Stroke(1.dp.toPx()))
                    }
                    drawCircle(Brass, 8.dp.toPx(), hole)
                    drawCircle(scheme.background, 4.5.dp.toPx(), hole)
                    drawLine(scheme.cord, Offset(hole.x, drop - knot), Offset(hole.x, hole.y), cord * 1.4f)
                    drawCircle(scheme.cord, knot, Offset(hole.x, drop - knot))
                }
            }
            .padding(top = TokenCord)
            .combinedClickable(source, LocalIndication.current, onClick = onEdit, onLongClick = onDelete)
            .padding(start = 14.dp, end = 14.dp, top = 34.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().heightIn(min = 136.dp), contentAlignment = Alignment.Center) {
            if (fitsVertical(profile.name)) {
                VerticalText(
                    profile.name,
                    when {
                        profile.name.length <= 3 -> 32
                        profile.name.length == 4 -> 26
                        else -> 22
                    },
                    5, 2, color = OnCloth,
                )
            } else {
                Block(profile.name, 23, color = OnCloth, maxLines = 3, align = TextAlign.Center)
            }
        }
        Text(
            profile.summary, Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
            fontFamily = Songti, fontSize = 14.sp, lineHeight = 21.sp,
            color = OnCloth.copy(alpha = 0.9f), minLines = 2, maxLines = 2,
            overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
        )
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .sink(chat, 0.04f)
                .clip(ButtonNotch)
                .plaque(scheme.paper, Brass, corner = 8.dp)
                .clickable(chat, LocalIndication.current, role = Role.Button, onClick = onChat)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) { Block(language.pick("聊天", "聊天"), 17, color = PaperInk) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun PersonaSlip(
    modifier: Modifier,
    profile: ProfileEntity,
    index: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    Row(
        modifier
            .padding(bottom = 6.dp)
            .fillMaxWidth()
            .sink(source, 0.015f)
            .bambooSlip(scheme.userPanel, scheme.bamboo, scheme.cord, scheme.bamboo.copy(alpha = 0.6f))
            .combinedClickable(source, LocalIndication.current, onClick = onEdit, onLongClick = onDelete)
            .heightIn(min = 64.dp)
            .padding(start = 14.dp, end = 26.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Annot(indexLabel(index), Modifier.widthIn(min = 26.dp), size = 16, color = scheme.mark, weight = FontWeight.Bold)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Block(profile.name, 18, maxLines = 2)
            if (profile.summary.isNotBlank()) Annot(profile.summary, size = 14)
        }
    }
}

private object JiangeSutraLibraryRenderer : LibraryLayoutRenderer {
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
            topBar = { LargeTitleHeader(language.pick("資料庫", "资料库")) },
            bottomBar = {
                JiangeBottomActionBar(rod = false) {
                    SecondaryAction(language.pick("匯入 Persona", "导入 Persona"), onImportPersona, Modifier.weight(1f))
                    PrimaryAction(language.pick("新增 Persona", "新增 Persona"), onAddPersona, Modifier.weight(1f))
                }
            },
        ) { padding ->
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = PageMargin, end = PageMargin, top = 16.dp, bottom = 24.dp),
            ) {
                item {
                    SutraCabinet(
                        language.pick("世界設定集", "世界设定集"),
                        language.pick("地點、人物關係與規則", "地点、人物关系与规则"),
                        onOpenWorldSets,
                    )
                }
                item { SectionTitle("Persona", badge = if (personas.isEmpty()) null else "${personas.size}") }
                if (personas.isEmpty()) {
                    item {
                        Note(
                            language.pick("尚未建立 Persona。你仍然可以不指定身份直接聊天。", "尚未建立 Persona。你仍然可以不指定身份直接聊天。"),
                            Modifier.appearLate().fillMaxWidth().cornerFrets(MaterialTheme.colorScheme.outline).padding(18.dp),
                        )
                    }
                }
                itemsIndexed(personas, key = { _, it -> it.id }) { index, persona ->
                    PersonaSlip(settle(), persona, index, { onEditPersona(persona) }, { onRequestDeletePersona(persona) })
                }
                item(key = "hint") {
                    Note(
                        language.pick("Persona 可以不存在，不影響一般聊天。", "Persona 可以不存在，不影响一般聊天。"),
                        settle().padding(vertical = 16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SutraCabinet(title: String, detail: String, onOpen: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                val eave = 10.dp.toPx()
                val foot = 9.dp.toPx()
                val side = 8.dp.toPx()
                val post = 7.dp.toPx()
                val body = Size(size.width - side * 2, size.height - eave - foot)
                drawRect(scheme.wood, Offset(side, eave), body)
                drawRect(scheme.woodShade, Offset.Zero, Size(size.width, eave))
                drawRect(Brass, Offset(0f, eave - 2.dp.toPx()), Size(size.width, 2.dp.toPx()))
                listOf(side, size.width - side - post * 3).forEach {
                    drawRect(scheme.woodShade, Offset(it, size.height - foot), Size(post * 3, foot))
                }
                val doorTop = eave + DoorTop.toPx()
                val doorHeight = size.height - foot - doorTop - post
                val mid = size.width / 2
                listOf(side + post to mid - 2.dp.toPx(), mid + 2.dp.toPx() to size.width - side - post).forEach { (from, to) ->
                    drawRect(scheme.woodShade, Offset(from, doorTop), Size(to - from, doorHeight))
                    val bar = 2.dp.toPx()
                    val cols = 5
                    for (i in 0..cols) drawRect(scheme.wood, Offset(from + (to - from - bar) * i / cols, doorTop), Size(bar, doorHeight))
                    for (i in 0..2) drawRect(scheme.wood, Offset(from, doorTop + (doorHeight - bar) * i / 2), Size(to - from, bar))
                }
                val lock = Offset(mid, doorTop + doorHeight / 2)
                drawCircle(Brass, 15.dp.toPx(), lock)
                drawCircle(scheme.woodShade, 11.dp.toPx(), lock, style = Stroke(1.5.dp.toPx()))
                drawRect(scheme.woodShade, Offset(mid - 1.5.dp.toPx(), lock.y - 5.dp.toPx()), Size(3.dp.toPx(), 10.dp.toPx()))
            }
            .clickable(onClick = onOpen)
            .padding(top = 22.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier
                .padding(horizontal = 26.dp)
                .fillMaxWidth()
                .heightIn(min = 88.dp)
                .plaque(Color(0xFF1D1512), Brass, corner = 9.dp, width = 2.dp, inner = true)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Block(title, 26, color = Color(0xFFE6BE72), align = TextAlign.Center)
            Note(detail, color = OnCloth)
        }
        Spacer(Modifier.height(86.dp))
    }
}

private object JiangeSettingsRenderer : SettingsLayoutRenderer {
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
            topBar = { LargeTitleHeader(language.pick("設定", "设置")) },
            bottomBar = {
                JiangeBottomActionBar(rod = false) {
                    PrimaryAction(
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
                        Plaque(
                            onClick = if (entry.enabled) entry.onClick else null,
                            corner = 14.dp,
                            line = if (idx == 0) scheme.outline else scheme.outlineVariant,
                            strip = when (entry.id) {
                                "api_settings" -> scheme.primary
                                "personalization" -> scheme.gilt
                                else -> scheme.mark
                            },
                            padding = PaddingValues(start = 20.dp, end = 16.dp, top = 18.dp, bottom = 18.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Block(entry.title, if (idx == 0) 22 else 19)
                                    if (!entry.subtitle.isNullOrBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Annot(
                                            entry.subtitle,
                                            size = 14,
                                            color = if (idx == 0) scheme.primary else scheme.onSurfaceVariant,
                                            maxLines = 2,
                                        )
                                    }
                                }
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    null,
                                    Modifier.padding(start = 12.dp).size(22.dp),
                                    tint = scheme.mark,
                                )
                            }
                        }
                    }
                    SectionTitle(language.pick("語言", "语言"))
                    SegmentSwitch(
                        options = AppLanguage.entries.map { it to it.label },
                        selected = pendingLanguage,
                        onSelect = onSelectPendingLanguage,
                    )
                    Spacer(Modifier.height(24.dp))
                    Hairline()
                    Note(footerNote, Modifier.padding(top = 14.dp))
                }
            }
        }
    }
}

private object JiangeChatPageRenderer : ChatPageRenderer {
    @Composable
    override fun Render(
        state: ChatPageUi,
        events: ChatPageEvents,
        backgroundLayer: @Composable () -> Unit,
        timeline: @Composable (modifier: Modifier, contentPadding: PaddingValues, rowStyle: ChatRowStyle) -> Unit,
    ) {
        val scheme = MaterialTheme.colorScheme
        Box(Modifier.fillMaxSize().background(scheme.background)) {
            if (!state.hasBackgroundImage) {
                Box(Modifier.fillMaxSize().farMountains(state.darkTheme))
            }
            backgroundLayer()
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0.dp),
                topBar = {
                    Column(Modifier.background(scheme.background)) {
                        Row(
                            Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 62.dp).padding(start = 8.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            JiangeBack(state.language, events.onBack)
                            Column(
                                Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .clickable(onClick = events.onRequestRename)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Block(state.title, 18, maxLines = 2)
                                if (state.messageCount > 0) {
                                    Annot(state.language.pick("紀錄 ${state.messageCount}", "记录 ${state.messageCount}"), size = 12)
                                }
                            }
                            Box {
                                BarAction(Icons.Default.MoreVert, state.language.pick("更多對話功能", "更多对话功能")) {
                                    events.onToggleMoreMenu(true)
                                }
                                LeafMenu(state.moreMenuExpanded, { events.onToggleMoreMenu(false) }) {
                                    state.headerActions.forEach { action ->
                                        MenuRow(action.label, action.icon) {
                                            events.onToggleMoreMenu(false)
                                            events.onSelectHeaderAction(action)
                                        }
                                    }
                                }
                            }
                        }
                        AnimatedVisibility(state.searchActive) {
                            Column(Modifier.fillMaxWidth().padding(start = PageMargin, end = 6.dp, bottom = 6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    InkField(
                                        value = state.searchQuery,
                                        onValueChange = events.onSearchQueryChange,
                                        modifier = Modifier.weight(1f).focusRequester(state.searchFocusRequester),
                                        placeholder = state.language.pick("搜尋目前分支的訊息…", "搜索当前分支的消息…"),
                                        singleLine = true,
                                    )
                                    BarAction(Icons.Default.Close, state.language.pick("關閉搜尋", "关闭搜索"), events.onCloseSearch)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Annot(
                                        if (state.searchQuery.isNotBlank() && state.searchHits.isEmpty()) {
                                            state.language.pick("找不到符合的訊息", "找不到符合的消息")
                                        } else {
                                            state.language.pick(
                                                "第 ${if (state.searchHits.isEmpty()) 0 else state.searchCurrentIndex + 1} / ${state.searchHits.size} 則",
                                                "第 ${if (state.searchHits.isEmpty()) 0 else state.searchCurrentIndex + 1} / ${state.searchHits.size} 则",
                                            )
                                        },
                                        Modifier.weight(1f),
                                    )
                                    Box {
                                        TextAction(
                                            state.language.pick("結果", "结果"),
                                            { events.onToggleSearchResultsMenu(state.searchHits.isNotEmpty()) },
                                            enabled = state.searchHits.isNotEmpty(),
                                        )
                                        LeafMenu(state.searchActive && state.searchResultsMenuExpanded, { events.onToggleSearchResultsMenu(false) }) {
                                            LazyColumn(Modifier.width(state.searchMenuWidth).height(state.searchMenuHeight)) {
                                                itemsIndexed(state.searchHits, key = { _, hit -> hit.messageId }) { index, hit ->
                                                    DropdownMenuItem(
                                                        text = { Text(hit.snippet, fontFamily = Songti, fontSize = 15.sp, lineHeight = 23.sp, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                                                        onClick = { events.onSelectSearchResult(index) },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    IconButton(onClick = events.onPreviousSearchResult, enabled = state.searchHits.isNotEmpty(), modifier = Modifier.size(48.dp)) {
                                        Icon(Icons.Default.KeyboardArrowUp, state.language.pick("上一則", "上一则"))
                                    }
                                    IconButton(onClick = events.onNextSearchResult, enabled = state.searchHits.isNotEmpty(), modifier = Modifier.size(48.dp)) {
                                        Icon(Icons.Default.KeyboardArrowDown, state.language.pick("下一則", "下一则"))
                                    }
                                }
                            }
                        }
                        ScrollRod()
                    }
                },
                bottomBar = {
                    Column(Modifier.fillMaxWidth().background(scheme.background).navigationBarsPadding().imePadding()) {
                        ScrollRod()
                        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box {
                                Row(
                                    Modifier
                                        .heightIn(min = 48.dp)
                                        .clickable(enabled = !state.streaming, role = Role.Button) { events.onToggleCreativeMenu(true) }
                                        .padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    val ink = if (state.streaming) scheme.onSurfaceVariant.copy(alpha = 0.5f) else scheme.onBackground
                                    Icon(Icons.Default.HistoryEdu, state.language.pick("創作", "创作"), Modifier.size(21.dp), tint = ink)
                                    Block(state.language.pick("創作", "创作"), 14, Modifier.padding(start = 6.dp).clearAndSetSemantics {}, color = ink, maxLines = 1)
                                }
                                LeafMenu(state.creativeMenuExpanded, { events.onToggleCreativeMenu(false) }) {
                                    state.creativeEntries.forEach { entry ->
                                        MenuRow(
                                            text = entry.label,
                                            icon = entry.icon,
                                            enabled = entry.enabled,
                                            danger = entry.destructive,
                                            onClick = {
                                                events.onToggleCreativeMenu(false)
                                                events.onSelectCreativeAction(entry.id)
                                            },
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Box(Modifier.size(1.dp, 18.dp).background(scheme.outline))
                            Row(
                                Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clickable(onClickLabel = state.language.pick("選擇模型", "选择模型"), onClick = events.onOpenModels)
                                    .padding(start = 12.dp, end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.Memory, null, Modifier.size(18.dp), tint = scheme.primary)
                                Annot(state.modelName, Modifier.padding(horizontal = 8.dp).weight(1f, fill = false), color = scheme.primary)
                                Icon(Icons.Default.UnfoldMore, null, Modifier.size(16.dp), tint = scheme.primary)
                            }
                        }
                        Row(
                            Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            InkField(
                                value = state.input,
                                onValueChange = events.onInputChange,
                                modifier = Modifier.weight(1f),
                                placeholder = state.language.pick("輸入訊息", "输入消息"),
                                maxLines = 5,
                            )
                            Spacer(Modifier.width(10.dp))
                            val sendFill by animateColorAsState(if (state.streaming) scheme.error else scheme.gilt, tween(180), label = "jiangeSend")
                            val sendKey = remember { MutableInteractionSource() }
                            Box(
                                Modifier
                                    .size(58.dp, 50.dp)
                                    .sink(sendKey, 0.07f)
                                    .plaque(sendFill, Color.Transparent, corner = 9.dp, width = 1.5.dp)
                                    .clickable(sendKey, LocalIndication.current) {
                                        if (state.streaming) events.onStopStreaming() else events.onSend()
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                SwapMark(state.streaming) { busy ->
                                    Icon(
                                        if (busy) Icons.Default.Stop else Icons.AutoMirrored.Filled.Send,
                                        if (busy) state.language.pick("停止", "停止") else state.language.pick("送出", "发送"),
                                        tint = if (busy) scheme.onError else scheme.onGilt,
                                        modifier = Modifier.size(23.dp),
                                    )
                                }
                            }
                        }
                    }
                },
            ) { padding ->
                timeline(
                    Modifier.fillMaxSize().padding(padding),
                    PaddingValues(
                        start = 12.dp,
                        top = if (state.legacyIncomplete) 46.dp else 14.dp,
                        end = 12.dp,
                        bottom = 26.dp,
                    ),
                    ChatRowStyle(itemSpacing = 12.dp, horizontalPadding = 12.dp),
                )
            }
        }
    }
}

private object JiangeScrollMessageFrameRenderer : MessageFrameRenderer {
    @Composable
    override fun Render(
        visuals: MessageVisuals,
        canExpandActions: Boolean,
        onToggleActions: () -> Unit,
        content: @Composable () -> Unit,
    ) {
        val scheme = MaterialTheme.colorScheme
        val opacity = visuals.bubbleOpacity.coerceIn(0.25f, 1f)
        val found = if (visuals.highlighted) scheme.gilt else null
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (visuals.isUser) 28.dp else 0.dp, end = if (!visuals.isUser && !visuals.isNarration) 8.dp else 0.dp)
                .clickable(enabled = canExpandActions, onClick = onToggleActions),
            shape = RectangleShape,
            color = Color.Transparent,
            contentColor = scheme.onBackground,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Column(
                when {
                    visuals.isUser -> Modifier
                        .fillMaxWidth()
                        .bambooSlip(
                            scheme.userPanel.copy(alpha = opacity), scheme.bamboo, scheme.cord,
                            found ?: scheme.bamboo.copy(alpha = 0.7f), width = if (visuals.highlighted) 2.5.dp else 1.dp,
                        )
                        .padding(end = 12.dp)

                    visuals.isNarration -> Modifier
                        .fillMaxWidth()
                        .background(scheme.background.copy(alpha = opacity))
                        .drawBehind {
                            val stroke = (if (visuals.highlighted) 2.5.dp else 1.dp).toPx()
                            val gap = 16.dp.toPx()
                            val mid = size.width / 2
                            val bloom = 4.dp.toPx()
                            val tone = found ?: scheme.outline
                            listOf(bloom, size.height - bloom).forEach { y ->
                                drawLine(tone, Offset(0f, y), Offset(mid - gap, y), stroke)
                                drawLine(tone, Offset(mid + gap, y), Offset(size.width, y), stroke)
                                drawPath(
                                    Path().apply {
                                        moveTo(mid - bloom * 1.4f, y)
                                        lineTo(mid, y - bloom)
                                        lineTo(mid + bloom * 1.4f, y)
                                        lineTo(mid, y + bloom)
                                        close()
                                    },
                                    found ?: scheme.mark,
                                )
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)

                    visuals.isPrivateNote -> Modifier
                        .fillMaxWidth()
                        .background(scheme.background.copy(alpha = opacity))
                        .drawBehind {
                            drawRect(
                                found ?: scheme.outline,
                                style = Stroke(
                                    (if (visuals.highlighted) 2.5.dp else 1.dp).toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())).takeIf { !visuals.highlighted },
                                ),
                            )
                        }

                    else -> Modifier
                        .fillMaxWidth()
                        .pageFrame(scheme.surfaceContainer.copy(alpha = opacity), found ?: scheme.outline, width = if (visuals.highlighted) 2.5.dp else 1.5.dp)
                },
            ) {
                when {
                    visuals.isPrivateNote -> Box(Modifier.fillMaxWidth().height(12.dp).fret(scheme.outline, scheme.surfaceVariant))
                    !visuals.isUser && !visuals.isNarration -> Row(
                        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FishTail(color = if (visuals.isAuthored) scheme.onSurfaceVariant else scheme.mark)
                        Spacer(Modifier.width(9.dp))
                        Block(
                            if (visuals.isAuthored) visuals.authorLabel.orEmpty() else visuals.characterName ?: "AI",
                            15,
                            Modifier.weight(1f),
                            color = if (visuals.isAuthored) scheme.onSurface else scheme.primary,
                            maxLines = 1,
                        )
                        Annot(relativeTimeLabel(visuals.createdAt), size = 12)
                    }
                }
                content()
            }
        }
    }
}

private object JiangeMessageActionsRenderer : MessageActionsRenderer {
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
            Modifier.fillMaxWidth().padding(top = 4.dp, start = if (visuals.isUser) 28.dp else 0.dp),
            horizontalAlignment = if (visuals.isUser) Alignment.End else Alignment.Start,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                primaryEntries.forEach { entry ->
                    IconButton(
                        onClick = { onSelectAction(entry.id) },
                        enabled = entry.enabled,
                        modifier = Modifier.size(44.dp),
                    ) {
                        if (entry.icon != null) {
                            Icon(entry.icon, contentDescription = entry.label, modifier = Modifier.size(19.dp), tint = if (entry.enabled) scheme.onSurfaceVariant else scheme.onSurfaceVariant.copy(alpha = 0.4f))
                        } else {
                            Annot(entry.shortLabel, size = 12, color = scheme.onSurfaceVariant)
                        }
                    }
                }
                if (moreEntries.isNotEmpty()) {
                    Box {
                        IconButton(onClick = { onToggleMore(true) }, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.Default.MoreHoriz, contentDescription = language.pick("更多", "更多"), modifier = Modifier.size(20.dp), tint = scheme.onSurfaceVariant)
                        }
                        LeafMenu(expanded = moreExpanded, onDismissRequest = { onToggleMore(false) }) {
                            moreEntries.forEach { entry ->
                                MenuRow(
                                    text = entry.label,
                                    icon = entry.icon,
                                    enabled = entry.enabled,
                                    danger = entry.destructive,
                                    onClick = {
                                        onToggleMore(false)
                                        onSelectAction(entry.id)
                                    },
                                )
                            }
                        }
                    }
                }
                if (versionCount > 1) {
                    Spacer(Modifier.width(4.dp))
                    IconButton(onClick = onSelectPrevVersion, enabled = versionIndex > 0, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.ChevronLeft, language.pick("上一版", "上一版"), modifier = Modifier.size(18.dp))
                    }
                    Annot("${versionIndex + 1}/$versionCount", size = 12, color = scheme.mark, weight = FontWeight.Bold)
                    IconButton(onClick = onSelectNextVersion, enabled = versionIndex < versionCount - 1, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.ChevronRight, language.pick("下一版", "下一版"), modifier = Modifier.size(18.dp))
                    }
                }
            }
            if (!versionBadge.isNullOrBlank() || !metricsLine.isNullOrBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!versionBadge.isNullOrBlank()) Tag(versionBadge)
                    if (!metricsLine.isNullOrBlank()) Annot(metricsLine, size = 11)
                }
            }
        }
    }
}

@Composable
private fun JiangeEmptyState(title: String, detail: String, modifier: Modifier = Modifier) {
    Box(modifier.appearLate().fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(Modifier.fillMaxWidth().cornerFrets(MaterialTheme.colorScheme.outline, 18.dp).padding(horizontal = 24.dp, vertical = 30.dp)) {
            Block(title, 26)
            Spacer(Modifier.height(10.dp))
            ScrollRod(Modifier.width(120.dp))
            Spacer(Modifier.height(10.dp))
            Text(detail, fontFamily = Songti, fontSize = 15.sp, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private object JiangePageChrome : ThemePageChrome {
    @Composable
    override fun PageTopBar(
        title: String,
        language: AppLanguage,
        onBack: () -> Unit,
        subtitle: String?,
        actions: (@Composable RowScope.() -> Unit)?,
    ) = JiangePageTopBar(title, language, onBack, subtitle, actions)

    @Composable
    override fun BottomActionBar(content: @Composable RowScope.() -> Unit) = JiangeBottomActionBar(rod = true, content = content)

    @Composable
    override fun SectionHeader(title: String, badge: String?, index: Int?, modifier: Modifier) =
        SectionTitle(text = title, badge = badge, modifier = modifier, index = index)

    @Composable
    override fun FormCard(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
        Column(
            modifier.fillMaxWidth()
                .pageFrame(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.colorScheme.outline)
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content,
        )
    }

    @Composable
    override fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean, danger: Boolean, icon: ImageVector?) =
        PrimaryAction(text, onClick, modifier, enabled, danger, icon)

    @Composable
    override fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean, danger: Boolean, icon: ImageVector?) =
        SecondaryAction(text, onClick, modifier, enabled, icon, danger)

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
    ) = InkField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        label = label,
        placeholder = placeholder,
        isError = isError,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
    )

    @Composable
    override fun <T> SegmentPicker(options: List<Pair<T, String>>, selected: T?, onSelect: (T) -> Unit, modifier: Modifier) =
        SegmentSwitch(options, selected, onSelect, modifier)

    @Composable
    override fun ToggleRow(title: String, detail: String?, checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier) =
        ToggleLine(title, detail, checked, onChange, modifier)

    @Composable
    override fun StepperRow(value: String, language: AppLanguage, onMinus: () -> Unit, onPlus: () -> Unit, minusEnabled: Boolean, plusEnabled: Boolean) =
        Stepper(value, language, onMinus, onPlus, minusEnabled, plusEnabled)

    @Composable
    override fun RadioRow(selected: Boolean, title: String, subtitle: String?, enabled: Boolean, onClick: () -> Unit) =
        RadioCard(selected, title, subtitle, enabled, onClick)

    @Composable
    override fun CheckRow(checked: Boolean, title: String, subtitle: String?, onClick: () -> Unit) =
        CheckCard(checked, title, subtitle, onClick)

    @Composable
    override fun DialogFrame(
        onDismissRequest: () -> Unit,
        title: String,
        text: @Composable () -> Unit,
        confirmButton: (@Composable () -> Unit)?,
        dismissButton: (@Composable () -> Unit)?,
        danger: Boolean,
    ) = JiangeAppDialog(onDismissRequest, title, text, confirmButton, dismissButton, danger)

    @Composable
    override fun Tag(text: String, modifier: Modifier, filled: Boolean, tone: Color) =
        com.aichat.app.ui.themes.jiange.Tag(text, modifier, filled, tone)
}
