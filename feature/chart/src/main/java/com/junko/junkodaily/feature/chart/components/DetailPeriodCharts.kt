package com.junko.junkodaily.feature.chart.components

import com.junko.junkodaily.core.designsystem.R as R

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.junko.junkodaily.core.designsystem.ContainerLowest
import com.junko.junkodaily.core.designsystem.OnSurface
import com.junko.junkodaily.core.designsystem.fadedOneLevel
import com.junko.junkodaily.core.designsystem.property.PresetShape
import com.junko.junkodaily.core.designsystem.theme.AppTheme
import kotlinx.coroutines.flow.drop
import java.time.LocalDate
import java.time.YearMonth

internal const val DETAIL_GRID_COLUMNS = 7
internal const val DETAIL_GRID_ROWS = 6
private const val DETAIL_GRID_CELLS = DETAIL_GRID_COLUMNS * DETAIL_GRID_ROWS
private val WeekColumnSpacing = 4.dp
private val WeekLabelShapeGap = 2.dp
private val WeekShapeRowBudget = 76.dp
private val WeekShapeMaxInset = 4.dp
private val MonthGridSpacing = 3.dp
private val MonthPagerHorizontalPadding = 10.dp
private val WeekBracketStroke = 2.dp
private val WeekBracketArm = 6.dp
private val WeekBracketGap = 2.dp
private const val MONTH_PAGE_COUNT = 12

internal data class StatDay(
    val date: LocalDate,
    val inSelectedMonth: Boolean,
    val completed: Boolean,
)

/** 月历格子的起始日：当月 1 号所在周的周日。 */
internal fun monthGridStart(yearMonth: YearMonth): LocalDate {
    val first = yearMonth.atDay(1)
    return first.minusDays((first.dayOfWeek.value % 7).toLong())
}

/** 这一周在该月 6 行里的行号。不在这个月的格子里就返回 -1。 */
internal fun weekRowInMonth(yearMonth: YearMonth, weekStart: LocalDate): Int {
    val delta = (weekStart.toEpochDay() - monthGridStart(yearMonth).toEpochDay()).toInt()
    if (delta < 0 || delta >= DETAIL_GRID_CELLS || delta % DETAIL_GRID_COLUMNS != 0) return -1
    return delta / DETAIL_GRID_COLUMNS
}

/** 今年月历里出现过的周，按周日去重后排好。跨月的重叠周只保留一次。 */
internal fun yearWeekStarts(year: Int): List<LocalDate> {
    val starts = LinkedHashSet<LocalDate>()
    for (month in 1..MONTH_PAGE_COUNT) {
        val gridStart = monthGridStart(YearMonth.of(year, month))
        repeat(DETAIL_GRID_ROWS) { row ->
            starts.add(gridStart.plusDays((row * DETAIL_GRID_COLUMNS).toLong()))
        }
    }
    return starts.toList()
}

/** 这一周落在今年哪个月。同一周跨两个月时，取更早的那个月。 */
internal fun monthOwningWeek(year: Int, weekStart: LocalDate): Int {
    for (month in 1..MONTH_PAGE_COUNT) {
        if (weekRowInMonth(YearMonth.of(year, month), weekStart) >= 0) return month
    }
    return weekStart.monthValue.coerceIn(1, MONTH_PAGE_COUNT)
}

/** 以周日为第 0 列，固定铺满 6 周。月首之前、月末之后的格子属于相邻月份。 */
internal fun monthGridDays(
    yearMonth: YearMonth,
    completedDates: Set<LocalDate>,
): List<StatDay> {
    val start = monthGridStart(yearMonth)
    return List(DETAIL_GRID_CELLS) { offset ->
        val date = start.plusDays(offset.toLong())
        StatDay(
            date = date,
            inSelectedMonth = date.year == yearMonth.year && date.monthValue == yearMonth.monthValue,
            completed = date in completedDates,
        )
    }
}

