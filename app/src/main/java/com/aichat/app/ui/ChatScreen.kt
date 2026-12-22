package com.aichat.app.ui

import androidx.compose.animation.core.tween
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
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
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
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
    // 與底線相差在這個距離內仍視為停在底部（沿用原本 96px 加上 26dp 尾端留白）。
    val nearBottomPx = 96 + with(density) { 26.dp.roundToPx() }
    val glass = rememberGlassSource()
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
                if (!searchActive && branchLocation == null && !branchPaused) autoFollow = listState.isNearBottom(bottomAnchorIndex, nearBottomPx)
            }
        }
    }
    LaunchedEffect(listState, messages.size) {
        snapshotFlow { messages.isNotEmpty() && !listState.isNearBottom(bottomAnchorIndex, nearBottomPx) }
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
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0.dp),
            topBar = {
                CompositionLocalProvider(LocalGlassSource provides glass) {
                GlassPane(Modifier.statusBarsPadding().padding(start = 12.dp, end = 12.dp, top = 6.dp).fillMaxWidth(), radius = 32.dp) {
                Column {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Back(language, requestBack)
                        Column(
                            Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    renameText = conversation?.title.orEmpty()
                                    renameDialogVisible = conversation != null
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                conversation?.title?.ifBlank { null } ?: language.pick("聽雪居", "听雪居"),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Box {
                            IconButton(onClick = { moreMenu = true }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Default.MoreVert, language.pick("更多對話功能", "更多对话功能"), tint = MaterialTheme.colorScheme.primary)
                            }
                            DropdownMenu(moreMenu, { moreMenu = false }, border = iceMenuBorder()) {
                                DropdownMenuItem(text = { Text(language.pick("搜尋對話", "搜索对话")) },
                                    leadingIcon = { Icon(Icons.Default.Search, null) },
                                    onClick = { moreMenu = false; autoFollow = false; viewModel.openSearch() })
                                chatSettingActions(language).forEach { (screen, label, icon) ->
                                    DropdownMenuItem(text = { Text(label) }, leadingIcon = { Icon(icon, null) },
                                        onClick = { moreMenu = false; searchResultsMenu = false; viewModel.openChatSettings(screen) })
                                }
                            }
                        }
                    }
                    AnimatedVisibility(searchActive) {
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = searchState.query,
                                onValueChange = viewModel::setSearchQuery,
                                modifier = Modifier.weight(1f).focusRequester(searchFocus),
                                placeholder = { Text(language.pick("搜尋目前分支的訊息…", "搜索当前分支的消息…")) },
                                leadingIcon = { Icon(Icons.Default.Search, null) },
                                singleLine = true,
                                shape = appFieldShape(), colors = appFieldColors(),
                            )
                            IconButton(onClick = { searchResultsMenu = false; autoFollow = false; keyboard?.hide(); viewModel.closeSearch() }) {
                                Icon(Icons.Default.Close, language.pick("關閉搜尋", "关闭搜索"))
                            }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (searchState.query.isNotBlank() && searchState.hits.isEmpty()) language.pick("找不到符合的訊息", "找不到符合的消息")
                                else language.pick("第 ${if (searchState.hits.isEmpty()) 0 else searchState.currentIndex + 1} / ${searchState.hits.size} 則", "第 ${if (searchState.hits.isEmpty()) 0 else searchState.currentIndex + 1} / ${searchState.hits.size} 则"),
                                Modifier.weight(1f).padding(start = 6.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                            IconButton(onClick = viewModel::previousSearchResult, enabled = searchState.hits.isNotEmpty()) {
                                Icon(Icons.Default.KeyboardArrowUp, language.pick("上一則", "上一则"))
                            }
                            IconButton(onClick = viewModel::nextSearchResult, enabled = searchState.hits.isNotEmpty()) {
                                Icon(Icons.Default.KeyboardArrowDown, language.pick("下一則", "下一则"))
                            }
                            Box {
                                TextButton(
                                    onClick = { searchResultsMenu = searchState.hits.isNotEmpty() },
                                    enabled = searchState.hits.isNotEmpty(),
                                ) {
                                    Text(language.pick("結果", "结果"))
                                }
                                DropdownMenu(searchActive && searchResultsMenu, { searchResultsMenu = false }, border = iceMenuBorder()) {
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
                            }
                        }
                    }
                }
                }
                }
            },
            bottomBar = {
                CompositionLocalProvider(LocalGlassSource provides glass) {
                    MessageComposer(viewModel, settings.model, language, onSend = { branchPaused = false; autoFollow = true }) { kind ->
                        when (kind) {
                            MessageKind.NARRATION -> narrationDraft = ""
                            MessageKind.PRIVATE_NOTE -> noteDraft = ""
                            else -> authoredDraft = AuthoredDraft(messageId = null, name = "", content = "")
                        }
                    }
                }
            },
        ) { padding ->
            val topInset = padding.calculateTopPadding()
            val bottomInset = padding.calculateBottomPadding()
            val outerBringIntoView = LocalBringIntoViewSpec.current
            val listBringIntoView = remember(density, topInset, bottomInset) {
                with(density) { InsetBringIntoViewSpec(topInset.toPx(), bottomInset.toPx()) }
            }
            // 這一層是玻璃取樣的來源：背景與訊息鋪滿全螢幕，捲到浮動頂欄與輸入區底下。
            Box(Modifier.fillMaxSize().glassSource(glass)) {
                IceBackdrop(conversation?.characterId ?: selectedId.orEmpty())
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
                if (waitingForBranch) CircularProgressIndicator(Modifier.align(Alignment.Center))
                else if (messages.isEmpty()) EmptyState(
                    language.pick("開始聊天", "开始聊天"),
                    language.pick("輸入訊息，或從角色頁建立帶有開場白的對話。", "输入消息，或从角色页建立带有开场白的对话。"),
                    Modifier.padding(padding),
                    icon = Icons.Default.AcUnit,
                )
                else CompositionLocalProvider(LocalBringIntoViewSpec provides listBringIntoView) { LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().testTag("chat-message-list"),
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        top = topInset + if (activeBranch?.legacyIncomplete == true) 64.dp else 14.dp,
                        end = 14.dp,
                        bottom = bottomInset + 14.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    items(messages, key = { it.id }) { message ->
                        // 避開浮動欄的規則只給外層清單，訊息裡的橫向表格維持預設。
                        CompositionLocalProvider(LocalBringIntoViewSpec provides outerBringIntoView) { MessageBubble(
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
                        ) }
                    }
                    item(key = "chat-bottom-anchor") {
                        Spacer(Modifier.height(1.dp))
                    }
                } }
            }
            // 訊息捲到狀態列與懸浮頂欄後面時淡掉，時間與電量才看得清楚。
            val veil = MaterialTheme.colorScheme.background
            Column(Modifier.fillMaxWidth()) {
                Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(veil.copy(alpha = 0.94f)))
                Box(Modifier.fillMaxWidth().height(40.dp).background(Brush.verticalGradient(listOf(veil.copy(alpha = 0.94f), veil.copy(alpha = 0f)))))
            }
            Box(Modifier.fillMaxSize().padding(padding)) {
                if (activeBranch?.legacyIncomplete == true) {
                    Text(
                        language.pick(
                            "舊版未保存後續紀錄：這是升級前建立的版本，只到這一則為止。",
                            "旧版未保存后续记录：这是升级前建立的版本，只到这一则为止。",
                        ),
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                            .icePanel(RoundedCornerShape(18.dp), MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AnimatedVisibility(
                    visible = showScrollToBottom,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 12.dp),
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
                ) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .icePanel(CircleShape, MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                            .clippedClickable(CircleShape) {
                                if (messages.isNotEmpty()) {
                                    actionMessageId = null
                                    branchPaused = false
                                    autoFollow = true
                                    chatScope.launch { listState.animateScrollToItem(bottomAnchorIndex) }
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.KeyboardArrowDown, language.pick("回到底部", "回到底部"), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
    if (renameDialogVisible) {
        AppDialog(
            onDismissRequest = { renameDialogVisible = false },
            title = {
                Text(language.pick("重新命名對話", "重新命名对话"))
            },
            text = {
                OutlinedTextField(
                    renameText,
                    { renameText = it },
                    Modifier.fillMaxWidth(),
                    placeholder = { Text(language.pick("對話名稱", "对话名称")) },
                    singleLine = true,
                    shape = appFieldShape(), colors = appFieldColors(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.renameConversation(renameText)
                        renameDialogVisible = false
                    },
                    enabled = renameText.isNotBlank(),
                    shape = appButtonShape(),
                ) { Text(language.pick("儲存", "保存")) }
            },
            dismissButton = {
                TextButton(onClick = { renameDialogVisible = false }) { Text(language.pick("取消", "取消"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            },
        )
    }
    pendingMutation?.let { pending ->
        AppDialog(
            onDismissRequest = viewModel::dismissPendingMutation,
            title = {
                DialogTitle(Icons.Default.DeleteOutline, language.pick("刪除這則訊息？", "删除这条消息？"), MaterialTheme.colorScheme.error)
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
                    shape = appButtonShape(),
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.onError),
                ) { Text(language.pick("刪除", "删除")) }
            },
            dismissButton = { TextButton(onClick = viewModel::dismissPendingMutation) { Text(language.pick("取消", "取消")) } },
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

/**
 * 清單鋪滿全螢幕，但上下各有一段被浮動玻璃蓋住；展開訊息操作時要捲到真正看得見的範圍。
 * 判斷方式與 Compose 預設相同，只是把可視範圍扣掉上下留白。
 */
@OptIn(ExperimentalFoundationApi::class)
private class InsetBringIntoViewSpec(private val top: Float, private val bottom: Float) : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
        val leading = offset - top
        val trailing = offset + size - (containerSize - bottom)
        return when {
            leading >= 0f && trailing <= 0f -> 0f
            leading < 0f && trailing > 0f -> 0f
            abs(leading) < abs(trailing) -> leading
            else -> trailing
        }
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
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        Text(
                            language.pick("從角色庫選擇（會保存當下的名字）", "从角色库选择（会保存当下的名字）"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            characters.forEach { character ->
                                val on = name == character.name
                                Row(
                                    Modifier
                                        .icePanel(CircleShape, if (on) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else icePanelColor())
                                        .clippedClickable(CircleShape) { name = character.name }
                                        .heightIn(min = 48.dp)
                                        .padding(start = 8.dp, end = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    AvatarCircle(character.name, character.id, size = 32.dp)
                                    Text(character.name, Modifier.padding(start = 8.dp), style = MaterialTheme.typography.labelLarge,
                                        color = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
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
                    placeholder = { Text(hint, style = MaterialTheme.typography.bodyMedium) },
                    shape = appFieldShape(), colors = appFieldColors(),
                )
                Text(
                    if (needsName) {
                        language.pick("角色庫改名或刪除都不會改寫既有署名。", "角色库改名或删除都不会改写既有署名。")
                    } else {
                        language.pick("只加入紀錄，不會要求 AI 回答。", "只加入记录，不会要求 AI 回答。")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name.trim(), content.trim()) }, enabled = canConfirm, shape = appButtonShape()) {
                Text(confirmLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(language.pick("取消", "取消"), color = MaterialTheme.colorScheme.onSurfaceVariant) } },
    )
}


/** 浮動輸入區：上排寫字，下排是創作入口、模型與送出，全部在拇指範圍內。 */
@Composable
private fun MessageComposer(viewModel: ChatViewModel, model: String, language: AppLanguage, onSend: () -> Unit, onCompose: (MessageKind) -> Unit) {
    val input by viewModel.input.collectAsStateWithLifecycle()
    val streaming by viewModel.isStreaming.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var creativeMenu by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    GlassPane(
        Modifier.windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)).padding(start = 12.dp, end = 12.dp, bottom = 10.dp).fillMaxWidth(),
        radius = 32.dp,
    ) {
        Column(Modifier.padding(6.dp)) {
            OutlinedTextField(
                input,
                viewModel::setInput,
                Modifier.fillMaxWidth(),
                placeholder = { Text(language.pick("輸入訊息", "输入消息")) },
                maxLines = 5,
                textStyle = MaterialTheme.typography.bodyLarge,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedPlaceholderColor = colors.onSurfaceVariant,
                    unfocusedPlaceholderColor = colors.onSurfaceVariant,
                ),
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                // 創作入口收在具名選單裡，不把全部功能攤開在輸入列上。
                Box {
                    IconButton(onClick = { creativeMenu = true }, enabled = !streaming, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.AutoAwesome, language.pick("創作", "创作"), Modifier.size(23.dp))
                    }
                    DropdownMenu(creativeMenu, { creativeMenu = false }, border = iceMenuBorder()) {
                        DropdownMenuItem(
                            text = { Text(language.pick("旁白", "旁白")) },
                            leadingIcon = { Icon(Icons.Default.Landscape, null) },
                            onClick = { creativeMenu = false; onCompose(MessageKind.NARRATION) },
                        )
                        DropdownMenuItem(
                            text = { Text(language.pick("指定角色台詞", "指定角色台词")) },
                            leadingIcon = { Icon(Icons.Default.RecordVoiceOver, null) },
                            onClick = { creativeMenu = false; onCompose(MessageKind.AUTHORED_CHARACTER) },
                        )
                        DropdownMenuItem(
                            text = { Text(language.pick("私人註記", "私人注记")) },
                            leadingIcon = { Icon(Icons.Default.EditNote, null) },
                            onClick = { creativeMenu = false; onCompose(MessageKind.PRIVATE_NOTE) },
                        )
                        DropdownMenuItem(
                            text = { Text(language.pick("幫我擬回覆", "帮我拟回复")) },
                            leadingIcon = { Icon(Icons.Default.Draw, null) },
                            onClick = { creativeMenu = false; viewModel.openDraftReply() },
                        )
                    }
                }
                Box(Modifier.weight(1f)) {
                    Row(
                        Modifier.clip(CircleShape).clickable(onClick = viewModel::openModels).heightIn(min = 48.dp).padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Bolt, null, Modifier.size(17.dp), tint = colors.primary)
                        Text(
                            model,
                            Modifier.padding(start = 6.dp).weight(1f, fill = false),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Icon(Icons.Default.UnfoldMore, null, Modifier.padding(start = 4.dp).size(16.dp), tint = colors.primary)
                    }
                }
                val sendFill by animateColorAsState(if (streaming) colors.error else colors.primary, tween(220), label = "send")
                Box(
                    Modifier
                        .padding(start = 6.dp)
                        .size(width = 60.dp, height = 50.dp)
                        .clip(CircleShape)
                        .background(sendFill)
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
                    SwapMark(streaming) { busy ->
                        Icon(
                            if (busy) Icons.Default.Stop else Icons.AutoMirrored.Filled.Send,
                            if (busy) language.pick("停止", "停止") else language.pick("送出", "发送"),
                            tint = if (busy) colors.onError else colors.onPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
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
    // 只有一般聊天訊息套用使用者／AI 的對話樣式；手寫內容與私人註記另有卡片。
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
    Column(
        Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(bringIntoViewRequester),
        horizontalAlignment = if (user) Alignment.End else Alignment.Start,
    ) {
        val colors = MaterialTheme.colorScheme
        val narration = kind == MessageKind.NARRATION
        // 名牌壓在面板上緣，只有 AI 與手寫角色台詞有。
        val plated = !user && !narration && !privateNote
        val panelShape = if (user) RoundedCornerShape(24.dp, 24.dp, 8.dp, 24.dp) else RoundedCornerShape(24.dp, 24.dp, 24.dp, 8.dp)
        val ink = when {
            user -> colors.onPrimaryContainer
            narration -> colors.onBackground
            else -> colors.onSurface
        }
        val faintInk = if (user || narration) ink else colors.onSurfaceVariant
        val bubbleContent: @Composable () -> Unit = {
            Column(
                Modifier.padding(start = 18.dp, end = 18.dp, top = if (plated) 26.dp else 14.dp, bottom = 16.dp),
                horizontalAlignment = if (narration) Alignment.CenterHorizontally else Alignment.Start,
            ) {
                // 作者手寫的內容與私人註記都標明身份，不與使用者台詞、AI 回覆混淆。
                if (narration || privateNote) {
                    Text(
                        if (narration) language.pick("旁白", "旁白") else language.pick("私人註記・不提供給 AI", "私人注记・不提供给 AI"),
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = if (narration) 4.sp else 0.3.sp,
                        color = faintInk,
                    )
                    Spacer(Modifier.height(6.dp))
                }
                // 使用者明確刪除後留下的結構標記：沒有正文，只是讓其他路線還找得到分岔入口。
                if (message.deleted) {
                    Text(
                        language.pick("訊息已刪除", "消息已删除"),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (user) ink else colors.error,
                    )
                }
                if (message.excluded) {
                    Text(
                        language.pick("已排除", "已排除"),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (user) ink else colors.error,
                    )
                    Spacer(Modifier.height(6.dp))
                }
                if (reasoning.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.primary.copy(alpha = 0.10f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { reasoningExpanded = !reasoningExpanded }
                                    .heightIn(min = 48.dp)
                                    .padding(start = 14.dp, end = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.Psychology, null, modifier = Modifier.size(18.dp), tint = colors.primary)
                                Spacer(Modifier.width(8.dp))
                                Text("思考過程", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                                Spacer(Modifier.weight(1f))
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = language.pick("複製思考內容", "复制思考内容"),
                                    modifier = Modifier.clickable { clipboard.setText(AnnotatedString(reasoning)) }.size(48.dp).padding(15.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Icon(
                                    if (reasoningExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Unfold(reasoningExpanded) {
                                SelectionContainer {
                                    Text(
                                        reasoning,
                                        Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = canShowActions, onClick = onToggleActions)
                                            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
                if (message.content.isNotBlank()) {
                    val prose = MaterialTheme.typography.bodyLarge
                    ProvideTextStyle(if (narration) prose.copy(fontWeight = FontWeight.Light, textAlign = TextAlign.Center, letterSpacing = 1.sp) else prose) {
                        SelectionContainer { MarkdownText(message.content) }
                    }
                } else if (!user && isGenerating) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                }
                if (worldHits.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        language.pick("世界設定命中 ${worldHits.size} 條", "世界设定命中 ${worldHits.size} 条"),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (user) ink else colors.primary,
                        modifier = Modifier.clickable { worldInfoExpanded = !worldInfoExpanded }.heightIn(min = 48.dp).wrapContentHeight(),
                    )
                    Unfold(worldInfoExpanded) { Text(worldHits.joinToString("\n") { "• $it" }, style = MaterialTheme.typography.bodySmall, color = faintInk) }
                }
            }
        }
        if (narration || privateNote) {
            // 旁白沒有框，像直接寫在冰上的字幕；私人註記是虛線框。
            val noteShape = RoundedCornerShape(20.dp)
            Surface(
                Modifier
                    .fillMaxWidth()
                    .then(if (highlighted) Modifier.border(2.dp, colors.primary, noteShape) else Modifier)
                    .clickable(enabled = canShowActions, onClick = onToggleActions)
                    .then(if (privateNote && !highlighted) Modifier.dashedIce(20.dp) else Modifier),
                shape = noteShape,
                color = if (privateNote) messagePanelColor(0.35f) else Color.Transparent,
                contentColor = ink,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
            ) { bubbleContent() }
        } else {
            Box(if (user) Modifier.padding(start = 44.dp) else Modifier.fillMaxWidth()) {
                Surface(
                    (if (user) Modifier else Modifier.padding(top = 15.dp).fillMaxWidth())
                        // 不要在點擊區外重複套用非等半徑圓角裁切：Compose 會把這種形狀轉成路徑，
                        // 泡泡高於約 8K 像素時，路徑命中測試會錯誤拒絕正文內的觸點，導致點擊失效。
                        // 圓角與尾角由底下 Surface(shape = panelShape) 自己裁切，外觀不變。
                        .clickable(enabled = canShowActions, onClick = onToggleActions),
                    shape = panelShape,
                    color = if (user) userPanelColor(bubbleOpacity) else messagePanelColor(bubbleOpacity),
                    contentColor = ink,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    border = if (highlighted) BorderStroke(2.dp, colors.primary) else BorderStroke(1.dp, icePanelBorder()),
                ) { bubbleContent() }
                if (plated) NamePlate(
                    if (chatMessage) characterName ?: "AI"
                    else language.pick("${message.authorName.orEmpty()}・手寫", "${message.authorName.orEmpty()}・手写"),
                    if (chatMessage) characterSeed else message.authorName.orEmpty(),
                    Modifier.padding(start = 14.dp, end = 14.dp),
                )
            }
        }
        ActionsReveal(canShowActions && actionsVisible) {
            Column(
                modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp),
                horizontalAlignment = if (user) Alignment.End else Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(Modifier.icePanel(CircleShape, messagePanelColor(0.6f)).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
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
                        DropdownMenu(
                            border = iceMenuBorder(),
                            expanded = moreExpanded && actionsVisible && historyActionsEnabled,
                            onDismissRequest = { moreExpanded = false },
                        ) {
                            if (message.isAiReply && canContinue) {
                                DropdownMenuItem(
                                    text = { Text(language.pick("續寫", "续写")) },
                                    onClick = { moreExpanded = false; onContinue(message.id) },
                                    enabled = !message.excluded,
                                    leadingIcon = { Icon(Icons.Default.Add, null) },
                                )
                            }
                            // 私人註記永遠不提供給 AI，因此沒有這個開關。
                            if (!privateNote) {
                                DropdownMenuItem(
                                    text = { Text(if (message.excluded) language.pick("恢復提供給 AI", "恢复提供给 AI") else language.pick("不提供給 AI", "不提供给 AI")) },
                                    onClick = { moreExpanded = false; onToggleExcluded(message.id) },
                                    leadingIcon = { Icon(if (message.excluded) Icons.Default.Visibility else Icons.Default.VisibilityOff, null) },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(language.pick("刪除訊息", "删除消息"), color = MaterialTheme.colorScheme.error) },
                                onClick = { moreExpanded = false; onDelete(message.id) },
                                leadingIcon = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) },
                            )
                        }
                    }
                }
                if (versions.size > 1) {
                    Row(Modifier.icePanel(CircleShape, messagePanelColor(0.6f)), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            enabled = historyActionsEnabled && currentVersionIndex > 0,
                            onClick = { versions.getOrNull(currentVersionIndex - 1)?.let { onSelectVersion(message.id, it.id) } },
                        ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, language.pick("上一版本", "上一版本")) }
                        Text("${currentVersionIndex + 1} / ${versions.size}", style = MaterialTheme.typography.labelMedium, color = colors.onSurface)
                        IconButton(
                            enabled = historyActionsEnabled && currentVersionIndex < versions.lastIndex,
                            onClick = { versions.getOrNull(currentVersionIndex + 1)?.let { onSelectVersion(message.id, it.id) } },
                        ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, language.pick("下一版本", "下一版本")) }
                    }
                }
                if (message.isAiReply) {
                    versionBadgeLabel(currentVersion, language)?.let {
                        Text(it, Modifier.padding(horizontal = 8.dp), style = MaterialTheme.typography.labelSmall, color = colors.primary)
                    }
                    val metrics = remember(message.content, generationContext, language) {
                        messageMetricsLabels(message.content, generationContext, false, language)
                    }
                    Text(
                        metrics.singleLine,
                        Modifier.padding(start = 8.dp, end = 58.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
    if (editing) {
        AppDialog(
            onDismissRequest = { editing = false },
            title = {
                Text(language.pick("編輯訊息", "编辑消息"))
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editText,
                        onValueChange = { editText = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 5,
                        maxLines = 12,
                        shape = appFieldShape(), colors = appFieldColors(),
                    )
                    Text(
                        if (user) language.pick("儲存後可按「重新發送」，不會自動要求 AI 回答。", "保存后可按「重新发送」，不会自动要求 AI 回答。")
                        else language.pick("儲存為新版本，不會自動要求 AI 回答。", "保存为新版本，不会自动要求 AI 回答。"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEdit(message.id, editText)
                        editing = false
                    },
                    shape = appButtonShape(),
                ) { Text(language.pick("儲存", "保存")) }
            },
            dismissButton = { TextButton(onClick = { editing = false }) { Text(language.pick("取消", "取消"), color = MaterialTheme.colorScheme.onSurfaceVariant) } },
        )
    }
}

/** 名牌：小冰片頭像加名字，壓在訊息面板的上緣。 */
@Composable
private fun NamePlate(name: String, seed: String, modifier: Modifier) {
    Row(
        modifier
            .background(MaterialTheme.colorScheme.surface, CircleShape)
            .border(1.dp, icePanelBorder(), CircleShape)
            .padding(start = 4.dp, end = 14.dp, top = 3.dp, bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AvatarCircle(name, seed, size = 26.dp)
        Text(
            name,
            Modifier.padding(start = 8.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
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
