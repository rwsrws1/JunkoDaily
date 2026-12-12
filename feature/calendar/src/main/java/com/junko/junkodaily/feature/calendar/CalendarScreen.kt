package com.junko.junkodaily.feature.calendar

import com.junko.junkodaily.core.designsystem.R as R

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.toPath
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.junko.junkodaily.core.common.rememberClickHaptic
import com.junko.junkodaily.core.designsystem.Container
import com.junko.junkodaily.core.designsystem.ContainerLowest
import com.junko.junkodaily.core.designsystem.OnSurface
import com.junko.junkodaily.core.designsystem.components.AppBarTitle
import com.junko.junkodaily.core.designsystem.components.FloatingActionButtonPrimary
import com.junko.junkodaily.core.designsystem.components.PullCollapsibleHeader
import com.junko.junkodaily.core.designsystem.components.SettingsIconButton
import com.junko.junkodaily.core.designsystem.components.rememberPullCollapsibleHeaderState
import com.junko.junkodaily.core.designsystem.icons.AppIcons
import com.junko.junkodaily.core.designsystem.isLandscapeMedium
import com.junko.junkodaily.core.designsystem.property.PresetShape
import com.junko.junkodaily.core.designsystem.theme.AppTheme
import com.junko.junkodaily.core.designsystem.toComposeColor
import com.junko.junkodaily.core.model.RoutineCard
import com.junko.junkodaily.core.model.RoutineCardsAndLogs
import com.junko.junkodaily.core.model.RoutineDailyLog
import com.junko.junkodaily.core.model.isTodo
import com.junko.junkodaily.core.model.isTodoVisibleOn
import com.junko.junkodaily.feature.calendar.components.CalendarDayDetailPage
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

