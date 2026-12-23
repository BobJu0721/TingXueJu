package com.aichat.app.ui.themes.bingjing

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import android.view.ViewTreeObserver
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RenderEffect as ComposeRenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import kotlin.random.Random

/**
 * 「冰鏡」的材質：真模糊的浮動玻璃、半透明冰板、氛圍底與海報冰面。
 * 來源：PR #3 `ui/bingjing` (`31c26a801ce9e074dd4df9ddded22bcc803fb99a`)
 */
@Composable
internal fun isDarkIce(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

@Stable
internal class GlassSource(val layer: GraphicsLayer) {
    var coordinates: LayoutCoordinates? = null
}

internal val LocalGlassSource = staticCompositionLocalOf<GlassSource?> { null }

@Composable
internal fun rememberGlassSource(): GlassSource {
    val layer = rememberGraphicsLayer()
    return remember(layer) {
        layer.compositingStrategy = CompositingStrategy.Offscreen
        GlassSource(layer)
    }
}

internal fun Modifier.glassSource(source: GlassSource): Modifier = this
    .onGloballyPositioned { source.coordinates = it }
    .drawWithContent {
        source.layer.record { this@drawWithContent.drawContent() }
        drawLayer(source.layer)
    }

/**
 * 玻璃邊緣的折射：越靠邊的像素往內取樣越遠，並把紅、綠、藍錯開一點形成細彩邊。
 * 面板（圓角矩形）與導航列的透鏡（膠囊）共用。
 */
private const val ICE_EDGE_SHADER = """
    uniform shader content;
    uniform float2 uSize;
    uniform float uMargin;
    uniform float uRadius;
    uniform float uRim;
    uniform float uBend;
    uniform float uFringe;
    uniform float uSpread;
    uniform float uLight;

    float sdRoundRect(float2 p, float2 b, float r) {
        float2 q = abs(p) - b + r;
        return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;
    }

    half4 main(float2 coord) {
        float2 halfSize = uSize * 0.5;
        float2 p = coord - float2(uMargin) - halfSize;
        float depth = max(-sdRoundRect(p, halfSize, uRadius), 0.0);
        if (depth >= max(uRim, uFringe)) return content.eval(coord);
        float2 q = abs(p) - halfSize + uRadius;
        float2 n;
        if (q.x > 0.0 && q.y > 0.0) {
            n = normalize(sign(p) * q);
        } else if (q.x > q.y) {
            n = float2(sign(p.x), 0.0);
        } else {
            n = float2(0.0, sign(p.y));
        }
        float t = 1.0 - clamp(depth / max(uRim, 0.001), 0.0, 1.0);
        float2 at = coord - n * (1.0 - sqrt(max(1.0 - t * t, 0.0))) * uBend;
        float band = 1.0 - smoothstep(0.5, 1.0, depth / max(uFringe, 0.001));
        float2 split = n * uSpread * band * (0.15 + 0.85 * abs(n.x));
        half4 c0 = content.eval(at - split);
        half4 c1 = content.eval(at - split * 0.5);
        half4 c2 = content.eval(at);
        half4 c3 = content.eval(at + split * 0.5);
        half4 c4 = content.eval(at + split);
        half3 col = half3(
            c0.r * 0.50 + c1.r * 0.35 + c2.r * 0.15,
            c1.g * 0.25 + c2.g * 0.50 + c3.g * 0.25,
            c4.b * 0.50 + c3.b * 0.35 + c2.b * 0.15
        );
        float top = 0.55 + 0.45 * clamp(-p.y / halfSize.y, -1.0, 1.0);
        col += half3(t * t * uLight * top) * c2.a;
        return half4(min(col, half3(c2.a)), c2.a);
    }
"""

internal object IceEdge {
    /** 面板用：先模糊並提高彩度，再讓邊緣折射。 */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun panel(size: Size, margin: Float, radius: Float, blur: Float, density: Float, dark: Boolean): ComposeRenderEffect {
        val vivid = ColorMatrix().apply { setSaturation(1.5f) }
        val behind = RenderEffect.createChainEffect(
            RenderEffect.createBlurEffect(blur, blur, Shader.TileMode.CLAMP),
            RenderEffect.createColorFilterEffect(ColorMatrixColorFilter(vivid)),
        )
        val edge = shader(size, margin, radius, 16f * density, 22f * density, 10f * density, 3f * density, if (dark) 0.16f else 0.10f)
        return RenderEffect.createChainEffect(edge, behind).asComposeRenderEffect()
    }

    /** 透鏡用：不模糊，只折射與彩邊。 */
    fun lens(size: Size, margin: Float, rim: Float, bend: Float, fringe: Float, spread: Float): ComposeRenderEffect? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            shader(size, margin, size.minDimension / 2, rim, bend, fringe, spread, 0.06f).asComposeRenderEffect()
        } else {
            null
        }

    fun blurOnly(blur: Float): ComposeRenderEffect = BlurEffect(blur, blur, TileMode.Clamp)

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun shader(
        size: Size, margin: Float, radius: Float,
        rim: Float, bend: Float, fringe: Float, spread: Float, light: Float,
    ): RenderEffect {
        val shader = RuntimeShader(ICE_EDGE_SHADER)
        shader.setFloatUniform("uSize", size.width, size.height)
        shader.setFloatUniform("uMargin", margin)
        shader.setFloatUniform("uRadius", radius)
        shader.setFloatUniform("uRim", rim)
        shader.setFloatUniform("uBend", bend)
        shader.setFloatUniform("uFringe", fringe)
        shader.setFloatUniform("uSpread", spread)
        shader.setFloatUniform("uLight", light)
        return RenderEffect.createRuntimeShaderEffect(shader, "content")
    }
}

