package com.aichat.app.ui.themes.jiange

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import kotlinx.coroutines.delay

private val Settle = CubicBezierEasing(0.2f, 0.75f, 0.2f, 1f)
private val Pull = CubicBezierEasing(0.3f, 0.2f, 0.7f, 0.9f)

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

@Composable
internal fun Modifier.pulled(source: InteractionSource): Modifier {
    val pressed by source.collectIsPressedAsState()
    val pull = animateFloatAsState(if (pressed) 1f else 0f, tween(if (pressed) 110 else 220, easing = Settle), label = "pull")
    return graphicsLayer { translationY = -7.dp.toPx() * pull.value }
}

private val Shelve = tween<IntOffset>(280, easing = Settle)

internal fun LazyItemScope.settle(): Modifier = Modifier.animateItem(tween(200, 60), Shelve, tween(140))

internal fun LazyGridItemScope.settle(): Modifier = Modifier.animateItem(tween(200, 60), Shelve, tween(140))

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
        val fade = ((1f - at) / 0.12f).coerceAtMost(1f)
        val rod = 5.dp.toPx()
        val cap = 9.dp.toPx()
        drawRect(wood.copy(alpha = fade), Offset(0f, y - rod), Size(size.width, rod))
        drawRect(shade.copy(alpha = fade), Offset(0f, y - rod * 0.4f), Size(size.width, rod * 0.4f))
        listOf(0f, size.width - cap).forEach { drawRect(Brass.copy(alpha = fade), Offset(it, y - rod * 1.4f), Size(cap, rod * 1.8f)) }
    }
}

@Composable
internal fun Unfold(visible: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) = AnimatedVisibility(
    visible,
    modifier,
    enter = expandVertically(tween(200, easing = Settle), expandFrom = Alignment.Top),
    exit = shrinkVertically(tween(180, easing = FastOutSlowInEasing), shrinkTowards = Alignment.Top) + fadeOut(tween(110)),
) { Box(unroll(240)) { content() } }

@Composable
internal fun ActionsReveal(visible: Boolean, content: @Composable () -> Unit) = AnimatedVisibility(
    visible,
    enter = fadeIn(tween(60)),
    exit = shrinkVertically(tween(180, easing = FastOutSlowInEasing), shrinkTowards = Alignment.Top) + fadeOut(tween(110)),
) { Box(unroll(220)) { content() } }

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

@Composable
internal fun Modifier.appearLate(): Modifier {
    val shown = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(280)
        shown.animateTo(1f, tween(200))
    }
    return graphicsLayer { alpha = shown.value }
}
