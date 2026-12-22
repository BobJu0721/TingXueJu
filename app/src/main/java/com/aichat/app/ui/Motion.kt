package com.aichat.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aichat.app.ui.theme.mark
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/*
 * 「霓虹」的動態：短、硬、不回彈。內容由一條掃描線刷出來，按鍵按下就到底。
 * 只管外觀怎麼變化，不決定何時變化；系統關閉動畫時會直接到位。
 */

/** 硬鍵行程：按下立刻往右下沉，放開彈回。只在繪製時位移，不影響排版與觸控範圍。 */
@Composable
internal fun Modifier.keyTravel(source: InteractionSource): Modifier {
    val pressed by source.collectIsPressedAsState()
    val travel = animateFloatAsState(if (pressed) 1f else 0f, tween(if (pressed) 40 else 110, easing = LinearOutSlowInEasing), label = "travel")
    return graphicsLayer {
        translationX = 1.5.dp.toPx() * travel.value
        translationY = 2.5.dp.toPx() * travel.value
    }
}

private val Shift = tween<IntOffset>(170, easing = LinearOutSlowInEasing)

/** 清單增減：刪掉的瞬間熄滅，其餘快速補位。 */
internal fun LazyItemScope.settle(): Modifier = Modifier.animateItem(tween(110), Shift, tween(80))

internal fun LazyGridItemScope.settle(): Modifier = Modifier.animateItem(tween(110), Shift, tween(80))

/** 掃描線由上往下刷，刷過的地方才亮。線只在途中出現，停下就消失。 */
@Composable
private fun AnimatedVisibilityScope.scan(line: Color, millis: Int): Modifier {
    val swept = transition.animateFloat(
        transitionSpec = { if (targetState == EnterExitState.Visible) tween(millis, easing = LinearEasing) else snap(millis) },
        label = "scan",
    ) { if (it == EnterExitState.Visible) 1f else 0f }
    return Modifier.drawWithContent {
        val at = swept.value
        if (at >= 1f || transition.targetState != EnterExitState.Visible) return@drawWithContent drawContent()
        val y = size.height * at
        clipRect(bottom = y) { this@drawWithContent.drawContent() }
        val stroke = 2.dp.toPx()
        drawRect(line.copy(alpha = 0.16f), Offset(0f, (y - 14.dp.toPx()).coerceAtLeast(0f)), Size(size.width, minOf(y, 14.dp.toPx())))
        drawRect(line, Offset(0f, y - stroke), Size(size.width, stroke))
    }
}

/** 就地展開的區塊：位置讓開的同時由掃描線刷出內容。 */
@Composable
internal fun Unfold(visible: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val line = MaterialTheme.colorScheme.mark
    AnimatedVisibility(
        visible,
        modifier,
        enter = expandVertically(tween(130, easing = LinearOutSlowInEasing), expandFrom = Alignment.Top),
        exit = shrinkVertically(tween(110, easing = LinearEasing), shrinkTowards = Alignment.Top) + fadeOut(tween(70)),
    ) { Box(scan(line, 200)) { content() } }
}

/** 訊息的操作列：一出現就佔滿高度，捲動定位才準；內容由掃描線刷出來。 */
@Composable
internal fun ActionsReveal(visible: Boolean, content: @Composable () -> Unit) {
    val line = MaterialTheme.colorScheme.mark
    AnimatedVisibility(
        visible,
        enter = fadeIn(tween(50)),
        exit = shrinkVertically(tween(110, easing = LinearEasing), shrinkTowards = Alignment.Top) + fadeOut(tween(70)),
    ) { Box(scan(line, 170)) { content() } }
}

/** 同一個位置換圖示或數字：像翻頁鐘一樣整格往上推。 */
@Composable
internal fun <T> SwapMark(target: T, modifier: Modifier = Modifier, content: @Composable (T) -> Unit) = AnimatedContent(
    target,
    modifier.clipToBounds(),
    transitionSpec = {
        (slideInVertically(tween(120, easing = LinearOutSlowInEasing)) { it } + fadeIn(tween(60))) togetherWith
            (slideOutVertically(tween(120, easing = LinearOutSlowInEasing)) { -it } + fadeOut(tween(90))) using SizeTransform(clip = false)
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
