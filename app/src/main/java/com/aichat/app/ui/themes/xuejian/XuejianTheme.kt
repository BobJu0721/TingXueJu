package com.aichat.app.ui.themes.xuejian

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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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

private val PageMargin = 20.dp
private val SpineWidth = 56.dp

object XuejianThemeSpec : AppThemeSpec {
    override val id = AppThemeId.XUEJIAN
    override val nameTraditional = "雪箋"
    override val nameSimplified = "雪笺"
    override val descriptionTraditional = "左側書脊與梅紅書籤、無泡泡散文閱讀、細線目錄排版"
    override val descriptionSimplified = "左侧书脊与梅红书签、无泡泡散文阅读、细线目录排版"

    override fun colorScheme(dark: Boolean): ColorScheme = snowPaperColorScheme(dark)
    override val typography: Typography = SnowPaperTypography
    override val shapes: Shapes = SnowPaperShapes

    override fun extras(dark: Boolean): ThemeExtras {
        val scheme = snowPaperColorScheme(dark)
        return ThemeExtras(
            isDark = dark,
            barColor = scheme.background,
            userBubbleColor = scheme.surfaceVariant,
            userBubbleContentColor = scheme.onBackground,
            aiBubbleColor = Color.Transparent,
            aiBubbleContentColor = scheme.onBackground,
            noteCardColor = scheme.surface,
            accentFill = scheme.primary,
            onAccentFill = scheme.onPrimary,
            markColor = scheme.primary,
            cardShape = RoundedCornerShape(0.dp),
            tileShape = RoundedCornerShape(2.dp),
            buttonShape = RoundedCornerShape(2.dp),
            fieldShape = RoundedCornerShape(0.dp),
            dialogShape = RoundedCornerShape(2.dp),
            userBubbleShape = RoundedCornerShape(0.dp),
            aiBubbleShape = RoundedCornerShape(0.dp),
            proseStyle = SnowProseStyle,
            showChatAvatars = false,
            useChatBubbles = false,
            useHairlineCards = true,
            useDashedPrivateNote = true,
            pageHorizontalPadding = PageMargin,
            cardSpacing = 0.dp,
        )
    }

    override fun previewPalette(dark: Boolean): ThemePreviewPalette {
        val scheme = snowPaperColorScheme(dark)
        return ThemePreviewPalette(
            background = scheme.background,
            surface = scheme.surface,
            navSurface = scheme.surface,
            primary = scheme.primary,
            accent = scheme.secondary,
            ink = scheme.onBackground,
            userMsg = scheme.surfaceVariant,
            aiMsg = scheme.background,
            navLayout = PreviewNavLayout.LEFT_SPINE,
        )
    }

    override val rootNavigationRenderer: RootNavigationRenderer = XuejianSpineNavigationRenderer
    override val messageFrameRenderer: MessageFrameRenderer = XuejianProseMessageFrameRenderer
    override val messageActionsRenderer: MessageActionsRenderer = XuejianMessageActionsRenderer
    override val actionMenuRenderer: ActionMenuRenderer = XuejianPaperMenuRenderer
    override val creativeMenuRenderer: ActionMenuRenderer = XuejianPaperMenuRenderer
    override val conversationsLayoutRenderer: ConversationsLayoutRenderer = XuejianDirectoryConversationsRenderer
    override val profilesLayoutRenderer: ProfilesLayoutRenderer = XuejianTableProfilesRenderer
    override val libraryLayoutRenderer: LibraryLayoutRenderer = XuejianLibraryRenderer
    override val settingsLayoutRenderer: SettingsLayoutRenderer = XuejianSettingsRenderer
    override val chatPageRenderer: ChatPageRenderer = XuejianChatPageRenderer
    override val pageChrome: ThemePageChrome = XuejianPageChrome
}

@Composable
private fun XuejianHairline(modifier: Modifier = Modifier) =
    HorizontalDivider(modifier, thickness = 0.75.dp, color = MaterialTheme.colorScheme.outlineVariant)

