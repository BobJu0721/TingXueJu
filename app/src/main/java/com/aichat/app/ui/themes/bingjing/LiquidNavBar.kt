package com.aichat.app.ui.themes.bingjing

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import android.os.Build
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp as floatLerp
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * 冰鏡的液態玻璃導航列。
 *
 * 平常是一塊玻璃膠囊加一顆淡色藥丸。手指按住時藥丸浮起成一顆透鏡：邊緣折射背後的畫面、
 * 帶一圈細細的彩邊，裡面的圖示會放大；左右拖曳時透鏡跟著手指走並隨速度拉長，放開後停在最近的分頁。
 *
 * 手感與數值參考 https://github.com/kizaki-R/LiquidGlassTabBar-Android 。
 * 該元件庫需要 Compose 1.12，這裡改用本專案現有的 Compose 1.7 重寫，不新增依賴。
 */
internal val LiquidNavHeight = 62.dp

private val EdgePadding = 8.dp
private val PillHeight = 52.dp
private val PillInset = 5.dp
private val PillExtraWidth = 6.dp
private val LensOverhang = 12.dp
private val LensMargin = 10.dp

/** 透鏡裡看到的導航列略小、圖示略大，才有「隔著一塊厚玻璃」的感覺。 */
private const val LensBarScale = 0.93f
private const val LensTabScale = 1.25f

private val CanRefract = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
private val LiftWidth = if (CanRefract) 1.36f else 1.06f
private val LiftHeight = if (CanRefract) 1.38f else 1f

private class Spring(var at: Float) {
    var speed = 0f

    fun step(target: Float, damping: Float, stiffness: Float, dt: Float) {
        speed += (stiffness * (target - at) - 2f * damping * sqrt(stiffness) * speed) * dt
        at += speed * dt
    }

    fun isAt(target: Float) = abs(at - target) < 0.004f && abs(speed) < 0.05f
}

/**
 * 藥丸的位置與形變。沒有觸控時直接跟著分頁的捲動位置；觸控開始後由彈簧接手，等分頁捲到同一格再交還。
 * 全部彈簧在同一個逐幀迴圈裡推進，只影響繪製，不會觸發重組。
 */
@Stable
private class LiquidPillMotion(private val count: Int, private val pagePosition: () -> Float) {
    private var frame by mutableLongStateOf(0L)
    var running by mutableStateOf(false)
        private set

    private val slide = Spring(0f)
    private val press = Spring(0f)
    private val width = Spring(1f)
    private val height = Spring(1f)
    private val stretch = Spring(0f)
    private val pull = Spring(0f)

    private var owned = false
    private var touching = false
    private var dragging = false
    private var target = 0f
    private var pullTarget = 0f
    private var waited = 0f

    /** 藥丸目前在第幾格，可以是小數。 */
    val position: Float
        get() {
            frame
            return if (owned) slide.at else pagePosition().coerceIn(0f, (count - 1).toFloat())
        }

    /** 0 是平放的藥丸，1 是完全浮起的透鏡。 */
    val lift: Float get() { frame; return press.at.coerceIn(0f, 1f) }
    val scaleX: Float get() { frame; return width.at * (1f + 0.9f * stretch.at) }
    val scaleY: Float get() { frame; return height.at * (1f - 0.35f * stretch.at) }
    val rubberBand: Float get() { frame; return pull.at }

    fun press(slot: Int) {
        if (!owned) {
            slide.at = position
            slide.speed = 0f
            owned = true
        }
        touching = true
        dragging = false
        target = slot.toFloat()
        waited = 0f
        running = true
    }

    fun drag(rawSlot: Float) {
        dragging = true
        target = rawSlot.coerceIn(0f, (count - 1).toFloat())
        pullTarget = (rawSlot - target).coerceIn(-1f, 1f)
    }

    /** [slot] 為 null 表示手勢被系統取消，藥丸回到目前的分頁。 */
    fun release(slot: Int?) {
        touching = false
        pullTarget = 0f
        waited = if (slot == null) Float.MAX_VALUE else 0f
        target = slot?.toFloat() ?: pagePosition()
    }

