package com.aichat.app.ui

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.relocation.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.Ios
import com.aichat.app.ui.chat.*
import com.aichat.app.ui.design.ChatPageEvents
import com.aichat.app.ui.design.ChatPageUi
import com.aichat.app.ui.design.ChatRowStyle
import com.aichat.app.ui.design.ChatSearchHitUi
import com.aichat.app.ui.design.LocalAppTheme
import com.aichat.app.ui.design.LocalExtraMessageActionHandler
import com.aichat.app.ui.design.LocalMessageMenuDecorator
import com.aichat.app.ui.design.LocalThemeExtras
import com.aichat.app.ui.design.MessageVisuals
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import kotlin.math.roundToInt

@Composable
internal fun ChatScreen(viewModel: ChatViewModel, language: AppLanguage, onBack: () -> Unit) {
    val routeSnapshot by viewModel.routeSnapshot.collectAsStateWithLifecycle()
    val branchLocation by viewModel.branchLocation.collectAsStateWithLifecycle()
    val waitingForBranch = branchLocation?.let { it.branchId != routeSnapshot.branchId || it.conversationId != routeSnapshot.conversationId } == true
    val messages = if (waitingForBranch) emptyList() else routeSnapshot.messages
    // 版本與生成資料取自同一份路線快照，不會和訊息清單分屬不同路線。
    val versions = routeSnapshot.versions
    val contexts = routeSnapshot.contexts
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val pendingMutation by viewModel.pendingMutation.collectAsStateWithLifecycle()
    val activeBranch by viewModel.activeBranch.collectAsStateWithLifecycle()
    val scrollTarget by viewModel.scrollToMessageId.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val activeAssistantMessageId by viewModel.activeAssistantMessageId.collectAsStateWithLifecycle()
    val streaming by viewModel.isStreaming.collectAsStateWithLifecycle()
    val summarizing by viewModel.isSummarizingConversation.collectAsStateWithLifecycle()
    val draftReply by viewModel.draftReply.collectAsStateWithLifecycle()
    val darkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val conversation by viewModel.selectedConversation.collectAsStateWithLifecycle()
    val characters by viewModel.characters.collectAsStateWithLifecycle()
    val characterName = conversation?.characterId?.let { id -> characters.find { it.id == id }?.name }
    val selectedId by viewModel.selectedConversationId.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val chatScope = rememberCoroutineScope()
    val anchorState = rememberChatScrollAnchorState(selectedId)
    val interaction = rememberChatInteractionState(selectedId, conversation?.title.orEmpty())
    val activeTheme = LocalAppTheme.current
    val themeExtras = LocalThemeExtras.current
    var fullChatWidth by remember { mutableIntStateOf(0) }
    var fullChatHeight by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val backgroundWidth = with(density) { fullChatWidth.toDp() }
    val backgroundHeight = with(density) { fullChatHeight.toDp() }
    val imeBottom = WindowInsets.ime.getBottom(density)
    val searchExpanded by viewModel.searchExpanded.collectAsStateWithLifecycle()
    val searchFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val configuration = LocalConfiguration.current
    val searchMenuWidth = (configuration.screenWidthDp - 32).coerceIn(120, 300).dp
    val searchMenuHeight = minOf(searchState.hits.size.coerceAtMost(5) * 72, 320, configuration.screenHeightDp / 2).coerceAtLeast(1).dp
    val searchActive = searchExpanded
    val highlightedMessageId = searchState.currentHit?.messageId.takeIf {
        searchState.conversationId == selectedId && searchState.branchId == routeSnapshot.branchId
    }
    val requestBack: () -> Unit = {
        when {
            interaction.searchResultsMenu -> interaction.searchResultsMenu = false
            searchActive && imeBottom > 0 -> { keyboard?.hide(); Unit }
            searchActive -> { anchorState.autoFollow = false; viewModel.closeSearch() }
            else -> onBack()
        }
    }
    BackHandler(searchActive && imeBottom == 0) { requestBack() }
    val contextMap = remember(contexts) { contexts.associateBy { it.versionId } }
    val versionMap = remember(versions) { versions.groupBy { it.messageId } }
    val bottomAnchorIndex = messages.size
    ChatScrollEffects(
        selectedId = selectedId,
        routeSnapshot = routeSnapshot,
        messages = messages,
        listState = listState,
        bottomAnchorIndex = bottomAnchorIndex,
        searchActive = searchActive,
        searchState = searchState,
        searchFocus = searchFocus,
        keyboard = keyboard,
        imeBottom = imeBottom,
        branchLocation = branchLocation,
        scrollTarget = scrollTarget,
        anchorState = anchorState,
        onConsumeBranchLocation = viewModel::consumeBranchLocation,
        onConsumeScrollToMessage = viewModel::consumeScrollToMessage,
    )
    val input by viewModel.input.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val hasBgImage = !conversation?.backgroundImagePath.isNullOrBlank()
    val headerActions = remember(language) { chatHeaderActions(language) }
    val creativeEntries = remember(language) { chatCreativeMenuEntries(language) }
    val pageUi = ChatPageUi(
        title = conversation?.title?.ifBlank { null } ?: language.pick("聽雪居", "听雪居"),
        messageCount = messages.size,
        modelName = settings.model,
        characterSeed = conversation?.characterId ?: selectedId.orEmpty(),
        hasBackgroundImage = hasBgImage,
        darkTheme = darkTheme,
        waitingForBranch = waitingForBranch,
        isEmpty = messages.isEmpty(),
        legacyIncomplete = activeBranch?.legacyIncomplete == true,
        searchActive = searchActive,
        searchQuery = searchState.query,
        searchHits = remember(searchState.hits) { searchState.hits.map { ChatSearchHitUi(it.messageId, it.snippet) } },
        searchCurrentIndex = searchState.currentIndex,
        searchResultsMenuExpanded = interaction.searchResultsMenu,
        searchMenuWidth = searchMenuWidth,
        searchMenuHeight = searchMenuHeight,
        moreMenuExpanded = interaction.moreMenu,
        input = input,
        streaming = streaming,
        creativeMenuExpanded = interaction.creativeMenu,
        headerActions = headerActions,
        creativeEntries = creativeEntries,
        language = language,
        searchFocusRequester = searchFocus,
    )
    val events = ChatPageEvents(
        onBack = requestBack,
        onRequestRename = {
            interaction.renameText = conversation?.title.orEmpty()
            interaction.renameDialogVisible = conversation != null
        },
        onOpenModels = viewModel::openModels,
        onToggleMoreMenu = { interaction.moreMenu = it },
        onSelectHeaderAction = { action ->
            if (action.screen == null) {
                anchorState.autoFollow = false
                viewModel.openSearch()
            } else {
                interaction.searchResultsMenu = false
                viewModel.openChatSettings(action.screen)
            }
        },
        onSearchQueryChange = viewModel::setSearchQuery,
        onCloseSearch = {
            interaction.searchResultsMenu = false
            anchorState.autoFollow = false
            keyboard?.hide()
            viewModel.closeSearch()
        },
        onPreviousSearchResult = viewModel::previousSearchResult,
        onNextSearchResult = viewModel::nextSearchResult,
        onToggleSearchResultsMenu = { interaction.searchResultsMenu = it },
        onSelectSearchResult = { index ->
            viewModel.selectSearchResult(index)
            interaction.searchResultsMenu = false
            keyboard?.hide()
        },
        onInputChange = viewModel::setInput,
        onSend = {
            anchorState.branchPaused = false
            anchorState.autoFollow = true
            viewModel.send()
            focusManager.clearFocus()
            keyboard?.hide()
        },
        onStopStreaming = viewModel::stopStreaming,
        onToggleCreativeMenu = { interaction.creativeMenu = it },
        onSelectCreativeAction = { id ->
            when (id) {
                ChatActionIds.COMPOSE_NARRATION -> interaction.narrationDraft = ""
                ChatActionIds.COMPOSE_AUTHORED -> interaction.authoredDraft = AuthoredDraft(messageId = null, name = "", content = "")
                ChatActionIds.COMPOSE_PRIVATE_NOTE -> interaction.noteDraft = ""
                ChatActionIds.COMPOSE_DRAFT_REPLY -> viewModel.openDraftReply()
            }
        },
    )
    Box(Modifier.fillMaxSize().onSizeChanged { size ->
        fullChatWidth = maxOf(fullChatWidth, size.width)
        fullChatHeight = maxOf(fullChatHeight, size.height)
    }) {
        activeTheme.chatPageRenderer.Render(
            state = pageUi,
            events = events,
            backgroundLayer = {
                if (fullChatWidth > 0 && fullChatHeight > 0) {
                    Box(Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).requiredSize(backgroundWidth, backgroundHeight)) {
                        ChatBackground(
                            conversation?.backgroundImagePath.orEmpty(),
                            darkTheme,
                            fullChatWidth,
                            fullChatHeight,
                        )
                    }
                }
            },
            timeline = { modifier, contentPadding, rowStyle ->
                Box(modifier) {
                    if (waitingForBranch) CircularProgressIndicator(Modifier.align(Alignment.Center))
                    else if (messages.isEmpty()) EmptyState(
                        language.pick("開始聊天", "开始聊天"),
                        language.pick("輸入訊息，或從角色頁建立帶有開場白的對話。", "输入消息，或从角色页建立带有开场白的对话。"),
                        Modifier.padding(contentPadding),
                    )
                    else LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize().testTag("chat-message-list"),
                        contentPadding = contentPadding,
                        verticalArrangement = Arrangement.spacedBy(rowStyle.itemSpacing),
                    ) {
                        itemsIndexed(messages, key = { _, it -> it.id }) { index, message ->
                            val prev = messages.getOrNull(index - 1)
                            val next = messages.getOrNull(index + 1)
                            val samePrev = rowStyle.groupConsecutiveSpeakers && prev != null &&
                                prev.kind == message.kind && prev.role == message.role &&
                                prev.authorName == message.authorName && !prev.deleted && !message.deleted
                            val sameNext = rowStyle.groupConsecutiveSpeakers && next != null &&
                                next.kind == message.kind && next.role == message.role &&
                                next.authorName == message.authorName && !next.deleted && !message.deleted
                            MessageBubble(
                                message = message,
                                versions = versionMap[message.id].orEmpty(),
                                generationContext = contextMap[message.currentVersionId],
                                language = language,
                                bubbleOpacity = conversation?.messageBubbleOpacity ?: 1f,
                                characterName = characterName,
                                characterSeed = conversation?.characterId ?: "ai",
                                isGenerating = message.id == activeAssistantMessageId,
                                canContinue = message.isAiReply && !message.excluded && message.content.isNotBlank() && message.id == messages.lastOrNull { it.isModelVisible }?.id,
                                highlighted = searchActive && message.id == highlightedMessageId,
                                historyActionsEnabled = !streaming && !summarizing && draftReply?.generating != true,
                                actionsVisible = interaction.actionMessageId == message.id,
                                onToggleActions = { interaction.toggleActions(message.id) },
                                onEdit = viewModel::requestEditMessage,
                                onSelectVersion = viewModel::requestSelectVersion,
                                onGenerateAlternative = {
                                    interaction.clearActions()
                                    viewModel.requestGenerateAlternative(it)
                                },
                                onAiReplyFrom = {
                                    interaction.clearActions()
                                    viewModel.requestAiReplyFrom(it)
                                },
                                onEditAuthored = { interaction.authoredEditId = it },
                                onAnswerFrom = viewModel::requestAnswerFrom,
                                onContinue = viewModel::requestContinue,
                                onDelete = viewModel::requestDeleteMessage,
                                onToggleExcluded = viewModel::toggleMessageExcluded,
                                branchId = routeSnapshot.branchId.orEmpty(),
                                sameSpeakerAsPrev = samePrev,
                                sameSpeakerAsNext = sameNext,
                                interaction = interaction,
                            )
                        }
                        item(key = "chat-bottom-anchor") {
                            Spacer(Modifier.height(1.dp))
                        }
                    }
                    if (activeBranch?.legacyIncomplete == true) {
                        Text(
                            language.pick(
                                "舊版未保存後續紀錄：這是升級前建立的版本，只到這一則為止。",
                                "旧版未保存后续记录：这是升级前建立的版本，只到这一则为止。",
                            ),
                            Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = contentPadding.calculateTopPadding().minus(42.dp).coerceAtLeast(6.dp), start = 12.dp, end = 12.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    AnimatedVisibility(
                        visible = anchorState.showScrollToBottom,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.dp, bottom = contentPadding.calculateBottomPadding().coerceAtLeast(16.dp) + 8.dp),
                        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
                    ) {
                        SmallFloatingActionButton(
                            onClick = {
                                if (messages.isNotEmpty()) {
                                    interaction.clearActions()
                                    anchorState.branchPaused = false
                                    anchorState.autoFollow = true
                                    chatScope.launch { listState.animateScrollToItem(bottomAnchorIndex) }
                                }
                            },
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.primary,
                            shape = CircleShape,
                        ) {
                            Icon(Icons.Default.KeyboardArrowDown, language.pick("回到底部", "回到底部"))
                        }
                    }
                }
            },
        )
    }
    if (interaction.renameDialogVisible) {
        AlertDialog(
            onDismissRequest = { interaction.renameDialogVisible = false },
            shape = themeExtras.dialogShape,
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    language.pick("重新命名對話", "重新命名对话"),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            text = {
                OutlinedTextField(
                    interaction.renameText,
                    { interaction.renameText = it },
                    Modifier.fillMaxWidth(),
                    placeholder = { Text(language.pick("對話名稱", "对话名称"), fontSize = 14.sp) },
                    singleLine = true,
                    shape = themeExtras.fieldShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                    ),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.renameConversation(interaction.renameText)
                        interaction.renameDialogVisible = false
                    },
                    enabled = interaction.renameText.isNotBlank(),
                    shape = themeExtras.buttonShape,
                ) { Text(language.pick("儲存", "保存"), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { interaction.renameDialogVisible = false }) { Text(language.pick("取消", "取消"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            },
        )
    }
    pendingMutation?.let { _ ->
        AlertDialog(
            onDismissRequest = viewModel::dismissPendingMutation,
            shape = themeExtras.dialogShape,
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    language.pick("刪除這則訊息？", "删除这条消息？"),
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    language.pick(
                        "將刪除這則訊息在所有路線中的全部版本及生成資料。其他訊息會保留。",
                        "将删除这条消息在所有路线中的全部版本及生成数据。其他消息会保留。",
                    ),
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmPendingMutation,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) { Text(language.pick("刪除", "删除")) }
            },
            dismissButton = { TextButton(onClick = viewModel::dismissPendingMutation) { Text(language.pick("取消", "取消")) } },
        )
    }
    LaunchedEffect(interaction.authoredEditId, messages) {
        val id = interaction.authoredEditId ?: return@LaunchedEffect
        interaction.authoredEditId = null
        val message = messages.firstOrNull { it.id == id } ?: return@LaunchedEffect
        interaction.authoredDraft = AuthoredDraft(id, message.authorName.orEmpty(), message.content)
    }
    interaction.narrationDraft?.let { draft ->
        AuthoredEditorDialog(
            title = language.pick("新增旁白", "新增旁白"),
            hint = language.pick("以旁白補寫故事事件，例如：三日後，眾人抵達山門。", "以旁白补写故事事件，例如：三日后，众人抵达山门。"),
            confirmLabel = language.pick("加入紀錄", "加入记录"),
            language = language,
            initialContent = draft,
            onDismiss = { interaction.narrationDraft = null },
            onConfirm = { _, text -> interaction.narrationDraft = null; viewModel.appendAuthoredMessage(MessageKind.NARRATION, text) },
        )
    }
    interaction.noteDraft?.let { draft ->
        AuthoredEditorDialog(
            title = language.pick("新增私人註記", "新增私人注记"),
            hint = language.pick("只有你自己看得到，不會提供給 AI，例如：後面可以考慮讓掌櫃與使者是舊識。", "只有你自己看得到，不会提供给 AI，例如：后面可以考虑让掌柜与使者是旧识。"),
            confirmLabel = language.pick("加入紀錄", "加入记录"),
            language = language,
            initialContent = draft,
            onDismiss = { interaction.noteDraft = null },
            onConfirm = { _, text -> interaction.noteDraft = null; viewModel.appendAuthoredMessage(MessageKind.PRIVATE_NOTE, text) },
        )
    }
    interaction.authoredDraft?.let { draft ->
        AuthoredEditorDialog(
            title = if (draft.messageId == null) language.pick("新增角色台詞", "新增角色台词") else language.pick("編輯角色台詞", "编辑角色台词"),
            hint = language.pick("替某個角色補寫台詞或動作，例如：樓上的房間，今晚不能進去。", "替某个角色补写台词或动作，例如：楼上的房间，今晚不能进去。"),
            confirmLabel = if (draft.messageId == null) language.pick("加入紀錄", "加入记录") else language.pick("儲存", "保存"),
            language = language,
            initialContent = draft.content,
            initialName = draft.name,
            characters = characters,
            onDismiss = { interaction.authoredDraft = null },
            onConfirm = { name, text ->
                val editing = draft.messageId
                interaction.authoredDraft = null
                if (editing == null) {
                    viewModel.appendAuthoredMessage(
                        MessageKind.AUTHORED_CHARACTER,
                        text,
                        authorName = name,
                        authorCharacterId = characters.firstOrNull { it.name == name }?.id,
                    )
                } else {
                    viewModel.requestEditAuthoredMessage(editing, text, name)
                }
            },
        )
    }
    draftReply?.let { state ->
        DraftReplyDialog(state, language, viewModel::updateDraftInstruction, viewModel::generateDraftReply,
            viewModel::stopDraftReply, viewModel::closeDraftReply, viewModel::acceptDraftReply,
            viewModel::dismissDraftReplacement)
    }
}

