package com.junko.junkodaily.feature.calendar

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.toPath
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.junko.junkodaily.core.designsystem.Black
import com.junko.junkodaily.core.designsystem.Container
import com.junko.junkodaily.core.designsystem.ContainerLowest
import com.junko.junkodaily.core.designsystem.OnSurface
import com.junko.junkodaily.core.designsystem.White
import com.junko.junkodaily.core.designsystem.components.AppBarBackupTitle
import com.junko.junkodaily.core.designsystem.components.DataBackupOverlay
import com.junko.junkodaily.core.designsystem.components.FloatingActionButtonPrimary
import com.junko.junkodaily.core.designsystem.components.PortalOverlay
import com.junko.junkodaily.core.designsystem.components.PullCollapsibleHeader
import com.junko.junkodaily.core.designsystem.components.rememberPullCollapsibleHeaderState
import com.junko.junkodaily.core.designsystem.icons.AppIcons
import com.junko.junkodaily.core.designsystem.isPhoneLandscape
import com.junko.junkodaily.core.designsystem.property.PresetShape
import com.junko.junkodaily.core.designsystem.theme.AppTheme
import com.junko.junkodaily.core.designsystem.toComposeColor
import com.junko.junkodaily.core.model.RoutineCard
import com.junko.junkodaily.core.model.RoutineCardsAndLogs
import com.junko.junkodaily.core.model.RoutineDailyLog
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

private const val CALENDAR_WEEKS = 6
private const val DAYS_PER_WEEK = 7
private const val TOTAL_CALENDAR_SLOTS = CALENDAR_WEEKS * DAYS_PER_WEEK
private const val MAX_SHAPES_PER_CELL = 15

@Immutable
private data class CalendarDayShape(
    val color: Color,
    val shape: PresetShape
)

@Immutable
private data class CalendarDaySlot(
    val date: LocalDate,
    val dayOfMonth: Int,
    val isCurrentMonth: Boolean,
    val shapes: List<CalendarDayShape>
)

@Immutable
private data class CalendarDayLogItem(
    val card: RoutineCard,
    val log: RoutineDailyLog,
)

@Immutable
private class CalendarTextCache(
    val weekdayLayouts: List<TextLayoutResult>,
    val activeDayLayouts: List<TextLayoutResult>,
    val dimmedDayLayouts: List<TextLayoutResult>,
    val maxWeekdayWidthPx: Float,
    val maxWeekdayHeightPx: Float,
    val maxDayWidthPx: Float,
    val maxDayHeightPx: Float,
)

@Composable
private fun rememberCalendarTextCache(): CalendarTextCache {
    val weekdays = stringArrayResource(R.array.weekday_headers)
    val textMeasurer = rememberTextMeasurer(cacheSize = 80)
    val density = LocalDensity.current
    val weekdayStyle = MaterialTheme.typography.labelMedium.copy(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center,
        color = OnSurface.copy(alpha = 0.65f),
        letterSpacing = 0.sp
    )
    val activeDayStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
        color = OnSurface,
        letterSpacing = 0.sp
    )
    val dimmedDayStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 11.sp,
        fontWeight = FontWeight.Normal,
        textAlign = TextAlign.Center,
        color = OnSurface.copy(alpha = 0.3f),
        letterSpacing = 0.sp
    )
    return remember(weekdays, density, weekdayStyle, activeDayStyle, dimmedDayStyle) {
        val weekdayResults = weekdays.map { label ->
            textMeasurer.measure(text = label, style = weekdayStyle, maxLines = 1)
        }
        val activeDayResults = List(31) { index ->
            textMeasurer.measure(text = "${index + 1}", style = activeDayStyle, maxLines = 1)
        }
        val dimmedDayResults = List(31) { index ->
            textMeasurer.measure(text = "${index + 1}", style = dimmedDayStyle, maxLines = 1)
        }
        CalendarTextCache(
            weekdayLayouts = weekdayResults,
            activeDayLayouts = activeDayResults,
            dimmedDayLayouts = dimmedDayResults,
            maxWeekdayWidthPx = weekdayResults.maxOfOrNull { it.size.width }?.toFloat() ?: 0f,
            maxWeekdayHeightPx = weekdayResults.maxOfOrNull { it.size.height }?.toFloat() ?: 0f,
            maxDayWidthPx = activeDayResults.maxOfOrNull { it.size.width }?.toFloat() ?: 0f,
            maxDayHeightPx = activeDayResults.maxOfOrNull { it.size.height }?.toFloat() ?: 0f,
        )
    }
}

