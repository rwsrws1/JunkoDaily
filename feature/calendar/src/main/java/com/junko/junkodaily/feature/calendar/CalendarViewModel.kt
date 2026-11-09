package com.junko.junkodaily.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.junko.junkodaily.core.data.api.RoutineRepoApi
import com.junko.junkodaily.core.model.withCompletedTime
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val repo: RoutineRepoApi,
) : ViewModel() {
    val uiState: StateFlow<CalendarContract.UiState> = combine(
        repo.getCardsWithLogs(),
        repo.getUserUsageData()
    ) { cardsAndLogs, usageData ->
        CalendarContract.UiState(
            isLoading = false,
            cardsAndLogs = cardsAndLogs.filter {
                usageData.cardVisibilityFilter.matches(it.card.hidden)
            },
            usageData = usageData
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = CalendarContract.UiState(isLoading = true)
        )

    fun handleIntent(intent: CalendarContract.Intent) {
        when (intent) {
            is CalendarContract.Intent.DeleteCardById -> {
                viewModelScope.launch {
                    repo.deleteCardById(intent.cardId)
                }
            }

            is CalendarContract.Intent.UpdateCheckInTime -> {
                viewModelScope.launch {
                    val updated = intent.log.withCompletedTime(intent.hour, intent.minute)
                        ?: return@launch
                    repo.updateDailyLog(updated)
                }
            }
        }
    }
}
