package com.aichat.app

import com.aichat.app.ui.sink
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.activity.BackEventCompat
import androidx.activity.OnBackPressedCallback
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.OnBackPressedDispatcherOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel as composeViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.AppSettings
import com.aichat.app.data.ProfileType
import com.aichat.app.data.Provider
import com.aichat.app.ui.*
import com.aichat.app.ui.theme.Hearth
import com.aichat.app.ui.theme.HearthShapes
import com.aichat.app.ui.theme.HearthTypography
import com.aichat.app.ui.theme.iosColorScheme
import kotlinx.coroutines.launch

@Composable
private fun HalfProgressBackBridge(
    enabled: Boolean,
    source: OnBackPressedDispatcher?,
    target: OnBackPressedDispatcher,
) {
    if (!enabled || source == null) return

    DisposableEffect(source, target) {
        val callback = object : OnBackPressedCallback(true) {
            private fun half(event: BackEventCompat) = BackEventCompat(
                event.touchX,
                event.touchY,
                event.progress * 0.5f,
                event.swipeEdge,
            )

            override fun handleOnBackStarted(backEvent: BackEventCompat) =
                target.dispatchOnBackStarted(half(backEvent))

            override fun handleOnBackProgressed(backEvent: BackEventCompat) =
                target.dispatchOnBackProgressed(half(backEvent))

            override fun handleOnBackCancelled() = target.dispatchOnBackCancelled()

            override fun handleOnBackPressed() {
                isEnabled = false
                try {
                    target.onBackPressed()
                } finally {
                    isEnabled = true
                }
            }
        }
        source.addCallback(callback)
        onDispose(callback::remove)
    }
}

internal val DOCUMENT_TYPES = arrayOf(
    "text/plain",
    "application/json",
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
    "application/octet-stream",
)

private object AppRoute {
    const val HOME = "home"
    const val CHAT = "chat"
    const val API_SETTINGS = "api_settings"
    const val API_SETTINGS_LIST = "api_settings/list"
    const val API_SETTINGS_BUILT_IN = "api_settings/built_in/{provider}"
    const val API_SETTINGS_CUSTOM = "api_settings/custom/{id}"
    const val MODELS = "models"
    const val PROFILE_EDIT = "profile_edit"
    const val WORLD_SETS = "world_sets"
    const val WORLD_SET_EDIT = "world_set_edit"
    const val NEW_CHAT = "new_chat"
    const val CHAT_STORY = "chat_story"
    const val CHAT_BRANCHES = "chat_branches"
    const val CHAT_MEMORY = "chat_memory"
    const val CHAT_REPLY_SETTINGS = "chat_reply_settings"
    const val CHAT_APPEARANCE = "chat_appearance"

