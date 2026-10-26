package com.junko.junkodaily.feature.chart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.junko.junkodaily.core.data.api.RoutineRepoApi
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
            cardsAndLogs = cardsAndLogs,
            usageData = usageData
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ChartContract.UiState(isLoading = true)
        )

    suspend fun exportData(): String = repo.exportCardsAndLogsToJson()

    suspend fun importData(jsonString: String) = repo.importCardsAndLogsFromJson(jsonString)

    fun handleIntent(intent: ChartContract.Intent) {
        when (intent) {
            is ChartContract.Intent.DeleteCardById -> {
                viewModelScope.launch {
                    repo.deleteCardById(intent.cardId)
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
                }
            }

            ChartContract.Intent.DismissReturnFromMonthChartHint -> {
                viewModelScope.launch {
                    repo.setHasReturnedFromMonthChart(true)
                }
            }
        }
    }
}
