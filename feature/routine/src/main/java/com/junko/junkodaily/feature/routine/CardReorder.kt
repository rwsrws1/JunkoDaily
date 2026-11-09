package com.junko.junkodaily.feature.routine

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.grid.LazyGridItemInfo
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.unit.dp
import kotlin.coroutines.coroutineContext
import kotlin.math.abs
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.coroutineScope

private const val RoutineCardContentType = "routine_card"

/**
 * 卡片和事件行在根坐标系里的范围。长按这些范围仍交给原来的菜单，其余主要内容背景进入换位。
 */
internal class InteractionBounds {
    private val rects = HashMap<Any, Rect>()
    private val cardIds = HashSet<Long>()
    private val holders = HashMap<Any, Int>()

    fun acquire(key: Any) {
        holders[key] = (holders[key] ?: 0) + 1
    }

    fun release(key: Any) {
        val left = (holders[key] ?: 1) - 1
        if (left > 0) {
            holders[key] = left
            return
        }
        holders.remove(key)
        rects.remove(key)
        if (key is Long) cardIds.remove(key)
    }

    fun updateCard(cardId: Long, bounds: Rect) {
        rects[cardId] = bounds
        cardIds.add(cardId)
    }

    fun updateBlocked(key: Any, bounds: Rect) {
        rects[key] = bounds
    }

    fun blocks(position: Offset): Boolean {
        for (rect in rects.values) {
            if (rect.contains(position)) return true
        }
        return false
    }

    fun cardAt(position: Offset): Long? {
        for (id in cardIds) {
            val rect = rects[id] ?: continue
            if (rect.contains(position)) return id
        }
        return null
    }
}

/**
 * 长按主要内容背景进入换位。按在卡片或事件行上则不拦截，留给原来的菜单。
 */
internal suspend fun PointerInputScope.detectContentLongPress(
    toRoot: (Offset) -> Offset?,
    isBlocked: (Offset) -> Boolean,
    onLongPress: () -> Unit,
) {
    val timeout = viewConfiguration.longPressTimeoutMillis
    val slop = viewConfiguration.touchSlop
    while (coroutineContext[Job]?.isActive != false) {
        val down = awaitPointerEventScope {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
        }
        val root = toRoot(down.position)
        if (root == null || isBlocked(root)) {
            awaitPointerEventScope { awaitAllPointersUp(PointerEventPass.Final) }
            continue
        }
        val pointerId = down.id
        val start = down.position
        val triggered = awaitPointerEventScope {
            withTimeoutOrNull(timeout) {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                    val change = event.changes.firstOrNull { it.id == pointerId }
                    if (change == null || !change.pressed) return@withTimeoutOrNull false
                    if ((change.position - start).getDistance() > slop) return@withTimeoutOrNull false
                }
                @Suppress("UNREACHABLE_CODE")
                false
            } == null
        }
        if (!triggered) continue
        onLongPress()
        awaitPointerEventScope { consumeUntilUp(PointerEventPass.Initial) }
    }
}

/**
 * 按在卡片上则拖动换位；按在空白处不拦截，列表照常滚动。
 * 拖进另一张卡片的范围立刻交换，拖出当前可见范围时列表自动跟着滚。
 */
internal suspend fun PointerInputScope.detectCardDrag(
    gridState: LazyGridState,
    order: () -> List<Long>,
    cardAt: (Offset) -> Long?,
    onDrag: (cardId: Long?, offset: Offset, hoverId: Long?) -> Unit,
    onSwap: (List<Long>) -> Unit,
) {
    val edgeZone = 72.dp.toPx()
    val speedPerSecond = 720.dp.toPx()
    while (coroutineContext[Job]?.isActive != false) {
        val down = awaitPointerEventScope {
            val change = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val hit = cardAt(change.position)
            if (hit != null && hit in order()) change.consume()
            change
        }
        val cardId = cardAt(down.position)
        if (cardId == null || !down.isConsumed || cardId !in order()) {
            awaitPointerEventScope { awaitAllPointersUp(PointerEventPass.Final) }
            continue
        }
        val tracking = DragTracking(cardId = cardId, pointer = down.position)
        onDrag(cardId, Offset.Zero, null)
        coroutineScope {
            val scrollJob = launch {
                var lastFrame = 0L
                while (isActive) {
                    val frame = withFrameNanos { it }
                    val dt = if (lastFrame == 0L) {
                        0f
                    } else {
                        ((frame - lastFrame) / 1_000_000_000f).coerceIn(0f, 0.034f)
                    }
                    lastFrame = frame
                    if (dt == 0f) continue
                    val delta = gridState.autoScrollDelta(
                        cardId = cardId,
                        offset = tracking.offset,
                        pointerY = tracking.pointer.y,
                        edgeZone = edgeZone,
                        maxDelta = speedPerSecond * dt,
                    )
                    if (delta == 0f) continue
                    val consumed = gridState.scrollBy(delta)
                    if (consumed == 0f) continue
                    tracking.offset = tracking.offset.copy(y = tracking.offset.y + consumed)
                    tracking.swapIfEntered(gridState, order, onSwap)
                    onDrag(cardId, tracking.offset, null)
                }
            }
            try {
                awaitPointerEventScope {
                    dragUntilRelease(down, tracking, gridState, order, onSwap, onDrag)
                }
            } finally {
                scrollJob.cancel()
            }
        }
        val settleFrom = tracking.offset
        if (settleFrom.getDistance() > 0.5f) {
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            ) { progress, _ ->
                onDrag(cardId, settleFrom * (1f - progress), null)
            }
        }
        onDrag(null, Offset.Zero, null)
    }
}