/** 每一幀繪製前執行。背後的畫面捲動時玻璃本身不會重畫，所以要在這裡重新取樣。 */
@Composable
internal fun OnEachFrame(vararg keys: Any?, block: (Density) -> Unit) {
    val view = LocalView.current
    val density = LocalDensity.current
    val current by rememberUpdatedState(block)
    DisposableEffect(view, density, *keys) {
        val listener = ViewTreeObserver.OnPreDrawListener {
            current(density)
            true
        }
        val observer = view.viewTreeObserver
        observer.addOnPreDrawListener(listener)
        onDispose { (if (observer.isAlive) observer else view.viewTreeObserver).removeOnPreDrawListener(listener) }
    }
}

/** 把 [source] 落在 [area]（以 [own] 為座標）的部分錄進這個圖層，四周多留 [margin]；[over] 疊在上面，座標同 [own]。 */
internal fun GraphicsLayer.recordBehind(
    source: GlassSource,
    own: LayoutCoordinates,
    area: Rect,
    margin: Float,
    density: Density,
    over: DrawScope.() -> Unit = {},
) {
    val origin = source.coordinates?.takeIf { it.isAttached } ?: return
    val at = origin.localPositionOf(own, Offset.Zero)
    val size = IntSize(ceil(area.width + margin * 2).toInt(), ceil(area.height + margin * 2).toInt())
    if (size.width <= 0 || size.height <= 0) return
    clip = true
    record(density, LayoutDirection.Ltr, size) {
        translate(margin - area.left, margin - area.top) {
            translate(-at.x, -at.y) { drawLayer(source.layer) }
            over()
        }
    }
}

