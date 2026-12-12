package com.junko.junkodaily.navigation

import androidx.annotation.StringRes
import com.junko.junkodaily.core.designsystem.R
import com.junko.junkodaily.core.designsystem.icons.AppIcons

data class TopLevelNavItem(
    val selectIconId: Int,
    val unSelectIconId: Int,
    @StringRes val iconTextId: Int,
    @StringRes val titleTextId: Int,
)

val ROUTINE = TopLevelNavItem(
    selectIconId = AppIcons.routineFilled,
    unSelectIconId = AppIcons.routine,
    iconTextId = R.string.routine,
    titleTextId = R.string.routine,
)

val CHART = TopLevelNavItem(
    selectIconId = AppIcons.chartFilled,
    unSelectIconId = AppIcons.chart,
    iconTextId = R.string.chart,
    titleTextId = R.string.chart,
)

val CALENDAR = TopLevelNavItem(
    selectIconId = AppIcons.calendarFilled,
    unSelectIconId = AppIcons.calendar,
    iconTextId = R.string.calendar,
    titleTextId = R.string.calendar,
)

val TOP_LEVEL_NAV_ITEMS = mapOf(
    RoutineKey to ROUTINE,
    ChartKey to CHART,
    CalendarKey to CALENDAR
)
