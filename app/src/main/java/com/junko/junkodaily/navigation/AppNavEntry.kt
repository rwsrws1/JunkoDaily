package com.junko.junkodaily.navigation

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.junko.junkodaily.core.navigation.Navigator
import com.junko.junkodaily.feature.calendar.CalendarViewModelScreen
import com.junko.junkodaily.feature.chart.ChartViewModelScreen
import com.junko.junkodaily.feature.routine.RoutineViewModelScreen

fun EntryProviderScope<NavKey>.routineEntry(navigator: Navigator) {
    entry<RoutineKey> {
        RoutineViewModelScreen(
            viewModel = hiltViewModel(),
            naviToChartScreen = {
                navigator.navigate(ChartKey)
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
            }
        )
    }
}

fun EntryProviderScope<NavKey>.calendarEntry() {
    entry<CalendarKey> {
        CalendarViewModelScreen(
            viewModel = hiltViewModel()
        )
    }
}