@Composable
internal fun Modifier.frostedGlass(radius: Dp): Modifier {
    val source = LocalGlassSource.current
    val dark = isDarkIce()
    val density = LocalDensity.current
    val blurLayer = rememberGraphicsLayer()
    val holder = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val marginPx = with(density) { 28.dp.toPx() }
    val blurPx = with(density) { 12.dp.toPx() }
    if (source != null) {
        OnEachFrame(source, blurLayer) {
            val own = holder[0]
            if (own != null && own.isAttached) {
                blurLayer.recordBehind(source, own, Rect(0f, 0f, own.size.width.toFloat(), own.size.height.toFloat()), marginPx, it)
            }
        }
    }
    val tint = when {
        source == null -> MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
        dark -> Color(0xFF10242F).copy(alpha = 0.54f)
        else -> Color.White.copy(alpha = 0.50f)
    }
    return this
        .onGloballyPositioned { holder[0] = it }
        .drawWithCache {
            val r = radius.toPx().coerceAtMost(size.minDimension / 2)
            val outline = Path().apply { addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(r))) }
            val sheen = Brush.verticalGradient(
                0f to Color.White.copy(alpha = if (dark) 0.08f else 0.22f),
                0.55f to Color.White.copy(alpha = if (dark) 0.02f else 0.10f),
                1f to Color.White.copy(alpha = if (dark) 0.05f else 0.18f),
            )
            val rim = glassRimBrush(dark)
            val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                IceEdge.panel(size, marginPx, r, blurPx, this.density, dark)
            } else {
                IceEdge.blurOnly(blurPx)
            }
            onDrawBehind {
                clipPath(outline) {
                    if (source != null) {
                        blurLayer.renderEffect = effect
                        translate(-marginPx, -marginPx) { drawLayer(blurLayer) }
                    }
                    drawRect(tint)
                    drawRect(sheen)
                }
                val line = 1.dp.toPx()
                drawRoundRect(
                    rim,
                    Offset(line / 2, line / 2),
                    Size(size.width - line, size.height - line),
                    CornerRadius(r - line / 2),
                    style = Stroke(line),
                )
            }
        }
        .pointerInput(Unit) {}
}

internal fun glassRimBrush(dark: Boolean): Brush = Brush.verticalGradient(
    if (dark) listOf(Color(0xFFDDF1F7).copy(alpha = 0.34f), Color(0xFFDDF1F7).copy(alpha = 0.07f))
    else listOf(Color.White.copy(alpha = 0.95f), Color(0xFF0E2430).copy(alpha = 0.13f)),
)

@Composable
internal fun GlassPane(
    modifier: Modifier = Modifier,
    radius: Dp = 28.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier.frostedGlass(radius)) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) { content() }
    }
}

@Composable
internal fun icePanelColor(): Color = if (isDarkIce()) Color(0xFFBFE3EF).copy(alpha = 0.07f) else Color.White.copy(alpha = 0.66f)

@Composable
internal fun icePanelBorder(): Brush {
    val dark = isDarkIce()
    return remember(dark) { glassRimBrush(dark) }
}

@Composable
internal fun Modifier.icePanel(
    shape: Shape = RoundedCornerShape(24.dp),
    color: Color = icePanelColor(),
): Modifier = background(color, shape).border(1.dp, icePanelBorder(), shape)

@Composable
internal fun iceMenuBorder(): BorderStroke = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))

private fun iceMix(seed: String): Int {
    var h = seed.hashCode()
    h = (h xor (h ushr 16)) * 0x45d9f3b
    h = (h xor (h ushr 16)) * 0x45d9f3b
    return h xor (h ushr 16)
}

internal fun iceHue(seed: String): Float = 168f + Math.floorMod(iceMix(seed), 37)

private val IceTones = listOf(150f to 0.34f, 174f to 0.44f, 194f to 0.48f, 214f to 0.44f, 342f to 0.26f)

private fun iceTone(seed: String): Pair<Float, Float> = IceTones[Math.floorMod(iceMix(seed), IceTones.size)]

@Composable
internal fun IceBackdrop(seed: String = "home", modifier: Modifier = Modifier) {
    val dark = isDarkIce()
    val base = MaterialTheme.colorScheme.background
    Box(
        modifier.fillMaxSize().drawWithCache {
            val random = Random(seed.hashCode())
            val hue = iceHue(seed)
            fun glow(center: Offset, radius: Float, h: Float, strength: Float): Brush {
                val c = if (dark) Color.hsl(h, 0.46f, 0.25f) else Color.hsl(h, 0.58f, 0.83f)
                return Brush.radialGradient(
                    0f to c.copy(alpha = strength), 0.5f to c.copy(alpha = strength * 0.42f), 1f to c.copy(alpha = 0f),
                    center = center, radius = radius.coerceAtLeast(1f),
                )
            }
            val w = size.width; val h = size.height
            val lights = listOf(
                glow(Offset(w * (0.05f + random.nextFloat() * 0.3f), h * 0.10f), w * 1.05f, hue, if (dark) 0.50f else 0.85f),
                glow(Offset(w * (0.80f + random.nextFloat() * 0.25f), h * (0.38f + random.nextFloat() * 0.14f)), w * 0.95f, (hue + 14f).coerceAtMost(212f), if (dark) 0.34f else 0.70f),
                glow(Offset(w * (0.10f + random.nextFloat() * 0.4f), h * 0.96f), w * 1.1f, (hue - 14f).coerceAtLeast(160f), if (dark) 0.38f else 0.75f),
            )
            onDrawBehind {
                drawRect(base)
                lights.forEach { drawRect(it) }
            }
        },
    )
}

