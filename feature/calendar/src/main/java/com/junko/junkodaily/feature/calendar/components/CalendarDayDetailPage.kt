package com.junko.junkodaily.feature.calendar.components

import com.junko.junkodaily.core.designsystem.R as R

import android.graphics.BitmapFactory
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.junko.junkodaily.core.common.LocalNoteImageDefaultExpanded
import com.junko.junkodaily.core.common.rememberClickHaptic
import com.junko.junkodaily.core.designsystem.ContainerLowest
import com.junko.junkodaily.core.designsystem.OnSurface
import com.junko.junkodaily.core.designsystem.components.SweepStrikeText
import com.junko.junkodaily.core.designsystem.components.TimeInputDialog
import com.junko.junkodaily.core.designsystem.property.PresetShape
import com.junko.junkodaily.core.designsystem.theme.AppTheme
import com.junko.junkodaily.core.designsystem.toComposeColor
import com.junko.junkodaily.core.model.RoutineCard
import com.junko.junkodaily.core.model.RoutineCardsAndLogs
import com.junko.junkodaily.core.model.RoutineDailyLog
import com.junko.junkodaily.core.model.isTodo
import com.junko.junkodaily.core.model.todoOnDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Immutable
private data class CalendarDayLogItem(
    val card: RoutineCard,
    val log: RoutineDailyLog,
)

@Composable
fun CalendarDayDetailPage(
    selectedDate: LocalDate,
    cardsAndLogs: List<RoutineCardsAndLogs>,
    isLandscape: Boolean,
    onVisibleDateChange: (LocalDate) -> Unit = {},
    onCheckInTimeChange: (RoutineDailyLog, Int, Int) -> Unit = { _, _, _ -> },
    today: LocalDate = LocalDate.now(),
    cardModifier: Modifier = Modifier,
    modifier: Modifier = Modifier,
) {
    val resolvedToday = remember { today }
    // 月份范围钉在点进来的那一天上。之后 selectedDate 会跟着当前页变，不能拿它重新收范围。
    val anchorDate = remember { selectedDate }
    val dates = remember(anchorDate, resolvedToday) {
        monthDatesThroughToday(anchorDate, resolvedToday)
    }
    val initialPage = remember(dates, anchorDate) {
        dates.indexOf(anchorDate).coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { dates.size },
    )
    var editingLog by remember { mutableStateOf<RoutineDailyLog?>(null) }
    var editingSession by remember { mutableIntStateOf(0) }
    val performClickHaptic = rememberClickHaptic()

    LaunchedEffect(pagerState, dates) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            dates.getOrNull(page)?.let(onVisibleDateChange)
        }
    }
    LaunchedEffect(pagerState.currentPage) {
        editingLog = null
    }

    HorizontalPager(
        state = pagerState,
        modifier = modifier.then(cardModifier),
        pageSize = PageSize.Fill,
        pageSpacing = 10.dp,
        beyondViewportPageCount = 1,
        key = { page -> dates[page].toEpochDay() },
    ) { page ->
        // 左右页会提前组合。渐现只在滑到这一页时播，滑出屏幕后再归零，下次进来才重播。
        val playAppearance = pagerState.currentPage == page
        val resetAppearance = !pagerState.isScrollInProgress && pagerState.settledPage != page
        CalendarDayDetailCard(
            selectedDate = dates[page],
            today = resolvedToday,
            cardsAndLogs = cardsAndLogs,
            isLandscape = isLandscape,
            playAppearance = playAppearance,
            resetAppearance = resetAppearance,
            onTimeClick = { log ->
                performClickHaptic()
                editingSession++
                editingLog = log
            },
            modifier = Modifier.fillMaxSize(),
        )
    }
    editingLog?.let { log ->
        val zoned = log.completedAt?.atZone(ZoneId.systemDefault())
        key(log.cardId, log.recordDate, editingSession) {
            TimeInputDialog(
                stateKey = editingSession,
                initialHour = zoned?.hour ?: 0,
                initialMinute = zoned?.minute ?: 0,
                onConfirm = { hour, minute ->
                    onCheckInTimeChange(log, hour, minute)
                    editingLog = null
                },
                onDismiss = { editingLog = null },
            )
        }
    }
}