/**
 * 旁白、指定角色台詞與私人註記共用的編輯視窗。
 *
 * 有自己的文字狀態，關閉或取消都不會動到聊天輸入框的草稿。
 */
@Composable
private fun AuthoredEditorDialog(
    title: String,
    hint: String,
    confirmLabel: String,
    language: AppLanguage,
    initialContent: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, content: String) -> Unit,
    initialName: String? = null,
    characters: List<ProfileEntity> = emptyList(),
) {
    var content by remember(title) { mutableStateOf(initialContent) }
    var name by remember(title) { mutableStateOf(initialName.orEmpty()) }
    val needsName = initialName != null
    val canConfirm = content.isNotBlank() && (!needsName || name.isNotBlank())

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (needsName) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text(language.pick("發言者", "发言者")) },
                        shape = RoundedCornerShape(14.dp),
                    )
                    if (characters.isNotEmpty()) {
                        Text(
                            language.pick("從角色庫選擇（會保存當下的名字）", "从角色库选择（会保存当下的名字）"),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            characters.forEach { character ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (name == character.name) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                    },
                                    modifier = Modifier.clickable { name = character.name },
                                ) {
                                    Text(character.name, Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    maxLines = 10,
                    placeholder = { Text(hint, fontSize = 13.sp) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                    ),
                )
                Text(
                    if (needsName) {
                        language.pick("角色庫改名或刪除都不會改寫既有署名。", "角色库改名或删除都不会改写既有署名。")
                    } else {
                        language.pick("只加入紀錄，不會要求 AI 回答。", "只加入记录，不会要求 AI 回答。")
                    },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name.trim(), content.trim()) }, enabled = canConfirm, shape = RoundedCornerShape(14.dp)) {
                Text(confirmLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(language.pick("取消", "取消"), color = MaterialTheme.colorScheme.onSurfaceVariant) } },
    )
}