private const val CALENDAR_WEEKS = 6
private const val DAYS_PER_WEEK = 7
private const val TOTAL_CALENDAR_SLOTS = CALENDAR_WEEKS * DAYS_PER_WEEK
private const val MAX_SHAPES_PER_CELL = 15
private val CalendarCellAppearRise = 24.dp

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
    val weekdays = stringArrayResource(R.array.calendar_weekday_headers)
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
    naviToSettingScreen: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CalendarScreen(
        modifier = modifier,
        uiState = uiState,
        naviToSettingScreen = naviToSettingScreen,
        onCheckInTimeChange = { log, hour, minute ->
            viewModel.handleIntent(CalendarContract.Intent.UpdateCheckInTime(log, hour, minute))
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    uiState: CalendarContract.UiState = CalendarContract.UiState(),
    naviToSettingScreen: () -> Unit = {},
    onCheckInTimeChange: (RoutineDailyLog, Int, Int) -> Unit = { _, _, _ -> },
) {
    val scope = rememberCoroutineScope()
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val cardsAndLogs = uiState.cardsAndLogs

    val pageSize = remember { 12 }
    val tabList = remember { List(pageSize) { it } }
    var selectPage by remember { mutableIntStateOf(tabList.lastIndex) }
    val pagerState = rememberPagerState(initialPage = selectPage, pageCount = { pageSize })
    val performClickHaptic = rememberClickHaptic()
    val tabScrollState = rememberScrollState()
    var isShowHeader by rememberSaveable { mutableStateOf(false) }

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
    // 从日详情返回时月历会重新进入组合。这时跳过渐入，避免和共享元素过渡叠在一起。
    var skipCalendarCellAppear by remember { mutableStateOf(false) }
    var selectedDateEpochDay by rememberSaveable { mutableLongStateOf(today.toEpochDay()) }
    // 每次点进详情都换一个会话，避免上一次左右滑过的页被复用到新的一天。
    var detailSession by rememberSaveable { mutableIntStateOf(0) }
    val selectedDate = remember(selectedDateEpochDay) {
        LocalDate.ofEpochDay(selectedDateEpochDay)
    }
    // 离开这个页面时，月历可能被量成 0 高度，横滑页和竖滑偏移都会被夹回初始位置。
    // 高度掉到 0 的那一帧不覆盖已经记下的位置，回到页面并且高度有效后再写回去。
    val contentScrollState = rememberScrollState()
    var savedPagerPage by rememberSaveable { mutableIntStateOf(tabList.lastIndex) }
    var savedContentScroll by rememberSaveable { mutableIntStateOf(0) }
    var pagerRestorePending by remember { mutableStateOf(true) }
    var contentScrollRestorePending by remember { mutableStateOf(savedContentScroll > 0) }

    LaunchedEffect(Unit) {
        var previousPageSize = 0
        snapshotFlow {
            pagerState.currentPage to pagerState.layoutInfo.pageSize
        }.collect { (page, pageSize) ->
            val pageSizeWasPositive = previousPageSize > 0
            previousPageSize = pageSize
            // 高度掉到 0 时当前页会被改成 0。那一帧不能覆盖已经记下的月份。
            if (!pagerRestorePending && pageSize > 0 && pageSizeWasPositive) {
                savedPagerPage = page
            }
        }
    }
    LaunchedEffect(Unit) {
        var previousMax = 0
        snapshotFlow {
            contentScrollState.value to contentScrollState.maxValue
        }.collect { (value, max) ->
            val validMax = max > 0 && max != Int.MAX_VALUE
            val rangeWasValid = previousMax > 0
            previousMax = if (validMax) max else 0
            if (!contentScrollRestorePending && validMax && rangeWasValid) {
                savedContentScroll = value
            }
        }
    }
    if (pagerRestorePending && pagerState.layoutInfo.pageSize > 0) {
        if (pagerState.currentPage != savedPagerPage) {
            pagerState.requestScrollToPage(savedPagerPage)
        }
        pagerRestorePending = false
    }

    val spatialSpecRect = MaterialTheme.motionScheme.slowSpatialSpec<Rect>()
    val effectSpecFloat = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
    val customBoundsTransform = remember(spatialSpecRect) {
        BoundsTransform { _, _ -> spatialSpecRect }
    }

    val isLandscape = adaptiveInfo.isLandscapeMedium()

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
                        Modifier.windowInsetsPadding(
                            WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
                        )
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
                                        {
                                            performClickHaptic()
                                            isShowHeader = !isShowHeader
                                        }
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
                                    .background(MaterialTheme.colorScheme.primary),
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
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                maxLines = 1
                                            )
                                        }

                                        showHeader -> {
                                            Text(
                                                "$yearStr",
                                                style = MaterialTheme.typography.titleMediumEmphasized.copy(color = MaterialTheme.colorScheme.onPrimary)
                                            )
                                        }

                                        else -> {
                                            Text(
                                                "$yearStr",
                                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onPrimary)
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
                        val screenTitle = stringResource(R.string.calendar_screen_title)
                        val weekdays = stringArrayResource(R.array.calendar_weekday_headers)
                        val title = if (isShowDayDetail) {
                            // 周日在 DayOfWeek 里是 7，取余后和「周日」开头的表头对齐。
                            weekdays.getOrElse(selectedDate.dayOfWeek.value % 7) { screenTitle }
                        } else {
                            screenTitle
                        }
                        AppBarTitle(title = title)
                    },
                    actions = {
                        SettingsIconButton(onClick = naviToSettingScreen)
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Container
                    )
                )
            },
            floatingActionButton = {
                AnimatedVisibility(
                    visible = isShowDayDetail,
                    enter = scaleIn(
                        initialScale = 0f,
                        animationSpec = MaterialTheme.motionScheme.slowSpatialSpec()
                    ) + fadeIn(animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(), 0.5f),
                    exit = scaleOut(
                        targetScale = 0f,
                        animationSpec = MaterialTheme.motionScheme.slowSpatialSpec()
                    ) + fadeOut(animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(), 0f)
                ) {
                    FloatingActionButtonPrimary(
                        onClick = {
                            isShowDayDetail = false
                        },
                        shape = CircleShape
                    ) {
                        Icon(
                            painter = painterResource(AppIcons.back),
                            contentDescription = null,
                        )
                    }
                }
            }
        ) { paddingValues ->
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
                            val monthLabel = stringResource(R.string.month_tab_label, tabDate.monthValue)

                            Tab(
                                selected = isSelected,
                                onClick = {
                                    selectPage = index
                                    savedPagerPage = index
                                    scope.launch {
                                        pagerState.animateScrollToPage(selectPage)
                                    }
                                },
                                modifier = Modifier
                                    .height(60.dp)
                                    .padding(horizontal = 4.dp, vertical = 5.dp)
                                    .aspectRatio(1f / 1f)
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else ContainerLowest),
                                selectedContentColor = ContainerLowest,
                                unselectedContentColor = Container
                            ) {
                                Box(
                                    Modifier.fillMaxHeight(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = monthLabel,
                                        maxLines = 1,
                                        softWrap = false,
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
                val isPreview = LocalInspectionMode.current
                val monthPageModifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(
                        start = if (isLandscape) 12.dp else 16.dp,
                        end = 16.dp,
                        top = if (isLandscape) 4.dp else 8.dp,
                        bottom = 12.dp
                    )

                if (isPreview) {
                    CalendarMonthPager(
                        pagerState = pagerState,
                        pagerHeightPx = pagerHeightPx,
                        contentScrollState = contentScrollState,
                        today = today,
                        tabCount = tabList.size,
                        cardsAndLogs = cardsAndLogs,
                        isLandscape = isLandscape,
                        textCache = textCache,
                        unitPolygonPaths = unitPolygonPaths,
                        boundsTransform = customBoundsTransform,
                        onDayClick = {},
                        animateAppearance = !skipCalendarCellAppear,
                        onAppearConsumed = { skipCalendarCellAppear = false },
                    )
                } else {
                    SharedTransitionLayout {
                        AnimatedContent(
                            targetState = isShowDayDetail,
                            transitionSpec = {
                                fadeIn(animationSpec = effectSpecFloat, 0f) togetherWith
                                    fadeOut(animationSpec = effectSpecFloat, 0f)
                            }
                        ) { isShow ->
                            if (isShow) {
                                key(detailSession) {
                                    CalendarDayDetailPage(
                                        selectedDate = selectedDate,
                                        today = today,
                                        cardsAndLogs = cardsAndLogs,
                                        isLandscape = isLandscape,
                                        onVisibleDateChange = { visibleDate ->
                                            selectedDateEpochDay = visibleDate.toEpochDay()
                                        },
                                        onCheckInTimeChange = onCheckInTimeChange,
                                        cardModifier = Modifier.sharedBounds(
                                            sharedContentState = rememberSharedContentState("calendar_day_${selectedDate}"),
                                            animatedVisibilityScope = this@AnimatedContent,
                                            boundsTransform = customBoundsTransform,
                                            clipInOverlayDuringTransition = OverlayClip(MaterialTheme.shapes.large)
                                        ),
                                        modifier = monthPageModifier
                                    )
                                }
                            } else {
                                CalendarMonthPager(
                                    pagerState = pagerState,
                                    pagerHeightPx = pagerHeightPx,
                                    contentScrollState = contentScrollState,
                                    today = today,
                                    tabCount = tabList.size,
                                    cardsAndLogs = cardsAndLogs,
                                    isLandscape = isLandscape,
                                    textCache = textCache,
                                    unitPolygonPaths = unitPolygonPaths,
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    animatedVisibilityScope = this@AnimatedContent,
                                    boundsTransform = customBoundsTransform,
                                    onDayClick = onDayClick@{ clickedDate ->
                                        if (clickedDate.isAfter(today)) return@onDayClick
                                        savedContentScroll = contentScrollState.value
                                        contentScrollRestorePending = true
                                        detailSession++
                                        selectedDateEpochDay = clickedDate.toEpochDay()
                                        isShowHeader = false
                                        skipCalendarCellAppear = true
                                        isShowDayDetail = true
                                    },
                                    preservedScrollOffset = if (contentScrollRestorePending) {
                                        savedContentScroll
                                    } else {
                                        0
                                    },
                                    scrollRestoreEnabled = contentScrollRestorePending && !isShowDayDetail,
                                    onScrollRestored = { restored ->
                                        savedContentScroll = restored
                                        contentScrollRestorePending = false
                                    },
                                    animateAppearance = !skipCalendarCellAppear,
                                    onAppearConsumed = { skipCalendarCellAppear = false },
                                )
                            }
                        }
                    }
                }
            }
        }

    }
}