    fun apiSettingsBuiltIn(provider: Provider) = "api_settings/built_in/${provider.name}"
    fun apiSettingsCustom(id: String) = "api_settings/custom/$id"
}
@Composable
fun AIChatApp(viewModelFactory: ViewModelProvider.Factory) {
    val chatViewModel: ChatViewModel = composeViewModel(factory = viewModelFactory)
    val settingsViewModel: SettingsViewModel = composeViewModel(factory = viewModelFactory)
    val profilesViewModel: ProfilesViewModel = composeViewModel(factory = viewModelFactory)
    val worldSetsViewModel: WorldSetsViewModel = composeViewModel(factory = viewModelFactory)
    val newChatViewModel: NewChatViewModel = composeViewModel(factory = viewModelFactory)
    val settingsUiState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val settings = settingsUiState.settings
    val chatError by chatViewModel.error.collectAsStateWithLifecycle()
    val selectedConversation by chatViewModel.selectedConversation.collectAsStateWithLifecycle()
    val settingsError = settingsUiState.error
    val profilesError by profilesViewModel.error.collectAsStateWithLifecycle()
    val worldSetsError by worldSetsViewModel.error.collectAsStateWithLifecycle()
    val showUnsafeWarning by chatViewModel.showUnsafeHttpWarning.collectAsStateWithLifecycle()
    val profilePendingImport by profilesViewModel.pendingImport.collectAsStateWithLifecycle()
    val worldSetPendingImport by worldSetsViewModel.pendingImport.collectAsStateWithLifecycle()
    val isProfileImporting by profilesViewModel.isImporting.collectAsStateWithLifecycle()
    val isWorldSetImporting by worldSetsViewModel.isImporting.collectAsStateWithLifecycle()
    val language = settings.language
    val navController = rememberNavController()
    val branchListStateHolder = rememberSaveableStateHolder()
    val parentBackDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasBackTarget by remember { mutableStateOf(false) }
    val navBackDispatcher = remember(parentBackDispatcher) {
        OnBackPressedDispatcher(
            fallbackOnBackPressed = { parentBackDispatcher?.onBackPressed() },
            onHasEnabledCallbacksChanged = { hasBackTarget = it },
        )
    }
    val navBackDispatcherOwner = remember(lifecycleOwner, navBackDispatcher) {
        object : OnBackPressedDispatcherOwner {
            override val lifecycle = lifecycleOwner.lifecycle
            override val onBackPressedDispatcher = navBackDispatcher
        }
    }
    var selectedRoot by remember { mutableStateOf(Screen.CONVERSATIONS) }
    fun navigateTo(target: Screen) {
        when (target) {
            Screen.CONVERSATIONS, Screen.CHARACTERS, Screen.LIBRARY, Screen.SETTINGS -> {
                selectedRoot = target
                navController.navigate(AppRoute.HOME) {
                    popUpTo(AppRoute.HOME)
                    launchSingleTop = true
                }
            }
            Screen.CHAT -> {
                if (!navController.popBackStack(AppRoute.CHAT, inclusive = false)) {
                    navController.navigate(AppRoute.CHAT) {
                        popUpTo(AppRoute.HOME)
                        launchSingleTop = true
                    }
                }
            }
            Screen.MODELS -> {
                settingsViewModel.refreshModels()
                navController.navigate(AppRoute.MODELS) { launchSingleTop = true }
            }
            Screen.API_SETTINGS -> navController.navigate(AppRoute.API_SETTINGS) { launchSingleTop = true }
            Screen.PROFILE_EDIT -> navController.navigate(AppRoute.PROFILE_EDIT) { launchSingleTop = true }
            Screen.WORLD_SETS -> navController.navigate(AppRoute.WORLD_SETS) { launchSingleTop = true }
            Screen.WORLD_SET_EDIT -> navController.navigate(AppRoute.WORLD_SET_EDIT) { launchSingleTop = true }
            Screen.NEW_CHAT -> navController.navigate(AppRoute.NEW_CHAT) { launchSingleTop = true }
            Screen.CHAT_STORY -> navController.navigate(AppRoute.CHAT_STORY) { launchSingleTop = true }
            Screen.CHAT_BRANCHES -> navController.navigate(AppRoute.CHAT_BRANCHES) { launchSingleTop = true }
            Screen.CHAT_MEMORY -> navController.navigate(AppRoute.CHAT_MEMORY) { launchSingleTop = true }
            Screen.CHAT_REPLY_SETTINGS -> navController.navigate(AppRoute.CHAT_REPLY_SETTINGS) { launchSingleTop = true }
            Screen.CHAT_APPEARANCE -> navController.navigate(AppRoute.CHAT_APPEARANCE) { launchSingleTop = true }
        }
    }
    LaunchedEffect(settingsViewModel) {
        settingsViewModel.navigationEvents.collect { target ->
            navigateTo(target)
        }
    }
    LaunchedEffect(profilesViewModel) {
        profilesViewModel.navigationEvents.collect { event ->
            when (event) {
                ProfilesNavigation.Characters -> navigateTo(Screen.CHARACTERS)
                ProfilesNavigation.Library -> navigateTo(Screen.LIBRARY)
                ProfilesNavigation.ProfileEdit -> navigateTo(Screen.PROFILE_EDIT)
                is ProfilesNavigation.NewChat -> newChatViewModel.beginNewChat(event.characterId)
            }
        }
    }
    LaunchedEffect(newChatViewModel) {
        newChatViewModel.navigationEvents.collect { event ->
            when (event) {
                NewChatNavigation.NewChat -> navigateTo(Screen.NEW_CHAT)
                is NewChatNavigation.Chat -> chatViewModel.selectConversation(event.conversationId)
            }
        }
    }
    LaunchedEffect(chatViewModel) {
        chatViewModel.navigationEvents.collect { target ->
            when (target) {
                Screen.NEW_CHAT -> newChatViewModel.beginNewChat()
                else -> navigateTo(target)
            }
        }
    }
    LaunchedEffect(worldSetsViewModel) {
        worldSetsViewModel.navigationEvents.collect { event ->
            when (event) {
                WorldSetsNavigation.Library -> navigateTo(Screen.LIBRARY)
                WorldSetsNavigation.WorldSets -> navigateTo(Screen.WORLD_SETS)
                WorldSetsNavigation.WorldSetEdit -> navigateTo(Screen.WORLD_SET_EDIT)
            }
        }
    }

    val darkTheme = settings.darkTheme
    val colors = remember(darkTheme) { iosColorScheme(darkTheme) }
    StatusBarIcons(darkTheme)
    CompositionLocalProvider(LocalOnBackPressedDispatcherOwner provides navBackDispatcherOwner) {
    MaterialTheme(colorScheme = colors, shapes = HearthShapes, typography = HearthTypography) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            NavHost(
                navController = navController,
                startDestination = AppRoute.HOME,
                enterTransition = { slideInHorizontally(tween(220)) { it } },
                exitTransition = { ExitTransition.None },
                popEnterTransition = { EnterTransition.None },
                popExitTransition = {
                    slideOutHorizontally(animationSpec = tween(220, easing = LinearEasing)) { it }
                },
            ) {
                page(AppRoute.HOME) {
                    RootPager(
                        chatViewModel,
                        settingsViewModel,
                        profilesViewModel,
                        newChatViewModel,
                        selectedRoot,
                        settings,
                        language,
                        { navigateTo(Screen.WORLD_SETS) },
                        { selectedRoot = it },
                    )
                }
                page(AppRoute.CHAT) { ChatScreen(chatViewModel, language) { navController.navigateUp() } }
                navigation(startDestination = AppRoute.API_SETTINGS_LIST, route = AppRoute.API_SETTINGS) {
                    page(AppRoute.API_SETTINGS_LIST) {
                        ApiSettingsScreen(
                            settingsViewModel,
                            language,
                            onBack = { navController.navigateUp() },
                            onEditBuiltIn = { navController.navigate(AppRoute.apiSettingsBuiltIn(it)) },
                            onEditCustom = { navController.navigate(AppRoute.apiSettingsCustom(it)) },
                        )
                    }
                    page(AppRoute.API_SETTINGS_BUILT_IN) { entry ->
                        val provider = entry.arguments?.getString("provider")
                            ?.let { name -> Provider.entries.firstOrNull { it.name == name } }
                            ?: return@page
                        BuiltInEndpointScreen(settingsViewModel, provider, language) { navController.navigateUp() }
                    }
                    page(AppRoute.API_SETTINGS_CUSTOM) { entry ->
                        val id = entry.arguments?.getString("id") ?: return@page
                        CustomEndpointScreen(settingsViewModel, id, language) { navController.navigateUp() }
                    }
                }
                page(AppRoute.MODELS) {
                    ModelsScreen(
                        viewModel = settingsViewModel,
                        selected = settings.model,
                        reasoningMode = selectedConversation?.reasoningMode,
                        language = language,
                        onReasoningModeChange = chatViewModel::updateConversationReasoningMode,
                        onBack = { navController.navigateUp() },
                    )
                }
                page(AppRoute.PROFILE_EDIT) { ProfileEditScreen(profilesViewModel, language) { navController.navigateUp() } }
                page(AppRoute.WORLD_SETS) { WorldSetsScreen(worldSetsViewModel, { navController.navigateUp() }, language) }
                page(AppRoute.WORLD_SET_EDIT) { WorldSetEditScreen(worldSetsViewModel, language) { navController.navigateUp() } }
                page(AppRoute.NEW_CHAT) { NewChatScreen(newChatViewModel, { navController.navigateUp() }, language) }
                page(AppRoute.CHAT_STORY) { ChatStoryScreen(chatViewModel, language) { navController.navigateUp() } }
                page(AppRoute.CHAT_BRANCHES) {
                    val treeViewModel: BranchTreeViewModel = composeViewModel(factory = viewModelFactory)
                    ChatBranchScreen(treeViewModel, chatViewModel, language, branchListStateHolder) { navController.navigateUp() }
                }
                page(AppRoute.CHAT_MEMORY) { ChatMemoryScreen(chatViewModel, language) { navController.navigateUp() } }
                page(AppRoute.CHAT_REPLY_SETTINGS) { ChatReplySettingsScreen(chatViewModel, language) { navController.navigateUp() } }
                page(AppRoute.CHAT_APPEARANCE) { ChatAppearanceScreen(chatViewModel, language) { navController.navigateUp() } }
            }
            HalfProgressBackBridge(
                enabled = hasBackTarget,
                source = parentBackDispatcher,
                target = navBackDispatcher,
            )
            if (isProfileImporting || isWorldSetImporting) {
                LoadingOverlay(language.pick("AI 整理中…", "AI 整理中…"))
            }
        }
        (chatError ?: settingsError ?: profilesError ?: worldSetsError)?.let { current ->
            ErrorDialog(
                current,
                language,
                {
                    when {
                        chatError != null -> chatViewModel.clearError()
                        settingsError != null -> settingsViewModel.clearError()
                        profilesError != null -> profilesViewModel.clearError()
                        else -> worldSetsViewModel.clearError()
                    }
                },
                {
                    when {
                        chatError != null -> chatViewModel.clearError()
                        settingsError != null -> settingsViewModel.clearError()
                        profilesError != null -> profilesViewModel.clearError()
                        else -> worldSetsViewModel.clearError()
                    }
                    navigateTo(when (current.kind) {
                        ErrorKind.MODEL_SELECTION -> Screen.MODELS
                        ErrorKind.CHAT_OPTIONS -> Screen.CHAT_REPLY_SETTINGS
                        else -> Screen.SETTINGS
                    })
                },
                { current.retryId?.let(chatViewModel::trimOldestContextAndRetry) },
            ) {
                when {
                    chatError != null -> chatViewModel.clearError()
                    settingsError != null -> settingsViewModel.clearError()
                    profilesError != null -> profilesViewModel.clearError()
                    else -> worldSetsViewModel.clearError()
                }
                newChatViewModel.beginNewChat()
            }
        }
        (profilePendingImport ?: worldSetPendingImport)?.let { pending ->
            AppDialog(
                onDismissRequest = {
                    when {
                        profilePendingImport != null -> profilesViewModel.dismissPendingImport()
                        else -> worldSetsViewModel.dismissPendingImport()
                    }
                },
                title = language.pick("確認匯入", "确认导入"),
                icon = Icons.Default.FileOpen,
                confirmButton = {
                    PrimaryAction(language.pick("確認", "确认"), { if (profilePendingImport != null) profilesViewModel.confirmPendingImport() else worldSetsViewModel.confirmPendingImport() }, Modifier.fillMaxWidth())
                },
                dismissButton = {
                    SecondaryAction(language.pick("取消", "取消"), { if (profilePendingImport != null) profilesViewModel.dismissPendingImport() else worldSetsViewModel.dismissPendingImport() }, Modifier.fillMaxWidth())
                },
            ) {
                HText(language.pick(
                    "將匯入 ${pending.document.name}，共 ${pending.document.text.length} 字。會使用 ${settings.provider.label} / ${settings.model} 進行整理，預估 ${pending.estimatedCalls} 次 API 呼叫。",
                    "将导入 ${pending.document.name}，共 ${pending.document.text.length} 字。会使用 ${settings.provider.label} / ${settings.model} 进行整理，预估 ${pending.estimatedCalls} 次 API 调用。",
                ), 16, weight = FontWeight.Medium)
            }
        }
        if (showUnsafeWarning) {
            AppDialog(
                onDismissRequest = chatViewModel::dismissUnsafeHttp,
                title = language.pick("HTTP 連線警告", "HTTP 连接警告"),
                icon = Icons.Default.LockOpen,
                confirmButton = { PrimaryAction(language.pick("繼續使用", "继续使用"), chatViewModel::confirmUnsafeHttp, Modifier.fillMaxWidth()) },
                dismissButton = { SecondaryAction(language.pick("取消", "取消"), chatViewModel::dismissUnsafeHttp, Modifier.fillMaxWidth()) },
            ) {
                HText(language.pick("你正在使用 HTTP，API Key 可能被網路中間人擷取。", "你正在使用 HTTP，API Key 可能被网络中间人截取。"), 16, weight = FontWeight.Medium)
            }
        }
    }
    }
}
// Keep the opaque page inside each destination so it moves with push/pop transitions.
private fun NavGraphBuilder.page(route: String, content: @Composable (NavBackStackEntry) -> Unit) {
    composable(route) { entry ->
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            content(entry)
        }
    }
}

