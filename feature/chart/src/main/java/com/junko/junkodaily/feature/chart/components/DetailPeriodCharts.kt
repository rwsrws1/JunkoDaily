package com.junko.junkodaily.feature.chart.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.junko.junkodaily.core.designsystem.ContainerLowest
import com.junko.junkodaily.core.designsystem.OnSurface
import com.junko.junkodaily.core.designsystem.fadedOneLevel
import com.junko.junkodaily.core.designsystem.property.PresetShape
import com.junko.junkodaily.core.designsystem.theme.AppTheme
import com.junko.junkodaily.feature.chart.R
import java.time.LocalDate
import java.time.YearMonth

internal const val DETAIL_GRID_COLUMNS = 7
internal const val DETAIL_GRID_ROWS = 6
private const val DETAIL_GRID_CELLS = DETAIL_GRID_COLUMNS * DETAIL_GRID_ROWS
private val WeekColumnSpacing = 4.dp
private val WeekLabelShapeGap = 2.dp
private val WeekShapeRowBudget = 76.dp
private val WeekShapeMaxInset = 4.dp

internal data class StatDay(
    val date: LocalDate,
    val inSelectedMonth: Boolean,
    val completed: Boolean,
)

/** 以周日为第 0 列，固定铺满 6 周。月首之前、月末之后的格子属于相邻月份。 */
internal fun monthGridDays(
    yearMonth: YearMonth,
    completedDates: Set<LocalDate>,
): List<StatDay> {
    val first = yearMonth.atDay(1)
    val start = first.minusDays((first.dayOfWeek.value % 7).toLong())
    return List(DETAIL_GRID_CELLS) { offset ->
        val date = start.plusDays(offset.toLong())
        StatDay(
            date = date,
            inSelectedMonth = date.year == yearMonth.year && date.monthValue == yearMonth.monthValue,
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
    days: List<StatDay>,
) {
    if (days.size != DETAIL_GRID_COLUMNS) return
    val inactiveColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val summaryStyle = MaterialTheme.typography.bodyLarge.copy(
        color = OnSurface,
        fontFeatureSettings = "tnum"
    )
    val start = days.first().date
    val end = days.last().date
    val checked = days.count { it.completed }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = ContainerLowest),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 6.dp),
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
            WeekShapeRow(
                days = days,
                cardShapeName = cardShapeName,
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MonthStatCard(
    modifier: Modifier = Modifier,
    cardShapeName: String,
    activeColor: Color,
    yearMonth: YearMonth,
    days: List<StatDay>,
    selectedWeek: Int,
    onWeekSelected: (Int) -> Unit,
) {
    if (days.size != DETAIL_GRID_CELLS) return
    val monthLabels = stringArrayResource(R.array.chart_month_full_labels)
    val summaryStyle = MaterialTheme.typography.bodyLarge.copy(
        color = OnSurface,
        fontFeatureSettings = "tnum"
    )
    val monthLabel = monthLabels.getOrElse(yearMonth.monthValue - 1) {
        yearMonth.monthValue.toString()
    }
    val checked = days.count { it.inSelectedMonth && it.completed }
    val week = selectedWeek.coerceIn(0, DETAIL_GRID_ROWS - 1)

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = ContainerLowest),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 6.dp),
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
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // 换月时重开高亮动画，避免括号从上一月的行滑过来。
                key(yearMonth) {
                    val highlightRow by animateFloatAsState(
                        targetValue = week.toFloat(),
                        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                        label = "weekHighlight"
                    )
                    MonthShapeGrid(
                        days = days,
                        cardShapeName = cardShapeName,
                        activeColor = activeColor,
                        highlightRow = highlightRow,
                        onWeekSelected = onWeekSelected,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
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
            .layout { measurable, constraints ->
                val width = if (constraints.hasBoundedWidth) {
                    constraints.maxWidth
                } else {
                    constraints.minWidth
                }
                val colSpacingPx = WeekColumnSpacing.roundToPx()
                val gapPx = WeekLabelShapeGap.roundToPx()
                val colWidth = (
                    (width - colSpacingPx * (DETAIL_GRID_COLUMNS - 1)) / DETAIL_GRID_COLUMNS
                    ).coerceAtLeast(0)
                val headerPx = textCache.headerHeight.toInt().coerceAtLeast(0)
                val maxBox = (WeekShapeRowBudget.roundToPx() - headerPx - WeekShapeMaxInset.roundToPx())
                    .coerceAtLeast(0)
                val box = minOf(colWidth, maxBox)
                val height = headerPx + gapPx + box
                val placeable = measurable.measure(Constraints.fixed(width, height))
                layout(placeable.width, placeable.height) {
                    placeable.place(0, 0)
                }
            }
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
                    for (col in 0 until minOf(DETAIL_GRID_COLUMNS, textCache.weekdayLayouts.size)) {
                        val layout = textCache.weekdayLayouts[col]
                        val colLeft = col * (colWidth + colSpacing)
                        drawText(
                            textLayoutResult = layout,
                            topLeft = Offset(
                                x = colLeft + (colWidth - layout.size.width) / 2f,
                                y = 0f
                            )
                        )
                    }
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
    highlightRow: Float,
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
    val ringColor = OnSurface.fadedOneLevel(0.6F, fadeOn)
    val fadedNumber = remember(numberOnShape) { numberOnShape.fadedOneLevel(color = fadeOn) }
    val onWeekSelectedState = rememberUpdatedState(onWeekSelected)
    val headerHeight = textCache.headerHeight

    Spacer(
        modifier = modifier
            .pointerInput(headerHeight) {
                detectTapGestures { tap ->
                    val metrics = monthGridMetrics(
                        width = size.width.toFloat(),
                        height = size.height.toFloat(),
                        headerHeight = headerHeight,
                        colSpacing = 3.dp.toPx(),
                        rowSpacing = 3.dp.toPx()
                    )
                    if (tap.y <= metrics.headerHeight || metrics.rowHeight <= 0f) {
                        return@detectTapGestures
                    }
                    val row = (
                        (tap.y - metrics.headerHeight) / (metrics.rowHeight + metrics.rowSpacing)
                        ).toInt().coerceIn(0, DETAIL_GRID_ROWS - 1)
                    onWeekSelectedState.value(row)
                }
            }
            .drawWithCache {
                val metrics = monthGridMetrics(
                    width = size.width,
                    height = size.height,
                    headerHeight = headerHeight,
                    colSpacing = 3.dp.toPx(),
                    rowSpacing = 3.dp.toPx()
                )
                val shapePath = scaledShapePath(unitPolygonPath, metrics.boxSize)
                val shapeBounds = shapePath.getBounds()
                val highlight = highlightRow
                val ringStroke = Stroke(
                    width = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                )

                onDrawBehind {
                    val weekdays = textCache.weekdayLayouts
                    for (col in 0 until minOf(DETAIL_GRID_COLUMNS, weekdays.size)) {
                        val layout = weekdays[col]
                        val colLeft = col * (metrics.colWidth + metrics.colSpacing)
                        drawText(
                            textLayoutResult = layout,
                            topLeft = Offset(
                                x = colLeft + (metrics.colWidth - layout.size.width) / 2f,
                                y = (metrics.headerHeight - layout.size.height) / 2f
                            )
                        )
                    }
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

                    val pad = 1.5.dp.toPx()
                    val horizontalPad = 6.dp.toPx()
                    val overlayTop = shapeTopForRow(metrics, highlight) - pad
                    val overlayBottom = overlayTop + metrics.boxSize + pad * 2f
                    val firstLeft = (metrics.colWidth - metrics.boxSize) / 2f - horizontalPad
                    val lastRight = (DETAIL_GRID_COLUMNS - 1) * (metrics.colWidth + metrics.colSpacing) +
                        (metrics.colWidth + metrics.boxSize) / 2f + horizontalPad
                    drawWeekEndBrackets(
                        left = firstLeft,
                        top = overlayTop,
                        right = lastRight,
                        bottom = overlayBottom,
                        armLength = (overlayBottom - overlayTop) * 0.24f,
                        cornerRadius = 3.dp.toPx(),
                        color = ringColor,
                        stroke = ringStroke,
                    )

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

private fun DrawScope.drawWeekEndBrackets(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    armLength: Float,
    cornerRadius: Float,
    color: Color,
    stroke: Stroke,
) {
    val width = right - left
    val height = bottom - top
    if (width <= 0f || height <= 0f) return
    val arm = armLength.coerceIn(0f, width * 0.22f)
    val corner = cornerRadius.coerceIn(0f, minOf(arm, height / 2f))
    val brackets = Path().apply {
        addEndBracket(edgeX = left, top = top, bottom = bottom, arm = arm, corner = corner, opensRight = true)
        addEndBracket(edgeX = right, top = top, bottom = bottom, arm = arm, corner = corner, opensRight = false)
    }
    drawPath(path = brackets, color = color, style = stroke)
}

private fun Path.addEndBracket(
    edgeX: Float,
    top: Float,
    bottom: Float,
    arm: Float,
    corner: Float,
    opensRight: Boolean,
) {
    val direction = if (opensRight) 1f else -1f
    val armTip = edgeX + direction * arm
    if (corner <= 0f) {
        moveTo(armTip, top)
        lineTo(edgeX, top)
        lineTo(edgeX, bottom)
        lineTo(armTip, bottom)
        return
    }
    moveTo(armTip, top)
    lineTo(edgeX + direction * corner, top)
    arcTo(
        rect = bracketCornerRect(edgeX = edgeX, edgeY = top, corner = corner, direction = direction, atTop = true),
        startAngleDegrees = -90f,
        sweepAngleDegrees = if (opensRight) -90f else 90f,
        forceMoveTo = false,
    )
    lineTo(edgeX, bottom - corner)
    arcTo(
        rect = bracketCornerRect(edgeX = edgeX, edgeY = bottom, corner = corner, direction = direction, atTop = false),
        startAngleDegrees = if (opensRight) 180f else 0f,
        sweepAngleDegrees = if (opensRight) -90f else 90f,
        forceMoveTo = false,
    )
    lineTo(armTip, bottom)
}

private fun bracketCornerRect(
    edgeX: Float,
    edgeY: Float,
    corner: Float,
    direction: Float,
    atTop: Boolean,
): Rect {
    val span = corner * 2f
    return Rect(
        left = if (direction > 0f) edgeX else edgeX - span,
        top = if (atTop) edgeY else edgeY - span,
        right = if (direction > 0f) edgeX + span else edgeX,
        bottom = if (atTop) edgeY + span else edgeY,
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
        WeekStatCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            cardShapeName = "Puffy",
            activeColor = PreviewActiveColor,
            days = previewMonthDays().take(DETAIL_GRID_COLUMNS),
        )
    }
}

@Preview(name = "月", widthDp = 360, heightDp = 400, showBackground = true)
@Composable
private fun MonthStatCardPreview() {
    AppTheme {
        var selectedWeek by remember { mutableIntStateOf(0) }
        MonthStatCard(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            cardShapeName = "Puffy",
            activeColor = PreviewActiveColor,
            yearMonth = PreviewYearMonth,
            days = previewMonthDays(),
            selectedWeek = selectedWeek,
            onWeekSelected = { selectedWeek = it },
        )
    }
}
