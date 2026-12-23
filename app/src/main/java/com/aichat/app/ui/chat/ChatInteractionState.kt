package com.aichat.app.ui.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/** Authored message editor dialog draft; `messageId == null` means creating a new entry. */
internal data class AuthoredDraft(val messageId: String?, val name: String, val content: String)

/**
 * Shared ephemeral UI state for [com.aichat.app.ui.ChatScreen].
 * Kept above theme-specific visual frames so switching themes never clears drafts,
 * closes expanded actions, or drops rename/editor state.
 */
@Stable
internal class ChatInteractionState(initialTitle: String) {
    var actionMessageId by mutableStateOf<String?>(null)
    var renameDialogVisible by mutableStateOf(false)
    var renameText by mutableStateOf(initialTitle)
    var searchResultsMenu by mutableStateOf(false)
    var moreMenu by mutableStateOf(false)
    var creativeMenu by mutableStateOf(false)

    // Independent creative modal drafts (never overwrite normal composer input draft).
    var narrationDraft by mutableStateOf<String?>(null)
    var noteDraft by mutableStateOf<String?>(null)
    var authoredDraft by mutableStateOf<AuthoredDraft?>(null)
    var authoredEditId by mutableStateOf<String?>(null)

    // Per-message UI state lifted above theme frames so switching themes preserves edits/expansions.
    var editingMessageId by mutableStateOf<String?>(null)
    var editingMessageDraft by mutableStateOf("")
    val reasoningExpandedIds = mutableStateMapOf<String, Boolean>()
    val worldInfoExpandedIds = mutableStateMapOf<String, Boolean>()

    fun toggleActions(messageId: String) {
        actionMessageId = if (actionMessageId == messageId) null else messageId
    }

    fun clearActions() {
        actionMessageId = null
    }

    fun startEdit(messageId: String, initialContent: String) {
        editingMessageId = messageId
        editingMessageDraft = initialContent
    }

    fun clearEdit() {
        editingMessageId = null
        editingMessageDraft = ""
    }
}

@Composable
internal fun rememberChatInteractionState(
    selectedId: String?,
    conversationTitle: String,
): ChatInteractionState {
    val state = remember(selectedId) { ChatInteractionState(conversationTitle) }
    // Preserve active rename typing while updating the baseline title when switching chats.
    remember(selectedId, conversationTitle) {
        if (!state.renameDialogVisible) {
            state.renameText = conversationTitle
        }
        true
    }
    return state
}