@Composable
private fun RootPager(
    chatViewModel: ChatViewModel,
    settingsViewModel: SettingsViewModel,
    profilesViewModel: ProfilesViewModel,
    newChatViewModel: NewChatViewModel,
    selected: Screen,
    settings: AppSettings,
    language: AppLanguage,
    onOpenWorldSets: () -> Unit,
    onRootSelected: (Screen) -> Unit,
) {
    val roots = listOf(Screen.CONVERSATIONS, Screen.CHARACTERS, Screen.LIBRARY, Screen.SETTINGS)
    val selectedPage = roots.indexOf(selected).coerceAtLeast(0)
    val pagerState = rememberPagerState(initialPage = selectedPage) { roots.size }
    val glide = remember(pagerState) { TabGlide(pagerState) }
    val scope = rememberCoroutineScope()
    val currentSelected by rememberUpdatedState(selected)
    var programmaticTargetPage by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(selectedPage) {
        if (pagerState.currentPage != selectedPage) {
            programmaticTargetPage = selectedPage
            pagerState.animateScrollToPage(selectedPage)
            programmaticTargetPage = null
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage to programmaticTargetPage }.collect { (page, targetPage) ->
            if (targetPage != null) return@collect
            val target = roots[page]
            if (target != currentSelected) onRootSelected(target)
        }
    }
    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        bottomBar = {
            RootBottomBar(selected, language, position = glide.position, onNewChat = { newChatViewModel.beginNewChat() }, onSelect = { target ->
                val targetPage = roots.indexOf(target)
                if (targetPage < 0) return@RootBottomBar
                scope.launch {
                    // 滑動途中經過的分頁不算選取，否則會在中途停一下。
                    programmaticTargetPage = targetPage
                    try {
                        glide.follow(targetPage) {
                            if (pagerState.currentPage != targetPage) pagerState.animateScrollToPage(targetPage)
                        }
                    } finally {
                        if (!glide.sweeping) programmaticTargetPage = null
                    }
                    onRootSelected(target)
                }
            })
        },
    ) { padding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { page ->
            when (roots[page]) {
                Screen.CONVERSATIONS -> ConversationsScreen(chatViewModel, newChatViewModel, onRootSelected, language, showBottomBar = false)
                Screen.CHARACTERS -> ProfilesScreen(profilesViewModel, onRootSelected, ProfileType.CHARACTER, language, showBottomBar = false)
                Screen.LIBRARY -> LibraryScreen(onOpenWorldSets, profilesViewModel, onRootSelected, language, showBottomBar = false)
                Screen.SETTINGS -> SettingsScreen(settingsViewModel, onRootSelected, settings, showBottomBar = false)
                else -> Unit
            }
        }
    }
}

