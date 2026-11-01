package com.junko.junkodaily.feature.calendar

import com.junko.junkodaily.core.model.RoutineCardsAndLogs
import com.junko.junkodaily.core.model.UserUsageData

class CalendarContract {
    data class UiState(
        val cardsAndLogs: List<RoutineCardsAndLogs> = listOf(),
        val usageData: UserUsageData = UserUsageData(),
        val isLoading: Boolean = false
    )

    sealed interface Intent {
        data class DeleteCardById(val cardId: Long) : Intent
    }
}