@Composable
private fun MessageComposer(viewModel: ChatViewModel, language: AppLanguage, onSend: () -> Unit, onCompose: (MessageKind) -> Unit) {
    val input by viewModel.input.collectAsStateWithLifecycle()
    val streaming by viewModel.isStreaming.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var creativeMenu by remember { mutableStateOf(false) }
    Surface(Modifier.navigationBarsPadding().imePadding(), color = iosBarColor()) {
        Column {
            Hairline()
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                // 創作入口收在具名選單裡，不把全部功能攤開在輸入列上。
                Box {
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .clickable(enabled = !streaming) { creativeMenu = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            language.pick("創作", "创作"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    val creativeEntries = remember(language) { chatCreativeMenuEntries(language) }
                    LocalAppTheme.current.creativeMenuRenderer.Render(
                        expanded = creativeMenu,
                        entries = creativeEntries,
                        onDismiss = { creativeMenu = false },
                        onSelect = { id ->
                            when (id) {
                                ChatActionIds.COMPOSE_NARRATION -> onCompose(MessageKind.NARRATION)
                                ChatActionIds.COMPOSE_AUTHORED -> onCompose(MessageKind.AUTHORED_CHARACTER)
                                ChatActionIds.COMPOSE_PRIVATE_NOTE -> onCompose(MessageKind.PRIVATE_NOTE)
                                ChatActionIds.COMPOSE_DRAFT_REPLY -> viewModel.openDraftReply()
                            }
                        },
                    )
                }
                Spacer(Modifier.width(6.dp))
                OutlinedTextField(
                    input,
                    viewModel::setInput,
                    Modifier.weight(1f),
                    placeholder = { Text(language.pick("輸入訊息", "输入消息")) },
                    maxLines = 5,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                    ),
                )
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (streaming) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                        .clickable {
                            if (streaming) viewModel.stopStreaming()
                            else {
                                onSend()
                                viewModel.send()
                                focusManager.clearFocus()
                                keyboard?.hide()
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (streaming) Icons.Default.Stop else Icons.AutoMirrored.Filled.Send,
                        if (streaming) language.pick("停止", "停止") else language.pick("送出", "发送"),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MessageBubble(
    message: MessageEntity,
    versions: List<MessageVersionEntity>,
    generationContext: GenerationContextEntity?,
    language: AppLanguage,
    bubbleOpacity: Float,
    characterName: String?,
    characterSeed: String,
    isGenerating: Boolean,
    canContinue: Boolean,
    highlighted: Boolean,
    historyActionsEnabled: Boolean,
    actionsVisible: Boolean,
    onToggleActions: () -> Unit,
    onEdit: (String, String) -> Unit,
    onSelectVersion: (String, String) -> Unit,
    onGenerateAlternative: (String) -> Unit,
    onAiReplyFrom: (String) -> Unit,
    onEditAuthored: (String) -> Unit,
    onAnswerFrom: (String) -> Unit,
    onContinue: (String) -> Unit,
    onDelete: (String) -> Unit,
    onToggleExcluded: (String) -> Unit,
    branchId: String = "",
    sameSpeakerAsPrev: Boolean = false,
    sameSpeakerAsNext: Boolean = false,
    interaction: ChatInteractionState? = null,
) {
    val clipboard = LocalClipboardManager.current
    val activeTheme = LocalAppTheme.current
    val themeExtras = LocalThemeExtras.current
    val menuDecorator = LocalMessageMenuDecorator.current
    val extraActionHandler = LocalExtraMessageActionHandler.current
    var localReasoningExpanded by remember(message.id) { mutableStateOf(false) }
    var localWorldInfoExpanded by remember(message.id) { mutableStateOf(false) }
    var localEditing by remember { mutableStateOf(false) }
    var localEditText by remember(message.id, message.content) { mutableStateOf(message.content) }
    val reasoningExpanded = interaction?.reasoningExpandedIds?.get(message.id) ?: localReasoningExpanded
    val setReasoningExpanded: (Boolean) -> Unit = { v ->
        if (interaction != null) interaction.reasoningExpandedIds[message.id] = v else localReasoningExpanded = v
    }
    val worldInfoExpanded = interaction?.worldInfoExpandedIds?.get(message.id) ?: localWorldInfoExpanded
    val setWorldInfoExpanded: (Boolean) -> Unit = { v ->
        if (interaction != null) interaction.worldInfoExpandedIds[message.id] = v else localWorldInfoExpanded = v
    }
    val editing = if (interaction != null) interaction.editingMessageId == message.id else localEditing
    val setEditing: (Boolean) -> Unit = { v ->
        if (interaction != null) {
            if (v) interaction.startEdit(message.id, message.content) else if (interaction.editingMessageId == message.id) interaction.clearEdit()
        } else {
            localEditing = v
        }
    }
    val editText = if (interaction != null && editing) interaction.editingMessageDraft else localEditText
    val setEditText: (String) -> Unit = { v ->
        if (interaction != null && editing) interaction.editingMessageDraft = v else localEditText = v
    }
    var moreExpanded by remember(message.conversationId, message.id) { mutableStateOf(false) }
    LaunchedEffect(actionsVisible) {
        if (!actionsVisible) moreExpanded = false
    }
    val kind = message.kind
    val chatMessage = kind == MessageKind.CHAT
    val privateNote = kind == MessageKind.PRIVATE_NOTE
    // 只有一般聊天訊息套用使用者／AI 的對話樣式；手寫內容與私人註記另有卡片。
    val user = chatMessage && message.role == "user"
    // 手寫內容不會有、也不該有假造的思考內容或生成統計。
    val reasoning = if (chatMessage && !user) generationContext?.reasoningContent.orEmpty().trim() else ""
    val worldHits = remember(generationContext) { jsonStrings(generationContext?.activatedWorldEntriesJson.orEmpty()) }
    val currentVersionIndex = versions.indexOfFirst { it.id == message.currentVersionId }.coerceAtLeast(0)
    val currentVersion = versions.getOrNull(currentVersionIndex)
    val plan = remember(
        kind,
        message.role,
        message.content,
        reasoning,
        message.excluded,
        message.deleted,
        message.isAiReply,
        canContinue,
        historyActionsEnabled,
        versions.size,
        currentVersionIndex,
    ) {
        buildMessageActionPlan(
            MessageActionInput(
                kind = kind,
                role = message.role,
                hasContent = message.content.isNotBlank(),
                hasReasoning = reasoning.isNotBlank(),
                excluded = message.excluded,
                deleted = message.deleted,
                isAiReply = message.isAiReply,
                isLastModelVisible = canContinue,
                historyActionsEnabled = historyActionsEnabled,
                versionCount = versions.size,
                currentVersionIndex = currentVersionIndex,
            ),
        )
    }
    val actionContext = remember(
        message.conversationId,
        branchId,
        message.id,
        message.currentVersionId,
        kind,
        message.role,
        message.excluded,
        historyActionsEnabled,
    ) {
        MessageActionContext(
            conversationId = message.conversationId,
            branchId = branchId,
            messageId = message.id,
            versionId = message.currentVersionId,
            kind = kind,
            role = message.role,
            excluded = message.excluded,
            historyActionsEnabled = historyActionsEnabled,
        )
    }
    val primaryEntries = remember(plan, message.excluded, language) {
        plan.primaryActions.map { it.toMenuEntryUi(plan, message.excluded, language) }
    }
    val moreEntries = remember(plan, message.excluded, language, actionContext, menuDecorator) {
        val base = plan.moreActions.map { it.toMenuEntryUi(plan, message.excluded, language) }
        menuDecorator(actionContext, base)
    }
    val dispatcher = remember(actionContext, plan, moreEntries, message.content, extraActionHandler) {
        MessageActionDispatcher(
            context = actionContext,
            plan = plan,
            moreEntries = moreEntries,
            onCopyContent = { clipboard.setText(AnnotatedString(message.content)) },
            onStartEdit = { setEditing(true) },
            onEditAuthored = onEditAuthored,
            onGenerateAlternative = onGenerateAlternative,
            onAiReplyFrom = onAiReplyFrom,
            onAnswerFrom = onAnswerFrom,
            onContinue = onContinue,
            onToggleExcluded = onToggleExcluded,
            onDelete = onDelete,
            onExtraAction = extraActionHandler,
        )
    }
    val canShowActions = plan.canExpandActions
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    LaunchedEffect(actionsVisible, canShowActions) {
        if (actionsVisible && canShowActions) {
            yield()
            bringIntoViewRequester.bringIntoView()
        }
    }
    val visuals = remember(
        message.id,
        kind,
        user,
        privateNote,
        message.authorName,
        characterName,
        characterSeed,
        bubbleOpacity,
        highlighted,
        message.excluded,
        message.deleted,
        isGenerating,
        message.createdAt,
        sameSpeakerAsPrev,
        sameSpeakerAsNext,
    ) {
        MessageVisuals(
            messageId = message.id,
            kind = kind,
            isUser = user,
            isPrivateNote = privateNote,
            isNarration = kind == MessageKind.NARRATION,
            isAuthored = kind == MessageKind.AUTHORED_CHARACTER,
            authorLabel = message.authorName,
            characterName = characterName,
            characterSeed = characterSeed,
            bubbleOpacity = bubbleOpacity,
            highlighted = highlighted,
            excluded = message.excluded,
            deleted = message.deleted,
            isGenerating = isGenerating,
            createdAt = message.createdAt,
            sameSpeakerAsPrev = sameSpeakerAsPrev,
            sameSpeakerAsNext = sameSpeakerAsNext,
        )
    }
    Column(
        Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(bringIntoViewRequester),
        horizontalAlignment = if (user) Alignment.End else Alignment.Start,
    ) {
        val dark = themeExtras.isDark
        val bubbleContent: @Composable () -> Unit = {
            Column(Modifier.padding(14.dp)) {
                // 作者手寫的內容與私人註記都標明身份，不與使用者台詞、AI 回覆混淆。
                if (!chatMessage) {
                    Text(
                        when (kind) {
                            MessageKind.NARRATION -> language.pick("旁白", "旁白")
                            MessageKind.AUTHORED_CHARACTER -> language.pick(
                                "${message.authorName.orEmpty()}・手寫",
                                "${message.authorName.orEmpty()}・手写",
                            )
                            else -> language.pick("私人註記・不提供給 AI", "私人注记・不提供给 AI")
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                }
                // 使用者明確刪除後留下的結構標記：沒有正文，只是讓其他路線還找得到分岔入口。
                if (message.deleted) {
                    Text(
                        language.pick("訊息已刪除", "消息已删除"),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (user) themeExtras.userBubbleContentColor.copy(alpha = 0.9f) else MaterialTheme.colorScheme.error,
                    )
                }
                if (message.excluded) {
                    Text(
                        language.pick("已排除", "已排除"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (user) themeExtras.userBubbleContentColor.copy(alpha = 0.9f) else MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.height(6.dp))
                }
                if (reasoning.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (user) Color.White.copy(alpha = 0.14f) else if (dark) Color(0xFF3A3A3C) else Color(0xFFE3E3E8),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { setReasoningExpanded(!reasoningExpanded) }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.Psychology, null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(6.dp))
                                Text("思考過程", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.weight(1f))
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = language.pick("複製思考內容", "复制思考内容"),
                                    modifier = Modifier.size(15.dp).clickable { clipboard.setText(AnnotatedString(reasoning)) },
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    if (reasoningExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (reasoningExpanded) {
                                SelectionContainer {
                                    Text(
                                        reasoning,
                                        Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = canShowActions, onClick = onToggleActions)
                                            .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                if (message.content.isNotBlank()) {
                    SelectionContainer { MarkdownText(message.content) }
                } else if (!user && isGenerating) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                }
                if (worldHits.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        language.pick("世界設定命中 ${worldHits.size} 條", "世界设定命中 ${worldHits.size} 条"),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (user) themeExtras.userBubbleContentColor.copy(alpha = 0.85f) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { setWorldInfoExpanded(!worldInfoExpanded) },
                    )
                    if (worldInfoExpanded) Text(worldHits.joinToString("\n") { "• $it" }, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        activeTheme.messageFrameRenderer.Render(
            visuals = visuals,
            canExpandActions = canShowActions,
            onToggleActions = onToggleActions,
            content = bubbleContent,
        )
        if (canShowActions && actionsVisible) {
            val metricsLine = if (plan.showMetricsAndBadge) {
                remember(message.content, generationContext, language) {
                    messageMetricsLabels(message.content, generationContext, false, language).singleLine
                }
            } else {
                null
            }
            activeTheme.messageActionsRenderer.Render(
                visuals = visuals,
                language = language,
                plan = plan,
                primaryEntries = primaryEntries,
                moreEntries = moreEntries,
                moreExpanded = moreExpanded && actionsVisible,
                onToggleMore = { moreExpanded = it },
                onSelectAction = { actionId -> dispatcher.dispatch(actionId) },
                versionIndex = currentVersionIndex,
                versionCount = versions.size,
                onSelectPrevVersion = {
                    versions.getOrNull(currentVersionIndex - 1)?.let { onSelectVersion(message.id, it.id) }
                },
                onSelectNextVersion = {
                    versions.getOrNull(currentVersionIndex + 1)?.let { onSelectVersion(message.id, it.id) }
                },
                versionBadge = if (plan.showMetricsAndBadge) versionBadgeLabel(currentVersion, language) else null,
                metricsLine = metricsLine,
            )
        }
    }
    if (editing) {
        val chrome = activeTheme.pageChrome
        chrome.DialogFrame(
            onDismissRequest = { setEditing(false) },
            title = language.pick("編輯訊息", "编辑消息"),
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    chrome.StyledField(
                        value = editText,
                        onValueChange = { setEditText(it) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 5,
                        maxLines = 12,
                    )
                    Text(
                        if (user) language.pick("儲存後可按 ⟳ 重新發送，不會自動要求 AI 回答。", "保存后可按 ⟳ 重新发送，不会自动要求 AI 回答。")
                        else language.pick("儲存為新版本，不會自動要求 AI 回答。", "保存为新版本，不会自动要求 AI 回答。"),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                chrome.PrimaryButton(
                    text = language.pick("儲存", "保存"),
                    onClick = {
                        onEdit(message.id, editText)
                        setEditing(false)
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { setEditing(false) }) {
                    Text(language.pick("取消", "取消"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        )
    }
}

private fun versionBadgeLabel(version: MessageVersionEntity?, language: AppLanguage): String? = when {
    version?.status == MessageVersionStatus.PARTIAL -> language.pick("部分完成", "部分完成")
    version?.status == MessageVersionStatus.INTERRUPTED -> language.pick("生成中斷", "生成中断")
    version?.source == MessageVersionSource.CONTINUATION -> language.pick("本次續寫", "本次续写")
    version?.source == MessageVersionSource.AI_EDIT -> language.pick("人工編輯", "人工编辑")
    else -> null
}
