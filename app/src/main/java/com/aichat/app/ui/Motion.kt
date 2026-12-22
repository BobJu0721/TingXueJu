package com.aichat.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/*
 * 「雪箋」的動態：像翻紙，慢進慢停，不彈跳。
 * 只管外觀怎麼變化，不決定何時變化；系統關閉動畫時會直接到位。
 */

/** 清單項目新增淡入、刪除淡出，其餘項目滑到新位置。 */
internal fun LazyItemScope.settle(): Modifier =
    Modifier.animateItem(
        fadeInSpec = tween(220, delayMillis = 60),
        placementSpec = tween(260, easing = FastOutSlowInEasing),
        fadeOutSpec = tween(140),
    )

/** 就地展開的段落：由上往下攤開。 */
@Composable
internal fun Unfold(visible: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) = AnimatedVisibility(
    visible,
    modifier,
    enter = expandVertically(tween(240, easing = FastOutSlowInEasing), expandFrom = Alignment.Top) + fadeIn(tween(200, 40)),
    exit = shrinkVertically(tween(180, easing = FastOutSlowInEasing), shrinkTowards = Alignment.Top) + fadeOut(tween(110)),
) { content() }

/** 訊息的操作列：一出現就佔滿高度，捲動定位才準；內容再從正文底下浮出來。 */
@Composable
internal fun ActionsReveal(visible: Boolean, content: @Composable () -> Unit) = AnimatedVisibility(
    visible,
    enter = fadeIn(tween(180)) + slideInVertically(tween(200, easing = LinearOutSlowInEasing)) { -it / 8 },
    exit = shrinkVertically(tween(180, easing = FastOutSlowInEasing), shrinkTowards = Alignment.Top) + fadeOut(tween(100)),
) { content() }

/** 同一個位置換圖示：舊的往上離開，新的從下方遞補。 */
@Composable
internal fun <T> SwapMark(target: T, content: @Composable (T) -> Unit) = AnimatedContent(
    target,
    transitionSpec = {
        (fadeIn(tween(160, 40)) + slideInVertically(tween(200)) { it / 2 }) togetherWith fadeOut(tween(90)) using SizeTransform(clip = false)
    },
    label = "mark",
) { content(it) }