@Composable
private fun SyncPagerToPage(
    pagerState: PagerState,
    page: Int,
    onPageSettled: (Int) -> Unit,
) {
    val pageState = rememberUpdatedState(page)
    val onPageSettledState = rememberUpdatedState(onPageSettled)
    LaunchedEffect(page) {
        if (pagerState.settledPage != page) {
            pagerState.scrollToPage(page)
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .drop(1)
            .collect { settled ->
                if (settled != pageState.value) onPageSettledState.value(settled)
            }
    }
}

private fun weekStatDays(
    weekStart: LocalDate,
    completedDates: Set<LocalDate>,
): List<StatDay> {
    return List(DETAIL_GRID_COLUMNS) { offset ->
        val date = weekStart.plusDays(offset.toLong())
        StatDay(
            date = date,
            inSelectedMonth = true,
            completed = date in completedDates,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun WeekStatCard(
    modifier: Modifier = Modifier,
    cardShapeName: String,
    activeColor: Color,
    year: Int,
    weekStart: LocalDate,
    completedDates: Set<LocalDate>,
    onWeekStartSelected: (LocalDate) -> Unit,
) {
    val inactiveColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val summaryStyle = MaterialTheme.typography.bodyLarge.copy(
        color = OnSurface,
        fontFeatureSettings = "tnum"
    )
    val textCache = rememberDetailStatTextCache()
    val weekStarts = remember(year) { yearWeekStarts(year) }
    if (weekStarts.isEmpty()) return

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = ContainerLowest),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
        ) {
            key(year) {
                val selectedPage = weekStarts.indexOf(weekStart).coerceAtLeast(0)
                val pagerState = rememberPagerState(initialPage = selectedPage) { weekStarts.size }
                SyncPagerToPage(
                    pagerState = pagerState,
                    page = selectedPage,
                    onPageSettled = { page ->
                        onWeekStartSelected(weekStarts[page])
                    },
                )
                val titlePage = pagerState.currentPage.coerceIn(0, weekStarts.lastIndex)
                val titleDays = weekStatDays(weekStarts[titlePage], completedDates)
                val start = titleDays.first().date
                val end = titleDays.last().date
                val checked = titleDays.count { it.completed }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            R.string.chart_week_range,
                            start.monthValue,
                            start.dayOfMonth,
                            end.monthValue,
                            end.dayOfMonth
                        ),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = summaryStyle
                    )
                    Text(
                        text = stringResource(R.string.chart_week_total_days, checked),
                        maxLines = 1,
                        style = summaryStyle
                    )
                }
                Spacer(Modifier.height(8.dp))
                // 星期文字盖在滑动内容上，左右滑只移动下面的日期格子。
                Box(
                    Modifier
                        .weekStripSize(textCache.headerHeight.toInt().coerceAtLeast(0))
                        .clipToBounds()
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                        beyondViewportPageCount = 1,
                        key = { it },
                        pageSpacing = 10.dp,
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) { page ->
                        val days = weekStatDays(weekStarts[page], completedDates)
                        WeekShapeRow(
                            days = days,
                            cardShapeName = cardShapeName,
                            activeColor = activeColor,
                            inactiveColor = inactiveColor,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    WeekdayHeader(
                        columnSpacing = WeekColumnSpacing,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MonthStatCard(
    modifier: Modifier = Modifier,
    cardShapeName: String,
    activeColor: Color,
    year: Int,
    month: Int,
    completedDates: Set<LocalDate>,
    selectedWeek: Int,
    onMonthSelected: (Int) -> Unit,
    onWeekSelected: (Int) -> Unit,
) {
    val monthLabels = stringArrayResource(R.array.chart_month_full_labels)
    val summaryStyle = MaterialTheme.typography.bodyLarge.copy(
        color = OnSurface,
        fontFeatureSettings = "tnum"
    )
    val monthPage = (month - 1).coerceIn(0, MONTH_PAGE_COUNT - 1)
    val selectedYearMonth = YearMonth.of(year, monthPage + 1)
    val week = selectedWeek.coerceIn(0, DETAIL_GRID_ROWS - 1)
    val pagerState = rememberPagerState(initialPage = monthPage) { MONTH_PAGE_COUNT }
    val titleYearMonth = YearMonth.of(
        year,
        pagerState.currentPage.coerceIn(0, MONTH_PAGE_COUNT - 1) + 1
    )
    val monthLabel = monthLabels.getOrElse(titleYearMonth.monthValue - 1) {
        titleYearMonth.monthValue.toString()
    }
    val checked = remember(titleYearMonth, completedDates) {
        monthGridDays(titleYearMonth, completedDates).count { day ->
            day.inSelectedMonth && day.completed
        }
    }
    SyncPagerToPage(
        pagerState = pagerState,
        page = monthPage,
        onPageSettled = { page -> onMonthSelected(page + 1) },
    )

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = ContainerLowest),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(vertical = 10.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = monthLabel,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = summaryStyle
                )
                Text(
                    text = stringResource(R.string.chart_month_checked_days, checked),
                    maxLines = 1,
                    style = summaryStyle
                )
            }
            Spacer(Modifier.height(6.dp))
            // 星期文字盖在滑动内容上，左右滑只移动下面的日期格子。
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds()
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    beyondViewportPageCount = 1,
                    key = { it },
                    pageSpacing = 10.dp,
                    contentPadding = PaddingValues(horizontal = MonthPagerHorizontalPadding)
                ) { page ->
                    val pageMonth = YearMonth.of(year, page + 1)
                    val pageDays = remember(pageMonth, completedDates) {
                        monthGridDays(pageMonth, completedDates)
                    }
                    MonthShapeGrid(
                        days = pageDays,
                        cardShapeName = cardShapeName,
                        activeColor = activeColor,
                        onWeekSelected = onWeekSelected,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                WeekdayHeader(
                    columnSpacing = MonthGridSpacing,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
                // 中括号只画一对，盖在选中周两侧，不跟着每一页各画一对。
                WeekRowBrackets(
                    yearMonth = selectedYearMonth,
                    week = week,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun WeekdayHeader(
    columnSpacing: Dp,
    modifier: Modifier = Modifier,
) {
    val textCache = rememberDetailStatTextCache()
    val headerHeight = with(LocalDensity.current) { textCache.headerHeight.toDp() }
    Spacer(
        modifier
            .fillMaxWidth()
            .height(headerHeight)
            .drawWithCache {
                val colSpacing = columnSpacing.toPx()
                val colWidth = (
                    (size.width - colSpacing * (DETAIL_GRID_COLUMNS - 1)) / DETAIL_GRID_COLUMNS
                    ).coerceAtLeast(0f)
                onDrawBehind {
                    val layouts = textCache.weekdayLayouts
                    for (col in 0 until minOf(DETAIL_GRID_COLUMNS, layouts.size)) {
                        val layout = layouts[col]
                        val colLeft = col * (colWidth + colSpacing)
                        drawText(
                            textLayoutResult = layout,
                            topLeft = Offset(
                                x = colLeft + (colWidth - layout.size.width) / 2f,
                                y = (size.height - layout.size.height) / 2f
                            )
                        )
                    }
                }
            }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun WeekShapeRow(
    days: List<StatDay>,
    cardShapeName: String,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier,
) {
    val textCache = rememberDetailStatTextCache()
    val today = remember { LocalDate.now() }
    val todayColor = OnSurface
    val unitPolygonPath = remember(cardShapeName) {
        PresetShape.fromName(cardShapeName).polygon.normalized()
    }.toPath()
    val numberOnShape = ContainerLowest

    Spacer(
        modifier = modifier
            .drawWithCache {
                val colSpacing = WeekColumnSpacing.toPx()
                val labelGap = WeekLabelShapeGap.toPx()
                val colWidth = ((size.width - colSpacing * (DETAIL_GRID_COLUMNS - 1)) / DETAIL_GRID_COLUMNS)
                    .coerceAtLeast(0f)
                val headerHeight = textCache.headerHeight
                val shapeTop = headerHeight + labelGap
                val maxBox = (WeekShapeRowBudget.toPx() - headerHeight - WeekShapeMaxInset.toPx())
                    .coerceAtLeast(0f)
                val boxSize = minOf(
                    colWidth,
                    maxBox,
                    (size.height - shapeTop).coerceAtLeast(0f)
                ).coerceAtLeast(0f)
                val shapePath = scaledShapePath(unitPolygonPath, boxSize)
                val shapeBounds = shapePath.getBounds()

                onDrawBehind {
                    if (boxSize <= 0f) return@onDrawBehind

                    for (col in days.indices) {
                        val day = days[col]
                        val colLeft = col * (colWidth + colSpacing)
                        val shapeLeft = colLeft + (colWidth - boxSize) / 2f
                        val shapeColor = when {
                            day.completed -> activeColor
                            else -> inactiveColor
                        }
                        translate(left = shapeLeft, top = shapeTop) {
                            drawPath(path = shapePath, color = shapeColor, style = Fill)
                        }

                        val dayLayout = textCache.dayLayouts.getOrNull(day.date.dayOfMonth - 1)
                        if (dayLayout != null) {
                            drawText(
                                textLayoutResult = dayLayout,
                                color = numberOnShape,
                                topLeft = Offset(
                                    x = shapeLeft + (boxSize - dayLayout.size.width) / 2f,
                                    y = shapeTop + (boxSize - dayLayout.size.height) / 2f
                                )
                            )
                        }
                        if (day.date == today) {
                            drawShapeTodayMark(
                                layout = textCache.todayLayout,
                                color = todayColor,
                                shapeLeft = shapeLeft,
                                shapeTop = shapeTop,
                                shapeBounds = shapeBounds,
                            )
                        }
                    }
                }
            }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MonthShapeGrid(
    days: List<StatDay>,
    cardShapeName: String,
    activeColor: Color,
    onWeekSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val textCache = rememberDetailStatTextCache()
    val today = remember { LocalDate.now() }
    val todayColor = OnSurface
    val unitPolygonPath = remember(cardShapeName) {
        PresetShape.fromName(cardShapeName).polygon.normalized()
    }.toPath()
    val fadeOn = MaterialTheme.colorScheme.surface
    val fadedActive = remember(activeColor) { activeColor.fadedOneLevel(color = fadeOn) }
    val inactiveColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val fadedInactive = remember(inactiveColor) { inactiveColor.fadedOneLevel(color = fadeOn) }
    val numberOnShape = ContainerLowest
    val fadedNumber = remember(numberOnShape) { numberOnShape.fadedOneLevel(color = fadeOn) }
    val onWeekSelectedState = rememberUpdatedState(onWeekSelected)
    val headerHeight = textCache.headerHeight

    Spacer(
        modifier = modifier
            .pointerInput(headerHeight) {
                val touchSlop = viewConfiguration.touchSlop
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val pointerId = down.id
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId }
                            ?: return@awaitEachGesture
                        if (change.isConsumed) return@awaitEachGesture
                        val dx = change.position.x - down.position.x
                        val dy = change.position.y - down.position.y
                        if (dx * dx + dy * dy > touchSlop * touchSlop) {
                            return@awaitEachGesture
                        }
                        if (!change.pressed) {
                            val metrics = monthGridMetrics(
                                width = size.width.toFloat(),
                                height = size.height.toFloat(),
                                headerHeight = headerHeight,
                                colSpacing = MonthGridSpacing.toPx(),
                                rowSpacing = MonthGridSpacing.toPx()
                            )
                            if (change.position.y <= metrics.headerHeight || metrics.rowHeight <= 0f) {
                                return@awaitEachGesture
                            }
                            val row = (
                                (change.position.y - metrics.headerHeight) /
                                    (metrics.rowHeight + metrics.rowSpacing)
                                ).toInt().coerceIn(0, DETAIL_GRID_ROWS - 1)
                            onWeekSelectedState.value(row)
                            return@awaitEachGesture
                        }
                    }
                }
            }
            .drawWithCache {
                val metrics = monthGridMetrics(
                    width = size.width,
                    height = size.height,
                    headerHeight = headerHeight,
                    colSpacing = MonthGridSpacing.toPx(),
                    rowSpacing = MonthGridSpacing.toPx()
                )
                val shapePath = scaledShapePath(unitPolygonPath, metrics.boxSize)
                val shapeBounds = shapePath.getBounds()

                onDrawBehind {
                    if (metrics.boxSize <= 0f) return@onDrawBehind

                    for (index in days.indices) {
                        val day = days[index]
                        val row = index / DETAIL_GRID_COLUMNS
                        val col = index % DETAIL_GRID_COLUMNS
                        val origin = cellOrigin(metrics, col, row.toFloat())
                        val shapeLeft = origin.x + (metrics.colWidth - metrics.boxSize) / 2f
                        val shapeTop = shapeTopForRow(metrics, row.toFloat())
                        val shapeColor = when {
                            day.inSelectedMonth && day.completed -> activeColor
                            day.inSelectedMonth -> inactiveColor
                            day.completed -> fadedActive
                            else -> fadedInactive
                        }
                        translate(left = shapeLeft, top = shapeTop) {
                            drawPath(path = shapePath, color = shapeColor, style = Fill)
                        }
                    }

                    for (index in days.indices) {
                        val day = days[index]
                        val row = index / DETAIL_GRID_COLUMNS
                        val col = index % DETAIL_GRID_COLUMNS
                        val origin = cellOrigin(metrics, col, row.toFloat())
                        val shapeLeft = origin.x + (metrics.colWidth - metrics.boxSize) / 2f
                        val shapeTop = shapeTopForRow(metrics, row.toFloat())
                        val dayLayout = textCache.dayLayouts.getOrNull(day.date.dayOfMonth - 1)
                        if (dayLayout != null) {
                            val numberColor = if (day.inSelectedMonth) numberOnShape else fadedNumber
                            drawText(
                                textLayoutResult = dayLayout,
                                color = numberColor,
                                topLeft = Offset(
                                    x = shapeLeft + (metrics.boxSize - dayLayout.size.width) / 2f,
                                    y = shapeTop + (metrics.boxSize - dayLayout.size.height) / 2f
                                )
                            )
                        }
                        if (day.date == today) {
                            drawShapeTodayMark(
                                layout = textCache.todayLayout,
                                color = todayColor,
                                shapeLeft = shapeLeft,
                                shapeTop = shapeTop,
                                shapeBounds = shapeBounds,
                            )
                        }
                    }
                }
            }
    )
}

private class DetailStatTextCache(
    val weekdayLayouts: List<TextLayoutResult>,
    val dayLayouts: List<TextLayoutResult>,
    val todayLayout: TextLayoutResult,
    val headerHeight: Float,
)

@Composable
private fun rememberDetailStatTextCache(): DetailStatTextCache {
    val weekdays = stringArrayResource(R.array.detail_weekday_headers)
    val todayLabel = stringResource(R.string.chart_stat_today)
    val textMeasurer = rememberTextMeasurer(cacheSize = 48)
    val weekdayStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        textAlign = TextAlign.Center,
        color = OnSurface.copy(alpha = 0.6f),
        letterSpacing = 0.sp
    )
    val dayStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
        fontFeatureSettings = "tnum",
        letterSpacing = 0.sp
    )
    val todayStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 8.sp,
        lineHeight = 8.sp,
        lineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Top,
            trim = LineHeightStyle.Trim.Both,
        ),
        color = OnSurface,
        letterSpacing = 0.sp,
    )
    return remember(weekdays, todayLabel, weekdayStyle, dayStyle, todayStyle) {
        val weekdayLayouts = weekdays.map { label ->
            textMeasurer.measure(text = label, style = weekdayStyle, maxLines = 1)
        }
        DetailStatTextCache(
            weekdayLayouts = weekdayLayouts,
            dayLayouts = List(31) { index ->
                textMeasurer.measure(text = "${index + 1}", style = dayStyle, maxLines = 1)
            },
            todayLayout = textMeasurer.measure(
                text = todayLabel,
                style = todayStyle,
                maxLines = 1,
                softWrap = false,
            ),
            headerHeight = weekdayLayouts.maxOfOrNull { it.size.height }?.toFloat() ?: 0f
        )
    }
}

@Composable
private fun WeekRowBrackets(
    yearMonth: YearMonth,
    week: Int,
    modifier: Modifier = Modifier,
) {
    val textCache = rememberDetailStatTextCache()
    val fadeOn = MaterialTheme.colorScheme.surface
    val lineColor = OnSurface.fadedOneLevel(0.6f, fadeOn)
    val headerHeight = textCache.headerHeight
    // 换月时直接落在新的那一行，避免括号从上一月的位置滑过来。
    val highlight = remember(yearMonth) { Animatable(week.toFloat()) }
    LaunchedEffect(yearMonth, week) {
        highlight.animateTo(
            targetValue = week.toFloat(),
            animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
        )
    }
    Spacer(
        modifier.drawWithCache {
            val pageInset = MonthPagerHorizontalPadding.toPx()
            val pageWidth = (size.width - pageInset * 2f).coerceAtLeast(0f)
            val metrics = monthGridMetrics(
                width = pageWidth,
                height = size.height,
                headerHeight = headerHeight,
                colSpacing = MonthGridSpacing.toPx(),
                rowSpacing = MonthGridSpacing.toPx(),
            )
            val strokeWidth = WeekBracketStroke.toPx()
            val armLength = WeekBracketArm.toPx()
            val shapeGap = WeekBracketGap.toPx()
            val inset = strokeWidth / 2f
            val shapeInsetX = (metrics.colWidth - metrics.boxSize) / 2f
            val firstShapeLeft = pageInset + shapeInsetX
            val lastShapeRight = pageInset +
                (DETAIL_GRID_COLUMNS - 1) * (metrics.colWidth + metrics.colSpacing) +
                shapeInsetX + metrics.boxSize
            val row = highlight.value
            onDrawBehind {
                if (metrics.boxSize <= 0f || size.width <= strokeWidth) return@onDrawBehind
                val rawTop = shapeTopForRow(metrics, row)
                val top = rawTop.coerceIn(inset, size.height - inset)
                val bottom = (rawTop + metrics.boxSize).coerceIn(top, size.height - inset)
                if (bottom - top <= strokeWidth) return@onDrawBehind
                val leftX = (firstShapeLeft - shapeGap - armLength).coerceAtLeast(inset)
                val leftArm = (firstShapeLeft - shapeGap - leftX).coerceAtLeast(0f)
                val rightX = (lastShapeRight + shapeGap + armLength)
                    .coerceAtMost(size.width - inset)
                val rightArm = (rightX - lastShapeRight - shapeGap).coerceAtLeast(0f)
                drawWeekBracket(
                    color = lineColor,
                    x = leftX,
                    top = top,
                    bottom = bottom,
                    arm = leftArm,
                    openingRight = true,
                    strokeWidth = strokeWidth,
                )
                drawWeekBracket(
                    color = lineColor,
                    x = rightX,
                    top = top,
                    bottom = bottom,
                    arm = rightArm,
                    openingRight = false,
                    strokeWidth = strokeWidth,
                )
            }
        }
    )
}

private fun DrawScope.drawWeekBracket(
    color: Color,
    x: Float,
    top: Float,
    bottom: Float,
    arm: Float,
    openingRight: Boolean,
    strokeWidth: Float,
) {
    if (arm <= 0f || bottom <= top) return
    val path = Path().apply {
        val armEnd = if (openingRight) x + arm else x - arm
        moveTo(armEnd, top)
        lineTo(x, top)
        lineTo(x, bottom)
        lineTo(armEnd, bottom)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Butt,
            join = StrokeJoin.Miter,
        ),
    )
}

private fun DrawScope.drawShapeTodayMark(
    layout: TextLayoutResult,
    color: Color,
    shapeLeft: Float,
    shapeTop: Float,
    shapeBounds: Rect,
) {
    val inset = 1.dp.toPx()
    drawText(
        textLayoutResult = layout,
        color = color,
        topLeft = Offset(
            x = (shapeLeft + shapeBounds.right - layout.size.width - inset)
                .coerceAtLeast(shapeLeft),
            y = shapeTop + shapeBounds.top + inset,
        )
    )
}

private class MonthGridMetrics(
    val colSpacing: Float,
    val rowSpacing: Float,
    val colWidth: Float,
    val headerHeight: Float,
    val rowHeight: Float,
    val boxSize: Float,
)

/** 宽度用父约束，高度按列宽和形状预算一次算完。 */
private fun Modifier.weekStripSize(headerPx: Int): Modifier = layout { measurable, constraints ->
    val widthPx = if (constraints.hasBoundedWidth) constraints.maxWidth else constraints.minWidth
    val heightPx = weekStripHeightPx(
        widthPx = widthPx,
        headerPx = headerPx,
        columnSpacingPx = WeekColumnSpacing.roundToPx(),
        labelGapPx = WeekLabelShapeGap.roundToPx(),
        budgetPx = WeekShapeRowBudget.roundToPx(),
        maxInsetPx = WeekShapeMaxInset.roundToPx(),
    )
    val placeable = measurable.measure(Constraints.fixed(widthPx, heightPx))
    layout(widthPx, heightPx) {
        placeable.placeRelative(0, 0)
    }
}

private fun weekStripHeightPx(
    widthPx: Int,
    headerPx: Int,
    columnSpacingPx: Int,
    labelGapPx: Int,
    budgetPx: Int,
    maxInsetPx: Int,
): Int {
    val colWidth = (
        (widthPx - columnSpacingPx * (DETAIL_GRID_COLUMNS - 1)) / DETAIL_GRID_COLUMNS
        ).coerceAtLeast(0)
    val maxBox = (budgetPx - headerPx - maxInsetPx).coerceAtLeast(0)
    return headerPx + labelGapPx + minOf(colWidth, maxBox)
}

private fun monthGridMetrics(
    width: Float,
    height: Float,
    headerHeight: Float,
    colSpacing: Float,
    rowSpacing: Float,
): MonthGridMetrics {
    val colWidth = ((width - colSpacing * (DETAIL_GRID_COLUMNS - 1)) / DETAIL_GRID_COLUMNS)
        .coerceAtLeast(0f)
    val rowHeight = ((height - headerHeight - rowSpacing * DETAIL_GRID_ROWS) / DETAIL_GRID_ROWS)
        .coerceAtLeast(0f)
    return MonthGridMetrics(
        colSpacing = colSpacing,
        rowSpacing = rowSpacing,
        colWidth = colWidth,
        headerHeight = headerHeight,
        rowHeight = rowHeight,
        boxSize = minOf(colWidth, rowHeight).coerceAtLeast(0f)
    )
}

private fun cellOrigin(metrics: MonthGridMetrics, col: Int, row: Float): Offset {
    return Offset(
        x = col * (metrics.colWidth + metrics.colSpacing),
        y = metrics.headerHeight + metrics.rowSpacing + row * (metrics.rowHeight + metrics.rowSpacing)
    )
}

private fun shapeTopForRow(metrics: MonthGridMetrics, row: Float): Float {
    val origin = cellOrigin(metrics, col = 0, row = row)
    return origin.y + (metrics.rowHeight - metrics.boxSize) / 2f
}

private fun scaledShapePath(unitPolygonPath: Path, boxSize: Float): Path {
    val path = Path()
    if (boxSize <= 0f) return path
    path.addPath(unitPolygonPath)
    path.transform(Matrix().apply { scale(x = boxSize, y = boxSize) })
    path.translate(Offset(boxSize / 2f, boxSize / 2f) - path.getBounds().center)
    return path
}

private val PreviewYearMonth = YearMonth.of(2026, 11)
private val PreviewActiveColor = Color.hsl(140f, 0.35f, 0.45f)

private fun previewMonthDays(): List<StatDay> {
    val completed = buildSet {
        for (day in 1..30) {
            if (day % 3 != 0) add(LocalDate.of(2026, 11, day))
        }
        for (day in listOf(26, 28, 30)) {
            add(LocalDate.of(2026, 10, day))
        }
        for (day in listOf(2, 4, 6, 8, 10, 12)) {
            add(LocalDate.of(2026, 12, day))
        }
    }
    return monthGridDays(PreviewYearMonth, completed)
}

@Preview(name = "周", widthDp = 360, showBackground = true)
@Composable
private fun WeekStatCardPreview() {
    AppTheme {
        val days = previewMonthDays()
        var weekStart by remember { mutableStateOf(days.first().date) }
        WeekStatCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            cardShapeName = "Puffy",
            activeColor = PreviewActiveColor,
            year = PreviewYearMonth.year,
            weekStart = weekStart,
            completedDates = remember(days) {
                days.mapNotNullTo(hashSetOf()) { day ->
                    if (day.completed) day.date else null
                }
            },
            onWeekStartSelected = { weekStart = it },
        )
    }
}

@Preview(name = "月", widthDp = 360, heightDp = 400, showBackground = true)
@Composable
private fun MonthStatCardPreview() {
    AppTheme {
        var month by remember { mutableIntStateOf(PreviewYearMonth.monthValue) }
        var selectedWeek by remember { mutableIntStateOf(0) }
        val days = previewMonthDays()
        MonthStatCard(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            cardShapeName = "Puffy",
            activeColor = PreviewActiveColor,
            year = PreviewYearMonth.year,
            month = month,
            completedDates = remember(days) {
                days.mapNotNullTo(hashSetOf()) { day ->
                    if (day.completed) day.date else null
                }
            },
            selectedWeek = selectedWeek,
            onMonthSelected = { month = it },
            onWeekSelected = { selectedWeek = it },
        )
    }
}