    suspend fun run() {
        var last = withFrameNanos { it }
        while (running) {
            withFrameNanos { now ->
                step(((now - last) / 1e9f).coerceIn(0f, 0.05f))
                last = now
                frame = now
            }
        }
    }

    private fun step(elapsed: Float) {
        if (elapsed <= 0f) return
        if (!touching && waited > HandBackTimeout) target = pagePosition()
        val steps = ceil(elapsed / 0.002f).toInt()
        val dt = elapsed / steps
        repeat(steps) {
            if (dragging && touching) slide.step(target, 1f, 1000f, dt) else slide.step(target, 0.85f, 450f, dt)
            val up = touching || abs(slide.at - target) > 0.08f
            press.step(if (up) 1f else 0f, 1f, if (up) 1000f else 700f, dt)
            width.step(if (up) LiftWidth else 1f, if (up) 0.6f else 0.8f, if (up) 250f else 550f, dt)
            height.step(if (up) LiftHeight else 1f, if (up) 0.7f else 0.8f, if (up) 250f else 550f, dt)
            stretch.step((abs(slide.speed) * 0.035f * press.at).coerceIn(0f, 0.2f), 0.6f, 300f, dt)
            pull.step(pullTarget, 0.6f, 400f, dt)
        }
        val settled = !touching && slide.isAt(target) && press.isAt(0f) && width.isAt(1f) &&
            height.isAt(1f) && stretch.isAt(0f) && pull.isAt(0f)
        if (!settled) return
        if (abs(pagePosition() - target) < 0.01f) {
            press.at = 0f
            owned = false
            running = false
        } else if (waited <= HandBackTimeout) {
            waited += elapsed
        }
    }

    private companion object {
        const val HandBackTimeout = 1f
    }
}

private fun Density.pillRect(bar: Size, count: Int, motion: LiquidPillMotion): Rect {
    val slot = (bar.width - 2 * EdgePadding.toPx()) / count
    val resting = slot + PillExtraWidth.toPx()
    val center = (EdgePadding.toPx() + (motion.position + 0.5f) * slot)
        .coerceIn(PillInset.toPx() + resting / 2, bar.width - PillInset.toPx() - resting / 2)
    val w = resting * motion.scaleX
    val h = PillHeight.toPx() * motion.scaleY
    val reach = LensOverhang.toPx()
    val left = (center - w / 2 + motion.rubberBand * 6.dp.toPx())
        .coerceIn(-reach, (bar.width + reach - w).coerceAtLeast(-reach))
    return Rect(Offset(left, (bar.height - h) / 2), Size(w, h))
}

private fun capsule(rect: Rect) = Path().apply { addRoundRect(RoundRect(rect, CornerRadius(rect.minDimension / 2))) }

