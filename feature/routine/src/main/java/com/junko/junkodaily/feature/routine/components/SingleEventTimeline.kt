package com.junko.junkodaily.feature.routine.components

import android.graphics.BitmapFactory
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.junko.junkodaily.core.common.LocalNoteImageDefaultExpanded
import com.junko.junkodaily.core.common.SoundManager
import com.junko.junkodaily.core.common.rememberClickHaptic
import com.junko.junkodaily.core.designsystem.ContainerLowest
import com.junko.junkodaily.core.designsystem.OnSurface
import com.junko.junkodaily.core.designsystem.fadedOneLevel
import com.junko.junkodaily.core.designsystem.icons.AppIcons
import com.junko.junkodaily.core.designsystem.property.PresetShape
import com.junko.junkodaily.core.designsystem.toComposeColor
import com.junko.junkodaily.core.model.RoutineCardWithLog
import com.junko.junkodaily.feature.routine.LocalHandler
import com.junko.junkodaily.feature.routine.R
import com.junko.junkodaily.feature.routine.RoutineContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val TimelineIconSize = 18.dp
private val TimelineAppearRise = 24.dp
private val TimelineRowVerticalPadding = 12.dp

@Composable
internal fun RoutineCardActionMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    item: RoutineCardWithLog,
    onUncheck: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val handler = LocalHandler.current
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        offset = DpOffset(x = 0.dp, y = 8.dp),
        shape = MaterialTheme.shapes.large,
        containerColor = ContainerLowest
    ) {
        if (item.isCompleted) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.cancel_check_in)) },
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.undo),
                        contentDescription = stringResource(R.string.cancel_check_in),
                        tint = OnSurface
                    )
                },
                onClick = {
                    onDismissRequest()
                    onUncheck()
                }
            )
        }
        DropdownMenuItem(
            text = { Text(stringResource(R.string.edit_card)) },
            leadingIcon = {
                Icon(
                    painter = painterResource(AppIcons.edit),
                    contentDescription = stringResource(R.string.edit_card),
                    tint = OnSurface
                )
            },
            onClick = {
                onDismissRequest()
                onEdit()
            }
        )
        DropdownMenuItem(
            text = {
                Text(
                    text = stringResource(
                        if (item.hidden) R.string.unhide_card else R.string.hide_card
                    )
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(
                        if (item.hidden) {
                            R.drawable.visibility_24px
                        } else {
                            R.drawable.visibility_off_24px
                        }
                    ),
                    contentDescription = stringResource(
                        if (item.hidden) R.string.unhide_card else R.string.hide_card
                    ),
                    tint = OnSurface
                )
            },
            onClick = {
                onDismissRequest()
                handler(
                    RoutineContract.Intent.SetCardHidden(
                        cardId = item.cardId,
                        hidden = !item.hidden
                    )
                )
            }
        )
        DropdownMenuItem(
            text = {
                Text(
                    text = stringResource(R.string.delete_card),
                    color = MaterialTheme.colorScheme.error
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(AppIcons.delete),
                    contentDescription = stringResource(R.string.delete_card),
                    tint = MaterialTheme.colorScheme.error
                )
            },
            colors = MenuDefaults.itemColors(
                textColor = MaterialTheme.colorScheme.error,
                leadingIconColor = MaterialTheme.colorScheme.error
            ),
            onClick = {
                onDismissRequest()
                onDelete()
            }
        )
    }
}

