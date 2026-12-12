package com.junko.junkodaily.feature.chart.components

import android.graphics.BitmapFactory
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.material3.ToggleButtonSize
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.junko.junkodaily.core.common.LocalNoteImageDefaultExpanded
import com.junko.junkodaily.core.common.rememberClickHaptic
import com.junko.junkodaily.core.designsystem.ContainerLowest
import com.junko.junkodaily.core.designsystem.OnSurface
import com.junko.junkodaily.core.designsystem.toArgbLong
import com.junko.junkodaily.core.designsystem.components.ImageAreaCard
import com.junko.junkodaily.core.designsystem.components.TimeInputDialog
import com.junko.junkodaily.core.designsystem.isLandscapeMedium
import com.junko.junkodaily.core.designsystem.property.PresetShape
import com.junko.junkodaily.core.designsystem.toComposeColor
import com.junko.junkodaily.core.designsystem.fadedOneLevel
import com.junko.junkodaily.core.model.RoutineCard
import com.junko.junkodaily.core.model.RoutineCardsAndLogs
import com.junko.junkodaily.core.model.RoutineDailyLog
import com.junko.junkodaily.core.designsystem.R as R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DetailedChartCard(
    cardModifier: Modifier = Modifier,
    chartModifier: Modifier = Modifier,
    cardAndLog: RoutineCardsAndLogs = RoutineCardsAndLogs(),
    completedMonthDays: List<Float> = listOf(1f),
    currentYear: Int = 2026,
    initialMonth: Int = LocalDate.now().monthValue,
    onDeleteClick: () -> Unit = {},
    onCheckInTimeChange: (RoutineDailyLog, Int, Int) -> Unit = { _, _, _ -> },
) {
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val cardColor = cardAndLog.card.cardColor.toComposeColor()
    val cardShape = PresetShape.fromName(cardAndLog.card.cardShape).polygon
    val cardText = cardAndLog.card.cardText
    val cardImage = cardAndLog.card.cardImage
    val scrollState = rememberScrollState()

    val today = remember { LocalDate.now() }
    val elapsedMonth = if (currentYear == today.year) today.monthValue else completedMonthDays.size
    val firstCheckInIndex = completedMonthDays.indexOfFirst { it > 0f }
    val monthCount = if (firstCheckInIndex >= 0) {
        (elapsedMonth - (firstCheckInIndex + 1) + 1).coerceAtLeast(1)
    } else {
        0
    }
    val averageValue = if (completedMonthDays.isNotEmpty() && monthCount > 0) {
        completedMonthDays.sum() / monthCount
    } else {
        0f
    }
    val completedDates = remember(cardAndLog.logs) {
        cardAndLog.logs.mapNotNullTo(hashSetOf()) { log ->
            if (log.isCompleted) log.recordDate else null
        }
    }
    var selectedMonth by rememberSaveable(currentYear) {
        mutableIntStateOf(initialMonth.coerceIn(1, 12))
    }
    // 选中周用周日的日期记，不绑在某一个月上，才能从月末继续翻到下个月。
    var selectedWeekStartEpoch by rememberSaveable(currentYear) {
        mutableLongStateOf(Long.MIN_VALUE)
    }
    val selectedYearMonth = remember(currentYear, selectedMonth) {
        YearMonth.of(currentYear, selectedMonth)
    }
    val monthDays = remember(selectedYearMonth, completedDates) {
        monthGridDays(selectedYearMonth, completedDates)
    }
    val defaultWeek = remember(monthDays, today) {
        val index = ChronoUnit.DAYS.between(monthDays.first().date, today).toInt()
        if (index in monthDays.indices) index / DETAIL_GRID_COLUMNS else 0
    }
    val explicitWeek = if (selectedWeekStartEpoch == Long.MIN_VALUE) {
        -1
    } else {
        weekRowInMonth(selectedYearMonth, LocalDate.ofEpochDay(selectedWeekStartEpoch))
    }
    val effectiveWeek = if (explicitWeek >= 0) explicitWeek else defaultWeek
    val effectiveWeekStart = monthDays[effectiveWeek * DETAIL_GRID_COLUMNS].date
    val weekDays = monthDays.subList(
        effectiveWeek * DETAIL_GRID_COLUMNS,
        (effectiveWeek + 1) * DETAIL_GRID_COLUMNS
    )

    @Composable
    fun ImageArea() {
        Card(
            Modifier
                .fillMaxWidth(if (adaptiveInfo.isLandscapeMedium()) 0.18f else 0.3f)
                .aspectRatio(1f / 1.5f),
            colors = CardDefaults.cardColors(
                containerColor = cardColor.fadedOneLevel()
            ),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(Modifier.fillMaxWidth(0.9f), contentAlignment = Alignment.Center) {
                    ImageAreaCard(
                        modifier = cardModifier
                            .fillMaxWidth(0.9f)
                            .aspectRatio(1f),
                        targetShape = cardShape,
                        imageColor = cardColor,
                        selectImage = cardImage,
                        onImageClick = null,
                    )
                }
                Text(
                    text = cardText,
                    modifier = Modifier.fillMaxWidth(0.9f),
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                )
            }
        }
    }

    @Composable
    fun WeekChart(modifier: Modifier = Modifier) {
        WeekStatCard(
            modifier = modifier,
            cardShapeName = cardAndLog.card.cardShape,
            activeColor = cardColor,
            year = currentYear,
            weekStart = effectiveWeekStart,
            completedDates = completedDates,
            onWeekStartSelected = { start ->
                val epoch = start.toEpochDay()
                if (epoch != selectedWeekStartEpoch) {
                    selectedWeekStartEpoch = epoch
                }
                if (weekRowInMonth(selectedYearMonth, start) < 0) {
                    val month = monthOwningWeek(currentYear, start)
                    if (month != selectedMonth) selectedMonth = month
                }
            },
        )
    }

    @Composable
    fun MonthChart(modifier: Modifier = Modifier) {
        MonthStatCard(
            modifier = modifier,
            cardShapeName = cardAndLog.card.cardShape,
            activeColor = cardColor,
            year = currentYear,
            month = selectedMonth,
            completedDates = completedDates,
            selectedWeek = effectiveWeek,
            onMonthSelected = { month ->
                if (month != selectedMonth) {
                    selectedMonth = month
                }
            },
            onWeekSelected = { week ->
                val start = monthDays[week * DETAIL_GRID_COLUMNS].date
                val epoch = start.toEpochDay()
                if (epoch != selectedWeekStartEpoch) {
                    selectedWeekStartEpoch = epoch
                }
            },
        )
    }

    @Composable
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    fun YearChartArea(modifier: Modifier = Modifier) {
        val totalDays = completedMonthDays.sum().toInt()
        val averageDays = averageValue.toInt()
        val summaryProgress = remember { Animatable(0f) }
        val summaryStyle = MaterialTheme.typography.bodyLarge.copy(
            color = OnSurface,
            fontFeatureSettings = "tnum"
        )

        LaunchedEffect(completedMonthDays) {
            summaryProgress.snapTo(0f)
            summaryProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
            )
        }

        val animatedTotalDays = (totalDays * summaryProgress.value)
            .roundToInt()
            .coerceIn(0, totalDays)
        val animatedAverageDays = (averageDays * summaryProgress.value)
            .roundToInt()
            .coerceIn(0, averageDays)

        Card(
            modifier = modifier,
            colors = CardDefaults.cardColors(
                containerColor = ContainerLowest
            ),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box {
                        Text(
                            text = stringResource(R.string.chart_year_total_days, totalDays),
                            modifier = Modifier.alpha(0f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = summaryStyle,
                        )
                        Text(
                            text = stringResource(
                                R.string.chart_year_total_days,
                                animatedTotalDays
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = summaryStyle,
                        )
                    }
                    Box {
                        Text(
                            text = stringResource(R.string.chart_monthly_average, averageDays),
                            modifier = Modifier.alpha(0f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = summaryStyle,
                        )
                        Text(
                            text = stringResource(
                                R.string.chart_monthly_average,
                                animatedAverageDays
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = summaryStyle,
                        )
                    }
                }
                Spacer(Modifier.size(8.dp))
                Box(
                    Modifier
                        .weight(4f)
                        .padding(horizontal = 10.dp),
                ) {
                    AnimatedBarChart(
                        data = completedMonthDays,
                        color = cardColor,
                        averageValue = averageValue,
                        currentYear = currentYear,
                        selectedIndex = selectedMonth - 1,
                        onBarSelected = { index ->
                            val month = index + 1
                            if (month != selectedMonth) {
                                selectedMonth = month
                            }
                        }
                    )
                }
            }
        }
    }

    @Composable
    fun OptionArea(modifier: Modifier = Modifier) {
        var logPeriodOrdinal by rememberSaveable(cardAndLog.card.id) {
            mutableIntStateOf(LogPeriod.Month.ordinal)
        }
        val logPeriod = LogPeriod.entries.getOrElse(logPeriodOrdinal) { LogPeriod.Month }
        val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
        val performClickHaptic = rememberClickHaptic()
        var editingLog by remember(cardAndLog.card.id) { mutableStateOf<RoutineDailyLog?>(null) }
        var editingSession by remember(cardAndLog.card.id) { mutableIntStateOf(0) }
        val visibleLogs = remember(
            cardAndLog.logs,
            logPeriod,
            weekDays,
            selectedYearMonth,
            currentYear,
        ) {
            val weekStart = weekDays.first().date
            val weekEnd = weekDays.last().date
            cardAndLog.logs.asSequence()
                .filter { log ->
                    val date = log.recordDate
                    log.isCompleted && date != null && when (logPeriod) {
                        LogPeriod.Week -> !date.isBefore(weekStart) && !date.isAfter(weekEnd)
                        LogPeriod.Month ->
                            date.year == selectedYearMonth.year &&
                                date.monthValue == selectedYearMonth.monthValue
                        LogPeriod.Year -> date.year == currentYear
                    }
                }
                .sortedWith(
                    compareByDescending<RoutineDailyLog> { it.recordDate }
                        .thenByDescending { it.completedAt }
                )
                .toList()
        }

        Card(
            modifier = modifier
                .fillMaxWidth(0.9f)
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = ContainerLowest
            ),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 10.dp, start = 16.dp, end = 16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints)
                        val collapse = 8.dp.roundToPx()
                        layout(placeable.width, (placeable.height - collapse).coerceAtLeast(0)) {
                            placeable.place(0, 0)
                        }
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.chart_log_title),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = OnSurface
                        )
                    )
                    LogPeriodToggle(
                        selected = logPeriod,
                        onSelected = { logPeriodOrdinal = it.ordinal }
                    )
                }
                if (visibleLogs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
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
                    Spacer(Modifier.height(8.dp))
                    val iconShape = cardShape.toShape()
                    visibleLogs.forEachIndexed { index, log ->
                        val recordDate = log.recordDate!!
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

                        CheckInTimelineRow(
                            index = index,
                            cardId = log.cardId,
                            recordDate = recordDate,
                            timeText = timeText,
                            noteText = log.noteText,
                            noteImageBitmap = noteImageBitmap,
                            iconShape = iconShape,
                            cardColor = cardColor,
                            isLandscape = adaptiveInfo.isLandscapeMedium(),
                            isFirst = index == 0,
                            isLast = index == visibleLogs.lastIndex,
                            onTimeClick = {
                                performClickHaptic()
                                editingSession++
                                editingLog = log
                            },
                        )
                    }
                }
            }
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

    if (adaptiveInfo.isLandscapeMedium()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ImageArea()
            Row(
                Modifier.fillMaxWidth(0.9f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                YearChartArea(
                    Modifier
                        .weight(1f)
                        .aspectRatio(1.2f)
                )
                Spacer(Modifier.width(12.dp))
                MonthChart(
                    chartModifier
                        .weight(1f)
                        .aspectRatio(1.2f)
                )
            }
            WeekChart(Modifier.fillMaxWidth(0.9f))
            OptionArea()
        }
    } else {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ImageArea()
            YearChartArea(
                Modifier
                    .fillMaxWidth(0.9f)
                    .aspectRatio(1f / 0.6f)
            )
            // 竖屏月历始终按 6 行铺开，共享动画落到这块月统计上。
            MonthChart(
                chartModifier
                    .fillMaxWidth(0.9f)
                    .aspectRatio(1.02f)
            )
            WeekChart(Modifier.fillMaxWidth(0.9f))
            OptionArea()
        }
    }
}

