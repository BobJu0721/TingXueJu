package com.aichat.app.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.tween
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.relocation.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.*
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield

/** 聊天＝展開的卷軸：上下木軸夾住內容，角色的話在書頁上，使用者的話在竹簡上，工具與模型都在拇指範圍內。 */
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
    var lastOpenedId by rememberSaveable { mutableStateOf<String?>(null) }
    var autoFollow by rememberSaveable(selectedId) { mutableStateOf(true) }
    var branchPaused by rememberSaveable(selectedId) { mutableStateOf(false) }
    var anchorId by rememberSaveable(selectedId) { mutableStateOf<String?>(null) }
    var anchorVersion by rememberSaveable(selectedId) { mutableStateOf<String?>(null) }
    var anchorBranch by rememberSaveable(selectedId) { mutableStateOf<String?>(null) }
    var anchorIndex by rememberSaveable(selectedId) { mutableIntStateOf(0) }
    var anchorOffset by rememberSaveable(selectedId) { mutableIntStateOf(0) }
    var restored by remember(selectedId) { mutableStateOf(false) }
    var showScrollToBottom by remember { mutableStateOf(false) }
    var fullChatWidth by remember { mutableIntStateOf(0) }
    var fullChatHeight by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val backgroundWidth = with(density) { fullChatWidth.toDp() }
    val backgroundHeight = with(density) { fullChatHeight.toDp() }
    val imeBottom = WindowInsets.ime.getBottom(density)
    var actionMessageId by remember(selectedId) { mutableStateOf<String?>(null) }
    var renameDialogVisible by remember(selectedId) { mutableStateOf(false) }
    var renameText by remember(selectedId, conversation?.title) { mutableStateOf(conversation?.title.orEmpty()) }
    val searchExpanded by viewModel.searchExpanded.collectAsStateWithLifecycle()
    var searchResultsMenu by remember(selectedId) { mutableStateOf(false) }
    var moreMenu by remember(selectedId) { mutableStateOf(false) }
    var consumedSearchLocation by rememberSaveable(selectedId) { mutableLongStateOf(0) }
    val searchFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val configuration = LocalConfiguration.current
    val searchMenuWidth = (configuration.screenWidthDp - 32).coerceIn(120, 300).dp
    val searchMenuHeight = minOf(searchState.hits.size.coerceAtMost(5) * 72, 320, configuration.screenHeightDp / 2).coerceAtLeast(1).dp
    // 創作入口：旁白、指定角色台詞、私人註記都有獨立編輯視窗，不覆蓋聊天輸入草稿。
    var narrationDraft by remember(selectedId) { mutableStateOf<String?>(null) }
    var noteDraft by remember(selectedId) { mutableStateOf<String?>(null) }
    var authoredDraft by remember(selectedId) { mutableStateOf<AuthoredDraft?>(null) }
    var authoredEditId by remember(selectedId) { mutableStateOf<String?>(null) }
    val searchActive = searchExpanded
    val highlightedMessageId = searchState.currentHit?.messageId.takeIf {
        searchState.conversationId == selectedId && searchState.branchId == routeSnapshot.branchId
    }
    val requestBack: () -> Unit = {
        when {
            searchResultsMenu -> searchResultsMenu = false
            searchActive && imeBottom > 0 -> { keyboard?.hide(); Unit }
            searchActive -> { autoFollow = false; viewModel.closeSearch() }
            else -> onBack()
        }
    }
    BackHandler(searchActive && imeBottom == 0) { requestBack() }
    val contextMap = remember(contexts) {
        contexts.associateBy { it.versionId }
    }
    val versionMap = remember(versions) { versions.groupBy { it.messageId } }
    val bottomAnchorIndex = messages.size
    LaunchedEffect(searchActive) {
        if (searchActive) {
            autoFollow = false
            // AnimatedVisibility attaches the field after the first frame.
            yield()
            runCatching { searchFocus.requestFocus() }
            keyboard?.show()
        }
    }
    LaunchedEffect(listState, messages, searchActive, restored) {
        snapshotFlow {
            Triple(
                listState.firstVisibleItemIndex,
                listState.firstVisibleItemScrollOffset,
                listState.isScrollInProgress,
            )
        }.collect { (index, offset, isScrolling) ->
            if (restored) {
                anchorId = messages.getOrNull(index)?.id
                anchorVersion = messages.getOrNull(index)?.currentVersionId
                anchorBranch = routeSnapshot.branchId
                anchorIndex = index
                anchorOffset = offset
                if (!searchActive && branchLocation == null && !branchPaused) autoFollow = listState.isNearBottom(bottomAnchorIndex)
            }
        }
    }
    LaunchedEffect(listState, messages.size) {
        snapshotFlow { messages.isNotEmpty() && !listState.isNearBottom(bottomAnchorIndex) }
            .distinctUntilChanged()
            .collect { showScrollToBottom = it }
    }
    LaunchedEffect(selectedId, messages.size) {
        if (branchLocation == null && !restored && selectedId != null && routeSnapshot.conversationId == selectedId && messages.isNotEmpty()) {
            if (selectedId == lastOpenedId && !autoFollow) {
                val index = messages.indexOfFirst { it.id == anchorId }.takeIf { it >= 0 }
                    ?: anchorIndex.coerceIn(0, messages.lastIndex)
                val offset = if (messages.getOrNull(index)?.currentVersionId == anchorVersion && anchorBranch == routeSnapshot.branchId) anchorOffset else 0
                listState.scrollToItem(index, offset)
            } else if (!searchActive) {
                listState.scrollToItem(bottomAnchorIndex)
                autoFollow = true
            }
            lastOpenedId = selectedId
            restored = true
        }
    }
    LaunchedEffect(messages.lastOrNull()?.id, messages.lastOrNull()?.content, autoFollow) {
        if (branchLocation == null && restored && messages.isNotEmpty() && autoFollow && !searchActive) listState.scrollToItem(bottomAnchorIndex)
    }
    LaunchedEffect(imeBottom) {
        if (branchLocation == null && restored && autoFollow && imeBottom > 0 && messages.isNotEmpty() && !searchActive) {
            yield()
            listState.scrollToItem(bottomAnchorIndex)
        }
    }
    LaunchedEffect(searchState.locating, searchActive) {
        if (!searchActive || searchState.locating <= consumedSearchLocation) return@LaunchedEffect
        consumedSearchLocation = searchState.locating
        val id = searchState.currentHit?.messageId ?: return@LaunchedEffect
        val index = messages.indexOfFirst { it.id == id }
        if (index >= 0) {
            autoFollow = false
            listState.animateScrollToItem(index)
        }
    }
    // 切換版本或編輯後定位在被切換的訊息，不要跳到很遠的尾端。
    LaunchedEffect(branchLocation, routeSnapshot) {
        val location = branchLocation ?: return@LaunchedEffect
        if (location.conversationId != selectedId || routeSnapshot.conversationId != location.conversationId ||
            routeSnapshot.branchId != location.branchId) return@LaunchedEffect
        autoFollow = false
        branchPaused = true
        val index = messages.indexOfFirst { it.id == location.messageId }.coerceAtLeast(0)
        listState.scrollToItem(index)
        restored = true
        lastOpenedId = selectedId
        viewModel.consumeBranchLocation(location.requestId)
    }
    LaunchedEffect(scrollTarget, messages) {
        if (branchLocation != null) return@LaunchedEffect
        val id = scrollTarget ?: return@LaunchedEffect
        val index = messages.indexOfFirst { it.id == id }
        if (index >= 0) {
            autoFollow = false
            listState.animateScrollToItem(index)
        }
        viewModel.consumeScrollToMessage()
    }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).onSizeChanged { size ->
        fullChatWidth = maxOf(fullChatWidth, size.width)
        fullChatHeight = maxOf(fullChatHeight, size.height)
    }) {
        if (fullChatWidth > 0 && fullChatHeight > 0) {
            Box(Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).requiredSize(backgroundWidth, backgroundHeight)) {
                // 沒有自訂背景圖時，底景是靜態的遠山；獨立成一層，捲動時不必重畫。
                if (conversation?.backgroundImagePath.isNullOrBlank()) {
                    Box(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.farMountains(darkTheme))
                }
                ChatBackground(
                    conversation?.backgroundImagePath.orEmpty(),
                    darkTheme,
                    fullChatWidth,
                    fullChatHeight,
                )
            }
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0.dp),
            topBar = {
                Column(Modifier.background(MaterialTheme.colorScheme.background)) {
                    Row(
                        Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 62.dp).padding(start = 8.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Back(language, requestBack)
                        Column(
                            Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .clickable {
                                    renameText = conversation?.title.orEmpty()
                                    renameDialogVisible = conversation != null
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Block(conversation?.title?.ifBlank { null } ?: language.pick("聽雪居", "听雪居"), 18, maxLines = 2)
                            if (messages.isNotEmpty()) Annot(language.pick("紀錄 ${messages.size}", "记录 ${messages.size}"), size = 12)
                        }
                        Box {
                            BarAction(Icons.Default.MoreVert, language.pick("更多對話功能", "更多对话功能")) { moreMenu = true }
                            LeafMenu(moreMenu, { moreMenu = false }) {
                                MenuRow(language.pick("搜尋對話", "搜索对话"), Icons.Default.Search) {
                                    moreMenu = false; autoFollow = false; viewModel.openSearch()
                                }
                                chatSettingActions(language).forEach { (screen, label, icon) ->
                                    MenuRow(label, icon) { moreMenu = false; searchResultsMenu = false; viewModel.openChatSettings(screen) }
                                }
                            }
                        }
                    }
                    AnimatedVisibility(searchActive) {
                        Column(Modifier.fillMaxWidth().padding(start = PageMargin, end = 6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                InkField(
                                    value = searchState.query,
                                    onValueChange = viewModel::setSearchQuery,
                                    modifier = Modifier.weight(1f).focusRequester(searchFocus),
                                    placeholder = language.pick("搜尋目前分支的訊息…", "搜索当前分支的消息…"),
                                    singleLine = true,
                                )
                                BarAction(Icons.Default.Close, language.pick("關閉搜尋", "关闭搜索")) {
                                    searchResultsMenu = false; autoFollow = false; keyboard?.hide(); viewModel.closeSearch()
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Annot(
                                    if (searchState.query.isNotBlank() && searchState.hits.isEmpty()) language.pick("找不到符合的訊息", "找不到符合的消息")
                                    else language.pick("第 ${if (searchState.hits.isEmpty()) 0 else searchState.currentIndex + 1} / ${searchState.hits.size} 則", "第 ${if (searchState.hits.isEmpty()) 0 else searchState.currentIndex + 1} / ${searchState.hits.size} 则"),
                                    Modifier.weight(1f),
                                )
                                Box {
                                    TextAction(
                                        language.pick("結果", "结果"),
                                        { searchResultsMenu = searchState.hits.isNotEmpty() },
                                        enabled = searchState.hits.isNotEmpty(),
                                    )
                                    LeafMenu(searchActive && searchResultsMenu, { searchResultsMenu = false }) {
                                        LazyColumn(
                                            // DropdownMenu measures intrinsic sizes; LazyColumn needs both dimensions fixed.
                                            Modifier.width(searchMenuWidth).height(searchMenuHeight),
                                        ) {
                                            itemsIndexed(searchState.hits, key = { _, hit -> hit.messageId }) { index, hit ->
                                                DropdownMenuItem(
                                                    text = { Text(hit.snippet, fontSize = 15.sp, lineHeight = 23.sp, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                                                    onClick = {
                                                        viewModel.selectSearchResult(index)
                                                        searchResultsMenu = false
                                                        keyboard?.hide()
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                                IconButton(onClick = viewModel::previousSearchResult, enabled = searchState.hits.isNotEmpty(), modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Default.KeyboardArrowUp, language.pick("上一則", "上一则"))
                                }
                                IconButton(onClick = viewModel::nextSearchResult, enabled = searchState.hits.isNotEmpty(), modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Default.KeyboardArrowDown, language.pick("下一則", "下一则"))
                                }
                            }
                        }
                    }
                    ScrollRod()
                }
            },
            bottomBar = {
                MessageComposer(viewModel, settings.model, language, onSend = { branchPaused = false; autoFollow = true }) { kind ->
                    when (kind) {
                        MessageKind.NARRATION -> narrationDraft = ""
                        MessageKind.PRIVATE_NOTE -> noteDraft = ""
                        else -> authoredDraft = AuthoredDraft(messageId = null, name = "", content = "")
                    }
                }
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                if (activeBranch?.legacyIncomplete == true) {
                    Note(
                        language.pick(
                            "舊版未保存後續紀錄：這是升級前建立的版本，只到這一則為止。",
                            "旧版未保存后续记录：这是升级前建立的版本，只到这一则为止。",
                        ),
                        Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = PageMargin, vertical = 10.dp),
                    )
                }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    if (waitingForBranch) CircularProgressIndicator(Modifier.align(Alignment.Center))
                    else if (messages.isEmpty()) EmptyState(language.pick("開始聊天", "开始聊天"), language.pick("輸入訊息，或從角色頁建立帶有開場白的對話。", "输入消息，或从角色页建立带有开场白的对话。"))
                    else LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize().testTag("chat-message-list"),
                        contentPadding = PaddingValues(
                            start = 10.dp,
                            top = 14.dp,
                            end = 10.dp,
                            bottom = 30.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(messages, key = { it.id }) { message ->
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
                                actionsVisible = actionMessageId == message.id,
                                onToggleActions = {
                                    actionMessageId = if (actionMessageId == message.id) null else message.id
                                },
                                onEdit = viewModel::requestEditMessage,
                                onSelectVersion = viewModel::requestSelectVersion,
                                onGenerateAlternative = {
                                    actionMessageId = null
                                    viewModel.requestGenerateAlternative(it)
                                },
                                onAiReplyFrom = {
                                    actionMessageId = null
                                    viewModel.requestAiReplyFrom(it)
                                },
                                onEditAuthored = { authoredEditId = it },
                                onAnswerFrom = viewModel::requestAnswerFrom,
                                onContinue = viewModel::requestContinue,
                                onDelete = viewModel::requestDeleteMessage,
                                onToggleExcluded = viewModel::toggleMessageExcluded,
                            )
                        }
                        item(key = "chat-bottom-anchor") {
                            Spacer(Modifier.height(1.dp))
                        }
                    }
                    // 外層是 Column，明確指定非 ColumnScope 的版本。
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showScrollToBottom,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.dp, bottom = 16.dp),
                        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
                    ) {
                        IconKey(Icons.Default.KeyboardArrowDown, language.pick("回到底部", "回到底部"), {
                            if (messages.isNotEmpty()) {
                                actionMessageId = null
                                branchPaused = false
                                autoFollow = true
                                chatScope.launch { listState.animateScrollToItem(bottomAnchorIndex) }
                            }
                        })
                    }
                }
            }
        }
    }
    if (renameDialogVisible) {
        AppDialog(
            onDismissRequest = { renameDialogVisible = false },
            title = language.pick("重新命名對話", "重新命名对话"),
            text = {
                InkField(renameText, { renameText = it }, Modifier.fillMaxWidth(), placeholder = language.pick("對話名稱", "对话名称"), singleLine = true)
            },
            confirmButton = {
                PrimaryAction(language.pick("儲存", "保存"), {
                    viewModel.renameConversation(renameText)
                    renameDialogVisible = false
                }, enabled = renameText.isNotBlank())
            },
            dismissButton = { QuietAction(language.pick("取消", "取消"), { renameDialogVisible = false }) },
        )
    }
    pendingMutation?.let { pending ->
        AppDialog(
            onDismissRequest = viewModel::dismissPendingMutation,
            title = language.pick("刪除這則訊息？", "删除这条消息？"),
            text = {
                Note(
                    language.pick(
                        "將刪除這則訊息在所有路線中的全部版本及生成資料。其他訊息會保留。",
                        "将删除这条消息在所有路线中的全部版本及生成数据。其他消息会保留。",
                    ),
                )
            },
            confirmButton = { PrimaryAction(language.pick("刪除", "删除"), viewModel::confirmPendingMutation, danger = true) },
            danger = true,
            dismissButton = { QuietAction(language.pick("取消", "取消"), viewModel::dismissPendingMutation) },
        )
    }
    LaunchedEffect(authoredEditId, messages) {
        val id = authoredEditId ?: return@LaunchedEffect
        authoredEditId = null
        val message = messages.firstOrNull { it.id == id } ?: return@LaunchedEffect
        authoredDraft = AuthoredDraft(id, message.authorName.orEmpty(), message.content)
    }
    narrationDraft?.let { draft ->
        AuthoredEditorDialog(
            title = language.pick("新增旁白", "新增旁白"),
            hint = language.pick("以旁白補寫故事事件，例如：三日後，眾人抵達山門。", "以旁白补写故事事件，例如：三日后，众人抵达山门。"),
            confirmLabel = language.pick("加入紀錄", "加入记录"),
            language = language,
            initialContent = draft,
            onDismiss = { narrationDraft = null },
            onConfirm = { _, text -> narrationDraft = null; viewModel.appendAuthoredMessage(MessageKind.NARRATION, text) },
        )
    }
    noteDraft?.let { draft ->
        AuthoredEditorDialog(
            title = language.pick("新增私人註記", "新增私人注记"),
            hint = language.pick("只有你自己看得到，不會提供給 AI，例如：後面可以考慮讓掌櫃與使者是舊識。", "只有你自己看得到，不会提供给 AI，例如：后面可以考虑让掌柜与使者是旧识。"),
            confirmLabel = language.pick("加入紀錄", "加入记录"),
            language = language,
            initialContent = draft,
            onDismiss = { noteDraft = null },
            onConfirm = { _, text -> noteDraft = null; viewModel.appendAuthoredMessage(MessageKind.PRIVATE_NOTE, text) },
        )
    }
    authoredDraft?.let { draft ->
        AuthoredEditorDialog(
            title = if (draft.messageId == null) language.pick("新增角色台詞", "新增角色台词") else language.pick("編輯角色台詞", "编辑角色台词"),
            hint = language.pick("替某個角色補寫台詞或動作，例如：樓上的房間，今晚不能進去。", "替某个角色补写台词或动作，例如：楼上的房间，今晚不能进去。"),
            confirmLabel = if (draft.messageId == null) language.pick("加入紀錄", "加入记录") else language.pick("儲存", "保存"),
            language = language,
            initialContent = draft.content,
            initialName = draft.name,
            characters = characters,
            onDismiss = { authoredDraft = null },
            onConfirm = { name, text ->
                val editing = draft.messageId
                authoredDraft = null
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

private fun chatSettingActions(language: AppLanguage) = listOf(
    Triple(Screen.CHAT_STORY, language.pick("劇情設定", "剧情设置"), Icons.Default.AutoStories),
    Triple(Screen.CHAT_BRANCHES, language.pick("對話分支", "对话分支"), Icons.Default.AccountTree),
    Triple(Screen.CHAT_MEMORY, language.pick("對話記憶", "对话记忆"), Icons.Default.History),
    Triple(Screen.CHAT_REPLY_SETTINGS, language.pick("回覆設定", "回复设置"), Icons.Default.Tune),
    Triple(Screen.CHAT_APPEARANCE, language.pick("外觀設定", "外观设置"), Icons.Default.Image),
)

/** 手寫訊息的編輯視窗狀態；`messageId == null` 表示新增。 */
private data class AuthoredDraft(val messageId: String?, val name: String, val content: String)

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

    AppDialog(
        onDismissRequest = onDismiss,
        title = title,
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (needsName) {
                    InkField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = language.pick("發言者", "发言者"),
                    )
                    if (characters.isNotEmpty()) {
                        Note(language.pick("從角色庫選擇（會保存當下的名字）", "从角色库选择（会保存当下的名字）"))
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                            characters.forEach { character ->
                                val picked = name == character.name
                                Text(
                                    character.name,
                                    Modifier
                                        .padding(end = 8.dp)
                                        .plaque(if (picked) MaterialTheme.colorScheme.gilt else MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.outline, corner = 10.dp)
                                        .clickable { name = character.name }
                                        .padding(horizontal = 16.dp, vertical = 13.dp),
                                    fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold,
                                    color = if (picked) MaterialTheme.colorScheme.onGilt else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
                InkField(
                    value = content,
                    onValueChange = { content = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    maxLines = 10,
                    placeholder = hint,
                )
                Note(
                    if (needsName) {
                        language.pick("角色庫改名或刪除都不會改寫既有署名。", "角色库改名或删除都不会改写既有署名。")
                    } else {
                        language.pick("只加入紀錄，不會要求 AI 回答。", "只加入记录，不会要求 AI 回答。")
                    },
                )
            }
        },
        confirmButton = { PrimaryAction(confirmLabel, { onConfirm(name.trim(), content.trim()) }, enabled = canConfirm) },
        dismissButton = { QuietAction(language.pick("取消", "取消"), onDismiss) },
    )
}

@Composable
private fun MessageComposer(viewModel: ChatViewModel, model: String, language: AppLanguage, onSend: () -> Unit, onCompose: (MessageKind) -> Unit) {
    val input by viewModel.input.collectAsStateWithLifecycle()
    val streaming by viewModel.isStreaming.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var creativeMenu by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).navigationBarsPadding().imePadding()) {
        val scheme = MaterialTheme.colorScheme
        ScrollRod()
        // 工具列：左邊創作，右邊目前模型，都在拇指範圍內。
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 創作入口收在具名選單裡，不把全部功能攤開在輸入列上。
            Box {
                Row(
                    Modifier
                        .heightIn(min = 48.dp)
                        .clickable(enabled = !streaming, role = Role.Button) { creativeMenu = true }
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val ink = if (streaming) scheme.onSurfaceVariant.copy(alpha = 0.5f) else scheme.onBackground
                    Icon(Icons.Default.HistoryEdu, language.pick("創作", "创作"), Modifier.size(21.dp), tint = ink)
                    Block(language.pick("創作", "创作"), 14, Modifier.padding(start = 6.dp).clearAndSetSemantics {}, color = ink, maxLines = 1)
                }
                LeafMenu(creativeMenu, { creativeMenu = false }) {
                    MenuRow(language.pick("旁白", "旁白"), Icons.AutoMirrored.Filled.Notes) { creativeMenu = false; onCompose(MessageKind.NARRATION) }
                    MenuRow(language.pick("指定角色台詞", "指定角色台词"), Icons.Default.RecordVoiceOver) { creativeMenu = false; onCompose(MessageKind.AUTHORED_CHARACTER) }
                    MenuRow(language.pick("私人註記", "私人注记"), Icons.Default.Lock) { creativeMenu = false; onCompose(MessageKind.PRIVATE_NOTE) }
                    MenuRow(language.pick("幫我擬回覆", "帮我拟回复"), Icons.Default.EditNote) { creativeMenu = false; viewModel.openDraftReply() }
                }
            }
            Spacer(Modifier.width(10.dp))
            Box(Modifier.size(1.dp, 18.dp).background(scheme.outline))
            Row(
                Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clickable(onClickLabel = language.pick("選擇模型", "选择模型"), onClick = viewModel::openModels)
                    .padding(start = 12.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Memory, null, Modifier.size(18.dp), tint = scheme.primary)
                Annot(model, Modifier.padding(horizontal = 8.dp).weight(1f, fill = false), color = scheme.primary)
                Icon(Icons.Default.UnfoldMore, null, Modifier.size(16.dp), tint = scheme.primary)
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            InkField(
                input,
                viewModel::setInput,
                Modifier.weight(1f),
                placeholder = language.pick("輸入訊息", "输入消息"),
                maxLines = 5,
            )
            Spacer(Modifier.width(10.dp))
            // 送出是鎏金（白天石青）；生成中換成硃紅的停止。
            val sendFill by animateColorAsState(if (streaming) scheme.error else scheme.gilt, tween(180), label = "send")
            val sendKey = remember { MutableInteractionSource() }
            Box(
                Modifier
                    .size(58.dp, 50.dp)
                    .sink(sendKey, 0.07f)
                    .plaque(
                        sendFill,
                        Color.Transparent,
                        corner = 9.dp, width = 1.5.dp,
                    )
                    .clickable(sendKey, LocalIndication.current) {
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
                SwapMark(streaming) { busy ->
                    Icon(
                        if (busy) Icons.Default.Stop else Icons.AutoMirrored.Filled.Send,
                        if (busy) language.pick("停止", "停止") else language.pick("送出", "发送"),
                        tint = if (busy) scheme.onError else scheme.onGilt,
                        modifier = Modifier.size(23.dp),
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
) {
    val clipboard = LocalClipboardManager.current
    var reasoningExpanded by remember(message.id) { mutableStateOf(false) }
    var worldInfoExpanded by remember(message.id) { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var editText by remember(message.id, message.content) { mutableStateOf(message.content) }
    var moreExpanded by remember(message.conversationId, message.id) { mutableStateOf(false) }
    LaunchedEffect(actionsVisible) {
        if (!actionsVisible) moreExpanded = false
    }
    val kind = message.kind
    val chatMessage = kind == MessageKind.CHAT
    val privateNote = kind == MessageKind.PRIVATE_NOTE
    // 只有一般聊天訊息套用使用者／AI 的對話樣式；旁白與私人註記另有版式。
    val user = chatMessage && message.role == "user"
    // 手寫內容不會有、也不該有假造的思考內容或生成統計。
    val reasoning = if (chatMessage && !user) generationContext?.reasoningContent.orEmpty().trim() else ""
    val worldHits = remember(generationContext) { jsonStrings(generationContext?.activatedWorldEntriesJson.orEmpty()) }
    val currentVersionIndex = versions.indexOfFirst { it.id == message.currentVersionId }.coerceAtLeast(0)
    val currentVersion = versions.getOrNull(currentVersionIndex)
    val canShowActions = message.content.isNotBlank() || reasoning.isNotBlank()
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    LaunchedEffect(actionsVisible, canShowActions) {
        if (actionsVisible && canShowActions) {
            yield()
            bringIntoViewRequester.bringIntoView()
        }
    }
    val narration = kind == MessageKind.NARRATION
    val scheme = MaterialTheme.colorScheme
    val authored = kind == MessageKind.AUTHORED_CHARACTER
    // 使用者的話靠右縮排，其餘滿版；操作列跟正文對齊。
    val indent = if (user) 44.dp else 0.dp
    // 面板底色吃使用者設定的透明度；框線都是畫上去的，不裁切內容。
    val opacity = bubbleOpacity.coerceIn(0.35f, 1f)
    val found = scheme.primary.takeIf { highlighted }
    Column(
        Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(bringIntoViewRequester),
    ) {
        // 外層只用矩形、不加形狀裁切：超高訊息的路徑命中測試會錯誤拒絕正文內的觸點。
        Surface(
            Modifier
                .fillMaxWidth()
                .padding(start = indent)
                .clickable(enabled = canShowActions, onClick = onToggleActions),
            shape = RectangleShape,
            color = Color.Transparent,
            contentColor = scheme.onBackground,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Column(
                when {
                    // 使用者：一片竹簡，右緣露出竹節與編繩。
                    user -> Modifier
                        .fillMaxWidth()
                        .bambooSlip(
                            scheme.userPanel.copy(alpha = opacity), scheme.bamboo, scheme.cord,
                            found ?: scheme.bamboo.copy(alpha = 0.7f), width = if (highlighted) 2.5.dp else 1.dp,
                        )
                        .padding(start = 16.dp, end = 26.dp, top = 9.dp, bottom = 14.dp)
                    // 旁白：上下各一道墨線，線中央一枚菱花。
                    narration -> Modifier
                        .fillMaxWidth()
                        .background(scheme.background.copy(alpha = opacity))
                        .drawBehind {
                            val stroke = (if (highlighted) 2.5.dp else 1.dp).toPx()
                            val gap = 16.dp.toPx()
                            val mid = size.width / 2
                            val bloom = 4.dp.toPx()
                            val tone = found ?: scheme.outline
                            listOf(bloom, size.height - bloom).forEach { y ->
                                drawLine(tone, Offset(0f, y), Offset(mid - gap, y), stroke)
                                drawLine(tone, Offset(mid + gap, y), Offset(size.width, y), stroke)
                                drawPath(
                                    Path().apply { moveTo(mid - bloom * 1.4f, y); lineTo(mid, y - bloom); lineTo(mid + bloom * 1.4f, y); lineTo(mid, y + bloom); close() },
                                    found ?: scheme.mark,
                                )
                            }
                        }
                        .padding(horizontal = 24.dp, vertical = 18.dp)
                    // 私人註記：夾在書裡的便箋，虛線框、頂端一條回紋。
                    privateNote -> Modifier
                        .fillMaxWidth()
                        .background(scheme.background.copy(alpha = opacity))
                        .drawBehind {
                            drawRect(
                                found ?: scheme.outline,
                                style = Stroke((if (highlighted) 2.5.dp else 1.dp).toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())).takeIf { !highlighted }),
                            )
                        }
                    // AI 與手寫角色：雙線版框的書頁，名字以魚尾起頭；手寫的魚尾是灰的。
                    else -> Modifier
                        .fillMaxWidth()
                        .pageFrame(scheme.surfaceContainer.copy(alpha = opacity), found ?: scheme.outline, width = if (highlighted) 2.5.dp else 1.5.dp)
                },
                horizontalAlignment = if (narration) Alignment.CenterHorizontally else Alignment.Start,
            ) {
                // 作者手寫的內容與私人註記都標明身份，不與使用者台詞、AI 回覆混淆。
                val byline = when {
                    user -> null
                    chatMessage -> characterName ?: "AI"
                    narration -> language.pick("旁白", "旁白")
                    kind == MessageKind.AUTHORED_CHARACTER -> language.pick(
                        "${message.authorName.orEmpty()}・手寫",
                        "${message.authorName.orEmpty()}・手写",
                    )
                    else -> language.pick("私人註記・不提供給 AI", "私人注记・不提供给 AI")
                }
                val time = relativeTimeLabel(message.createdAt)
                when {
                    user -> Annot(time, Modifier.align(Alignment.End).padding(bottom = 3.dp), size = 12)
                    narration -> Row(Modifier.padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Block(byline.orEmpty(), 13, color = scheme.onSurfaceVariant)
                        Spacer(Modifier.width(10.dp))
                        Annot(time, size = 12)
                    }
                    else -> Column(Modifier.fillMaxWidth()) {
                        if (privateNote) Box(Modifier.fillMaxWidth().height(12.dp).fret(scheme.outline, scheme.surfaceVariant))
                        Row(
                            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (!privateNote) {
                                FishTail(color = if (authored) scheme.onSurfaceVariant else scheme.mark)
                                Spacer(Modifier.width(9.dp))
                            }
                            Block(byline.orEmpty(), 16, Modifier.weight(1f), color = if (privateNote || authored) scheme.onSurface else scheme.primary, maxLines = 2)
                            Spacer(Modifier.width(10.dp))
                            Annot(time, size = 12)
                        }
                    }
                }
                val framed = !user && !narration
                Column(
                    if (framed) Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 17.dp) else Modifier,
                    horizontalAlignment = if (narration) Alignment.CenterHorizontally else Alignment.Start,
                ) {
                // 使用者明確刪除後留下的結構標記：沒有正文，只是讓其他路線還找得到分岔入口。
                if (message.deleted) StatusMark(language.pick("訊息已刪除", "消息已删除"))
                if (message.excluded) StatusMark(language.pick("已排除", "已排除"))
                if (reasoning.isNotBlank()) {
                    Column(Modifier.fillMaxWidth().background(scheme.surfaceVariant.copy(alpha = opacity.coerceAtLeast(0.85f)))) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { reasoningExpanded = !reasoningExpanded }
                                .padding(start = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                if (reasoningExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = scheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(language.pick("思考過程", "思考过程"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = scheme.onSurfaceVariant)
                            Spacer(Modifier.weight(1f))
                            IconButton({ clipboard.setText(AnnotatedString(reasoning)) }, Modifier.size(48.dp)) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = language.pick("複製思考內容", "复制思考内容"),
                                    modifier = Modifier.size(18.dp),
                                    tint = scheme.onSurfaceVariant,
                                )
                            }
                        }
                        Unfold(reasoningExpanded) {
                            SelectionContainer {
                                Text(
                                    reasoning,
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = canShowActions, onClick = onToggleActions)
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    fontSize = 14.sp,
                                    lineHeight = 23.sp,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
                if (message.content.isNotBlank()) {
                    val prose = LocalTextStyle.current.merge(ProseStyle)
                    ProvideTextStyle(
                        when {
                            narration -> prose.copy(textAlign = TextAlign.Center)
                            privateNote -> prose.copy(fontSize = 15.sp, lineHeight = 25.sp)
                            else -> prose
                        },
                    ) { SelectionContainer { MarkdownText(message.content) } }
                } else if (!user && isGenerating) {
                    LinearProgressIndicator(Modifier.padding(vertical = 14.dp).width(96.dp).height(6.dp), trackColor = scheme.surfaceVariant, strokeCap = StrokeCap.Butt)
                }
                if (worldHits.isNotEmpty()) {
                    Box(
                        Modifier.heightIn(min = 48.dp).clickable { worldInfoExpanded = !worldInfoExpanded },
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            language.pick("世界設定命中 ${worldHits.size} 條", "世界设定命中 ${worldHits.size} 条"),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.primary,
                        )
                    }
                    Unfold(worldInfoExpanded) { Note(worldHits.joinToString("\n")) }
                }
                }
            }
        }
        ActionsReveal(canShowActions && actionsVisible) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(start = indent)
                    .background(scheme.surfaceVariant.copy(alpha = bubbleOpacity.coerceIn(0.9f, 1f)))
                    .padding(start = 6.dp, end = 14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { clipboard.setText(AnnotatedString(message.content)) },
                        enabled = message.content.isNotBlank(),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(Icons.Default.ContentCopy, language.pick("複製", "复制"), Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(
                        enabled = historyActionsEnabled && message.content.isNotBlank(),
                        onClick = { if (kind == MessageKind.AUTHORED_CHARACTER) onEditAuthored(message.id) else editing = true },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(Icons.Default.Edit, language.pick("編輯", "编辑"), Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface)
                    }
                    // 私人註記沒有「重發／讓 AI 接話／續寫」，不能因誤切開關變成模型輸入。
                    if (!privateNote) {
                        IconButton(
                            enabled = historyActionsEnabled && !message.excluded && message.content.isNotBlank(),
                            onClick = {
                                when {
                                    !chatMessage -> onAiReplyFrom(message.id)
                                    user -> onAnswerFrom(message.id)
                                    else -> onGenerateAlternative(message.id)
                                }
                            },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                when {
                                    !chatMessage -> language.pick("讓 AI 接話", "让 AI 接话")
                                    user -> language.pick("重新發送", "重新发送")
                                    else -> language.pick("生成另一版", "生成另一版")
                                },
                                Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Box {
                        IconButton(
                            enabled = historyActionsEnabled,
                            onClick = { moreExpanded = true },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(Icons.Default.MoreHoriz, language.pick("更多功能", "更多功能"), Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onSurface)
                        }
                        LeafMenu(moreExpanded && actionsVisible && historyActionsEnabled, { moreExpanded = false }) {
                            if (message.isAiReply && canContinue) {
                                MenuRow(language.pick("續寫", "续写"), Icons.Default.Add, enabled = !message.excluded) {
                                    moreExpanded = false; onContinue(message.id)
                                }
                            }
                            // 私人註記永遠不提供給 AI，因此沒有這個開關。
                            if (!privateNote) {
                                MenuRow(
                                    if (message.excluded) language.pick("恢復提供給 AI", "恢复提供给 AI") else language.pick("不提供給 AI", "不提供给 AI"),
                                    if (message.excluded) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                ) { moreExpanded = false; onToggleExcluded(message.id) }
                            }
                            MenuRow(language.pick("刪除訊息", "删除消息"), Icons.Default.Delete, danger = true) {
                                moreExpanded = false; onDelete(message.id)
                            }
                        }
                    }
                }
                if (versions.size > 1) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            enabled = historyActionsEnabled && currentVersionIndex > 0,
                            onClick = { versions.getOrNull(currentVersionIndex - 1)?.let { onSelectVersion(message.id, it.id) } },
                        ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, language.pick("上一版本", "上一版本")) }
                        Annot("${currentVersionIndex + 1} / ${versions.size}", size = 15, color = scheme.onSurface, weight = FontWeight.Bold)
                        IconButton(
                            enabled = historyActionsEnabled && currentVersionIndex < versions.lastIndex,
                            onClick = { versions.getOrNull(currentVersionIndex + 1)?.let { onSelectVersion(message.id, it.id) } },
                        ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, language.pick("下一版本", "下一版本")) }
                    }
                }
                if (message.isAiReply) {
                    versionBadgeLabel(currentVersion, language)?.let {
                        Annot(it, Modifier.padding(horizontal = 10.dp), color = scheme.primary, weight = FontWeight.Bold)
                    }
                    val metrics = remember(message.content, generationContext, language) {
                        messageMetricsLabels(message.content, generationContext, false, language)
                    }
                    Annot(
                        metrics.singleLine,
                        Modifier.padding(start = 10.dp, end = 58.dp, bottom = 8.dp),
                        size = 12,
                        maxLines = 2,
                    )
                }
            }
        }
    }
    if (editing) {
        AppDialog(
            onDismissRequest = { editing = false },
            title = language.pick("編輯訊息", "编辑消息"),
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    InkField(editText, { editText = it }, Modifier.weight(1f, fill = false).fillMaxWidth(), minLines = 5, maxLines = 12)
                    Note(
                        if (user) language.pick("儲存後可按「重新發送」，不會自動要求 AI 回答。", "保存后可按「重新发送」，不会自动要求 AI 回答。")
                        else language.pick("儲存為新版本，不會自動要求 AI 回答。", "保存为新版本，不会自动要求 AI 回答。"),
                    )
                }
            },
            confirmButton = {
                PrimaryAction(language.pick("儲存", "保存"), {
                    onEdit(message.id, editText)
                    editing = false
                })
            },
            dismissButton = { QuietAction(language.pick("取消", "取消"), { editing = false }) },
        )
    }
}

@Composable
private fun StatusMark(text: String) = Tag(text, Modifier.padding(bottom = 8.dp), tone = MaterialTheme.colorScheme.error)

private fun versionBadgeLabel(version: MessageVersionEntity?, language: AppLanguage): String? = when {
    version?.status == MessageVersionStatus.PARTIAL -> language.pick("部分完成", "部分完成")
    version?.status == MessageVersionStatus.INTERRUPTED -> language.pick("生成中斷", "生成中断")
    version?.source == MessageVersionSource.CONTINUATION -> language.pick("本次續寫", "本次续写")
    version?.source == MessageVersionSource.AI_EDIT -> language.pick("人工編輯", "人工编辑")
    else -> null
}
