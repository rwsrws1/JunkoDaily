package com.junko.junkodaily.feature.routine

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.util.packInts
import androidx.compose.ui.util.unpackInt1
import androidx.compose.ui.util.unpackInt2
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.junko.junkodaily.core.common.rememberClickHaptic
import com.junko.junkodaily.core.common.rememberSoundManager
import com.junko.junkodaily.core.designsystem.Container
import com.junko.junkodaily.core.designsystem.ContainerLowest
import com.junko.junkodaily.core.designsystem.OnSurface
import com.junko.junkodaily.core.designsystem.components.AppBarTitle
import com.junko.junkodaily.core.designsystem.components.ButtonPrimary
import com.junko.junkodaily.core.designsystem.components.DeleteCardDialog
import com.junko.junkodaily.core.designsystem.components.FloatingActionButtonPrimary
import com.junko.junkodaily.core.designsystem.components.ImageAreaCard
import com.junko.junkodaily.core.designsystem.components.MenuSelectionMark
import com.junko.junkodaily.core.designsystem.components.OnboardingBubble
import com.junko.junkodaily.core.designsystem.components.PortalOverlay
import com.junko.junkodaily.core.designsystem.components.awaitMenuSelectionMark
import com.junko.junkodaily.core.designsystem.components.PullCollapsibleHeader
import com.junko.junkodaily.core.designsystem.components.SettingsIconButton
import com.junko.junkodaily.core.designsystem.components.rememberPullCollapsibleHeaderState
import com.junko.junkodaily.core.designsystem.icons.AppIcons
import com.junko.junkodaily.core.designsystem.isPhoneLandscape
import com.junko.junkodaily.core.designsystem.property.PresetImage
import com.junko.junkodaily.core.designsystem.property.PresetShape
import com.junko.junkodaily.core.designsystem.theme.AppTheme
import com.junko.junkodaily.core.designsystem.fadedOneLevel
import com.junko.junkodaily.core.model.CardVisibilityFilter
import com.junko.junkodaily.core.model.OnboardingStep
import com.junko.junkodaily.core.model.RoutineCardWithLog
import com.junko.junkodaily.core.model.isTodo
import com.junko.junkodaily.core.model.recordAnchor
import com.junko.junkodaily.feature.routine.components.BirthdayBanner
import com.junko.junkodaily.feature.routine.components.CardBackNoteOverlay
import com.junko.junkodaily.feature.routine.components.ExplosionConfetti
import com.junko.junkodaily.feature.routine.components.FullscreenCustomOverlay
import com.junko.junkodaily.feature.routine.components.RoutineCardActionMenu
import com.junko.junkodaily.feature.routine.components.ScratchMaskCard
import com.junko.junkodaily.feature.routine.components.SingleEventTimeline
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

val RoutineCardWithLog.composeColor: Color
    get() = Color(this.cardColor)

val LocalHandler = compositionLocalOf<(RoutineContract.Intent) -> Unit> {
    {}
}

private val MONTH_DAY_FORMATTER = DateTimeFormatter.ofPattern("MM-dd")

private fun Rect.centerAnchor(yOffsetPx: Float = 0f): Rect {
    if (this == Rect.Zero) return Rect.Zero
    val point = center
    val y = point.y + yOffsetPx
    return Rect(point.x, y, point.x, y)
}

private class CoordinatesHolder(var coordinates: LayoutCoordinates? = null) {
    fun currentBoundsInRoot(): Rect {
        val coords = coordinates
        return if (coords != null && coords.isAttached) coords.boundsInRoot() else Rect.Zero
    }

    fun localToRoot(local: Offset): Offset? {
        val coords = coordinates
        if (coords == null || !coords.isAttached) return null
        return coords.localToRoot(local)
    }
}

