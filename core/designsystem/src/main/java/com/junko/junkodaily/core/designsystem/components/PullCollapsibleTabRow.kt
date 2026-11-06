package com.junko.junkodaily.core.designsystem.components

import android.os.SystemClock
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.junko.junkodaily.core.common.rememberClickHaptic
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Stable
class PullCollapsibleHeaderState internal constructor(
    initialExpanded: Boolean,
    private val scope: CoroutineScope,
    defaultHeightPx: Float,
    private val contentScrollSlopPx: Float,
    private val flingVelocityThresholdPx: Float,
    private val onExpandedChange: (Boolean) -> Unit,
    private val onGestureExpandedChange: () -> Unit,
) {
    var expandFraction by mutableFloatStateOf(if (initialExpanded) 1f else 0f)
        private set

    var headerHeightPx by mutableFloatStateOf(defaultHeightPx.coerceAtLeast(1f))
        internal set

    var enabled by mutableStateOf(true)
        internal set

    var expanded by mutableStateOf(initialExpanded)
        internal set

    private var currentTarget by mutableFloatStateOf(if (initialExpanded) 1f else 0f)
    private var animationJob: Job? = null
    private var isDraggingHeader by mutableStateOf(false)
    private var dragStartExpanded by mutableStateOf(initialExpanded)
    private var didScrollContentDownwardInGesture = false
    private var downwardContentConsumedPx = 0f
    private var lastUserScrollTimestampMs = 0L

    /**
     * 阻力：随拉出/收回进度递增阻尼
     */
    private fun calculateDampedFractionDelta(rawDeltaY: Float): Float {
        val height = headerHeightPx.coerceAtLeast(1f)
        val current = expandFraction
        val resistanceMultiplier = if (rawDeltaY > 0f) {
            0.80f - 0.12f * current
        } else {
            0.80f - 0.12f * (1f - current)
        }
        return (rawDeltaY * resistanceMultiplier) / height
    }

    internal fun applyDragDelta(rawDeltaY: Float) {
        if (rawDeltaY == 0f) return
        animationJob?.cancel()
        animationJob = null
        val deltaFraction = calculateDampedFractionDelta(rawDeltaY)
        val newFraction = (expandFraction + deltaFraction).coerceIn(0f, 1f)
        expandFraction = newFraction
        currentTarget = newFraction
    }

    private fun animateToTarget(target: Float) {
        currentTarget = target
        animationJob?.cancel()
        if (expandFraction == target) {
            animationJob = null
            return
        }
        animationJob = scope.launch {
            animate(
                initialValue = expandFraction,
                targetValue = target,
                animationSpec = SnapSpringSpec
            ) { value, _ ->
                expandFraction = value
            }
        }
    }

    internal fun syncExpanded(targetExpanded: Boolean) {
        expanded = targetExpanded
        val target = if (targetExpanded) 1f else 0f
        if (!isDraggingHeader && (currentTarget != target || (animationJob?.isActive != true && expandFraction != target))) {
            animateToTarget(target)
        }
    }

    internal fun settle(velocityY: Float) {
        val wasDragging = isDraggingHeader
        isDraggingHeader = false
        didScrollContentDownwardInGesture = false
        downwardContentConsumedPx = 0f

        val current = expandFraction
        if (!wasDragging && (current == 0f || current == 1f)) {
            return
        }

        val targetExpanded = if (!dragStartExpanded) {
            when {
                velocityY < -flingVelocityThresholdPx -> false
                current >= 0.45f -> true
                current >= 0.20f && velocityY > flingVelocityThresholdPx -> true
                else -> false
            }
        } else {
            when {
                velocityY > flingVelocityThresholdPx -> true
                current <= 0.55f -> false
                current <= 0.80f && velocityY < -flingVelocityThresholdPx -> false
                else -> true
            }
        }

        val targetValue = if (targetExpanded) 1f else 0f
        val changed = expanded != targetExpanded
        expanded = targetExpanded
        if (changed) {
            onGestureExpandedChange()
        }
        onExpandedChange(targetExpanded)
        animateToTarget(targetValue)
    }

    internal fun cancelGestureIfDisabled() {
        if (isDraggingHeader || (expandFraction > 0f && expandFraction < 1f)) {
            settle(0f)
        } else {
            didScrollContentDownwardInGesture = false
            downwardContentConsumedPx = 0f
        }
    }

    val nestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (!enabled) return Offset.Zero
            if (source != NestedScrollSource.UserInput) return Offset.Zero

            val now = SystemClock.uptimeMillis()
            if (now - lastUserScrollTimestampMs > 140L && !isDraggingHeader) {
                didScrollContentDownwardInGesture = false
                downwardContentConsumedPx = 0f
            }
            lastUserScrollTimestampMs = now

            val deltaY = available.y
            if (deltaY == 0f) return Offset.Zero

            if (isDraggingHeader) {
                applyDragDelta(deltaY)
                return Offset(0f, deltaY)
            }

            // 上滑收回：当 TabRow 已展开或处于半展开时，优先拦截上滑手势收回 TabRow
            if (deltaY < 0f && expandFraction > 0f) {
                isDraggingHeader = true
                dragStartExpanded = expandFraction >= 0.5f
                applyDragDelta(deltaY)
                return Offset(0f, deltaY)
            }

            // 若 TabRow 正在动画过渡中（0f < expandFraction < 1f）且用户下滑，也直接接管
            if (deltaY > 0f && expandFraction > 0f && expandFraction < 1f) {
                isDraggingHeader = true
                dragStartExpanded = expanded
                applyDragDelta(deltaY)
                return Offset(0f, deltaY)
            }

            return Offset.Zero
        }

        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource
        ): Offset {
            if (!enabled) return Offset.Zero
            // 严禁页面内容的滑动惯性（SideEffect / Fling）拉出或收回 TabRow
            if (source != NestedScrollSource.UserInput) return Offset.Zero

            val now = SystemClock.uptimeMillis()
            lastUserScrollTimestampMs = now

            if (isDraggingHeader) {
                if (available.y != 0f) {
                    applyDragDelta(available.y)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            // 如果子列表消费了下滑距离（说明页面内容原本不在顶部，正在向顶部滚动），
            // 记录本次手势为内容滚动手势，到达顶部后不能直接被顺势拉出，需到顶部后再下滑才拉出
            if (consumed.y > 0f) {
                downwardContentConsumedPx += consumed.y
                if (downwardContentConsumedPx > contentScrollSlopPx) {
                    didScrollContentDownwardInGesture = true
                }
            } else if (consumed.y < 0f) {
                // 用户正在向上滑浏览内容，同样不允许在同一手势中拉出
                didScrollContentDownwardInGesture = true
            }

            if (available.y > 0f && !didScrollContentDownwardInGesture) {
                if (expandFraction < 1f) {
                    isDraggingHeader = true
                    dragStartExpanded = expandFraction >= 0.5f
                    applyDragDelta(available.y)
                    return Offset(0f, available.y)
                }
            }

            return Offset.Zero
        }

        override suspend fun onPreFling(available: Velocity): Velocity {
            val wasDragging = isDraggingHeader
            val partiallyOpen = expandFraction > 0f && expandFraction < 1f
            didScrollContentDownwardInGesture = false
            downwardContentConsumedPx = 0f

            if (wasDragging || partiallyOpen) {
                settle(available.y)
                return Velocity(0f, available.y)
            }
            return Velocity.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            didScrollContentDownwardInGesture = false
            downwardContentConsumedPx = 0f
            if (isDraggingHeader || (expandFraction > 0f && expandFraction < 1f)) {
                settle(0f)
            }
            return Velocity.Zero
        }
    }

    companion object {
        private val SnapSpringSpec = spring<Float>(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        )
    }
}

