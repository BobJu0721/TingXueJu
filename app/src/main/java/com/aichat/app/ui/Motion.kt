package com.aichat.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aichat.app.ui.theme.Brass
import com.aichat.app.ui.theme.wood
import com.aichat.app.ui.theme.woodShade
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/*
 * 「劍閣」的動態取自實物：捲軸拉開、腰牌擺盪、書本抽出、印章落下。
 * 只管外觀怎麼變化，不決定何時變化；系統關閉動畫時會直接到位。
 */

/** 收勢：起手快、收尾穩。 */
private val Settle = CubicBezierEasing(0.2f, 0.75f, 0.2f, 1f)

/** 拉開捲軸：手勁均勻，收尾不拖，木桿才不會壓在最後一行字上。 */
private val Pull = CubicBezierEasing(0.3f, 0.2f, 0.7f, 0.9f)

/** 按鍵與牌面按下時微微內陷。只在繪製時縮放，不影響排版與觸控範圍。 */
@Composable
internal fun Modifier.sink(source: InteractionSource, depth: Float = 0.03f): Modifier {
    val pressed by source.collectIsPressedAsState()
    val press = animateFloatAsState(if (pressed) 1f else 0f, tween(if (pressed) 80 else 200, easing = Settle), label = "sink")
    return graphicsLayer {
        val scale = 1f - depth * press.value
        scaleX = scale
        scaleY = scale
    }
}

/** 懸著的腰牌：碰到就偏一下，放手後以繩頭為軸晃幾下才停。 */
@Composable
internal fun Modifier.hanging(source: InteractionSource): Modifier {
    val pressed by source.collectIsPressedAsState()
    val swing = animateFloatAsState(
        if (pressed) 1f else 0f,
        if (pressed) tween(120, easing = Settle) else spring(dampingRatio = 0.22f, stiffness = 130f, visibilityThreshold = 0.01f),
        label = "swing",
    )
    return graphicsLayer {
        transformOrigin = TransformOrigin(0.5f, 0f)
        rotationZ = 1.6f * swing.value
    }
}

/** 架上的書：按住時往上抽出一點。 */
@Composable
internal fun Modifier.pulled(source: InteractionSource): Modifier {
    val pressed by source.collectIsPressedAsState()
    val pull = animateFloatAsState(if (pressed) 1f else 0f, tween(if (pressed) 110 else 220, easing = Settle), label = "pull")
    return graphicsLayer { translationY = -7.dp.toPx() * pull.value }
}

private val Shelve = tween<IntOffset>(280, easing = Settle)

/** 清單增減：抽走的淡出，其餘挪過來補上。 */
internal fun LazyItemScope.settle(): Modifier = Modifier.animateItem(tween(200, 60), Shelve, tween(140))

internal fun LazyGridItemScope.settle(): Modifier = Modifier.animateItem(tween(200, 60), Shelve, tween(140))

/** 捲軸由上往下拉開，木桿走在最前面；拉到底木桿就收起來。 */
@Composable
private fun AnimatedVisibilityScope.unroll(millis: Int): Modifier {
    val scheme = MaterialTheme.colorScheme
    val wood = scheme.wood
    val shade = scheme.woodShade
    val opened = transition.animateFloat(
        transitionSpec = { if (targetState == EnterExitState.Visible) tween(millis, easing = Pull) else snap(millis) },
        label = "unroll",
    ) { if (it == EnterExitState.Visible) 1f else 0f }
    return Modifier.drawWithContent {
        val at = opened.value
        if (at >= 1f || transition.targetState != EnterExitState.Visible) return@drawWithContent drawContent()
        val y = size.height * at
        clipRect(bottom = y) { this@drawWithContent.drawContent() }
        // 最後一小段木桿淡掉，停下時不留痕跡。
        val fade = ((1f - at) / 0.12f).coerceAtMost(1f)
        val rod = 5.dp.toPx()
        val cap = 9.dp.toPx()
        drawRect(wood.copy(alpha = fade), Offset(0f, y - rod), Size(size.width, rod))
        drawRect(shade.copy(alpha = fade), Offset(0f, y - rod * 0.4f), Size(size.width, rod * 0.4f))
        listOf(0f, size.width - cap).forEach { drawRect(Brass.copy(alpha = fade), Offset(it, y - rod * 1.4f), Size(cap, rod * 1.8f)) }
    }
}

/** 就地展開的短卷。 */
@Composable
internal fun Unfold(visible: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) = AnimatedVisibility(
    visible,
    modifier,
    enter = expandVertically(tween(200, easing = Settle), expandFrom = Alignment.Top),
    exit = shrinkVertically(tween(180, easing = FastOutSlowInEasing), shrinkTowards = Alignment.Top) + fadeOut(tween(110)),
) { Box(unroll(240)) { content() } }

/** 訊息的操作列：一出現就佔滿高度，捲動定位才準；內容再像短卷一樣拉開。 */
@Composable
internal fun ActionsReveal(visible: Boolean, content: @Composable () -> Unit) = AnimatedVisibility(
    visible,
    enter = fadeIn(tween(60)),
    exit = shrinkVertically(tween(180, easing = FastOutSlowInEasing), shrinkTowards = Alignment.Top) + fadeOut(tween(110)),
) { Box(unroll(220)) { content() } }

/** 同一個位置換圖示、數字或書：新的像印章落下，舊的淡去。 */
@Composable
internal fun <T> SwapMark(target: T, modifier: Modifier = Modifier, key: (T) -> Any? = { it }, content: @Composable (T) -> Unit) = AnimatedContent(
    target,
    modifier,
    transitionSpec = {
        (fadeIn(tween(130)) + scaleIn(tween(210, easing = Settle), initialScale = 1.3f)) togetherWith
            (fadeOut(tween(110)) + scaleOut(tween(140), targetScale = 0.92f)) using SizeTransform(clip = false)
    },
    contentAlignment = Alignment.Center,
    contentKey = key,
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