@Composable
private fun XuejianLargeTitleHeader(title: String, countText: String? = null) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(start = PageMargin, end = PageMargin, top = 22.dp, bottom = 14.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                title,
                Modifier.weight(1f).semantics { heading() },
                fontFamily = BookSerif,
                fontSize = 32.sp,
                lineHeight = 40.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
            )
            if (!countText.isNullOrBlank()) {
                Text(countText, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
        XuejianHairline()
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PaperEntry(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    line: Boolean = true,
    verticalPadding: Int = 16,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick) else Modifier),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = PageMargin, vertical = verticalPadding.dp), content = content)
        if (line) XuejianHairline(Modifier.padding(horizontal = PageMargin))
    }
}

@Composable
private fun PaperField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    label: String? = null,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    isError: Boolean = false,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val scheme = MaterialTheme.colorScheme
    val lineColor = if (isError) scheme.error else scheme.outlineStrongOrDefault()
    Column(modifier.fillMaxWidth()) {
        if (!label.isNullOrBlank()) {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = scheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 4.dp))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            textStyle = TextStyle(fontFamily = BookSerif, fontSize = 16.sp, lineHeight = 26.sp, color = scheme.onBackground),
            cursorBrush = SolidColor(scheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawLine(lineColor, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
                }
                .padding(vertical = 10.dp),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty() && !placeholder.isNullOrBlank()) {
                        Text(placeholder, fontFamily = BookSerif, fontSize = 15.sp, color = scheme.onSurfaceVariant.copy(alpha = 0.7f))
                    }
                    inner()
                }
            },
        )
    }
}

@Composable
private fun ColorScheme.outlineStrongOrDefault(): Color = outline

@Composable
private fun <T> InkTabs(
    options: List<Pair<T, String>>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        options.forEach { (value, title) ->
            val on = value == selected
            val bar by animateFloatAsState(if (on) 1f else 0f, tween(180), label = "inkTab")
            Column(
                Modifier
                    .selectable(on, role = Role.RadioButton) { onSelect(value) }
                    .heightIn(min = 48.dp)
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    title,
                    fontFamily = BookSerif,
                    fontSize = 16.sp,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                    color = if (on) scheme.primary else scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .width((44 * bar.coerceAtLeast(0.01f)).dp)
                        .height(2.dp)
                        .background(if (on) scheme.primary else Color.Transparent),
                )
            }
        }
    }
}

@Composable
private fun PaperMenu(expanded: Boolean, onDismissRequest: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        shape = RoundedCornerShape(2.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        content = content,
    )
}

private object XuejianPaperMenuRenderer : ActionMenuRenderer {
    @Composable
    override fun Render(expanded: Boolean, entries: List<MenuEntryUi>, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
        val scheme = MaterialTheme.colorScheme
        PaperMenu(expanded = expanded, onDismissRequest = onDismiss) {
            entries.forEach { entry ->
                val color = if (entry.destructive) scheme.error else scheme.onSurface
                DropdownMenuItem(
                    text = { Text(entry.label, fontFamily = BookSerif, fontSize = 15.sp, fontWeight = FontWeight.Medium) },
                    enabled = entry.enabled,
                    leadingIcon = entry.icon?.let { { Icon(it, null, Modifier.size(19.dp)) } },
                    colors = MenuDefaults.itemColors(textColor = color, leadingIconColor = color),
                    onClick = {
                        onDismiss()
                        onSelect(entry.id)
                    },
                )
            }
        }
    }
}

