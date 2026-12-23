package com.aichat.app.ui.design

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.aichat.app.Screen
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.AppThemeId
import com.aichat.app.data.ConversationEntity
import com.aichat.app.data.MessageKind
import com.aichat.app.data.ProfileEntity
import com.aichat.app.data.ProfileType
import com.aichat.app.pick
import com.aichat.app.ui.chat.MenuEntryUi
import com.aichat.app.ui.chat.MessageActionPlan
import com.aichat.app.ui.chat.SettingsEntryUi

/**
 * Immutable presentation data for one message frame rendered by a theme.
 */
data class MessageVisuals(
    val messageId: String,
    val kind: MessageKind,
    val isUser: Boolean,
    val isPrivateNote: Boolean,
    val isNarration: Boolean,
    val isAuthored: Boolean,
    val authorLabel: String?,
    val characterName: String?,
    val characterSeed: String,
    val bubbleOpacity: Float,
    val highlighted: Boolean,
    val excluded: Boolean,
    val deleted: Boolean,
    val isGenerating: Boolean,
    val createdAt: Long,
    val sameSpeakerAsPrev: Boolean = false,
    val sameSpeakerAsNext: Boolean = false,
)

/**
 * Renders the outer visual frame of a single message around the shared [content] block
 * (which owns SelectionContainer, Markdown, reasoning accordion, and world info hits).
 *
 * Contract:
 * - Apply [modifier] (containing shared click / bringIntoView semantics) EXACTLY ONCE.
 * - Never wrap tall messages in outer `.clip(nonUniformRoundedShape)` paths.
 */
interface MessageFrameRenderer {
    @Composable
    fun Render(
        visuals: MessageVisuals,
        canExpandActions: Boolean,
        onToggleActions: () -> Unit,
        content: @Composable () -> Unit,
    )
}

/**
 * Renders a message's expanded action strip (primary icons/labels + More menu + version pager + metrics).
 *
 * Contract:
 * - MUST render EVERY entry in [moreEntries] in order, preserving enabled & destructive states.
 * - NEVER filter unknown action IDs or truncate with `take()`.
 */
interface MessageActionsRenderer {
    @Composable
    fun Render(
        visuals: MessageVisuals,
        language: AppLanguage,
        plan: MessageActionPlan,
        primaryEntries: List<MenuEntryUi>,
        moreEntries: List<MenuEntryUi>,
        moreExpanded: Boolean,
        onToggleMore: (Boolean) -> Unit,
        onSelectAction: (String) -> Unit,
        versionIndex: Int,
        versionCount: Int,
        onSelectPrevVersion: () -> Unit,
        onSelectNextVersion: () -> Unit,
        versionBadge: String?,
        metricsLine: String?,
    )
}

/**
 * Renders any generic action menu (e.g., creative menu, chat top-bar menu).
 *
 * Contract: render every item in [entries] in order without allow-listing or truncation.
 */
interface ActionMenuRenderer {
    @Composable
    fun Render(
        expanded: Boolean,
        entries: List<MenuEntryUi>,
        onSelect: (String) -> Unit,
        onDismiss: () -> Unit,
    )
}

object DefaultActionMenuRenderer : ActionMenuRenderer {
    @Composable
    override fun Render(
        expanded: Boolean,
        entries: List<MenuEntryUi>,
        onSelect: (String) -> Unit,
        onDismiss: () -> Unit,
    ) {
        DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
            entries.forEach { entry ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = entry.label,
                            color = if (entry.destructive) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                    },
                    enabled = entry.enabled,
                    leadingIcon = entry.icon?.let { icon: ImageVector ->
                        {
                            Icon(
                                icon,
                                contentDescription = null,
                                tint = if (entry.destructive) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                    },
                    onClick = {
                        onDismiss()
                        onSelect(entry.id)
                    },
                )
            }
        }
    }
}

/**
 * Renders the root navigation chrome around the SINGLE shared [HorizontalPager] content slot.
 */