@Composable
fun rememberPullCollapsibleHeaderState(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    defaultHeight: Dp = 60.dp,
): PullCollapsibleHeaderState {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val currentOnExpandedChange by rememberUpdatedState(onExpandedChange)
    val performToggleHaptic = rememberClickHaptic()
    val currentToggleHaptic by rememberUpdatedState(performToggleHaptic)

    val defaultHeightPx = with(density) { defaultHeight.toPx() }
    val contentScrollSlopPx = with(density) { 10.dp.toPx() }
    val flingVelocityThresholdPx = with(density) { 550.dp.toPx() }

    val state = remember {
        PullCollapsibleHeaderState(
            initialExpanded = expanded,
            scope = scope,
            defaultHeightPx = defaultHeightPx,
            contentScrollSlopPx = contentScrollSlopPx,
            flingVelocityThresholdPx = flingVelocityThresholdPx,
            onExpandedChange = { currentOnExpandedChange(it) },
            onGestureExpandedChange = { currentToggleHaptic() }
        )
    }

    state.enabled = enabled
    LaunchedEffect(enabled) {
        if (!enabled) {
            state.cancelGestureIfDisabled()
        }
    }

    LaunchedEffect(expanded) {
        state.syncExpanded(expanded)
    }

    return state
}

@Composable
fun PullCollapsibleHeader(
    state: PullCollapsibleHeaderState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val headerScrollableState = rememberScrollableState { 0f }
    val isVisible = state.expandFraction > 0f || state.expanded

    if (isVisible) {
        Layout(
            content = content,
            modifier = modifier
                .clipToBounds()
                .scrollable(
                    state = headerScrollableState,
                    orientation = Orientation.Vertical,
                    enabled = state.enabled
                )
                .graphicsLayer {
                    alpha = state.expandFraction
                }
        ) { measurables, constraints ->
            val placeable = measurables.firstOrNull()?.measure(
                constraints.copy(minHeight = 0)
            )
            val fullHeight = placeable?.height ?: 0
            if (fullHeight > 0) {
                state.headerHeightPx = fullHeight.toFloat()
            }
            val fraction = state.expandFraction.coerceIn(0f, 1f)
            val currentHeight = (fullHeight * fraction).roundToInt()

            layout(constraints.maxWidth, currentHeight) {
                if (currentHeight > 0 && placeable != null) {
                    placeable.placeRelative(0, currentHeight - fullHeight)
                }
            }
        }
    }
}
