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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.junko.junkodaily.core.designsystem.ContainerLowest
import com.junko.junkodaily.core.designsystem.OnSurface
import com.junko.junkodaily.core.designsystem.property.PresetShape
import com.junko.junkodaily.feature.chart.R
import java.time.LocalDate
import java.time.YearMonth

internal const val DETAIL_GRID_COLUMNS = 7
internal const val DETAIL_GRID_ROWS = 6
private const val DETAIL_GRID_CELLS = DETAIL_GRID_COLUMNS * DETAIL_GRID_ROWS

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

/** 向白色靠近一档，浅色和深色主题里都更淡。 */
internal fun Color.fadedOneLevel(): Color = copy(alpha = 0.7f).compositeOver(Color.White)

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
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp)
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
    val monthLabels = stringArrayResource(R.array.chart_month_labels)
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
            Text(
                text = stringResource(R.string.chart_month_checked_days, monthLabel, checked),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = summaryStyle
            )
            Spacer(Modifier.height(6.dp))
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // 换月时重开高亮动画，避免白条从上一月的行滑过来。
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
                        selectedWeek = week,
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
    val unitPolygonPath = remember(cardShapeName) {
        PresetShape.fromName(cardShapeName).polygon.normalized()
    }.toPath()
    val numberOnShape = ContainerLowest
    val monthTagOnShape = OnSurface

    Spacer(
        modifier = modifier.drawWithCache {
            val colSpacing = 4.dp.toPx()
            val colWidth = ((size.width - colSpacing * (DETAIL_GRID_COLUMNS - 1)) / DETAIL_GRID_COLUMNS)
                .coerceAtLeast(0f)
            val headerHeight = textCache.headerHeight
            val shapeArea = (size.height - headerHeight - 4.dp.toPx()).coerceAtLeast(0f)
            val boxSize = minOf(colWidth, shapeArea).coerceAtLeast(0f)
            val shapePath = scaledShapePath(unitPolygonPath, boxSize)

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
                    val shapeTop = size.height - boxSize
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
                    if (!day.inSelectedMonth) {
                        val tag = textCache.monthTagLayouts.getOrNull(day.date.monthValue - 1)
                        if (tag != null) {
                            drawText(
                                textLayoutResult = tag,
                                color = monthTagOnShape,
                                topLeft = Offset(shapeLeft + 2.dp.toPx(), shapeTop + 1.dp.toPx())
                            )
                        }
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
    selectedWeek: Int,
    highlightRow: Float,
    onWeekSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val textCache = rememberDetailStatTextCache()
    val unitPolygonPath = remember(cardShapeName) {
        PresetShape.fromName(cardShapeName).polygon.normalized()
    }.toPath()
    val fadedActive = remember(activeColor) { activeColor.fadedOneLevel() }
    val inactiveColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val fadedInactive = remember(inactiveColor) { inactiveColor.fadedOneLevel() }
    val numberOnShape = ContainerLowest
    val highlightNumber = OnSurface
    val fadedNumber = OnSurface.copy(alpha = 0.55f)
    val monthTagColor = OnSurface.copy(alpha = 0.8f)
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
                val labelReserve = (textCache.monthTagLayouts.maxOfOrNull { it.size.height }?.toFloat() ?: 0f) +
                    2.dp.toPx()
                val metrics = monthGridMetrics(
                    width = size.width,
                    height = size.height,
                    headerHeight = headerHeight,
                    colSpacing = 3.dp.toPx(),
                    rowSpacing = 3.dp.toPx(),
                    labelReserve = labelReserve
                )
                val shapePath = scaledShapePath(unitPolygonPath, metrics.boxSize)
                val highlight = highlightRow
                val week = selectedWeek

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
                    val overlayTop = shapeTopForRow(metrics, highlight) - pad
                    val overlayHeight = metrics.boxSize + pad * 2f
                    val firstLeft = (metrics.colWidth - metrics.boxSize) / 2f - pad
                    val lastRight = (DETAIL_GRID_COLUMNS - 1) * (metrics.colWidth + metrics.colSpacing) +
                        (metrics.colWidth + metrics.boxSize) / 2f + pad
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.42f),
                        topLeft = Offset(firstLeft.coerceAtLeast(0f), overlayTop),
                        size = Size(
                            width = (lastRight.coerceAtMost(size.width) - firstLeft.coerceAtLeast(0f))
                                .coerceAtLeast(0f),
                            height = overlayHeight
                        ),
                        cornerRadius = CornerRadius(overlayHeight / 2f)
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
                            val numberColor = when {
                                row == week -> highlightNumber
                                day.inSelectedMonth -> numberOnShape
                                else -> fadedNumber
                            }
                            drawText(
                                textLayoutResult = dayLayout,
                                color = numberColor,
                                topLeft = Offset(
                                    x = shapeLeft + (metrics.boxSize - dayLayout.size.width) / 2f,
                                    y = shapeTop + (metrics.boxSize - dayLayout.size.height) / 2f
                                )
                            )
                        }
                        if (!day.inSelectedMonth) {
                            val tag = textCache.monthTagLayouts.getOrNull(day.date.monthValue - 1)
                            if (tag != null) {
                                drawText(
                                    textLayoutResult = tag,
                                    color = monthTagColor,
                                    topLeft = Offset(origin.x + 1.dp.toPx(), origin.y)
                                )
                            }
                        }
                    }
                }
            }
    )
}

