package com.junko.junkodaily.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import com.junko.junkodaily.core.common.LocalHapticFeedbackEnabled
import com.junko.junkodaily.core.common.LocalNoteImageDefaultExpanded
import com.junko.junkodaily.core.common.LocalSoundEffectsEnabled
import com.junko.junkodaily.core.designsystem.theme.AppTheme
import com.junko.junkodaily.main.MainScreen
import com.junko.junkodaily.main.MainViewModel

@Composable
fun AppScreen(
    splashScreen: SplashScreen,
    viewModel: MainViewModel = hiltViewModel()
) {
    val usage by viewModel.usageData.collectAsState()
    SideEffect {
        splashScreen.setKeepOnScreenCondition { usage == null }
    }
    val readyUsage = usage
    AppTheme(dynamicColor = readyUsage?.dynamicColorEnabled == true) {
        if (readyUsage != null) {
            CompositionLocalProvider(
                LocalSoundEffectsEnabled provides !readyUsage.soundEffectsDisabled,
                LocalHapticFeedbackEnabled provides !readyUsage.vibrationDisabled,
                LocalNoteImageDefaultExpanded provides readyUsage.noteImageDefaultExpanded,
            ) {
                MainScreen(
                    usageData = readyUsage,
                    onDismissChartNavHint = viewModel::dismissChartNavHint,
                    onDismissCalendarHint = viewModel::dismissCalendarHint
                )
            }
        }
    }
}