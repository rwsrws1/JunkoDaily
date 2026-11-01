package com.junko.junkodaily.core.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.rememberUpdatedState

class OverlayPortalState {
    val overlays = mutableStateMapOf<Any, @Composable () -> Unit>()
}

val LocalOverlayPortalState = compositionLocalOf<OverlayPortalState?> { null }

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
