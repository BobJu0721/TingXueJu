package com.aichat.app.ui

import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.*

/** 對話首頁＝任務板：最近一則佔一整塊大面板，其餘是帶編號的密集列。 */
@Composable
internal fun ConversationsScreen(
    viewModel: ChatViewModel,
    newChatViewModel: NewChatViewModel,
    onRootSelected: (Screen) -> Unit,
    language: AppLanguage,
    showBottomBar: Boolean = true,
) = WithDeck(showBottomBar, Screen.CONVERSATIONS, language, onRootSelected) {
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<ConversationEntity?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LargeTitleHeader(
                title = language.pick("對話", "对话"),
                countText = if (conversations.isEmpty()) null
                            else language.pick("${conversations.size} 則對話", "${conversations.size} 则对话"),
            )
        },
        bottomBar = {
            BottomActionBar {
                PrimaryAction(
                    language.pick("新增對話", "新增对话"), { newChatViewModel.beginNewChat() },
                    Modifier.fillMaxWidth(), icon = Icons.Default.Add,
                )
            }
        },
    ) { padding ->
        if (conversations.isEmpty()) {
            EmptyState(
                language.pick("尚無對話記錄", "尚无对话记录"),
                language.pick("按下方「新增對話」開始，\n或先到「角色」挑一位角色。", "按下方「新增对话」开始，\n或先到「角色」挑一位角色。"),
                Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = PageMargin, end = PageMargin, top = 16.dp, bottom = 24.dp),
            ) {
                itemsIndexed(conversations, key = { _, it -> it.id }) { index, conversation ->
                    val open = { viewModel.selectConversation(conversation.id) }
                    val askDelete = { pendingDelete = conversation }
                    Column(settle()) {
                        if (index == 0) LatestPanel(conversation, language, open, askDelete)
                        else BoardRow(index, conversation, open, askDelete)
                    }
                }
                item(key = "hint") {
                    Note(language.pick("點擊開啟對話，長按刪除", "点击开启对话，长按删除"), settle().padding(vertical = 16.dp))
                }
            }
        }
    }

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

@Composable
private fun LatestPanel(conversation: ConversationEntity, language: AppLanguage, onOpen: () -> Unit, onDelete: () -> Unit) {
    CutPanel(
        onClick = onOpen, onLongClick = onDelete, cut = 30.dp,
        line = MaterialTheme.colorScheme.outline,
        padding = PaddingValues(0.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(end = 40.dp), verticalAlignment = Alignment.CenterVertically) {
            Tag(language.pick("繼續", "继续"), filled = true)
            Spacer(Modifier.width(12.dp))
            MonoText(relativeTimeLabel(conversation.updatedAt))
        }
        Block(
            conversation.title, 30,
            Modifier.padding(start = 18.dp, end = 22.dp, top = 26.dp, bottom = 30.dp),
            maxLines = 3,
        )
        TickRule(lead = 88.dp)
        Spacer(Modifier.height(6.dp))
    }
    Spacer(Modifier.height(16.dp))
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BoardRow(index: Int, conversation: ConversationEntity, onOpen: () -> Unit, onDelete: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val fill by animateColorAsState(if (pressed) scheme.surfaceVariant else scheme.surfaceContainer, tween(if (pressed) 40 else 180), label = "fill")
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 3.dp)
            .height(IntrinsicSize.Min)
            .background(fill)
            .combinedClickable(source, LocalIndication.current, onClick = onOpen, onLongClick = onDelete),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(7.dp).fillMaxHeight().background(if (scheme.isNight) seedColor(conversation.id) else scheme.onBackground))
        MonoText(indexLabel(index), Modifier.padding(start = 12.dp).widthIn(min = 26.dp), size = 14)
        Spacer(Modifier.width(8.dp))
        Block(conversation.title, 16, Modifier.weight(1f).heightIn(min = 32.dp).padding(vertical = 16.dp).wrapContentHeight(), maxLines = 2)
        Spacer(Modifier.width(10.dp))
        MonoText(relativeTimeLabel(conversation.updatedAt), Modifier.padding(end = 12.dp), size = 12)
    }
}
