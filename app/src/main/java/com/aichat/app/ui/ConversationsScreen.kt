package com.aichat.app.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.*

private const val BooksPerShelf = 3

/** 對話首頁＝藏經閣的書架：最近一段故事攤開在案上，其餘是架上的線裝書。 */
@Composable
internal fun ConversationsScreen(
    viewModel: ChatViewModel,
    newChatViewModel: NewChatViewModel,
    onRootSelected: (Screen) -> Unit,
    language: AppLanguage,
    showBottomBar: Boolean = true,
) = WithSword(showBottomBar, Screen.CONVERSATIONS, language, onRootSelected, onNewChat = { newChatViewModel.beginNewChat() }) {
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
    ) { padding ->
        if (conversations.isEmpty()) {
            EmptyState(
                language.pick("尚無對話記錄", "尚无对话记录"),
                language.pick("按左下角劍柄上的「＋」開始，\n或先到「角色」挑一位角色。", "按左下角剑柄上的「＋」开始，\n或先到「角色」挑一位角色。"),
                Modifier.padding(padding),
            )
        } else {
            val shelves = remember(conversations) { conversations.drop(1).chunked(BooksPerShelf) }
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
            ) {
                item(key = "open-book") {
                    val latest = conversations.first()
                    OpenBook(settle(), latest, language, { viewModel.selectConversation(latest.id) }, { pendingDelete = latest })
                }
                itemsIndexed(shelves, key = { index, _ -> "shelf$index" }) { _, books ->
                    Shelf(settle(), books, { viewModel.selectConversation(it.id) }, { pendingDelete = it })
                }
                item(key = "hint") {
                    Note(language.pick("點擊開啟對話，長按刪除", "点击开启对话，长按删除"), settle().padding(horizontal = PageMargin, vertical = 16.dp))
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

/** 攤開的書：右頁是直排書名，左頁是時間與「繼續」。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OpenBook(modifier: Modifier, conversation: ConversationEntity, language: AppLanguage, onOpen: () -> Unit, onDelete: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val cloth = clothColor(conversation.id)
    val source = remember { MutableInteractionSource() }
    Row(
        modifier
            .padding(horizontal = PageMargin)
            .padding(bottom = 22.dp)
            .fillMaxWidth()
            .sink(source, 0.018f)
            .drawBehind {
                val rim = 6.dp.toPx()
                drawRect(cloth, Offset(0f, rim), Size(size.width, size.height))
                val page = Size(size.width - rim * 2, size.height - rim)
                drawRect(scheme.paper, Offset(rim, 0f), page)
                // 書溝的陰影與朱絲欄。
                val fold = 22.dp.toPx()
                val mid = size.width / 2
                val shade = Color.Black.copy(alpha = 0.20f)
                drawRect(Brush.horizontalGradient(listOf(Color.Transparent, shade), mid - fold, mid), Offset(mid - fold, 0f), Size(fold, page.height))
                drawRect(Brush.horizontalGradient(listOf(shade, Color.Transparent), mid, mid + fold), Offset(mid, 0f), Size(fold, page.height))
                val rule = scheme.paperLine
                val hair = 1.dp.toPx()
                val inset = 12.dp.toPx()
                listOf(rim + inset to mid - inset, mid + inset to size.width - rim - inset).forEach { (from, to) ->
                    drawRect(rule, Offset(from, inset), Size(to - from, page.height - inset * 2), style = androidx.compose.ui.graphics.drawscope.Stroke(hair * 1.5f))
                }
            }
            .combinedClickable(source, LocalIndication.current, onClick = onOpen, onLongClick = onDelete)
            .padding(horizontal = 6.dp)
            .heightIn(min = 206.dp)
            .height(IntrinsicSize.Min),
    ) {
        Column(
            Modifier.weight(1f).fillMaxHeight().padding(start = 26.dp, end = 22.dp, top = 26.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Annot(relativeTimeLabel(conversation.updatedAt), size = 15, color = PaperInkSoft, maxLines = 2)
            Block(
                language.pick("繼續", "继续"), 17,
                Modifier.background(SealRed).padding(horizontal = 14.dp, vertical = 7.dp), color = OnCloth,
            )
        }
        Box(Modifier.weight(1f).fillMaxHeight().padding(start = 18.dp, end = 26.dp, top = 24.dp, bottom = 24.dp), contentAlignment = Alignment.TopEnd) {
            if (fitsVertical(conversation.title)) VerticalText(conversation.title, 25, 5, 3, color = PaperInk)
            else Block(conversation.title, 22, Modifier.fillMaxWidth(), color = PaperInk, maxLines = 5)
        }
    }
}

/** 一層書架：至多三本書站在木層板上，日期寫在層板的標條裡。 */
@Composable
private fun Shelf(modifier: Modifier, books: List<ConversationEntity>, onOpen: (ConversationEntity) -> Unit, onDelete: (ConversationEntity) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().padding(bottom = 20.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = PageMargin + 4.dp).height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 少了一本，後面的依序往前補；每個位置各自換書，書架本身不動。
            repeat(BooksPerShelf) { slot ->
                SwapMark(books.getOrNull(slot), Modifier.weight(1f).fillMaxHeight(), key = { it?.id }) { book ->
                    if (book == null) Spacer(Modifier.fillMaxWidth())
                    else Volume(book, Modifier.fillMaxWidth(), { onOpen(book) }, { onDelete(book) })
                }
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(scheme.wood)
                    drawRect(Color.White.copy(alpha = 0.14f), size = Size(size.width, 1.5.dp.toPx()))
                    drawRect(scheme.woodShade, Offset(0f, size.height - 5.dp.toPx()), Size(size.width, 5.dp.toPx()))
                }
                .padding(start = PageMargin + 4.dp, end = PageMargin + 4.dp, top = 4.dp, bottom = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            books.forEach {
                Text(
                    relativeTimeLabel(it.updatedAt), Modifier.weight(1f), color = OnCloth, fontFamily = Songti,
                    style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, maxLines = 1,
                )
            }
            repeat(BooksPerShelf - books.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Volume(conversation: ConversationEntity, modifier: Modifier, onOpen: () -> Unit, onDelete: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier
            .fillMaxHeight()
            .pulled(source)
            .heightIn(min = 158.dp)
            .boundCover(clothColor(conversation.id), MaterialTheme.colorScheme.paper)
            .combinedClickable(source, LocalIndication.current, onClick = onOpen, onLongClick = onDelete)
            .padding(start = 19.dp, end = 9.dp, top = 9.dp, bottom = 12.dp),
        contentAlignment = Alignment.TopEnd,
    ) { BookTitleSlip(conversation.title, 16, 6, 2) }
}