private object XuejianSpineNavigationRenderer : RootNavigationRenderer {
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
        Row(Modifier.fillMaxSize().background(scheme.background)) {
            Column(
                Modifier
                    .width(SpineWidth)
                    .fillMaxHeight()
                    .background(scheme.surface)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clickable(role = Role.Button, onClick = onNewChat),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Add, language.pick("新增對話", "新增对话"), tint = scheme.primary, modifier = Modifier.size(22.dp))
                }
                XuejianHairline()
                Spacer(Modifier.weight(0.5f))
                roots.forEachIndexed { index, root ->
                    val on = root == selected
                    val label = when (root) {
                        Screen.CONVERSATIONS -> language.pick("對話", "对话")
                        Screen.CHARACTERS -> language.pick("角色", "角色")
                        Screen.LIBRARY -> language.pick("書庫", "书库")
                        else -> language.pick("設定", "设置")
                    }
                    val proximity = (1f - kotlin.math.abs(pagerPosition() - index)).coerceIn(0f, 1f)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .drawBehind {
                                if (proximity > 0.05f) {
                                    val w = 4.dp.toPx() * proximity
                                    val path = Path().apply {
                                        moveTo(size.width - w, 8.dp.toPx())
                                        lineTo(size.width, 8.dp.toPx())
                                        lineTo(size.width, size.height - 8.dp.toPx())
                                        lineTo(size.width - w, size.height - 8.dp.toPx())
                                        close()
                                    }
                                    drawPath(path, scheme.primary.copy(alpha = proximity))
                                }
                            }
                            .selectable(on, role = Role.Tab) { onSelect(root) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            label.toCharArray().joinToString("\n"),
                            fontFamily = BookSerif,
                            fontSize = 13.sp,
                            lineHeight = 16.sp,
                            fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                            color = if (on) scheme.primary else scheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                Spacer(Modifier.weight(0.5f))
            }
            Box(Modifier.width(1.dp).fillMaxHeight().background(scheme.outlineVariant))
            Box(Modifier.weight(1f).fillMaxHeight()) {
                content(PaddingValues(0.dp))
            }
        }
    }
}

