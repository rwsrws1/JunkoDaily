package com.junko.junkodaily.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import com.junko.junkodaily.core.designsystem.icons.AppIcons
import kotlinx.coroutines.launch

private val SettingsIconSpinSpec = tween<Float>(
    durationMillis = 450,
    easing = FastOutSlowInEasing
)

@Composable
fun SettingsIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var spun by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (spun) 1f else 0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (spun) {
            spun = false
            progress.animateTo(0f, SettingsIconSpinSpec)
        }
    }

    val rotationDegrees = progress.value * 360f
    IconButton(
        onClick = {
            if (progress.isRunning) return@IconButton
            scope.launch {
                var navigated = false
                progress.animateTo(1f, SettingsIconSpinSpec) {
                    if (!navigated && value >= 0.5f) {
                        navigated = true
                        spun = true
                        onClick()
                    }
                }
                if (!navigated) {
                    spun = true
                    onClick()
                }
            }
        },
        modifier = modifier
    ) {
        Icon(
            painter = painterResource(AppIcons.settings),
            contentDescription = null,
            modifier = Modifier.graphicsLayer { rotationZ = rotationDegrees }
        )
    }
}
