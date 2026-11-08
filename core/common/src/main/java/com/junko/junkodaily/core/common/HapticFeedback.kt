package com.junko.junkodaily.core.common

import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode

/**
 * A short touch click, matching the routine check-in haptic.
 * No-ops in previews and on devices without a vibrator.
 */
@Composable
fun rememberClickHaptic(): () -> Unit {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val hapticEnabledState = rememberUpdatedState(LocalHapticFeedbackEnabled.current)
    return remember(context, isPreview) {
        if (isPreview) {
            return@remember {}
        }
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.applicationContext
                .getSystemService(VibratorManager::class.java)
                ?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.applicationContext.getSystemService(Vibrator::class.java)
        }
        if (vibrator == null || !vibrator.hasVibrator()) {
            return@remember {}
        }
        val effect = if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_CLICK)
        ) {
            VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1f)
                .compose()
        } else {
            val amplitude = if (vibrator.hasAmplitudeControl()) {
                200
            } else {
                VibrationEffect.DEFAULT_AMPLITUDE
            }
            VibrationEffect.createOneShot(40, amplitude)
        }
        return@remember {
            if (!hapticEnabledState.value) return@remember
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                vibrator.vibrate(
                    effect,
                    VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(effect)
            }
        }
    }
}
