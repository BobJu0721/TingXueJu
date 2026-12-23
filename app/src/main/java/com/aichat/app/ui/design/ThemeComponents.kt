package com.aichat.app.ui.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.ConversationEntity
import com.aichat.app.data.ProfileEntity
import com.aichat.app.data.ProfileType
import com.aichat.app.pick
import com.aichat.app.ui.AvatarCircle
import com.aichat.app.ui.EmptyState
import com.aichat.app.ui.Hairline
import com.aichat.app.ui.IconTile
import com.aichat.app.ui.LargeTitleHeader
import com.aichat.app.ui.SectionTitle
import com.aichat.app.ui.chat.MenuEntryUi
import com.aichat.app.ui.chat.MessageActionPlan
import com.aichat.app.ui.chat.SettingsEntryUi
import com.aichat.app.ui.clippedClickable
import com.aichat.app.ui.clippedCombinedClickable
import com.aichat.app.ui.relativeTimeLabel

/**
 * Default reusable frame/action/page renderers reading current [MaterialTheme] + [LocalThemeExtras].
 * Every theme inherits these defaults and overrides only the visual areas that distinguish it.
 */
object DefaultMessageFrameRenderer : MessageFrameRenderer {
    @Composable
    override fun Render(
        visuals: MessageVisuals,
        canExpandActions: Boolean,
        onToggleActions: () -> Unit,
        content: @Composable () -> Unit,
    ) {
        val extras = LocalThemeExtras.current
        val colors = MaterialTheme.colorScheme
        val alpha = visuals.bubbleOpacity.coerceIn(0.35f, 1f)
        val dashedColor = colors.outline

        if (!visuals.isPrivateNote && !visuals.isNarration && !visuals.isAuthored) {
            if (visuals.isUser) {
                val shape = extras.userBubbleShape
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .then(if (visuals.highlighted) Modifier.drawBorderHint(colors.primary) else Modifier)
                        .clickable(enabled = canExpandActions, onClick = onToggleActions),
                    shape = shape,
                    color = extras.userBubbleColor.copy(alpha = alpha),
                    contentColor = extras.userBubbleContentColor,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                ) {
                    content()
                }
            } else {
                Row(Modifier.fillMaxWidth()) {
                    if (extras.showChatAvatars) {
                        AvatarCircle(visuals.characterName ?: "AI", visuals.characterSeed, size = 40.dp)
                        Spacer(Modifier.width(10.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            visuals.characterName ?: "AI",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(4.dp))
                        val shape = extras.aiBubbleShape
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (visuals.highlighted) Modifier.drawBorderHint(colors.primary) else Modifier)
                                .clickable(enabled = canExpandActions, onClick = onToggleActions),
                            shape = shape,
                            color = extras.aiBubbleColor.copy(alpha = alpha),
                            contentColor = extras.aiBubbleContentColor,
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                        ) {
                            content()
                        }
                    }
                }
            }
        } else {
            val shape = extras.tileShape
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (visuals.isPrivateNote && extras.useDashedPrivateNote) {
                            Modifier.drawBehind {
                                drawRect(
                                    color = dashedColor,
                                    style = Stroke(
                                        width = 1.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
                                    ),
                                )
                            }
                        } else {
                            Modifier
                        },
                    )
                    .then(if (visuals.highlighted) Modifier.drawBorderHint(colors.primary) else Modifier)
                    .clickable(enabled = canExpandActions, onClick = onToggleActions),
                shape = shape,
                color = visuals.let {
                    if (it.isPrivateNote) extras.noteCardColor
                    else colors.surfaceVariant.copy(alpha = if (extras.isDark) 0.75f else 0.85f)
                },
                contentColor = colors.onSurface,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                border = if (visuals.isPrivateNote && !extras.useDashedPrivateNote) {
                    BorderStroke(1.dp, colors.outlineVariant)
                } else {
                    null
                },
            ) {
                content()
            }
        }
    }
}

private fun Modifier.drawBorderHint(color: Color): Modifier = drawBehind {
    drawRect(color = color, style = Stroke(width = 2.dp.toPx()))
}

