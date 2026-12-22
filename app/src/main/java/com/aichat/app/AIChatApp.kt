package com.aichat.app

import kotlin.math.abs
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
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
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.AppSettings
import com.aichat.app.data.ProfileType
import com.aichat.app.data.Provider
import com.aichat.app.ui.*
import com.aichat.app.ui.theme.*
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
    MaterialTheme(colorScheme = colors, typography = PavilionTypography, shapes = PavilionShapes) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            NavHost(
                navController = navController,
                startDestination = AppRoute.HOME,
                enterTransition = { slideInHorizontally(tween(150, easing = FastOutSlowInEasing)) { it } },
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
                title = language.pick("\u78ba\u8a8d\u532f\u5165", "\u786e\u8ba4\u5bfc\u5165"),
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
                title = language.pick("HTTP \u9023\u7dda\u8b66\u544a", "HTTP \u8fde\u63a5\u8b66\u544a"),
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
        // 換頁像展開一卷：左緣帶著一根木軸，跟著頁面掃過就離開畫面；系統關閉動畫時不會出現。
        val scheme = MaterialTheme.colorScheme
        Surface(
            Modifier.fillMaxSize().drawWithContent {
                drawContent()
                val rod = 9.dp.toPx()
                val cap = 26.dp.toPx()
                drawRect(scheme.wood, Offset(-rod, 0f), Size(rod, size.height))
                drawRect(scheme.woodShade, Offset(-rod, 0f), Size(rod * 0.35f, size.height))
                drawRect(Brass, Offset(-rod, 0f), Size(rod, cap))
                drawRect(Brass, Offset(-rod, size.height - cap), Size(rod, cap))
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
    Column(Modifier.fillMaxSize().farMountains(MaterialTheme.colorScheme.isNight)) {
        HorizontalPager(
            state = pagerState,
            // 底部長劍已經讓開系統導覽列，頁面內不必再讓一次。
            modifier = Modifier.weight(1f).fillMaxWidth().consumeWindowInsets(WindowInsets.navigationBars),
        ) { page ->
            when (roots[page]) {
                Screen.CONVERSATIONS -> ConversationsScreen(chatViewModel, newChatViewModel, onRootSelected, language, showBottomBar = false)
                Screen.CHARACTERS -> ProfilesScreen(profilesViewModel, onRootSelected, ProfileType.CHARACTER, language, showBottomBar = false)
                Screen.LIBRARY -> LibraryScreen(onOpenWorldSets, profilesViewModel, onRootSelected, language, showBottomBar = false)
                Screen.SETTINGS -> SettingsScreen(settingsViewModel, onRootSelected, settings, showBottomBar = false)
                else -> Unit
            }
        }
        SwordDeck(
            selected, language, onNewChat = { newChatViewModel.beginNewChat() },
            position = glide.position,
        ) { target ->
            val targetPage = roots.indexOf(target)
            if (targetPage < 0) return@SwordDeck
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
    }
}

/** 單獨呈現某個主分頁時，補上底部長劍與底景；由 [RootPager] 呈現時兩者已在外層。 */
@Composable
internal fun WithSword(
    show: Boolean,
    selected: Screen,
    language: AppLanguage,
    onSelect: (Screen) -> Unit,
    onNewChat: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    if (!show) return content()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).farMountains(MaterialTheme.colorScheme.isNight)) {
        Box(Modifier.weight(1f).consumeWindowInsets(WindowInsets.navigationBars)) { content() }
        SwordDeck(selected, language, onNewChat, onSelect = onSelect)
    }
}

private val SwordRoots = listOf(Screen.CONVERSATIONS, Screen.CHARACTERS, Screen.LIBRARY, Screen.SETTINGS)
private val HiltWidth = 82.dp
private val TipWidth = 26.dp
private val BladeHeight = 54.dp

/**
 * 底部導覽＝橫放的長劍。四個分頁刻在劍身上，一道劍光停在目前這頁，左右滑動時跟著手指走；
 * 劍柄上的「＋」是新增對話。
 */
@Composable
internal fun SwordDeck(
    selected: Screen,
    language: AppLanguage,
    onNewChat: (() -> Unit)? = null,
    position: (() -> Float)? = null,
    onSelect: (Screen) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val steel = remember(scheme) { SwordSteel(scheme.isNight) }
    val at = position ?: { SwordRoots.indexOf(selected).coerceAtLeast(0).toFloat() }
    val hilt = remember { MutableInteractionSource() }
    val gripped by hilt.collectIsPressedAsState()
    // 握住劍柄時一道寒光由護手掃到劍尖，放手就收。
    val flash = animateFloatAsState(if (gripped) 1f else 0f, if (gripped) tween(260, easing = FastOutSlowInEasing) else snap(), label = "flash")
    Box(
        Modifier
            .fillMaxWidth()
            .background(scheme.woodShade)
            .drawBehind { drawRect(Brass, size = Size(size.width, 1.5.dp.toPx())) }
            .navigationBarsPadding()
            .padding(top = 10.dp, bottom = 9.dp)
            .height(BladeHeight),
    ) {
        Canvas(Modifier.fillMaxSize()) { drawSword(steel, at(), flash.value) }
        Row(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .width(HiltWidth - 14.dp)
                    .fillMaxHeight()
                    .then(if (onNewChat != null) Modifier.clickable(hilt, LocalIndication.current, role = Role.Button, onClick = onNewChat) else Modifier),
                contentAlignment = Alignment.Center,
            ) {
                if (onNewChat != null) Icon(
                    Icons.Default.Add, language.pick("新增對話", "新增对话"),
                    Modifier.padding(start = 10.dp).sink(hilt, 0.18f).size(27.dp), tint = Color(0xFF241812),
                )
            }
            Spacer(Modifier.width(14.dp))
            SwordRoots.forEachIndexed { index, root ->
                val on = root == selected
                Box(
                    Modifier.weight(1f).fillMaxHeight().selectable(on, role = Role.Tab) { onSelect(root) },
                    contentAlignment = Alignment.Center,
                ) {
                    // 字色隨劍光遠近漸變，只在繪製時讀取，滑動時不重組。
                    BasicText(
                        when (root) {
                            Screen.CONVERSATIONS -> language.pick("對話", "对话")
                            Screen.CHARACTERS -> language.pick("角色", "角色")
                            Screen.LIBRARY -> language.pick("資料庫", "资料库")
                            else -> language.pick("設定", "设置")
                        },
                        style = TextStyle(fontFamily = Songti, fontSize = 17.sp, lineHeight = 24.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                        maxLines = 1, softWrap = false,
                        color = { lerp(steel.ink, steel.litInk, ((1f - abs(at() - index)) * 2f - 0.5f).coerceIn(0f, 1f)) },
                    )
                }
            }
            Spacer(Modifier.width(TipWidth - 8.dp))
        }
    }
}

/** 劍身的色階：上下兩個斜面、刃口、劍光與刻字。 */
private class SwordSteel(night: Boolean) {
    val upper = if (night) Color(0xFF4A5B59) else Color(0xFFB6C3BE)
    val lower = if (night) Color(0xFF364543) else Color(0xFFA3B2AD)
    val edge = if (night) Color(0xFFA9BDB7) else Color(0xFFE9F0EC)
    val light = if (night) Color(0xFFE2ECE6) else Color(0xFFFCFEFB)
    val ink = if (night) Color(0xFFE3EAE5) else Color(0xFF1C2826)
    val litInk = if (night) Color(0xFF16201F) else Azurite
}

private fun DrawScope.drawSword(steel: SwordSteel, position: Float, flash: Float) {
    val h = size.height
    val mid = h / 2
    val from = HiltWidth.toPx()
    val tip = TipWidth.toPx()
    val thin = 5.dp.toPx()
    val blade = Path().apply {
        moveTo(from, thin); lineTo(size.width - tip - 4.dp.toPx(), thin)
        lineTo(size.width - 4.dp.toPx(), mid)
        lineTo(size.width - tip - 4.dp.toPx(), h - thin); lineTo(from, h - thin); close()
    }
    // 劍身：中脊把上下斜面分開。
    clipPath(blade) {
        drawRect(steel.upper, Offset(from, 0f), Size(size.width - from, mid))
        drawRect(steel.lower, Offset(from, mid), Size(size.width - from, mid))
        val slot = (size.width - from - tip + 8.dp.toPx()) / SwordRoots.size
        val left = from + slot * position - 10.dp.toPx()
        val width = slot + 20.dp.toPx()
        drawRect(
            Brush.horizontalGradient(0f to Color.Transparent, 0.20f to steel.light, 0.80f to steel.light, 1f to Color.Transparent, startX = left, endX = left + width),
            Offset(left, 0f), Size(width, h),
        )
        if (flash > 0f && flash < 1f) {
            val glint = 46.dp.toPx()
            val x = from - glint + (size.width - from + glint) * flash
            drawRect(Brush.horizontalGradient(listOf(Color.Transparent, steel.light.copy(alpha = 0.75f), Color.Transparent), x, x + glint), Offset(x, 0f), Size(glint, h))
        }
        drawLine(steel.edge.copy(alpha = 0.5f), Offset(size.width - tip * 1.6f, mid), Offset(size.width, mid), 1.dp.toPx())
    }
    drawPath(blade, steel.edge, style = Stroke(1.5.dp.toPx()))
    // 劍柄：纏繩的握把、劍首圓環、如意形護手。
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

/** 狀態列圖示跟著 App 自己的深淺色走；只靠系統設定時，兩者不同步就會看不見時間與電量。 */
@Composable
private fun StatusBarIcons(dark: Boolean) {
    val window = (LocalContext.current as? android.app.Activity)?.window ?: return
    SideEffect {
        val flag = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
        window.insetsController?.setSystemBarsAppearance(if (dark) 0 else flag, flag)
    }
}