internal fun Modifier.iceSurface(seed: String, fixedHue: Float? = null): Modifier = drawWithCache {
    val random = Random(iceMix(seed))
    val (hue, sat) = fixedHue?.let { it to 0.46f } ?: iceTone(seed)
    val w = size.width; val h = size.height
    val body = Brush.linearGradient(
        listOf(
            Color.hsl(hue, sat, 0.54f),
            Color.hsl((hue + 8f) % 360f, sat + 0.04f, 0.33f),
            Color.hsl((hue + 14f) % 360f, sat + 0.08f, 0.17f),
        ),
        start = Offset(w * random.nextFloat() * 0.4f, 0f),
        end = Offset(w, h),
    )
    val focus = Offset(w * (0.35f + random.nextFloat() * 0.4f), h * (0.22f + random.nextFloat() * 0.2f))
    val rim = List(7) { i ->
        val along = (i + random.nextFloat() * 0.7f) / 7f * 4f
        when {
            along < 1f -> Offset(w * along, 0f)
            along < 2f -> Offset(w, h * (along - 1f))
            along < 3f -> Offset(w * (3f - along), h)
            else -> Offset(0f, h * (4f - along))
        }
    }
    val shards = rim.indices.map { i ->
        val next = rim[(i + 1) % rim.size]
        Path().apply { moveTo(focus.x, focus.y); lineTo(rim[i].x, rim[i].y); lineTo(next.x, next.y); close() } to
            if (i % 2 == 0) 0.03f + random.nextFloat() * 0.12f else random.nextFloat() * 0.04f
    }
    val shade = Brush.verticalGradient(0.30f to Color(0x00061219), 1f to Color(0xD9061219))
    val gleam = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.34f), Color.Transparent), focus, (w * 0.62f).coerceAtLeast(1f))
    val crack = 1.dp.toPx()
    onDrawBehind {
        drawRect(body)
        shards.forEach { (path, alpha) -> drawPath(path, Color.White.copy(alpha = alpha)) }
        drawRect(gleam)
        rim.forEach { drawLine(Color.White.copy(alpha = 0.20f), focus, it, crack) }
        drawRect(shade)
    }
}

@Composable
internal fun Modifier.dashedIce(radius: Dp, color: Color = MaterialTheme.colorScheme.outline): Modifier = drawWithContent {
    drawContent()
    val line = 1.25.dp.toPx()
    drawRoundRect(
        color, Offset(line / 2, line / 2), Size(size.width - line, size.height - line), CornerRadius(radius.toPx()),
        style = Stroke(line, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx()))),
    )
}

private fun panelAlpha(opacity: Float): Float = 0.56f + (opacity.coerceIn(0.35f, 1f) - 0.35f) / 0.65f * 0.36f

@Composable
internal fun messagePanelColor(opacity: Float): Color =
    (if (isDarkIce()) Color(0xFF16303D) else Color.White).copy(alpha = panelAlpha(opacity))

@Composable
internal fun userPanelColor(opacity: Float): Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = panelAlpha(opacity))

internal fun iceMonogram(title: String): String = title.trim().take(1).ifEmpty { "雪" }

internal fun iceStackedShape(index: Int, count: Int, outer: Dp = 24.dp, inner: Dp = 6.dp): Shape {
    val top = if (index == 0) outer else inner
    val bottom = if (index == count - 1) outer else inner
    return RoundedCornerShape(top, top, bottom, bottom)
}
