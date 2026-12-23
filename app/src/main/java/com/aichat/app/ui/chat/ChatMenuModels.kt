package com.aichat.app.ui.chat

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.graphics.vector.ImageVector
import com.aichat.app.Screen
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.MessageKind
import com.aichat.app.pick

/**
 * Presentation model for one menu / action item rendered by any theme.
 *
 * Themes MUST render every entry in order without allow-listing unknown IDs or truncating
 * with `take(n)`. If an item has no theme-specific icon, render plain text / generic icon.
 */
data class MenuEntryUi(
    val id: String,
    val label: String,
    val shortLabel: String = label,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
    val destructive: Boolean = false,
    val subtitle: String? = null,
)

/**
 * Immutable context passed to the optional test-only message menu decorator so
 * parity tests (section 9.2) can inspect exact target metadata without modifying themes.
 */
data class MessageActionContext(
    val conversationId: String,
    val branchId: String,
    val messageId: String,
    val versionId: String,
    val kind: MessageKind,
    val role: String,
    val excluded: Boolean,
    val historyActionsEnabled: Boolean,
)

/**
 * Decorator hook for injecting test actions (e.g., `test.pin`) into the shared "More" menu.
 * Production default is the identity function.
 */
typealias MessageMoreMenuDecorator = (
    context: MessageActionContext,
    entries: List<MenuEntryUi>,
) -> List<MenuEntryUi>

/**
 * Callback invoked when a decorated / injected menu action is selected.
 */
typealias MessageExtraActionHandler = (
    actionId: String,
    context: MessageActionContext,
) -> Unit

/**
 * One entry on the shared Settings home page. Themes may style rows differently,
 * but all entries come from this single list.
 */
data class SettingsEntryUi(
    val id: String,
    val section: String,
    val title: String,
    val subtitle: String? = null,
    val icon: ImageVector,
    val badge: String? = null,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

typealias SettingsExtraEntriesProvider = (language: AppLanguage) -> List<SettingsEntryUi>

/** Stable action identifiers used across all six themes. */
object ChatActionIds {
    const val COPY = "message.copy"
    const val EDIT = "message.edit"
    const val REFRESH = "message.refresh"
    const val CONTINUE = "message.continue"
    const val TOGGLE_EXCLUDED = "message.toggle_excluded"
    const val DELETE = "message.delete"

    const val SEARCH = "chat.search"
    const val STORY = "chat.story"
    const val BRANCHES = "chat.branches"
    const val MEMORY = "chat.memory"
    const val REPLY_SETTINGS = "chat.reply_settings"
    const val APPEARANCE = "chat.appearance"

    const val COMPOSE_NARRATION = "compose.narration"
    const val COMPOSE_AUTHORED = "compose.authored"
    const val COMPOSE_PRIVATE_NOTE = "compose.private_note"
    const val COMPOSE_DRAFT_REPLY = "compose.draft_reply"
}

data class ChatHeaderAction(
    val id: String,
    val screen: Screen?,
    val label: String,
    val icon: ImageVector,
)

/** Shared chat top-bar menu entries: search + all five per-chat settings pages. */
internal fun chatHeaderActions(language: AppLanguage): List<ChatHeaderAction> = listOf(
    ChatHeaderAction(
        id = ChatActionIds.SEARCH,
        screen = null,
        label = language.pick("搜尋對話", "搜索对话"),
        icon = Icons.Default.Search,
    ),
    ChatHeaderAction(
        id = ChatActionIds.STORY,
        screen = Screen.CHAT_STORY,
        label = language.pick("劇情設定", "剧情设置"),
        icon = Icons.Default.AutoStories,
    ),
    ChatHeaderAction(
        id = ChatActionIds.BRANCHES,
        screen = Screen.CHAT_BRANCHES,
        label = language.pick("對話分支", "对话分支"),
        icon = Icons.Default.AccountTree,
    ),
    ChatHeaderAction(
        id = ChatActionIds.MEMORY,
        screen = Screen.CHAT_MEMORY,
        label = language.pick("對話記憶", "对话记忆"),
        icon = Icons.Default.History,
    ),
    ChatHeaderAction(
        id = ChatActionIds.REPLY_SETTINGS,
        screen = Screen.CHAT_REPLY_SETTINGS,
        label = language.pick("回覆設定", "回复设置"),
        icon = Icons.Default.Tune,
    ),
    ChatHeaderAction(
        id = ChatActionIds.APPEARANCE,
        screen = Screen.CHAT_APPEARANCE,
        label = language.pick("外觀設定", "外观设置"),
        icon = Icons.Default.Image,
    ),
)

/** Shared creative menu entries rendered by any theme's composer chrome. */
internal fun chatCreativeMenuEntries(language: AppLanguage): List<MenuEntryUi> = listOf(
    MenuEntryUi(
        id = ChatActionIds.COMPOSE_NARRATION,
        label = language.pick("旁白", "旁白"),
        shortLabel = language.pick("旁白", "旁白"),
        icon = Icons.AutoMirrored.Filled.Notes,
        subtitle = language.pick("插入場景描寫與動作，不觸發 AI 回覆", "插入场景描写与动作，不触发 AI 回复"),
    ),
    MenuEntryUi(
        id = ChatActionIds.COMPOSE_AUTHORED,
        label = language.pick("指定角色台詞", "指定角色台词"),
        shortLabel = language.pick("台詞", "台词"),
        icon = Icons.Default.RecordVoiceOver,
        subtitle = language.pick("替任一角色寫一句台詞並署名", "替任一角色写一句台词并署名"),
    ),
    MenuEntryUi(
        id = ChatActionIds.COMPOSE_PRIVATE_NOTE,
        label = language.pick("私人註記", "私人注记"),
        shortLabel = language.pick("註記", "注记"),
        icon = Icons.Default.Lock,
        subtitle = language.pick("只留給自己看，不送給 AI", "只留给自己看，不送给 AI"),
    ),
    MenuEntryUi(
        id = ChatActionIds.COMPOSE_DRAFT_REPLY,
        label = language.pick("幫我擬回覆", "帮我拟回复"),
        shortLabel = language.pick("擬答", "拟答"),
        icon = Icons.Default.EditNote,
        subtitle = language.pick("由 AI 代擬幾個候選回覆", "由 AI 代拟几个候选回复"),
    ),
)
