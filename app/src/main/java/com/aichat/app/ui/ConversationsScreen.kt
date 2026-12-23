package com.aichat.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.ChatViewModel
import com.aichat.app.NewChatViewModel
import com.aichat.app.Screen
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.ConversationEntity
import com.aichat.app.pick
import com.aichat.app.ui.design.LocalAppTheme

@Composable
internal fun ConversationsScreen(
    viewModel: ChatViewModel,
    newChatViewModel: NewChatViewModel,
    onRootSelected: (Screen) -> Unit,
    language: AppLanguage,
    showBottomBar: Boolean = true,
) {
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<ConversationEntity?>(null) }
    val theme = LocalAppTheme.current

    theme.conversationsLayoutRenderer.Render(
        conversations = conversations,
        language = language,
        onNewChat = { newChatViewModel.beginNewChat() },
        onOpenConversation = { id -> viewModel.selectConversation(id) },
        onRequestDelete = { pendingDelete = it },
    )

    pendingDelete?.let { conversation ->
        DeleteConfirmDialog(
            title = language.pick("刪除對話", "删除对话"),
            message = conversation.title,
            language = language,
            onConfirm = {
                viewModel.deleteConversation(conversation)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}
