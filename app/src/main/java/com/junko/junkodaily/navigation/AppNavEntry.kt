package com.junko.junkodaily.navigation

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.junko.junkodaily.core.navigation.Navigator
import com.junko.junkodaily.feature.calendar.CalendarScreen
import com.junko.junkodaily.feature.chart.ChartViewModelScreen
import com.junko.junkodaily.feature.routine.RoutineViewModelScreen

const val NAV_INDEX_KEY = "nav_index"

fun EntryProviderScope<NavKey>.routineEntry(navigator: Navigator) {
    entry<RoutineKey>(
        metadata = mapOf(NAV_INDEX_KEY to 0)
    ) {
        RoutineViewModelScreen(
            viewModel = hiltViewModel(),
            naviToChartScreen = {
                navigator.navigate(ChartKey)
            }
        )
    }
}

fun EntryProviderScope<NavKey>.chartEntry(navigator: Navigator) {
    entry<ChartKey>(
        metadata = mapOf(NAV_INDEX_KEY to 1)
    ) {
        ChartViewModelScreen(
            viewModel = hiltViewModel(),
            goBack = {
                navigator.goBack()
            }
        )
    }
}

fun EntryProviderScope<NavKey>.calendarEntry() {
    entry<CalendarKey>(
        metadata = mapOf(NAV_INDEX_KEY to 2)
    ) {
        CalendarScreen()
    }
}
