package com.junko.junkodaily.main

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.junko.junkodaily.core.designsystem.Black
import com.junko.junkodaily.core.designsystem.Container
import com.junko.junkodaily.core.designsystem.ContainerLowest
import com.junko.junkodaily.core.designsystem.OnSurface
import com.junko.junkodaily.core.designsystem.White
import com.junko.junkodaily.core.designsystem.components.LocalOverlayPortalState
import com.junko.junkodaily.core.designsystem.components.LocalRoutineFabState
import com.junko.junkodaily.core.designsystem.components.OverlayPortalState
import com.junko.junkodaily.core.designsystem.components.RoutineFabState
import com.junko.junkodaily.core.designsystem.icons.AppIcons
import com.junko.junkodaily.core.designsystem.isPhoneLandscape
import com.junko.junkodaily.core.navigation.Navigator
import com.junko.junkodaily.core.navigation.rememberNavigationState
import com.junko.junkodaily.core.navigation.toEntries
import com.junko.junkodaily.navigation.ChartKey
import com.junko.junkodaily.navigation.NAV_INDEX_KEY
import com.junko.junkodaily.navigation.RoutineKey
import com.junko.junkodaily.navigation.TOP_LEVEL_NAV_ITEMS
import com.junko.junkodaily.navigation.calendarEntry
import com.junko.junkodaily.navigation.chartEntry
import com.junko.junkodaily.navigation.routineEntry

private fun AnimatedContentTransitionScope<Scene<NavKey>>.topLevelSlideTransition(): ContentTransform {
    val initialIndex = initialState.entries.lastOrNull()?.metadata?.get(NAV_INDEX_KEY) as? Int ?: 0
    val targetIndex = targetState.entries.lastOrNull()?.metadata?.get(NAV_INDEX_KEY) as? Int ?: 0
    val isForward = targetIndex >= initialIndex
    val slideSpec = tween<IntOffset>(
        durationMillis = 350,
        easing = FastOutSlowInEasing
    )
    return if (isForward) {
        slideInHorizontally(
            animationSpec = slideSpec,
            initialOffsetX = { it }
        ) togetherWith slideOutHorizontally(
            animationSpec = slideSpec,
            targetOffsetX = { -it }
        )
    } else {
        slideInHorizontally(
            animationSpec = slideSpec,
            initialOffsetX = { -it }
        ) togetherWith slideOutHorizontally(
            animationSpec = slideSpec,
            targetOffsetX = { it }
        )
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val navigationState = rememberNavigationState(RoutineKey, TOP_LEVEL_NAV_ITEMS.keys)
    val navigator = remember { Navigator(navigationState) }
    val portalState = remember { OverlayPortalState() }
    val routineFabState = remember { RoutineFabState() }

    var isInitialFabEntered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        isInitialFabEntered = true
    }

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
            calendarEntry()
        }
    }
    val entries = navigationState.toEntries(entryProvider)

    val isFabVisible = isInitialFabEntered && when (navigationState.currentTopLevelKey) {
        RoutineKey -> routineFabState.isVisible
        ChartKey -> routineFabState.isChartVisible
        else -> false
    }

    var fabIconRes by remember { mutableStateOf(AppIcons.add) }
    var fabOnClick by remember { mutableStateOf<() -> Unit>({}) }
    if (isFabVisible) {
        when (navigationState.currentTopLevelKey) {
            RoutineKey -> {
                fabIconRes = AppIcons.add
                fabOnClick = routineFabState.onClick
            }
            ChartKey -> {
                fabIconRes = AppIcons.back
                fabOnClick = routineFabState.onChartClick
            }
        }
    }

    CompositionLocalProvider(
        LocalOverlayPortalState provides portalState,
        LocalRoutineFabState provides routineFabState
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Container)
        ) {
            NavDisplay(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Container),
                entries = entries,
                sceneStrategies = sceneStrategies,
                onBack = { navigator.goBack() },
                transitionSpec = { topLevelSlideTransition() },
                popTransitionSpec = { topLevelSlideTransition() },
                predictivePopTransitionSpec = { topLevelSlideTransition() }
            )

            FloatingNavigationBar(
                isLandscape = isPhoneLandscape,
                currentKey = navigationState.currentTopLevelKey,
                onNavigate = { navKey ->
                    navigator.navigate(navKey)
                },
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
            )

            Box(
                modifier = if (isPhoneLandscape) {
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
                    visible = isFabVisible,
                    enter = slideInVertically(
                        initialOffsetY = { if (isPhoneLandscape) it * 2 else it },
                        animationSpec = MaterialTheme.motionScheme.slowSpatialSpec()
                    ) + fadeIn(animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(), 0.5f),
                    exit = slideOutVertically(
                        targetOffsetY = { if (isPhoneLandscape) it * 2 else it },
                        animationSpec = MaterialTheme.motionScheme.slowSpatialSpec()
                    ) + fadeOut(animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(), 0f)
                ) {
                    FloatingActionButton(
                        modifier = if (isPhoneLandscape) {
                            Modifier
                        } else {
                            Modifier
                                .navigationBarsPadding()
                                .padding(bottom = 18.dp)
                        },
                        onClick = { fabOnClick() },
                        containerColor = ContainerLowest,
                        contentColor = OnSurface,
                        shape = CircleShape
                    ) {
                        Icon(
                            painter = painterResource(fabIconRes),
                            contentDescription = null,
                            tint = OnSurface
                        )
                    }
                }
            }

            portalState.overlays.values.forEach { overlayContent ->
                overlayContent()
            }
        }
    }
}

@Composable
private fun FloatingNavigationBar(
    isLandscape: Boolean,
    currentKey: NavKey,
    onNavigate: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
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
                TOP_LEVEL_NAV_ITEMS.forEach { (navKey, navItem) ->
                    FloatingNavItemButton(
                        selected = navKey == currentKey,
                        selectIconId = navItem.selectIconId,
                        unSelectIconId = navItem.unSelectIconId,
                        contentDescription = stringResource(navItem.iconTextId),
                        onClick = { onNavigate(navKey) }
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TOP_LEVEL_NAV_ITEMS.forEach { (navKey, navItem) ->
                    FloatingNavItemButton(
                        selected = navKey == currentKey,
                        selectIconId = navItem.selectIconId,
                        unSelectIconId = navItem.unSelectIconId,
                        contentDescription = stringResource(navItem.iconTextId),
                        onClick = { onNavigate(navKey) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingNavItemButton(
    selected: Boolean,
    selectIconId: Int,
    unSelectIconId: Int,
    contentDescription: String,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) Black else Color.Transparent,
        label = "nav_item_bg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) White else OnSurface,
        label = "nav_item_tint"
    )

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(if (selected) selectIconId else unSelectIconId),
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )
    }
}

@PreviewScreenSizes
@Composable
private fun Preview() {
    MainScreen()
}
