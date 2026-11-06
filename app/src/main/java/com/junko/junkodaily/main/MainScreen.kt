package com.junko.junkodaily.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Surface
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.junko.junkodaily.R
import com.junko.junkodaily.core.common.rememberClickHaptic
import com.junko.junkodaily.core.designsystem.Black
import com.junko.junkodaily.core.designsystem.Container
import com.junko.junkodaily.core.designsystem.ContainerLowest
import com.junko.junkodaily.core.designsystem.OnSurface
import com.junko.junkodaily.core.designsystem.White
import com.junko.junkodaily.core.designsystem.components.LocalOverlayPortalState
import com.junko.junkodaily.core.designsystem.components.OnboardingBubble
import com.junko.junkodaily.core.designsystem.components.OverlayPortalState
import com.junko.junkodaily.core.designsystem.isPhoneLandscape
import com.junko.junkodaily.core.model.OnboardingStep
import com.junko.junkodaily.core.model.UserUsageData
import com.junko.junkodaily.core.navigation.Navigator
import com.junko.junkodaily.core.navigation.rememberNavigationState
import com.junko.junkodaily.core.navigation.toEntries
import com.junko.junkodaily.navigation.CalendarKey
import com.junko.junkodaily.navigation.ChartKey
import com.junko.junkodaily.navigation.RoutineKey
import com.junko.junkodaily.navigation.SettingKey
import com.junko.junkodaily.navigation.TOP_LEVEL_NAV_ITEMS
import com.junko.junkodaily.navigation.calendarEntry
import com.junko.junkodaily.navigation.chartEntry
import com.junko.junkodaily.navigation.routineEntry
import com.junko.junkodaily.navigation.settingEntry

private fun topLevelFadeTransition(): ContentTransform {
    val fadeSpec = tween<Float>(
        durationMillis = 300,
        easing = FastOutSlowInEasing
    )
    return fadeIn(animationSpec = fadeSpec) togetherWith fadeOut(animationSpec = fadeSpec)
}

private fun floatingNavEnter(isLandscape: Boolean): EnterTransition {
    val fadeSpec = tween<Float>(durationMillis = 300, easing = FastOutSlowInEasing)
    val offsetSpec = tween<IntOffset>(durationMillis = 300, easing = FastOutSlowInEasing)
    return if (isLandscape) {
        slideInHorizontally(animationSpec = offsetSpec, initialOffsetX = { -it }) + fadeIn(fadeSpec)
    } else {
        slideInVertically(animationSpec = offsetSpec, initialOffsetY = { it }) + fadeIn(fadeSpec)
    }
}

