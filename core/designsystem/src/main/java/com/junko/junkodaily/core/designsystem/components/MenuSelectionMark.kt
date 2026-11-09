package com.junko.junkodaily.core.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.junko.junkodaily.core.designsystem.icons.AppIcons
import kotlinx.coroutines.delay

private const val MenuSelectionMarkDurationMillis = 200

private val MenuSelectionMarkSpec = tween<Float>(
    durationMillis = MenuSelectionMarkDurationMillis,
    easing = FastOutSlowInEasing,
)

/**
 * Waits until [MenuSelectionMark] finishes its enter or exit scale.
 * Keep the menu open for this long so the mark is visible while the selection changes.
 */
suspend fun awaitMenuSelectionMark() {
    delay(MenuSelectionMarkDurationMillis.toLong())
}

@Composable
fun MenuSelectionMark(
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.size(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = selected,
            enter = scaleIn(
                animationSpec = MenuSelectionMarkSpec,
                initialScale = 0f,
                transformOrigin = TransformOrigin.Center,
            ),
            exit = scaleOut(
                animationSpec = MenuSelectionMarkSpec,
                targetScale = 0f,
                transformOrigin = TransformOrigin.Center,
            ),
        ) {
            Icon(
                painter = painterResource(AppIcons.check),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