object DefaultMessageActionsRenderer : MessageActionsRenderer {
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
        val extras = LocalThemeExtras.current
        val colors = MaterialTheme.colorScheme
        val startPad = if (!visuals.isUser && visuals.kind == com.aichat.app.data.MessageKind.CHAT && extras.showChatAvatars) 50.dp else 0.dp
        Column(
            modifier = (if (visuals.isUser) Modifier.fillMaxWidth(0.86f) else Modifier.fillMaxWidth().padding(start = startPad))
                .padding(top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                primaryEntries.forEach { entry ->
                    IconButton(
                        onClick = { onSelectAction(entry.id) },
                        enabled = entry.enabled,
                        modifier = Modifier.size(48.dp).testTag("msg-action-${entry.id}"),
                    ) {
                        val icon = entry.icon
                        if (icon != null) {
                            Icon(
                                icon,
                                contentDescription = entry.label,
                                modifier = Modifier.size(20.dp),
                                tint = if (entry.enabled) colors.onSurface else colors.onSurface.copy(alpha = 0.38f),
                            )
                        } else {
                            Text(entry.shortLabel, fontSize = 12.sp)
                        }
                    }
                }
                Box {
                    IconButton(
                        enabled = moreEntries.any { it.enabled } || moreEntries.isNotEmpty(),
                        onClick = { onToggleMore(true) },
                        modifier = Modifier.size(48.dp).testTag("msg-action-more"),
                    ) {
                        Icon(
                            Icons.Default.MoreHoriz,
                            contentDescription = language.pick("更多功能", "更多功能"),
                            modifier = Modifier.size(22.dp),
                            tint = colors.onSurface,
                        )
                    }
                    DefaultActionMenuRenderer.Render(
                        expanded = moreExpanded,
                        entries = moreEntries,
                        onSelect = onSelectAction,
                        onDismiss = { onToggleMore(false) },
                    )
                }
            }
            if (plan.showVersionPager) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        enabled = plan.canSelectPrevVersion,
                        onClick = onSelectPrevVersion,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, language.pick("上一版本", "上一版本"))
                    }
                    Text("${versionIndex + 1} / $versionCount", fontSize = 12.sp, color = colors.onSurfaceVariant)
                    IconButton(
                        enabled = plan.canSelectNextVersion,
                        onClick = onSelectNextVersion,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, language.pick("下一版本", "下一版本"))
                    }
                }
            }
            if (plan.showMetricsAndBadge) {
                versionBadge?.let {
                    Text(it, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.primary)
                }
                metricsLine?.let {
                    Text(
                        it,
                        fontSize = 12.sp,
                        fontFamily = extras.metaFontFamily,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

object DefaultConversationsLayoutRenderer : ConversationsLayoutRenderer {
    @Composable
    override fun Render(
        conversations: List<ConversationEntity>,
        language: AppLanguage,
        onNewChat: () -> Unit,
        onOpenConversation: (String) -> Unit,
        onRequestDelete: (ConversationEntity) -> Unit,
    ) {
        val extras = LocalThemeExtras.current
        val colors = MaterialTheme.colorScheme
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                LargeTitleHeader(
                    title = language.pick("對話", "对话"),
                    countText = if (conversations.isEmpty()) null
                    else language.pick("${conversations.size} 則對話", "${conversations.size} 则对话"),
                    onAdd = onNewChat,
                    addDescription = language.pick("新增對話", "新增对话"),
                )
            },
        ) { padding ->
            if (conversations.isEmpty()) {
                EmptyState(
                    language.pick("尚無對話記錄", "尚无对话记录"),
                    language.pick("點右上角「＋」開啟新對話，\n或先到「角色」挑一位角色。", "点右上角「＋」开启新对话，\n或先到「角色」挑一位角色。"),
                    Modifier.padding(padding),
                    emoji = "💬",
                )
            } else {
                LazyColumn(
                    Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(start = extras.pageHorizontalPadding, top = 8.dp, end = extras.pageHorizontalPadding, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(conversations, key = { it.id }) { conversation ->
                        ThemedListCard(
                            onClick = { onOpenConversation(conversation.id) },
                            onLongClick = { onRequestDelete(conversation) },
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AvatarCircle(conversation.title, conversation.id)
                                Spacer(Modifier.width(16.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        conversation.title,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        relativeTimeLabel(conversation.updatedAt),
                                        fontSize = 13.sp,
                                        fontFamily = extras.metaFontFamily,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                                Icon(
                                    Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp),
                                    tint = colors.onSurfaceVariant.copy(alpha = 0.5f),
                                )
                            }
                        }
                    }
                    item {
                        Text(
                            language.pick("點擊開啟對話，長按刪除", "点击开启对话，长按删除"),
                            Modifier.fillMaxWidth().padding(top = 4.dp),
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            color = colors.onSurfaceVariant.copy(alpha = 0.7f),
                        )
                    }
                }
            }
        }
    }
}

object DefaultProfilesLayoutRenderer : ProfilesLayoutRenderer {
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
        val extras = LocalThemeExtras.current
        val colors = MaterialTheme.colorScheme
        val title = if (type == ProfileType.CHARACTER) language.pick("角色", "角色") else "Persona"
        val countLabel = if (type == ProfileType.CHARACTER) language.pick("${profiles.size} 位角色", "${profiles.size} 位角色") else "${profiles.size} 個"
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                LargeTitleHeader(
                    title = title,
                    countText = if (profiles.isEmpty()) null else countLabel,
                    importAction = onImport,
                    importDescription = language.pick("匯入文件", "导入文件"),
                    onAdd = onAdd,
                    addDescription = language.pick("新增$title", "新增$title"),
                )
            },
        ) { padding ->
            if (profiles.isEmpty()) {
                EmptyState(
                    language.pick("還沒有$title", "还没有$title"),
                    language.pick("按右上角＋手動建立，或從 TXT、JSON、DOCX 文件交給 AI 整理。", "按右上角＋手动建立，或从 TXT、JSON、DOCX 文件交给 AI 整理。"),
                    Modifier.padding(padding),
                    emoji = "🎭",
                )
            } else {
                LazyColumn(
                    Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(start = extras.pageHorizontalPadding, top = 8.dp, end = extras.pageHorizontalPadding, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(profiles, key = { it.id }) { profile ->
                        ThemedProfileCard(
                            profile = profile,
                            canChat = type == ProfileType.CHARACTER,
                            language = language,
                            onEdit = { onEdit(profile) },
                            onStartChat = { onStartChat(profile.id) },
                            onLongClick = { onRequestDelete(profile) },
                        )
                    }
                    if (type == ProfileType.CHARACTER) {
                        item {
                            Text(
                                language.pick("支援匯入 TXT / JSON / DOCX 角色卡", "支援导入 TXT / JSON / DOCX 角色卡"),
                                Modifier.fillMaxWidth().padding(top = 4.dp),
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp,
                                color = colors.onSurfaceVariant.copy(alpha = 0.7f),
                            )
                        }
                    }
                }
            }
        }
    }
}

