package com.junko.junkodaily.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min

/**
 * 正文末尾拼上 [suffix]。划线只扫过正文，停在后缀之前。
 * [onClick] 为空时只显示，不响应点击。
 */
@Composable
fun SweepStrikeText(
    text: String,
    suffix: String,
    struck: Boolean,
    style: TextStyle,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val progress = remember { Animatable(if (struck) 1f else 0f) }
    LaunchedEffect(struck) {
        progress.animateTo(
            targetValue = if (struck) 1f else 0f,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        )
    }
    val strikeProgress = progress.value
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    val interactionSource = remember { MutableInteractionSource() }
    val gesture = if (onClick != null || onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = { onClick?.invoke() },
            onLongClick = onLongClick,
        )
    } else {
        Modifier
    }
    val lineColor = if (style.color == Color.Unspecified) Color.Unspecified else style.color
    Text(
        text = text + suffix,
        style = style,
        onTextLayout = { layoutResult = it },
        modifier = modifier
            .then(gesture)
            .drawBehind {
                val layout = layoutResult ?: return@drawBehind
                if (strikeProgress <= 0f || lineColor == Color.Unspecified) return@drawBehind
                val segments = strikeSegments(layout, text.length)
                if (segments.isEmpty()) return@drawBehind
                var total = 0f
                for (index in segments.indices) {
                    total += segments[index].right - segments[index].left
                }
                var remaining = total * strikeProgress
                val stroke = 1.5.dp.toPx()
                for (index in segments.indices) {
                    val segment = segments[index]
                    val width = segment.right - segment.left
                    if (remaining <= 0f) break
                    val drawn = min(width, remaining)
                    drawLine(
                        color = lineColor,
                        start = Offset(segment.left, segment.y),
                        end = Offset(segment.left + drawn, segment.y),
                        strokeWidth = stroke,
                    )
                    remaining -= width
                }
            },
    )
}

private data class StrikeSegment(val left: Float, val right: Float, val y: Float)

private fun strikeSegments(layout: TextLayoutResult, bodyLength: Int): List<StrikeSegment> {
    if (bodyLength <= 0 || layout.lineCount == 0) return emptyList()
    val textLength = layout.layoutInput.text.length
    if (textLength == 0) return emptyList()
    val lastBody = (bodyLength - 1).coerceAtMost(textLength - 1)
    val lastLine = layout.getLineForOffset(lastBody)
    val segments = ArrayList<StrikeSegment>(lastLine + 1)
    for (line in 0..lastLine) {
        val lineStart = layout.getLineStart(line)
        if (lineStart >= bodyLength || lineStart >= textLength) continue
        val visibleEnd = layout.getLineEnd(line, true)
        if (visibleEnd <= lineStart) continue
        val endOffset = min(visibleEnd, bodyLength)
        if (endOffset <= lineStart) continue
        // 换行处的光标在下一行行首，用它量宽度会把满行收成 0，横线就只剩最后一行。
        val left: Float
        val right: Float
        if (visibleEnd <= bodyLength) {
            left = layout.getLineLeft(line)
            right = layout.getLineRight(line)
        } else {
            val startBox = layout.getBoundingBox(lineStart)
            val endBox = layout.getBoundingBox((endOffset - 1).coerceAtMost(textLength - 1))
            left = min(startBox.left, endBox.left)
            right = max(startBox.right, endBox.right)
        }
        if (right - left < 0.5f) continue
        val top = layout.getLineTop(line)
        val bottom = layout.getLineBottom(line)
        segments += StrikeSegment(
            left = left,
            right = right,
            y = top + (bottom - top) * 0.56f,
        )
    }
    return segments
}
