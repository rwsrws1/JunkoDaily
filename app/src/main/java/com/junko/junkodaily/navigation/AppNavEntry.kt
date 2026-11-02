package com.junko.junkodaily.navigation

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.junko.junkodaily.core.navigation.Navigator
import com.junko.junkodaily.feature.calendar.CalendarViewModelScreen
import com.junko.junkodaily.feature.chart.ChartViewModelScreen
import com.junko.junkodaily.feature.routine.RoutineViewModelScreen
import com.junko.junkodaily.feature.setting.SettingViewModelScreen

fun EntryProviderScope<NavKey>.routineEntry(navigator: Navigator) {
    entry<RoutineKey> {
        RoutineViewModelScreen(
            viewModel = hiltViewModel(),
            naviToChartScreen = {
                navigator.navigate(ChartKey)
            },
            naviToSettingScreen = {
                navigator.navigate(SettingKey)
            }
        )
    }
}

fun EntryProviderScope<NavKey>.chartEntry(navigator: Navigator) {
    entry<ChartKey> {
        ChartViewModelScreen(
            viewModel = hiltViewModel(),
            goBack = {
                navigator.goBack()
            },
            naviToSettingScreen = {
                navigator.navigate(SettingKey)
            }
        )
    }
}

fun EntryProviderScope<NavKey>.calendarEntry(navigator: Navigator) {
    entry<CalendarKey> {
        CalendarViewModelScreen(
            viewModel = hiltViewModel(),
            naviToSettingScreen = {
                navigator.navigate(SettingKey)
            }
        )
    }
}

fun EntryProviderScope<NavKey>.settingEntry(navigator: Navigator) {
    entry<SettingKey> {
        SettingViewModelScreen(
            viewModel = hiltViewModel(),
            goBack = {
                navigator.goBack()
            }
        )
    }
}