private object XuejianDirectoryConversationsRenderer : ConversationsLayoutRenderer {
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
            containerColor = scheme.background,
            topBar = {
                XuejianLargeTitleHeader(
                    title = language.pick("對話", "对话"),
                    countText = if (conversations.isEmpty()) null else language.pick("${conversations.size} 則對話", "${conversations.size} 则对话"),
                )
            },
            bottomBar = {
                XuejianPageChrome.BottomActionBar {
                    XuejianPageChrome.PrimaryButton(language.pick("新增對話", "新增对话"), onNewChat, Modifier.fillMaxWidth())
                }
            },
        ) { padding ->
            if (conversations.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(padding).padding(28.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(language.pick("尚無對話記錄", "尚无对话记录"), fontFamily = BookSerif, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            language.pick("按下方「新增對話」開始，\n或先到「角色」挑一位角色。", "按下方「新增对话」开始，\n或先到「角色」挑一位角色。"),
                            fontSize = 14.sp, lineHeight = 22.sp, color = scheme.onSurfaceVariant, textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 24.dp)) {
                    itemsIndexed(conversations, key = { _, it -> it.id }) { index, conversation ->
                        if (index == 0) {
                            PaperEntry(
                                onClick = { onOpenConversation(conversation.id) },
                                onLongClick = { onRequestDelete(conversation) },
                                verticalPadding = 24,
                            ) {
                                Text(relativeTimeLabel(conversation.updatedAt), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = scheme.primary, maxLines = 1)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    conversation.title,
                                    fontFamily = BookSerif,
                                    fontSize = 26.sp,
                                    lineHeight = 39.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onBackground,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(language.pick("接著讀下去", "接着读下去"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = scheme.onSurfaceVariant)
                            }
                        } else {
                            PaperEntry(
                                onClick = { onOpenConversation(conversation.id) },
                                onLongClick = { onRequestDelete(conversation) },
                                line = false,
                                verticalPadding = 13,
                            ) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        conversation.title,
                                        Modifier.weight(1f, fill = false),
                                        fontFamily = BookSerif,
                                        fontSize = 17.sp,
                                        color = scheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .padding(horizontal = 10.dp)
                                            .height(1.dp)
                                            .drawBehind {
                                                drawLine(
                                                    scheme.outlineVariant, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx(),
                                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 4.dp.toPx())),
                                                )
                                            },
                                    )
                                    Text(relativeTimeLabel(conversation.updatedAt), fontSize = 12.sp, color = scheme.onSurfaceVariant, maxLines = 1)
                                }
                            }
                        }
                    }
                    item(key = "hint") {
                        Text(
                            language.pick("點擊開啟對話，長按刪除", "点击开启对话，长按删除"),
                            Modifier.padding(horizontal = PageMargin, vertical = 16.dp),
                            fontSize = 13.sp, color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private object XuejianTableProfilesRenderer : ProfilesLayoutRenderer {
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
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { XuejianLargeTitleHeader(title, if (profiles.isEmpty()) null else countLabel) },
            bottomBar = {
                XuejianPageChrome.BottomActionBar {
                    XuejianPageChrome.SecondaryButton(language.pick("匯入文件", "导入文件"), onImport, Modifier.weight(1f))
                    XuejianPageChrome.PrimaryButton(language.pick("新增$title", "新增$title"), onAdd, Modifier.weight(1f))
                }
            },
        ) { padding ->
            if (profiles.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(padding).padding(28.dp), contentAlignment = Alignment.Center) {
                    Text(
                        language.pick("按下方「新增$title」手動建立，或匯入 TXT、JSON、DOCX 文件。", "按下方「新增$title」手动建立，或导入 TXT、JSON、DOCX 文件。"),
                        fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                    )
                }
            } else {
                LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(profiles, key = { it.id }) { profile ->
                        PaperEntry(onClick = { onEdit(profile) }, onLongClick = { onRequestDelete(profile) }, verticalPadding = if (isCharacter) 18 else 14) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    profile.name,
                                    Modifier.weight(1f),
                                    fontFamily = BookSerif,
                                    fontSize = if (isCharacter) 23.sp else 19.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (isCharacter) {
                                    TextButton(onClick = { onStartChat(profile.id) }) {
                                        Text(language.pick("聊天", "聊天"), fontFamily = BookSerif, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                            if (profile.summary.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(profile.summary, fontSize = 14.sp, lineHeight = 23.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

private object XuejianLibraryRenderer : LibraryLayoutRenderer {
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
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { XuejianLargeTitleHeader(language.pick("資料庫", "资料库")) },
            bottomBar = {
                XuejianPageChrome.BottomActionBar {
                    XuejianPageChrome.SecondaryButton(language.pick("匯入 Persona", "导入 Persona"), onImportPersona, Modifier.weight(1f))
                    XuejianPageChrome.PrimaryButton(language.pick("新增 Persona", "新增 Persona"), onAddPersona, Modifier.weight(1f))
                }
            },
        ) { padding ->
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 24.dp)) {
                item {
                    PaperEntry(onClick = onOpenWorldSets, verticalPadding = 24, line = false) {
                        Text(language.pick("世界設定集", "世界设定集"), fontFamily = BookSerif, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Spacer(Modifier.height(4.dp))
                        Text(language.pick("地點、人物關係與規則", "地点、人物关系与规则"), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                item { XuejianPageChrome.SectionHeader("Persona", badge = if (personas.isEmpty()) null else "${personas.size}", modifier = Modifier.padding(horizontal = PageMargin)) }
                if (personas.isEmpty()) {
                    item {
                        Text(
                            language.pick("尚未建立 Persona。你仍然可以不指定身份直接聊天。", "尚未建立 Persona。你仍然可以不指定身份直接聊天。"),
                            Modifier.padding(horizontal = PageMargin, vertical = 12.dp),
                            fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(personas, key = { it.id }) { persona ->
                    PaperEntry(onClick = { onEditPersona(persona) }, onLongClick = { onRequestDeletePersona(persona) }, verticalPadding = 14) {
                        Text(persona.name, fontFamily = BookSerif, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                        if (persona.summary.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(persona.summary, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                item(key = "hint") {
                    Text(
                        language.pick("Persona 可以不存在，不影響一般聊天。", "Persona 可以不存在，不影响一般聊天。"),
                        Modifier.padding(horizontal = PageMargin, vertical = 16.dp),
                        fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private object XuejianSettingsRenderer : SettingsLayoutRenderer {
    @Composable
    override fun Render(
        language: AppLanguage,
        pendingLanguage: AppLanguage,
        onSelectPendingLanguage: (AppLanguage) -> Unit,
        onApplyLanguage: () -> Unit,
        entries: List<SettingsEntryUi>,
        footerNote: String,
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { XuejianLargeTitleHeader(language.pick("設定", "设置")) },
            bottomBar = {
                XuejianPageChrome.BottomActionBar {
                    XuejianPageChrome.PrimaryButton(
                        language.pick("套用語言", "应用语言"),
                        onApplyLanguage,
                        Modifier.fillMaxWidth(),
                        enabled = pendingLanguage != language,
                    )
                }
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
                entries.forEach { entry ->
                    PaperEntry(onClick = if (entry.enabled) entry.onClick else null, verticalPadding = 20) {
                        Text(entry.title, fontFamily = BookSerif, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        if (!entry.subtitle.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(entry.subtitle, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Column(Modifier.padding(horizontal = PageMargin)) {
                    Spacer(Modifier.height(22.dp))
                    Text(language.pick("語言", "语言"), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    InkTabs(AppLanguage.entries.map { it to it.label }, pendingLanguage, onSelectPendingLanguage)
                    Spacer(Modifier.height(18.dp))
                    Text(footerNote, Modifier.padding(bottom = 28.dp), fontSize = 13.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private object XuejianChatPageRenderer : ChatPageRenderer {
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
                            Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = events.onBack, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, state.language.pick("返回", "返回"), tint = scheme.onBackground)
                            }
                            Column(
                                Modifier.weight(1f).clickable(onClick = events.onRequestRename).padding(horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(state.title, fontFamily = BookSerif, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = scheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    state.modelName,
                                    Modifier.clickable(onClick = events.onOpenModels).padding(top = 2.dp, bottom = 2.dp),
                                    fontSize = 12.sp,
                                    color = scheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Box {
                                IconButton(onClick = { events.onToggleMoreMenu(true) }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Default.MoreVert, state.language.pick("更多對話功能", "更多对话功能"), tint = scheme.onBackground)
                                }
                                XuejianPaperMenuRenderer.Render(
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
                                    PaperField(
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
                                    Text(
                                        if (state.searchQuery.isNotBlank() && state.searchHits.isEmpty()) state.language.pick("找不到符合的訊息", "找不到符合的消息")
                                        else state.language.pick(
                                            "第 ${if (state.searchHits.isEmpty()) 0 else state.searchCurrentIndex + 1} / ${state.searchHits.size} 則",
                                            "第 ${if (state.searchHits.isEmpty()) 0 else state.searchCurrentIndex + 1} / ${state.searchHits.size} 则",
                                        ),
                                        Modifier.weight(1f), fontSize = 12.sp, color = scheme.onSurfaceVariant,
                                    )
                                    TextButton(onClick = { events.onToggleSearchResultsMenu(state.searchHits.isNotEmpty()) }, enabled = state.searchHits.isNotEmpty()) {
                                        Text(state.language.pick("結果", "结果"), fontFamily = BookSerif)
                                    }
                                    PaperMenu(state.searchActive && state.searchResultsMenuExpanded, { events.onToggleSearchResultsMenu(false) }) {
                                        LazyColumn(Modifier.width(state.searchMenuWidth).height(state.searchMenuHeight)) {
                                            itemsIndexed(state.searchHits, key = { _, hit -> hit.messageId }) { index, hit ->
                                                DropdownMenuItem(text = { Text(hit.snippet, maxLines = 2, overflow = TextOverflow.Ellipsis) }, onClick = { events.onSelectSearchResult(index) })
                                            }
                                        }
                                    }
                                    IconButton(onClick = events.onPreviousSearchResult, enabled = state.searchHits.isNotEmpty()) {
                                        Icon(Icons.Default.KeyboardArrowUp, state.language.pick("上一則", "上一则"))
                                    }
                                    IconButton(onClick = events.onNextSearchResult, enabled = state.searchHits.isNotEmpty()) {
                                        Icon(Icons.Default.KeyboardArrowDown, state.language.pick("下一則", "下一则"))
                                    }
                                }
                            }
                        }
                        XuejianHairline()
                    }
                },
                bottomBar = {
                    Column(Modifier.fillMaxWidth().background(scheme.background).navigationBarsPadding().imePadding()) {
                        XuejianHairline()
                        Row(
                            Modifier.fillMaxWidth().padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Box {
                                IconButton({ events.onToggleCreativeMenu(true) }, Modifier.size(48.dp), enabled = !state.streaming) {
                                    Icon(Icons.Default.HistoryEdu, state.language.pick("創作", "创作"), Modifier.size(24.dp))
                                }
                                XuejianPaperMenuRenderer.Render(
                                    expanded = state.creativeMenuExpanded,
                                    entries = state.creativeEntries,
                                    onDismiss = { events.onToggleCreativeMenu(false) },
                                    onSelect = events.onSelectCreativeAction,
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            PaperField(
                                value = state.input,
                                onValueChange = events.onInputChange,
                                modifier = Modifier.weight(1f),
                                placeholder = state.language.pick("輸入訊息", "输入消息"),
                                maxLines = 5,
                            )
                            Spacer(Modifier.width(14.dp))
                            val sealColor by animateColorAsState(if (state.streaming) scheme.secondary else scheme.primary, tween(200), label = "seal")
                            val sealInk = if (state.streaming) scheme.onSecondary else scheme.onPrimary
                            Box(
                                Modifier
                                    .size(48.dp)
                                    .drawBehind {
                                        drawRoundRect(sealColor, cornerRadius = CornerRadius(2.dp.toPx()))
                                        val inset = 4.dp.toPx()
                                        drawRect(sealInk.copy(alpha = 0.6f), Offset(inset, inset), Size(size.width - inset * 2, size.height - inset * 2), style = Stroke(1.dp.toPx()))
                                    }
                                    .clickable { if (state.streaming) events.onStopStreaming() else events.onSend() },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    if (state.streaming) Icons.Default.Stop else Icons.AutoMirrored.Filled.Send,
                                    if (state.streaming) state.language.pick("停止", "停止") else state.language.pick("送出", "发送"),
                                    tint = sealInk,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                        }
                    }
                },
            ) { padding ->
                timeline(
                    Modifier.fillMaxSize().padding(padding),
                    PaddingValues(start = PageMargin, top = if (state.legacyIncomplete) 46.dp else 18.dp, end = PageMargin, bottom = 28.dp),
                    ChatRowStyle(itemSpacing = 18.dp, horizontalPadding = PageMargin),
                )
            }
        }
    }
}

private object XuejianProseMessageFrameRenderer : MessageFrameRenderer {
    @Composable
    override fun Render(
        visuals: MessageVisuals,
        canExpandActions: Boolean,
        onToggleActions: () -> Unit,
        content: @Composable () -> Unit,
    ) {
        val scheme = MaterialTheme.colorScheme
        val opacity = visuals.bubbleOpacity.coerceIn(0.25f, 1f)
        val mod = when {
            visuals.isUser -> Modifier
                .fillMaxWidth()
                .background(scheme.surfaceVariant.copy(alpha = 0.4f * opacity))
                .drawBehind {
                    drawLine(scheme.primary, Offset(0f, 0f), Offset(0f, size.height), 3.dp.toPx())
                }
                .padding(start = 8.dp)

            visuals.isNarration -> Modifier
                .fillMaxWidth()
                .drawBehind {
                    val mid = size.width / 2
                    val half = 40.dp.toPx()
                    drawLine(scheme.outline, Offset(mid - half, 0f), Offset(mid + half, 0f), 1.dp.toPx())
                    drawLine(scheme.outline, Offset(mid - half, size.height), Offset(mid + half, size.height), 1.dp.toPx())
                }
                .padding(vertical = 4.dp)

            visuals.isPrivateNote -> Modifier
                .fillMaxWidth()
                .background(scheme.surface.copy(alpha = 0.85f * opacity))
                .drawBehind {
                    drawRect(scheme.outline, style = Stroke(1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))))
                }

            else -> Modifier
                .fillMaxWidth()
                .background(if (visuals.highlighted) scheme.primaryContainer.copy(alpha = 0.35f) else Color.Transparent)
        }
        Surface(
            modifier = mod.clickable(enabled = canExpandActions, onClick = onToggleActions),
            shape = RectangleShape,
            color = Color.Transparent,
            contentColor = scheme.onBackground,
        ) {
            Column {
                if (!visuals.isUser && !visuals.isNarration && !visuals.isPrivateNote) {
                    Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (visuals.isAuthored) visuals.authorLabel.orEmpty() else visuals.characterName ?: "AI",
                            fontFamily = BookSerif, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = scheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        Text(relativeTimeLabel(visuals.createdAt), fontSize = 11.sp, color = scheme.onSurfaceVariant)
                    }
                }
                content()
            }
        }
    }
}

private object XuejianMessageActionsRenderer : MessageActionsRenderer {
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
        Column(Modifier.fillMaxWidth().padding(top = 4.dp, start = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                primaryEntries.forEach { entry ->
                    IconButton(onClick = { onSelectAction(entry.id) }, enabled = entry.enabled, modifier = Modifier.size(40.dp)) {
                        if (entry.icon != null) Icon(entry.icon, entry.label, Modifier.size(18.dp), tint = if (entry.enabled) scheme.onSurfaceVariant else scheme.outlineVariant)
                        else Text(entry.shortLabel, fontSize = 12.sp, fontFamily = BookSerif)
                    }
                }
                if (moreEntries.isNotEmpty()) {
                    Box {
                        IconButton(onClick = { onToggleMore(true) }, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.MoreHoriz, language.pick("更多", "更多"), Modifier.size(19.dp), tint = scheme.onSurfaceVariant)
                        }
                        XuejianPaperMenuRenderer.Render(
                            expanded = moreExpanded,
                            entries = moreEntries,
                            onDismiss = { onToggleMore(false) },
                            onSelect = onSelectAction,
                        )
                    }
                }
                if (versionCount > 1) {
                    Spacer(Modifier.width(6.dp))
                    IconButton(onClick = onSelectPrevVersion, enabled = versionIndex > 0, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.ChevronLeft, language.pick("上一版", "上一版"), Modifier.size(16.dp))
                    }
                    Text("${versionIndex + 1}/$versionCount", fontSize = 12.sp, fontFamily = BookSerif, color = scheme.primary)
                    IconButton(onClick = onSelectNextVersion, enabled = versionIndex < versionCount - 1, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.ChevronRight, language.pick("下一版", "下一版"), Modifier.size(16.dp))
                    }
                }
            }
            if (!versionBadge.isNullOrBlank() || !metricsLine.isNullOrBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!versionBadge.isNullOrBlank()) XuejianPageChrome.Tag(versionBadge)
                    if (!metricsLine.isNullOrBlank()) Text(metricsLine, fontSize = 11.sp, color = scheme.onSurfaceVariant)
                }
            }
        }
    }
}

private object XuejianPageChrome : ThemePageChrome {
    @Composable
    override fun PageTopBar(title: String, language: AppLanguage, onBack: () -> Unit, subtitle: String?, actions: (@Composable RowScope.() -> Unit)?) {
        val scheme = MaterialTheme.colorScheme
        Column(Modifier.fillMaxWidth().background(scheme.background).statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, language.pick("返回", "返回"), tint = scheme.onBackground)
                }
                Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    Text(title, fontFamily = BookSerif, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = scheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (!subtitle.isNullOrBlank()) Text(subtitle, fontSize = 12.sp, color = scheme.onSurfaceVariant, maxLines = 1)
                }
                actions?.invoke(this)
            }
            XuejianHairline()
        }
    }

    @Composable
    override fun BottomActionBar(content: @Composable RowScope.() -> Unit) {
        Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).navigationBarsPadding().imePadding()) {
            XuejianHairline()
            Row(
                Modifier.fillMaxWidth().padding(horizontal = PageMargin, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }

    @Composable
    override fun SectionHeader(title: String, badge: String?, index: Int?, modifier: Modifier) {
        Column(modifier.fillMaxWidth().padding(top = 20.dp, bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontFamily = BookSerif, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                if (!badge.isNullOrBlank()) Text(badge, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(6.dp))
            XuejianHairline()
        }
    }

    @Composable
    override fun FormCard(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
        Column(
            modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).border(0.75.dp, MaterialTheme.colorScheme.outlineVariant).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content,
        )
    }

    @Composable
    override fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean, danger: Boolean, icon: ImageVector?) {
        val scheme = MaterialTheme.colorScheme
        Button(
            onClick = onClick, modifier = modifier.heightIn(min = 48.dp), enabled = enabled, shape = RoundedCornerShape(2.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (danger) scheme.error else scheme.primary, contentColor = if (danger) scheme.onError else scheme.onPrimary),
        ) {
            if (icon != null) { Icon(icon, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)) }
            Text(text, fontFamily = BookSerif, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }

    @Composable
    override fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean, danger: Boolean, icon: ImageVector?) {
        val scheme = MaterialTheme.colorScheme
        OutlinedButton(
            onClick = onClick, modifier = modifier.heightIn(min = 48.dp), enabled = enabled, shape = RoundedCornerShape(2.dp),
            border = BorderStroke(1.dp, if (danger) scheme.error else scheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = if (danger) scheme.error else scheme.onBackground),
        ) {
            if (icon != null) { Icon(icon, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)) }
            Text(text, fontFamily = BookSerif, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }

    @Composable
    override fun StyledField(
        value: String, onValueChange: (String) -> Unit, modifier: Modifier, label: String?, placeholder: String?,
        singleLine: Boolean, minLines: Int, maxLines: Int, isError: Boolean, enabled: Boolean,
        keyboardOptions: KeyboardOptions, visualTransformation: VisualTransformation,
    ) = PaperField(value, onValueChange, modifier, placeholder, label, singleLine, minLines, maxLines, isError, enabled, keyboardOptions, visualTransformation)

    @Composable
    override fun <T> SegmentPicker(options: List<Pair<T, String>>, selected: T?, onSelect: (T) -> Unit, modifier: Modifier) =
        InkTabs(options, selected, onSelect, modifier)

    @Composable
    override fun ToggleRow(title: String, detail: String?, checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier) {
        Row(modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, fontFamily = BookSerif, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                if (!detail.isNullOrBlank()) Text(detail, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }

    @Composable
    override fun StepperRow(value: String, language: AppLanguage, onMinus: () -> Unit, onPlus: () -> Unit, minusEnabled: Boolean, plusEnabled: Boolean) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onMinus, enabled = minusEnabled) { Icon(Icons.Default.Remove, language.pick("減少", "减少")) }
            Text(value, Modifier.widthIn(min = 56.dp), textAlign = TextAlign.Center, fontFamily = BookSerif, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onPlus, enabled = plusEnabled) { Icon(Icons.Default.Add, language.pick("增加", "增加")) }
        }
    }

    @Composable
    override fun RadioRow(selected: Boolean, title: String, subtitle: String?, enabled: Boolean, onClick: () -> Unit) {
        Row(Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = onClick, enabled = enabled)
            Column(Modifier.weight(1f).padding(start = 6.dp)) {
                Text(title, fontFamily = BookSerif, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                if (!subtitle.isNullOrBlank()) Text(subtitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    @Composable
    override fun CheckRow(checked: Boolean, title: String, subtitle: String?, onClick: () -> Unit) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = checked, onCheckedChange = { onClick() })
            Column(Modifier.weight(1f).padding(start = 6.dp)) {
                Text(title, fontFamily = BookSerif, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                if (!subtitle.isNullOrBlank()) Text(subtitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            shape = RoundedCornerShape(2.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(title, fontFamily = BookSerif, fontWeight = FontWeight.Bold, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface) },
            text = text,
            confirmButton = { confirmButton?.invoke() },
            dismissButton = dismissButton,
        )
    }

    @Composable
    override fun Tag(text: String, modifier: Modifier, filled: Boolean, tone: Color) {
        val scheme = MaterialTheme.colorScheme
        Box(
            modifier.border(0.75.dp, if (filled) scheme.primary else scheme.outline)
                .background(if (filled) scheme.primary else Color.Transparent)
                .padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
            Text(text, fontSize = 12.sp, fontFamily = BookSerif, fontWeight = FontWeight.SemiBold, color = if (filled) scheme.onPrimary else tone, maxLines = 1)
        }
    }
}