interface RootNavigationRenderer {
    @Composable
    fun Render(
        selected: Screen,
        roots: List<Screen>,
        language: AppLanguage,
        pagerPosition: () -> Float,
        onSelect: (Screen) -> Unit,
        onNewChat: () -> Unit,
        content: @Composable (PaddingValues) -> Unit,
    )
}

/**
 * Renders the Conversations root tab body from immutable data + callbacks.
 */
interface ConversationsLayoutRenderer {
    @Composable
    fun Render(
        conversations: List<ConversationEntity>,
        language: AppLanguage,
        onNewChat: () -> Unit,
        onOpenConversation: (String) -> Unit,
        onRequestDelete: (ConversationEntity) -> Unit,
    )
}

/**
 * Renders the Characters / Personas list body from immutable data + callbacks.
 */
interface ProfilesLayoutRenderer {
    @Composable
    fun Render(
        profiles: List<ProfileEntity>,
        type: ProfileType,
        language: AppLanguage,
        onImport: () -> Unit,
        onAdd: () -> Unit,
        onEdit: (ProfileEntity) -> Unit,
        onStartChat: (String) -> Unit,
        onRequestDelete: (ProfileEntity) -> Unit,
    )
}

/**
 * Renders the Library tab body (World Sets entry + Persona list).
 */
interface LibraryLayoutRenderer {
    @Composable
    fun Render(
        personas: List<ProfileEntity>,
        language: AppLanguage,
        onOpenWorldSets: () -> Unit,
        onImportPersona: () -> Unit,
        onAddPersona: () -> Unit,
        onEditPersona: (ProfileEntity) -> Unit,
        onRequestDeletePersona: (ProfileEntity) -> Unit,
    )
}

/**
 * Renders the Settings home page from shared [SettingsEntryUi] items + language controls.
 *
 * Adding a new global settings row only requires adding it to the shared list in
 * `SettingsScreen.kt` (or injecting via `LocalSettingsExtraEntries`); all 6 themes render it.
 */
interface SettingsLayoutRenderer {
    @Composable
    fun Render(
        language: AppLanguage,
        pendingLanguage: AppLanguage,
        onSelectPendingLanguage: (AppLanguage) -> Unit,
        onApplyLanguage: () -> Unit,
        entries: List<SettingsEntryUi>,
        footerNote: String,
    )
}

/**
 * Full theme specification registered once in [ThemeRegistry].
 */
interface AppThemeSpec {
    val id: AppThemeId
    val nameTraditional: String
    val nameSimplified: String
    val descriptionTraditional: String
    val descriptionSimplified: String

    fun name(language: AppLanguage): String = language.pick(nameTraditional, nameSimplified)
    fun description(language: AppLanguage): String = language.pick(descriptionTraditional, descriptionSimplified)

    fun colorScheme(dark: Boolean): ColorScheme
    val typography: Typography
    val shapes: Shapes
    fun extras(dark: Boolean): ThemeExtras
    fun previewPalette(dark: Boolean): ThemePreviewPalette

    val rootNavigationRenderer: RootNavigationRenderer
    val messageFrameRenderer: MessageFrameRenderer
    val messageActionsRenderer: MessageActionsRenderer
    val actionMenuRenderer: ActionMenuRenderer get() = DefaultActionMenuRenderer
    val creativeMenuRenderer: ActionMenuRenderer get() = DefaultActionMenuRenderer

    val conversationsLayoutRenderer: ConversationsLayoutRenderer
    val profilesLayoutRenderer: ProfilesLayoutRenderer
    val libraryLayoutRenderer: LibraryLayoutRenderer
    val settingsLayoutRenderer: SettingsLayoutRenderer
    val chatPageRenderer: ChatPageRenderer get() = DefaultChatPageRenderer
    val pageChrome: ThemePageChrome get() = DefaultThemePageChrome

    @Composable
    fun RootBackdrop(modifier: Modifier) {
        Box(modifier)
    }

    @Composable
    fun ChatBackdrop(hasBackgroundImage: Boolean, modifier: Modifier) {
        Box(modifier)
    }

    @Composable
    fun ChatComposerFrame(
        content: @Composable () -> Unit,
    ) {
        content()
    }
}
