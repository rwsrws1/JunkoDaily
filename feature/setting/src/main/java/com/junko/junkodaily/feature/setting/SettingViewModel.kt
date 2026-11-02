package com.junko.junkodaily.feature.setting

import androidx.lifecycle.ViewModel
import com.junko.junkodaily.core.data.api.RoutineRepoApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor(
    private val repo: RoutineRepoApi,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingContract.UiState())
    val uiState: StateFlow<SettingContract.UiState> = _uiState.asStateFlow()

    suspend fun exportData(): String = withProcessing {
        repo.exportCardsAndLogsToJson()
    }

    suspend fun handleIntent(intent: SettingContract.Intent) {
        when (intent) {
            is SettingContract.Intent.ImportData -> withProcessing {
                repo.importCardsAndLogsFromJson(intent.json)
            }
        }
    }

    private suspend fun <T> withProcessing(block: suspend () -> T): T {
        _uiState.update { it.copy(isProcessing = true) }
        return try {
            block()
        } finally {
            _uiState.update { it.copy(isProcessing = false) }
        }
    }
}