@Composable
internal fun LiquidNavBar(
    labels: List<String>,
    icons: List<ImageVector>,
    selectedIndex: Int,
    pagePosition: () -> Float,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val count = labels.size
    val currentPagePosition by rememberUpdatedState(pagePosition)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val motion = remember(count) { LiquidPillMotion(count) { currentPagePosition() } }
    LaunchedEffect(motion, motion.running) { if (motion.running) motion.run() }

    val primary = MaterialTheme.colorScheme.primary
    val plain = MaterialTheme.colorScheme.onSurface

    // 分頁順序固定由左到右，和手指座標、透鏡位置用同一套方向。
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier
                .height(LiquidNavHeight)
                .fillMaxWidth()
                .pointerInput(motion) {
                    awaitEachGesture {
                        // 用 Initial 階段先接手，分頁本身的 selectable 只留給鍵盤與無障礙服務。
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        down.consume()
                        val slotWidth = (size.width - 2 * EdgePadding.toPx()) / count
                        fun slotAt(x: Float) = (x - EdgePadding.toPx()) / slotWidth - 0.5f
                        fun nearest(x: Float) = slotAt(x).roundToInt().coerceIn(0, count - 1)
                        var result: Int? = null
                        var dragging = false
                        motion.press(nearest(down.position.x))
                        try {
                            while (true) {
                                val change = awaitPointerEvent(PointerEventPass.Initial).changes
                                    .firstOrNull { it.id == down.id } ?: break
                                val cancelled = change.isConsumed
                                change.consume()
                                if (cancelled) break
                                val x = change.position.x
                                if (abs(x - down.position.x) > viewConfiguration.touchSlop) dragging = true
                                if (dragging) motion.drag(slotAt(x))
                                if (!change.pressed) {
                                    result = nearest(if (dragging) x else down.position.x)
                                    break
                                }
                            }
                        } finally {
                            motion.release(result)
                        }
                        result?.let { currentOnSelect(it) }
                    }
                },
        ) {
            Box(Modifier.matchParentSize().frostedGlass(LiquidNavHeight / 2))
            Box(
                Modifier.matchParentSize().drawBehind {
                    val shown = if (CanRefract) 1f - motion.lift else 1f
                    if (shown > 0f) drawRestingPill(primary, pillRect(size, count, motion), shown)
                },
            )
            Tabs(
                labels = labels,
                icons = icons,
                tint = { lerp(plain, primary, (1f - abs(motion.position - it)).coerceIn(0f, 1f)) },
                scale = { if (CanRefract) 1f else floatLerp(1f, 1.08f, motion.lift) },
                modifier = Modifier.selectableGroup(),
                tabModifier = { index ->
                    Modifier
                        .clip(CircleShape)
                        .selectable(selectedIndex == index, role = Role.Tab) { currentOnSelect(index) }
                },
            )
            if (CanRefract) Lens(labels, icons, primary, motion)
        }
    }
}

/** 浮起的透鏡：背後的畫面＋一份放大上色的導航列，一起送進折射 shader。 */
@Composable
private fun BoxScope.Lens(
    labels: List<String>,
    icons: List<ImageVector>,
    primary: Color,
    motion: LiquidPillMotion,
) {
    val source = LocalGlassSource.current ?: return
    val dark = isDarkIce()
    val count = labels.size
    val seen = rememberGraphicsLayer()
    val bar = rememberGraphicsLayer()
    val lens = rememberGraphicsLayer()
    val holder = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val tint = if (dark) Color(0xFF10242F).copy(alpha = 0.42f) else Color.White.copy(alpha = 0.30f)

    OnEachFrame(source, motion, dark) { density ->
        val own = holder[0]?.takeIf { it.isAttached } ?: return@OnEachFrame
        if (motion.lift <= LensThreshold) return@OnEachFrame
        with(density) {
            val barSize = Size(own.size.width.toFloat(), own.size.height.toFloat())
            val rect = pillRect(barSize, count, motion)
            val margin = LensMargin.toPx()
            val lift = motion.lift
            seen.recordBehind(source, own, Rect(Offset.Zero, barSize), 0f, density)
            seen.renderEffect = IceEdge.blurOnly(5.dp.toPx())
            lens.recordBehind(source, own, rect, margin, density) {
                scale(floatLerp(1f, LensBarScale, lift), rect.center) { drawLayer(bar) }
            }
            lens.renderEffect = IceEdge.lens(
                size = rect.size,
                margin = margin,
                rim = 12.dp.toPx() * lift,
                bend = 9.dp.toPx() * lift,
                fringe = 11.dp.toPx() * lift,
                spread = 4.dp.toPx() * lift,
            )
        }
    }

    Tabs(
        labels = labels,
        icons = icons,
        tint = { primary },
        scale = { floatLerp(1f, LensTabScale, motion.lift) },
        modifier = Modifier
            .clearAndSetSemantics { }
            .onGloballyPositioned { holder[0] = it }
            .drawWithContent {
                // 只錄進圖層，不直接畫出來。
                if (motion.lift > LensThreshold) {
                    // Compose 1.7 在 record 區塊裡讀 density 會無限遞迴，線寬要先算好。
                    val line = 1.dp.toPx()
                    bar.record {
                        val rect = Rect(Offset.Zero, size)
                        clipPath(capsule(rect)) {
                            drawLayer(seen)
                            drawRect(tint)
                        }
                        drawCapsuleRim(rect, glassRimBrush(dark), line)
                        this@drawWithContent.drawContent()
                    }
                }
            },
    )
    Box(
        Modifier.matchParentSize().drawBehind {
            val lift = motion.lift
            if (lift <= LensThreshold) return@drawBehind
            val rect = pillRect(size, count, motion)
            val shape = capsule(rect)
            val shown = (lift * 3f).coerceAtMost(1f)
            clipPath(shape, ClipOp.Difference) {
                softShadow(shape, 14.dp.toPx(), 5.dp.toPx(), Color.Black.copy(alpha = (if (dark) 0.42f else 0.20f) * lift))
            }
            clipPath(shape) {
                lens.alpha = shown
                translate(rect.left - LensMargin.toPx(), rect.top - LensMargin.toPx()) { drawLayer(lens) }
                // 上緣內側的淡影，讓玻璃看起來有厚度。
                val hollow = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRect(rect.inflate(40.dp.toPx()))
                    addRoundRect(RoundRect(rect.translate(0f, 5.dp.toPx()), CornerRadius(rect.minDimension / 2)))
                }
                softShadow(hollow, 8.dp.toPx(), 0f, Color.Black.copy(alpha = 0.13f * lift))
            }
            val glint = Brush.linearGradient(
                0f to Color.White.copy(alpha = 0.95f * lift),
                0.35f to Color.White.copy(alpha = 0.30f * lift),
                0.65f to Color.White.copy(alpha = 0.16f * lift),
                1f to Color.White.copy(alpha = 0.75f * lift),
                start = rect.topLeft,
                end = rect.bottomRight,
            )
            drawCapsuleRim(rect, glint, 1.2.dp.toPx())
        },
    )
}