private class DetailStatTextCache(
    val weekdayLayouts: List<TextLayoutResult>,
    val dayLayouts: List<TextLayoutResult>,
    val monthTagLayouts: List<TextLayoutResult>,
    val headerHeight: Float,
)

@Composable
private fun rememberDetailStatTextCache(): DetailStatTextCache {
    val weekdays = stringArrayResource(R.array.weekday_headers)
    val monthLabels = stringArrayResource(R.array.chart_month_labels)
    val textMeasurer = rememberTextMeasurer(cacheSize = 64)
    val weekdayStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        textAlign = TextAlign.Center,
        color = OnSurface.copy(alpha = 0.6f),
        letterSpacing = 0.sp
    )
    val dayStyle = MaterialTheme.typography.labelSmall.copy(
        textAlign = TextAlign.Center,
        fontFeatureSettings = "tnum",
        letterSpacing = 0.sp
    )
    val monthTagStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 8.sp,
        lineHeight = 10.sp,
        color = OnSurface,
        letterSpacing = 0.sp
    )
    return remember(weekdays, monthLabels, weekdayStyle, dayStyle, monthTagStyle) {
        val weekdayLayouts = weekdays.map { label ->
            textMeasurer.measure(text = label, style = weekdayStyle, maxLines = 1)
        }
        DetailStatTextCache(
            weekdayLayouts = weekdayLayouts,
            dayLayouts = List(31) { index ->
                textMeasurer.measure(text = "${index + 1}", style = dayStyle, maxLines = 1)
            },
            monthTagLayouts = monthLabels.map { label ->
                textMeasurer.measure(text = label, style = monthTagStyle, maxLines = 1)
            },
            headerHeight = weekdayLayouts.maxOfOrNull { it.size.height }?.toFloat() ?: 0f
        )
    }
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
    labelReserve: Float = 0f,
): MonthGridMetrics {
    val colWidth = ((width - colSpacing * (DETAIL_GRID_COLUMNS - 1)) / DETAIL_GRID_COLUMNS)
        .coerceAtLeast(0f)
    val rowHeight = ((height - headerHeight - rowSpacing * DETAIL_GRID_ROWS) / DETAIL_GRID_ROWS)
        .coerceAtLeast(0f)
    val shapeBound = (rowHeight - labelReserve).coerceAtLeast(0f)
    return MonthGridMetrics(
        colSpacing = colSpacing,
        rowSpacing = rowSpacing,
        colWidth = colWidth,
        headerHeight = headerHeight,
        rowHeight = rowHeight,
        boxSize = minOf(colWidth, shapeBound).coerceAtLeast(0f)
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
    return origin.y + metrics.rowHeight - metrics.boxSize
}

private fun scaledShapePath(unitPolygonPath: Path, boxSize: Float): Path {
    val path = Path()
    if (boxSize <= 0f) return path
    path.addPath(unitPolygonPath)
    path.transform(Matrix().apply { scale(x = boxSize, y = boxSize) })
    path.translate(Offset(boxSize / 2f, boxSize / 2f) - path.getBounds().center)
    return path
}