private class DragTracking(
    val cardId: Long,
    var pointer: Offset,
) {
    var offset: Offset = Offset.Zero
    private var armed: Boolean = true
    private var lockedTarget: Long? = null

    fun swapIfEntered(
        gridState: LazyGridState,
        order: () -> List<Long>,
        onSwap: (List<Long>) -> Unit,
    ) {
        val targetId = gridState.hoverTarget(cardId, offset)?.key as? Long
        if (targetId == null || targetId != lockedTarget) {
            lockedTarget = null
            armed = true
        }
        if (!armed || targetId == null) return
        val swap = gridState.swapWithHover(cardId, offset, order()) ?: return
        onSwap(swap.order)
        offset = swap.offset
        armed = false
        lockedTarget = targetId
    }
}

private suspend fun AwaitPointerEventScope.dragUntilRelease(
    down: PointerInputChange,
    tracking: DragTracking,
    gridState: LazyGridState,
    order: () -> List<Long>,
    onSwap: (List<Long>) -> Unit,
    onDrag: (cardId: Long?, offset: Offset, hoverId: Long?) -> Unit,
) {
    val pointerId = down.id
    while (true) {
        val event = awaitPointerEvent(PointerEventPass.Initial)
        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
        if (!change.pressed) break
        val delta = change.position - change.previousPosition
        change.consume()
        tracking.pointer = change.position
        if (delta != Offset.Zero) {
            tracking.offset += delta
        }
        tracking.swapIfEntered(gridState, order, onSwap)
        onDrag(tracking.cardId, tracking.offset, null)
    }
}

private fun LazyGridState.autoScrollDelta(
    cardId: Long,
    offset: Offset,
    pointerY: Float,
    edgeZone: Float,
    maxDelta: Float,
): Float {
    val viewport = layoutInfo.viewportSize.height.toFloat()
    if (viewport <= 0f) return 0f
    val dragging = layoutInfo.visibleItemsInfo.firstOrNull { it.key == cardId }
    val centerY = if (dragging == null) {
        pointerY
    } else {
        dragging.offset.y + dragging.size.height / 2f + offset.y
    }
    val topPressure = maxOf(
        edgePressure(pointerY, edgeStart = 0f, edgeEnd = edgeZone, towardStart = true),
        if (centerY < 0f) (abs(centerY) / edgeZone).coerceIn(0f, 1f) else 0f,
    )
    val bottomPressure = maxOf(
        edgePressure(pointerY, edgeStart = viewport - edgeZone, edgeEnd = viewport, towardStart = false),
        if (centerY > viewport) ((centerY - viewport) / edgeZone).coerceIn(0f, 1f) else 0f,
    )
    val pressure = when {
        topPressure == 0f && bottomPressure == 0f -> return 0f
        topPressure >= bottomPressure -> -topPressure
        else -> bottomPressure
    }
    return pressure * maxDelta
}

private fun edgePressure(
    pointer: Float,
    edgeStart: Float,
    edgeEnd: Float,
    towardStart: Boolean,
): Float {
    if (pointer < edgeStart || pointer > edgeEnd) return 0f
    val span = (edgeEnd - edgeStart).coerceAtLeast(1f)
    val distance = if (towardStart) pointer - edgeStart else edgeEnd - pointer
    return (1f - distance / span).coerceIn(0f, 1f)
}

private val LazyGridItemInfo.bounds: Rect
    get() = Rect(
        left = offset.x.toFloat(),
        top = offset.y.toFloat(),
        right = (offset.x + size.width).toFloat(),
        bottom = (offset.y + size.height).toFloat(),
    )

private fun LazyGridState.hoverTarget(cardId: Long, offset: Offset): LazyGridItemInfo? {
    val dragging = layoutInfo.visibleItemsInfo.firstOrNull { it.key == cardId } ?: return null
    val center = dragging.bounds.center + offset
    return layoutInfo.visibleItemsInfo
        .asSequence()
        .filter { it.contentType == RoutineCardContentType && it.key != cardId }
        .filter { it.bounds.contains(center) }
        .minByOrNull { (it.bounds.center - center).getDistance() }
}

private data class Swap(
    val order: List<Long>,
    val offset: Offset,
)

private fun LazyGridState.swapWithHover(
    cardId: Long,
    offset: Offset,
    order: List<Long>,
): Swap? {
    val dragging = layoutInfo.visibleItemsInfo.firstOrNull { it.key == cardId } ?: return null
    val target = hoverTarget(cardId, offset) ?: return null
    val targetId = target.key as? Long ?: return null
    val from = order.indexOf(cardId)
    val to = order.indexOf(targetId)
    if (from < 0 || to < 0 || from == to) return null
    val swapped = order.toMutableList()
    val held = swapped[from]
    swapped[from] = swapped[to]
    swapped[to] = held
    val adjusted = offset + Offset(
        x = (dragging.offset.x - target.offset.x).toFloat(),
        y = (dragging.offset.y - target.offset.y).toFloat(),
    )
    return Swap(swapped, adjusted)
}

private suspend fun AwaitPointerEventScope.awaitAllPointersUp(pass: PointerEventPass) {
    while (true) {
        val event = awaitPointerEvent(pass)
        if (event.changes.none { it.pressed }) break
    }
}

private suspend fun AwaitPointerEventScope.consumeUntilUp(pass: PointerEventPass) {
    while (true) {
        val event = awaitPointerEvent(pass)
        event.changes.forEach { it.consume() }
        if (event.changes.none { it.pressed }) break
    }
}
