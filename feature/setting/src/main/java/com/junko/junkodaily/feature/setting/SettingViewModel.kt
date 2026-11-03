package com.junko.junkodaily.feature.setting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.junko.junkodaily.core.data.api.RoutineRepoApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor(
    private val repo: RoutineRepoApi,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingContract.UiState())
    val uiState: StateFlow<SettingContract.UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.getUserUsageData().collect { usage ->
                _uiState.update { it.copy(singleEventOptionEnabled = usage.singleEventOptionEnabled) }
            }
        }
    }

    suspend fun exportData(): String = withProcessing {
        repo.exportCardsAndLogsToJson()
    }

    fun setSingleEventOption(enabled: Boolean) {
        viewModelScope.launch {
            handleIntent(SettingContract.Intent.SetSingleEventOption(enabled))
        }
    }

    suspend fun handleIntent(intent: SettingContract.Intent) {
        when (intent) {
            is SettingContract.Intent.ImportData -> withProcessing {
                repo.importCardsAndLogsFromJson(intent.json)
            }

            is SettingContract.Intent.SetSingleEventOption -> {
                _uiState.update { it.copy(singleEventOptionEnabled = intent.enabled) }
                repo.setSingleEventOptionEnabled(intent.enabled)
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
