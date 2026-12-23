package com.aichat.app.ui.chat

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.SoftwareKeyboardController
import com.aichat.app.ChatSearchState
import com.aichat.app.data.BranchLocation
import com.aichat.app.data.MessageEntity
import com.aichat.app.data.RouteSnapshot
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.yield

internal fun LazyListState.isNearBottom(bottomAnchorIndex: Int): Boolean {
    val last = layoutInfo.visibleItemsInfo.lastOrNull() ?: return true
    return last.index >= bottomAnchorIndex - 1 &&
        last.offset + last.size <= layoutInfo.viewportEndOffset + 120
}

@Stable
internal class ChatScrollAnchorState(
    lastOpenedId: String? = null,
    autoFollow: Boolean = true,
    branchPaused: Boolean = false,
    anchorId: String? = null,
    anchorVersion: String? = null,
    anchorBranch: String? = null,
    anchorIndex: Int = 0,
    anchorOffset: Int = 0,
    consumedSearchLocation: Long = 0L,
) {
    var lastOpenedId by mutableStateOf(lastOpenedId)
    var autoFollow by mutableStateOf(autoFollow)
    var branchPaused by mutableStateOf(branchPaused)
    var anchorId by mutableStateOf(anchorId)
    var anchorVersion by mutableStateOf(anchorVersion)
    var anchorBranch by mutableStateOf(anchorBranch)
    var anchorIndex by mutableIntStateOf(anchorIndex)
    var anchorOffset by mutableIntStateOf(anchorOffset)
    var consumedSearchLocation by mutableLongStateOf(consumedSearchLocation)
    var restored by mutableStateOf(false)
    var showScrollToBottom by mutableStateOf(false)
}

/**
 * Shared scroll, search-locate, branch-locate, and IME-follow effects preserving exact v1.19 semantics.
 */
