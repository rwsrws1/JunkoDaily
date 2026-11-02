package com.junko.junkodaily.core.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.junko.junkodaily.core.designsystem.Black
import com.junko.junkodaily.core.designsystem.White
import kotlin.math.roundToInt

@Composable
fun OnboardingCenterHint(
    visible: Boolean,
    text: String,
    modifier: Modifier = Modifier,
    showDownArrow: Boolean = false,
    backgroundColor: Color = Black,
    contentColor: Color = White,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "onboarding_center_float")
    val arrowOffsetDp by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrow_float"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(250)) + scaleIn(tween(250), initialScale = 0.85f),
            exit = fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.85f)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = text,
                    modifier = Modifier
                        .drawBehind {
                            val radius = 12.dp.toPx()
                            drawRoundRect(
                                color = backgroundColor,
                                cornerRadius = CornerRadius(radius, radius)
                            )
                            drawRoundRect(
                                color = contentColor.copy(alpha = 0.25f),
                                cornerRadius = CornerRadius(radius, radius),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.labelLarge.copy(color = contentColor)
                )
                if (showDownArrow) {
                    Canvas(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .offset(y = arrowOffsetDp.dp)
                            .size(width = 22.dp, height = 14.dp)
                    ) {
                        val path = Path().apply {
                            moveTo(size.width / 2f, size.height)
                            lineTo(0f, 0f)
                            lineTo(size.width, 0f)
                            close()
                        }
                        drawPath(path = path, color = backgroundColor)
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingBubble(
    visible: Boolean,
    text: String,
    targetBounds: Rect,
    containerBounds: Rect,
    modifier: Modifier = Modifier,
    showArrow: Boolean = true,
    preferAbove: Boolean = false,
    animateHorizontal: Boolean = false,
    backgroundColor: Color = Black,
    contentColor: Color = White,
) {
    if (targetBounds == Rect.Zero || containerBounds == Rect.Zero) return

    val density = LocalDensity.current
    var bubbleSize by remember(text) { mutableStateOf(IntSize.Zero) }

    val infiniteTransition = rememberInfiniteTransition(label = "onboarding_bubble_float")
    val floatOffsetDp by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_offset"
    )

    val marginPx = with(density) { 12.dp.toPx() }
    val arrowWidthPx = with(density) { 14.dp.toPx() }
    val arrowHeightPx = if (showArrow) with(density) { 8.dp.toPx() } else 0f
    val cornerRadiusPx = with(density) { 12.dp.toPx() }
    val gapPx = with(density) { 8.dp.toPx() }
    val floatOffsetPx = with(density) { floatOffsetDp.dp.toPx() }

    val containerWidth = containerBounds.width
    val containerHeight = containerBounds.height
    val targetCenterX = targetBounds.center.x - containerBounds.left
    val targetBottomY = targetBounds.bottom - containerBounds.top
    val targetTopY = targetBounds.top - containerBounds.top

    val canFitAbove = targetTopY - gapPx - bubbleSize.height > marginPx
    val canFitBelow = targetBottomY + gapPx + bubbleSize.height <= containerHeight - marginPx
    val placeAbove = bubbleSize.height > 0 && (
        (preferAbove && canFitAbove) || (!canFitBelow && canFitAbove)
    )

    val maxX = (containerWidth - bubbleSize.width - marginPx).coerceAtLeast(marginPx)
    val baseBubbleX = (targetCenterX - bubbleSize.width / 2f).coerceIn(marginPx, maxX)
    val bubbleX = baseBubbleX + if (animateHorizontal) floatOffsetPx else 0f

    val baseBubbleY = if (placeAbove) {
        targetTopY - gapPx - bubbleSize.height
    } else {
        targetBottomY + gapPx
    }
    val bubbleY = baseBubbleY + if (!animateHorizontal) floatOffsetPx else 0f

    val minArrowX = cornerRadiusPx + arrowWidthPx / 2f
    val maxArrowX = (bubbleSize.width - cornerRadiusPx - arrowWidthPx / 2f).coerceAtLeast(minArrowX)
    val arrowCenterX = (targetCenterX - baseBubbleX).coerceIn(minArrowX, maxArrowX)

    Box(
        modifier = modifier
            .offset {
                IntOffset(
                    x = bubbleX.roundToInt(),
                    y = bubbleY.roundToInt()
                )
            }
            .graphicsLayer {
                alpha = if (bubbleSize == IntSize.Zero) 0f else 1f
            }
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(250)) + scaleIn(tween(250), initialScale = 0.85f),
            exit = fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.85f)
        ) {
            Box(
                modifier = Modifier
                    .onSizeChanged { bubbleSize = it }
                    .drawBehind {
                        val bodyTop = if (!placeAbove) arrowHeightPx else 0f
                        val bodyBottom = if (placeAbove) size.height - arrowHeightPx else size.height
                        val bodyHeight = (bodyBottom - bodyTop).coerceAtLeast(0f)

                        val path = Path().apply {
                            addRoundRect(
                                RoundRect(
                                    rect = Rect(
                                        offset = Offset(0f, bodyTop),
                                        size = Size(size.width, bodyHeight)
                                    ),
                                    cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
                                )
                            )
                            if (showArrow && size.width > 0f) {
                                if (!placeAbove) {
                                    moveTo(arrowCenterX - arrowWidthPx / 2f, bodyTop)
                                    lineTo(arrowCenterX, 0f)
                                    lineTo(arrowCenterX + arrowWidthPx / 2f, bodyTop)
                                    close()
                                } else {
                                    moveTo(arrowCenterX - arrowWidthPx / 2f, bodyBottom)
                                    lineTo(arrowCenterX, size.height)
                                    lineTo(arrowCenterX + arrowWidthPx / 2f, bodyBottom)
                                    close()
                                }
                            }
                        }
                        drawPath(path = path, color = backgroundColor)
                        drawPath(
                            path = path,
                            color = contentColor.copy(alpha = 0.25f),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                    .padding(
                        start = 14.dp,
                        end = 14.dp,
                        top = if (!placeAbove && showArrow) 16.dp else 10.dp,
                        bottom = if (placeAbove && showArrow) 16.dp else 10.dp
                    )
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(color = contentColor)
                )
            }
        }
    }
}