/** 点进来那天所在的月份，从 1 号到月末；当前月则停在今天。 */
private fun monthDatesThroughToday(anchor: LocalDate, today: LocalDate): List<LocalDate> {
    val month = YearMonth.from(anchor)
    val start = month.atDay(1)
    val monthEnd = month.atEndOfMonth()
    val end = if (monthEnd.isAfter(today)) today else monthEnd
    if (end.isBefore(start)) {
        return listOf(if (anchor.isAfter(today)) today else anchor)
    }
    val dayCount = ChronoUnit.DAYS.between(start, end).toInt() + 1
    return List(dayCount) { offset -> start.plusDays(offset.toLong()) }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CalendarDayDetailCard(
    selectedDate: LocalDate,
    today: LocalDate,
    cardsAndLogs: List<RoutineCardsAndLogs>,
    isLandscape: Boolean,
    playAppearance: Boolean,
    resetAppearance: Boolean,
    onTimeClick: (RoutineDailyLog) -> Unit,
    cardModifier: Modifier = Modifier,
    modifier: Modifier = Modifier,
) {
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val scrollState = rememberScrollState()
    val dayLogItems = remember(cardsAndLogs, selectedDate, today) {
        buildList {
            for (i in cardsAndLogs.indices) {
                val item = cardsAndLogs[i]
                if (item.card.isTodo()) {
                    val log = item.todoOnDate(selectedDate, today) ?: continue
                    add(CalendarDayLogItem(card = item.card, log = log))
                    continue
                }
                val logs = item.logs
                for (j in logs.indices) {
                    val log = logs[j]
                    if (log.isCompleted && log.recordDate == selectedDate) {
                        add(CalendarDayLogItem(card = item.card, log = log))
                    }
                }
            }
        }.sortedWith(
            // 没办结的代办排在事件前面；办结后按完成时间穿插。
            compareBy<CalendarDayLogItem> { it.log.isCompleted }
                .thenBy { it.log.completedAt }
                .thenBy { it.card.id }
        )
    }

    Card(
        modifier = modifier.then(cardModifier),
        colors = CardDefaults.cardColors(
            containerColor = ContainerLowest
        ),
        shape = MaterialTheme.shapes.large
    ) {
        if (dayLogItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 32.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.no_checkin_record),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = OnSurface
                    ),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                val doneSuffix = stringResource(R.string.todo_status_done)
                val openSuffix = stringResource(R.string.todo_status_open)
                dayLogItems.forEachIndexed { index, item ->
                    key(item.card.id) {
                    val log = item.log
                    val card = item.card
                    val cardColor = card.cardColor.toComposeColor()
                    val iconShape = remember(card.cardShape) {
                        PresetShape.fromName(card.cardShape).polygon
                    }.toShape()
                    val timeText = remember(log.completedAt) {
                        log.completedAt
                            ?.atZone(ZoneId.systemDefault())
                            ?.format(timeFormatter)
                            ?: "--:--"
                    }
                    val noteImageBitmap by produceState<ImageBitmap?>(
                        initialValue = null,
                        key1 = log.noteImage
                    ) {
                        value = if (log.noteImage.isBlank()) {
                            null
                        } else {
                            withContext(Dispatchers.IO) {
                                runCatching {
                                    val file = File(log.noteImage)
                                    if (file.exists()) {
                                        BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                                    } else {
                                        null
                                    }
                                }.getOrNull()
                            }
                        }
                    }

                    val isFirst = index == 0
                    val isLast = index == dayLogItems.lastIndex
                    val isTodo = card.isTodo()
                    val useNoteAsTitle = !isTodo && card.singleEventDate != null && log.noteText.isNotBlank()
                    val statusSuffix = when {
                        !isTodo -> null
                        log.isCompleted -> doneSuffix
                        else -> openSuffix
                    }

                    CalendarDayTimelineRow(
                        index = index,
                        cardId = card.id,
                        recordDate = selectedDate,
                        timeText = timeText,
                        cardName = when {
                            isTodo -> log.noteText.ifBlank { card.cardText }
                            useNoteAsTitle -> log.noteText
                            else -> card.cardText
                        },
                        statusSuffix = statusSuffix,
                        struck = isTodo && log.isCompleted,
                        noteText = if (isTodo || useNoteAsTitle) "" else log.noteText,
                        noteImageBitmap = noteImageBitmap,
                        iconShape = iconShape,
                        cardColor = cardColor,
                        isLandscape = isLandscape,
                        isFirst = isFirst,
                        isLast = isLast,
                        showTime = !isTodo || log.isCompleted,
                        playAppearance = playAppearance,
                        resetAppearance = resetAppearance,
                        onTimeClick = if (isTodo && !log.isCompleted) null else ({ onTimeClick(log) }),
                    )
                    }
                }
            }
        }
    }
}

private val TimelineIconSize = 18.dp
private val TimelineAppearRise = 24.dp
private val TimelineRowVerticalPadding = 12.dp