private fun Modifier.restoreContentScroll(
    enabled: Boolean,
    state: ScrollState,
    savedValue: Int,
    pagerHeightPx: Int,
    onRestored: (Int) -> Unit,
): Modifier {
    if (!enabled) return this
    return layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val viewport = Snapshot.withoutReadObservation { state.viewportSize }
        val max = Snapshot.withoutReadObservation { state.maxValue }
        if (pagerHeightPx > 0 && viewport > 0 && max > 0 && max != Int.MAX_VALUE) {
            val current = Snapshot.withoutReadObservation { state.value }
            val target = savedValue.coerceIn(0, max)
            val delta = target - current
            if (delta != 0) {
                state.dispatchRawDelta(delta.toFloat())
            }
            onRestored(Snapshot.withoutReadObservation { state.value })
        }
        layout(placeable.width, placeable.height) {
            placeable.placeRelative(0, 0)
        }
    }
}

@Composable
private fun CalendarMonthPager(
    pagerState: PagerState,
    pagerHeightPx: Int,
    contentScrollState: ScrollState,
    today: LocalDate,
    tabCount: Int,
    cardsAndLogs: List<RoutineCardsAndLogs>,
    isLandscape: Boolean,
    textCache: CalendarTextCache,
    unitPolygonPaths: Map<PresetShape, Path>,
    boundsTransform: BoundsTransform,
    onDayClick: (LocalDate) -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    animateAppearance: Boolean = true,
    onAppearConsumed: () -> Unit = {},
    preservedScrollOffset: Int = 0,
    scrollRestoreEnabled: Boolean = false,
    onScrollRestored: (Int) -> Unit = {},
) {
    val legendItems = remember(cardsAndLogs, pagerState.currentPage, today, tabCount) {
        val pageDay = today.minusMonths((tabCount - 1 - pagerState.currentPage).toLong())
        appearedShapeLegends(cardsAndLogs, pageDay.year, pageDay.monthValue, today)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .restoreContentScroll(
                enabled = scrollRestoreEnabled,
                state = contentScrollState,
                savedValue = preservedScrollOffset,
                pagerHeightPx = pagerHeightPx,
                onRestored = onScrollRestored,
            )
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
                    val targetHeight = when {
                        pagerHeightPx > 0 -> pagerHeightPx
                        constraints.hasBoundedHeight -> constraints.maxHeight
                        else -> 0
                    }
                    val placeable = measurable.measure(
                        if (targetHeight > 0) {
                            constraints.copy(
                                minHeight = targetHeight,
                                maxHeight = targetHeight
                            )
                        } else {
                            constraints
                        }
                    )
                    layout(placeable.width, placeable.height) {
                        placeable.placeRelative(0, 0)
                    }
                }
                .background(Container)
        ) { page ->
            val pageDay = remember(page, today, tabCount) {
                today.minusMonths((tabCount - 1 - page).toLong())
            }
            val transitionScope = sharedTransitionScope
            val visibilityScope = animatedVisibilityScope

            MonthCalendarOverviewPage(
                cardsAndLogs = cardsAndLogs,
                today = today,
                currentYear = pageDay.year,
                currentMonth = pageDay.monthValue,
                isLandscape = isLandscape,
                textCache = textCache,
                unitPolygonPaths = unitPolygonPaths,
                enableSharedTransition = transitionScope != null &&
                    visibilityScope != null &&
                    page == pagerState.currentPage,
                sharedTransitionScope = transitionScope,
                animatedVisibilityScope = visibilityScope,
                boundsTransform = boundsTransform,
                onDayClick = onDayClick,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = if (isLandscape) 12.dp else 16.dp,
                        end = 16.dp,
                        top = if (isLandscape) 4.dp else 8.dp,
                    ),
                contentScrollState = contentScrollState,
                preservedScrollOffset = preservedScrollOffset,
                animateAppearance = animateAppearance,
                onAppearConsumed = onAppearConsumed,
            )
        }
        CalendarShapeLegend(
            items = legendItems,
            modifier = Modifier.padding(
                start = if (isLandscape) 12.dp else 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 8.dp,
            ),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MonthCalendarOverviewPage(
    cardsAndLogs: List<RoutineCardsAndLogs>,
    today: LocalDate,
    currentYear: Int,
    currentMonth: Int,
    isLandscape: Boolean,
    textCache: CalendarTextCache,
    unitPolygonPaths: Map<PresetShape, Path>,
    enableSharedTransition: Boolean,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    boundsTransform: BoundsTransform,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    contentScrollState: ScrollState,
    preservedScrollOffset: Int = 0,
    animateAppearance: Boolean = true,
    onAppearConsumed: () -> Unit = {},
) {
    val yearMonth = remember(currentYear, currentMonth) {
        YearMonth.of(currentYear, currentMonth)
    }
    val startDate = remember(yearMonth) {
        val firstOfMonth = yearMonth.atDay(1)
        val firstDayOffset = firstOfMonth.dayOfWeek.value % 7
        firstOfMonth.minusDays(firstDayOffset.toLong())
    }

    val slots = remember(cardsAndLogs, startDate, currentYear, currentMonth, today) {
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
                if (item.card.isTodo() && !item.card.isTodoVisibleOn(recordDate, today)) continue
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
    val appearSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    val playEntrance = remember {
        animateAppearance && preservedScrollOffset == 0 && contentScrollState.value == 0
    }
    val appearProgress = remember {
        List(TOTAL_CALENDAR_SLOTS) { Animatable(if (playEntrance) 0f else 1f) }
    }
    val weekdayHeaderProgress = remember {
        Animatable(if (playEntrance) 0f else 1f)
    }
    LaunchedEffect(playEntrance) {
        onAppearConsumed()
        if (!playEntrance) return@LaunchedEffect
        coroutineScope {
            val animateJob = launch {
                if (!isLandscape) {
                    launch {
                        weekdayHeaderProgress.animateTo(1f, appearSpec)
                    }
                }
                val rowCount = if (isLandscape) DAYS_PER_WEEK else CALENDAR_WEEKS
                for (row in 0 until rowCount) {
                    launch {
                        // 竖屏周几单独占第一行，日期行从下一行开始。横屏周几和同一日期行一起出现。
                        delay(if (isLandscape) row * 80L else (row + 1) * 80L)
                        for (slotIdx in 0 until TOTAL_CALENDAR_SLOTS) {
                            val cellRow = if (isLandscape) {
                                slotIdx % DAYS_PER_WEEK
                            } else {
                                slotIdx / DAYS_PER_WEEK
                            }
                            if (cellRow != row) continue
                            launch {
                                appearProgress[slotIdx].animateTo(1f, appearSpec)
                            }
                        }
                    }
                }
            }
            snapshotFlow { contentScrollState.value }.collect { offset ->
                if (offset != 0) {
                    animateJob.cancel()
                    if (weekdayHeaderProgress.value < 1f) weekdayHeaderProgress.snapTo(1f)
                    for (anim in appearProgress) {
                        if (anim.value < 1f) anim.snapTo(1f)
                    }
                    return@collect
                }
            }
        }
    }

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
                            val headerProgress = weekdayHeaderProgress.value
                            val headerRise = (1f - headerProgress) * CalendarCellAppearRise.toPx()
                            translate(top = headerRise) {
                                for (col in 0 until minOf(DAYS_PER_WEEK, weekdays.size)) {
                                    val layout = weekdays[col]
                                    val colLeft = col * (colWidth + cellGap)
                                    val textX = colLeft + (colWidth - layout.size.width) / 2f
                                    val textY = (headerHeight - layout.size.height) / 2f
                                    drawText(
                                        textLayoutResult = layout,
                                        topLeft = Offset(textX, textY),
                                        alpha = headerProgress
                                    )
                                }
                            }
                        } else {
                            val headerWidth = textCache.maxWeekdayWidthPx + 8.dp.toPx()
                            val rowHeight = ((size.height - cellGap * (DAYS_PER_WEEK - 1)) / DAYS_PER_WEEK)
                                .coerceAtLeast(0f)

                            val weekdays = textCache.weekdayLayouts
                            for (row in 0 until minOf(DAYS_PER_WEEK, weekdays.size)) {
                                val layout = weekdays[row]
                                val rowProgress = appearProgress[row].value
                                val rowRise = (1f - rowProgress) * CalendarCellAppearRise.toPx()
                                val rowTop = row * (rowHeight + cellGap)
                                val textX = (headerWidth - layout.size.width) / 2f
                                val textY = rowTop + (rowHeight - layout.size.height) / 2f
                                translate(top = rowRise) {
                                    drawText(
                                        textLayoutResult = layout,
                                        topLeft = Offset(textX, textY),
                                        alpha = rowProgress
                                    )
                                }
                            }
                        }
                    }
                },
            content = {
                slots.forEachIndexed { slotIdx, slot ->
                    key(slot.date) {
                        CalendarDayCell(
                            slot = slot,
                            today = today,
                            isLandscape = isLandscape,
                            textCache = textCache,
                            unitPolygonPaths = unitPolygonPaths,
                            activeCellBgColor = activeCellBgColor,
                            dimmedCellBgColor = dimmedCellBgColor,
                            appearProgress = appearProgress[slotIdx],
                            enableSharedTransition = enableSharedTransition,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            boundsTransform = boundsTransform,
                            onClick = {
                                if (!slot.date.isAfter(today)) onDayClick(slot.date)
                            }
                        )
                    }
                }
            }
        ) { measurables, constraints ->
            val cellGap = 4.dp.toPx()
            // Fix: Check whether constraints are bounded to prevent Constraints.Infinity (Int.MAX_VALUE) from resulting in invalid cell dimensions and layout crash.
            val safeMaxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else 0
            val safeMaxHeight = if (constraints.hasBoundedHeight) constraints.maxHeight else 0
            if (!isLandscape) {
                val headerHeight = textCache.maxWeekdayHeightPx + 6.dp.toPx()
                val headerBottomGap = 4.dp.toPx()
                val colWidth = ((safeMaxWidth - cellGap * (DAYS_PER_WEEK - 1)) / DAYS_PER_WEEK)
                    .coerceAtLeast(0f)
                val gridTop = headerHeight + headerBottomGap
                val availableGridHeight = (safeMaxHeight - gridTop).coerceAtLeast(0f)
                val rowHeight = ((availableGridHeight - cellGap * (CALENDAR_WEEKS - 1)) / CALENDAR_WEEKS)
                    .coerceAtLeast(0f)

                val cellW = colWidth.roundToInt().coerceAtLeast(0)
                val cellH = rowHeight.roundToInt().coerceAtLeast(0)
                val cellConstraints = Constraints.fixed(cellW, cellH)
                val placeables = measurables.map { it.measure(cellConstraints) }

                layout(safeMaxWidth, safeMaxHeight) {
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
                val rowHeight = ((safeMaxHeight - cellGap * (DAYS_PER_WEEK - 1)) / DAYS_PER_WEEK)
                    .coerceAtLeast(0f)
                val gridLeft = headerWidth + headerRightGap
                val availableGridWidth = (safeMaxWidth - gridLeft).coerceAtLeast(0f)
                val colWidth = ((availableGridWidth - cellGap * (CALENDAR_WEEKS - 1)) / CALENDAR_WEEKS)
                    .coerceAtLeast(0f)

                val cellW = colWidth.roundToInt().coerceAtLeast(0)
                val cellH = rowHeight.roundToInt().coerceAtLeast(0)
                val cellConstraints = Constraints.fixed(cellW, cellH)
                val placeables = measurables.map { it.measure(cellConstraints) }

                layout(safeMaxWidth, safeMaxHeight) {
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
    today: LocalDate,
    isLandscape: Boolean,
    textCache: CalendarTextCache,
    unitPolygonPaths: Map<PresetShape, Path>,
    activeCellBgColor: Color,
    dimmedCellBgColor: Color,
    appearProgress: Animatable<Float, AnimationVector1D>,
    enableSharedTransition: Boolean,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    boundsTransform: BoundsTransform,
    onClick: () -> Unit,
) {
    val cellShape = remember { RoundedCornerShape(8.dp) }
    val todayBorderColor = OnSurface
    val isToday = slot.date == today
    val isFuture = slot.date.isAfter(today)
    val sharedModifier = if (
        enableSharedTransition &&
        sharedTransitionScope != null &&
        animatedVisibilityScope != null
    ) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState("calendar_day_${slot.date}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = boundsTransform,
                clipInOverlayDuringTransition = OverlayClip(cellShape)
            )
        }
    } else {
        Modifier
    }

    Spacer(
        modifier = Modifier
            .graphicsLayer {
                val progress = appearProgress.value
                alpha = progress
                translationY = (1f - progress) * CalendarCellAppearRise.toPx()
            }
            .then(sharedModifier)
            .clip(cellShape)
            .then(
                if (isFuture) {
                    Modifier
                } else {
                    Modifier.clickable(onClick = onClick)
                }
            )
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

                    val dayLayouts = if (slot.isCurrentMonth && !isFuture) {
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
                                    val shapeAlpha = if (slot.isCurrentMonth && !isFuture) 1f else 0.45f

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
                                    val shapeAlpha = if (slot.isCurrentMonth && !isFuture) 1f else 0.45f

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

                    if (isToday) {
                        val strokeWidth = 1.dp.toPx()
                        val inset = strokeWidth / 2f
                        val borderWidth = (size.width - strokeWidth).coerceAtLeast(0f)
                        val borderHeight = (size.height - strokeWidth).coerceAtLeast(0f)
                        if (borderWidth > 0f && borderHeight > 0f) {
                            drawRoundRect(
                                color = todayBorderColor,
                                topLeft = Offset(inset, inset),
                                size = Size(borderWidth, borderHeight),
                                cornerRadius = CornerRadius(
                                    (cellCornerRadius.x - inset).coerceAtLeast(0f),
                                    (cellCornerRadius.y - inset).coerceAtLeast(0f),
                                ),
                                style = Stroke(width = strokeWidth),
                            )
                        }
                    }
                }
            }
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

@Immutable
private data class CalendarShapeLegend(
    val cardId: Long,
    val name: String,
    val color: Color,
    val shape: PresetShape,
)

/** 当前月历页格子里实际画出来的打卡，按卡片顺序各出现一次。 */
private fun appearedShapeLegends(
    cardsAndLogs: List<RoutineCardsAndLogs>,
    year: Int,
    month: Int,
    today: LocalDate,
): List<CalendarShapeLegend> {
    val firstOfMonth = YearMonth.of(year, month).atDay(1)
    val startDate = firstOfMonth.minusDays((firstOfMonth.dayOfWeek.value % 7).toLong())
    val endDate = startDate.plusDays((TOTAL_CALENDAR_SLOTS - 1).toLong())
    return cardsAndLogs.mapNotNull { item ->
        val appears = item.logs.any { log ->
            val recordDate = log.recordDate ?: return@any false
            if (item.card.isTodo() && !item.card.isTodoVisibleOn(recordDate, today)) {
                return@any false
            }
            log.isCompleted &&
                !recordDate.isBefore(startDate) && !recordDate.isAfter(endDate)
        }
        if (!appears) return@mapNotNull null
        CalendarShapeLegend(
            cardId = item.card.id,
            name = item.card.cardText,
            color = item.card.cardColor.toComposeColor(),
            shape = PresetShape.fromName(item.card.cardShape),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CalendarShapeLegend(
    items: List<CalendarShapeLegend>,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            key(item.cardId) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(18.dp)
                            .clip(item.shape.polygon.toShape())
                            .background(item.color)
                    )
                    if (item.name.isNotEmpty()) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = item.name,
                            modifier = Modifier.weight(1f, fill = false),
                            style = MaterialTheme.typography.bodyMedium.copy(color = OnSurface),
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    val today = LocalDate.now()
    val sampleCards = listOf(
        RoutineCardsAndLogs(
            card = RoutineCard(
                id = 1,
                cardText = "跑步",
                cardColor = 0xFFE57373,
                cardShape = PresetShape.HEART.shapeName,
            ),
            logs = listOf(
                RoutineDailyLog(cardId = 1, recordDate = today, isCompleted = true),
                RoutineDailyLog(cardId = 1, recordDate = today.minusDays(1), isCompleted = true),
            )
        ),
        RoutineCardsAndLogs(
            card = RoutineCard(
                id = 2,
                cardText = "喝水",
                cardColor = 0xFF64B5F6,
                cardShape = PresetShape.SUNNY.shapeName,
            ),
            logs = listOf(
                RoutineDailyLog(cardId = 2, recordDate = today, isCompleted = true),
            )
        ),
        RoutineCardsAndLogs(
            card = RoutineCard(
                id = 3,
                cardText = "早起",
                cardColor = 0xFF81C784,
                cardShape = PresetShape.CLOVER_4_LEAF.shapeName,
            ),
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