@Composable
internal fun SingleEventTimeline(
    events: List<RoutineCardWithLog>,
    currentDate: LocalDate,
    isLandscape: Boolean,
    activeBackCardId: Long?,
    trackFirstRowBounds: Boolean,
    soundManager: SoundManager,
    onCompletedCardClick: (RoutineCardWithLog, LocalDate, Rect) -> Unit,
    onEditClick: (RoutineCardWithLog) -> Unit,
    onDeleteClick: (Long) -> Unit,
    onFirstRowPositioned: (Rect) -> Unit,
    onMenuExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        events.forEachIndexed { index, item ->
            key(item.cardId) {
                SingleEventTimelineRow(
                    item = item,
                    index = index,
                    currentDate = currentDate,
                    isLandscape = isLandscape,
                    isFirst = index == 0,
                    isLast = index == events.lastIndex,
                    concealed = activeBackCardId == item.cardId,
                    reportBounds = trackFirstRowBounds && index == 0,
                    soundManager = soundManager,
                    onCompletedCardClick = onCompletedCardClick,
                    onEditClick = onEditClick,
                    onDeleteClick = onDeleteClick,
                    onFirstRowPositioned = onFirstRowPositioned,
                    onMenuExpandedChange = onMenuExpandedChange,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SingleEventTimelineRow(
    item: RoutineCardWithLog,
    index: Int,
    currentDate: LocalDate,
    isLandscape: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    concealed: Boolean,
    reportBounds: Boolean,
    soundManager: SoundManager,
    onCompletedCardClick: (RoutineCardWithLog, LocalDate, Rect) -> Unit,
    onEditClick: (RoutineCardWithLog) -> Unit,
    onDeleteClick: (Long) -> Unit,
    onFirstRowPositioned: (Rect) -> Unit,
    onMenuExpandedChange: (Boolean) -> Unit,
) {
    val handler = LocalHandler.current
    val performCheckInHaptic = rememberClickHaptic()
    val latestItem by rememberUpdatedState(item)
    val latestDate by rememberUpdatedState(currentDate)
    val latestOnCompleted by rememberUpdatedState(onCompletedCardClick)
    val latestOnMenuExpanded by rememberUpdatedState(onMenuExpandedChange)
    val density = LocalDensity.current
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val cardColor = item.cardColor.toComposeColor()
    val iconColor = if (item.isCompleted) cardColor else cardColor.fadedOneLevel()
    val lineColor = cardColor.copy(alpha = 0.6f)
    val iconShape = remember(item.cardShape) {
        PresetShape.fromName(item.cardShape).polygon
    }.toShape()
    val timeText = remember(item.isCompleted, item.completedAt, timeFormatter) {
        if (!item.isCompleted) {
            "--:--"
        } else {
            item.completedAt
                ?.atZone(ZoneId.systemDefault())
                ?.format(timeFormatter)
                ?: "--:--"
        }
    }
    val noteImageBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = item.noteImage
    ) {
        value = if (item.noteImage.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(item.noteImage)
                    if (file.exists()) {
                        BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                    } else {
                        null
                    }
                }.getOrNull()
            }
        }
    }
    val coordinates = remember(item.cardId) { RowCoordinates() }
    var iconCenterY by remember { mutableFloatStateOf(0f) }
    var remainingWidthPx by remember { mutableIntStateOf(0) }
    val remainingWidthDp = with(density) { remainingWidthPx.toDp() }
    val appearProgress = remember(item.cardId, currentDate) { Animatable(0f) }
    val animationSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    var isMenuExpanded by remember(item.cardId) { mutableStateOf(false) }

    LaunchedEffect(item.cardId, currentDate) {
        appearProgress.snapTo(0f)
        delay(index * 80L)
        appearProgress.animateTo(
            targetValue = 1f,
            animationSpec = animationSpec
        )
    }

    val dismissMenu = {
        isMenuExpanded = false
        latestOnMenuExpanded(false)
    }
    val openMenu = {
        isMenuExpanded = true
        latestOnMenuExpanded(true)
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned {
                    coordinates.coordinates = it
                    if (reportBounds) onFirstRowPositioned(it.boundsInRoot())
                }
                .graphicsLayer { alpha = if (concealed) 0f else 1f }
                .drawBehind {
                    val progress = appearProgress.value
                    val lineX = TimelineIconSize.toPx() / 2f
                    val centerY = if (iconCenterY > 0f) iconCenterY else size.height / 2f
                    val strokeWidth = 2.dp.toPx()
                    val animatedLineColor = lineColor.copy(alpha = lineColor.alpha * progress)
                    if (!isFirst) {
                        drawLine(
                            color = animatedLineColor,
                            start = Offset(lineX, 0f),
                            end = Offset(lineX, centerY * progress),
                            strokeWidth = strokeWidth
                        )
                    }
                    if (!isLast) {
                        drawLine(
                            color = animatedLineColor,
                            start = Offset(lineX, centerY),
                            end = Offset(lineX, centerY + (size.height - centerY) * progress),
                            strokeWidth = strokeWidth
                        )
                    }
                }
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !concealed,
                    onClick = {
                        val current = latestItem
                        if (current.isCompleted) {
                            latestOnCompleted(
                                current,
                                latestDate,
                                coordinates.boundsInRoot()
                            )
                        } else {
                            soundManager.playWriteSound()
                            performCheckInHaptic()
                            handler(
                                RoutineContract.Intent.UpsertDailyLog(
                                    cardId = current.cardId,
                                    recordDate = latestDate,
                                    isCompleted = true,
                                    completedAt = Instant.now(),
                                    noteText = current.noteText,
                                    noteImage = current.noteImage
                                )
                            )
                        }
                    },
                    onLongClick = { openMenu() }
                )
                .padding(vertical = TimelineRowVerticalPadding),
            contentAlignment = Alignment.TopStart
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val progress = appearProgress.value
                        alpha = progress
                        translationY = (1f - progress) * TimelineAppearRise.toPx()
                    },
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.onGloballyPositioned {
                        iconCenterY = with(density) { TimelineRowVerticalPadding.toPx() } +
                            it.size.height / 2f
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(TimelineIconSize)
                            .clip(iconShape)
                            .background(iconColor)
                    )
                    Spacer(Modifier.width(16.dp))
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "00:00",
                            modifier = Modifier.alpha(0f),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFeatureSettings = "tnum",
                            )
                        )
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = OnSurface,
                                fontFeatureSettings = "tnum",
                            )
                        )
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .onSizeChanged { remainingWidthPx = it.width },
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = item.noteText.ifBlank { item.cardText },
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = OnSurface,
                        )
                    )
                    noteImageBitmap?.let { bitmap ->
                        Spacer(Modifier.height(6.dp))
                        ExpandableNoteImage(
                            cardId = item.cardId,
                            recordDate = currentDate,
                            bitmap = bitmap,
                            maxAvailableWidth = remainingWidthDp,
                            isLandscape = isLandscape,
                            onLongClick = { openMenu() }
                        )
                    }
                }
            }
        }

        RoutineCardActionMenu(
            expanded = isMenuExpanded,
            onDismissRequest = dismissMenu,
            item = item,
            onUncheck = {
                val current = latestItem
                soundManager.playEraserSound()
                handler(
                    RoutineContract.Intent.UpsertDailyLog(
                        cardId = current.cardId,
                        recordDate = latestDate,
                        isCompleted = false,
                        completedAt = Instant.now(),
                        noteText = "",
                        noteImage = ""
                    )
                )
            },
            onEdit = { onEditClick(latestItem) },
            onDelete = { onDeleteClick(latestItem.cardId) },
        )
    }
}