private val RootTabs = listOf(Screen.CONVERSATIONS, Screen.CHARACTERS, Screen.LIBRARY, Screen.SETTINGS)

/**
 * 固定底部列：兩側各兩個分頁，中間是凸起的「＋」。
 * 目前分頁的底色磚依 [position]（可帶小數）跟著手指滑動，從「＋」底下穿過；只在繪製時讀取，翻頁不觸發重組。
 * 「＋」用位移凸出底列，不佔內容高度；沒有給 [onNewChat] 時不顯示。
 */
@Composable
internal fun RootBottomBar(
    selected: Screen,
    language: AppLanguage,
    onSelect: (Screen) -> Unit,
    onNewChat: (() -> Unit)? = null,
    position: () -> Float = { RootTabs.indexOf(selected).coerceAtLeast(0).toFloat() },
) {
    val block = MaterialTheme.colorScheme.secondary
    val slots = remember { mutableStateListOf(Rect.Zero, Rect.Zero, Rect.Zero, Rect.Zero) }
    val blockAt = {
        val at = position().coerceIn(0f, slots.lastIndex.toFloat())
        lerp(slots[at.toInt()], slots[minOf(at.toInt() + 1, slots.lastIndex)], at - at.toInt())
    }
    val labels = listOf(language.pick("對話", "对话"), language.pick("角色", "角色"), language.pick("資料庫", "资料库"), language.pick("設定", "设置"))
    val icons = listOf(Icons.AutoMirrored.Filled.Chat, Icons.Default.Person, Icons.AutoMirrored.Filled.MenuBook, Icons.Default.Settings)
    val tab: @Composable RowScope.(Int) -> Unit = { index ->
        RootTab(
            labels[index], icons[index], selected == RootTabs[index],
            block = { blockAt().let { it.left - slots[index].left to it.right - slots[index].left } },
            onPlace = { slots[index] = it },
        ) { onSelect(RootTabs[index]) }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 10.dp)
            .selectableGroup()
            .drawBehind {
                val slot = blockAt()
                if (!slot.isEmpty) drawRoundRect(block, slot.topLeft, slot.size, CornerRadius(18.dp.toPx()))
            },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tab(0)
        tab(1)
        if (onNewChat != null) Box(Modifier.width(76.dp).height(60.dp), contentAlignment = Alignment.Center) {
            val source = remember { MutableInteractionSource() }
            Box(
                Modifier
                    .offset(y = (-14).dp)
                    .requiredSize(76.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(5.dp)
                    .sink(source, 0.08f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(source, LocalIndication.current, role = Role.Button, onClick = onNewChat),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Add, language.pick("新增對話", "新增对话"), Modifier.size(38.dp), tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
        tab(2)
        tab(3)
    }
}

/** [block]：底色磚相對於這個分頁的左右緣。被蓋住的那一段換成磚上的字色，沒蓋到的維持原色。 */
@Composable
private fun RowScope.RootTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    block: () -> Pair<Float, Float>,
    onPlace: (Rect) -> Unit,
    onClick: () -> Unit,
) {
    val face: @Composable (Color, Modifier) -> Unit = { color, modifier ->
        Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, null, Modifier.size(26.dp), tint = color)
            HText(label, 13, Modifier.padding(top = 2.dp), color = color, align = TextAlign.Center, maxLines = 1)
        }
    }
    Box(
        Modifier
            .weight(1f)
            .heightIn(min = 60.dp)
            .onPlaced { onPlace(it.boundsInParent()) }
            .clip(Hearth.BlockShape)
            .selectable(selected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        face(MaterialTheme.colorScheme.onSurfaceVariant, Modifier.fillMaxWidth().padding(vertical = 6.dp).drawWithContent {
            val (left, right) = block()
            clipRect(left = left, right = right, clipOp = ClipOp.Difference) { this@drawWithContent.drawContent() }
        })
        face(MaterialTheme.colorScheme.onSecondary, Modifier.fillMaxWidth().padding(vertical = 6.dp).clearAndSetSemantics { }.drawWithContent {
            val (left, right) = block()
            if (right > 0f && left < size.width) clipRect(left = left, right = right) { this@drawWithContent.drawContent() }
        })
    }
}

/** 狀態列圖示跟著 App 自己的深淺色走；只靠系統設定時，兩者不同步就會看不見時間與電量。 */
@Composable
private fun StatusBarIcons(dark: Boolean) {
    val window = (LocalContext.current as? android.app.Activity)?.window ?: return
    SideEffect {
        val flag = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
        window.insetsController?.setSystemBarsAppearance(if (dark) 0 else flag, flag)
    }
}