private enum class LogPeriod(val labelRes: Int) {
    Week(R.string.chart_log_period_week),
    Month(R.string.chart_log_period_month),
    Year(R.string.chart_log_period_year),
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LogPeriodToggle(
    modifier: Modifier = Modifier,
    selected: LogPeriod,
    onSelected: (LogPeriod) -> Unit,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LogPeriod.entries.forEachIndexed { index, period ->
            val shapes = when (index) {
                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                LogPeriod.entries.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }
            LogPeriodToggleButton(
                text = stringResource(period.labelRes),
                checked = selected == period,
                shapes = shapes,
                onCheckedChange = { checked ->
                    if (checked) onSelected(period)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LogPeriodToggleButton(
    text: String,
    checked: Boolean,
    shapes: ToggleButtonShapes,
    onCheckedChange: (Boolean) -> Unit,
) {
    ToggleButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        buttonSize = ToggleButtonSize.ExtraSmall,
        shapes = shapes,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "xxxx",
                modifier = Modifier.alpha(0f),
            )
            Text(text = text)
        }
    }
}

private val CheckInAppearRise = 24.dp

/** 每条日志上下各留这么多，两条日志之间的空隙就是它的两倍。 */
private val CheckInRowVerticalPadding = 8.dp

@Composable
private fun CheckInTimelineRow(
    index: Int,
    cardId: Long,
    recordDate: LocalDate,
    timeText: String,
    noteText: String,
    noteImageBitmap: ImageBitmap?,
    iconShape: Shape,
    cardColor: Color,
    isLandscape: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onTimeClick: () -> Unit,
) {
    val density = LocalDensity.current
    val lineColor = cardColor.copy(alpha = 0.6f)
    val hasNoteOrImage = noteText.isNotBlank() || noteImageBitmap != null
    val weekdayLabels = stringArrayResource(R.array.detail_weekday_headers)
    val weekdayText = weekdayLabels.getOrElse(recordDate.dayOfWeek.value % 7) { "" }
    var iconCenterY by remember { mutableFloatStateOf(0f) }
    var remainingWidthPx by remember { mutableIntStateOf(0) }
    val remainingWidthDp = with(density) { remainingWidthPx.toDp() }
    val appearProgress = remember(cardId, recordDate) { Animatable(0f) }
    val animationSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()

    LaunchedEffect(cardId, recordDate, index) {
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
                val lineX = 15.dp.toPx() / 2f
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
            .padding(vertical = CheckInRowVerticalPadding),
        contentAlignment = Alignment.TopStart
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val progress = appearProgress.value
                    alpha = progress
                    translationY = (1f - progress) * CheckInAppearRise.toPx()
                },
            verticalAlignment = Alignment.Top
        ) {
            Row(
                modifier = Modifier.onGloballyPositioned {
                    iconCenterY = with(density) { CheckInRowVerticalPadding.toPx() } + it.size.height / 2f
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(15.dp)
                        .clip(iconShape)
                        .background(cardColor)
                )
                Spacer(Modifier.width(10.dp))
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "00-00",
                        modifier = Modifier.alpha(0f),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFeatureSettings = "tnum"
                        )
                    )
                    Text(
                        text = stringResource(
                            R.string.checkin_month_day_format,
                            recordDate.monthValue,
                            recordDate.dayOfMonth
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = OnSurface,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = weekdayText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = OnSurface
                        )
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.extraSmall)
                            .clickable(onClick = onTimeClick)
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "00:00",
                            modifier = Modifier.alpha(0f),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFeatureSettings = "tnum"
                            )
                        )
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = OnSurface,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                }
                if (hasNoteOrImage) {
                    Spacer(Modifier.height(CheckInRowVerticalPadding))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onSizeChanged { remainingWidthPx = it.width },
                        horizontalAlignment = Alignment.Start
                    ) {
                        if (noteText.isNotBlank()) {
                            Text(
                                text = noteText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = OnSurface
                                )
                            )
                            if (noteImageBitmap != null) {
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                        noteImageBitmap?.let { bitmap ->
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
    }
}

@Composable
private fun ExpandableNoteImage(
    cardId: Long,
    recordDate: LocalDate,
    bitmap: ImageBitmap,
    maxAvailableWidth: Dp,
    isLandscape: Boolean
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

    // 竖屏：横向图片占剩余全部区域(1f)，竖向图片占2/3
    // 横屏：横向图片占剩余区域的一半(0.5f)，竖向图片占1/3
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

@Composable
fun AnimatedBarChart(
    data: List<Float>,
    color: Color,
    averageValue: Float = 0f,
    currentYear: Int = LocalDate.now().year,
    selectedIndex: Int = -1,
    onBarSelected: (Int) -> Unit = {},
) {
    val textMeasurer = rememberTextMeasurer()
    val textStyle = MaterialTheme.typography.labelSmall.copy(
        color = OnSurface,
        fontFeatureSettings = "tnum"
    )
    val fadedLabelColor = OnSurface.copy(alpha = 0.42f)
    val textStyleBottom = MaterialTheme.typography.bodyMedium.copy(color = OnSurface)
    val fadeOn = MaterialTheme.colorScheme.surface
    val fadedBarColor = remember(color) { color.fadedOneLevel(color = fadeOn) }
    val monthLabels = stringArrayResource(R.array.chart_month_labels)
    val onBarSelectedState = rememberUpdatedState(onBarSelected)

    // 柱子升起的动画
    val progress = remember { Animatable(0f) }

    // 平均线延伸/显示的动画 (0f -> 1f)
    val lineProgress = remember { Animatable(0f) }

    LaunchedEffect(data) {
        progress.snapTo(0f)
        lineProgress.snapTo(0f)

        launch {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
            )
        }
        launch {
            lineProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 900, delayMillis = 300, easing = FastOutSlowInEasing)
            )
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(data.size) {
                detectTapGestures { tap ->
                    val barCount = data.size
                    if (barCount <= 0) return@detectTapGestures
                    val spacing = 4.dp.toPx()
                    val totalSpacing = spacing * (barCount - 1)
                    val barWidth = (size.width - totalSpacing) / barCount
                    val stride = barWidth + spacing
                    if (stride <= 0f) return@detectTapGestures
                    val index = (tap.x / stride).toInt().coerceIn(0, barCount - 1)
                    onBarSelectedState.value(index)
                }
            }
    ) {
        val maxValue = 31f
        val barCount = data.size
        val spacing = 4.dp.toPx()
        val topPadding = 20.dp.toPx()
        val monthStyle = if (barCount > 0 && monthLabels.isNotEmpty()) {
            val maxLabelWidth = (size.width / barCount - 2.dp.toPx()).coerceAtLeast(1f)
            val widest = monthLabels.maxOf { label ->
                textMeasurer.measure(label, textStyleBottom).size.width
            }
            if (widest > maxLabelWidth) {
                val scale = maxLabelWidth / widest
                textStyleBottom.copy(
                    fontSize = (textStyleBottom.fontSize.value * scale).sp,
                    lineHeight = (textStyleBottom.lineHeight.value * scale).sp
                )
            } else {
                textStyleBottom
            }
        } else {
            textStyleBottom
        }
        val monthLabelHeight = textMeasurer.measure(
            monthLabels.firstOrNull() ?: "1",
            monthStyle
        ).size.height.toFloat()
        val bottomPadding = maxOf(monthLabelHeight + 6.dp.toPx(), 20.dp.toPx())
        val chartHeight = size.height - topPadding - bottomPadding
        val totalSpacing = spacing * (barCount - 1)
        val barWidth = if (barCount > 0) (size.width - totalSpacing) / barCount else 0f
        val barBottomY = size.height - bottomPadding

        // --- 1. 绘制柱子与文本 ---
        data.forEachIndexed { index, value ->
            val targetHeight = (value / maxValue) * chartHeight
            val currentHeight = targetHeight * progress.value
            val xOffset = index * (barWidth + spacing)
            val barTopY = barBottomY - currentHeight
            val isSelected = selectedIndex < 0 || index == selectedIndex
            val barColor = if (isSelected) color else fadedBarColor
            val valueStyle = if (isSelected) textStyle else textStyle.copy(color = fadedLabelColor)
            val labelStyle = if (isSelected) monthStyle else monthStyle.copy(color = fadedLabelColor)

            // 绘制柱体。未选中的柱子浅一档，点柱子或底部月份都能切换。
            drawRoundRect(
                color = barColor,
                topLeft = Offset(xOffset, barTopY),
                size = Size(barWidth, currentHeight),
                cornerRadius = CornerRadius(4.dp.toPx())
            )

            // 绘制顶部 Value 文本，数值随柱子从 0 增到目标值
            if (value > 0) {
                val shownValue = (value * progress.value)
                    .roundToInt()
                    .coerceIn(0, value.toInt())
                val valueText = shownValue.toString()
                val valueLayoutResult = textMeasurer.measure(valueText, valueStyle)
                val valueX = xOffset + (barWidth - valueLayoutResult.size.width) / 2
                val valueY = barTopY - valueLayoutResult.size.height - 2.dp.toPx()
                drawText(
                    textMeasurer = textMeasurer,
                    text = valueText,
                    style = valueStyle,
                    topLeft = Offset(valueX, valueY)
                )
            }

            // 绘制底部月份文本
            val indexText = monthLabels.getOrElse(index) { (index + 1).toString() }
            val indexLayoutResult = textMeasurer.measure(indexText, labelStyle)
            val indexX = xOffset + (barWidth - indexLayoutResult.size.width) / 2
            val indexY = barBottomY + 4.dp.toPx()
            drawText(
                textMeasurer = textMeasurer,
                text = indexText,
                style = labelStyle,
                topLeft = Offset(indexX, indexY)
            )
        }

        // --- 2. 绘制带动画效果的平均线 ---
        if (data.isNotEmpty() && averageValue > 0) {
            // 平均线对应的真实 Target Y 坐标
            val avgTargetHeight = (averageValue / maxValue) * chartHeight
            val avgY = barBottomY - avgTargetHeight

            // 方案 A：从左到右拉伸延伸动画
            val lineEndX = size.width * lineProgress.value

            // 虚线样式：5dp 宽虚线，5dp 间隔
            val strokeWidth = 1.5.dp.toPx()
            val dashPathEffect = PathEffect.dashPathEffect(
                intervals = floatArrayOf(5.dp.toPx(), 5.dp.toPx()),
                phase = 0f
            )

            // 绘制虚线平均线
            drawLine(
                color = color.copy(alpha = 0.7f),
                start = Offset(0f, avgY),
                end = Offset(lineEndX, avgY),
                strokeWidth = strokeWidth,
                pathEffect = dashPathEffect
            )
        }
    }
}