@Composable
private fun CalendarDayTimelineRow(
    index: Int,
    cardId: Long,
    recordDate: LocalDate,
    timeText: String,
    cardName: String,
    statusSuffix: String?,
    struck: Boolean,
    noteText: String,
    noteImageBitmap: ImageBitmap?,
    iconShape: Shape,
    cardColor: Color,
    isLandscape: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    showTime: Boolean,
    playAppearance: Boolean,
    resetAppearance: Boolean,
    onTimeClick: (() -> Unit)?,
) {
    val density = LocalDensity.current
    val lineColor = cardColor.copy(alpha = 0.6f)
    var iconCenterY by remember { mutableFloatStateOf(0f) }
    var remainingWidthPx by remember { mutableIntStateOf(0) }
    val remainingWidthDp = with(density) { remainingWidthPx.toDp() }
    val appearProgress = remember(cardId, recordDate) { Animatable(0f) }
    val animationSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()

    LaunchedEffect(cardId, recordDate, index, playAppearance, resetAppearance) {
        if (resetAppearance) {
            appearProgress.snapTo(0f)
            return@LaunchedEffect
        }
        // 只划过一半又回到这一页时，内容还在，不要重播。
        if (!playAppearance || appearProgress.value >= 1f) return@LaunchedEffect
        appearProgress.snapTo(0f)
        delay(index * 80L)
        appearProgress.animateTo(
            targetValue = 1f,
            animationSpec = animationSpec
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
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
                modifier = Modifier
                    .onGloballyPositioned {
                        iconCenterY = with(density) { TimelineRowVerticalPadding.toPx() } +
                            it.size.height / 2f
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(TimelineIconSize)
                        .clip(iconShape)
                        .background(cardColor)
                )
                if (showTime) {
                    Spacer(Modifier.width(16.dp))
                    Box(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.extraSmall)
                            .then(
                                if (onTimeClick != null) {
                                    Modifier.clickable(onClick = onTimeClick)
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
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
                } else {
                    // 跟标题第一行同高，色块才垂直居中。本身不占宽。
                    Text(
                        text = "\u200b",
                        modifier = Modifier.alpha(0f),
                        style = MaterialTheme.typography.bodyLarge,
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
                val titleStyle = MaterialTheme.typography.bodyLarge.copy(color = OnSurface)
                if (statusSuffix != null) {
                    SweepStrikeText(
                        text = cardName,
                        suffix = statusSuffix,
                        struck = struck,
                        style = titleStyle,
                    )
                } else {
                    Text(
                        text = cardName,
                        style = titleStyle,
                    )
                }
                if (noteText.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = noteText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = OnSurface
                        )
                    )
                }
                noteImageBitmap?.let { bitmap ->
                    Spacer(Modifier.height(6.dp))
                    ExpandableNoteImage(
                        cardId = cardId,
                        recordDate = recordDate,
                        bitmap = bitmap,
                        maxAvailableWidth = remainingWidthDp,
                        isLandscape = isLandscape
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpandableNoteImage(
    cardId: Long,
    recordDate: LocalDate,
    bitmap: ImageBitmap,
    maxAvailableWidth: Dp,
    isLandscape: Boolean,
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
        label = "note_image_expand"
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
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { isExpanded = !isExpanded }
            ),
        contentScale = ContentScale.Crop
    )
}

@Preview
@Composable
private fun Preview() {
    val today = LocalDate.now()
    val sampleCards = listOf(
        RoutineCardsAndLogs(
            card = RoutineCard(
                id = 1,
                cardText = "早起",
                cardColor = 0xFFE57373,
                cardShape = PresetShape.HEART.shapeName
            ),
            logs = listOf(
                RoutineDailyLog(
                    cardId = 1,
                    recordDate = today,
                    isCompleted = true,
                    completedAt = today.atTime(7, 30).atZone(ZoneId.systemDefault()).toInstant(),
                    noteText = "阳光很好"
                )
            )
        ),
        RoutineCardsAndLogs(
            card = RoutineCard(
                id = 2,
                cardText = "喝水",
                cardColor = 0xFF64B5F6,
                cardShape = PresetShape.SUNNY.shapeName
            ),
            logs = listOf(
                RoutineDailyLog(
                    cardId = 2,
                    recordDate = today,
                    isCompleted = true,
                    completedAt = today.atTime(12, 15).atZone(ZoneId.systemDefault()).toInstant()
                )
            )
        ),
        RoutineCardsAndLogs(
            card = RoutineCard(
                id = 3,
                cardText = "阅读",
                cardColor = 0xFF81C784,
                cardShape = PresetShape.CLOVER_4_LEAF.shapeName
            ),
            logs = listOf(
                RoutineDailyLog(
                    cardId = 3,
                    recordDate = today,
                    isCompleted = true,
                    completedAt = today.atTime(21, 5).atZone(ZoneId.systemDefault()).toInstant(),
                    noteText = "今天也完成了"
                ),
                RoutineDailyLog(
                    cardId = 3,
                    recordDate = today.minusDays(1),
                    isCompleted = true
                )
            )
        )
    )
    AppTheme {
        CalendarDayDetailPage(
            selectedDate = today,
            cardsAndLogs = sampleCards,
            isLandscape = false,
            modifier = Modifier.fillMaxSize()
        )
    }
}
