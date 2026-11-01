package com.junko.junkodaily.core.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue

class OverlayPortalState {
    val overlays = mutableStateMapOf<Any, @Composable () -> Unit>()
}

val LocalOverlayPortalState = compositionLocalOf<OverlayPortalState?> { null }

class RoutineFabState {
    var isVisible by mutableStateOf(true)
    var onClick by mutableStateOf({})
    var isChartVisible by mutableStateOf(false)
    var onChartClick by mutableStateOf({})
}

val LocalRoutineFabState = compositionLocalOf<RoutineFabState?> { null }

@Composable
fun PortalOverlay(
    key: Any,
    content: @Composable () -> Unit
) {
    val portalState = LocalOverlayPortalState.current
    val currentContent by rememberUpdatedState(content)
    if (portalState != null) {
        DisposableEffect(portalState, key) {
            portalState.overlays[key] = { currentContent() }
            onDispose {
                portalState.overlays.remove(key)
            }
        }
    } else {
        content()
    }
}
