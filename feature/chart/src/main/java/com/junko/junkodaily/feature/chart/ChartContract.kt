package com.junko.junkodaily.feature.chart

import com.junko.junkodaily.core.model.RoutineCardsAndLogs
import com.junko.junkodaily.core.model.RoutineDailyLog
import com.junko.junkodaily.core.model.UserUsageData

class ChartContract {
    data class UiState(
        val cardsAndLogs: List<RoutineCardsAndLogs> = listOf(),
        val usageData: UserUsageData = UserUsageData(),
        val isLoading: Boolean = false
    )

    sealed interface Intent {
        data class DeleteCardById(val cardId: Long) : Intent
        data class UpdateCheckInTime(
            val log: RoutineDailyLog,
            val hour: Int,
            val minute: Int,
        ) : Intent
        data object DismissYearChartHint : Intent
        data object DismissReturnFromYearChartHint : Intent
        data object DismissReturnFromMonthChartHint : Intent
        data class SetChartSingleColumn(val singleColumn: Boolean) : Intent
    }
}
