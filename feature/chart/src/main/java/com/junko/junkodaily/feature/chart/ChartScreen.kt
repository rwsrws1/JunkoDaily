package com.junko.junkodaily.feature.chart

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonGroupDefaults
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
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.material3.ToggleButtonSize
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.junko.junkodaily.core.common.rememberClickHaptic
import com.junko.junkodaily.core.designsystem.Container
import com.junko.junkodaily.core.designsystem.ContainerLowest
import com.junko.junkodaily.core.designsystem.OnSurface
import com.junko.junkodaily.core.designsystem.components.AppBarTitle
import com.junko.junkodaily.core.designsystem.components.DeleteCardDialog
import com.junko.junkodaily.core.designsystem.components.FloatingActionButtonPrimary
import com.junko.junkodaily.core.designsystem.components.OnboardingBubble
import com.junko.junkodaily.core.designsystem.components.PullCollapsibleHeader
import com.junko.junkodaily.core.designsystem.components.SettingsIconButton
import com.junko.junkodaily.core.designsystem.components.rememberPullCollapsibleHeaderState
import com.junko.junkodaily.core.designsystem.icons.AppIcons
import com.junko.junkodaily.core.designsystem.isPhoneLandscape
import com.junko.junkodaily.core.model.OnboardingStep
import com.junko.junkodaily.core.model.RoutineCard
import com.junko.junkodaily.core.model.RoutineCardsAndLogs
import com.junko.junkodaily.feature.chart.components.DetailedChartCard
import com.junko.junkodaily.feature.chart.components.MonthChartCard
import com.junko.junkodaily.feature.chart.components.rememberMonthCalendarTextCache
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

val RoutineCard.composeColor: Color
    get() = Color(this.cardColor)

private val YEAR_MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM")
private val MONTH_FORMATTER = DateTimeFormatter.ofPattern("MM")
private val YEAR_FORMATTER = DateTimeFormatter.ofPattern("yyyy")

val FloatAnimatableSaver = Saver<Animatable<Float, AnimationVector1D>, Float>(
    save = { it.value }, // 保存时，只提取当前的 Float 值
    restore = { Animatable(it) } // 恢复时，用保存的 Float 值重新创建 Animatable
)

private val MonthGridStatesSaver = listSaver<List<LazyGridState>, Int>(
    save = { states ->
        buildList(states.size * 2) {
            states.forEach { state ->
                add(state.firstVisibleItemIndex)
                add(state.firstVisibleItemScrollOffset)
            }
        }
    },
    restore = { restored ->
        List(restored.size / 2) { index ->
            LazyGridState(
                firstVisibleItemIndex = restored[index * 2],
                firstVisibleItemScrollOffset = restored[index * 2 + 1]
            )
        }
    }
)

