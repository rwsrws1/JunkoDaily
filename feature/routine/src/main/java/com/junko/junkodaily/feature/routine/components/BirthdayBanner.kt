package com.junko.junkodaily.feature.routine.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.junko.junkodaily.core.common.rememberSoundManager
import com.junko.junkodaily.core.designsystem.components.LocalOverlayPortalState
import com.junko.junkodaily.core.designsystem.components.PortalOverlay
import com.junko.junkodaily.core.designsystem.theme.AppTheme
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Month
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private const val BirthdayMessage =
    "今天是纯子的生日，\n祝纯子身体健康，\n天天开心，生日快乐！！！"

private const val MaxBursts = 5
private const val BurstLifetimeNanos = 3_600_000_000L
private const val Gravity = 2600f

private val ConfettiPalette = listOf(
    Color(0xFFFF4D6D),
    Color(0xFFFF8FAB),
    Color(0xFFFFD166),
    Color(0xFFFFF3B0),
    Color(0xFFFFFFFF),
    Color(0xFF7BDFF2),
    Color(0xFFCDB4FF),
    Color(0xFFFF9F1C),
    Color(0xFF80ED99),
    Color(0xFFFF6B6B)
)

private val SparkleStroke = Stroke(width = 2.4f)

private object BirthdayConfettiKey

private fun LocalDate.isJunkoBirthday(): Boolean {
    return month == Month.NOVEMBER && dayOfMonth == 4
}

private class ShellAnchor(
    val xFraction: Float,
    val yPx: Float
)

private class Spark(
    val xFraction: Float,
    val yPx: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val aspect: Float,
    val color: Color,
    val spin: Float,
    val wobbleAmp: Float,
    val wobbleFreq: Float,
    val phase: Float,
    val gravityScale: Float,
    val kind: Int
)

private class FireworkBurst(
    val startNanos: Long,
    val anchors: List<ShellAnchor>,
    val sparks: List<Spark>
)

/**
 * 例行页生日横幅。点击后从屏幕顶端洒下礼花，并播放打卡完成音效，可重复触发。
 */
@Composable
fun BirthdayBanner(
    modifier: Modifier = Modifier
) {
    val isBirthday = LocalInspectionMode.current || LocalDate.now().isJunkoBirthday()
    if (!isBirthday) return

    val soundManager = rememberSoundManager()
    val bursts = remember { mutableStateListOf<FireworkBurst>() }
    val portalState = LocalOverlayPortalState.current

    if (portalState != null) {
        PortalOverlay(key = BirthdayConfettiKey) {
            BirthdayConfettiOverlay(bursts)
        }
    }

    BirthdayBannerFace(
        modifier = modifier,
        onClick = {
            soundManager.playCheerSound()
            if (bursts.size >= MaxBursts) {
                bursts.removeAt(0)
            }
            bursts.add(createFireworkBurst(System.nanoTime()))
        }
    )
}

@Composable
private fun BirthdayBannerFace(
    modifier: Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val transition = rememberInfiniteTransition(label = "birthdayBanner")
    val shimmer by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing)
        ),
        label = "shimmer"
    )
    val twinkle by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )
    val background = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFFBF6),
                Color(0xFFFFE4EE),
                Color(0xFFFFF3D4),
                Color(0xFFFFE8F3)
            )
        )
    }
    val borderBrush = remember {
        Brush.horizontalGradient(
            colors = listOf(
                Color(0xFFFFC1D0),
                Color(0xFFFFE08A),
                Color(0xFFFFF6D4),
                Color(0xFFFFE08A),
                Color(0xFFFFC1D0)
            )
        )
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = Color(0x33C45B73),
                spotColor = Color(0x40C45B73)
            )
            .clip(shape)
            .background(background)
            .border(width = 1.25.dp, brush = borderBrush, shape = shape)
            .clickable {
                scope.launch {
                    scale.snapTo(0.97f)
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawBannerSparkles(twinkle)
            val bandWidth = size.width * 0.28f
            val bandX = size.width * shimmer
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.55f),
                        Color.Transparent
                    ),
                    start = Offset(bandX, 0f),
                    end = Offset(bandX + bandWidth, size.height)
                ),
                topLeft = Offset(bandX, 0f),
                size = Size(bandWidth, size.height)
            )
        }
        Text(
            text = BirthdayMessage,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6D2A3E),
                textAlign = TextAlign.Center,
                lineHeight = 26.sp,
                letterSpacing = 0.4.sp
            )
        )
    }
}

private fun DrawScope.drawBannerSparkles(twinkle: Float) {
    val points = listOf(
        Offset(size.width * 0.07f, size.height * 0.22f) to 3.2f,
        Offset(size.width * 0.12f, size.height * 0.78f) to 2.2f,
        Offset(size.width * 0.93f, size.height * 0.24f) to 3.2f,
        Offset(size.width * 0.88f, size.height * 0.76f) to 2.2f
    )
    points.forEachIndexed { index, (center, radius) ->
        val alpha = if (index % 2 == 0) twinkle else (1.2f - twinkle).coerceIn(0.35f, 1f)
        drawCircle(
            color = Color(0xFFFFC94A).copy(alpha = alpha),
            radius = radius,
            center = center
        )
        drawCircle(
            color = Color(0xFFFF8FAB).copy(alpha = alpha * 0.85f),
            radius = radius * 0.45f,
            center = center + Offset(radius * 1.8f, -radius)
        )
    }
}

