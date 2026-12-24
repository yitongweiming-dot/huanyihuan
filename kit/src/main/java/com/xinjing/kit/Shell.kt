package com.xinjing.kit

import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect
import android.graphics.Shader as AndroidShader
import android.graphics.RuntimeShader
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.input.pointer.util.VelocityTracker
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.effect
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/* ================= 液态玻璃 ================= */

fun Modifier.glass(radius: Int = 24, alpha: Float = 0.60f): Modifier = this
    .shadow(
        18.dp, RoundedCornerShape(radius.dp),
        ambientColor = Color(0x1F000000), spotColor = Color(0x14000000)
    )
    .clip(RoundedCornerShape(radius.dp))
    .background(
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = min(alpha + 0.26f, 1f)),
                Color.White.copy(alpha = alpha),
                Color.White.copy(alpha = min(alpha + 0.10f, 1f))
            )
        )
    )
    .background(
        Brush.linearGradient(
            listOf(Color(0x33FFFFFF), Color(0x00FFFFFF), Color(0x1AFFFFFF), Color(0x00FFFFFF))
        )
    )
    .border(
        1.dp,
        Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0x99FFFFFF), Color(0x33FFFFFF))),
        RoundedCornerShape(radius.dp)
    )

@Composable
fun PageHeader(title: String, subtitle: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Ink, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Box(Modifier.padding(start = 6.dp).size(7.dp).clip(CircleShape).background(Peach))
            }
            Text(subtitle, color = Ink3, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
        }
        if (action != null) {
            Row(Modifier.glass(100, 0.5f).clickable { onAction() }.padding(horizontal = 14.dp, vertical = 8.dp)) {
                Text(action, color = Ink2, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun Sheet(modifier: Modifier = Modifier, padding: Int = 18, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().glass(24, 0.58f).padding(padding.dp)) { content() }
}

@Composable
fun FilledPill(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .shadow(14.dp, RoundedCornerShape(100.dp), ambientColor = Color(0x33000000), spotColor = Color(0x26000000))
            .clip(RoundedCornerShape(100.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF9B7DFF), Color(0xFF8B6CFF), Color(0xFF7C5CFF))))
            .background(Brush.verticalGradient(listOf(Color(0x59FFFFFF), Color(0x00FFFFFF)), endY = 220f))
            .border(1.dp, Color(0x40FFFFFF), RoundedCornerShape(100.dp))
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SoftPill(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.glass(100, 0.46f).clickable { onClick() }.padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

/* ================= 底部导航（backdrop 液态玻璃） ================= */

private val NAVS = listOf(
    Triple("主页", Icons.Filled.Home, 0),
    Triple("功能", Icons.Filled.Star, 1),
    Triple("记录", Icons.Filled.DateRange, 2),
    Triple("我的", Icons.Filled.Person, 3)
)


private const val SPHERE_AGSL = """
uniform shader content;
uniform float2 uSize;
uniform float uK;
uniform float uEdge;
uniform float uDisp;

half4 main(float2 p) {
    float2 c = uSize * 0.5;
    float2 d = p - c;
    float2 c2 = max(c, float2(1.0, 1.0));
    float2 n = d / c2;
    float r2 = dot(n, n);
    float rr0 = sqrt(r2);
    float edgeBoost = uEdge * smoothstep(0.70, 1.0, rr0);
    float k = 1.0 + uK * r2 + edgeBoost;
    float2 q = c + d * k;
    float rr = sqrt(r2);
    float disp = uDisp * rr * rr;
    float2 dir = rr > 0.0001 ? d / rr : float2(0.0, 0.0);
    float2 q1 = clamp(q + dir * disp, float2(0.5, 0.5), uSize - float2(0.5, 0.5));
    float2 q0 = clamp(q, float2(0.5, 0.5), uSize - float2(0.5, 0.5));
    float2 q2 = clamp(q - dir * disp * 0.8, float2(0.5, 0.5), uSize - float2(0.5, 0.5));
    half4 col;
    col.r = content.eval(q1).r;
    col.g = content.eval(q0).g;
    col.b = content.eval(q2).b;
    col.a = content.eval(q0).a;
    return col;
}
"""

private val GlassTint = Color(0xFFFAF7F2).convert(ColorSpaces.DisplayP3)
private val GlassHi = Color(0xFFFFF8E7).convert(ColorSpaces.DisplayP3)
private val GlassShadow = Color(0xFF1A1416).convert(ColorSpaces.DisplayP3)

private fun contrastMatrix(c: Float): ColorMatrix {
    val t = (1f - c) * 127.5f
    return ColorMatrix(
        floatArrayOf(
            c, 0f, 0f, 0f, t,
            0f, c, 0f, 0f, t,
            0f, 0f, c, 0f, t,
            0f, 0f, 0f, 1f, 0f
        )
    )
}

@Composable
fun BottomNav(
    current: Int,
    onPick: (Int) -> Unit,
    backdrop: Backdrop,
    haptics: Boolean,
    scrolling: Boolean
) {
    val density = LocalDensity.current
    val ctx = LocalContext.current
    val vibrator = remember { ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator }

    var dragging by remember { mutableStateOf(false) }
    var tilt by remember { mutableFloatStateOf(0f) }
    var liveIdx by remember { mutableIntStateOf(current) }
    var posX by remember { mutableFloatStateOf(0f) }
    var rawX by remember { mutableFloatStateOf(0f) }
    var velX by remember { mutableFloatStateOf(0f) }
    var specTarget by remember { mutableFloatStateOf(0f) }

    fun tick() {
        if (!haptics) return
        val v = vibrator ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= 29) {
                v.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            } else {
                v.vibrate(VibrationEffect.createOneShot(8, 60))
            }
        }
    }

    fun click() {
        if (!haptics) return
        val v = vibrator ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= 29) {
                v.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else {
                v.vibrate(VibrationEffect.createOneShot(6, 50))
            }
        }
    }

    fun settle() {
        if (!haptics) return
        val v = vibrator ?: return
        runCatching { v.vibrate(VibrationEffect.createOneShot(15, 80)) }
    }

    val contrast = remember { ColorMatrixColorFilter(contrastMatrix(1.15f)) }

    Box(
        Modifier
            .fillMaxWidth()
            .offset(y = 10.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val padDp = 6.dp
            val barH = 64.dp
            val itemH = 52.dp
            val itemW = (maxWidth - padDp * 2) / NAVS.size
            val itemPx = with(density) { itemW.toPx() }
            val padPx = with(density) { padDp.toPx() }
            val maxPx = with(density) { (maxWidth - padDp * 2 - itemW).toPx() }
            val topPx = with(density) { padDp.toPx() }
            val edgeTol = itemPx * 0.35f

            val barBlurPx = with(density) { if (scrolling) 36.dp.toPx() else 44.dp.toPx() }
            val barBlurX = barBlurPx * 1.15f
            val softBlurPx = with(density) { 8.dp.toPx() }
            val blurMaxPx = with(density) { 40.dp.toPx() }
            val blurMinPx = with(density) { 30.dp.toPx() }
            val lensHBase = with(density) { 8.dp.toPx() }
            val lensABase = with(density) { 16.dp.toPx() }
            val specMax = with(density) { 4.dp.toPx() }
            val shadowMaxDp = 24.dp

            LaunchedEffect(dragging, current, itemPx) {
                if (!dragging && itemPx > 0f) {
                    animate(
                        initialValue = posX,
                        targetValue = itemPx * current,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f)
                    ) { v, _ -> posX = v }
                }
            }
            LaunchedEffect(current) { if (!dragging) liveIdx = current }

            val press by animateFloatAsState(if (dragging) 1f else 0f, tween(120), label = "press")
            val specShift by animateFloatAsState(
                targetValue = specTarget,
                animationSpec = spring(dampingRatio = 0.45f, stiffness = 1200f),
                label = "spec"
            )
            val sc by animateFloatAsState(if (dragging) 1.05f else 1f, tween(100), label = "sc")
            val rot by animateFloatAsState(if (dragging) tilt else 0f, spring(dampingRatio = 0.65f), label = "rot")

            val blurPx = blurMinPx + (blurMaxPx - blurMinPx) * press
            val lensH = lensHBase + with(density) { 6.dp.toPx() } * press
            val lensA = lensABase + with(density) { 10.dp.toPx() } * press
            val surfaceAlpha = 0.16f - 0.04f * press
            val specAlpha = 0.28f + 0.14f * press

            // ---------- 底栏外框：单层轻糊 + 极淡填充 + 1dp 描边 ----------
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(barH)
                    .shadow(
                        elevation = 18.dp,
                        shape = Capsule(),
                        ambientColor = Color.Black.copy(alpha = 0.08f),
                        spotColor = Color.Black.copy(alpha = 0.08f)
                    )
                    .clip(Capsule())
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { Capsule() },
                        effects = {
                            effect(
                                RenderEffect.createBlurEffect(
                                    barBlurX * 0.55f,
                                    barBlurPx * 0.55f,
                                    AndroidShader.TileMode.CLAMP
                                )
                            )
                        },
                        highlight = null,
                        shadow = null,
                        onDrawSurface = { drawRect(Color.White.copy(alpha = 0.08f)) }
                    )
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.18f),
                                Color.White.copy(alpha = 0.05f)
                            )
                        ),
                        Capsule()
                    )
            )

            // ---------- 滑块：薄膜（纯绘制，不采样背景） ----------
            Box(
                Modifier
                    .offset { IntOffset((posX + padPx).roundToInt(), topPx.roundToInt()) }
                    .width(itemW)
                    .height(itemH)
                    .shadow(
                        elevation = 5.dp + 6.dp * press,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = Color.Black.copy(alpha = 0.06f + 0.06f * press),
                        spotColor = Color.Black.copy(alpha = 0.06f + 0.06f * press)
                    )
                    .graphicsLayer {
                        rotationZ = rot
                        scaleX = sc
                        scaleY = sc
                    }
                    .drawWithCache {
                        val cr = CornerRadius(26.dp.toPx(), 26.dp.toPx())
                        val ring = 1.4.dp.toPx()
                        val disp = 0.6.dp.toPx()
                        val fill = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.11f),
                                Color.White.copy(alpha = 0.045f)
                            )
                        )
                        val topRim = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.55f), Color.Transparent),
                            startY = 0f,
                            endY = size.height * 0.62f
                        )
                        onDrawBehind {
                            // 第一层：极淡填充，只给一点存在感
                            drawRoundRect(brush = fill, cornerRadius = cr)
                            // 第二层：边缘色散环 —— R 外扩 / B 内缩 0.6dp
                            drawRoundRect(
                                color = Color(0xFFFF3B5C).copy(alpha = 0.16f),
                                topLeft = Offset(-disp, 0f),
                                size = Size(size.width + disp * 2f, size.height),
                                cornerRadius = cr,
                                style = Stroke(ring)
                            )
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.20f),
                                cornerRadius = cr,
                                style = Stroke(ring)
                            )
                            drawRoundRect(
                                color = Color(0xFF35C8FF).copy(alpha = 0.16f),
                                topLeft = Offset(disp, 0f),
                                size = Size(size.width - disp * 2f, size.height),
                                cornerRadius = cr,
                                style = Stroke(ring)
                            )
                            // 第三层：顶部高光描边
                            drawRoundRect(
                                brush = topRim,
                                cornerRadius = cr,
                                style = Stroke(ring)
                            )
                        }
                    }
            )

            // 图标行：最上层，不参与任何光学处理
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(barH)
                    .padding(horizontal = padDp, vertical = padDp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NAVS.forEach { (label, icon, idx) ->
                    val on = idx == liveIdx
                    val iconScale by animateFloatAsState(if (on) 1.0f else 0.94f, tween(200), label = "is")
                    val lift by animateDpAsState(if (on) (-2).dp else 0.dp, tween(200), label = "lift")
                    Column(
                        Modifier
                            .weight(1f)
                            .height(itemH),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (on) Color(0xDE000000) else Color(0x8A000000),
                            modifier = Modifier
                                .size(20.dp)
                                .offset(y = lift)
                                .graphicsLayer { scaleX = iconScale; scaleY = iconScale }
                        )
                        Text(
                            label,
                            color = if (on) Color(0xDE000000) else Color(0x8A000000),
                            fontSize = 11.sp,
                            fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                }
            }

            // 手势层：最上层，独占指针 —— 横向拖动 + 点击都在这里判定
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(barH)
                    .pointerInput(itemPx, maxPx) {
                        val slop = viewConfiguration.touchSlop
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val startX = down.position.x
                            val startY = down.position.y
                            var horiz: Boolean? = null
                            var lastX = startX
                            var dragStarted = false

                            while (true) {
                                val ev = awaitPointerEvent()
                                val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                val dx = ch.position.x - startX
                                val dy = ch.position.y - startY
                                if (horiz == null && (abs(dx) > slop || abs(dy) > slop)) {
                                    horiz = abs(dx) > abs(dy)
                                    if (horiz == true) {
                                        dragStarted = true
                                        dragging = true
                                        rawX = startX - padPx - itemPx / 2f
                                        posX = rawX.coerceIn(0f, maxPx)
                                        velX = 0f
                                        tick()
                                    }
                                }
                                if (dragStarted) {
                                    ch.consume()
                                    val step = ch.position.x - lastX
                                    lastX = ch.position.x
                                    rawX += step
                                    val target = when {
                                        rawX < 0f -> rawX * 0.25f
                                        rawX > maxPx -> maxPx + (rawX - maxPx) * 0.25f
                                        else -> rawX
                                    }
                                    posX += (target - posX) * 0.35f
                                    velX = velX * 0.7f + step * 0.3f
                                    tilt = (velX * 1.6f).coerceIn(-6f, 6f)
                                    specTarget = (velX * 1.2f).coerceIn(-specMax, specMax)
                                    val ni =
                                        ((posX.coerceIn(0f, maxPx) + itemPx / 2f) / itemPx).toInt()
                                            .coerceIn(0, NAVS.lastIndex)
                                    if (ni != liveIdx) {
                                        liveIdx = ni
                                        click()
                                    }
                                }
                                if (!ch.pressed) break
                            }

                            if (dragStarted) {
                                dragging = false
                                tilt = 0f
                                specTarget = 0f
                                val ni =
                                    ((posX.coerceIn(0f, maxPx) + itemPx / 2f) / itemPx).toInt()
                                        .coerceIn(0, NAVS.lastIndex)
                                liveIdx = ni
                                onPick(ni)
                                settle()
                            } else {
                                val i = (((startX - padPx) / itemPx).toInt())
                                    .coerceIn(0, NAVS.lastIndex)
                                liveIdx = i
                                onPick(i)
                                click()
                            }
                        }
                    }
            )
        }
    }
}