@Composable
fun ChartViewModelScreen(
    modifier: Modifier = Modifier,
    viewModel: ChartViewModel,
    naviToSettingScreen: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ChartScreen(
        modifier = modifier,
        uiState = uiState,
        naviToSettingScreen = naviToSettingScreen,
        onDeleteCard = { cardId ->
            viewModel.handleIntent(ChartContract.Intent.DeleteCardById(cardId))
        },
        onDismissYearChartHint = {
            viewModel.handleIntent(ChartContract.Intent.DismissYearChartHint)
        },
        onDismissReturnFromYearChartHint = {
            viewModel.handleIntent(ChartContract.Intent.DismissReturnFromYearChartHint)
        },
        onDismissReturnFromMonthChartHint = {
            viewModel.handleIntent(ChartContract.Intent.DismissReturnFromMonthChartHint)
        },
        onChartSingleColumnChange = { singleColumn ->
            viewModel.handleIntent(ChartContract.Intent.SetChartSingleColumn(singleColumn))
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ChartScreen(
    modifier: Modifier = Modifier,
    uiState: ChartContract.UiState = ChartContract.UiState(),
    naviToSettingScreen: () -> Unit = {},
    onDeleteCard: (Long) -> Unit = {},
    onDismissYearChartHint: () -> Unit = {},
    onDismissReturnFromYearChartHint: () -> Unit = {},
    onDismissReturnFromMonthChartHint: () -> Unit = {},
    onChartSingleColumnChange: (Boolean) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val cardsAndLogs = uiState.cardsAndLogs

    val pageSize = remember { 12 }
    val tabList = remember { List(pageSize) { it } }
    var selectPage by remember { mutableIntStateOf(tabList.lastIndex) }
    val pagerState = rememberPagerState(initialPage = selectPage, pageCount = { pageSize })
    // 月历在 AnimatedContent 里进出组合。滚动状态留在外面，返回才不会回到顶部。
    // 退出时列表还可能被量成 0 高度，位置会被夹到顶，所以点开详情时另外记下，回来再写回。
    val monthGridStates = rememberSaveable(saver = MonthGridStatesSaver) {
        List(pageSize) { LazyGridState() }
    }
    var pendingMonthScrollPage by rememberSaveable { mutableIntStateOf(-1) }
    var pendingMonthScrollIndex by rememberSaveable { mutableIntStateOf(0) }
    var pendingMonthScrollOffset by rememberSaveable { mutableIntStateOf(0) }
    val performClickHaptic = rememberClickHaptic()
    val tabScrollState = rememberScrollState()
    var isShowHeader by rememberSaveable { mutableStateOf(false) }
    // 切换后立刻改本地值，避免等 DataStore 回写。冷启动没有本地值时用已保存的偏好。
    var singleColumnOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val singleColumn = singleColumnOverride ?: uiState.usageData.chartSingleColumn
    var isShowDeleteDialog by rememberSaveable { mutableStateOf(false) }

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

    var isShowWithYear by rememberSaveable { mutableStateOf(false) }
    var clickCardId by rememberSaveable { mutableLongStateOf(0) }
    // 从年视图返回时月历页会重新进入组合。这时跳过渐入，避免和共享元素过渡叠在一起。
    var skipMonthChartAppear by remember { mutableStateOf(false) }
    val isDetailedChartVisible = isShowWithYear && cardsAndLogs.any { it.card.id == clickCardId }
    var containerBounds by remember { mutableStateOf(Rect.Zero) }
    var firstMonthCardBounds by remember { mutableStateOf(Rect.Zero) }
    var returnBtnBounds by remember { mutableStateOf(Rect.Zero) }
    val spatialSpecRect = MaterialTheme.motionScheme.slowSpatialSpec<Rect>()
    val effectSpecFloat = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
    val customBoundsTransform = remember(spatialSpecRect) {
        BoundsTransform { _, _ -> spatialSpecRect }
    }

    val isLandscape = adaptiveInfo.isPhoneLandscape()
    val step = uiState.usageData.onboardingStep
    val showDetailHint = cardsAndLogs.isNotEmpty() &&
        !isShowDeleteDialog &&
        !isShowWithYear &&
        step == OnboardingStep.OpenDetailRecord
    val showReturnHint = step == OnboardingStep.ReturnFromDetail && isDetailedChartVisible
    val dismissReturnHint = {
        if (step == OnboardingStep.ReturnFromDetail) {
            onDismissReturnFromYearChartHint()
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(Container)
            .then(
                if (showDetailHint || showReturnHint) {
                    Modifier.onGloballyPositioned { containerBounds = it.boundsInRoot() }
                } else {
                    Modifier
                }
            )
    ) {
        if (isShowDeleteDialog) {
            DeleteCardDialog(
                onConfirm = {
                    onDeleteCard(clickCardId)
                    isShowDeleteDialog = false
                    isShowWithYear = false
                },
                onDismiss = {
                    isShowDeleteDialog = false
                }
            )
        }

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
                        AnimatedVisibility(
                            visible = !isShowWithYear,
                            enter = fadeIn(animationSpec = effectSpecFloat, 0f),
                            exit = fadeOut(animationSpec = effectSpecFloat, 0f)
                        ) {
                        }
                        Card(
                            modifier = Modifier
                                .padding(start = 10.dp)
                                .size(50.dp)
                                .clickable(
                                    onClick = if (!isShowWithYear) {
                                        {
                                            performClickHaptic()
                                            isShowHeader = !isShowHeader
                                        }
                                    } else {
                                        {
                                            dismissReturnHint()
                                            isShowWithYear = false
                                        }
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
                                    targetState = isShowWithYear || isShowHeader
                                ) { isShow ->
                                    if (isShow) {
                                        Text("$yearStr", style = MaterialTheme.typography.titleMediumEmphasized.copy(color = MaterialTheme.colorScheme.onPrimary))
                                    } else {
                                        Text("$yearStr", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onPrimary))
                                    }
                                }
                            }
                            AnimatedContent(
                                targetState = isShowWithYear || isShowHeader
                            ) { isShow ->
                                if (!isShow) {
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1.5f / 1f)
                                            .background(ContainerLowest),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$monthStr", style = MaterialTheme.typography.titleLarge.copy(color = OnSurface))
                                    }
                                }
                            }
                        }
                    },
                    title = {
                        val habitName = cardsAndLogs
                            .firstOrNull { it.card.id == clickCardId }
                            ?.card
                            ?.cardText
                            .orEmpty()
                        val title = if (isDetailedChartVisible && habitName.isNotBlank()) {
                            habitName
                        } else {
                            stringResource(R.string.chart_screen_title)
                        }
                        AppBarTitle(
                            title = title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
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
                    visible = isDetailedChartVisible,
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
                        modifier = if (showReturnHint) {
                            Modifier.onGloballyPositioned { returnBtnBounds = it.boundsInRoot() }
                        } else {
                            Modifier
                        },
                        onClick = {
                            dismissReturnHint()
                            isShowWithYear = false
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
            val headerCollapsibleState = rememberPullCollapsibleHeaderState(
                expanded = isShowHeader,
                onExpandedChange = { isShowHeader = it },
                enabled = !isShowWithYear
            )

            Column(
                Modifier
                    .fillMaxSize()
                    .background(Container)
                    .padding(paddingValues)
                    .consumeWindowInsets(paddingValues)
                    .nestedScroll(headerCollapsibleState.nestedScrollConnection)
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

                BackHandler(enabled = isDetailedChartVisible) {
                    dismissReturnHint()
                    isShowWithYear = false
                }

                SharedTransitionLayout {
                    AnimatedContent(
                        targetState = isShowWithYear,
                        transitionSpec = {
                            // 默认的尺寸过渡会在切换时把月历量成中间高度，滚动会被夹回顶部。
                            ContentTransform(
                                targetContentEnter = fadeIn(animationSpec = effectSpecFloat, 0f),
                                initialContentExit = fadeOut(animationSpec = effectSpecFloat, 0f),
                                sizeTransform = null
                            )
                        }
                    ) { isShow ->
                        val selectedItem = cardsAndLogs.firstOrNull { it.card.id == clickCardId }
                        if (isShow && selectedItem != null) {
                            YearChartPage(
                                currentYear = currentDay.year,
                                initialMonth = currentDay.monthValue,
                                item = selectedItem,
                                onDeleteClick = {
                                    isShowDeleteDialog = true
                                },
                                cardModifier = Modifier.sharedBounds(
                                    sharedContentState = rememberSharedContentState("card_bounds${clickCardId}"),
                                    animatedVisibilityScope = this@AnimatedContent,
                                    boundsTransform = customBoundsTransform,
//                                    resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Crop),
                                    clipInOverlayDuringTransition = OverlayClip(MaterialTheme.shapes.large)
                                ),
                                chartModifier = Modifier.sharedBounds(
                                    sharedContentState = rememberSharedContentState("chart_bounds${clickCardId}"),
                                    animatedVisibilityScope = this@AnimatedContent,
                                    boundsTransform = customBoundsTransform,
//                                    resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Crop),
                                    clipInOverlayDuringTransition = OverlayClip(MaterialTheme.shapes.large)
                                )
                            )
                        } else {
                            if (isShow) {
                                LaunchedEffect(Unit) {
                                    isShowWithYear = false
                                }
                            }
                            HorizontalPager(
                                state = pagerState,
                                key = { it },
                                pageSize = PageSize.Fill,
                                beyondViewportPageCount = 0,
                                pageSpacing = 10.dp,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Container)
                            ) { page ->
                                    val pageDay = remember(page, today) {
                                        today.minusMonths((tabList.lastIndex - page).toLong())
                                    }

                                    val lazyGridState = monthGridStates[page]
                                    if (!isShowWithYear && page == pendingMonthScrollPage) {
                                        val viewportReady = lazyGridState.layoutInfo.viewportSize.height > 0
                                        val scrollRestored = viewportReady &&
                                            lazyGridState.firstVisibleItemIndex == pendingMonthScrollIndex &&
                                            lazyGridState.firstVisibleItemScrollOffset == pendingMonthScrollOffset
                                        if (!scrollRestored) {
                                            lazyGridState.requestScrollToItem(
                                                pendingMonthScrollIndex,
                                                pendingMonthScrollOffset
                                            )
                                        }
                                        if (viewportReady) {
                                            SideEffect { pendingMonthScrollPage = -1 }
                                        }
                                    }

                                    MonthChartPage(
                                        cardsAndLogs = cardsAndLogs,
                                        currentYear = pageDay.year,
                                        currentMonth = pageDay.monthValue,
                                        adaptiveInfo = adaptiveInfo,
                                        state = lazyGridState,
                                        trackFirstCardBounds = showDetailHint && page == pagerState.currentPage,
                                        onChartClick = { cardId ->
                                            if (step == OnboardingStep.OpenDetailRecord) {
                                                onDismissYearChartHint()
                                            }
                                            pendingMonthScrollPage = page
                                            pendingMonthScrollIndex = lazyGridState.firstVisibleItemIndex
                                            pendingMonthScrollOffset = lazyGridState.firstVisibleItemScrollOffset
                                            clickCardId = cardId
                                            isShowHeader = false
                                            skipMonthChartAppear = true
                                            isShowWithYear = true
                                        },
                                        animateAppearance = !skipMonthChartAppear,
                                        onAppearConsumed = { skipMonthChartAppear = false },
                                        onFirstCardPositioned = { bounds ->
                                            if (page == pagerState.currentPage) {
                                                firstMonthCardBounds = bounds
                                            }
                                        },
                                        sharedTransitionScope = this@SharedTransitionLayout,
                                        animatedVisibilityScope = this@AnimatedContent,
                                        boundsTransform = customBoundsTransform,
                                        singleColumn = singleColumn,
                                        onSingleColumnChange = { value ->
                                            singleColumnOverride = value
                                            onChartSingleColumnChange(value)
                                        },
                                    )
                                }
                        }
                    }
                }

            }

        }

        if (showDetailHint) {
            OnboardingBubble(
                visible = true,
                text = stringResource(R.string.hint_click_month_card_for_year),
                targetBounds = firstMonthCardBounds,
                containerBounds = containerBounds,
                showArrow = true
            )
        }

        if (showReturnHint) {
            OnboardingBubble(
                visible = true,
                text = stringResource(R.string.hint_click_return),
                targetBounds = returnBtnBounds,
                containerBounds = containerBounds,
                showArrow = true,
                preferAbove = true
            )
        }

    }
}

private val MonthChartAppearRise = 80.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MonthChartPage(
    modifier: Modifier = Modifier,
    cardsAndLogs: List<RoutineCardsAndLogs>,
    currentYear: Int,
    currentMonth: Int,
    adaptiveInfo: WindowAdaptiveInfo,
    state: LazyGridState,
    trackFirstCardBounds: Boolean = false,
    onChartClick: (Long) -> Unit = {},
    onFirstCardPositioned: (Rect) -> Unit = {},
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    boundsTransform: BoundsTransform,
    singleColumn: Boolean = true,
    onSingleColumnChange: (Boolean) -> Unit = {},
    animateAppearance: Boolean = true,
    onAppearConsumed: () -> Unit = {},
) {
    val isLandscape = adaptiveInfo.isPhoneLandscape()
    val scaleFactor = if (isLandscape) 1f else 1f

    val currentDensity = LocalDensity.current
    // 创建调整过 density 的 LocalDensity 作用域
    val scaledDensity = remember(currentDensity, scaleFactor) {
        Density(
            density = currentDensity.density * scaleFactor,
            fontScale = currentDensity.fontScale * scaleFactor
        )
    }

    val minSize = if (isLandscape) 140.dp else 150.dp
    val contentHorizontalPadding = 20.dp
    val columnSpacing = 14.dp
    val yearMonth = remember(currentYear, currentMonth) {
        YearMonth.of(currentYear, currentMonth)
    }
    val daysInMonths = yearMonth.lengthOfMonth()
    // 周日对应列索引 0，周一至周六对应列索引 1..6
    val firstDayOffset = yearMonth.atDay(1).dayOfWeek.value % 7
    val appearSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    val animateOnEnter = remember { animateAppearance }
    val appearStartedAt = remember { System.currentTimeMillis() }
    // 进度挂在页面上。LazyVerticalGrid 回收 item 后仍沿用同一 Animatable，滑回来不会重播。
    val appearProgressByCard = remember {
        mutableMapOf<Long, Animatable<Float, AnimationVector1D>>()
    }
    val toggleAppearProgress = remember {
        Animatable(if (animateOnEnter) 0f else 1f)
    }
    LaunchedEffect(Unit) {
        onAppearConsumed()
    }

    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        val textCache = rememberMonthCalendarTextCache()
        val density = LocalDensity.current
        var gridWidthPx by remember { mutableIntStateOf(0) }
        val columnCount = remember(gridWidthPx, singleColumn, density, minSize, columnSpacing, contentHorizontalPadding) {
            if (singleColumn || gridWidthPx <= 0) {
                if (singleColumn) 1 else 0
            } else {
                val available = gridWidthPx - with(density) { (contentHorizontalPadding * 2).roundToPx() }
                val spacingPx = with(density) { columnSpacing.roundToPx() }
                val minCellPx = with(density) { minSize.roundToPx() }
                ((available.coerceAtLeast(0) + spacingPx) / (minCellPx + spacingPx)).coerceAtLeast(1)
            }
        }

        LazyVerticalGrid(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { gridWidthPx = it.width },
            columns = if (singleColumn) GridCells.Fixed(1) else GridCells.Adaptive(minSize),
            state = state,
            contentPadding = PaddingValues(
                start = contentHorizontalPadding,
                end = contentHorizontalPadding,
                top = 4.dp,
                bottom = if (isLandscape) 10.dp else 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(columnSpacing)
        ) {
            item(
                key = "layout_mode_toggle",
                span = { GridItemSpan(maxLineSpan) },
                contentType = "layout_mode_toggle"
            ) {
                val isToggleAtTop = state.firstVisibleItemIndex == 0 &&
                    state.firstVisibleItemScrollOffset == 0
                LaunchedEffect(isToggleAtTop) {
                    if (!animateOnEnter || toggleAppearProgress.value >= 1f) return@LaunchedEffect
                    if (!isToggleAtTop) {
                        toggleAppearProgress.snapTo(1f)
                        return@LaunchedEffect
                    }
                    toggleAppearProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = appearSpec
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            val progress = toggleAppearProgress.value
                            alpha = progress
                            translationY = (1f - progress) * MonthChartAppearRise.toPx()
                        }
                        .layout { measurable, constraints ->
                            val placeable = measurable.measure(constraints)
                            val collapse = 10.dp.roundToPx()
                            layout(placeable.width, (placeable.height - collapse).coerceAtLeast(0)) {
                                placeable.place(0, 0)
                            }
                        },
                    contentAlignment = Alignment.CenterEnd
                ) {
                    ChartLayoutModeToggle(
                        singleColumn = singleColumn,
                        onSingleColumnChange = onSingleColumnChange
                    )
                }
            }
            itemsIndexed(
                items = cardsAndLogs,
                key = { _, item -> item.card.id },
                contentType = { _, _ -> "month_chart_card" }
            ) { index, item ->
                val completedDaysMask = remember(item.logs, currentYear, currentMonth) {
                    var mask = 0
                    val logs = item.logs
                    for (i in logs.indices) {
                        val log = logs[i]
                        val recordDate = log.recordDate
                        if (log.isCompleted &&
                            recordDate != null &&
                            recordDate.year == currentYear &&
                            recordDate.monthValue == currentMonth
                        ) {
                            mask = mask or (1 shl recordDate.dayOfMonth)
                        }
                    }
                    mask
                }
                val isAtTop = state.firstVisibleItemIndex == 0 && state.firstVisibleItemScrollOffset == 0
                val appearProgress = remember(item.card.id) {
                    appearProgressByCard.getOrPut(item.card.id) {
                        Animatable(if (animateOnEnter && isAtTop) 0f else 1f)
                    }
                }
                val rowIndex = if (columnCount > 0) index / columnCount else index
                LaunchedEffect(item.card.id, rowIndex, columnCount, isAtTop) {
                    if (!animateOnEnter || appearProgress.value >= 1f) return@LaunchedEffect
                    if (!isAtTop) {
                        appearProgress.snapTo(1f)
                        return@LaunchedEffect
                    }
                    if (columnCount <= 0) return@LaunchedEffect
                    if (appearProgress.value == 0f) {
                        val remainingDelay = (rowIndex + 1) * 160L - (System.currentTimeMillis() - appearStartedAt)
                        if (remainingDelay > 0L) delay(remainingDelay)
                    }
                    appearProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = appearSpec
                    )
                }
                with(sharedTransitionScope) {
                    MonthChartCard(
                        modifier = modifier
                            .graphicsLayer {
                                val progress = appearProgress.value
                                alpha = progress
                                translationY = (1f - progress) * MonthChartAppearRise.toPx()
                            }
                            .then(
                                if (index == 0 && trackFirstCardBounds) {
                                    Modifier.onGloballyPositioned { onFirstCardPositioned(it.boundsInRoot()) }
                                } else {
                                    Modifier
                                }
                            )
                            .sharedBounds(
                                sharedContentState = rememberSharedContentState("chart_bounds${item.card.id}"),
                                animatedVisibilityScope = animatedVisibilityScope,
                                boundsTransform = boundsTransform,
                                clipInOverlayDuringTransition = OverlayClip(MaterialTheme.shapes.medium)
                            ),
                        cardAndLog = item,
                        daysInMonths = daysInMonths,
                        firstDayOffset = firstDayOffset,
                        completedDaysMask = completedDaysMask,
                        textCache = textCache,
                        onChartClick = { onChartClick(item.card.id) },
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        boundsTransform = boundsTransform,
                        cardId = item.card.id,
                        singleColumn = singleColumn
                    )
                }
            }
        }
    }
}

