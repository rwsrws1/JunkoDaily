package com.junko.junkodaily.main

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldLayout
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldValue
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.junko.junkodaily.R
import com.junko.junkodaily.core.common.rememberClickHaptic
import com.junko.junkodaily.core.designsystem.Container
import com.junko.junkodaily.core.designsystem.ContainerLowest
import com.junko.junkodaily.core.designsystem.OnSurface
import com.junko.junkodaily.core.designsystem.components.LocalOverlayPortalState
import com.junko.junkodaily.core.designsystem.components.OnboardingBubble
import com.junko.junkodaily.core.designsystem.components.OverlayPortalState
import com.junko.junkodaily.core.designsystem.isPhoneLandscape
import com.junko.junkodaily.core.designsystem.usesNavigationRail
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
    val usesNavigationRail = adaptiveInfo.usesNavigationRail() || adaptiveInfo.isPhoneLandscape()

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
    val navigationSuiteType = if (usesNavigationRail) {
        NavigationSuiteType.NavigationRail
    } else {
        NavigationSuiteType.NavigationBar
    }
    val navigationSuiteScaffoldState = rememberNavigationSuiteScaffoldState(
        initialValue = if (showNavigationBar) {
            NavigationSuiteScaffoldValue.Visible
        } else {
            NavigationSuiteScaffoldValue.Hidden
        }
    )
    LaunchedEffect(showNavigationBar) {
        if (showNavigationBar) {
            navigationSuiteScaffoldState.show()
        } else {
            navigationSuiteScaffoldState.hide()
        }
    }

    CompositionLocalProvider(
        LocalOverlayPortalState provides portalState
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Container)
                .onGloballyPositioned { containerBounds = it.boundsInRoot() }
        ) {
            NavigationSuiteScaffoldLayout(
                navigationSuite = {
                    val onNavigate = { navKey: NavKey ->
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
                    if (usesNavigationRail) {
                        TopLevelNavigationRail(
                            currentKey = navigationState.currentTopLevelKey,
                            trackedNavKey = trackedNavKey,
                            onTrackedNavPositioned = { trackedNavBounds = it.boundsInRoot() },
                            onNavigate = onNavigate
                        )
                    } else {
                        TopLevelNavigationBar(
                            currentKey = navigationState.currentTopLevelKey,
                            trackedNavKey = trackedNavKey,
                            onTrackedNavPositioned = { trackedNavBounds = it.boundsInRoot() },
                            onNavigate = onNavigate
                        )
                    }
                },
                navigationSuiteType = navigationSuiteType,
                state = navigationSuiteScaffoldState
            ) {
                NavDisplay(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Container)
                        .then(
                            when {
                                showNavigationBar && usesNavigationRail ->
                                    Modifier.consumeWindowInsets(
                                        WindowInsets.safeDrawing.only(WindowInsetsSides.Start)
                                    )
                                showNavigationBar ->
                                    Modifier.consumeWindowInsets(
                                        WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)
                                    )
                                else -> Modifier
                            }
                        ),
                    entries = entries,
                    sceneStrategies = sceneStrategies,
                    onBack = { navigator.goBack() },
                    transitionSpec = { topLevelFadeTransition() },
                    popTransitionSpec = { topLevelFadeTransition() },
                    predictivePopTransitionSpec = { topLevelFadeTransition() }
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
                    preferAbove = !usesNavigationRail
                )
            }

            portalState.overlays.values.forEach { overlayContent ->
                overlayContent()
            }
        }
    }
}

@Composable
private fun TopLevelNavigationBar(
    currentKey: NavKey,
    onNavigate: (NavKey) -> Unit,
    trackedNavKey: NavKey? = null,
    onTrackedNavPositioned: ((LayoutCoordinates) -> Unit)? = null,
) {
    val performClickHaptic = rememberClickHaptic()
    NavigationBar(
        containerColor = Container
    ) {
        TOP_LEVEL_NAV_ITEMS.forEach { (navKey, navItem) ->
            val selected = navKey == currentKey
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (!selected) {
                        performClickHaptic()
                    }
                    onNavigate(navKey)
                },
                icon = {
                    Icon(
                        painter = painterResource(
                            if (selected) navItem.selectIconId else navItem.unSelectIconId
                        ),
                        contentDescription = null
                    )
                },
                label = { Text(stringResource(navItem.iconTextId)) },
                alwaysShowLabel = true,
                modifier = if (navKey == trackedNavKey && onTrackedNavPositioned != null) {
                    Modifier.onGloballyPositioned(onTrackedNavPositioned)
                } else {
                    Modifier
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ContainerLowest,
                    selectedTextColor = OnSurface,
                    indicatorColor = OnSurface,
                    unselectedIconColor = OnSurface,
                    unselectedTextColor = OnSurface,
                )
            )
        }
    }
}

@Composable
private fun TopLevelNavigationRail(
    currentKey: NavKey,
    onNavigate: (NavKey) -> Unit,
    trackedNavKey: NavKey? = null,
    onTrackedNavPositioned: ((LayoutCoordinates) -> Unit)? = null,
) {
    val performClickHaptic = rememberClickHaptic()
    NavigationRail(
        containerColor = Container
    ) {
        TOP_LEVEL_NAV_ITEMS.forEach { (navKey, navItem) ->
            val selected = navKey == currentKey
            NavigationRailItem(
                selected = selected,
                onClick = {
                    if (!selected) {
                        performClickHaptic()
                    }
                    onNavigate(navKey)
                },
                icon = {
                    Icon(
                        painter = painterResource(
                            if (selected) navItem.selectIconId else navItem.unSelectIconId
                        ),
                        contentDescription = null
                    )
                },
                label = { Text(stringResource(navItem.iconTextId)) },
                alwaysShowLabel = true,
                modifier = if (navKey == trackedNavKey && onTrackedNavPositioned != null) {
                    Modifier.onGloballyPositioned(onTrackedNavPositioned)
                } else {
                    Modifier
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = ContainerLowest,
                    selectedTextColor = OnSurface,
                    indicatorColor = OnSurface,
                    unselectedIconColor = OnSurface,
                    unselectedTextColor = OnSurface,
                )
            )
        }
    }
}

@PreviewScreenSizes
@Composable
private fun Preview() {
    MainScreen()
}
