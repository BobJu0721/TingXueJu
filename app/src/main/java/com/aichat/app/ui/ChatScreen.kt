package com.aichat.app.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.tween
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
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
import com.aichat.app.ui.theme.Hearth
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield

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
                Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = Hearth.Edge, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Back(language, requestBack)
                        Box(
                            Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    renameText = conversation?.title.orEmpty()
                                    renameDialogVisible = conversation != null
                                }
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            HText(
                                conversation?.title?.ifBlank { null } ?: language.pick("聽雪居", "听雪居"),
                                21, weight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground, maxLines = 1,
                            )
                        }
                        IconBlock(Icons.Default.GridView, language.pick("更多對話功能", "更多对话功能"), { moreMenu = true })
                    }
                    AnimatedVisibility(searchActive) {
                        Column(
                            Modifier.fillMaxWidth().padding(start = Hearth.Edge, end = Hearth.Edge, bottom = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = searchState.query,
                                    onValueChange = viewModel::setSearchQuery,
                                    modifier = Modifier.weight(1f).focusRequester(searchFocus),
                                    placeholder = { Text(language.pick("搜尋目前分支的訊息…", "搜索当前分支的消息…"), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    leadingIcon = { Icon(Icons.Default.Search, null) },
                                    singleLine = true,
                                    shape = appFieldShape(), colors = appFieldColors(MaterialTheme.colorScheme.surface),
                                )
                                IconBlock(Icons.Default.Close, language.pick("關閉搜尋", "关闭搜索"), {
                                    searchResultsMenu = false; autoFollow = false; keyboard?.hide(); viewModel.closeSearch()
                                }, size = 56.dp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                HText(
                                    if (searchState.query.isNotBlank() && searchState.hits.isEmpty()) language.pick("找不到符合的訊息", "找不到符合的消息")
                                    else language.pick("第 ${if (searchState.hits.isEmpty()) 0 else searchState.currentIndex + 1} / ${searchState.hits.size} 則", "第 ${if (searchState.hits.isEmpty()) 0 else searchState.currentIndex + 1} / ${searchState.hits.size} 则"),
                                    15, Modifier.weight(1f).padding(start = 4.dp), color = MaterialTheme.colorScheme.onBackground, maxLines = 2,
                                )
                                Box {
                                    val hasHits = searchState.hits.isNotEmpty()
                                    Box(
                                        Modifier
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(MaterialTheme.colorScheme.tertiary)
                                            .clickable(enabled = hasHits, role = Role.Button) { searchResultsMenu = searchState.hits.isNotEmpty() }
                                            .padding(horizontal = 18.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        HText(language.pick("結果", "结果"), 16,
                                            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = if (hasHits) 1f else 0.45f))
                                    }
                                    DropdownMenu(searchActive && searchResultsMenu, { searchResultsMenu = false },
                                        shape = RoundedCornerShape(22.dp), containerColor = MaterialTheme.colorScheme.surface) {
                                        LazyColumn(
                                            // DropdownMenu measures intrinsic sizes; LazyColumn needs both dimensions fixed.
                                            Modifier.width(searchMenuWidth).height(searchMenuHeight),
                                        ) {
                                            itemsIndexed(searchState.hits, key = { _, hit -> hit.messageId }) { index, hit ->
                                                DropdownMenuItem(
                                                    text = { Text(hit.snippet, maxLines = 2, overflow = TextOverflow.Ellipsis) },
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
                                IconBlock(Icons.Default.KeyboardArrowUp, language.pick("上一則", "上一则"), viewModel::previousSearchResult, enabled = searchState.hits.isNotEmpty())
                                IconBlock(Icons.Default.KeyboardArrowDown, language.pick("下一則", "下一则"), viewModel::nextSearchResult, enabled = searchState.hits.isNotEmpty())
                            }
                        }
                    }
                }
            },
            bottomBar = {
                MessageComposer(viewModel, language, settings.model, onSend = { branchPaused = false; autoFollow = true }) { kind ->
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
                    val notice = butterTone()
                    HText(
                        language.pick(
                            "舊版未保存後續紀錄：這是升級前建立的版本，只到這一則為止。",
                            "旧版未保存后续记录：这是升级前建立的版本，只到这一则为止。",
                        ),
                        14,
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Hearth.Edge, vertical = 6.dp)
                            .background(notice.container, Hearth.BlockShape)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        color = notice.content,
                    )
                }
                Box(Modifier.fillMaxWidth().weight(1f)) {
                if (waitingForBranch) CircularProgressIndicator(Modifier.align(Alignment.Center).size(44.dp), strokeWidth = 5.dp)
                else if (messages.isEmpty()) EmptyState(language.pick("開始聊天", "开始聊天"), language.pick("輸入訊息，或從角色頁建立帶有開場白的對話。", "输入消息，或从角色页建立带有开场白的对话。"))
                else LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().testTag("chat-message-list"),
                    // 間距由每則訊息自己決定：同一人連續發言靠近，換人才拉開。
                    contentPadding = PaddingValues(start = Hearth.Edge, top = 4.dp, end = Hearth.Edge, bottom = 26.dp),
                ) {
                    itemsIndexed(messages, key = { _, message -> message.id }) { index, message ->
                        val grouped = messages.getOrNull(index - 1)?.let { sameSpeaker(it, message) } == true
                        Box(Modifier.fillMaxWidth().padding(top = if (index == 0) 0.dp else if (grouped) 4.dp else 18.dp)) {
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
                            grouped = grouped,
                        )
                        }
                    }
                    item(key = "chat-bottom-anchor") {
                        Spacer(Modifier.height(1.dp))
                    }
                }
                androidx.compose.animation.AnimatedVisibility(
                    visible = showScrollToBottom,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = Hearth.Edge, bottom = 2.dp),
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
                ) {
                    IconBlock(
                        Icons.Default.KeyboardArrowDown, language.pick("回到底部", "回到底部"),
                        {
                            if (messages.isNotEmpty()) {
                                actionMessageId = null
                                branchPaused = false
                                autoFollow = true
                                chatScope.launch { listState.animateScrollToItem(bottomAnchorIndex) }
                            }
                        },
                        tone = inkTone(),
                    )
                }
                }
            }
        }
    }
    if (moreMenu) BottomPanel({ moreMenu = false }) {
        val search = PanelAction(language.pick("搜尋對話", "搜索对话"), Icons.Default.Search) {
            moreMenu = false; autoFollow = false; viewModel.openSearch()
        }
        val actions = listOf(search) + chatSettingActions(language).map { (screen, label, icon) ->
            PanelAction(label, icon) { moreMenu = false; searchResultsMenu = false; viewModel.openChatSettings(screen) }
        }
        PanelWall(actions)
    }
    if (renameDialogVisible) {
        AppDialog(
            onDismissRequest = { renameDialogVisible = false },
            title = language.pick("重新命名對話", "重新命名对话"),
            confirmButton = {
                PrimaryAction(
                    language.pick("儲存", "保存"),
                    {
                        viewModel.renameConversation(renameText)
                        renameDialogVisible = false
                    },
                    Modifier.fillMaxWidth(),
                    enabled = renameText.isNotBlank(),
                )
            },
            dismissButton = { SecondaryAction(language.pick("取消", "取消"), { renameDialogVisible = false }, Modifier.fillMaxWidth()) },
        ) {
            OutlinedTextField(
                renameText,
                { renameText = it },
                Modifier.fillMaxWidth(),
                placeholder = { HText(language.pick("對話名稱", "对话名称"), 16, weight = FontWeight.Normal) },
                singleLine = true,
                shape = appFieldShape(), colors = appFieldColors(),
            )
        }
    }
    pendingMutation?.let {
        AppDialog(
            onDismissRequest = viewModel::dismissPendingMutation,
            title = language.pick("刪除這則訊息？", "删除这条消息？"),
            icon = Icons.Default.Delete,
            confirmButton = { PrimaryAction(language.pick("刪除", "删除"), viewModel::confirmPendingMutation, Modifier.fillMaxWidth(), danger = true) },
            dismissButton = { SecondaryAction(language.pick("取消", "取消"), viewModel::dismissPendingMutation, Modifier.fillMaxWidth()) },
        ) {
            HText(
                language.pick(
                    "將刪除這則訊息在所有路線中的全部版本及生成資料。其他訊息會保留。",
                    "将删除这条消息在所有路线中的全部版本及生成数据。其他消息会保留。",
                ),
                16, weight = FontWeight.Medium,
            )
        }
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

/** 同一人連續發言：身份、角色與署名都相同才算。 */
private fun sameSpeaker(previous: MessageEntity, current: MessageEntity): Boolean =
    previous.kind == current.kind && previous.role == current.role && previous.authorName == current.authorName

private class PanelAction(val label: String, val icon: ImageVector, val detail: String? = null, val onClick: () -> Unit)

/** 底部面板的磚牆：兩欄等高，每塊都在拇指範圍。 */
@Composable
private fun PanelWall(actions: List<PanelAction>) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Hearth.Gap),
    ) {
        actions.chunked(2).forEachIndexed { rowIndex, row ->
            ChoiceRow(row.size) { column, cell ->
                val action = row[column]
                ActionTile(
                    action.icon, action.label, action.onClick, cell,
                    when ((rowIndex * 2 + column) % 6) {
                        0 -> emberTone()
                        1 -> butterTone()
                        2 -> pineTone()
                        3 -> iceTone()
                        4 -> mutedTone()
                        else -> inkTone()
                    },
                    action.detail,
                )
            }
        }
    }
}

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
        confirmButton = { PrimaryAction(confirmLabel, { onConfirm(name.trim(), content.trim()) }, Modifier.fillMaxWidth(), enabled = canConfirm) },
        dismissButton = { SecondaryAction(language.pick("取消", "取消"), onDismiss, Modifier.fillMaxWidth()) },
    ) {
        if (needsName) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(language.pick("發言者", "发言者")) },
                shape = appFieldShape(), colors = appFieldColors(),
            )
            if (characters.isNotEmpty()) {
                HText(
                    language.pick("從角色庫選擇（會保存當下的名字）", "从角色库选择（会保存当下的名字）"), 13,
                    weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    characters.forEach { character ->
                        val tone = if (name == character.name) pineTone() else mutedTone()
                        Box(
                            Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(tone.container)
                                .clickable(role = Role.Button) { name = character.name }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) { HText(character.name, 15, color = tone.content, maxLines = 1) }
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
            placeholder = { HText(hint, 15, weight = FontWeight.Normal) },
            shape = appFieldShape(), colors = appFieldColors(),
        )
        HText(
            if (needsName) {
                language.pick("角色庫改名或刪除都不會改寫既有署名。", "角色库改名或删除都不会改写既有署名。")
            } else {
                language.pick("只加入紀錄，不會要求 AI 回答。", "只加入记录，不会要求 AI 回答。")
            },
            13, weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}


/** 輸入區：上排是拇指工具（創作、切換模型），下排是輸入框與大送出鈕。 */
@Composable
private fun MessageComposer(
    viewModel: ChatViewModel,
    language: AppLanguage,
    model: String,
    onSend: () -> Unit,
    onCompose: (MessageKind) -> Unit,
) {
    val input by viewModel.input.collectAsStateWithLifecycle()
    val streaming by viewModel.isStreaming.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var creativeMenu by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .imePadding()
            .padding(start = Hearth.Edge, end = Hearth.Edge, top = 8.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val creative = butterTone()
            ToolBlock(
                Icons.Default.AutoAwesome, language.pick("創作", "创作"), creative, Modifier,
                description = language.pick("創作", "创作"), enabled = !streaming,
            ) { creativeMenu = true }
            ToolBlock(Icons.Default.SwapHoriz, model, plainTone(), Modifier.weight(1f), onClick = viewModel::openModels)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
            OutlinedTextField(
                input,
                viewModel::setInput,
                Modifier.weight(1f).heightIn(min = 60.dp),
                placeholder = { Text(language.pick("輸入訊息", "输入消息")) },
                maxLines = 5,
                shape = RoundedCornerShape(22.dp),
                colors = appFieldColors(MaterialTheme.colorScheme.surface),
            )
            val colors = MaterialTheme.colorScheme
            val sendFill by animateColorAsState(if (streaming) colors.inverseSurface else colors.primary, tween(180), label = "send")
            val source = remember { MutableInteractionSource() }
            Box(
                Modifier
                    .size(60.dp)
                    .sink(source, 0.08f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(sendFill)
                    .clickable(source, LocalIndication.current, role = Role.Button) {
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
                        if (busy) Icons.Default.Stop else Icons.Default.ArrowUpward,
                        if (busy) language.pick("停止", "停止") else language.pick("送出", "发送"),
                        tint = if (busy) colors.inverseOnSurface else colors.onPrimary,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
        }
    }
    // 先關面板再開編輯窗，畫面上同時只會有一個對話框。
    if (creativeMenu) BottomPanel({ creativeMenu = false }) {
        PanelWall(listOf(
            PanelAction(language.pick("旁白", "旁白"), Icons.AutoMirrored.Filled.Notes, language.pick("補寫故事事件", "补写故事事件")) {
                creativeMenu = false; onCompose(MessageKind.NARRATION)
            },
            PanelAction(language.pick("指定角色台詞", "指定角色台词"), Icons.Default.RecordVoiceOver, language.pick("替角色開口", "替角色开口")) {
                creativeMenu = false; onCompose(MessageKind.AUTHORED_CHARACTER)
            },
            PanelAction(language.pick("私人註記", "私人注记"), Icons.Default.Lock, language.pick("只有你看得到", "只有你看得到")) {
                creativeMenu = false; onCompose(MessageKind.PRIVATE_NOTE)
            },
            PanelAction(language.pick("幫我擬回覆", "帮我拟回复"), Icons.Default.EditNote, language.pick("先看草稿再送出", "先看草稿再发送")) {
                creativeMenu = false; viewModel.openDraftReply()
            },
        ))
    }
}

/** 輸入列上方的工具磚。`description` 有值時由圖示提供語意，文字不重複朗讀。 */
@Composable
private fun ToolBlock(
    icon: ImageVector,
    label: String,
    tone: Tone,
    modifier: Modifier,
    description: String? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val content = if (enabled) tone.content else tone.content.copy(alpha = 0.45f)
    Row(
        modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(tone.container)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, description, Modifier.size(22.dp), tint = content)
        Spacer(Modifier.width(8.dp))
        HText(label, 15, if (description != null) Modifier.clearAndSetSemantics { } else Modifier, color = content, maxLines = 1)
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
    grouped: Boolean = false,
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
    // 只有一般聊天訊息套用使用者／AI 的對話樣式；手寫內容與私人註記另有卡片。
    val user = chatMessage && message.role == "user"
    // 手寫內容不會有、也不該有假造的思考內容或生成統計。
    val reasoning = if (chatMessage && !user) generationContext?.reasoningContent.orEmpty().trim() else ""
    val worldHits = remember(generationContext) { jsonStrings(generationContext?.activatedWorldEntriesJson.orEmpty()) }
    val currentVersionIndex = versions.indexOfFirst { it.id == message.currentVersionId }.coerceAtLeast(0)
    val currentVersion = versions.getOrNull(currentVersionIndex)
    val canShowActions = message.content.isNotBlank() || reasoning.isNotBlank()
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    LaunchedEffect(actionsVisible, canShowActions, moreExpanded) {
        if (actionsVisible && canShowActions) {
            yield()
            bringIntoViewRequester.bringIntoView()
        }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(bringIntoViewRequester),
        horizontalAlignment = if (user) Alignment.End else Alignment.Start,
    ) {
        val colors = MaterialTheme.colorScheme
        // 使用者是爐火橘實色塊，對方是中性磚；手寫內容與私人註記另用冰藍、奶油黃。
        val bubbleTone = when {
            privateNote -> butterTone()
            !chatMessage -> iceTone()
            user -> emberTone()
            else -> plainTone()
        }
        // 四角等半徑：非等半徑圓角在超高泡泡上會轉成路徑，影響命中測試。
        val bubbleShape = RoundedCornerShape(24.dp)
        // 泡泡可調透明度，字色依實際疊出來的底色決定，避免淡橘底配白字。
        val bubbleColor = if (chatMessage) bubbleTone.container.copy(alpha = bubbleOpacity.coerceIn(0.35f, 1f)) else bubbleTone.container
        val bubbleInk = if (user) {
            if (bubbleColor.compositeOver(colors.background).luminance() > 0.18f) Hearth.Ink else Color.White
        } else bubbleTone.content
        val bubbleContent: @Composable () -> Unit = {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 15.dp)) {
                // 作者手寫的內容與私人註記都標明身份，不與使用者台詞、AI 回覆混淆。
                if (!chatMessage) {
                    HText(
                        when (kind) {
                            MessageKind.NARRATION -> language.pick("旁白", "旁白")
                            MessageKind.AUTHORED_CHARACTER -> language.pick(
                                "${message.authorName.orEmpty()}・手寫",
                                "${message.authorName.orEmpty()}・手写",
                            )
                            else -> language.pick("私人註記・不提供給 AI", "私人注记・不提供给 AI")
                        },
                        14, weight = FontWeight.Black,
                    )
                    Spacer(Modifier.height(6.dp))
                }
                // 使用者明確刪除後留下的結構標記：沒有正文，只是讓其他路線還找得到分岔入口。
                if (message.deleted) HText(language.pick("訊息已刪除", "消息已删除"), 14)
                if (message.excluded) {
                    Tag(language.pick("已排除", "已排除"), inkTone())
                    Spacer(Modifier.height(8.dp))
                }
                if (reasoning.isNotBlank()) {
                    val inner = mutedTone()
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = inner.container,
                        contentColor = inner.content,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable { reasoningExpanded = !reasoningExpanded }
                                    .padding(start = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.Psychology, null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                HText(language.pick("思考過程", "思考过程"), 15, Modifier.weight(1f))
                                Icon(if (reasoningExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, Modifier.size(24.dp))
                                Box(
                                    Modifier.size(48.dp).clickable(role = Role.Button) { clipboard.setText(AnnotatedString(reasoning)) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Default.ContentCopy, language.pick("複製思考內容", "复制思考内容"), Modifier.size(20.dp))
                                }
                            }
                            Unfold(reasoningExpanded) {
                                SelectionContainer {
                                    Text(
                                        reasoning,
                                        Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = canShowActions, onClick = onToggleActions)
                                            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                        fontSize = 14.sp,
                                        lineHeight = 21.sp,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                if (message.content.isNotBlank()) {
                    SelectionContainer { MarkdownText(message.content) }
                } else if (!user && isGenerating) {
                    CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 4.dp)
                }
                if (worldHits.isNotEmpty()) {
                    Row(
                        Modifier.heightIn(min = 48.dp).clickable { worldInfoExpanded = !worldInfoExpanded },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Public, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        HText(language.pick("世界設定命中 ${worldHits.size} 條", "世界设定命中 ${worldHits.size} 条"), 14)
                    }
                    Unfold(worldInfoExpanded) { HText(worldHits.joinToString("\n") { "• $it" }, 14, weight = FontWeight.Medium) }
                }
            }
        }
        if (chatMessage && !user && !grouped) {
            HText(
                characterName ?: "AI", 14, Modifier.padding(start = 6.dp, bottom = 5.dp),
                color = MaterialTheme.colorScheme.onBackground, maxLines = 1,
            )
        }
        Box(
            if (user) Modifier.fillMaxWidth(0.88f) else Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Surface(
                (if (user) Modifier else Modifier.fillMaxWidth())
                    .then(if (highlighted) Modifier.border(4.dp, colors.onBackground, bubbleShape) else Modifier)
                    // 不要在點擊區外重複套用圓角裁切：泡泡高於約 8K 像素時，路徑命中測試會錯誤拒絕
                    // 正文內的觸點，導致點擊失效。圓角由 Surface(shape = bubbleShape) 自己裁切。
                    .clickable(enabled = canShowActions, onClick = onToggleActions),
                shape = bubbleShape,
                color = bubbleColor,
                contentColor = bubbleInk,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
            ) { bubbleContent() }
        }
        ActionsReveal(canShowActions && actionsVisible) {
            Column(Modifier.fillMaxWidth().padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LabeledAction(
                        Icons.Default.ContentCopy, language.pick("複製", "复制"), language.pick("複製", "复制"),
                        { clipboard.setText(AnnotatedString(message.content)) },
                        Modifier.weight(1f), enabled = message.content.isNotBlank(), tone = plainTone(),
                    )
                    LabeledAction(
                        Icons.Default.Edit, language.pick("編輯", "编辑"), language.pick("編輯", "编辑"),
                        { if (kind == MessageKind.AUTHORED_CHARACTER) onEditAuthored(message.id) else editing = true },
                        Modifier.weight(1f), enabled = historyActionsEnabled && message.content.isNotBlank(), tone = plainTone(),
                    )
                    // 私人註記沒有「重發／讓 AI 接話／續寫」，不能因誤切開關變成模型輸入。
                    if (!privateNote) {
                        LabeledAction(
                            Icons.Default.Refresh,
                            when {
                                !chatMessage -> language.pick("接話", "接话")
                                user -> language.pick("重發", "重发")
                                else -> language.pick("另一版", "另一版")
                            },
                            when {
                                !chatMessage -> language.pick("讓 AI 接話", "让 AI 接话")
                                user -> language.pick("重新發送", "重新发送")
                                else -> language.pick("生成另一版", "生成另一版")
                            },
                            {
                                when {
                                    !chatMessage -> onAiReplyFrom(message.id)
                                    user -> onAnswerFrom(message.id)
                                    else -> onGenerateAlternative(message.id)
                                }
                            },
                            Modifier.weight(1f),
                            enabled = historyActionsEnabled && !message.excluded && message.content.isNotBlank(), tone = pineTone(),
                        )
                    }
                    LabeledAction(
                        if (moreExpanded) Icons.Default.ExpandLess else Icons.Default.MoreHoriz,
                        language.pick("更多", "更多"), language.pick("更多功能", "更多功能"),
                        { moreExpanded = !moreExpanded },
                        Modifier.weight(1f), enabled = historyActionsEnabled, tone = plainTone(),
                    )
                }
                // 「更多」直接在行內展開第二排，不用會蓋住訊息的選單。
                Unfold(moreExpanded && historyActionsEnabled) { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (message.isAiReply && canContinue) MoreAction(
                        Icons.Default.Add, language.pick("續寫", "续写"), plainTone(), enabled = !message.excluded,
                    ) { moreExpanded = false; onContinue(message.id) }
                    // 私人註記永遠不提供給 AI，因此沒有這個開關。
                    if (!privateNote) MoreAction(
                        if (message.excluded) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        if (message.excluded) language.pick("恢復提供給 AI", "恢复提供给 AI") else language.pick("不提供給 AI", "不提供给 AI"),
                        plainTone(),
                    ) { moreExpanded = false; onToggleExcluded(message.id) }
                    MoreAction(
                        Icons.Default.Delete, language.pick("刪除訊息", "删除消息"), Tone(colors.errorContainer, colors.onErrorContainer),
                    ) { moreExpanded = false; onDelete(message.id) }
                } }
                if (versions.size > 1) {
                    Row(
                        Modifier.fillMaxWidth().clip(Hearth.BlockShape).background(colors.surface),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconBlock(
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft, language.pick("上一版本", "上一版本"),
                            { versions.getOrNull(currentVersionIndex - 1)?.let { onSelectVersion(message.id, it.id) } },
                            size = 52.dp, enabled = historyActionsEnabled && currentVersionIndex > 0,
                        )
                        HText("${currentVersionIndex + 1} / ${versions.size}", 18, Modifier.weight(1f), weight = FontWeight.Black, color = colors.onSurface, align = TextAlign.Center)
                        IconBlock(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight, language.pick("下一版本", "下一版本"),
                            { versions.getOrNull(currentVersionIndex + 1)?.let { onSelectVersion(message.id, it.id) } },
                            size = 52.dp, enabled = historyActionsEnabled && currentVersionIndex < versions.lastIndex,
                        )
                    }
                }
                if (message.isAiReply) {
                    val metrics = remember(message.content, generationContext, language) {
                        messageMetricsLabels(message.content, generationContext, false, language)
                    }
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.surface).padding(start = 14.dp, end = 62.dp, top = 8.dp, bottom = 8.dp)) {
                        versionBadgeLabel(currentVersion, language)?.let { HText(it, 13, color = colors.onSurface) }
                        HText(metrics.singleLine, 12, weight = FontWeight.Medium, color = colors.onSurfaceVariant, maxLines = 1)
                    }
                }
            }
        }
    }
    if (editing) {
        AppDialog(
            onDismissRequest = { editing = false },
            title = language.pick("編輯訊息", "编辑消息"),
            confirmButton = {
                PrimaryAction(
                    language.pick("儲存", "保存"),
                    {
                        onEdit(message.id, editText)
                        editing = false
                    },
                    Modifier.fillMaxWidth(),
                )
            },
            dismissButton = { SecondaryAction(language.pick("取消", "取消"), { editing = false }, Modifier.fillMaxWidth()) },
        ) {
            OutlinedTextField(
                value = editText,
                onValueChange = { editText = it },
                modifier = Modifier.fillMaxWidth(),
                minLines = 5,
                maxLines = 12,
                shape = appFieldShape(), colors = appFieldColors(),
            )
            HText(
                if (user) language.pick("儲存後可按「重發」重新發送，不會自動要求 AI 回答。", "保存后可按「重发」重新发送，不会自动要求 AI 回答。")
                else language.pick("儲存為新版本，不會自動要求 AI 回答。", "保存为新版本，不会自动要求 AI 回答。"),
                13, weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** 「更多」展開後的整寬動作列。 */
@Composable
private fun MoreAction(icon: ImageVector, label: String, tone: Tone, enabled: Boolean = true, onClick: () -> Unit) {
    val content = if (enabled) tone.content else tone.content.copy(alpha = 0.38f)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(Hearth.BlockShape)
            .background(tone.container)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(22.dp), tint = content)
        Spacer(Modifier.width(12.dp))
        HText(label, 16, color = content)
    }
}

private fun versionBadgeLabel(version: MessageVersionEntity?, language: AppLanguage): String? = when {
    version?.status == MessageVersionStatus.PARTIAL -> language.pick("部分完成", "部分完成")
    version?.status == MessageVersionStatus.INTERRUPTED -> language.pick("生成中斷", "生成中断")
    version?.source == MessageVersionSource.CONTINUATION -> language.pick("本次續寫", "本次续写")
    version?.source == MessageVersionSource.AI_EDIT -> language.pick("人工編輯", "人工编辑")
    else -> null
}
