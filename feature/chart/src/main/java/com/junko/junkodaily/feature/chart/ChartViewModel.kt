package com.junko.junkodaily.feature.chart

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
class ChartViewModel @Inject constructor(
    private val repo: RoutineRepoApi,
) : ViewModel() {
    val uiState: StateFlow<ChartContract.UiState> = combine(
        repo.getCardsWithLogs(),
        repo.getUserUsageData()
    ) { cardsAndLogs, usageData ->
        ChartContract.UiState(
            isLoading = false,
            cardsAndLogs = cardsAndLogs.filter {
                it.card.singleEventDate == null &&
                    it.card.todoDate == null &&
                    usageData.cardVisibilityFilter.matches(it.card.hidden)
            },
            usageData = usageData
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = ChartContract.UiState(isLoading = true)
        )

    fun handleIntent(intent: ChartContract.Intent) {
        when (intent) {
            is ChartContract.Intent.DeleteCardById -> {
                viewModelScope.launch {
                    repo.deleteCardById(intent.cardId)
                }
            }

            is ChartContract.Intent.UpdateCheckInTime -> {
                viewModelScope.launch {
                    val updated = intent.log.withCompletedTime(intent.hour, intent.minute)
                        ?: return@launch
                    repo.updateDailyLog(updated)
                }
            }

            ChartContract.Intent.DismissYearChartHint -> {
                viewModelScope.launch {
                    repo.setHasClickedMonthCardForYearChart(true)
                }
            }

            ChartContract.Intent.DismissReturnFromYearChartHint -> {
                viewModelScope.launch {
                    repo.setHasReturnedFromYearChart(true)
                    repo.setHasReturnedFromMonthChart(true)
                }
            }

            ChartContract.Intent.DismissReturnFromMonthChartHint -> {
                viewModelScope.launch {
                    repo.setHasReturnedFromMonthChart(true)
                }
            }

            is ChartContract.Intent.SetChartSingleColumn -> {
                viewModelScope.launch {
                    repo.setChartSingleColumn(intent.singleColumn)
                }
            }
        }
    }
}
