package com.junko.junkodaily.feature.setting

class SettingContract {
    data class UiState(
        val isProcessing: Boolean = false
    )

    sealed interface Intent {
        data class ImportData(val json: String) : Intent
    }
}
