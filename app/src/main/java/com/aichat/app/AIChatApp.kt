package com.aichat.app

import androidx.activity.BackEventCompat
import androidx.activity.OnBackPressedCallback
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.OnBackPressedDispatcherOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.aichat.app.ui.theme.onSealFill
import com.aichat.app.ui.theme.sealFill
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.AppSettings
import com.aichat.app.data.ProfileType
import com.aichat.app.data.Provider
import com.aichat.app.ui.*
import com.aichat.app.ui.theme.BookSerif
import com.aichat.app.ui.theme.SnowPaperShapes
import com.aichat.app.ui.theme.SnowPaperTypography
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
    MaterialTheme(colorScheme = colors, typography = SnowPaperTypography, shapes = SnowPaperShapes) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            NavHost(
                navController = navController,
                startDestination = AppRoute.HOME,
                enterTransition = { slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { it } },
                exitTransition = { ExitTransition.None },
                popEnterTransition = { EnterTransition.None },
                popExitTransition = {
                    slideOutHorizontally(animationSpec = tween(easing = LinearEasing)) { it }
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
                title = { DialogTitle(language.pick("\u78ba\u8a8d\u532f\u5165", "\u786e\u8ba4\u5bfc\u5165")) },
                text = {
                    Note(language.pick(
                        "\u5c07\u532f\u5165 ${pending.document.name}\uff0c\u5171 ${pending.document.text.length} \u5b57\u3002\u6703\u4f7f\u7528 ${settings.provider.label} / ${settings.model} \u9032\u884c\u6574\u7406\uff0c\u9810\u4f30 ${pending.estimatedCalls} \u6b21 API \u547c\u53eb\u3002",
                        "\u5c06\u5bfc\u5165 ${pending.document.name}\uff0c\u5171 ${pending.document.text.length} \u5b57\u3002\u4f1a\u4f7f\u7528 ${settings.provider.label} / ${settings.model} \u8fdb\u884c\u6574\u7406\uff0c\u9884\u4f30 ${pending.estimatedCalls} \u6b21 API \u8c03\u7528\u3002",
                    ))
                },
                confirmButton = { PrimaryAction(language.pick("\u78ba\u8a8d", "\u786e\u8ba4"), { if (profilePendingImport != null) profilesViewModel.confirmPendingImport() else worldSetsViewModel.confirmPendingImport() }) },
                dismissButton = { QuietAction(language.pick("\u53d6\u6d88", "\u53d6\u6d88"), { if (profilePendingImport != null) profilesViewModel.dismissPendingImport() else worldSetsViewModel.dismissPendingImport() }) },
            )
        }
        if (showUnsafeWarning) {
            AppDialog(
                onDismissRequest = chatViewModel::dismissUnsafeHttp,
                title = { DialogTitle(language.pick("HTTP \u9023\u7dda\u8b66\u544a", "HTTP \u8fde\u63a5\u8b66\u544a")) },
                text = { Note(language.pick("\u4f60\u6b63\u5728\u4f7f\u7528 HTTP\uff0cAPI Key \u53ef\u80fd\u88ab\u7db2\u8def\u4e2d\u9593\u4eba\u64f7\u53d6\u3002", "\u4f60\u6b63\u5728\u4f7f\u7528 HTTP\uff0cAPI Key \u53ef\u80fd\u88ab\u7f51\u7edc\u4e2d\u95f4\u4eba\u622a\u53d6\u3002")) },
                confirmButton = { PrimaryAction(language.pick("\u7e7c\u7e8c\u4f7f\u7528", "\u7ee7\u7eed\u4f7f\u7528"), chatViewModel::confirmUnsafeHttp) },
                dismissButton = { QuietAction(language.pick("\u53d6\u6d88", "\u53d6\u6d88"), chatViewModel::dismissUnsafeHttp) },
            )
        }
    }
    }
}
// Keep the opaque page inside each destination so it moves with push/pop transitions.
private fun NavGraphBuilder.page(route: String, content: @Composable (NavBackStackEntry) -> Unit) {
    composable(route) { entry ->
        // 翻頁時左緣有一條紙邊，前後兩頁才分得開。
        val edge = MaterialTheme.colorScheme.outlineVariant
        Surface(
            Modifier.fillMaxSize().drawWithContent {
                drawContent()
                drawLine(edge, Offset(-0.5.dp.toPx(), 0f), Offset(-0.5.dp.toPx(), size.height), 1.dp.toPx())
            },
            color = MaterialTheme.colorScheme.background,
        ) {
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
    Row(Modifier.fillMaxSize()) {
        RootSpine(selected, language, glide.position) { target ->
            val targetPage = roots.indexOf(target)
            if (targetPage < 0) return@RootSpine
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
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxHeight(),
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

/** 單獨呈現某個主分頁時，補上左側書脊；由 [RootPager] 呈現時書脊已在外層。 */
@Composable
internal fun WithSpine(
    show: Boolean,
    selected: Screen,
    language: AppLanguage,
    onSelect: (Screen) -> Unit,
    content: @Composable () -> Unit,
) {
    if (!show) return content()
    Row(Modifier.fillMaxSize()) {
        RootSpine(selected, language, onSelect = onSelect)
        Box(Modifier.weight(1f)) { content() }
    }
}

private val SpineTabs = listOf(Screen.CONVERSATIONS, Screen.CHARACTERS, Screen.LIBRARY, Screen.SETTINGS)

/**
 * 書脊：四個分頁直排在左側，目前這頁夾一條梅紅書籤。分頁靠下排，單手拇指構得到。
 * [position] 是目前翻到的位置（可帶小數），書籤跟著手指在分頁之間滑動；只在繪製時讀取，翻頁不觸發重組。
 */
@Composable
internal fun RootSpine(
    selected: Screen,
    language: AppLanguage,
    position: () -> Float = { SpineTabs.indexOf(selected).coerceAtLeast(0).toFloat() },
    onSelect: (Screen) -> Unit,
) {
    val fold = MaterialTheme.colorScheme.outlineVariant
    val ribbon = MaterialTheme.colorScheme.sealFill
    val slots = remember { mutableStateListOf(Offset.Zero, Offset.Zero, Offset.Zero, Offset.Zero) } // x = 上緣，y = 下緣
    val ribbonAt = {
        val at = position().coerceIn(0f, slots.lastIndex.toFloat())
        lerp(slots[at.toInt()], slots[minOf(at.toInt() + 1, slots.lastIndex)], at - at.toInt())
    }
    BoxWithConstraints(
        Modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
            .width(52.dp)
            .drawBehind { drawLine(fold, Offset(size.width, -500f), Offset(size.width, size.height + 500f), 1.dp.toPx()) },
    ) {
        val roomy = maxHeight > 620.dp
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 14.dp).drawBehind {
                drawRibbon(ribbon, ribbonAt().x, ribbonAt().y)
            },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (roomy) VerticalLabel(language.pick("聽雪居", "听雪居"), 15, MaterialTheme.colorScheme.onSurfaceVariant, FontWeight.Medium, null)
            Spacer(Modifier.weight(1f))
            val labels = listOf(language.pick("對話", "对话"), language.pick("角色", "角色"), language.pick("資料庫", "资料库"), language.pick("設定", "设置"))
            SpineTabs.forEachIndexed { index, screen ->
                SpineItem(
                    labels[index],
                    selected == screen,
                    ribbon = { ribbonAt() - Offset(slots[index].x, slots[index].x) },
                    onPlace = { top, bottom -> slots[index] = Offset(top, bottom) },
                ) { onSelect(screen) }
            }
        }
    }
}

/** 書籤：下緣剪成燕尾。 */
private fun DrawScope.drawRibbon(color: Color, top: Float, bottom: Float) {
    if (bottom <= top) return
    val side = 9.dp.toPx()
    drawPath(
        Path().apply {
            moveTo(side, top)
            lineTo(size.width - side, top)
            lineTo(size.width - side, bottom)
            lineTo(size.width / 2, bottom - 9.dp.toPx())
            lineTo(side, bottom)
            close()
        },
        color,
    )
}

/** [ribbon]：書籤相對於這個分頁的上下緣。被書籤蓋住的那一段字換成書籤上的顏色，沒蓋到的維持原色。 */
@Composable
private fun SpineItem(label: String, selected: Boolean, ribbon: () -> Offset, onPlace: (Float, Float) -> Unit, onClick: () -> Unit) {
    val weight = if (selected) FontWeight.Bold else FontWeight.Medium
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 88.dp)
            .onPlaced { onPlace(it.positionInParent().y, it.positionInParent().y + it.size.height) }
            .selectable(selected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(Modifier.drawWithContent {
            val (top, bottom) = ribbon()
            clipRect(top = top, bottom = bottom, clipOp = ClipOp.Difference) { this@drawWithContent.drawContent() }
        }.padding(top = 12.dp, bottom = 20.dp)) {
            VerticalLabel(label, 18, MaterialTheme.colorScheme.onSurfaceVariant, weight, label)
        }
        Box(Modifier.drawWithContent {
            val (top, bottom) = ribbon()
            if (bottom > 0f && top < size.height) clipRect(top = top, bottom = bottom) { this@drawWithContent.drawContent() }
        }.padding(top = 12.dp, bottom = 20.dp)) {
            VerticalLabel(label, 18, MaterialTheme.colorScheme.onSealFill, weight, null)
        }
    }
}

/** 逐字直排。[spoken] 是輔助技術讀到的完整詞；純裝飾時為 null。 */
@Composable
private fun VerticalLabel(label: String, size: Int, color: Color, weight: FontWeight, spoken: String?) {
    Text(
        label.toList().joinToString("\n"),
        Modifier.clearAndSetSemantics { if (spoken != null) text = AnnotatedString(spoken) },
        color = color,
        fontFamily = BookSerif,
        fontSize = size.sp,
        lineHeight = (size + 5).sp,
        fontWeight = weight,
        textAlign = TextAlign.Center,
    )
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
