package com.junko.junkodaily.feature.chart.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.RoundedPolygon
import com.junko.junkodaily.core.designsystem.ContainerLowest
import com.junko.junkodaily.core.designsystem.OnSurface
import com.junko.junkodaily.core.designsystem.isPhoneLandscape
import com.junko.junkodaily.core.designsystem.property.AssetIconImage
import com.junko.junkodaily.core.designsystem.property.AssetIcons
import com.junko.junkodaily.core.designsystem.property.PresetImage
import com.junko.junkodaily.core.designsystem.property.PresetShape
import com.junko.junkodaily.core.designsystem.property.rememberPresetImagePainter
import com.junko.junkodaily.core.designsystem.toComposeColor
import com.junko.junkodaily.core.model.RoutineCardsAndLogs
import com.junko.junkodaily.feature.chart.R

/**
 * 页面级共享的日历文字预测量缓存，避免列表中的每张卡片重复测量 7 个星期标题和 31 个日期数字。
 */
@Immutable
class MonthCalendarTextCache(
    val weekdayLayouts: List<TextLayoutResult>,
    val dayLayouts: List<TextLayoutResult>,
    val headerHeightPx: Float
)

@Composable
fun rememberMonthCalendarTextCache(): MonthCalendarTextCache {
    val weekdays = stringArrayResource(R.array.weekday_headers)
    val textMeasurer = rememberTextMeasurer(cacheSize = 48)
    val density = LocalDensity.current
    val weekdayStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        textAlign = TextAlign.Center,
        color = OnSurface.copy(alpha = 0.6f),
        letterSpacing = 0.sp
    )
    val dayStyle = MaterialTheme.typography.labelSmall.copy(
        textAlign = TextAlign.Center,
        color = ContainerLowest,
        letterSpacing = 0.sp
    )
    return remember(weekdays, density, weekdayStyle, dayStyle) {
        val weekdayResults = weekdays.map { label ->
            textMeasurer.measure(text = label, style = weekdayStyle, maxLines = 1)
        }
        val dayResults = List(31) { index ->
            textMeasurer.measure(text = "${index + 1}", style = dayStyle, maxLines = 1)
        }
        val headerHeight = weekdayResults.maxOfOrNull { it.size.height }?.toFloat() ?: 0f
        MonthCalendarTextCache(
            weekdayLayouts = weekdayResults,
            dayLayouts = dayResults,
            headerHeightPx = headerHeight
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MonthChartCard(
    modifier: Modifier = Modifier,
    cardAndLog: RoutineCardsAndLogs = RoutineCardsAndLogs(),
    daysInMonths: Int = 31,
    firstDayOffset: Int = 0,
    completedDaysMask: Int = 2,
    textCache: MonthCalendarTextCache = rememberMonthCalendarTextCache(),
    onChartClick: () -> Unit = {},
    singleColumn: Boolean = false,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    boundsTransform: BoundsTransform,
    cardId: Long,
) {
    val card = cardAndLog.card
    val unitPolygonPath = remember(card.cardShape) {
        PresetShape.fromName(card.cardShape).polygon.normalized()
    }.toPath()
    val cardColor = card.cardColor.toComposeColor()
    val inactiveColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val cardText = card.cardText
    val completedCount = completedDaysMask.countOneBits()
    val isLandscape = currentWindowAdaptiveInfo().isPhoneLandscape()
    val cardAspectRatio = when {
        !singleColumn -> 1f / 1.2f
        isLandscape -> 2.6f
        else -> 1.7f
    }

    Card(
        onClick = onChartClick,
        modifier = modifier.aspectRatio(cardAspectRatio),
        colors = CardDefaults.cardColors(
            containerColor = ContainerLowest
        ),
    ) {
        if (singleColumn) {
            // 左右栏按 weight 固定比例，标题只在左栏内换行省略。
            Row(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 10.dp, top = 10.dp, bottom = 8.dp)
            ) {
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Text(
                        text = cardText,
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Start
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        with(sharedTransitionScope) {
                            MonthChartImage(
                                cardImage = card.cardImage,
                                modifier = Modifier
                                    .fillMaxSize(0.78f)
                                    .sharedBounds(
                                        sharedContentState = rememberSharedContentState("card_bounds${cardId}"),
                                        animatedVisibilityScope = animatedVisibilityScope,
                                        boundsTransform = boundsTransform,
                                        clipInOverlayDuringTransition = OverlayClip(MaterialTheme.shapes.medium)
                                    )
                            )
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                MonthCalendarPane(
                    daysInMonths = daysInMonths,
                    firstDayOffset = firstDayOffset,
                    completedDaysMask = completedDaysMask,
                    completedCount = completedCount,
                    activeColor = cardColor,
                    inactiveColor = inactiveColor,
                    unitPolygonPath = unitPolygonPath,
                    textCache = textCache,
                    modifier = Modifier
                        .weight(1.5f)
                        .fillMaxHeight()
                )
            }
        } else {
            Spacer(Modifier.height(8.dp))
            Text(
                cardText,
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 10.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            MonthCalendarPane(
                daysInMonths = daysInMonths,
                firstDayOffset = firstDayOffset,
                completedDaysMask = completedDaysMask,
                completedCount = completedCount,
                activeColor = cardColor,
                inactiveColor = inactiveColor,
                unitPolygonPath = unitPolygonPath,
                textCache = textCache,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 10.dp),
                overlay = {
                    with(sharedTransitionScope) {
                        MonthChartImage(
                            cardImage = card.cardImage,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .sharedBounds(
                                    sharedContentState = rememberSharedContentState("card_bounds${cardId}"),
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    boundsTransform = boundsTransform,
                                    clipInOverlayDuringTransition = OverlayClip(MaterialTheme.shapes.medium)
                                ),
                            alpha = 0f
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun MonthChartImage(
    cardImage: String,
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
) {
    val assetPath = remember(cardImage) { AssetIcons.assetPath(cardImage) }
    if (assetPath != null) {
        Box(Modifier.fillMaxSize(0.8f), contentAlignment = Alignment.Center) {
            AssetIconImage(
                assetPath = assetPath,
                modifier = if (alpha < 1f) modifier.alpha(alpha) else modifier,
            )
        }
    } else {
        val imageResId = remember(cardImage) { PresetImage.fromResName(cardImage).resId }
        Image(
            painter = rememberPresetImagePainter(imageResId),
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Fit,
            alpha = alpha,
        )
    }
}

@Composable
private fun MonthCalendarPane(
    daysInMonths: Int,
    firstDayOffset: Int,
    completedDaysMask: Int,
    completedCount: Int,
    activeColor: Color,
    inactiveColor: Color,
    unitPolygonPath: Path,
    textCache: MonthCalendarTextCache,
    modifier: Modifier = Modifier,
    overlay: @Composable BoxScope.() -> Unit = {},
) {
    Box(modifier) {
        MonthCalendarGrid(
            daysInMonths = daysInMonths,
            firstDayOffset = firstDayOffset,
            completedDaysMask = completedDaysMask,
            activeColor = activeColor,
            inactiveColor = inactiveColor,
            unitPolygonPath = unitPolygonPath,
            textCache = textCache,
            modifier = Modifier.fillMaxSize().padding(bottom = 10.dp)
        )
        overlay()
        Row(
            Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.weight(4f))

            Spacer(
                Modifier
                    .size(15.dp)
                    .drawPolygonShape(unitPolygonPath, activeColor)
            )
            Spacer(Modifier.weight(0.1f))
            Box {
                Text("00", Modifier.alpha(0f))
                Text("$completedCount")
            }
            Spacer(Modifier.weight(0.4f))

            Spacer(
                Modifier
                    .size(15.dp)
                    .drawPolygonShape(unitPolygonPath, inactiveColor)
            )
            Spacer(Modifier.weight(0.1f))
            Box {
                Text("00", Modifier.alpha(0f))
                Text("${daysInMonths - completedCount}")
            }
            Spacer(Modifier.weight(0.1f))
        }
    }
}

/**
 * 单节点 Canvas 绘制的轻量级月历网格，将原先 ~115 个 LayoutNode、38 个 Text 和 31 次复杂 Path 裁剪合并为 1 个绘制节点。
 */
@Composable
private fun MonthCalendarGrid(
    daysInMonths: Int,
    firstDayOffset: Int,
    completedDaysMask: Int,
    activeColor: Color,
    inactiveColor: Color,
    unitPolygonPath: Path,
    textCache: MonthCalendarTextCache,
    modifier: Modifier = Modifier,
) {
    // 行高始终按 6 行分配。短月份只把日期画在实际占用的 4 或 5 行上，多边形尺寸与六行月份一致。
    val layoutRows = 6

    Spacer(
        modifier = modifier.drawWithCache {
            val colSpacing = 1.dp.toPx()
            val rowSpacing = 3.dp.toPx()
            val colWidth = (size.width - colSpacing * 6f) / 7f
            val headerHeight = textCache.headerHeightPx
            val availableGridHeight = (size.height - headerHeight - rowSpacing * layoutRows).coerceAtLeast(0f)
            val rowHeight = availableGridHeight / layoutRows
            val boxSize = minOf(colWidth, rowHeight).coerceAtLeast(0f)

            val dayShapePath = Path()
            if (boxSize > 0f) {
                dayShapePath.addPath(unitPolygonPath)
                val matrix = Matrix().apply {
                    scale(x = boxSize, y = boxSize)
                }
                dayShapePath.transform(matrix)
                val targetCenter = Offset(boxSize / 2f, boxSize / 2f)
                dayShapePath.translate(targetCenter - dayShapePath.getBounds().center)
            }

            onDrawBehind {
                // 1. 绘制顶部星期栏
                val weekdays = textCache.weekdayLayouts
                for (col in 0 until minOf(7, weekdays.size)) {
                    val layout = weekdays[col]
                    val colLeft = col * (colWidth + colSpacing)
                    val textX = colLeft + (colWidth - layout.size.width) / 2f
                    val textY = (headerHeight - layout.size.height) / 2f
                    drawText(
                        textLayoutResult = layout,
                        topLeft = Offset(textX, textY)
                    )
                }

                if (boxSize <= 0f) return@onDrawBehind

                // 2. 绘制每日多边形背景与日期数字
                val dayLayouts = textCache.dayLayouts
                for (dayNumber in 1..daysInMonths) {
                    val slotIndex = firstDayOffset + dayNumber - 1
                    val rowIndex = slotIndex / 7
                    val colIndex = slotIndex % 7

                    val colLeft = colIndex * (colWidth + colSpacing)
                    val rowTop = headerHeight + rowSpacing + rowIndex * (rowHeight + rowSpacing)

                    val squareLeft = colLeft + (colWidth - boxSize) / 2f
                    val squareTop = rowTop + (rowHeight - boxSize) / 2f

                    val isCompleted = (completedDaysMask and (1 shl dayNumber)) != 0
                    val bgColor = if (isCompleted) activeColor else inactiveColor

                    translate(left = squareLeft, top = squareTop) {
                        drawPath(
                            path = dayShapePath,
                            color = bgColor,
                            style = Fill
                        )
                    }

                    val dayLayout = dayLayouts.getOrNull(dayNumber - 1)
                    if (dayLayout != null) {
                        val textX = colLeft + (colWidth - dayLayout.size.width) / 2f
                        val textY = rowTop + (rowHeight - dayLayout.size.height) / 2f
                        drawText(
                            textLayoutResult = dayLayout,
                            topLeft = Offset(textX, textY)
                        )
                    }
                }
            }
        }
    )
}

private fun Modifier.drawPolygonShape(
    unitPolygonPath: Path,
    color: Color
): Modifier = this.drawWithCache {
    val shapePath = Path()
    shapePath.addPath(unitPolygonPath)
    val matrix = Matrix().apply {
        scale(x = size.width, y = size.height)
    }
    shapePath.transform(matrix)
    shapePath.translate(size.center - shapePath.getBounds().center)

    onDrawBehind {
        drawPath(
            path = shapePath,
            color = color,
            style = Fill
        )
    }
}

@Preview
@Composable
private fun Preview() {
    MonthChartCardPreview()
}

@Preview(name = "单列", widthDp = 390, heightDp = 280)
@Composable
private fun PreviewSingleColumn() {
    MonthChartCardPreview(singleColumn = true)
}

@Preview(name = "横屏", widthDp = 840, heightDp = 400)
@Composable
private fun PreviewLandscape() {
    MonthChartCardPreview(singleColumn = true)
}

@Composable
private fun MonthChartCardPreview(singleColumn: Boolean = false) {
    SharedTransitionLayout {
        AnimatedContent(
            targetState = true
        ) { isShow ->
            if (isShow) {
                MonthChartCard(
                    singleColumn = singleColumn,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@AnimatedContent,
                    boundsTransform = BoundsTransform { _, _ -> tween<Rect>() },
                    cardId = 0L
                )
            }
        }
    }
}
    