package com.junko.junkodaily.feature.setting

class SettingContract {
    data class UiState(
        val isProcessing: Boolean = false,
        val dynamicColorEnabled: Boolean = false,
        val singleEventOptionEnabled: Boolean = false,
        val soundEffectsDisabled: Boolean = false,
        val vibrationDisabled: Boolean = false,
        val noteImageDefaultExpanded: Boolean = false,
    )

    sealed interface Intent {
        data class ImportData(val json: String) : Intent
        data class SetDynamicColor(val enabled: Boolean) : Intent
        data class SetSingleEventOption(val enabled: Boolean) : Intent
        data class SetSoundEffectsDisabled(val disabled: Boolean) : Intent
        data class SetVibrationDisabled(val disabled: Boolean) : Intent
        data class SetNoteImageDefaultExpanded(val expanded: Boolean) : Intent
    }
}