/* ================= 记录页 ================= */

@Composable
fun RecTab(stats: KitStats, onOpenTool: (String) -> Unit, onEnable: () -> Unit, onClear: () -> Unit) {
    WarmPage {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 118.dp)
        ) {
            PageHeader("记录", "哪个方法对我真的有用")

            Spacer(Modifier.height(16.dp))
            if (!stats.enabled) {
                Sheet(padding = 20) {
                    Column(Modifier.fillMaxWidth()) {
                        Text("记录还没打开", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "打开后，每次做完只记一条「这个对我有用 / 没用」，不记时间、不记内容、不上传。攒上几次，这里就会告诉你哪种最管用。",
                            color = Ink2, fontSize = 12.sp, lineHeight = 19.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Spacer(Modifier.height(14.dp))
                        FilledPill("打开记录", Modifier.fillMaxWidth(), onEnable)
                    }
                }
            } else {
                val recent = remember { runCatching { stats.recentList() }.getOrDefault(emptyList()) }
                val rank = remember { runCatching { stats.ranking() }.getOrDefault(emptyList()) }

                if (recent.isEmpty() && rank.isEmpty()) {
                    Sheet(padding = 20) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("还没有记录", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "做完一次练习，在这里点一下「有用」，就会出现在这儿。",
                                color = Ink2, fontSize = 12.sp, lineHeight = 19.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }

                if (rank.isNotEmpty()) {
                    Text("最有效的", color = Ink3, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Sheet(padding = 6) {
                        rank.take(5).forEachIndexed { i, r ->
                            val t = runCatching { Kit.tool(r.first) }.getOrNull()
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenTool(r.first) }
                                    .padding(horizontal = 12.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${i + 1}",
                                    color = if (i == 0) Peach else Ink3,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(26.dp)
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(t?.name ?: r.first, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                    Text(
                                        "有用 ${r.second} 次 · 没用 ${r.third} 次",
                                        color = Ink3, fontSize = 11.sp,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                                Text("→", color = Ink3, fontSize = 14.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                }

                if (recent.isNotEmpty()) {
                    Text("最近做过", color = Ink3, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Sheet(padding = 6) {
                        recent.take(6).forEach { id ->
                            val t = runCatching { Kit.tool(id) }.getOrNull()
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenTool(id) }
                                    .padding(horizontal = 12.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(t?.name ?: id, color = Ink, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                Text("再练一次 →", color = Peach, fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                }

                SoftPill("清空全部记录", Modifier.fillMaxWidth(), onClear)
            }
        }
    }
}

/* ================= 我的页 ================= */

@Composable
fun MineTab(
    voiceOn: Boolean,
    onVoice: () -> Unit,
    haptics: Boolean,
    onHaptics: () -> Unit,
    stats: KitStats,
    onDial: () -> Unit
) {
    WarmPage {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 118.dp)
        ) {
            PageHeader("我的", "缓一缓 v2.1 · 纯离线")

            Spacer(Modifier.height(16.dp))
            Sheet(padding = 20) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.mipmap.ic_launcher),
                        contentDescription = null,
                        modifier = Modifier.size(60.dp).clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("缓一缓", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "不联网 · 不要账号 · 不诊断",
                            color = Ink3, fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text("体验", color = Ink3, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Sheet(padding = 4) {
                SettingRow("语音引导", if (voiceOn) "开" else "关", onVoice)
                HLine()
                SettingRow("震动反馈", if (haptics) "开" else "关", onHaptics)
            }

            Spacer(Modifier.height(18.dp))
            Text("数据", color = Ink3, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Sheet(padding = 4) {
                SettingRow("本地记录", if (stats.enabled) "开" else "关") {
                    stats.enabled = !stats.enabled
                }
            }

            Spacer(Modifier.height(18.dp))
            Text("紧急出口", color = Ink3, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Sheet {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("实在撑不住，打电话", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "全国心理援助热线 12356", color = Ink2, fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    FilledPill("拨打") { onDial() }
                }
            }

            Spacer(Modifier.height(18.dp))
            Sheet {
                Text(
                    "这个 App 不诊断、不替代专业帮助。它只是把几种当场能做的小动作排好顺序，让你在难的时候不用自己想下一步。",
                    color = Ink2, fontSize = 12.sp, lineHeight = 19.sp
                )
            }

            Spacer(Modifier.height(20.dp))
            Text(
                "缓一缓 2.1 · 无网络权限",
                color = Ink3, fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun SettingRow(label: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 14.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Ink, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text(value, color = Ink2, fontSize = 14.sp)
    }
}

@Composable
private fun HLine() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x14000000)))
}

/* ================= 分段控件 ================= */

@Composable
fun Segmented(labels: List<String>, current: Int, onPick: (Int) -> Unit) {
    Box(Modifier.fillMaxWidth().glass(100, 0.50f).padding(5.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val w = maxWidth / labels.size
            val x by animateDpAsState(
                targetValue = w * current,
                animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMediumLow),
                label = "seg"
            )
            Box(
                Modifier
                    .offset(x = x)
                    .width(w)
                    .height(38.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF9B7DFF), Color(0xFF7C5CFF))))
                    .background(Brush.verticalGradient(listOf(Color(0x4DFFFFFF), Color(0x00FFFFFF))))
                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(100.dp))
            )
            Row(Modifier.fillMaxWidth()) {
                labels.forEachIndexed { i, l ->
                    Box(
                        Modifier.weight(1f).height(38.dp).clickable { onPick(i) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            l,
                            color = if (i == current) Color.White else Ink2,
                            fontSize = 13.sp,
                            fontWeight = if (i == current) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}
