package com.aichat.app

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.aichat.app.data.*
import com.aichat.app.domain.ChatGenerationKind
import com.aichat.app.domain.ChatGenerationRequest
import com.aichat.app.domain.EffectiveHistoryResolver
import com.aichat.app.network.ApiException
import com.aichat.app.network.validateReasoningMode
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.io.IOException
import kotlin.math.max

data class ChatSearchHit(val messageId: String, val snippet: String)

data class ChatSearchState(
    val query: String = "",
    val hits: List<ChatSearchHit> = emptyList(),
    val currentIndex: Int = -1,
    val revision: Long = 0,
    val conversationId: String? = null,
    val branchId: String? = null,
    val locating: Long = 0,
) {
    val currentHit: ChatSearchHit? get() = hits.getOrNull(currentIndex)
}

/**
 * AI 代擬的畫面狀態。`null` 表示預覽視窗沒開。
 *
 * 草稿只存在這裡，不會變成聊天訊息，也不影響分支、摘要或世界設定。
 */
data class DraftReplyState(
    val conversationId: String = "",
    val instruction: String = "",
    val existingInput: String = "",
    val content: String = "",
    val generating: Boolean = false,
    /** 停止時已有部分正文，標示尚未完成。 */
    val incomplete: Boolean = false,
    /** 產生當下的歷史修訂號；路線或歷史改變後就不能直接套用。 */
    val revision: Long = 0,
    val branchId: String? = null,
    val replacementInput: String? = null,
    val error: String? = null,
)

enum class MessageMutationKind { SELECT_VERSION, EDIT, ALTERNATIVE, ANSWER_FROM, DELETE }

data class PendingMessageMutation(
    val kind: MessageMutationKind,
    val messageId: String,
    val versionId: String? = null,
    val content: String? = null,
    val expectedRevision: Long? = null,
    /** 手寫角色台詞的署名；改署名也會建立新版本。 */
    val authorName: String? = null,
    val authorCharacterId: String? = null,
)

