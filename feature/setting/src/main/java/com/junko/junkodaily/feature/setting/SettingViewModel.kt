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
                _uiState.update {
                    it.copy(
                        dynamicColorEnabled = usage.dynamicColorEnabled,
                        singleEventOptionEnabled = usage.singleEventOptionEnabled,
                        soundEffectsDisabled = usage.soundEffectsDisabled,
                        vibrationDisabled = usage.vibrationDisabled,
                        noteImageDefaultExpanded = usage.noteImageDefaultExpanded,
                    )
                }
            }
        }
    }

    suspend fun exportData(): String = withProcessing {
        repo.exportCardsAndLogsToJson()
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            handleIntent(SettingContract.Intent.SetDynamicColor(enabled))
        }
    }

    fun setSingleEventOption(enabled: Boolean) {
        viewModelScope.launch {
            handleIntent(SettingContract.Intent.SetSingleEventOption(enabled))
        }
    }

    fun setSoundEffectsDisabled(disabled: Boolean) {
        viewModelScope.launch {
            handleIntent(SettingContract.Intent.SetSoundEffectsDisabled(disabled))
        }
    }

    fun setVibrationDisabled(disabled: Boolean) {
        viewModelScope.launch {
            handleIntent(SettingContract.Intent.SetVibrationDisabled(disabled))
        }
    }

    fun setNoteImageDefaultExpanded(expanded: Boolean) {
        viewModelScope.launch {
            handleIntent(SettingContract.Intent.SetNoteImageDefaultExpanded(expanded))
        }
    }

    suspend fun handleIntent(intent: SettingContract.Intent) {
        when (intent) {
            is SettingContract.Intent.ImportData -> withProcessing {
                repo.importCardsAndLogsFromJson(intent.json)
            }

            is SettingContract.Intent.SetDynamicColor -> {
                _uiState.update { it.copy(dynamicColorEnabled = intent.enabled) }
                repo.setDynamicColorEnabled(intent.enabled)
            }

            is SettingContract.Intent.SetSingleEventOption -> {
                _uiState.update { it.copy(singleEventOptionEnabled = intent.enabled) }
                repo.setSingleEventOptionEnabled(intent.enabled)
            }

            is SettingContract.Intent.SetSoundEffectsDisabled -> {
                _uiState.update { it.copy(soundEffectsDisabled = intent.disabled) }
                repo.setSoundEffectsDisabled(intent.disabled)
            }

            is SettingContract.Intent.SetVibrationDisabled -> {
                _uiState.update { it.copy(vibrationDisabled = intent.disabled) }
                repo.setVibrationDisabled(intent.disabled)
            }

            is SettingContract.Intent.SetNoteImageDefaultExpanded -> {
                _uiState.update { it.copy(noteImageDefaultExpanded = intent.expanded) }
                repo.setNoteImageDefaultExpanded(intent.expanded)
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