@Composable
fun CalendarViewModelScreen(
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CalendarScreen(
        modifier = modifier,
        uiState = uiState,
        onExportData = viewModel::exportData,
        onImportData = viewModel::importData
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    uiState: CalendarContract.UiState = CalendarContract.UiState(),
    onExportData: suspend () -> String = { "" },
    onImportData: suspend (String) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val cardsAndLogs = uiState.cardsAndLogs

    val pageSize = remember { 12 }
    val tabList = remember { List(pageSize) { it } }
    var selectPage by remember { mutableIntStateOf(tabList.lastIndex) }
    val pagerState = rememberPagerState(initialPage = selectPage, pageCount = { pageSize })
    val tabScrollState = rememberScrollState()
    var isShowHeader by rememberSaveable { mutableStateOf(false) }
    var isShowBackupDialog by rememberSaveable { mutableStateOf(false) }

    val today = remember { LocalDate.now() }
    val currentDay by remember {
        derivedStateOf {
            today.minusMonths((tabList.lastIndex - pagerState.currentPage).toLong())
        }
    }
    val yearStr by remember {
        derivedStateOf {
            currentDay.year
        }
    }
    val monthStr by remember {
        derivedStateOf {
            currentDay.monthValue
        }
    }

    var isShowDayDetail by rememberSaveable { mutableStateOf(false) }
    var selectedDateEpochDay by rememberSaveable { mutableLongStateOf(today.toEpochDay()) }
    val selectedDate = remember(selectedDateEpochDay) {
        LocalDate.ofEpochDay(selectedDateEpochDay)
    }

    val spatialSpecRect = MaterialTheme.motionScheme.slowSpatialSpec<Rect>()
    val effectSpecFloat = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
    val customBoundsTransform = remember(spatialSpecRect) {
        BoundsTransform { _, _ -> spatialSpecRect }
    }

    val isLandscape = adaptiveInfo.isPhoneLandscape()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Container)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(Container)
                .then(
                    if (isLandscape) {
                        Modifier
                            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Start))
                            .padding(start = 84.dp)
                    } else {
                        Modifier
                    }
                ),
            topBar = {
                CenterAlignedTopAppBar(
                    navigationIcon = {
                        Card(
                            modifier = Modifier
                                .padding(start = 10.dp)
                                .size(50.dp)
                                .clickable(
                                    onClick = if (!isShowDayDetail) {
                                        { isShowHeader = !isShowHeader }
                                    } else {
                                        { isShowDayDetail = false }
                                    },
                                    indication = null,
                                    interactionSource = null
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = ContainerLowest
                            )
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .background(Black),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedContent(
                                    targetState = isShowDayDetail to isShowHeader
                                ) { (showDayDetail, showHeader) ->
                                    when {
                                        showDayDetail -> {
                                            Text(
                                                text = stringResource(
                                                    R.string.checkin_month_day_format,
                                                    selectedDate.monthValue,
                                                    selectedDate.dayOfMonth
                                                ),
                                                style = MaterialTheme.typography.titleSmallEmphasized.copy(
                                                    color = White,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                maxLines = 1
                                            )
                                        }

                                        showHeader -> {
                                            Text(
                                                "$yearStr",
                                                style = MaterialTheme.typography.titleMediumEmphasized.copy(color = White)
                                            )
                                        }

                                        else -> {
                                            Text(
                                                "$yearStr",
                                                style = MaterialTheme.typography.labelSmall.copy(color = White)
                                            )
                                        }
                                    }
                                }
                            }
                            AnimatedContent(
                                targetState = isShowDayDetail || isShowHeader
                            ) { isShow ->
                                if (!isShow) {
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1.5f / 1f)
                                            .background(ContainerLowest),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "$monthStr",
                                            style = MaterialTheme.typography.titleLarge.copy(color = OnSurface)
                                        )
                                    }
                                }
                            }
                        }
                    },
                    title = {
                        AppBarBackupTitle()
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                isShowBackupDialog = true
                            }
                        ) {
                            Icon(painterResource(AppIcons.settings), null)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Container
                    )
                )
            }
        ) { paddingValues ->
            val contentScrollState = rememberScrollState()
            var pagerHeightPx by remember { mutableIntStateOf(0) }
            val headerCollapsibleState = rememberPullCollapsibleHeaderState(
                expanded = isShowHeader,
                onExpandedChange = { isShowHeader = it },
                enabled = !isShowDayDetail
            )

            Column(
                Modifier
                    .fillMaxSize()
                    .background(Container)
                    .padding(paddingValues)
                    .consumeWindowInsets(paddingValues)
                    .nestedScroll(headerCollapsibleState.nestedScrollConnection)
                    .layout { measurable, constraints ->
                        pagerHeightPx = constraints.maxHeight
                        val placeable = measurable.measure(constraints)
                        layout(placeable.width, placeable.height) {
                            placeable.placeRelative(0, 0)
                        }
                    }
            ) {
                PullCollapsibleHeader(
                    state = headerCollapsibleState
                ) {
                    PrimaryScrollableTabRow(
                        modifier = Modifier.fillMaxWidth(),
                        selectedTabIndex = pagerState.currentPage,
                        scrollState = tabScrollState,
                        indicator = {},
                        divider = {},
                        minTabWidth = 0.dp,
                        containerColor = Container,
                    ) {
                        tabList.forEachIndexed { index, _ ->
                            val isSelected = pagerState.currentPage == index
                            val tabDate = today.minusMonths((tabList.lastIndex - index).toLong())

                            Tab(
                                selected = isSelected,
                                onClick = {
                                    selectPage = index
                                    scope.launch {
                                        pagerState.animateScrollToPage(selectPage)
                                    }
                                },
                                modifier = Modifier
                                    .height(60.dp)
                                    .padding(horizontal = 4.dp, vertical = 5.dp)
                                    .aspectRatio(1f / 1f)
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(if (isSelected) Black else ContainerLowest),
                                selectedContentColor = Color.White,
                                unselectedContentColor = Container
                            ) {
                                Box(
                                    Modifier.fillMaxHeight(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${tabDate.monthValue}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                BackHandler(enabled = isShowDayDetail) {
                    isShowDayDetail = false
                }

                val textCache = rememberCalendarTextCache()
                val unitPolygonPaths = remember {
                    PresetShape.entries.associateWith { preset ->
                        preset.polygon.normalized().toPath().asComposePath()
                    }
                }

                SharedTransitionLayout {
                    AnimatedContent(
                        targetState = isShowDayDetail,
                        transitionSpec = {
                            fadeIn(animationSpec = effectSpecFloat, 0f) togetherWith
                                fadeOut(animationSpec = effectSpecFloat, 0f)
                        }
                    ) { isShow ->
                        if (isShow) {
                            CalendarDayDetailPage(
                                selectedDate = selectedDate,
                                cardsAndLogs = cardsAndLogs,
                                isLandscape = isLandscape,
                                cardModifier = Modifier.sharedBounds(
                                    sharedContentState = rememberSharedContentState("calendar_day_${selectedDate}"),
                                    animatedVisibilityScope = this@AnimatedContent,
                                    boundsTransform = customBoundsTransform,
                                    clipInOverlayDuringTransition = OverlayClip(MaterialTheme.shapes.large)
                                ),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .navigationBarsPadding()
                                    .padding(
                                        start = if (isLandscape) 12.dp else 16.dp,
                                        end = 16.dp,
                                        top = if (isLandscape) 4.dp else 8.dp,
                                        bottom = if (isLandscape) 12.dp else 84.dp
                                    )
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(contentScrollState)
                            ) {
                                HorizontalPager(
                                    state = pagerState,
                                    key = { it },
                                    pageSize = PageSize.Fill,
                                    beyondViewportPageCount = 0,
                                    pageSpacing = 10.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .layout { measurable, constraints ->
                                            val targetHeight = if (pagerHeightPx > 0) pagerHeightPx else constraints.maxHeight
                                            val placeable = measurable.measure(
                                                constraints.copy(
                                                    minHeight = targetHeight,
                                                    maxHeight = targetHeight
                                                )
                                            )
                                            layout(placeable.width, placeable.height) {
                                                placeable.placeRelative(0, 0)
                                            }
                                        }
                                        .background(Container)
                                ) { page ->
                                    val pageDay = remember(page, today) {
                                        today.minusMonths((tabList.lastIndex - page).toLong())
                                    }

                                    MonthCalendarOverviewPage(
                                        cardsAndLogs = cardsAndLogs,
                                        currentYear = pageDay.year,
                                        currentMonth = pageDay.monthValue,
                                        isLandscape = isLandscape,
                                        textCache = textCache,
                                        unitPolygonPaths = unitPolygonPaths,
                                        enableSharedTransition = page == pagerState.currentPage,
                                        sharedTransitionScope = this@SharedTransitionLayout,
                                        animatedVisibilityScope = this@AnimatedContent,
                                        boundsTransform = customBoundsTransform,
                                        onDayClick = { clickedDate ->
                                            selectedDateEpochDay = clickedDate.toEpochDay()
                                            isShowHeader = false
                                            isShowDayDetail = true
                                        },
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .navigationBarsPadding()
                                            .padding(
                                                start = if (isLandscape) 12.dp else 16.dp,
                                                end = 16.dp,
                                                top = if (isLandscape) 4.dp else 8.dp,
                                                bottom = if (isLandscape) 12.dp else 84.dp
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = if (isLandscape) {
                Modifier
                    .align(Alignment.CenterStart)
                    .offset(y = 126.dp)
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Start))
                    .padding(start = 18.dp)
            } else {
                Modifier
                    .align(Alignment.BottomCenter)
                    .offset(x = 126.dp)
            }
        ) {
            AnimatedVisibility(
                visible = isShowDayDetail,
                enter = slideInVertically(
                    initialOffsetY = { if (isLandscape) it * 2 else it },
                    animationSpec = MaterialTheme.motionScheme.slowSpatialSpec()
                ) + fadeIn(animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(), 0.5f),
                exit = slideOutVertically(
                    targetOffsetY = { if (isLandscape) it * 2 else it },
                    animationSpec = MaterialTheme.motionScheme.slowSpatialSpec()
                ) + fadeOut(animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(), 0f)
            ) {
                FloatingActionButtonPrimary(
                    modifier = if (isLandscape) {
                        Modifier
                    } else {
                        Modifier
                            .navigationBarsPadding()
                            .padding(bottom = 18.dp)
                    },
                    onClick = {
                        isShowDayDetail = false
                    },
                    containerColor = ContainerLowest,
                    contentColor = OnSurface,
                    shape = CircleShape
                ) {
                    Icon(
                        painter = painterResource(AppIcons.back),
                        contentDescription = null,
                        tint = OnSurface
                    )
                }
            }
        }

        PortalOverlay(key = "calendar_overlays") {
            DataBackupOverlay(
                isVisible = isShowBackupDialog,
                onDismiss = { isShowBackupDialog = false },
                onExportData = onExportData,
                onImportData = onImportData
            )
        }
    }
}

@Composable
private fun MonthCalendarOverviewPage(
    cardsAndLogs: List<RoutineCardsAndLogs>,
    currentYear: Int,
    currentMonth: Int,
    isLandscape: Boolean,
    textCache: CalendarTextCache,
    unitPolygonPaths: Map<PresetShape, Path>,
    enableSharedTransition: Boolean,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    boundsTransform: BoundsTransform,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val yearMonth = remember(currentYear, currentMonth) {
        YearMonth.of(currentYear, currentMonth)
    }
    val startDate = remember(yearMonth) {
        val firstOfMonth = yearMonth.atDay(1)
        val firstDayOffset = firstOfMonth.dayOfWeek.value % 7
        firstOfMonth.minusDays(firstDayOffset.toLong())
    }

    val slots = remember(cardsAndLogs, startDate, currentYear, currentMonth) {
        val endDate = startDate.plusDays((TOTAL_CALENDAR_SLOTS - 1).toLong())
        val shapeBuckets = Array(TOTAL_CALENDAR_SLOTS) { ArrayList<CalendarDayShape>(4) }

        for (i in cardsAndLogs.indices) {
            val item = cardsAndLogs[i]
            val cardColor = item.card.cardColor.toComposeColor()
            val cardShape = PresetShape.fromName(item.card.cardShape)
            val logs = item.logs
            for (j in logs.indices) {
                val log = logs[j]
                val recordDate = log.recordDate ?: continue
                if (log.isCompleted && !recordDate.isBefore(startDate) && !recordDate.isAfter(endDate)) {
                    val slotIdx = ChronoUnit.DAYS.between(startDate, recordDate).toInt()
                    if (slotIdx in 0 until TOTAL_CALENDAR_SLOTS) {
                        val bucket = shapeBuckets[slotIdx]
                        if (bucket.size < MAX_SHAPES_PER_CELL) {
                            bucket.add(CalendarDayShape(color = cardColor, shape = cardShape))
                        }
                    }
                }
            }
        }

        List(TOTAL_CALENDAR_SLOTS) { slotIdx ->
            val date = startDate.plusDays(slotIdx.toLong())
            CalendarDaySlot(
                date = date,
                dayOfMonth = date.dayOfMonth,
                isCurrentMonth = date.year == currentYear && date.monthValue == currentMonth,
                shapes = shapeBuckets[slotIdx]
            )
        }
    }

    val activeCellBgColor = Container.copy(alpha = 0.65f)
    val dimmedCellBgColor = Container.copy(alpha = 0.28f)

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = ContainerLowest
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Layout(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
                .drawWithCache {
                    val cellGap = 4.dp.toPx()

                    onDrawBehind {
                        if (!isLandscape) {
                            val headerHeight = textCache.maxWeekdayHeightPx + 6.dp.toPx()
                            val colWidth = ((size.width - cellGap * (DAYS_PER_WEEK - 1)) / DAYS_PER_WEEK)
                                .coerceAtLeast(0f)

                            val weekdays = textCache.weekdayLayouts
                            for (col in 0 until minOf(DAYS_PER_WEEK, weekdays.size)) {
                                val layout = weekdays[col]
                                val colLeft = col * (colWidth + cellGap)
                                val textX = colLeft + (colWidth - layout.size.width) / 2f
                                val textY = (headerHeight - layout.size.height) / 2f
                                drawText(
                                    textLayoutResult = layout,
                                    topLeft = Offset(textX, textY)
                                )
                            }
                        } else {
                            val headerWidth = textCache.maxWeekdayWidthPx + 8.dp.toPx()
                            val rowHeight = ((size.height - cellGap * (DAYS_PER_WEEK - 1)) / DAYS_PER_WEEK)
                                .coerceAtLeast(0f)

                            val weekdays = textCache.weekdayLayouts
                            for (row in 0 until minOf(DAYS_PER_WEEK, weekdays.size)) {
                                val layout = weekdays[row]
                                val rowTop = row * (rowHeight + cellGap)
                                val textX = (headerWidth - layout.size.width) / 2f
                                val textY = rowTop + (rowHeight - layout.size.height) / 2f
                                drawText(
                                    textLayoutResult = layout,
                                    topLeft = Offset(textX, textY)
                                )
                            }
                        }
                    }
                },
            content = {
                slots.forEach { slot ->
                    key(slot.date) {
                        CalendarDayCell(
                            slot = slot,
                            isLandscape = isLandscape,
                            textCache = textCache,
                            unitPolygonPaths = unitPolygonPaths,
                            activeCellBgColor = activeCellBgColor,
                            dimmedCellBgColor = dimmedCellBgColor,
                            enableSharedTransition = enableSharedTransition,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            boundsTransform = boundsTransform,
                            onClick = { onDayClick(slot.date) }
                        )
                    }
                }
            }
        ) { measurables, constraints ->
            val cellGap = 4.dp.toPx()
            if (!isLandscape) {
                val headerHeight = textCache.maxWeekdayHeightPx + 6.dp.toPx()
                val headerBottomGap = 4.dp.toPx()
                val colWidth = ((constraints.maxWidth - cellGap * (DAYS_PER_WEEK - 1)) / DAYS_PER_WEEK)
                    .coerceAtLeast(0f)
                val gridTop = headerHeight + headerBottomGap
                val availableGridHeight = (constraints.maxHeight - gridTop).coerceAtLeast(0f)
                val rowHeight = ((availableGridHeight - cellGap * (CALENDAR_WEEKS - 1)) / CALENDAR_WEEKS)
                    .coerceAtLeast(0f)

                val cellW = colWidth.roundToInt().coerceAtLeast(0)
                val cellH = rowHeight.roundToInt().coerceAtLeast(0)
                val cellConstraints = Constraints.fixed(cellW, cellH)
                val placeables = measurables.map { it.measure(cellConstraints) }

                layout(constraints.maxWidth, constraints.maxHeight) {
                    for (slotIdx in placeables.indices) {
                        val row = slotIdx / DAYS_PER_WEEK
                        val col = slotIdx % DAYS_PER_WEEK
                        val cellLeft = (col * (colWidth + cellGap)).roundToInt()
                        val cellTop = (gridTop + row * (rowHeight + cellGap)).roundToInt()
                        placeables[slotIdx].placeRelative(cellLeft, cellTop)
                    }
                }
            } else {
                val headerWidth = textCache.maxWeekdayWidthPx + 8.dp.toPx()
                val headerRightGap = 6.dp.toPx()
                val rowHeight = ((constraints.maxHeight - cellGap * (DAYS_PER_WEEK - 1)) / DAYS_PER_WEEK)
                    .coerceAtLeast(0f)
                val gridLeft = headerWidth + headerRightGap
                val availableGridWidth = (constraints.maxWidth - gridLeft).coerceAtLeast(0f)
                val colWidth = ((availableGridWidth - cellGap * (CALENDAR_WEEKS - 1)) / CALENDAR_WEEKS)
                    .coerceAtLeast(0f)

                val cellW = colWidth.roundToInt().coerceAtLeast(0)
                val cellH = rowHeight.roundToInt().coerceAtLeast(0)
                val cellConstraints = Constraints.fixed(cellW, cellH)
                val placeables = measurables.map { it.measure(cellConstraints) }

                layout(constraints.maxWidth, constraints.maxHeight) {
                    for (slotIdx in placeables.indices) {
                        val weekCol = slotIdx / DAYS_PER_WEEK
                        val weekdayRow = slotIdx % DAYS_PER_WEEK
                        val cellLeft = (gridLeft + weekCol * (colWidth + cellGap)).roundToInt()
                        val cellTop = (weekdayRow * (rowHeight + cellGap)).roundToInt()
                        placeables[slotIdx].placeRelative(cellLeft, cellTop)
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    slot: CalendarDaySlot,
    isLandscape: Boolean,
    textCache: CalendarTextCache,
    unitPolygonPaths: Map<PresetShape, Path>,
    activeCellBgColor: Color,
    dimmedCellBgColor: Color,
    enableSharedTransition: Boolean,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    boundsTransform: BoundsTransform,
    onClick: () -> Unit,
) {
    val cellShape = remember { RoundedCornerShape(8.dp) }
    val sharedModifier = with(sharedTransitionScope) {
        if (enableSharedTransition) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState("calendar_day_${slot.date}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = boundsTransform,
                clipInOverlayDuringTransition = OverlayClip(cellShape)
            )
        } else {
            Modifier
        }
    }

    Spacer(
        modifier = sharedModifier
            .clip(cellShape)
            .clickable(onClick = onClick)
            .drawWithCache {
                val cellCornerRadius = CornerRadius(8.dp.toPx())
                val shapeGap = 2.dp.toPx()
                val transformedPath = Path()
                val scaleMatrix = Matrix()

                onDrawBehind {
                    val colWidth = size.width
                    val rowHeight = size.height
                    if (colWidth <= 0f || rowHeight <= 0f) return@onDrawBehind

                    drawRoundRect(
                        color = if (slot.isCurrentMonth) activeCellBgColor else dimmedCellBgColor,
                        topLeft = Offset.Zero,
                        size = size,
                        cornerRadius = cellCornerRadius
                    )

                    val dayLayouts = if (slot.isCurrentMonth) {
                        textCache.activeDayLayouts
                    } else {
                        textCache.dimmedDayLayouts
                    }
                    val dayLayout = dayLayouts.getOrNull(slot.dayOfMonth - 1)

                    if (!isLandscape) {
                        val cellPadH = 3.dp.toPx()
                        val cellPadTop = 3.dp.toPx()
                        val cellPadBottom = 3.dp.toPx()
                        val dayToShapeGap = 2.dp.toPx()

                        var shapeAreaTop = cellPadTop
                        if (dayLayout != null) {
                            val textX = (colWidth - dayLayout.size.width) / 2f
                            val textY = cellPadTop
                            drawText(
                                textLayoutResult = dayLayout,
                                topLeft = Offset(textX, textY)
                            )
                            shapeAreaTop = textY + dayLayout.size.height + dayToShapeGap
                        }

                        val shapes = slot.shapes
                        val count = shapes.size
                        if (count > 0) {
                            val shapeAreaLeft = cellPadH
                            val shapeAreaWidth = (colWidth - cellPadH * 2f).coerceAtLeast(0f)
                            val shapeAreaHeight = (rowHeight - cellPadBottom - shapeAreaTop)
                                .coerceAtLeast(0f)

                            if (shapeAreaWidth > 0f && shapeAreaHeight > 0f) {
                                val (gridCols, gridRows) = resolvePortraitShapeGrid(count)
                                val slotW = (shapeAreaWidth - shapeGap * (gridCols - 1)) / gridCols
                                val slotH = (shapeAreaHeight - shapeGap * (gridRows - 1)) / gridRows
                                val maxSingle = minOf(shapeAreaWidth, shapeAreaHeight) * 0.78f
                                val shapeSize = minOf(slotW, slotH, maxSingle).coerceAtLeast(0f)

                                if (shapeSize > 0f) {
                                    val actualCols = minOf(count, gridCols)
                                    val actualRows = (count + gridCols - 1) / gridCols
                                    val totalW = actualCols * shapeSize + (actualCols - 1) * shapeGap
                                    val totalH = actualRows * shapeSize + (actualRows - 1) * shapeGap
                                    val startX = shapeAreaLeft + (shapeAreaWidth - totalW) / 2f
                                    val startY = shapeAreaTop + (shapeAreaHeight - totalH) / 2f
                                    val shapeAlpha = if (slot.isCurrentMonth) 1f else 0.45f

                                    for (i in 0 until count) {
                                        val item = shapes[i]
                                        val unitPath = unitPolygonPaths[item.shape] ?: continue
                                        val r = i / gridCols
                                        val c = i % gridCols
                                        val x = startX + c * (shapeSize + shapeGap)
                                        val y = startY + r * (shapeSize + shapeGap)

                                        transformedPath.rewind()
                                        transformedPath.addPath(unitPath)
                                        scaleMatrix.reset()
                                        scaleMatrix.scale(x = shapeSize, y = shapeSize)
                                        transformedPath.transform(scaleMatrix)
                                        val bounds = transformedPath.getBounds()
                                        val offsetCenter = Offset(shapeSize / 2f, shapeSize / 2f) - bounds.center
                                        transformedPath.translate(offsetCenter)

                                        translate(left = x, top = y) {
                                            drawPath(
                                                path = transformedPath,
                                                color = item.color.copy(alpha = shapeAlpha),
                                                style = Fill
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        val cellPadStart = 4.dp.toPx()
                        val cellPadEnd = 4.dp.toPx()
                        val cellPadV = 3.dp.toPx()
                        val dayToShapeGap = 3.dp.toPx()
                        val dayColWidth = textCache.maxDayWidthPx + 2.dp.toPx()

                        if (dayLayout != null) {
                            val textX = cellPadStart + (dayColWidth - dayLayout.size.width) / 2f
                            val textY = (rowHeight - dayLayout.size.height) / 2f
                            drawText(
                                textLayoutResult = dayLayout,
                                topLeft = Offset(textX, textY)
                            )
                        }

                        val shapes = slot.shapes
                        val count = shapes.size
                        if (count > 0) {
                            val shapeAreaLeft = cellPadStart + dayColWidth + dayToShapeGap
                            val shapeAreaTop = cellPadV
                            val shapeAreaWidth = (colWidth - cellPadEnd - shapeAreaLeft)
                                .coerceAtLeast(0f)
                            val shapeAreaHeight = (rowHeight - cellPadV * 2f).coerceAtLeast(0f)

                            if (shapeAreaWidth > 0f && shapeAreaHeight > 0f) {
                                val (gridCols, gridRows) = resolveLandscapeShapeGrid(count)
                                val slotW = (shapeAreaWidth - shapeGap * (gridCols - 1)) / gridCols
                                val slotH = (shapeAreaHeight - shapeGap * (gridRows - 1)) / gridRows
                                val maxSingle = minOf(shapeAreaWidth, shapeAreaHeight) * 0.82f
                                val shapeSize = minOf(slotW, slotH, maxSingle).coerceAtLeast(0f)

                                if (shapeSize > 0f) {
                                    val actualRows = minOf(count, gridRows)
                                    val actualCols = (count + gridRows - 1) / gridRows
                                    val totalW = actualCols * shapeSize + (actualCols - 1) * shapeGap
                                    val totalH = actualRows * shapeSize + (actualRows - 1) * shapeGap
                                    val startX = shapeAreaLeft + (shapeAreaWidth - totalW) / 2f
                                    val startY = shapeAreaTop + (shapeAreaHeight - totalH) / 2f
                                    val shapeAlpha = if (slot.isCurrentMonth) 1f else 0.45f

                                    for (i in 0 until count) {
                                        val item = shapes[i]
                                        val unitPath = unitPolygonPaths[item.shape] ?: continue
                                        val c = i / gridRows
                                        val r = i % gridRows
                                        val x = startX + c * (shapeSize + shapeGap)
                                        val y = startY + r * (shapeSize + shapeGap)

                                        transformedPath.rewind()
                                        transformedPath.addPath(unitPath)
                                        scaleMatrix.reset()
                                        scaleMatrix.scale(x = shapeSize, y = shapeSize)
                                        transformedPath.transform(scaleMatrix)
                                        val bounds = transformedPath.getBounds()
                                        val offsetCenter = Offset(shapeSize / 2f, shapeSize / 2f) - bounds.center
                                        transformedPath.translate(offsetCenter)

                                        translate(left = x, top = y) {
                                            drawPath(
                                                path = transformedPath,
                                                color = item.color.copy(alpha = shapeAlpha),
                                                style = Fill
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CalendarDayDetailPage(
    selectedDate: LocalDate,
    cardsAndLogs: List<RoutineCardsAndLogs>,
    isLandscape: Boolean,
    cardModifier: Modifier = Modifier,
    modifier: Modifier = Modifier,
) {
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val scrollState = rememberScrollState()
    val dayLogItems = remember(cardsAndLogs, selectedDate) {
        buildList {
            for (i in cardsAndLogs.indices) {
                val item = cardsAndLogs[i]
                val logs = item.logs
                for (j in logs.indices) {
                    val log = logs[j]
                    if (log.isCompleted && log.recordDate == selectedDate) {
                        add(CalendarDayLogItem(card = item.card, log = log))
                    }
                }
            }
        }.sortedWith(
            compareBy<CalendarDayLogItem> { it.log.completedAt }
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
                dayLogItems.forEachIndexed { index, item ->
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

                    CalendarDayTimelineRow(
                        index = index,
                        cardId = card.id,
                        recordDate = selectedDate,
                        timeText = timeText,
                        noteText = log.noteText,
                        noteImageBitmap = noteImageBitmap,
                        iconShape = iconShape,
                        cardColor = cardColor,
                        isLandscape = isLandscape,
                        isFirst = isFirst,
                        isLast = isLast
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayTimelineRow(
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
) {
    val density = LocalDensity.current
    val lineColor = cardColor.copy(alpha = 0.6f)
    val hasNoteOrImage = noteText.isNotBlank() || noteImageBitmap != null
    var iconCenterY by remember { mutableFloatStateOf(0f) }
    var remainingWidthPx by remember { mutableIntStateOf(0) }
    val remainingWidthDp = with(density) { remainingWidthPx.toDp() }
    val appearProgress = remember(cardId, recordDate) { Animatable(0f) }

    LaunchedEffect(cardId, recordDate, index) {
        appearProgress.snapTo(0f)
        delay(index * 60L)
        appearProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = appearProgress.value
            }
            .drawBehind {
                val progress = appearProgress.value
                val lineX = 15.dp.toPx() / 2f
                val centerY = if (iconCenterY > 0f) iconCenterY else size.height / 2f
                val strokeWidth = 2.dp.toPx()
                if (!isFirst) {
                    drawLine(
                        color = lineColor,
                        start = Offset(lineX, 0f),
                        end = Offset(lineX, centerY * progress),
                        strokeWidth = strokeWidth
                    )
                }
                if (!isLast) {
                    drawLine(
                        color = lineColor,
                        start = Offset(lineX, centerY),
                        end = Offset(lineX, centerY + (size.height - centerY) * progress),
                        strokeWidth = strokeWidth
                    )
                }
            }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.TopStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Row(
                modifier = Modifier
                    .onGloballyPositioned {
                        iconCenterY = with(density) { 8.dp.toPx() } + it.size.height / 2f
                    }
                    .then(
                        if (noteText.isNotBlank()) Modifier.alignBy(FirstBaseline) else Modifier
                    ),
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
                Spacer(Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .onSizeChanged { remainingWidthPx = it.width }
                        .then(
                            if (noteText.isNotBlank()) Modifier.alignBy(FirstBaseline) else Modifier
                        ),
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

@Composable
private fun ExpandableNoteImage(
    cardId: Long,
    recordDate: LocalDate,
    bitmap: ImageBitmap,
    maxAvailableWidth: Dp,
    isLandscape: Boolean,
) {
    var isExpanded by rememberSaveable(cardId, recordDate.toString()) {
        mutableStateOf(false)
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

/**
 * 竖屏格内最多 3 列 x 5 行，根据当天打卡习惯数量动态计算行列数，使数量较少时形状更大。
 */
private fun resolvePortraitShapeGrid(count: Int): Pair<Int, Int> = when {
    count <= 1 -> 2 to 3
    count == 2 -> 2 to 3
    count <= 4 -> 2 to 3
    count <= 6 -> 2 to 3
    count <= 8 -> 2 to 4
    count <= 9 -> 3 to 3
    count <= 12 -> 3 to 4
    else -> 3 to 5
}

/**
 * 横屏格内最多 5 列 x 3 行（与竖屏 3x5 调换），根据数量动态计算行列数。
 */
private fun resolveLandscapeShapeGrid(count: Int): Pair<Int, Int> = when {
    count <= 1 -> 3 to 2
    count == 2 -> 3 to 2
    count <= 4 -> 3 to 2
    count <= 6 -> 3 to 2
    count <= 8 -> 4 to 2
    count <= 10 -> 5 to 2
    count <= 12 -> 4 to 3
    else -> 5 to 3
}

@Preview
@Composable
private fun Preview() {
    val today = LocalDate.now()
    val sampleCards = listOf(
        RoutineCardsAndLogs(
            card = RoutineCard(id = 1, cardColor = 0xFFE57373, cardShape = PresetShape.HEART.shapeName),
            logs = listOf(
                RoutineDailyLog(cardId = 1, recordDate = today, isCompleted = true),
                RoutineDailyLog(cardId = 1, recordDate = today.minusDays(1), isCompleted = true),
            )
        ),
        RoutineCardsAndLogs(
            card = RoutineCard(id = 2, cardColor = 0xFF64B5F6, cardShape = PresetShape.SUNNY.shapeName),
            logs = listOf(
                RoutineDailyLog(cardId = 2, recordDate = today, isCompleted = true),
            )
        ),
        RoutineCardsAndLogs(
            card = RoutineCard(id = 3, cardColor = 0xFF81C784, cardShape = PresetShape.CLOVER_4_LEAF.shapeName),
            logs = listOf(
                RoutineDailyLog(cardId = 3, recordDate = today, isCompleted = true),
            )
        )
    )
    AppTheme {
        CalendarScreen(
            uiState = CalendarContract.UiState(cardsAndLogs = sampleCards)
        )
    }
}
