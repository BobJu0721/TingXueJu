package com.aichat.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.BookSerif

/** 對話列表＝目錄：最近一則是卷首，其餘以點線引到時間。 */
@Composable
internal fun ConversationsScreen(
    viewModel: ChatViewModel,
    newChatViewModel: NewChatViewModel,
    onRootSelected: (Screen) -> Unit,
    language: AppLanguage,
    showBottomBar: Boolean = true,
) = WithSpine(showBottomBar, Screen.CONVERSATIONS, language, onRootSelected) {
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
                PrimaryAction(language.pick("新增對話", "新增对话"), { newChatViewModel.beginNewChat() }, Modifier.fillMaxWidth())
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
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 24.dp)) {
                items(conversations, key = { it.id }) { conversation ->
                    val open = { viewModel.selectConversation(conversation.id) }
                    val askDelete = { pendingDelete = conversation }
                    if (conversation.id == conversations.first().id) {
                        Entry(settle(), onClick = open, onLongClick = askDelete, verticalPadding = 26) {
                            Text(
                                relativeTimeLabel(conversation.updatedAt),
                                fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary, maxLines = 1,
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                conversation.title,
                                fontFamily = BookSerif, fontSize = 28.sp, lineHeight = 42.sp, fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground, maxLines = 3, overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                language.pick("接著讀下去", "接着读下去"),
                                fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Entry(settle(), onClick = open, onLongClick = askDelete, line = false, verticalPadding = 13) {
                            LeaderRow(conversation.title, relativeTimeLabel(conversation.updatedAt))
                        }
                    }
                }
                item(key = "hint") {
                    Note(
                        language.pick("點擊開啟對話，長按刪除", "点击开启对话，长按删除"),
                        settle().padding(horizontal = PageMargin, vertical = 16.dp),
                    )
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