private const val LensThreshold = 0.002f

@Composable
private fun BoxScope.Tabs(
    labels: List<String>,
    icons: List<ImageVector>,
    tint: (Int) -> Color,
    scale: () -> Float,
    modifier: Modifier = Modifier,
    tabModifier: (Int) -> Modifier = { Modifier },
) {
    val style = MaterialTheme.typography.labelSmall
    Row(modifier.matchParentSize().padding(horizontal = EdgePadding), verticalAlignment = Alignment.CenterVertically) {
        labels.forEachIndexed { index, label ->
            val painter = rememberVectorPainter(icons[index])
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(vertical = 5.dp)
                    .then(tabModifier(index))
                    .graphicsLayer {
                        scaleX = scale()
                        scaleY = scale()
                    },
                verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.size(24.dp).drawBehind {
                        with(painter) { draw(size, colorFilter = ColorFilter.tint(tint(index))) }
                    },
                )
                BasicText(label, style = style, maxLines = 1, softWrap = false, color = { tint(index) })
            }
        }
    }
}

private fun DrawScope.drawRestingPill(tint: Color, rect: Rect, alpha: Float) {
    drawRoundRect(
        Brush.verticalGradient(
            listOf(tint.copy(alpha = 0.20f * alpha), tint.copy(alpha = 0.11f * alpha)),
            startY = rect.top, endY = rect.bottom,
        ),
        rect.topLeft, rect.size, CornerRadius(rect.minDimension / 2),
    )
    drawCapsuleRim(
        rect,
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.55f * alpha), Color.White.copy(alpha = 0.08f * alpha)),
            startY = rect.top, endY = rect.bottom,
        ),
    )
}

private fun DrawScope.drawCapsuleRim(rect: Rect, brush: Brush, line: Float = 1.dp.toPx()) {
    val inner = rect.deflate(line / 2)
    drawRoundRect(brush, inner.topLeft, inner.size, CornerRadius(inner.minDimension / 2), style = Stroke(line))
}

private fun DrawScope.softShadow(path: Path, blur: Float, dy: Float, color: Color) {
    drawIntoCanvas { canvas ->
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color.toArgb()
            maskFilter = BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL)
        }
        val native = canvas.nativeCanvas
        val count = native.save()
        native.translate(0f, dy)
        native.drawPath(path.asAndroidPath(), paint)
        native.restoreToCount(count)
    }
}
