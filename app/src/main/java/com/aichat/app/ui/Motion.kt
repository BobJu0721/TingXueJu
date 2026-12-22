package com.aichat.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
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
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/*
 * 「冰鏡」的動態：冰面上滑行，起步輕、收尾長，帶一點點迴彈。
 * 只管外觀怎麼變化，不決定何時變化；系統關閉動畫時會直接到位。
 */

private val Glide = spring<IntOffset>(dampingRatio = 0.9f, stiffness = 300f)

/** 按住時冰面微微下陷。只在繪製時縮放，不影響排版與觸控範圍。 */
@Composable
internal fun Modifier.yieldTo(source: InteractionSource, depth: Float = 0.022f): Modifier {
    val pressed by source.collectIsPressedAsState()
    val press = animateFloatAsState(if (pressed) 1f else 0f, spring(dampingRatio = 0.7f, stiffness = 420f), label = "press")
    return graphicsLayer {
        val scale = 1f - depth * press.value
        scaleX = scale
        scaleY = scale
    }
}

/** 清單增減：新項目淡入、刪掉的淡出，其餘滑到新位置。 */
internal fun LazyItemScope.settle(): Modifier = Modifier.animateItem(tween(240, 60), Glide, tween(160))

/** 冰磚格狀清單的同一套動態。 */
internal fun LazyGridItemScope.settle(): Modifier = Modifier.animateItem(tween(240, 60), Glide, tween(160))

/** 就地展開的冰板。 */
@Composable
internal fun Unfold(visible: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) = AnimatedVisibility(
    visible,
    modifier,
    enter = expandVertically(spring(dampingRatio = 0.9f, stiffness = 380f), expandFrom = Alignment.Top) + fadeIn(tween(240, 60)),
    exit = shrinkVertically(tween(200, easing = FastOutSlowInEasing), shrinkTowards = Alignment.Top) + fadeOut(tween(120)),
) { content() }

/** 訊息的操作膠囊：一出現就佔滿高度，捲動定位才準；膠囊再從泡泡下緣浮出來。 */
@Composable
internal fun ActionsReveal(visible: Boolean, content: @Composable () -> Unit) = AnimatedVisibility(
    visible,
    enter = fadeIn(tween(200)) + slideInVertically(spring(dampingRatio = 0.8f, stiffness = 420f)) { -it / 7 },
    exit = shrinkVertically(tween(200, easing = FastOutSlowInEasing), shrinkTowards = Alignment.Top) + fadeOut(tween(110)),
) { content() }

/** 同一個位置換圖示：兩個圖示互相融過去。 */
@Composable
internal fun <T> SwapMark(target: T, content: @Composable (T) -> Unit) = AnimatedContent(
    target,
    transitionSpec = {
        (fadeIn(tween(200)) + scaleIn(tween(240, easing = FastOutSlowInEasing), initialScale = 0.7f)) togetherWith
            (fadeOut(tween(140)) + scaleOut(tween(200), targetScale = 1.25f)) using SizeTransform(clip = false)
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