@Preview(widthDp = 390, heightDp = 1200)
@Composable
private fun Preview() {
    val cardColor = Color.hsl(140f, 0.35f, 0.45f).toArgbLong()
    DetailedChartCard(
        cardAndLog = RoutineCardsAndLogs(
            card = RoutineCard(
                cardText = "晨间拉伸",
                cardColor = cardColor,
                cardShape = "Puffy",
            ),
            logs = buildList {
                for (day in listOf(27, 28, 30)) {
                    add(
                        RoutineDailyLog(
                            recordDate = LocalDate.of(2026, 10, day),
                            isCompleted = day != 28,
                        )
                    )
                }
                for (day in 1..30) {
                    add(
                        RoutineDailyLog(
                            recordDate = LocalDate.of(2026, 11, day),
                            isCompleted = day % 3 != 0,
                        )
                    )
                }
                for (day in 1..12) {
                    add(
                        RoutineDailyLog(
                            recordDate = LocalDate.of(2026, 12, day),
                            isCompleted = day % 2 == 0,
                        )
                    )
                }
            }
        ),
        completedMonthDays = listOf(2f, 4f, 0f, 6f, 3f, 8f, 1f, 5f, 0f, 4f, 7f, 2f),
        currentYear = 2026,
        initialMonth = 11,
    )
}