private sealed interface PendingGenerationStart {
    data object Send : PendingGenerationStart
    data class Existing(val request: ChatGenerationRequest) : PendingGenerationStart
    data object Draft : PendingGenerationStart
}

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class ChatViewModel(private val appContainer: AppContainer, private val savedState: SavedStateHandle = SavedStateHandle()) : ViewModel() {
    private val conversationRepository = appContainer.conversationRepository
    private val profileRepository = appContainer.profileRepository
    private val worldInfoRepository = appContainer.worldInfoRepository
    private val settingsRepository = appContainer.settingsRepository
    private val endpointKey = appContainer::endpointKey
    private val summarizeConversation by lazy { appContainer.summarizeConversationUseCase }
    private val streamConversationUseCase by lazy { appContainer.streamConversationUseCase }

    val settings = settingsRepository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())
    val conversations = conversationRepository.observeConversations().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val personas = profileRepository.observeProfiles(ProfileType.PERSONA).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val characters = profileRepository.observeProfiles(ProfileType.CHARACTER).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val worldSets = worldInfoRepository.observeWorldSets().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val worldEntryCounts = worldInfoRepository.observeWorldEntryCounts().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _selectedConversationId = MutableStateFlow<String?>(savedState["chatId"])
    val selectedConversationId = _selectedConversationId.asStateFlow()
    /** 目前路線的一致快照：訊息、版本與生成資料來自同一個交易。 */
    val routeSnapshot = _selectedConversationId.flatMapLatest { id ->
        if (id == null) flowOf(RouteSnapshot()) else conversationRepository.observeRouteSnapshot(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RouteSnapshot())
    val messages = routeSnapshot.map { it.messages }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val messageVersions = routeSnapshot.map { it.versions }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val generationContexts = routeSnapshot.map { it.contexts }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val activeWorldSetIds = _selectedConversationId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else worldInfoRepository.observeConversationWorldSetIds(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** 目前顯示的路線，供介面提示「舊版未保存後續紀錄」。 */
    val activeBranch = _selectedConversationId.flatMapLatest { id ->
        if (id == null) flowOf(null) else conversationRepository.observeActiveBranch(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _isSavingChatInfo = MutableStateFlow(false)
    val isSavingChatInfo = _isSavingChatInfo.asStateFlow()
    private val _settingsSnapshot = MutableStateFlow<ChatSettingsSnapshot?>(null)
    val settingsSnapshot = _settingsSnapshot.asStateFlow()
    private val _settingsLoadError = MutableStateFlow<String?>(null)
    val settingsLoadError = _settingsLoadError.asStateFlow()
    private val _settingsLoadToken = MutableStateFlow("")
    val settingsLoadToken = _settingsLoadToken.asStateFlow()
    private var settingsLoadJob: Job? = null
    private val appearanceMutex = Mutex()
    private val _isSavingAppearance = MutableStateFlow(false)
    val isSavingAppearance = _isSavingAppearance.asStateFlow()

    private val _scrollToMessageId = MutableStateFlow<String?>(null)
    val scrollToMessageId = _scrollToMessageId.asStateFlow()
    fun consumeScrollToMessage() { _scrollToMessageId.value = null }
    private val _branchLocation = MutableStateFlow<BranchLocation?>(null)
    val branchLocation = _branchLocation.asStateFlow()
    private val _isSwitchingBranch = MutableStateFlow(false)
    val isSwitchingBranch = _isSwitchingBranch.asStateFlow()
    fun consumeBranchLocation(requestId: String) {
        if (_branchLocation.value?.requestId == requestId) _branchLocation.value = null
    }

    fun switchToBranch(snapshot: BranchTreeSnapshot, target: String, messageId: String?, onResult: (BranchSwitchResult) -> Unit) {
        if (historyMutationBlocked() || _selectedConversationId.value != snapshot.conversationId) return
        _isSwitchingBranch.value = true
        viewModelScope.launch {
            try {
                val result = conversationRepository.switchToBranch(snapshot.conversationId, target, snapshot.activeBranchId, snapshot.revision)
                if (result == BranchSwitchResult.SUCCESS && _selectedConversationId.value == snapshot.conversationId) {
                    clearError()
                    dismissUnsafeHttp()
                    refreshConversation(snapshot.conversationId)
                    closeSearch()
                    _scrollToMessageId.value = null
                    val location = withContext(Dispatchers.Default) { com.aichat.app.domain.branchLocationMessage(snapshot, target, messageId) }
                    _branchLocation.value = BranchLocation(snapshot.conversationId, target, location, java.util.UUID.randomUUID().toString())
                }
                onResult(result)
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) { onResult(BranchSwitchResult.INCOMPLETE)
            } finally { _isSwitchingBranch.value = false }
        }
    }

    private val _input = MutableStateFlow("")
    private var editId = java.util.UUID.randomUUID().toString()
    private var selection = 0L
    private var httpScope: InputScope? = null
    private var draftScope: InputScope? = null
    private data class InputScope(val room: String?, val branch: String?, val edit: String, val endpoint: String)
    private fun inputScope() = InputScope(_selectedConversationId.value, _selectedConversation.value?.activeBranchId,
        editId, settings.value.endpointRevision)
    val input = _input.asStateFlow()
    private val _isStreaming = MutableStateFlow(false)
    val isStreaming = _isStreaming.asStateFlow()
    private val _activeAssistantMessageId = MutableStateFlow<String?>(null)
    val activeAssistantMessageId = _activeAssistantMessageId.asStateFlow()
    private val _error = MutableStateFlow<UiError?>(null)
    val error = _error.asStateFlow()
    private val _showUnsafeHttpWarning = MutableStateFlow(false)
    val showUnsafeHttpWarning = _showUnsafeHttpWarning.asStateFlow()
    private val _isSummarizingConversation = MutableStateFlow(false)
    val isSummarizingConversation = _isSummarizingConversation.asStateFlow()
    private val _selectedConversation = MutableStateFlow<ConversationEntity?>(null)
    val selectedConversation = _selectedConversation.asStateFlow()
    private val _navigationEvents = MutableSharedFlow<Screen>()
    val navigationEvents = _navigationEvents.asSharedFlow()
    private val _pendingMutation = MutableStateFlow<PendingMessageMutation?>(null)
    val pendingMutation = _pendingMutation.asStateFlow()
    private val _draftReply = MutableStateFlow<DraftReplyState?>(null)
    val draftReply = _draftReply.asStateFlow()
    private var draftJob: Job? = null
    private var draftRunId = 0L
    private val _searchQuery = MutableStateFlow(savedState["searchQuery"] ?: "")
    private val _searchExpanded = MutableStateFlow(savedState["searchExpanded"] ?: false)
    val searchExpanded = _searchExpanded.asStateFlow()
    private val _searchState = MutableStateFlow(ChatSearchState(query = _searchQuery.value, locating = savedState["searchLocate"] ?: 0L))
    val searchState = _searchState.asStateFlow()
    private var pendingSearchLocate = false
    private var searchRequestToken = 0L

    private var pendingGenerationStart: PendingGenerationStart? = null
    private var streamJob: Job? = null
    private data class TrimRetry(
        val id: String, val request: ChatGenerationRequest, val endpoint: AppSettings,
        val branch: com.aichat.app.data.ConversationBranchEntity,
        val summary: ConversationEntity?, val start: Long?,
    )
    private var trimRetry: TrimRetry? = null

    init {
        viewModelScope.launch { conversationRepository.recoverInterruptedDrafts() }
        savedState.remove<String>("chatInput")
        _selectedConversationId.value?.let(::restoreInput)
        viewModelScope.launch { searchState.collect { savedState["searchLocate"] = it.locating } }
        _selectedConversationId.value?.let { id -> viewModelScope.launch { refreshConversation(id) } }
        viewModelScope.launch {
            combine(_selectedConversationId, _searchQuery.debounce(250), routeSnapshot) { id, query, route -> Triple(id, query, route) }
                .collectLatest { (id, query, route) ->
                    val requestToken = searchRequestToken
                    if (id != route.conversationId) return@collectLatest
                    // Clear stale route hits immediately, then debounce the cancellable background search.
                    val before = _searchState.value
                    val sameRoute = before.conversationId == id && before.branchId == route.branchId
                    if (!sameRoute) _searchState.value = ChatSearchState(query = query, conversationId = id,
                        branchId = route.branchId, revision = before.revision + 1, locating = before.locating)
                    val (_, hits) = withContext(Dispatchers.Default) {
                        val context = currentCoroutineContext()
                        findChatMessages(query, route.messages) { context.ensureActive() }
                    }
                    if (requestToken != searchRequestToken || id != _selectedConversationId.value ||
                        query != _searchQuery.value || route != routeSnapshot.value) return@collectLatest
                    val old = _searchState.value
                    val nextIndex = hits.indexOfFirst { it.messageId == old.currentHit?.messageId }.takeIf { it >= 0 }
                        ?: if (hits.isEmpty()) -1 else 0
                    _searchState.value = ChatSearchState(query, hits, nextIndex, old.revision + 1, id, route.branchId,
                        if (pendingSearchLocate) old.locating + 1 else old.locating)
                    pendingSearchLocate = false
                }
        }
    }

    private fun text(traditional: String, simplified: String): String = settings.value.language.pick(traditional, simplified)
    private fun navigate(screen: Screen) { viewModelScope.launch { _navigationEvents.emit(screen) } }
    private suspend fun refreshConversation(id: String? = _selectedConversationId.value) {
        val fresh = id?.let { conversationRepository.getActiveConversation(it) }
        if (_selectedConversationId.value == id) _selectedConversation.value = fresh
    }

    private fun restoreInput(id: String) {
        _input.value = ""
        val token = ++selection
        val untouched = java.util.UUID.randomUUID().toString()
        editId = untouched
        viewModelScope.launch {
            try {
                val saved = conversationRepository.readInput(id) ?: return@launch
                if (_selectedConversationId.value == id && token == selection && editId == untouched) {
                    editId = saved.editId
                    _input.value = saved.content
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (token == selection) _error.value = UiError(text("草稿讀取失敗", "草稿读取失败"), "", "")
            }
        }
    }

    fun setInput(value: String) {
        val id = _selectedConversationId.value ?: return
        editId = java.util.UUID.randomUUID().toString()
        _input.value = value
        val draft = com.aichat.app.data.ConversationInputDraftEntity(id, value, editId)
        // Enter the repository queue before returning, including on the last edit before backgrounding.
        viewModelScope.launch(start = kotlinx.coroutines.CoroutineStart.UNDISPATCHED) {
            try {
                withContext(kotlinx.coroutines.NonCancellable) { conversationRepository.saveInput(draft) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (editId == draft.editId) _error.value = UiError(text("草稿尚未儲存", "草稿尚未保存"),
                    text("請檢查裝置儲存空間。", "请检查设备存储空间。"), "")
            }
        }
    }

    // ---- AI 幫我擬回覆 ----

    fun openDraftReply() {
        if (historyMutationBlocked()) return
        // 目前的輸入草稿會被帶進視窗顯示，讓使用者確認代擬是參考它寫的。
        val id = _selectedConversationId.value ?: return
        draftRunId++
        draftScope = inputScope()
        _draftReply.value = DraftReplyState(conversationId = id, existingInput = _input.value)
    }

    fun updateDraftInstruction(value: String) {
        if (_draftReply.value?.generating != true) _draftReply.value = _draftReply.value?.copy(instruction = value)
    }

    /** 取消或關閉：丟掉草稿，原輸入框完全不動。 */
    fun closeDraftReply() {
        draftRunId++
        draftJob?.cancel()
        _draftReply.value = null
        if (pendingGenerationStart == PendingGenerationStart.Draft) dismissUnsafeHttp()
    }

    /** 停止生成：保留已有部分正文並標示尚未完成。 */
    fun stopDraftReply() {
        if (draftJob?.isCompleted != false) return
        draftJob?.cancel()
        val state = _draftReply.value ?: return
        _draftReply.value = state.copy(generating = false, incomplete = state.content.isNotBlank())
    }

    /** 產生／再擬一版：每次只呼叫一次模型。 */
    fun generateDraftReply() {
        if (historyMutationBlocked()) return
        runWithUnsafeHttpConfirmation(PendingGenerationStart.Draft)
    }

    private fun startDraftReply() {
        val state = _draftReply.value ?: return
        if (historyMutationBlocked() || state.conversationId != _selectedConversationId.value) return
        if (draftScope != inputScope()) return
        val conversationId = state.conversationId
        val current = settings.value
        val runId = ++draftRunId
        _draftReply.value = state.copy(content = "", generating = true, incomplete = false, error = null, replacementInput = null)
        draftJob = viewModelScope.launch {
            try {
                val key = endpointKey(current, false)
                if (key.isBlank() || current.resolvedBaseUrl.isBlank()) {
                    _draftReply.value = _draftReply.value?.copy(
                        generating = false,
                        error = current.language.pick("請先設定 API Key 與網址。", "请先设置 API Key 与网址。"),
                    )
                    return@launch
                }
                val snapshot = conversationRepository.getGenerationSnapshot(conversationId)
                    ?: throw IOException(text("找不到這段對話。", "找不到这段对话。"))
                currentCoroutineContext().ensureActive()
                if (runId != draftRunId) return@launch
                val revision = snapshot.conversation.historyRevision
                _draftReply.value = _draftReply.value?.copy(revision = revision, branchId = snapshot.branch.id)
                val draftReply = appContainer.draftUserReplyUseCase
                draftReply(
                    conversationId = conversationId,
                    settings = current,
                    key = key,
                    instruction = state.instruction,
                    existingInput = state.existingInput,
                    expectedRevision = revision,
                    sourceBranchId = snapshot.branch.id,
                    onDelta = { token ->
                        currentCoroutineContext().ensureActive()
                        if (runId == draftRunId) _draftReply.value = _draftReply.value?.let { it.copy(content = it.content + token) }
                    },
                )
            } catch (error: CancellationException) {
                if (runId == draftRunId) _draftReply.value = _draftReply.value?.let { it.copy(incomplete = it.content.isNotBlank()) }
                throw error
            } catch (error: Throwable) {
                if (runId == draftRunId) {
                    if (!currentCoroutineContext().isActive || error is com.aichat.app.network.StreamInterrupted && _draftReply.value?.content?.isNotBlank() == true) {
                        _draftReply.value = _draftReply.value?.let { it.copy(incomplete = it.content.isNotBlank()) }
                    } else _draftReply.value = _draftReply.value?.copy(
                        error = mapError(error, text("代擬失敗", "代拟失败"), current.language).let { "${it.title}：${it.message}" },
                    )
                }
            } finally {
                if (runId == draftRunId) _draftReply.value = _draftReply.value?.copy(generating = false)
            }
        }
    }

    /**
     * 把草稿填入輸入框。產生之後路線或歷史有改變就不套用，提示重新產生。
     */
    fun dismissDraftReplacement() {
        _draftReply.value = _draftReply.value?.copy(replacementInput = null)
    }

    fun acceptDraftReply(replaceExisting: Boolean = false) {
        val state = _draftReply.value ?: return
        if (state.content.isBlank() || state.error != null || historyMutationBlocked()) return
        val conversationId = _selectedConversationId.value ?: return
        val runId = draftRunId
        viewModelScope.launch {
            val conversation = conversationRepository.getConversation(conversationId)
            if (_draftReply.value != state || runId != draftRunId) return@launch
            if (_selectedConversationId.value != state.conversationId || conversation == null ||
                conversation.id != state.conversationId || conversation.historyRevision != state.revision ||
                conversation.activeBranchId != state.branchId) {
                _draftReply.value = _draftReply.value?.copy(
                    error = text("草稿已過時，對話已經改變，請重新產生。", "草稿已过时，对话已经改变，请重新产生。"),
                )
                return@launch
            }
            if (_input.value.isNotEmpty() && (!replaceExisting || state.replacementInput != _input.value)) {
                _draftReply.value = state.copy(replacementInput = _input.value)
                return@launch
            }
            if (inputScope() != draftScope) return@launch
            setInput(state.content)
            draftRunId++
            _draftReply.value = null
        }
    }

    fun clearError() { trimRetry = null; _error.value = null }
    fun openConversations() { navigate(Screen.CONVERSATIONS) }
    fun openCurrentChat() { navigate(Screen.CHAT) }
    fun openModels() { navigate(Screen.MODELS) }

    fun selectConversation(id: String) {
        if (_isSavingChatInfo.value || _isSwitchingBranch.value) return
        if (_selectedConversationId.value != id && _draftReply.value != null) closeDraftReply()
        if (_selectedConversationId.value != id) { closeSearch(); clearError() }
        val changed = _selectedConversationId.value != id
        _selectedConversationId.value = id
        if (changed) { dismissUnsafeHttp(); restoreInput(id) }
        savedState["chatId"] = id
        viewModelScope.launch { refreshConversation(id) }
        navigate(Screen.CHAT)
    }

    fun deleteConversation(conversation: ConversationEntity) {
        if (_isSwitchingBranch.value) return
        viewModelScope.launch {
            conversationRepository.deleteConversation(conversation)
            if (_selectedConversationId.value == conversation.id) {
                _input.value = ""
                selection++
                clearError()
                dismissUnsafeHttp()
                _selectedConversationId.value = null
                savedState["chatId"] = null
                _selectedConversation.value = null
                closeSearch()
            }
        }
    }

    fun openChatSettings(screen: Screen) {
        if (_selectedConversationId.value == null) return
        navigate(screen)
    }

    fun loadChatSettings(id: String, token: String = "") {
        settingsLoadJob?.cancel()
        _settingsSnapshot.value = null
        _settingsLoadError.value = null
        _settingsLoadToken.value = ""
        settingsLoadJob = viewModelScope.launch {
            try {
                val snapshot = conversationRepository.getChatSettings(id)
                    ?: error(text("這段對話已不存在。", "这段对话已不存在。"))
                check(_selectedConversationId.value == id) { text("聊天室已變更，請返回。", "聊天室已变更，请返回。") }
                _settingsSnapshot.value = snapshot
                _settingsLoadToken.value = token
            } catch (error: CancellationException) { throw error
            } catch (error: Throwable) { _settingsLoadError.value = error.message }
        }
    }

    fun saveStorySettings(expected: ChatSettingsSnapshot, draft: StorySettings, onSaved: () -> Unit) =
        saveSettings(expected.conversationId, onSaved) { conversationRepository.saveStorySettings(expected, draft) }

    fun saveReplySettings(expected: ChatSettingsSnapshot, draft: ReplySettings, onSaved: () -> Unit) =
        saveSettings(expected.conversationId, onSaved) { conversationRepository.saveReplySettings(expected, draft) }

    private fun saveSettings(id: String, onSaved: () -> Unit, save: suspend () -> Boolean) {
        if (historyMutationBlocked()) return
        _isSavingChatInfo.value = true
        viewModelScope.launch {
            try {
                check(_selectedConversationId.value == id && save()) {
                    text("設定或分支已變更，未儲存。請保留草稿並重新開啟此頁。", "设置或分支已变更，未保存。请保留草稿并重新打开此页。")
                }
                refreshConversation(id)
                onSaved()
            } catch (error: CancellationException) { throw error
            } catch (error: Throwable) {
                _error.value = UiError(text("儲存失敗", "保存失败"), error.message.orEmpty(),
                    text("未儲存的草稿仍保留。", "未保存的草稿仍保留。"))
            } finally { _isSavingChatInfo.value = false }
        }
    }

    fun renameConversation(title: String) = updateConversation { conversation ->
        val clean = title.trim()
        if (clean.isBlank() || clean == conversation.title) conversation
        else conversation.copy(title = clean, updatedAt = System.currentTimeMillis())
    }

    fun updateConversationReasoningMode(mode: ReasoningMode) = updateConversation { it.copy(reasoningMode = mode) }

    private fun updateConversation(transform: (ConversationEntity) -> ConversationEntity) {
        val current = _selectedConversation.value ?: return
        viewModelScope.launch {
            val fresh = conversationRepository.getConversation(current.id) ?: return@launch
            val updated = transform(fresh)
            if (updated != fresh) conversationRepository.updateConversation(updated)
            _selectedConversation.value = updated
        }
    }


    fun setConversationBackground(uri: Uri, id: String? = _selectedConversationId.value) {
        val conversationId = id ?: return
        viewModelScope.launch {
            appearanceMutex.withLock {
                _isSavingAppearance.value = true
                var target: File? = null
                var bound = false
                try {
                    check(_selectedConversationId.value == conversationId)
                    val path = withContext(Dispatchers.IO) {
                        val directory = File(appContainer.appContext.filesDir, "chat-backgrounds").apply { mkdirs() }
                        val file = File(directory, "$conversationId-${java.util.UUID.randomUUID()}.img")
                        target = file
                        appContainer.appContext.contentResolver.openInputStream(uri)?.use { input ->
                            file.outputStream().use(input::copyTo)
                        } ?: throw IOException(text("無法讀取背景圖片。", "无法读取背景图片。"))
                        file.absolutePath
                    }
                    check(_selectedConversationId.value == conversationId)
                    val old = conversationRepository.replaceBackground(conversationId, path)
                    bound = true
                    withContext(Dispatchers.IO) { if (old.isNotBlank()) File(old).delete() }
                    if (_selectedConversationId.value == conversationId) refreshConversation(conversationId)
                } catch (error: CancellationException) { throw error
                } catch (error: Throwable) {
                    _error.value = mapError(error, text("背景圖設定失敗", "背景图设置失败"), settings.value.language)
                } finally {
                    if (!bound) withContext(NonCancellable + Dispatchers.IO) { target?.delete() }
                    _isSavingAppearance.value = false
                }
            }
        }
    }

    fun clearConversationBackground(id: String? = _selectedConversationId.value) {
        val conversationId = id ?: return
        viewModelScope.launch {
            appearanceMutex.withLock {
                _isSavingAppearance.value = true
                try {
                    check(_selectedConversationId.value == conversationId)
                    val old = conversationRepository.replaceBackground(conversationId, "")
                    withContext(Dispatchers.IO) { if (old.isNotBlank()) File(old).delete() }
                    if (_selectedConversationId.value == conversationId) refreshConversation(conversationId)
                } catch (error: CancellationException) { throw error
                } catch (error: Throwable) { _error.value = mapError(error, text("背景圖設定失敗", "背景图设置失败"), settings.value.language)
                } finally { _isSavingAppearance.value = false }
            }
        }
    }

    fun updateMessageBubbleOpacity(opacity: Float, id: String? = _selectedConversationId.value, onFinished: (Float?) -> Unit = {}) {
        val conversationId = id ?: return
        viewModelScope.launch {
            try {
                check(_selectedConversationId.value == conversationId)
                conversationRepository.setBubbleOpacity(conversationId, opacity)
                refreshConversation(conversationId)
                onFinished(opacity.coerceIn(0.35f, 1f))
            } catch (error: CancellationException) { throw error
            } catch (error: Throwable) {
                _error.value = mapError(error, text("外觀儲存失敗", "外观保存失败"), settings.value.language)
                onFinished(null)
            }
        }
    }

    fun send() {
        if (_input.value.isBlank() || historyMutationBlocked()) return
        runWithUnsafeHttpConfirmation(PendingGenerationStart.Send)
    }

    /**
     * 讀取目前路線上的操作目標。
     *
     * 目標一律取自目前路線，不讀 `messages` 的全域 legacy 欄位（那和目前路線選定的版本是兩層
     * 資料，切換路線時不會同步）。讀取期間對話被換掉或生成被鎖住就放棄。
     */
    private suspend fun routeTarget(conversationId: String, messageId: String): MessageEntity? {
        val message = conversationRepository.getRouteMessage(conversationId, messageId) ?: return null
        if (_selectedConversationId.value != conversationId || historyMutationBlocked()) return null
        return message
    }

    fun requestEditMessage(messageId: String, content: String) {
        val clean = content.trim()
        if (clean.isBlank() || historyMutationBlocked()) return
        val conversationId = _selectedConversationId.value ?: return
        viewModelScope.launch {
            // 用目前路線的正文比對，否則畫面與 legacy 不同時會把真正的編輯誤判成「沒有變更」。
            val message = routeTarget(conversationId, messageId) ?: return@launch
            if (message.deleted || message.content == clean) return@launch
            prepareMutation(PendingMessageMutation(MessageMutationKind.EDIT, messageId, content = clean), message)
        }
    }

    fun requestSelectVersion(messageId: String, versionId: String) {
        if (historyMutationBlocked()) return
        val conversationId = _selectedConversationId.value ?: return
        viewModelScope.launch {
            val message = routeTarget(conversationId, messageId) ?: return@launch
            if (message.currentVersionId == versionId) return@launch
            prepareMutation(PendingMessageMutation(MessageMutationKind.SELECT_VERSION, messageId, versionId = versionId), message)
        }
    }

    fun requestGenerateAlternative(messageId: String) {
        if (historyMutationBlocked()) return
        val conversationId = _selectedConversationId.value ?: return
        viewModelScope.launch {
            // 手寫角色台詞不是 AI 回覆，不能被「生成另一版」覆寫。
            val message = routeTarget(conversationId, messageId)
                ?.takeIf { it.canRegenerate && !it.excluded && it.content.isNotBlank() }
                ?: return@launch
            prepareMutation(PendingMessageMutation(MessageMutationKind.ALTERNATIVE, messageId), message)
        }
    }

    /** 旁白或手寫角色台詞的「讓 AI 接話」：以截至這則的有效歷史請聊天室原本的 AI 角色回答。 */
    fun requestAiReplyFrom(messageId: String) {
        if (historyMutationBlocked()) return
        val conversationId = _selectedConversationId.value ?: return
        viewModelScope.launch {
            val message = routeTarget(conversationId, messageId)
                ?.takeIf { it.acceptsAiReply && !it.excluded && it.content.isNotBlank() }
                ?: return@launch
            prepareMutation(PendingMessageMutation(MessageMutationKind.ANSWER_FROM, messageId), message)
        }
    }

    fun requestAnswerFrom(messageId: String) {
        if (historyMutationBlocked()) return
        val conversationId = _selectedConversationId.value ?: return
        viewModelScope.launch {
            // 排除狀態屬於路線，必須讀目前路線的值；私人註記不是可以回應的訊息。
            val message = routeTarget(conversationId, messageId)
                ?.takeIf { it.acceptsAiReply && !it.excluded }
                ?: return@launch
            prepareMutation(PendingMessageMutation(MessageMutationKind.ANSWER_FROM, messageId), message)
        }
    }

    /**
     * 加入作者手寫的訊息（旁白、指定角色台詞、私人註記）。
     * 只加入紀錄，不呼叫 API、不切換路線。
     */
    fun appendAuthoredMessage(
        kind: MessageKind,
        content: String,
        authorName: String? = null,
        authorCharacterId: String? = null,
    ) {
        val clean = content.trim()
        if (clean.isBlank() || historyMutationBlocked()) return
        val conversationId = _selectedConversationId.value ?: return
        viewModelScope.launch {
            val snapshot = conversationRepository.getGenerationSnapshot(conversationId) ?: return@launch
            if (_selectedConversationId.value != conversationId || historyMutationBlocked()) return@launch
            if (conversationRepository.appendAuthoredMessage(conversationId, kind, clean, authorName, authorCharacterId,
                sourceBranchId = snapshot.branch.id, expectedRevision = snapshot.conversation.historyRevision) == null) {
                reportChangedHistory()
                return@launch
            }
            refreshConversation(conversationId)
        }
    }

    /** 編輯手寫訊息；改署名或改正文都建立新版本，舊署名與舊後續完整保留。 */
    fun requestEditAuthoredMessage(messageId: String, content: String, authorName: String?) {
        val clean = content.trim()
        val name = authorName?.trim()
        if (clean.isBlank() || historyMutationBlocked()) return
        val conversationId = _selectedConversationId.value ?: return
        viewModelScope.launch {
            val message = routeTarget(conversationId, messageId) ?: return@launch
            if (message.deleted) return@launch
            if (message.kind == MessageKind.AUTHORED_CHARACTER && name.isNullOrBlank()) return@launch
            if (message.content == clean && message.authorName == name) return@launch
            prepareMutation(
                PendingMessageMutation(
                    MessageMutationKind.EDIT,
                    messageId,
                    content = clean,
                    authorName = name,
                ),
                message,
            )
        }
    }

    fun requestContinue(messageId: String) {
        if (historyMutationBlocked()) return
        viewModelScope.launch {
            val conversationId = _selectedConversationId.value ?: return@launch
            // 尾端的私人註記不算故事發言，跳過它才找得到真正可以續寫的 AI 回覆。
            val last = conversationRepository.getMessages(conversationId).lastOrNull { it.isModelVisible }
            val message = last?.takeIf { it.id == messageId && it.isAiReply } ?: return@launch
            if (message.excluded || message.deleted || message.content.isBlank()) return@launch
            beginExistingGeneration(ChatGenerationKind.CONTINUATION, message.id)
        }
    }

    fun requestDeleteMessage(messageId: String) {
        if (historyMutationBlocked()) return
        val conversationId = _selectedConversationId.value ?: return
        viewModelScope.launch {
            // 不在目前路線的訊息不得進入刪除確認；實際刪除仍依既有跨路線規格。
            val message = routeTarget(conversationId, messageId) ?: return@launch
            prepareMutation(PendingMessageMutation(MessageMutationKind.DELETE, messageId), message)
        }
    }

    fun toggleMessageExcluded(messageId: String) {
        if (historyMutationBlocked()) return
        viewModelScope.launch {
            val conversationId = _selectedConversationId.value ?: return@launch
            val message = conversationRepository.getRouteMessage(conversationId, messageId) ?: return@launch
            conversationRepository.setMessageExcluded(conversationId, messageId, !message.excluded)
            refreshConversation(conversationId)
        }
    }

    /**
     * 只有明確的刪除需要確認。編輯、切換版本、重發與生成另一版都改成建立新路線，
     * 不會刪掉任何既有版本或後續對話，因此不再顯示刪除警告。
     */
    private suspend fun prepareMutation(mutation: PendingMessageMutation, message: MessageEntity) {
        val revision = conversationRepository.getConversation(message.conversationId)?.historyRevision ?: return
        val prepared = mutation.copy(expectedRevision = revision)
        if (mutation.kind == MessageMutationKind.DELETE) _pendingMutation.value = prepared else executeMutation(prepared)
    }

    private fun historyMutationBlocked(): Boolean = _isStreaming.value || _isSummarizingConversation.value ||
        _isSavingChatInfo.value || _isSwitchingBranch.value || draftJob?.isCompleted == false

    fun confirmPendingMutation() {
        val pending = _pendingMutation.value ?: return
        _pendingMutation.value = null
        viewModelScope.launch { executeMutation(pending) }
    }

    fun dismissPendingMutation() { _pendingMutation.value = null }

    private suspend fun executeMutation(mutation: PendingMessageMutation) {
        val conversationId = _selectedConversationId.value ?: return
        val conversation = conversationRepository.getConversation(conversationId) ?: return
        if (mutation.expectedRevision != null && conversation.historyRevision != mutation.expectedRevision) {
            reportChangedHistory()
            return
        }
        when (mutation.kind) {
            MessageMutationKind.SELECT_VERSION -> {
                val versionId = mutation.versionId ?: return
                if (!conversationRepository.selectVersion(conversationId, mutation.messageId, versionId, conversation.historyRevision)) {
                    reportChangedHistory()
                    return
                }
                refreshConversation(conversationId)
                // 切換後定位在被切換的訊息，而不是跳到很遠的尾端。
                _scrollToMessageId.value = mutation.messageId
            }
            MessageMutationKind.EDIT -> {
                if (!conversationRepository.addEditedVersion(
                        conversationId,
                        mutation.messageId,
                        mutation.content.orEmpty(),
                        conversation.historyRevision,
                        authorName = mutation.authorName,
                        authorCharacterId = mutation.authorCharacterId,
                    )
                ) {
                    reportChangedHistory()
                    return
                }
                refreshConversation(conversationId)
                _scrollToMessageId.value = mutation.messageId
            }
            MessageMutationKind.ALTERNATIVE -> beginExistingGeneration(ChatGenerationKind.ALTERNATIVE, mutation.messageId)
            MessageMutationKind.ANSWER_FROM -> beginExistingGeneration(ChatGenerationKind.ANSWER_FROM_USER, mutation.messageId)
            MessageMutationKind.DELETE -> {
                conversationRepository.deleteMessage(conversationId, mutation.messageId)
                refreshConversation(conversationId)
            }
        }
    }

    private fun reportChangedHistory() {
        _error.value = UiError(
            text("對話已變更", "对话已变更"),
            text("操作期間訊息歷史發生變更，請重新操作。", "操作期间消息历史发生变化，请重新操作。"),
            text("原有訊息沒有被刪除。", "原有消息没有被删除。"),
        )
    }

    private suspend fun beginExistingGeneration(kind: ChatGenerationKind, messageId: String) {
        val conversationId = _selectedConversationId.value ?: return
        val message = conversationRepository.getRouteMessage(conversationId, messageId) ?: return
        val conversation = conversationRepository.getConversation(conversationId) ?: return
        val request = ChatGenerationRequest(
            kind = kind,
            conversationId = conversationId,
            targetMessageId = message.id,
            baseVersionId = message.currentVersionId,
            expectedRevision = conversation.historyRevision,
        )
        runWithUnsafeHttpConfirmation(PendingGenerationStart.Existing(request))
    }

    fun confirmUnsafeHttp() {
        _showUnsafeHttpWarning.value = false
        val pending = pendingGenerationStart
        pendingGenerationStart = null
        if (httpScope != inputScope()) return
        when (pending) {
            PendingGenerationStart.Send -> startNewMessage()
            is PendingGenerationStart.Existing -> startGeneration(pending.request)
            PendingGenerationStart.Draft -> startDraftReply()
            null -> Unit
        }
    }

    fun dismissUnsafeHttp() {
        pendingGenerationStart = null
        _showUnsafeHttpWarning.value = false
    }

    private fun runWithUnsafeHttpConfirmation(start: PendingGenerationStart) {
        if (settings.value.usesUnsafeHttp) {
            httpScope = inputScope()
            pendingGenerationStart = start
            _showUnsafeHttpWarning.value = true
        } else when (start) {
            PendingGenerationStart.Send -> startNewMessage()
            is PendingGenerationStart.Existing -> startGeneration(start.request)
            PendingGenerationStart.Draft -> startDraftReply()
        }
    }

    fun stopStreaming() {
        streamJob?.cancel()
    }

    private fun launchGeneration(action: suspend () -> Unit) {
        if (historyMutationBlocked() || streamJob?.isCompleted == false) return
        _isStreaming.value = true
        streamJob = viewModelScope.launch {
            try {
                action()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                currentCoroutineContext().ensureActive()
                _error.value = mapError(error, text("生成失敗", "生成失败"), settings.value.language)
            } finally {
                _activeAssistantMessageId.value = null
                _isStreaming.value = false
            }
        }
    }

    private fun startNewMessage() {
        val conversationId = _selectedConversationId.value ?: return
        val input = com.aichat.app.data.ConversationInputDraftEntity(conversationId, _input.value, editId)
        if (input.content.isBlank()) return
        val endpoint = settings.value
        val scope = inputScope()
        launchGeneration {
            val before = conversationRepository.getConversation(conversationId) ?: return@launchGeneration
            if (conversationId != _selectedConversationId.value || before.activeBranchId != scope.branch) return@launchGeneration
            validateReasoningMode(endpoint, before.reasoningMode)
            check(endpointKey(endpoint, false).isNotBlank()) { text("請確認端點、金鑰與模型。", "请确认端点、密钥与模型。") }
            currentCoroutineContext().ensureActive()
            withContext(kotlinx.coroutines.NonCancellable) {
                checkNotNull(conversationRepository.sendInput(input, before.activeBranchId, before.historyRevision))
                if (_selectedConversationId.value == conversationId && editId == input.editId) {
                    _input.value = ""
                    editId = java.util.UUID.randomUUID().toString()
                }
            }
            streamConversation(ChatGenerationRequest(ChatGenerationKind.NEW_REPLY, conversationId,
                expectedRevision = before.historyRevision + 1, sourceBranchId = before.activeBranchId), current = endpoint)
        }
    }

    private fun startGeneration(request: ChatGenerationRequest) {
        val endpoint = settings.value
        launchGeneration {
            validateCurrentReasoningMode()
            streamConversation(request, current = endpoint)
        }
    }

    private suspend fun validateCurrentReasoningMode() {
        val id = _selectedConversationId.value ?: return
        val conversation = conversationRepository.getConversation(id) ?: return
        validateReasoningMode(settings.value, conversation.reasoningMode)
    }

    private suspend fun streamConversation(
        request: ChatGenerationRequest,
        allowAutoSummary: Boolean = true,
        temporarySummary: ConversationEntity? = null,
        temporaryStart: Long? = null,
        current: AppSettings = settings.value,
    ) {
        if (_selectedConversationId.value != request.conversationId || settings.value != current) return
        val source = conversationRepository.getActiveBranch(request.conversationId) ?: return
        if (request.sourceBranchId != null && source.id != request.sourceBranchId) return
        val resolvedRequest = if (request.sceneNote == null) request.copy(
            sourceBranchId = source.id, sceneNote = source.sceneNoteValue(),
        ) else request
        val key = endpointKey(current, false)
        if (key.isBlank() || current.resolvedBaseUrl.isBlank()) {
            _error.value = UiError(
                current.language.pick("缺少 API 設定", "缺少 API 设置"),
                current.language.pick("請設定 ${current.provider.label} 的 API Key 與網址。", "请设置 ${current.provider.label} 的 API Key 与网址。"),
                current.language.pick("前往設定頁填寫後再試一次。", "前往设置页填写后再试一次。"),
            )
            return
        }
        trimRetry = null
        var restoredRevision: Long? = null
        try {
            val finish = streamConversationUseCase(
                resolvedRequest, current, key,
                onAssistantMessageCreated = { _activeAssistantMessageId.value = it },
                temporarySummary = temporarySummary, temporaryStart = temporaryStart,
                onRollback = { restoredRevision = it },
            )
            refreshConversation(request.conversationId)
            if (finish.reachedLengthLimit) {
                _error.value = UiError(
                    current.language.pick("已達輸出上限", "已达到输出上限"),
                    current.language.pick("模型因 Token 上限停止，本次已生成內容仍已保存。", "模型因 Token 上限停止，本次已生成内容仍已保存。"),
                    current.language.pick("可在回覆設定調高最大輸出 Token，或使用續寫。", "可在回复设置调高最大输出 Token，或使用续写。"),
                    kind = ErrorKind.CHAT_OPTIONS,
                )
            }
        } catch (error: CancellationException) {
            withContext(kotlinx.coroutines.NonCancellable) { refreshConversation(request.conversationId) }
            throw error
        } catch (error: Throwable) {
            _activeAssistantMessageId.value = null
            currentCoroutineContext().ensureActive()
            refreshConversation(request.conversationId)
            if (_selectedConversationId.value != request.conversationId) return
            val mapped = mapError(error, current.language.pick("生成失敗", "生成失败"), current.language)
            val revision = restoredRevision
            if (error !is ApiException || !error.isContextLengthError || revision == null) {
                _error.value = mapped
                return
            }
            val retry = resolvedRequest.copy(expectedRevision = revision)
            val snapshot = conversationRepository.getGenerationSnapshot(request.conversationId) ?: return
            if (snapshot.branch != source || snapshot.conversation.historyRevision != revision ||
                _selectedConversationId.value != request.conversationId || settings.value != current) return
            val target = snapshot.messages.firstOrNull { it.id == request.targetMessageId }
            val effective = EffectiveHistoryResolver.resolve(snapshot.conversation, snapshot.messages, request.kind, target)
            val mode = if (effective.includeSummary) ManualSummaryMode.UN_SUMMARIZED else ManualSummaryMode.REBUILD_ALL
            if (allowAutoSummary && conversationSummaryPlan(snapshot.conversation, effective.worldHistory, 8, mode).messagesToSummarize.isNotEmpty()) {
                try {
                    val summary = summarizeConversation(request.conversationId, current, key, 8, mode,
                        eligibleHistory = effective.worldHistory, persist = false, expectedRevision = revision,
                        expectedBranch = source) ?: return
                    val after = conversationRepository.getGenerationSnapshot(request.conversationId) ?: return
                    if (after.branch == source && after.conversation.historyRevision == revision)
                        streamConversation(retry, false, summary, current = current)
                } catch (failure: CancellationException) {
                    throw failure
                } catch (failure: Throwable) {
                    _error.value = mapError(failure, current.language.pick("自動摘要失敗", "自动摘要失败"), current.language)
                }
                return
            }
            val id = java.util.UUID.randomUUID().toString()
            trimRetry = TrimRetry(id, retry, current, source, temporarySummary, temporaryStart)
            _error.value = mapped.copy(retryId = id)
        }
    }

    fun manuallySummarizeConversation(mode: ManualSummaryMode, keepRecentMessages: Int, expectedId: String? = _selectedConversationId.value) {
        val id = _selectedConversationId.value ?: return
        if (historyMutationBlocked() || id != expectedId) return
        val current = settings.value
        _isSummarizingConversation.value = true
        viewModelScope.launch {
            try {
                val key = endpointKey(current, false)
                if (key.isBlank() || current.resolvedBaseUrl.isBlank()) {
                    _error.value = UiError(
                        current.language.pick("缺少 API 設定", "缺少 API 设置"),
                        current.language.pick("請設定 ${current.provider.label} 的 API Key 與網址。", "请设置 ${current.provider.label} 的 API Key 与网址。"),
                        current.language.pick("前往設定頁填寫後再試一次。", "前往设置页填写后再试一次。"),
                    )
                    return@launch
                }
                summarizeConversation(id, current, key, keepRecentMessages.coerceIn(1, 100), mode)?.let {
                    if (_selectedConversationId.value == id) _selectedConversation.value = it
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                _error.value = mapError(error, current.language.pick("手動壓縮失敗", "手动压缩失败"), current.language)
            } finally {
                _isSummarizingConversation.value = false
            }
        }
    }

    fun trimOldestContextAndRetry(id: String) {
        val retry = trimRetry?.takeIf { it.id == id && _error.value?.retryId == id } ?: return
        clearError()
        val request = retry.request
        if (settings.value != retry.endpoint || request.conversationId != _selectedConversationId.value) return
        launchGeneration {
            val snapshot = conversationRepository.getGenerationSnapshot(request.conversationId) ?: return@launchGeneration
            if (snapshot.branch != retry.branch || snapshot.conversation.historyRevision != request.expectedRevision ||
                endpointKey(retry.endpoint, false).isBlank()) return@launchGeneration
            val target = snapshot.messages.firstOrNull { it.id == request.targetMessageId }
            if (request.targetMessageId != null && target?.currentVersionId != request.baseVersionId) return@launchGeneration
            val original = retry.summary ?: snapshot.conversation
            val active = retry.start?.let { original.copy(contextStartOrder = it) } ?: original
            val history = EffectiveHistoryResolver.resolve(active, snapshot.messages, request.kind, target).promptHistory
            if (history.size <= 1) {
                _error.value = UiError(text("無法裁切", "无法裁切"), text("已無較早訊息。", "已无较早消息。"), "")
                return@launchGeneration
            }
            streamConversation(request, false, retry.summary, history[history.size / 2].sortOrder, retry.endpoint)
        }
    }

    fun setSearchQuery(query: String) {
        if (_searchQuery.value == query) return
        _searchState.value = _searchState.value.copy(query = query, hits = emptyList(), currentIndex = -1)
        _searchQuery.value = query
        searchRequestToken++
        pendingSearchLocate = true
        savedState["searchQuery"] = query
    }

    fun openSearch() { _searchExpanded.value = true; savedState["searchExpanded"] = true }

    fun closeSearch() {
        searchRequestToken++
        pendingSearchLocate = false
        _searchExpanded.value = false
        savedState["searchExpanded"] = false
        savedState["searchQuery"] = ""
        _searchQuery.value = ""
        _searchState.value = ChatSearchState(revision = _searchState.value.revision + 1, locating = _searchState.value.locating)
    }

    fun nextSearchResult() = moveSearch(1)
    fun previousSearchResult() = moveSearch(-1)
    fun selectSearchResult(index: Int) {
        val state = _searchState.value
        if (index in state.hits.indices) _searchState.value = state.copy(currentIndex = index, locating = state.locating + 1)
    }

    private fun moveSearch(delta: Int) {
        val state = _searchState.value
        if (state.hits.isEmpty()) return
        val next = (max(0, state.currentIndex) + delta).mod(state.hits.size)
        _searchState.value = state.copy(currentIndex = next, locating = state.locating + 1)
    }

}

internal fun findChatMessages(query: String, current: List<MessageEntity>, checkCancelled: () -> Unit = {}): Pair<String, List<ChatSearchHit>> {
    if (query.isBlank()) return query to emptyList()
    return query to current.mapIndexedNotNull { position, message ->
        if (position % 128 == 0) checkCancelled()
        if (message.deleted) return@mapIndexedNotNull null
        val index = message.content.indexOf(query, ignoreCase = true)
        if (index < 0) null else {
            val start = (index - 24).coerceAtLeast(0)
            val end = (index + query.length + 36).coerceAtMost(message.content.length)
            ChatSearchHit(message.id, message.content.substring(start, end).replace('\n', ' '))
        }
    }
}