@Composable
fun RoutineViewModelScreen(
    modifier: Modifier = Modifier,
    viewModel: RoutineViewModel,
    naviToSettingScreen: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CompositionLocalProvider(
        LocalHandler provides viewModel::handleIntent
    ) {
        RoutineScreen(
            modifier = modifier,
            uiState = uiState,
            naviToSettingScreen = naviToSettingScreen
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RoutineScreen(
    modifier: Modifier = Modifier,
    uiState: RoutineContract.UiState = RoutineContract.UiState(),
    naviToSettingScreen: () -> Unit = {}
) {
    val handler = LocalHandler.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val adaptiveInfo = currentWindowAdaptiveInfo()
    var isShowCardPicker by rememberSaveable { mutableStateOf(false) }
    var lastSelectedImage by rememberSaveable {
        mutableStateOf(PresetImage.defaultImage.resName)
    }
    var hasPickedImage by rememberSaveable { mutableStateOf(false) }
    var lastSelectedName by rememberSaveable { mutableStateOf("") }
    var hasPickedName by rememberSaveable { mutableStateOf(false) }
    val newestCard = remember(uiState.cardWithLogsMap) {
        uiState.cardWithLogsMap.values
            .asSequence()
            .flatten()
            .maxByOrNull { it.cardId }
    }
    LaunchedEffect(uiState.usageData.lastSelectedCardImage, newestCard?.cardImage) {
        if (hasPickedImage) return@LaunchedEffect
        val stored = uiState.usageData.lastSelectedCardImage.ifBlank { newestCard?.cardImage.orEmpty() }
        if (stored.isNotBlank()) {
            lastSelectedImage = stored
        }
    }
    LaunchedEffect(uiState.usageData.lastSelectedCardName, newestCard?.cardText) {
        if (hasPickedName) return@LaunchedEffect
        val stored = uiState.usageData.lastSelectedCardName.ifBlank { newestCard?.cardText.orEmpty() }
        if (stored.isNotBlank()) {
            lastSelectedName = stored
        }
    }
    var editingCard by remember { mutableStateOf<RoutineCardWithLog?>(null) }
    var isShowDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var deleteCardId by rememberSaveable { mutableLongStateOf(0) }
    var deleteSingleEventLabel by rememberSaveable { mutableStateOf("") }
    val eventKindLabel = stringResource(R.string.single_event_kind_event)
    val todoKindLabel = stringResource(R.string.single_event_kind_todo)
    var isAnyCardMenuOpen by remember { mutableStateOf(false) }
    var activeBackCard by remember { mutableStateOf<RoutineCardWithLog?>(null) }
    var activeBackCardDate by remember { mutableStateOf(LocalDate.now()) }
    var activeBackCardOriginBounds by remember { mutableStateOf(Rect.Zero) }

    val containerCoordinatesHolder = remember { CoordinatesHolder() }
    var containerBounds by remember { mutableStateOf(Rect.Zero) }
    var firstCardBounds by remember { mutableStateOf(Rect.Zero) }
    var isCheckInAnimating by remember { mutableStateOf(false) }
    var guideMenuOpen by remember { mutableStateOf(false) }

    val pageSize = remember { 32 }
    val tabList = remember { List(pageSize) { it } }
    var selectPage by rememberSaveable { mutableIntStateOf(tabList.lastIndex) }
    val pagerState = rememberPagerState(initialPage = selectPage, pageCount = { pageSize })
    val performClickHaptic = rememberClickHaptic()
    val tabScrollState = rememberScrollState()
    var isShowHeader by rememberSaveable { mutableStateOf(false) }
    var isReordering by remember { mutableStateOf(false) }
    var reorderIds by remember { mutableStateOf<List<Long>>(emptyList()) }
    var headerWasExpanded by rememberSaveable { mutableStateOf(false) }
    var reorderHeaderPending by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (reorderHeaderPending) {
            isShowHeader = headerWasExpanded
            reorderHeaderPending = false
        }
    }
    val reorderScale by animateFloatAsState(
        targetValue = if (isReordering) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "reorderScale",
    )
    fun exitReorder(save: Boolean) {
        if (!isReordering) return
        if (save && reorderIds.size >= 2) {
            handler(RoutineContract.Intent.ReorderCards(reorderIds))
        }
        val restoreHeader = if (reorderHeaderPending) headerWasExpanded else isShowHeader
        isReordering = false
        reorderIds = emptyList()
        reorderHeaderPending = false
        isShowHeader = restoreHeader
    }
    BackHandler(enabled = isReordering) {
        exitReorder(save = false)
    }

    val today = remember { LocalDate.now() }
    val currentDate by remember {
        derivedStateOf {
            today.minusDays((tabList.lastIndex - pagerState.currentPage).toLong())
        }
    }
    val currentLocale = LocalLocale.current.platformLocale
    val monthDayStr by remember {
        derivedStateOf {
            currentDate.dayOfMonth
        }
    }
    val monthStr by remember {
        derivedStateOf {
            currentDate.month.getDisplayName(TextStyle.SHORT, currentLocale)
        }
    }
    val dayOfWeekStr by remember {
        derivedStateOf {
            currentDate.dayOfWeek.getDisplayName(TextStyle.SHORT, currentLocale)
        }
    }
    LaunchedEffect(currentDate) {
        handler(RoutineContract.Intent.SelectDate(currentDate))
    }

    // 后台预热当前用户所有习惯的图标缓存，使切换到 ChartScreen 时 0ms 命中内存缓存
    LaunchedEffect(uiState.cardWithLogsMap) {
        val imageNames = uiState.cardWithLogsMap.values
            .asSequence()
            .flatten()
            .map { it.cardImage }
            .distinct()
            .toList()
        if (imageNames.isNotEmpty()) {
            val appContext = context.applicationContext
            withContext(Dispatchers.Default) {
                PresetImage.preloadImages(appContext, imageNames)
            }
        }
    }

    var isFabShow by remember { mutableStateOf(true) }
    var isInitialFabEntered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        isInitialFabEntered = true
    }

    val hasCards = remember(uiState.cardWithLogsMap) {
        uiState.cardWithLogsMap.values.any { it.isNotEmpty() }
    }
    LaunchedEffect(hasCards) {
        if (!hasCards) {
            isShowHeader = false
            isFabShow = true
        }
    }
    val isLandscape = adaptiveInfo.isPhoneLandscape()
    val usage = uiState.usageData
    val step = usage.onboardingStep
    var swipeStepStartPage by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(step) {
        if (step == OnboardingStep.SwipePreviousDate) {
            swipeStepStartPage = pagerState.currentPage
        }
    }
    LaunchedEffect(step, pagerState.currentPage, swipeStepStartPage) {
        val startPage = swipeStepStartPage
        if (
            step == OnboardingStep.SwipePreviousDate &&
            startPage != null &&
            pagerState.currentPage < startPage
        ) {
            handler(RoutineContract.Intent.DismissSwipeDateHint)
        }
    }

    val routineHintBlocked = isShowCardPicker || isShowDeleteDialog || activeBackCard != null || isReordering
    val cardVisibilityFilter = uiState.usageData.cardVisibilityFilter
    val reorderableCardIds = remember(uiState.cardWithLogsMap, currentDate, cardVisibilityFilter) {
        uiState.cardWithLogsMap[currentDate].orEmpty()
            .filter { cardVisibilityFilter.matches(it.hidden) && it.recordAnchor() == null }
            .map { it.cardId }
    }
    val interactionBounds = remember { InteractionBounds() }
    val canStartReorder = reorderableCardIds.size >= 2 &&
        !routineHintBlocked &&
        !isAnyCardMenuOpen &&
        !isCheckInAnimating
    val showCloseHint = isAnyCardMenuOpen && (guideMenuOpen || step == OnboardingStep.CloseMenu) && !isShowDeleteDialog
    val trackCardBounds = !routineHintBlocked && !isAnyCardMenuOpen && (
        step == OnboardingStep.CheckIn ||
            step == OnboardingStep.AddNote ||
            step == OnboardingStep.LongPress ||
            step == OnboardingStep.SwipePreviousDate
        )
    val trackContainer = trackCardBounds ||
        showCloseHint ||
        (step == OnboardingStep.ExpandDates && !routineHintBlocked && !isAnyCardMenuOpen)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Container)
            .onPlaced { containerCoordinatesHolder.coordinates = it }
            .then(
                if (trackContainer) {
                    Modifier.onGloballyPositioned { containerBounds = it.boundsInRoot() }
                } else {
                    Modifier
                }
            )
    ) {
        if (isShowDeleteDialog) {
            val namedDeleteTitle = stringResource(
                R.string.delete_named_item,
                deleteSingleEventLabel
            )
            val namedDeleteMessage = stringResource(
                R.string.delete_named_item_message,
                deleteSingleEventLabel
            )
            DeleteCardDialog(
                title = namedDeleteTitle.takeIf { deleteSingleEventLabel.isNotEmpty() },
                message = namedDeleteMessage.takeIf { deleteSingleEventLabel.isNotEmpty() },
                onConfirm = {
                    handler(RoutineContract.Intent.DeleteCardById(deleteCardId))
                    isShowDeleteDialog = false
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
                            visible = hasCards && !isReordering,
                            enter = fadeIn(animationSpec = MaterialTheme.motionScheme.slowEffectsSpec()),
                            exit = fadeOut(animationSpec = MaterialTheme.motionScheme.slowEffectsSpec())
                        ) {
                            Card(
                                modifier = Modifier
                                    .padding(start = 10.dp)
                                    .size(50.dp)
                                    .clickable(
                                        onClick = {
                                            performClickHaptic()
                                            val expand = !isShowHeader
                                            isShowHeader = expand
                                            if (expand && step == OnboardingStep.ExpandDates) {
                                                handler(RoutineContract.Intent.DismissDateHeaderHint)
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
                                        targetState = isShowHeader
                                    ) { isShow ->
                                        if (!isShow) {
                                            Text(text = dayOfWeekStr, style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onPrimary))
                                        } else {
                                            Text(text = monthStr, style = MaterialTheme.typography.titleMediumEmphasized.copy(color = MaterialTheme.colorScheme.onPrimary))
                                        }
                                    }
                                }
                                AnimatedContent(
                                    targetState = isShowHeader
                                ) { isShow ->
                                    if (!isShow) {
                                        Box(
                                            Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(1.5f / 1f)
                                                .background(ContainerLowest),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("$monthDayStr", style = MaterialTheme.typography.titleLarge.copy(color = OnSurface))
                                        }
                                    }
                                }
                            }
                        }
                    },
                    title = {
                        AppBarTitle(
                            title = stringResource(
                                if (isReordering) {
                                    R.string.reorder_cards_title
                                } else {
                                    R.string.routine_screen_title
                                }
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    actions = {
                        if (isReordering) {
                            ReorderDoneButton(onClick = { exitReorder(save = true) })
                        } else {
                            CardVisibilityFilterButton(
                                filter = uiState.usageData.cardVisibilityFilter,
                                onSelect = { filter ->
                                    handler(RoutineContract.Intent.SetCardVisibilityFilter(filter))
                                }
                            )
                        }
//                        SettingsIconButton(onClick = naviToSettingScreen)
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Container
                    )
                )

            },
            floatingActionButton = {
                AnimatedVisibility(
                    visible = isInitialFabEntered && isFabShow && !isReordering,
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
                            editingCard = null
                            isShowCardPicker = true
                        },
                        shape = CircleShape
                    ) {
                        Icon(
                            painter = painterResource(
                                if (uiState.usageData.singleEventOptionEnabled) {
                                    AppIcons.addNotes
                                } else {
                                    AppIcons.add
                                }
                            ),
                            contentDescription = null,
                        )
                    }
                }
            }
        ) { paddingValues ->
            val headerCollapsibleState = rememberPullCollapsibleHeaderState(
                expanded = isShowHeader,
                onExpandedChange = { expanded ->
                    isShowHeader = expanded
                    if (expanded && step == OnboardingStep.ExpandDates) {
                        handler(RoutineContract.Intent.DismissDateHeaderHint)
                    }
                },
                enabled = hasCards && !isReordering
            )

            Column(
                Modifier
                    .fillMaxSize()
                    .background(Container)
                    .padding(paddingValues)
                    .consumeWindowInsets(paddingValues)
                    .nestedScroll(headerCollapsibleState.nestedScrollConnection)
                    .graphicsLayer {
                        scaleX = reorderScale
                        scaleY = reorderScale
                    }
            ) {

                PullCollapsibleHeader(
                    state = headerCollapsibleState
                ) {
                    PrimaryScrollableTabRow(
                        modifier = Modifier
                            .fillMaxWidth(),
                        selectedTabIndex = pagerState.currentPage,
                        scrollState = tabScrollState,
                        indicator = {},
                        divider = {},
                        minTabWidth = 0.dp,
                        containerColor = Container,
                    ) {
                        tabList.forEachIndexed { index, _ ->
                            val isSelected = pagerState.currentPage == index
                            val tabDate = today.minusDays((tabList.lastIndex - index).toLong())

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
                                val dayOfWeekStrTable = tabDate.dayOfWeek.getDisplayName(TextStyle.SHORT, currentLocale)
                                Box(
                                    Modifier.fillMaxHeight(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${tabDate.dayOfMonth}",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        )
                                        Text(text = "$dayOfWeekStrTable", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }

                val reorderContentCoordinates = remember { CoordinatesHolder() }
                val latestReorderableIds by rememberUpdatedState(reorderableCardIds)
                val latestHeaderExpanded by rememberUpdatedState(isShowHeader)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .onGloballyPositioned { reorderContentCoordinates.coordinates = it }
                        .pointerInput(canStartReorder) {
                            if (!canStartReorder) return@pointerInput
                            detectContentLongPress(
                                toRoot = { reorderContentCoordinates.localToRoot(it) },
                                isBlocked = { interactionBounds.blocks(it) },
                                onLongPress = {
                                    val ids = latestReorderableIds
                                    if (ids.size >= 2) {
                                        performClickHaptic()
                                        headerWasExpanded = latestHeaderExpanded
                                        reorderHeaderPending = true
                                        reorderIds = ids
                                        isReordering = true
                                        isShowHeader = false
                                    }
                                },
                            )
                        }
                ) {
                BirthdayBanner(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 8.dp, bottom = 6.dp)
                )

                if (!hasCards && !uiState.isLoading) {
                    EmptyRoutineContent(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(bottom = 56.dp)
                    )
                } else {
                    HorizontalPager(
                        key = { it },
                        state = pagerState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(Container),
                        userScrollEnabled = !isReordering,
                        pageSize = PageSize.Fill,
                        pageSpacing = 0.dp,
                        contentPadding = PaddingValues(horizontal = 0.dp),
                        beyondViewportPageCount = 0
                    ) { page ->
                        val pageDate = remember(page) {
                            today.minusDays((tabList.lastIndex - page).toLong())
                        }

                        val lazyGridState = rememberLazyGridState()
                        LaunchedEffect(lazyGridState) {
                            var previousIndex = lazyGridState.firstVisibleItemIndex
                            var previousScrollOffset = lazyGridState.firstVisibleItemScrollOffset
                            snapshotFlow {
                                packInts(
                                    lazyGridState.firstVisibleItemIndex,
                                    lazyGridState.firstVisibleItemScrollOffset
                                )
                            }.collect { packed ->
                                val currentIndex = unpackInt1(packed)
                                val currentOffset = unpackInt2(packed)
                                if (currentIndex > previousIndex) {
                                    isFabShow = false
                                } else if (currentIndex < previousIndex) {
                                    isFabShow = true
                                } else {
                                    if (currentOffset > previousScrollOffset + 6) {
                                        isFabShow = false
                                    } else if (currentOffset < previousScrollOffset - 6) {
                                        isFabShow = true
                                    }
                                }
                                previousIndex = currentIndex
                                previousScrollOffset = currentOffset
                            }
                        }

                        val cardWithLogsForThisPage = uiState.cardWithLogsMap[pageDate].orEmpty()
                        val visibilityFilter = uiState.usageData.cardVisibilityFilter
                        val visibleCardsForThisPage = remember(cardWithLogsForThisPage, visibilityFilter) {
                            cardWithLogsForThisPage.filter { visibilityFilter.matches(it.hidden) }
                        }
                        val pageSettled = pagerState.settledPage == page
                        LaunchedEffect(pageSettled, visibleCardsForThisPage, lazyGridState) {
                            if (!pageSettled) return@LaunchedEffect
                            if (visibleCardsForThisPage.isEmpty()) {
                                isFabShow = true
                                return@LaunchedEffect
                            }
                            // 内容放得下时没有滚动事件，上滑藏起的按钮无法再被拉出来。
                            snapshotFlow {
                                val laidOut = lazyGridState.layoutInfo.viewportSize.height > 0 &&
                                    lazyGridState.layoutInfo.totalItemsCount > 0
                                val scrollable = lazyGridState.canScrollForward || lazyGridState.canScrollBackward
                                laidOut && !scrollable
                            }.collect { fitsWithoutScrolling ->
                                if (fitsWithoutScrolling) {
                                    isFabShow = true
                                }
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                if (visibleCardsForThisPage.isEmpty() && cardWithLogsForThisPage.isNotEmpty()) {
                                    Text(
                                        text = stringResource(R.string.no_cards_for_current_filter),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = OnSurface.copy(alpha = 0.75f)
                                        ),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 32.dp)
                                    )
                                } else {
                                    CardGrid(
                                        cardWithLogs = visibleCardsForThisPage,
                                        currentDate = pageDate,
                                        activeBackCardId = if (activeBackCardDate == pageDate) activeBackCard?.cardId else null,
                                        trackFirstCardBounds = trackCardBounds && page == pagerState.currentPage,
                                        onCompletedCardClick = { card, date, bounds ->
                                            containerBounds = containerCoordinatesHolder.currentBoundsInRoot()
                                            activeBackCard = card
                                            activeBackCardDate = date
                                            activeBackCardOriginBounds = bounds
                                        },
                                        onEditClick = { card ->
                                            editingCard = card
                                            isShowCardPicker = true
                                        },
                                        onDeleteClick = { cardId ->
                                            deleteCardId = cardId
                                            val card = visibleCardsForThisPage.find { it.cardId == cardId }
                                            deleteSingleEventLabel = if (card?.recordAnchor() != null) {
                                                if (card.isTodo()) todoKindLabel else eventKindLabel
                                            } else {
                                                ""
                                            }
                                            isShowDeleteDialog = true
                                        },
                                        onFirstCardPositioned = { bounds ->
                                            if (page == pagerState.currentPage) {
                                                firstCardBounds = bounds
                                            }
                                        },
                                        onScratchingChange = { isCheckInAnimating = it },
                                        onMenuExpandedChange = { expanded ->
                                            if (expanded && (step == OnboardingStep.LongPress || step == OnboardingStep.CloseMenu)) {
                                                guideMenuOpen = true
                                            }
                                            if (!expanded && guideMenuOpen) {
                                                handler(RoutineContract.Intent.DismissCardMenuHint)
                                                guideMenuOpen = false
                                            }
                                            isAnyCardMenuOpen = expanded
                                        },
                                        reordering = isReordering && page == pagerState.currentPage,
                                        reorderIds = if (isReordering && page == pagerState.currentPage) reorderIds else emptyList(),
                                        onReorder = { ids -> reorderIds = ids },
                                        interactionBounds = interactionBounds,
                                        state = lazyGridState
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }
        }

        when {
            step == OnboardingStep.CheckIn && !routineHintBlocked && !isAnyCardMenuOpen -> {
                OnboardingBubble(
                    visible = true,
                    text = stringResource(R.string.hint_click_card_to_check_in),
                    targetBounds = firstCardBounds,
                    containerBounds = containerBounds,
                    showArrow = true
                )
            }

            step == OnboardingStep.AddNote && !routineHintBlocked && !isAnyCardMenuOpen && !isCheckInAnimating -> {
                OnboardingBubble(
                    visible = true,
                    text = stringResource(R.string.hint_click_again_to_add_note),
                    targetBounds = firstCardBounds,
                    containerBounds = containerBounds,
                    showArrow = true
                )
            }

            step == OnboardingStep.LongPress && !routineHintBlocked && !isAnyCardMenuOpen && !guideMenuOpen -> {
                OnboardingBubble(
                    visible = true,
                    text = stringResource(R.string.hint_long_press_card),
                    targetBounds = firstCardBounds,
                    containerBounds = containerBounds,
                    showArrow = true
                )
            }

            showCloseHint -> {
                val closeHintDownwardPx = with(LocalDensity.current) { 120.dp.toPx() }
                OnboardingBubble(
                    visible = true,
                    text = stringResource(R.string.hint_tap_anywhere_to_close),
                    targetBounds = containerBounds.centerAnchor(yOffsetPx = closeHintDownwardPx),
                    containerBounds = containerBounds,
                    showArrow = false
                )
            }

            step == OnboardingStep.ExpandDates && !routineHintBlocked && !isAnyCardMenuOpen -> {
                OnboardingBubble(
                    visible = true,
                    text = "${stringResource(R.string.hint_swipe_down_dates)} ↓",
                    targetBounds = containerBounds.centerAnchor(),
                    containerBounds = containerBounds,
                    showArrow = false
                )
            }

            step == OnboardingStep.SwipePreviousDate && !routineHintBlocked && !isAnyCardMenuOpen -> {
                val swipeTargetBounds = if (firstCardBounds != Rect.Zero && containerBounds != Rect.Zero) {
                    Rect(
                        left = containerBounds.left,
                        top = firstCardBounds.top,
                        right = containerBounds.right,
                        bottom = firstCardBounds.bottom
                    )
                } else {
                    Rect.Zero
                }
                OnboardingBubble(
                    visible = true,
                    text = "← ${stringResource(R.string.hint_swipe_previous_date)} →",
                    targetBounds = swipeTargetBounds,
                    containerBounds = containerBounds,
                    showArrow = false,
                    animateHorizontal = true
                )
            }
        }

        val latestActiveBackCard = remember(activeBackCard, activeBackCardDate, uiState.cardWithLogsMap) {
            val target = activeBackCard ?: return@remember null
            uiState.cardWithLogsMap[activeBackCardDate]?.find { it.cardId == target.cardId } ?: target
        }

        PortalOverlay(key = "routine_overlays") {
            CompositionLocalProvider(LocalHandler provides handler) {
                FullscreenCustomOverlay(
                    isShowCardPicker = isShowCardPicker,
                    editingCard = editingCard,
                    showGuide = !uiState.usageData.hasAddedFirstCard && editingCard == null,
                    onDismiss = {
                        isShowCardPicker = false
                        editingCard = null
                    },
                    defaultImageKey = lastSelectedImage,
                    initialCardName = lastSelectedName,
                    onImageSelected = { image ->
                        hasPickedImage = true
                        lastSelectedImage = image
                        handler(RoutineContract.Intent.RememberCardImage(image))
                    },
                    onNameSelected = { name ->
                        hasPickedName = true
                        lastSelectedName = name
                        handler(RoutineContract.Intent.RememberCardName(name))
                    },
                    eventDate = uiState.selectedDate,
                    singleEventMode = uiState.usageData.singleEventOptionEnabled,
                    singleEventKind = uiState.usageData.singleEventKind,
                    onSingleEventKindSelected = { kind ->
                        handler(RoutineContract.Intent.RememberSingleEventKind(kind))
                    },
                )

                CardBackNoteOverlay(
                    activeCard = latestActiveBackCard,
                    recordDate = activeBackCardDate,
                    originBounds = activeBackCardOriginBounds,
                    containerBounds = containerBounds,
                    showCompleteHint = step == OnboardingStep.AddNote,
                    onDismiss = {
                        if (step == OnboardingStep.AddNote) {
                            handler(RoutineContract.Intent.DismissNoteHint)
                        }
                        activeBackCard = null
                    }
                )
            }
        }

    }
}

@Composable
private fun EmptyRoutineContent(
    modifier: Modifier = Modifier
) {
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val isLandscape = adaptiveInfo.isPhoneLandscape()

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.empty),
                contentDescription = stringResource(R.string.routine_empty_title),
                modifier = Modifier.size(if (isLandscape) 90.dp else 150.dp)
            )
            Spacer(modifier = Modifier.height(if (isLandscape) 12.dp else 32.dp))
            Text(
                text = stringResource(R.string.routine_empty_title),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = OnSurface.copy(alpha = 0.75f)
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun CardGrid(
    cardWithLogs: List<RoutineCardWithLog>,
    currentDate: LocalDate,
    activeBackCardId: Long? = null,
    trackFirstCardBounds: Boolean = false,
    onCompletedCardClick: (RoutineCardWithLog, LocalDate, Rect) -> Unit = { _, _, _ -> },
    onEditClick: (RoutineCardWithLog) -> Unit = {},
    onDeleteClick: (Long) -> Unit = {},
    onFirstCardPositioned: (Rect) -> Unit = {},
    onMenuExpandedChange: (Boolean) -> Unit = {},
    onScratchingChange: (Boolean) -> Unit = {},
    reordering: Boolean = false,
    reorderIds: List<Long> = emptyList(),
    onReorder: (List<Long>) -> Unit = {},
    interactionBounds: InteractionBounds,
    state: LazyGridState
) {
    val handler = LocalHandler.current
    val soundManager = rememberSoundManager()
    val performCheckInHaptic = rememberClickHaptic()
    val currentInstant by rememberUpdatedState(Instant.now())
    val currentDate by rememberUpdatedState(currentDate)
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val isLandscape = adaptiveInfo.isPhoneLandscape()
    val regularCards = remember(cardWithLogs, reordering, reorderIds) {
        val base = cardWithLogs.filter { it.recordAnchor() == null }
        if (!reordering || reorderIds.isEmpty()) {
            base
        } else {
            val byId = base.associateBy { it.cardId }
            val ordered = reorderIds.mapNotNull { byId[it] }
            val leftovers = base.filter { it.cardId !in reorderIds.toSet() }
            ordered + leftovers
        }
    }
    val latestRegularCards by rememberUpdatedState(regularCards)
    val latestOnReorder by rememberUpdatedState(onReorder)
    val gridCoordinates = remember { CoordinatesHolder() }
    var draggingCardId by remember { mutableStateOf<Long?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var hoverCardId by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(reordering) {
        if (!reordering) {
            draggingCardId = null
            dragOffset = Offset.Zero
            hoverCardId = null
        }
    }
    val singleEvents = remember(cardWithLogs) {
        cardWithLogs
            .filter { it.recordAnchor() != null }
            .sortedWith(
                // 没办结的代办排在事件前面；办结后按完成时间穿插。
                compareBy<RoutineCardWithLog> { it.isCompleted }
                    .thenBy { it.completedAt }
                    .thenBy { it.cardId }
            )
    }
    LazyVerticalGrid(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { gridCoordinates.coordinates = it }
            .pointerInput(reordering) {
                if (!reordering) return@pointerInput
                detectCardDrag(
                    gridState = state,
                    order = { latestRegularCards.map { it.cardId } },
                    cardAt = { local ->
                        val root = gridCoordinates.localToRoot(local)
                        if (root == null) null else interactionBounds.cardAt(root)
                    },
                    onDrag = { cardId, offset, hoverId ->
                        draggingCardId = cardId
                        dragOffset = offset
                        hoverCardId = hoverId
                    },
                    onSwap = { ids -> latestOnReorder(ids) },
                )
            },
        columns = GridCells.Fixed(if (isLandscape) 5 else 3),
        state = state,
        userScrollEnabled = true,
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 10.dp,
            bottom = if (isLandscape) 10.dp else 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(
            items = regularCards,
            key = { _, item -> item.cardId },
            contentType = { _, _ -> "routine_card" }
        ) { index, item ->
            DisposableEffect(item.cardId) {
                interactionBounds.acquire(item.cardId)
                onDispose { interactionBounds.release(item.cardId) }
            }
            var isShowConfetti by remember(item.cardId) { mutableStateOf(false) }
            var isMenuExpanded by remember(item.cardId) { mutableStateOf(false) }
            var isScratching by remember(item.cardId) { mutableStateOf(false) }
            LaunchedEffect(isScratching) {
                onScratchingChange(isScratching)
            }
            var uncheckTrigger by remember(item.cardId) { mutableIntStateOf(0) }
            val cardCoordinatesHolder = remember(item.cardId) { CoordinatesHolder() }
            val latestItem by rememberUpdatedState(item)
            val onFrontFaceClick = remember(item.cardId) {
                {
                    isScratching = true
                    soundManager.playWriteSound()
                    performCheckInHaptic()
                    handler(
                        RoutineContract.Intent.UpsertDailyLog(
                            cardId = latestItem.cardId,
                            recordDate = currentDate,
                            isCompleted = true,
                            completedAt = currentInstant,
                            noteText = latestItem.noteText,
                            noteImage = latestItem.noteImage
                        )
                    )
                }
            }
            val onBackFaceClick = remember(item.cardId) {
                {
                    isScratching = true
                    soundManager.playEraserSound()
                    handler(
                        RoutineContract.Intent.UpsertDailyLog(
                            cardId = latestItem.cardId,
                            recordDate = currentDate,
                            isCompleted = false,
                            completedAt = currentInstant,
                            noteText = "",
                            noteImage = ""
                        )
                    )
                }
            }
            val shape = remember(item.cardId, item.cardShape) {
                PresetShape.fromName(item.cardShape).polygon
            }
            val animColor by animateColorAsState(
                targetValue = if (item.isCompleted) item.composeColor else item.composeColor.fadedOneLevel(),
                animationSpec = if (isScratching) tween(if (item.isCompleted) 2000 else 1000) else snap(),
                finishedListener = {
                    if (isScratching && item.isCompleted) {
                        isShowConfetti = true
                        soundManager.playCheerSound()
                    }
                    isScratching = false
                }
            )
            val isDraggingCard = draggingCardId == item.cardId
            val isHoverTarget = hoverCardId == item.cardId
            Box(
                modifier = Modifier
                    .then(
                        if (reordering && !isDraggingCard) {
                            Modifier.animateItem(
                                fadeInSpec = null,
                                fadeOutSpec = null,
                                placementSpec = spring(stiffness = Spring.StiffnessMedium),
                            )
                        } else {
                            Modifier
                        }
                    )
                    .zIndex(if (isDraggingCard) 1f else 0f)
                    .graphicsLayer {
                        translationX = if (isDraggingCard) dragOffset.x else 0f
                        translationY = if (isDraggingCard) dragOffset.y else 0f
                        val lifted = if (isDraggingCard) 1.04f else if (isHoverTarget) 1.03f else 1f
                        scaleX = lifted
                        scaleY = lifted
                        shadowElevation = if (isDraggingCard) 16.dp.toPx() else 0f
                    }
                    .onPlaced { cardCoordinatesHolder.coordinates = it }
                    .then(
                        if (index == 0 && trackFirstCardBounds) {
                            Modifier.onGloballyPositioned {
                                onFirstCardPositioned(it.boundsInRoot())
                            }
                        } else {
                            Modifier
                        }
                    )
            ) {
                ScratchMaskCard(
                    modifier = Modifier
                        .onGloballyPositioned {
                            interactionBounds.updateCard(item.cardId, it.boundsInRoot())
                        }
                        .graphicsLayer {
                            alpha = if (activeBackCardId == item.cardId) 0f else 1f
                        },
                    gesturesEnabled = !reordering,
                    frontFaceColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    backFaceColor = item.composeColor.fadedOneLevel(),
                    onFrontFaceClick = onFrontFaceClick,
                    onBackFaceClick = onBackFaceClick,
                    onCompletedCardClick = {
                        onCompletedCardClick(
                            latestItem,
                            currentDate,
                            cardCoordinatesHolder.currentBoundsInRoot()
                        )
                    },
                    onLongClick = {
                        isMenuExpanded = true
                        onMenuExpandedChange(true)
                    },
                    isFrontFace = !item.isCompleted,
                    uncheckTrigger = uncheckTrigger
                ) {
                    Box(Modifier.fillMaxSize()) {
                        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Spacer(Modifier.weight(2f))
                            Box(Modifier.fillMaxWidth(0.9f), contentAlignment = Alignment.Center) {
                                ImageAreaCard(
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .aspectRatio(1f),
                                    targetShape = shape,
                                    imageColor = animColor,
                                    selectImage = item.cardImage,
                                    onImageClick = null,
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            val cardTitleStyle = LocalTextStyle.current
                            val cardTitleHeight = with(LocalDensity.current) {
                                cardTitleStyle.lineHeight.toDp() * 2
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .height(cardTitleHeight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item.cardText,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    style = cardTitleStyle,
                                )
                            }
                            Spacer(Modifier.weight(1f))
                        }
                        if (item.noteText.isNotBlank() || item.noteImage.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(16.dp)
                                    .clip(CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.event_note),
                                    contentDescription = null,
                                    modifier = Modifier.size(11.dp),
                                    tint = MaterialTheme.colorScheme.inverseSurface
                                )
                            }
                        }
                    }
                }

                RoutineCardActionMenu(
                    expanded = isMenuExpanded,
                    onDismissRequest = {
                        isMenuExpanded = false
                        onMenuExpandedChange(false)
                    },
                    item = item,
                    onUncheck = { uncheckTrigger++ },
                    onEdit = { onEditClick(item) },
                    onDelete = { onDeleteClick(item.cardId) },
                )

                if (isShowConfetti) {
                    ExplosionConfetti(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .aspectRatio(1f),
                        maxRadius = 500f, // Controls explosion size limit
                        primaryColors = listOf(
                            Color(0xFFFFD700), // Gold
                            Color(0xFFFF4081), // Pink
                            Color(0xFF00E676)  // Bright Green
                        ),
                        particleCount = 100,
                        durationMillis = 1500,
                        onAnimationEnd = { isShowConfetti = false }
                    )
                }
            }
        }
        if (singleEvents.isNotEmpty()) {
            item(
                key = "single_event_timeline",
                span = { GridItemSpan(maxLineSpan) },
                contentType = "single_event_timeline"
            ) {
                SingleEventTimeline(
                    events = singleEvents,
                    currentDate = currentDate,
                    isLandscape = isLandscape,
                    activeBackCardId = activeBackCardId,
                    trackFirstRowBounds = trackFirstCardBounds && regularCards.isEmpty(),
                    soundManager = soundManager,
                    onEditClick = onEditClick,
                    onDeleteClick = onDeleteClick,
                    onFirstRowPositioned = onFirstCardPositioned,
                    onMenuExpandedChange = onMenuExpandedChange,
                    onInteractionBounds = { key, bounds ->
                        if (bounds == null) {
                            interactionBounds.release(key)
                        } else {
                            interactionBounds.updateBlocked(key, bounds)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun ReorderDoneButton(
    onClick: () -> Unit,
) {
    ButtonPrimary(
        modifier = Modifier.padding(end = 8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.surface,
        ),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        onClick = onClick,
    ) {
        Text(
            text = stringResource(R.string.picker_complete),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
        Spacer(Modifier.width(2.dp))
        Icon(
            painter = painterResource(R.drawable.check_24px),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.surface,
        )
    }
}

@Composable
private fun CardVisibilityFilterButton(
    filter: CardVisibilityFilter,
    onSelect: (CardVisibilityFilter) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var pendingFilter by remember { mutableStateOf<CardVisibilityFilter?>(null) }
    var dismissToken by remember { mutableIntStateOf(0) }
    val shownFilter = pendingFilter ?: filter
    val scope = rememberCoroutineScope()
    LaunchedEffect(filter) {
        if (pendingFilter == filter) pendingFilter = null
    }
    Box {
        IconButton(onClick = {
            dismissToken++
            expanded = true
        }) {
            AnimatedContent(targetState = filter) { current ->
                Icon(
                    painter = painterResource(current.iconRes()),
                    contentDescription = stringResource(current.labelRes()),
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                dismissToken++
                expanded = false
            },
            offset = DpOffset(x = 0.dp, y = 8.dp),
            shape = MaterialTheme.shapes.large,
            containerColor = ContainerLowest
        ) {
            CardVisibilityFilter.entries.forEach { option ->
                val selected = option == shownFilter
                val color = if (selected) MaterialTheme.colorScheme.primary else OnSurface
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(option.labelRes()),
                            color = color
                        )
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(option.iconRes()),
                            contentDescription = null,
                            tint = color
                        )
                    },
                    trailingIcon = {
                        MenuSelectionMark(selected = selected)
                    },
                    onClick = {
                        if (selected) {
                            dismissToken++
                            expanded = false
                        } else {
                            pendingFilter = option
                            onSelect(option)
                            val token = ++dismissToken
                            scope.launch {
                                awaitMenuSelectionMark()
                                if (token == dismissToken) expanded = false
                            }
                        }
                    }
                )
            }
        }
    }
}

private fun CardVisibilityFilter.iconRes(): Int = when (this) {
    CardVisibilityFilter.Unhidden -> R.drawable.visibility_24px
    CardVisibilityFilter.Hidden -> R.drawable.visibility_off_24px
    CardVisibilityFilter.All -> R.drawable.apps_24px
}

private fun CardVisibilityFilter.labelRes(): Int = when (this) {
    CardVisibilityFilter.Unhidden -> R.string.filter_unhidden_only
    CardVisibilityFilter.Hidden -> R.string.filter_hidden_only
    CardVisibilityFilter.All -> R.string.filter_show_all
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        RoutineScreen(uiState = RoutineContract.UiState(cardWithLogsMap = mapOf(LocalDate.now() to
            listOf(RoutineCardWithLog()))))
    }
}
