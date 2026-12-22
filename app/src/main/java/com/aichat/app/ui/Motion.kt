package com.aichat.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/*
 * 「爐邊」的動態：像在推真的磚。按下會沉、放開會彈回，換位置時俐落地滑過去。
 * 只管外觀怎麼變化，不決定何時變化；系統關閉動畫時會直接到位。
 */

/** 按住時磚往下沉一點，放開彈回。只在繪製時縮放，不影響排版與觸控範圍。 */
@Composable
internal fun Modifier.sink(source: InteractionSource, depth: Float = 0.035f): Modifier {
    val pressed by source.collectIsPressedAsState()
    val press = animateFloatAsState(if (pressed) 1f else 0f, spring(dampingRatio = 0.5f, stiffness = 900f), label = "sink")
    return graphicsLayer {
        val scale = 1f - depth * press.value
        scaleX = scale
        scaleY = scale
    }
}

/** 磚牆增減：新磚淡入、刪掉的淡出，其餘滑到新位置。 */
internal fun LazyItemScope.settle(): Modifier = Modifier.animateItem(
    fadeInSpec = tween(180),
    placementSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
    fadeOutSpec = tween(120),
)

/** 就地展開的磚。 */
@Composable
internal fun Unfold(visible: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) = AnimatedVisibility(
    visible,
    modifier,
    enter = expandVertically(tween(220, easing = FastOutSlowInEasing), expandFrom = Alignment.Top) + fadeIn(tween(160, 40)),
    exit = shrinkVertically(tween(160, easing = FastOutSlowInEasing), shrinkTowards = Alignment.Top) + fadeOut(tween(100)),
) { content() }

/** 訊息的操作磚：一出現就佔滿高度，捲動定位才準；磚再從泡泡底下推出來。 */
@Composable
internal fun ActionsReveal(visible: Boolean, content: @Composable () -> Unit) = AnimatedVisibility(
    visible,
    enter = fadeIn(tween(120)) + slideInVertically(tween(200, easing = LinearOutSlowInEasing)) { -it / 5 },
    exit = shrinkVertically(tween(160, easing = FastOutSlowInEasing), shrinkTowards = Alignment.Top) + fadeOut(tween(90)),
) { content() }

/** 同一個位置換圖示或數字：舊的縮掉，新的彈出來。 */
@Composable
internal fun <T> SwapMark(target: T, content: @Composable (T) -> Unit) = AnimatedContent(
    target,
    transitionSpec = {
        (fadeIn(tween(120)) + scaleIn(spring(dampingRatio = 0.55f, stiffness = 700f), initialScale = 0.5f)) togetherWith
            (fadeOut(tween(80)) + scaleOut(tween(100), targetScale = 0.6f)) using SizeTransform(clip = false)
    },
    contentAlignment = Alignment.Center,
    label = "mark",
) { content(it) }

/** 空白提示晚一點才淡入：資料多半一眨眼就讀到，不先閃一下「還沒有」。 */
@Composable
internal fun Modifier.appearLate(): Modifier {
    val shown = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(280) // 真的等，不寫進 tween：系統關閉動畫時 tween 的延遲會一起歸零
        shown.animateTo(1f, tween(200))
    }
    return graphicsLayer { alpha = shown.value }
}

/**
 * 分頁指示的位置。手指拖著翻頁時緊跟頁面；點選較遠的分頁時頁面會直接跳到鄰頁再滑入，
 * 指示則自己一路掃過去，不跟著瞬移。
 */
internal class TabGlide(private val pager: PagerState) {
    private val sweep = Animatable(0f)
    private var turn = 0
    var sweeping by mutableStateOf(false)
        private set
    val position: () -> Float = { if (sweeping) sweep.value else pager.currentPage + pager.currentPageOffsetFraction }

    suspend fun follow(target: Int, scroll: suspend () -> Unit) {
        val mine = ++turn
        sweep.snapTo(position())
        sweeping = true
        try {
            coroutineScope {
                launch { sweep.animateTo(target.toFloat(), tween(300, easing = FastOutSlowInEasing)) }
                scroll()
            }
        } finally {
            // 連點時由最後一次點選收尾。
            if (mine == turn) sweeping = false
        }
    }
}