private fun floatingNavExit(isLandscape: Boolean): ExitTransition {
    val fadeSpec = tween<Float>(durationMillis = 300, easing = FastOutSlowInEasing)
    val offsetSpec = tween<IntOffset>(durationMillis = 300, easing = FastOutSlowInEasing)
    return if (isLandscape) {
        slideOutHorizontally(animationSpec = offsetSpec, targetOffsetX = { -it }) + fadeOut(fadeSpec)
    } else {
        slideOutVertically(animationSpec = offsetSpec, targetOffsetY = { it }) + fadeOut(fadeSpec)
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    usageData: UserUsageData = UserUsageData(hasAddedFirstCard = true),
    onDismissChartNavHint: () -> Unit = {},
    onDismissCalendarHint: () -> Unit = {},
) {
    val navigationState = rememberNavigationState(RoutineKey, TOP_LEVEL_NAV_ITEMS.keys)
    val navigator = remember { Navigator(navigationState) }
    val portalState = remember { OverlayPortalState() }

    val adaptiveInfo = currentWindowAdaptiveInfo()
    val isPhoneLandscape = adaptiveInfo.isPhoneLandscape()

    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>()
    val sceneStrategies = remember(listDetailStrategy) {
        listOf(
            listDetailStrategy,
            SinglePaneSceneStrategy()
        )
    }
    val entryProvider = remember(navigator) {
        entryProvider {
            routineEntry(navigator)
            chartEntry(navigator)
            calendarEntry(navigator)
            settingEntry(navigator)
        }
    }
    val entries = navigationState.toEntries(entryProvider)
    val showNavigationBar = usageData.hasAddedFirstCard && navigationState.currentKey != SettingKey
    val showChartHint = showNavigationBar && usageData.onboardingStep == OnboardingStep.OpenMonthlyChart
    val showCalendarHint = showNavigationBar && usageData.onboardingStep == OnboardingStep.OpenCalendar
    val trackedNavKey = when {
        showChartHint -> ChartKey
        showCalendarHint -> CalendarKey
        else -> null
    }
    var containerBounds by remember { mutableStateOf(Rect.Zero) }
    var trackedNavBounds by remember { mutableStateOf(Rect.Zero) }

    CompositionLocalProvider(
        LocalOverlayPortalState provides portalState
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Container)
                .onGloballyPositioned { containerBounds = it.boundsInRoot() }
        ) {
            NavDisplay(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Container),
                entries = entries,
                sceneStrategies = sceneStrategies,
                onBack = { navigator.goBack() },
                transitionSpec = { topLevelFadeTransition() },
                popTransitionSpec = { topLevelFadeTransition() },
                predictivePopTransitionSpec = { topLevelFadeTransition() }
            )

            AnimatedVisibility(
                visible = showNavigationBar,
                enter = floatingNavEnter(isPhoneLandscape),
                exit = floatingNavExit(isPhoneLandscape),
                modifier = if (isPhoneLandscape) {
                    Modifier
                        .align(Alignment.CenterStart)
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Start))
                        .padding(start = 16.dp)
                } else {
                    Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp)
                }
            ) {
                FloatingNavigationBar(
                    isLandscape = isPhoneLandscape,
                    currentKey = navigationState.currentTopLevelKey,
                    trackedNavKey = trackedNavKey,
                    onTrackedNavPositioned = { trackedNavBounds = it.boundsInRoot() },
                    onNavigate = { navKey ->
                        when {
                            navKey == ChartKey && usageData.onboardingStep == OnboardingStep.OpenMonthlyChart -> {
                                onDismissChartNavHint()
                            }
                            navKey == CalendarKey && usageData.onboardingStep == OnboardingStep.OpenCalendar -> {
                                onDismissCalendarHint()
                            }
                        }
                        navigator.navigate(navKey)
                    }
                )
            }

            if (showChartHint || showCalendarHint) {
                OnboardingBubble(
                    visible = true,
                    text = stringResource(
                        if (showChartHint) R.string.hint_open_monthly_chart else R.string.hint_open_calendar
                    ),
                    targetBounds = trackedNavBounds,
                    containerBounds = containerBounds,
                    showArrow = true,
                    preferAbove = !isPhoneLandscape
                )
            }

            portalState.overlays.values.forEach { overlayContent ->
                overlayContent()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FloatingNavigationBar(
    isLandscape: Boolean,
    currentKey: NavKey,
    onNavigate: (NavKey) -> Unit,
    trackedNavKey: NavKey? = null,
    onTrackedNavPositioned: ((LayoutCoordinates) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val navEntries = remember { TOP_LEVEL_NAV_ITEMS.entries.toList() }
    val interactionSources = remember { List(navEntries.size) { MutableInteractionSource() } }
    val contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
    val layoutDirection = LocalLayoutDirection.current

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = ContainerLowest,
        shadowElevation = 6.dp
    ) {
        if (isLandscape) {
            Column(
                modifier = Modifier.padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                navEntries.forEachIndexed { index, (navKey, navItem) ->
                    val shapes = when (index) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        navEntries.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    }
                    FloatingNavItemButton(
                        modifier = if (navKey == trackedNavKey && onTrackedNavPositioned != null) {
                            Modifier.onGloballyPositioned(onTrackedNavPositioned)
                        } else {
                            Modifier
                        },
                        selected = navKey == currentKey,
                        selectIconId = navItem.selectIconId,
                        unSelectIconId = navItem.unSelectIconId,
                        contentDescription = stringResource(navItem.iconTextId),
                        interactionSource = interactionSources[index],
                        shapes = shapes,
                        contentPadding = contentPadding,
                        onClick = { onNavigate(navKey) }
                    )
                }
            }
        } else {
            ButtonGroup(
                modifier = Modifier.padding(6.dp),
                overflowIndicator = {},
                expandedRatio = 0.07f,
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                navEntries.forEachIndexed { index, (navKey, navItem) ->
                    customItem(
                        buttonGroupContent = {
                            val shapes = when (index) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                navEntries.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            }
                            FloatingNavItemButton(
                                modifier = Modifier
                                    .then(
                                        if (navKey == trackedNavKey && onTrackedNavPositioned != null) {
                                            Modifier.onGloballyPositioned(onTrackedNavPositioned)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .animateWidth(
                                    interactionSource = interactionSources[index],
                                    compressionLimit = contentPadding.calculateEndPadding(layoutDirection)
                                ),
                                selected = navKey == currentKey,
                                selectIconId = navItem.selectIconId,
                                unSelectIconId = navItem.unSelectIconId,
                                contentDescription = stringResource(navItem.iconTextId),
                                interactionSource = interactionSources[index],
                                shapes = shapes,
                                contentPadding = contentPadding,
                                onClick = { onNavigate(navKey) }
                            )
                        },
                        menuContent = {}
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FloatingNavItemButton(
    selected: Boolean,
    selectIconId: Int,
    unSelectIconId: Int,
    contentDescription: String,
    interactionSource: MutableInteractionSource,
    shapes: ToggleButtonShapes,
    contentPadding: PaddingValues,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val performClickHaptic = rememberClickHaptic()
    ToggleButton(
        modifier = modifier,
        checked = selected,
        onCheckedChange = {
            if (!selected) {
                performClickHaptic()
            }
            onClick()
        },
        interactionSource = interactionSource,
        shapes = shapes,
        colors = ToggleButtonDefaults.colors(
            containerColor = Color.Transparent,
            contentColor = OnSurface,
            checkedContainerColor = Black,
            checkedContentColor = White
        ),
        contentPadding = contentPadding
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .paint(
                    painter = painterResource(if (selected) selectIconId else unSelectIconId),
                    contentScale = ContentScale.FillBounds,
                    colorFilter = ColorFilter.tint(if (selected) White else OnSurface)
                )
        )
    }
}

@PreviewScreenSizes
@Composable
private fun Preview() {
    MainScreen()
}