@Composable
internal fun ChatScrollEffects(
    selectedId: String?,
    routeSnapshot: RouteSnapshot,
    messages: List<MessageEntity>,
    listState: LazyListState,
    bottomAnchorIndex: Int,
    searchActive: Boolean,
    searchState: ChatSearchState,
    searchFocus: FocusRequester,
    keyboard: SoftwareKeyboardController?,
    imeBottom: Int,
    branchLocation: BranchLocation?,
    scrollTarget: String?,
    anchorState: ChatScrollAnchorState,
    onConsumeBranchLocation: (String) -> Unit,
    onConsumeScrollToMessage: () -> Unit,
) {
    LaunchedEffect(searchActive) {
        if (searchActive) {
            anchorState.autoFollow = false
            // AnimatedVisibility attaches the field after the first frame.
            yield()
            runCatching { searchFocus.requestFocus() }
            keyboard?.show()
        }
    }
    LaunchedEffect(listState, messages, searchActive, anchorState.restored) {
        snapshotFlow {
            Triple(
                listState.firstVisibleItemIndex,
                listState.firstVisibleItemScrollOffset,
                listState.isScrollInProgress,
            )
        }.collect { (index, offset, _) ->
            if (anchorState.restored) {
                anchorState.anchorId = messages.getOrNull(index)?.id
                anchorState.anchorVersion = messages.getOrNull(index)?.currentVersionId
                anchorState.anchorBranch = routeSnapshot.branchId
                anchorState.anchorIndex = index
                anchorState.anchorOffset = offset
                if (!searchActive && branchLocation == null && !anchorState.branchPaused) {
                    anchorState.autoFollow = listState.isNearBottom(bottomAnchorIndex)
                }
            }
        }
    }
    LaunchedEffect(listState, messages.size) {
        snapshotFlow { messages.isNotEmpty() && !listState.isNearBottom(bottomAnchorIndex) }
            .distinctUntilChanged()
            .collect { anchorState.showScrollToBottom = it }
    }
    LaunchedEffect(selectedId, messages.size) {
        if (branchLocation == null && !anchorState.restored && selectedId != null &&
            routeSnapshot.conversationId == selectedId && messages.isNotEmpty()
        ) {
            if (selectedId == anchorState.lastOpenedId && !anchorState.autoFollow) {
                val index = messages.indexOfFirst { it.id == anchorState.anchorId }.takeIf { it >= 0 }
                    ?: anchorState.anchorIndex.coerceIn(0, messages.lastIndex)
                val offset = if (messages.getOrNull(index)?.currentVersionId == anchorState.anchorVersion &&
                    anchorState.anchorBranch == routeSnapshot.branchId
                ) {
                    anchorState.anchorOffset
                } else {
                    0
                }
                listState.scrollToItem(index, offset)
            } else if (!searchActive) {
                listState.scrollToItem(bottomAnchorIndex)
                anchorState.autoFollow = true
            }
            anchorState.lastOpenedId = selectedId
            anchorState.restored = true
        }
    }
    LaunchedEffect(messages.lastOrNull()?.id, messages.lastOrNull()?.content, anchorState.autoFollow) {
        if (branchLocation == null && anchorState.restored && messages.isNotEmpty() &&
            anchorState.autoFollow && !searchActive
        ) {
            listState.scrollToItem(bottomAnchorIndex)
        }
    }
    LaunchedEffect(imeBottom) {
        if (branchLocation == null && anchorState.restored && anchorState.autoFollow &&
            imeBottom > 0 && messages.isNotEmpty() && !searchActive
        ) {
            yield()
            listState.scrollToItem(bottomAnchorIndex)
        }
    }
    LaunchedEffect(searchState.locating, searchActive) {
        if (!searchActive || searchState.locating <= anchorState.consumedSearchLocation) return@LaunchedEffect
        anchorState.consumedSearchLocation = searchState.locating
        val id = searchState.currentHit?.messageId ?: return@LaunchedEffect
        val index = messages.indexOfFirst { it.id == id }
        if (index >= 0) {
            anchorState.autoFollow = false
            listState.animateScrollToItem(index)
        }
    }
    // 切換版本或編輯後定位在被切換的訊息，不要跳到很遠的尾端。
    LaunchedEffect(branchLocation, routeSnapshot) {
        val location = branchLocation ?: return@LaunchedEffect
        if (location.conversationId != selectedId || routeSnapshot.conversationId != location.conversationId ||
            routeSnapshot.branchId != location.branchId
        ) return@LaunchedEffect
        anchorState.autoFollow = false
        anchorState.branchPaused = true
        val index = messages.indexOfFirst { it.id == location.messageId }.coerceAtLeast(0)
        listState.scrollToItem(index)
        anchorState.restored = true
        anchorState.lastOpenedId = selectedId
        onConsumeBranchLocation(location.requestId)
    }
    LaunchedEffect(scrollTarget, messages) {
        if (branchLocation != null) return@LaunchedEffect
        val id = scrollTarget ?: return@LaunchedEffect
        val index = messages.indexOfFirst { it.id == id }
        if (index >= 0) {
            anchorState.autoFollow = false
            listState.animateScrollToItem(index)
        }
        onConsumeScrollToMessage()
    }
}

@Composable
internal fun rememberChatScrollAnchorState(selectedId: String?): ChatScrollAnchorState {
    val saver = listSaver<ChatScrollAnchorState, Any?>(
        save = {
            listOf(
                it.lastOpenedId,
                it.autoFollow,
                it.branchPaused,
                it.anchorId,
                it.anchorVersion,
                it.anchorBranch,
                it.anchorIndex,
                it.anchorOffset,
                it.consumedSearchLocation,
            )
        },
        restore = { saved ->
            ChatScrollAnchorState(
                lastOpenedId = saved.getOrNull(0) as? String,
                autoFollow = saved.getOrNull(1) as? Boolean ?: true,
                branchPaused = saved.getOrNull(2) as? Boolean ?: false,
                anchorId = saved.getOrNull(3) as? String,
                anchorVersion = saved.getOrNull(4) as? String,
                anchorBranch = saved.getOrNull(5) as? String,
                anchorIndex = (saved.getOrNull(6) as? Number)?.toInt() ?: 0,
                anchorOffset = (saved.getOrNull(7) as? Number)?.toInt() ?: 0,
                consumedSearchLocation = (saved.getOrNull(8) as? Number)?.toLong() ?: 0L,
            )
        },
    )
    return rememberSaveable(selectedId, saver = saver) { ChatScrollAnchorState() }
}