@Composable
private fun BirthdayConfettiOverlay(
    bursts: SnapshotStateList<FireworkBurst>
) {
    if (bursts.isEmpty()) return
    var nowNanos by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (isActive && bursts.isNotEmpty()) {
            withFrameNanos { frame ->
                nowNanos = frame
                val deadline = frame - BurstLifetimeNanos
                bursts.removeAll { it.startNanos < deadline }
            }
        }
    }
    Canvas(Modifier.fillMaxSize()) {
        drawFallingConfetti(bursts, nowNanos, size)
    }
}

private fun createFireworkBurst(startNanos: Long): FireworkBurst {
    val random = Random(startNanos)
    val anchors = List(4) {
        ShellAnchor(
            xFraction = 0.08f + random.nextFloat() * 0.84f,
            yPx = random.nextFloat() * 28f
        )
    }
    val sparks = buildList {
        anchors.forEach { anchor ->
            repeat(16) {
                val angle = random.nextFloat() * (2f * PI.toFloat())
                val speed = 70f + random.nextFloat() * 540f
                add(
                    Spark(
                        xFraction = anchor.xFraction,
                        yPx = anchor.yPx,
                        vx = cos(angle) * speed,
                        vy = sin(angle) * speed * 0.42f - 40f,
                        size = 7f + random.nextFloat() * 11f,
                        aspect = 0.45f + random.nextFloat() * 0.45f,
                        color = ConfettiPalette[random.nextInt(ConfettiPalette.size)],
                        spin = random.nextFloat() * 640f - 320f,
                        wobbleAmp = 8f + random.nextFloat() * 22f,
                        wobbleFreq = 3.5f + random.nextFloat() * 5f,
                        phase = random.nextFloat() * 2f * PI.toFloat(),
                        gravityScale = 0.85f + random.nextFloat() * 0.4f,
                        kind = random.nextInt(4)
                    )
                )
            }
        }
        repeat(42) {
            add(
                Spark(
                    xFraction = random.nextFloat(),
                    yPx = -random.nextFloat() * 56f,
                    vx = random.nextFloat() * 100f - 50f,
                    vy = 16f + random.nextFloat() * 240f,
                    size = 6f + random.nextFloat() * 10f,
                    aspect = if (random.nextBoolean()) 0.3f else 0.72f,
                    color = ConfettiPalette[random.nextInt(ConfettiPalette.size)],
                    spin = random.nextFloat() * 520f - 260f,
                    wobbleAmp = 12f + random.nextFloat() * 28f,
                    wobbleFreq = 2.4f + random.nextFloat() * 4.2f,
                    phase = random.nextFloat() * 2f * PI.toFloat(),
                    gravityScale = 0.68f + random.nextFloat() * 0.5f,
                    kind = random.nextInt(3)
                )
            )
        }
    }
    return FireworkBurst(startNanos, anchors, sparks)
}

private fun DrawScope.drawFallingConfetti(
    bursts: List<FireworkBurst>,
    nowNanos: Long,
    canvasSize: Size
) {
    val width = canvasSize.width
    val height = canvasSize.height
    bursts.forEach { burst ->
        val elapsed = (nowNanos - burst.startNanos).coerceAtLeast(0L) / 1_000_000_000f
        if (elapsed <= 0.32f) {
            val fade = 1f - elapsed / 0.32f
            burst.anchors.forEach { anchor ->
                val center = Offset(anchor.xFraction * width, anchor.yPx.coerceAtLeast(8f))
                drawCircle(
                    color = Color(0xFFFFE7A0).copy(alpha = fade * 0.85f),
                    radius = 18f + elapsed * 640f,
                    center = center
                )
                drawCircle(
                    color = Color.White.copy(alpha = fade),
                    radius = 8f + elapsed * 220f,
                    center = center
                )
            }
        }
        burst.sparks.forEach { spark ->
            val wobble = sin(elapsed * spark.wobbleFreq + spark.phase) * spark.wobbleAmp
            val x = spark.xFraction * width + spark.vx * elapsed + wobble
            val y = spark.yPx +
                spark.vy * elapsed +
                0.5f * Gravity * spark.gravityScale * elapsed * elapsed
            if (y > height + 90f || x < -100f || x > width + 100f) return@forEach
            val alpha = when {
                elapsed < 0.05f -> elapsed / 0.05f
                y > height -> ((height + 80f - y) / 80f).coerceIn(0f, 1f)
                else -> 1f
            }
            if (alpha <= 0.02f) return@forEach
            val color = spark.color.copy(alpha = alpha)
            rotate(degrees = spark.spin * elapsed, pivot = Offset(x, y)) {
                when (spark.kind) {
                    0 -> drawCircle(color = color, radius = spark.size * 0.5f, center = Offset(x, y))
                    1 -> drawRect(
                        color = color,
                        topLeft = Offset(
                            x - spark.size * 0.5f,
                            y - spark.size * spark.aspect * 0.5f
                        ),
                        size = Size(spark.size, spark.size * spark.aspect)
                    )
                    2 -> drawRoundRect(
                        color = color,
                        topLeft = Offset(x - spark.size, y - spark.size * 0.16f),
                        size = Size(spark.size * 2f, spark.size * 0.32f),
                        cornerRadius = CornerRadius(spark.size * 0.16f)
                    )
                    else -> drawCircle(
                        color = color,
                        radius = spark.size * 0.42f,
                        center = Offset(x, y),
                        style = SparkleStroke
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun BirthdayBannerPreview() {
    AppTheme {
        BirthdayBanner(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        )
    }
}
