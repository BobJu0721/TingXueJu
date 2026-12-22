package com.aichat.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.ConversationEntity
import com.aichat.app.ui.theme.Hearth

/** 最近一則之後，用兩欄磚呈現的則數；再往後改用緊湊列。 */
private const val WALL_COUNT = 6

/**
 * 對話磚牆：最近一則是橘色大磚，接著兩欄磚，較舊的收成緊湊列。
 */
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

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            LargeTitleHeader(
                title = language.pick("對話", "对话"),
                countText = if (conversations.isEmpty()) null
                            else language.pick("${conversations.size} 則對話", "${conversations.size} 则对话"),
            )
        },
        bottomBar = {
            if (showBottomBar) RootBottomBar(Screen.CONVERSATIONS, language, onRootSelected, onNewChat = { newChatViewModel.beginNewChat() })
        },
    ) { padding ->
        if (conversations.isEmpty()) {
            EmptyState(
                language.pick("尚無對話記錄", "尚无对话记录"),
                language.pick("按下方的「＋」開啟新對話，或先到「角色」挑一位角色。", "按下方的「＋」开启新对话，或先到「角色」挑一位角色。"),
                Modifier.padding(padding).padding(bottom = 20.dp),
                icon = Icons.AutoMirrored.Filled.Chat,
            )
        } else {
            val latest = conversations.first()
            val wall = remember(conversations) { conversations.drop(1).take(WALL_COUNT).chunked(2) }
            val older = remember(conversations) { conversations.drop(1 + WALL_COUNT) }
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = Hearth.Edge, top = 4.dp, end = Hearth.Edge, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(Hearth.Gap),
            ) {
                item(key = latest.id) {
                    LatestTile(latest, language, { viewModel.selectConversation(latest.id) }, { pendingDelete = latest }, settle())
                }
                items(wall.size, key = { wall[it].first().id }) { rowIndex ->
                    val row = wall[rowIndex]
                    Row(settle().fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
                        row.forEachIndexed { column, conversation ->
                            WallTile(
                                conversation, wallTone(rowIndex * 2 + column), Modifier.weight(1f).fillMaxHeight(),
                                { viewModel.selectConversation(conversation.id) }, { pendingDelete = conversation },
                            )
                        }
                    }
                }
                items(older, key = { it.id }) { conversation ->
                    OlderRow(conversation, { viewModel.selectConversation(conversation.id) }, { pendingDelete = conversation }, settle())
                }
                item(key = "hint") {
                    HText(
                        language.pick("點擊開啟對話，長按刪除", "点击开启对话，长按删除"),
                        13,
                        settle().fillMaxWidth().padding(top = 4.dp),
                        weight = FontWeight.Medium,
                        align = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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

@Composable
private fun LatestTile(conversation: ConversationEntity, language: AppLanguage, onOpen: () -> Unit, onLongClick: () -> Unit, modifier: Modifier = Modifier) {
    val tone = emberTone()
    Tile(modifier.fillMaxWidth(), tone, onOpen, onLongClick, padding = PaddingValues(12.dp)) {
        Column(Modifier.padding(start = 10.dp, end = 10.dp, top = 10.dp)) {
            HText(relativeTimeLabel(conversation.updatedAt), 15, maxLines = 1)
            HText(conversation.title, 32, Modifier.padding(top = 6.dp, bottom = 30.dp), weight = FontWeight.Black, maxLines = 3)
        }
        Row(
            Modifier.fillMaxWidth().heightIn(min = 60.dp).clip(Hearth.BlockShape).background(tone.content).padding(horizontal = 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HText(language.pick("繼續", "继续"), 20, Modifier.weight(1f), weight = FontWeight.Black, color = tone.container)
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(28.dp), tint = tone.container)
        }
    }
}

@Composable
private fun WallTile(conversation: ConversationEntity, tone: Tone, modifier: Modifier, onOpen: () -> Unit, onLongClick: () -> Unit) {
    Tile(
        modifier.heightIn(min = 132.dp), tone, onOpen, onLongClick,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        HText(conversation.title, 19, weight = FontWeight.Black, line = 1.3f, maxLines = 3)
        HText(relativeTimeLabel(conversation.updatedAt), 13, Modifier.padding(top = 14.dp), weight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun OlderRow(conversation: ConversationEntity, onOpen: () -> Unit, onLongClick: () -> Unit, modifier: Modifier = Modifier) {
    Tile(modifier.fillMaxWidth(), onClick = onOpen, onLongClick = onLongClick, shape = Hearth.BlockShape, padding = PaddingValues(0.dp)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 54.dp).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HText(conversation.title, 16, Modifier.weight(1f), maxLines = 1)
            Spacer(Modifier.width(12.dp))
            HText(relativeTimeLabel(conversation.updatedAt), 13, weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}