object DefaultLibraryLayoutRenderer : LibraryLayoutRenderer {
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
        val extras = LocalThemeExtras.current
        val colors = MaterialTheme.colorScheme
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { LargeTitleHeader(language.pick("資料庫", "资料库")) },
        ) { padding ->
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = extras.pageHorizontalPadding, top = 8.dp, end = extras.pageHorizontalPadding, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    ThemedListCard(onClick = onOpenWorldSets) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconTile(Icons.AutoMirrored.Filled.MenuBook)
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(language.pick("世界設定集", "世界设定集"), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
                                Spacer(Modifier.height(4.dp))
                                Text(language.pick("地點、人物關係與規則", "地点、人物关系与规则"), fontSize = 14.sp, color = colors.onSurfaceVariant)
                            }
                            Icon(Icons.Default.ChevronRight, null, modifier = Modifier.size(22.dp), tint = colors.onSurfaceVariant.copy(alpha = 0.5f))
                        }
                    }
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "PERSONA",
                            Modifier.weight(1f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = extras.metaFontFamily,
                            color = colors.onSurfaceVariant,
                            letterSpacing = 1.5.sp,
                        )
                        Box(
                            Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceVariant.copy(alpha = 0.7f))
                                .clickable(onClick = onImportPersona),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.UploadFile, language.pick("匯入 Persona", "导入 Persona"), modifier = Modifier.size(22.dp), tint = colors.onSurfaceVariant)
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(
                            Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceVariant.copy(alpha = 0.7f))
                                .clickable(onClick = onAddPersona),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.Add, language.pick("新增 Persona", "新增 Persona"), modifier = Modifier.size(24.dp), tint = colors.onSurfaceVariant)
                        }
                    }
                }
                if (personas.isEmpty()) {
                    item {
                        Text(
                            language.pick("尚未建立 Persona。你仍然可以不指定身份直接聊天。", "尚未建立 Persona。你仍然可以不指定身份直接聊天。"),
                            Modifier.padding(vertical = 6.dp),
                            fontSize = 14.sp,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
                items(personas, key = { it.id }) { persona ->
                    ThemedProfileCard(
                        profile = persona,
                        canChat = false,
                        language = language,
                        onEdit = { onEditPersona(persona) },
                        onStartChat = {},
                        onLongClick = { onRequestDeletePersona(persona) },
                    )
                }
                item {
                    Text(
                        language.pick("Persona 可以不存在，不影響一般聊天。", "Persona 可以不存在，不影响一般聊天。"),
                        Modifier.padding(top = 2.dp),
                        fontSize = 13.sp,
                        color = colors.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}

object DefaultSettingsLayoutRenderer : SettingsLayoutRenderer {
    @Composable
    override fun Render(
        language: AppLanguage,
        pendingLanguage: AppLanguage,
        onSelectPendingLanguage: (AppLanguage) -> Unit,
        onApplyLanguage: () -> Unit,
        entries: List<SettingsEntryUi>,
        footerNote: String,
    ) {
        val extras = LocalThemeExtras.current
        val colors = MaterialTheme.colorScheme
        var languageMenu by remember { mutableStateOf(false) }

        val grouped = remember(entries) { entries.groupBy { it.section } }

        Scaffold(
            containerColor = Color.Transparent,
            topBar = { LargeTitleHeader(language.pick("設定", "设置")) },
            bottomBar = {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(colors.background)
                        .padding(horizontal = extras.pageHorizontalPadding, vertical = 12.dp),
                ) {
                    Button(
                        onClick = onApplyLanguage,
                        Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        shape = extras.buttonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extras.accentFill,
                            contentColor = extras.onAccentFill,
                        ),
                    ) {
                        Text(language.pick("套用語言", "应用语言"), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                }
            },
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = extras.pageHorizontalPadding)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(extras.cardSpacing),
            ) {
                grouped.forEach { (section, sectionEntries) ->
                    SectionTitle(section)
                    sectionEntries.forEach { entry ->
                        ThemedSettingsRow(entry)
                    }
                }
                // Language selector sits in General flow so unsaved draft stays preserved.
                SectionTitle(language.pick("語言設定", "语言设置"))
                Box {
                    ThemedListCard(onClick = { languageMenu = true }) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconTile(Icons.Default.Public)
                            Spacer(Modifier.width(16.dp))
                            Text(
                                language.pick("語言", "语言"),
                                Modifier.weight(1f),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface,
                            )
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(colors.surfaceVariant.copy(alpha = 0.7f))
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                Text(pendingLanguage.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.onSurfaceVariant)
                            }
                        }
                    }
                    DropdownMenu(languageMenu, { languageMenu = false }) {
                        AppLanguage.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    onSelectPendingLanguage(option)
                                    languageMenu = false
                                },
                            )
                        }
                    }
                }
                Text(
                    footerNote,
                    Modifier.padding(top = 4.dp, bottom = 16.dp),
                    fontSize = 13.sp,
                    color = colors.onSurfaceVariant.copy(alpha = 0.72f),
                    lineHeight = 20.sp,
                )
            }
        }
    }
}

