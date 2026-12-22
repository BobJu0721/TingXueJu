package com.aichat.app.ui

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.ConversationEntity

/** 首頁海報的張數；其餘對話放在下方列表。 */
private const val POSTER_COUNT = 4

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
    val inset = LocalFloatingBarInset.current

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            LargeTitleHeader(
                title = language.pick("對話", "对话"),
                countText = if (conversations.isEmpty()) null
                            else language.pick("${conversations.size} 則對話", "${conversations.size} 则对话"),
            )
        },
        floatingActionButton = {
            FloatingAdd(language.pick("新增對話", "新增对话"), Modifier.padding(bottom = inset, end = 4.dp)) { newChatViewModel.beginNewChat() }
        },
        bottomBar = { if (showBottomBar) RootBottomBar(Screen.CONVERSATIONS, language, onSelect = onRootSelected) },
    ) { padding ->
        if (conversations.isEmpty()) {
            EmptyState(
                language.pick("尚無對話記錄", "尚无对话记录"),
                language.pick("點右下角「＋」開啟新對話，\n或先到「角色」挑一位角色。", "点右下角「＋」开启新对话，\n或先到「角色」挑一位角色。"),
                Modifier.padding(padding).padding(bottom = inset),
                icon = Icons.Default.AcUnit,
            )
        } else {
            val recent = conversations.take(POSTER_COUNT)
            val others = conversations.drop(POSTER_COUNT)
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(top = 4.dp, bottom = inset + 84.dp),
            ) {
                item(key = "posters") {
                    val pager = rememberPagerState { recent.size }
                    HorizontalPager(
                        state = pager,
                        contentPadding = PaddingValues(start = 20.dp, end = if (recent.size > 1) 84.dp else 20.dp),
                        pageSpacing = 14.dp,
                        key = { recent.getOrNull(it)?.id ?: it },
                    ) { page ->
                        recent.getOrNull(page)?.let { conversation ->
                            ConversationPoster(conversation, { page - pager.currentPage - pager.currentPageOffsetFraction }, { viewModel.selectConversation(conversation.id) }) { pendingDelete = conversation }
                        }
                    }
                }
                if (others.isNotEmpty()) item(key = "others-title") {
                    Box(settle().padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 8.dp)) { SectionTitle(language.pick("更早的對話", "更早的对话")) }
                }
                itemsIndexed(others, key = { _, it -> it.id }) { index, conversation ->
                    ItemCard(
                        settle().padding(start = 20.dp, end = 20.dp, bottom = 3.dp),
                        onClick = { viewModel.selectConversation(conversation.id) },
                        onLongClick = { pendingDelete = conversation },
                        shape = stackedShape(index, others.size),
                    ) {
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AvatarCircle(conversation.title, conversation.id, size = 46.dp)
                            Text(
                                conversation.title,
                                Modifier.weight(1f).padding(horizontal = 14.dp),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                relativeTimeLabel(conversation.updatedAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
                item(key = "hint") {
                    Text(
                        language.pick("點擊開啟對話，長按刪除", "点击开启对话，长按删除"),
                        settle().fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 18.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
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
private fun ConversationPoster(conversation: ConversationEntity, drift: () -> Float, onClick: () -> Unit, onLongClick: () -> Unit) {
    val shape = RoundedCornerShape(32.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .height(336.dp)
            .posterClickable(shape, onClick, onLongClick)
            .iceSurface(conversation.id)
            .border(1.dp, Color.White.copy(alpha = 0.32f), shape),
    ) {
        Text(
            monogram(conversation.title),
            Modifier.align(Alignment.TopStart).graphicsLayer { translationX = drift().coerceIn(-1f, 1f) * 56.dp.toPx() }.padding(start = 24.dp, top = 18.dp).clearAndSetSemantics { },
            color = Color.White.copy(alpha = 0.88f),
            fontSize = 104.sp,
            lineHeight = 124.sp,
            fontWeight = FontWeight.Thin,
        )
        Column(Modifier.align(Alignment.BottomStart).padding(24.dp)) {
            Text(
                conversation.title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                relativeTimeLabel(conversation.updatedAt),
                Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.86f),
                maxLines = 1,
            )
        }
    }
}
