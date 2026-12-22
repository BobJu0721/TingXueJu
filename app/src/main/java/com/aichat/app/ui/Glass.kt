package com.aichat.app.ui

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import android.view.ViewTreeObserver
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlin.random.Random

/*
 * 「冰鏡」的材質：真模糊的浮動玻璃、半透明冰板、氛圍底與海報冰面。
 * 真模糊只給少數浮動大件（導覽、聊天頂欄、輸入區）；列表與訊息用不取樣背景的冰板，捲動才不會卡。
 */

@Composable
internal fun isDarkIce(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

// ---------- 浮動玻璃 ----------

/** 玻璃要模糊的內容。玻璃本身必須放在 [glassSource] 之外，否則會錄到自己。 */
@Stable
internal class GlassSource(val layer: GraphicsLayer) {
    var coordinates: LayoutCoordinates? = null
}

/** 沒有提供來源時（例如單獨顯示某個畫面），玻璃會退回接近不透明的底色。 */
internal val LocalGlassSource = staticCompositionLocalOf<GlassSource?> { null }

@Composable
internal fun rememberGlassSource(): GlassSource {
    val layer = rememberGraphicsLayer()
    return remember(layer) {
        // 先合成一張圖再給各塊玻璃取用；否則每塊玻璃都會把整頁內容重畫一遍，捲動會變重。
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

private const val ICE_EDGE_SHADER = """
    uniform shader content;
    uniform float2 uSize;
    uniform float uMargin;
    uniform float uRadius;
    uniform float uBand;
    uniform float uDisp;
    uniform float uRim;

    float sdRoundRect(float2 p, float2 b, float r) {
        float2 q = abs(p) - b + r;
        return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;
    }

    half4 main(float2 coord) {
        float2 halfSize = uSize * 0.5;
        float2 p = coord - float2(uMargin) - halfSize;
        float d = sdRoundRect(p, halfSize, uRadius);
        float t = clamp(-d / uBand, 0.0, 1.0);
        float bend = (1.0 - t) * (1.0 - t);
        float2 q = abs(p) - halfSize + uRadius;
        float2 n;
        if (q.x > 0.0 && q.y > 0.0) {
            n = normalize(sign(p) * q);
        } else if (q.x > q.y) {
            n = float2(sign(p.x), 0.0);
        } else {
            n = float2(0.0, sign(p.y));
        }
        float2 disp = -n * bend * uDisp;
        half4 base = content.eval(coord + disp);
        half r = content.eval(coord + disp * 1.12).r;
        half b = content.eval(coord + disp * 0.88).b;
        float top = 0.55 + 0.45 * clamp(-p.y / halfSize.y, -1.0, 1.0);
        half3 col = half3(r, base.g, b) + half3(bend * uRim * top) * base.a;
        return half4(min(col, half3(base.a)), base.a);
    }
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private object IceEdge {
    fun effect(size: Size, margin: Float, radius: Float, blur: Float, density: Float, dark: Boolean): androidx.compose.ui.graphics.RenderEffect {
        val shader = RuntimeShader(ICE_EDGE_SHADER)
        shader.setFloatUniform("uSize", size.width, size.height)
        shader.setFloatUniform("uMargin", margin)
        shader.setFloatUniform("uRadius", radius)
        shader.setFloatUniform("uBand", 18f * density)
        shader.setFloatUniform("uDisp", 10f * density)
        shader.setFloatUniform("uRim", if (dark) 0.16f else 0.08f)
        return RenderEffect.createChainEffect(
            RenderEffect.createRuntimeShaderEffect(shader, "content"),
            RenderEffect.createBlurEffect(blur, blur, Shader.TileMode.CLAMP),
        ).asComposeRenderEffect()
    }
}

/**
 * 浮動玻璃：把來源內容依自己的位置平移後模糊，再疊色調、全高微光與上亮下淡的描邊。
 *
 * 來源捲動時只有子圖層在動，不會觸發這裡重繪，所以在 onPreDraw 重錄模糊層。
 * 重錄不會要求新影格，畫面靜止時就完全不耗電。
 */
@Composable
internal fun Modifier.frostedGlass(radius: Dp): Modifier {
    val source = LocalGlassSource.current
    val dark = isDarkIce()
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val view = LocalView.current
    val blurLayer = rememberGraphicsLayer()
    val holder = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val marginPx = with(density) { 28.dp.toPx() }
    val blurPx = with(density) { 20.dp.toPx() }
    if (source != null) {
        DisposableEffect(view, source, blurLayer, density, direction, marginPx) {
            val listener = ViewTreeObserver.OnPreDrawListener {
                val own = holder[0]
                val origin = source.coordinates
                if (own != null && origin != null && own.isAttached && origin.isAttached && own.size.width > 0 && own.size.height > 0) {
                    val at = origin.localPositionOf(own, Offset.Zero)
                    val size = IntSize((own.size.width + marginPx * 2).roundToInt(), (own.size.height + marginPx * 2).roundToInt())
                    blurLayer.record(density, direction, size) {
                        translate(marginPx - at.x, marginPx - at.y) { drawLayer(source.layer) }
                    }
                }
                true
            }
            val observer = view.viewTreeObserver
            observer.addOnPreDrawListener(listener)
            onDispose { (if (observer.isAlive) observer else view.viewTreeObserver).removeOnPreDrawListener(listener) }
        }
    }
    val tint = when {
        source == null -> MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
        dark -> Color(0xFF10242F).copy(alpha = 0.58f)
        else -> Color.White.copy(alpha = 0.56f)
    }
    return this
        .onGloballyPositioned { holder[0] = it }
        .drawWithCache {
            val r = radius.toPx().coerceAtMost(size.minDimension / 2)
            val outline = Path().apply { addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(r))) }
            val sheen = Brush.verticalGradient(
                0f to Color.White.copy(alpha = if (dark) 0.08f else 0.22f),
                0.55f to Color.White.copy(alpha = if (dark) 0.02f else 0.14f),
                1f to Color.White.copy(alpha = if (dark) 0.05f else 0.18f),
            )
            val rim = rimBrush(dark)
            val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                IceEdge.effect(size, marginPx, r, blurPx, this.density, dark)
            } else {
                BlurEffect(blurPx, blurPx, TileMode.Clamp)
            }
            onDrawBehind {
                clipPath(outline) {
                    if (source != null) {
                        blurLayer.renderEffect = effect
                        blurLayer.clip = true
                        translate(-marginPx, -marginPx) { drawLayer(blurLayer) }
                    }
                    drawRect(tint)
                    drawRect(sheen)
                }
                val line = 1.dp.toPx()
                drawRoundRect(rim, Offset(line / 2, line / 2), Size(size.width - line, size.height - line),
                    CornerRadius(r - line / 2), style = Stroke(line))
            }
        }
        // 點到玻璃空白處時不要穿透到底下的內容。
        .pointerInput(Unit) {}
}

private fun rimBrush(dark: Boolean): Brush = Brush.verticalGradient(
    if (dark) listOf(Color(0xFFDDF1F7).copy(alpha = 0.34f), Color(0xFFDDF1F7).copy(alpha = 0.07f))
    else listOf(Color.White.copy(alpha = 0.95f), Color(0xFF0E2430).copy(alpha = 0.13f)),
)

@Composable
internal fun GlassPane(modifier: Modifier = Modifier, radius: Dp = 28.dp, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.frostedGlass(radius)) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) { content() }
    }
}

// ---------- 冰板：列表、分組與訊息 ----------

@Composable
internal fun icePanelColor(): Color = if (isDarkIce()) Color(0xFFBFE3EF).copy(alpha = 0.07f) else Color.White.copy(alpha = 0.66f)

@Composable
internal fun icePanelBorder(): Brush {
    val dark = isDarkIce()
    return remember(dark) { rimBrush(dark) }
}

/** 半透明冰板。不裁切內容，超長訊息也不會產生離屏圖層或影響觸控。 */
@Composable
internal fun Modifier.icePanel(shape: Shape = RoundedCornerShape(24.dp), color: Color = icePanelColor()): Modifier =
    background(color, shape).border(1.dp, icePanelBorder(), shape)

// ---------- 氛圍底與海報 ----------

/** 把 hashCode 打散；連號的 id 雜湊值也連號，不打散就會全部撞成同一色。 */
private fun iceMix(seed: String): Int {
    var h = seed.hashCode()
    h = (h xor (h ushr 16)) * 0x45d9f3b
    h = (h xor (h ushr 16)) * 0x45d9f3b
    return h xor (h ushr 16)
}

/** 全螢幕氛圍底的色相：只在湖綠與冰藍之間，不偏紫。 */
internal fun iceHue(seed: String): Float = 168f + Math.floorMod(iceMix(seed), 37)

/** 海報的冰色（色相、飽和度）。彼此拉開，讓人不必看名字也分得出是誰；最後一色是極光邊緣的暮玫。 */
private val IceTones = listOf(150f to 0.34f, 174f to 0.44f, 194f to 0.48f, 214f to 0.44f, 342f to 0.26f)

private fun iceTone(seed: String): Pair<Float, Float> = IceTones[Math.floorMod(iceMix(seed), IceTones.size)]

/** 彈出選單的細邊；深色時選單與背景明度接近，沒有邊就分不出範圍。 */
@Composable
internal fun iceMenuBorder(): BorderStroke = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))

/** 全螢幕氛圍底：底色加三團柔光，靜態繪製。 */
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

/**
 * 海報用的冰面：由 seed 決定的冷色漸層、數片折光與幾道冰裂。
 * 下半部壓暗，讓疊在上面的白字在深淺主題都清楚。
 */
internal fun Modifier.iceSurface(seed: String, fixedHue: Float? = null): Modifier = drawWithCache {
    val random = Random(iceMix(seed))
    // 角色與故事由 seed 分色；資料庫、設定這類固定入口指定色相，維持冰的主調。
    val (hue, sat) = fixedHue?.let { it to 0.46f } ?: iceTone(seed)
    val w = size.width; val h = size.height
    val body = Brush.linearGradient(
        listOf(Color.hsl(hue, sat, 0.54f), Color.hsl((hue + 8f) % 360f, sat + 0.04f, 0.33f), Color.hsl((hue + 14f) % 360f, sat + 0.08f, 0.17f)),
        start = Offset(w * random.nextFloat() * 0.4f, 0f), end = Offset(w, h),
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

/** 私人註記用的虛線框。 */
@Composable
internal fun Modifier.dashedIce(radius: Dp, color: Color = MaterialTheme.colorScheme.outline): Modifier = drawWithContent {
    drawContent()
    val line = 1.25.dp.toPx()
    drawRoundRect(color, Offset(line / 2, line / 2), Size(size.width - line, size.height - line), CornerRadius(radius.toPx()),
        style = Stroke(line, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx()))))
}

// ---------- 訊息面板 ----------

/**
 * 訊息面板的底色 alpha。[opacity] 是使用者設定的泡泡不透明度（0.35–1）；
 * 映射到 0.56–0.92，最透明時文字仍可讀，最不透明時也保留一點冰的通透。
 */
private fun panelAlpha(opacity: Float): Float = 0.56f + (opacity.coerceIn(0.35f, 1f) - 0.35f) / 0.65f * 0.36f

@Composable
internal fun messagePanelColor(opacity: Float): Color =
    (if (isDarkIce()) Color(0xFF16303D) else Color.White).copy(alpha = panelAlpha(opacity))

@Composable
internal fun userPanelColor(opacity: Float): Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = panelAlpha(opacity))