@Composable
private fun ExpandableNoteImage(
    cardId: Long,
    recordDate: LocalDate,
    bitmap: ImageBitmap,
    maxAvailableWidth: Dp,
    isLandscape: Boolean,
    onLongClick: () -> Unit,
) {
    val defaultExpanded = LocalNoteImageDefaultExpanded.current
    var isExpanded by rememberSaveable(cardId, recordDate.toString()) {
        mutableStateOf(defaultExpanded)
    }
    var appliedDefaultOrdinal by rememberSaveable(cardId, recordDate.toString()) {
        mutableIntStateOf(-1)
    }
    val appliedDefault = when (appliedDefaultOrdinal) {
        0 -> false
        1 -> true
        else -> null
    }
    if (appliedDefault != defaultExpanded) {
        appliedDefaultOrdinal = if (defaultExpanded) 1 else 0
        isExpanded = defaultExpanded
    }
    val expandProgress by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "single_event_note_image_expand"
    )

    val effectiveMaxWidth = if (maxAvailableWidth > 0.dp) maxAvailableWidth else 160.dp
    val collapsedSize = 48.dp.coerceAtMost(effectiveMaxWidth)

    val bmpWidth = bitmap.width.toFloat().coerceAtLeast(1f)
    val bmpHeight = bitmap.height.toFloat().coerceAtLeast(1f)

    val expandedWidthFraction = if (isLandscape) {
        if (bmpWidth >= bmpHeight) 0.5f else 1f / 3f
    } else {
        if (bmpWidth >= bmpHeight) 1f else 2f / 3f
    }

    val expandedWidth = (effectiveMaxWidth * expandedWidthFraction).coerceAtLeast(collapsedSize)
    val expandedHeight = expandedWidth * (bmpHeight / bmpWidth)

    val currentWidth = lerp(collapsedSize, expandedWidth, expandProgress)
    val currentHeight = lerp(collapsedSize, expandedHeight, expandProgress)

    Image(
        bitmap = bitmap,
        contentDescription = null,
        modifier = Modifier
            .size(width = currentWidth, height = currentHeight)
            .clip(MaterialTheme.shapes.small)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { isExpanded = !isExpanded },
                onLongClick = onLongClick
            ),
        contentScale = ContentScale.Crop
    )
}

private class RowCoordinates(var coordinates: LayoutCoordinates? = null) {
    fun boundsInRoot(): Rect {
        val coords = coordinates
        return if (coords != null && coords.isAttached) coords.boundsInRoot() else Rect.Zero
    }
}
