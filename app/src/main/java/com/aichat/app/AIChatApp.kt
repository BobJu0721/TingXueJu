package com.aichat.app

import kotlin.math.roundToInt
import kotlin.math.abs
import androidx.compose.ui.util.lerp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.runtime.mutableStateListOf
import androidx.activity.BackEventCompat
import androidx.activity.OnBackPressedCallback
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.OnBackPressedDispatcherOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.aichat.app.ui.theme.IceShapes
import com.aichat.app.ui.theme.IceTypography
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
    MaterialTheme(colorScheme = colors, shapes = IceShapes, typography = IceTypography) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            NavHost(
                navController = navController,
                startDestination = AppRoute.HOME,
                // 新頁像一片冰從右側推入，底下那頁跟著退後一小段。
                enterTransition = { slideInHorizontally(tween(340, easing = FastOutSlowInEasing)) { it } },
                exitTransition = { slideOutHorizontally(tween(340, easing = FastOutSlowInEasing)) { -it / 5 } },
                popEnterTransition = { slideInHorizontally(animationSpec = tween(easing = LinearEasing)) { -it / 5 } },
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
                title = { Text(language.pick("\u78ba\u8a8d\u532f\u5165", "\u786e\u8ba4\u5bfc\u5165")) },
                text = {
                    Text(language.pick(
                        "\u5c07\u532f\u5165 ${pending.document.name}\uff0c\u5171 ${pending.document.text.length} \u5b57\u3002\u6703\u4f7f\u7528 ${settings.provider.label} / ${settings.model} \u9032\u884c\u6574\u7406\uff0c\u9810\u4f30 ${pending.estimatedCalls} \u6b21 API \u547c\u53eb\u3002",
                        "\u5c06\u5bfc\u5165 ${pending.document.name}\uff0c\u5171 ${pending.document.text.length} \u5b57\u3002\u4f1a\u4f7f\u7528 ${settings.provider.label} / ${settings.model} \u8fdb\u884c\u6574\u7406\uff0c\u9884\u4f30 ${pending.estimatedCalls} \u6b21 API \u8c03\u7528\u3002",
                    ))
                },
                confirmButton = {
                    TextButton(onClick = { if (profilePendingImport != null) profilesViewModel.confirmPendingImport() else worldSetsViewModel.confirmPendingImport() }) {
                        Text(language.pick("\u78ba\u8a8d", "\u786e\u8ba4"))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { if (profilePendingImport != null) profilesViewModel.dismissPendingImport() else worldSetsViewModel.dismissPendingImport() }) {
                        Text(language.pick("\u53d6\u6d88", "\u53d6\u6d88"))
                    }
                },
            )
        }
        if (showUnsafeWarning) {
            AppDialog(
                onDismissRequest = chatViewModel::dismissUnsafeHttp,
                title = { Text(language.pick("HTTP \u9023\u7dda\u8b66\u544a", "HTTP \u8fde\u63a5\u8b66\u544a")) },
                text = { Text(language.pick("\u4f60\u6b63\u5728\u4f7f\u7528 HTTP\uff0cAPI Key \u53ef\u80fd\u88ab\u7db2\u8def\u4e2d\u9593\u4eba\u64f7\u53d6\u3002", "\u4f60\u6b63\u5728\u4f7f\u7528 HTTP\uff0cAPI Key \u53ef\u80fd\u88ab\u7f51\u7edc\u4e2d\u95f4\u4eba\u622a\u53d6\u3002")) },
                confirmButton = { TextButton(onClick = chatViewModel::confirmUnsafeHttp) { Text(language.pick("\u7e7c\u7e8c\u4f7f\u7528", "\u7ee7\u7eed\u4f7f\u7528")) } },
                dismissButton = { TextButton(onClick = chatViewModel::dismissUnsafeHttp) { Text(language.pick("\u53d6\u6d88", "\u53d6\u6d88")) } },
            )
        }
    }
    }
}
// Keep the opaque page inside each destination so it moves with push/pop transitions.
private fun NavGraphBuilder.page(route: String, content: @Composable (NavBackStackEntry) -> Unit) {
    composable(route) { entry ->
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            // 首頁與聊天頁的氛圍底要被玻璃取樣，由它們自己畫。
            if (route != AppRoute.HOME && route != AppRoute.CHAT) IceBackdrop(route)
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
    val glass = rememberGlassSource()
    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0.dp),
        bottomBar = {
            CompositionLocalProvider(LocalGlassSource provides glass) {
                RootBottomBar(selected, language, glide.position) { target ->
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
                }
            }
        },
    ) { padding ->
        // 內容鋪滿整頁、捲到膠囊底下；各頁依 LocalFloatingBarInset 在底部留白。
        Box(Modifier.fillMaxSize().glassSource(glass)) {
            IceBackdrop()
            CompositionLocalProvider(LocalFloatingBarInset provides padding.calculateBottomPadding()) {
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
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
    }
}

private val GlassTabs = listOf(Screen.CONVERSATIONS, Screen.CHARACTERS, Screen.LIBRARY, Screen.SETTINGS)

/**
 * 懸浮玻璃導覽：平時只有圖示，目前那一格展開出文字，底下一片玻璃跟著滑過去。
 * [position] 是目前翻到的位置（可帶小數）；只在排版與繪製時讀取，翻頁不觸發重組。
 */
@Composable
internal fun RootBottomBar(
    selected: Screen,
    language: AppLanguage,
    position: () -> Float = { GlassTabs.indexOf(selected).coerceAtLeast(0).toFloat() },
    onSelect: (Screen) -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary
    val slots = remember { mutableStateListOf(Offset.Zero, Offset.Zero, Offset.Zero, Offset.Zero) } // x = 左緣，y = 右緣
    val labels = listOf(language.pick("對話", "对话"), language.pick("角色", "角色"), language.pick("資料庫", "资料库"), language.pick("設定", "设置"))
    val icons = listOf(Icons.Default.Forum, Icons.Default.TheaterComedy, Icons.AutoMirrored.Filled.MenuBook, Icons.Default.Tune)
    Box(
        Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassPane(radius = 34.dp) {
            Row(
                Modifier.padding(7.dp).selectableGroup().drawBehind {
                    val at = position().coerceIn(0f, slots.lastIndex.toFloat())
                    val from = slots[at.toInt()]
                    val to = slots[minOf(at.toInt() + 1, slots.lastIndex)]
                    val part = at - at.toInt()
                    // 前緣先走、後緣後到，玻璃在途中拉長，停下時收回原形。
                    val left = lerp(from.x, to.x, part * part)
                    val right = lerp(from.y, to.y, 1f - (1f - part) * (1f - part))
                    if (right > left) drawGlassPill(primary, left, right)
                },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassTabs.forEachIndexed { index, screen ->
                    GlassTab(
                        labels[index], icons[index], selected == screen,
                        near = { (1f - abs(position() - index)).coerceIn(0f, 1f) },
                        onPlace = { left, right -> slots[index] = Offset(left, right) },
                    ) { onSelect(screen) }
                }
            }
        }
    }
}

private fun DrawScope.drawGlassPill(tint: Color, left: Float, right: Float) {
    val radius = CornerRadius(size.height / 2)
    val line = 1.dp.toPx()
    drawRoundRect(Brush.verticalGradient(listOf(tint.copy(alpha = 0.24f), tint.copy(alpha = 0.13f))), Offset(left, 0f), Size(right - left, size.height), radius)
    drawRoundRect(
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.08f))),
        Offset(left + line / 2, line / 2), Size(right - left - line, size.height - line), radius, style = Stroke(line),
    )
}

/** [near]：離這一格多近（1 = 正在這裡），文字依此展開。 */
@Composable
private fun GlassTab(label: String, icon: ImageVector, selected: Boolean, near: () -> Float, onPlace: (Float, Float) -> Unit, onClick: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    val plain = MaterialTheme.colorScheme.onSurface
    val painter = rememberVectorPainter(icon)
    Row(
        Modifier
            .height(54.dp)
            .widthIn(min = 58.dp)
            .onPlaced { onPlace(it.positionInParent().x, it.positionInParent().x + it.size.width) }
            .clip(CircleShape)
            .selectable(selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(25.dp).semantics { contentDescription = label; role = Role.Image }.drawBehind {
                with(painter) { draw(size, colorFilter = ColorFilter.tint(lerp(plain, primary, near()))) }
            },
        )
        Text(
            label,
            Modifier
                .clearAndSetSemantics { }
                .clipToBounds()
                .layout { measurable, constraints ->
                    val text = measurable.measure(constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity))
                    layout((text.width * near()).roundToInt(), text.height) { text.place(0, 0) }
                }
                .graphicsLayer { alpha = near() * near() }
                .padding(start = 9.dp, end = 3.dp),
            color = primary,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            softWrap = false,
        )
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