@Composable
private fun YearChartPage(
    cardModifier: Modifier = Modifier,
    chartModifier: Modifier = Modifier,
//    cardsAndLogs: List<RoutineCardsAndLogs>,
    currentYear: Int,
    initialMonth: Int = LocalDate.now().monthValue,
    item: RoutineCardsAndLogs,
    onDeleteClick: () -> Unit = {},
) {
//    LazyColumn(
//        modifier = modifier.fillMaxSize(),
//        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
//        verticalArrangement = Arrangement.spacedBy(10.dp),
//        state = rememberLazyListState()
//    ) {
//        items(items = cardsAndLogs, key = { it.card.id }) { item ->

    val completedMonthDays = remember(item.logs, currentYear) {
        val counts = IntArray(12)
        val logs = item.logs
        for (i in logs.indices) {
            val log = logs[i]
            val date = log.recordDate
            if (log.isCompleted && date != null && date.year == currentYear) {
                val monthIdx = date.monthValue - 1
                if (monthIdx in 0..11) {
                    counts[monthIdx]++
                }
            }
        }
        List(12) { index -> counts[index].toFloat() }
    }

    DetailedChartCard(
        cardModifier = cardModifier,
        chartModifier = chartModifier,
        cardAndLog = item,
        completedMonthDays = completedMonthDays,
        currentYear = currentYear,
        initialMonth = initialMonth,
        onDeleteClick = onDeleteClick,
    )

//        }
//    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ChartLayoutModeToggle(
    singleColumn: Boolean,
    onSingleColumnChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ChartLayoutToggleButton(
            checked = !singleColumn,
            iconRes = if (singleColumn) R.drawable.grid_on else R.drawable.grid_on_filled,
            contentDescription = stringResource(R.string.chart_layout_double_column),
            shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
            onCheckedChange = { checked ->
                if (checked) {
                    onSingleColumnChange(false)
                }
            }
        )
        ChartLayoutToggleButton(
            checked = singleColumn,
            iconRes = if (singleColumn) R.drawable.table_rows_filled else R.drawable.table_rows,
            contentDescription = stringResource(R.string.chart_layout_single_column),
            shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
            onCheckedChange = { checked ->
                if (checked) {
                    onSingleColumnChange(true)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ChartLayoutToggleButton(
    checked: Boolean,
    iconRes: Int,
    contentDescription: String,
    shapes: ToggleButtonShapes,
    onCheckedChange: (Boolean) -> Unit,
) {
    ToggleButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        shapes = shapes,
        buttonSize = ToggleButtonSize.ExtraSmall
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "xxxx",
                modifier = Modifier.alpha(0f),
            )
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    ChartScreen(uiState = ChartContract.UiState(cardsAndLogs = listOf(RoutineCardsAndLogs())))
}