@Composable
internal fun ThemedListCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val extras = LocalThemeExtras.current
    val colors = MaterialTheme.colorScheme
    val shape = extras.cardShape
    val clickMod = when {
        onLongClick != null && onClick != null -> Modifier.clippedCombinedClickable(shape, onClick, onLongClick)
        onClick != null -> Modifier.clippedClickable(shape, onClick)
        else -> Modifier
    }
    if (extras.useHairlineCards) {
        Column(
            modifier
                .fillMaxWidth()
                .then(clickMod),
        ) {
            content()
            Hairline()
        }
    } else {
        Card(
            modifier
                .fillMaxWidth()
                .then(clickMod),
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = if (extras.useBorderedCards) BorderStroke(1.dp, colors.outlineVariant) else null,
        ) {
            content()
        }
    }
}

@Composable
internal fun ThemedSettingsRow(entry: SettingsEntryUi) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalThemeExtras.current
    ThemedListCard(
        modifier = Modifier.testTag("settings-entry-${entry.id}"),
        onClick = if (entry.enabled) entry.onClick else null,
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconTile(entry.icon)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    entry.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (entry.enabled) colors.onSurface else colors.onSurface.copy(alpha = 0.5f),
                )
                if (!entry.subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        entry.subtitle,
                        fontSize = 13.sp,
                        fontFamily = extras.metaFontFamily,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            if (!entry.badge.isNullOrBlank()) {
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(colors.primaryContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(entry.badge, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.onPrimaryContainer)
                }
            }
            Spacer(Modifier.width(4.dp))
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = colors.onSurfaceVariant.copy(alpha = 0.5f),
            )
        }
    }
}

@Composable
internal fun ThemedProfileCard(
    profile: ProfileEntity,
    canChat: Boolean,
    language: AppLanguage,
    onEdit: () -> Unit,
    onStartChat: () -> Unit,
    onLongClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    ThemedListCard(onClick = onEdit, onLongClick = onLongClick) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AvatarCircle(profile.name, profile.id)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    profile.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (profile.summary.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        profile.summary,
                        fontSize = 14.sp,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (!canChat) {
                Icon(Icons.Default.ChevronRight, null, modifier = Modifier.size(22.dp), tint = colors.onSurfaceVariant.copy(alpha = 0.5f))
            } else {
                Spacer(Modifier.width(10.dp))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(colors.primary.copy(alpha = 0.14f))
                        .clickable(onClick = onStartChat)
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.Chat, language.pick("開始聊天", "开始聊天"), modifier = Modifier.size(16.dp), tint = colors.primary)
                        Spacer(Modifier.width(5.dp))
                        Text(language.pick("聊天", "聊天"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.primary)
                    }
                }
            }
        }
    }
}
