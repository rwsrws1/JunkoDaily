package com.junko.junkodaily.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.junko.junkodaily.core.model.CardVisibilityFilter
import com.junko.junkodaily.core.model.SingleEventKind
import com.junko.junkodaily.core.model.UserUsageData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserUsageDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val HAS_ADDED_FIRST_CARD = booleanPreferencesKey("has_added_first_card")
        val HAS_CLICKED_CARD_TO_CHECK_IN = booleanPreferencesKey("has_clicked_card_to_check_in")
        val HAS_COMPLETED_NOTE = booleanPreferencesKey("has_completed_note")
        val HAS_CLICKED_CHART_BUTTON = booleanPreferencesKey("has_clicked_chart_button")
        val HAS_CLICKED_MONTH_CARD_FOR_YEAR_CHART = booleanPreferencesKey("has_clicked_month_card_for_year_chart")
        val HAS_RETURNED_FROM_YEAR_CHART = booleanPreferencesKey("has_returned_from_year_chart")
        val HAS_RETURNED_FROM_MONTH_CHART = booleanPreferencesKey("has_returned_from_month_chart")
        val HAS_CLICKED_DATE_HEADER_BUTTON = booleanPreferencesKey("has_clicked_date_header_button")
        val HAS_SWIPED_PREVIOUS_DATE = booleanPreferencesKey("has_swiped_previous_date")
        val HAS_CLICKED_BACKUP_TITLE_BUTTON = booleanPreferencesKey("has_clicked_backup_title_button")
        val HAS_LONG_PRESSED_CARD = booleanPreferencesKey("has_long_pressed_card")
        val HAS_DISMISSED_CARD_MENU = booleanPreferencesKey("has_dismissed_card_menu")
        val HAS_CLICKED_CALENDAR_BUTTON = booleanPreferencesKey("has_clicked_calendar_button")
        val LAST_SELECTED_CARD_IMAGE = stringPreferencesKey("last_selected_card_image")
        val LAST_SELECTED_CARD_NAME = stringPreferencesKey("last_selected_card_name")
        val SINGLE_EVENT_OPTION_ENABLED = booleanPreferencesKey("single_event_option_enabled")
        val SINGLE_EVENT_KIND = stringPreferencesKey("single_event_kind")
        val DYNAMIC_COLOR_ENABLED = booleanPreferencesKey("dynamic_color_enabled")
        val CHART_SINGLE_COLUMN = booleanPreferencesKey("chart_single_column")
        val SOUND_EFFECTS_DISABLED = booleanPreferencesKey("sound_effects_disabled")
        val VIBRATION_DISABLED = booleanPreferencesKey("vibration_disabled")
        val NOTE_IMAGE_DEFAULT_EXPANDED = booleanPreferencesKey("note_image_default_expanded")
        val CARD_VISIBILITY_FILTER = stringPreferencesKey("card_visibility_filter")
    }

    val userUsageData: Flow<UserUsageData> = dataStore.data.map { preferences ->
        UserUsageData(
            hasAddedFirstCard = preferences[Keys.HAS_ADDED_FIRST_CARD] ?: false,
            hasClickedCardToCheckIn = preferences[Keys.HAS_CLICKED_CARD_TO_CHECK_IN] ?: false,
            hasCompletedNote = preferences[Keys.HAS_COMPLETED_NOTE] ?: false,
            hasClickedChartButton = preferences[Keys.HAS_CLICKED_CHART_BUTTON] ?: false,
            hasClickedMonthCardForYearChart = preferences[Keys.HAS_CLICKED_MONTH_CARD_FOR_YEAR_CHART] ?: false,
            hasReturnedFromYearChart = preferences[Keys.HAS_RETURNED_FROM_YEAR_CHART] ?: false,
            hasReturnedFromMonthChart = preferences[Keys.HAS_RETURNED_FROM_MONTH_CHART] ?: false,
            hasClickedDateHeaderButton = preferences[Keys.HAS_CLICKED_DATE_HEADER_BUTTON] ?: false,
            hasSwipedPreviousDate = preferences[Keys.HAS_SWIPED_PREVIOUS_DATE] ?: false,
            hasClickedBackupTitleButton = preferences[Keys.HAS_CLICKED_BACKUP_TITLE_BUTTON] ?: false,
            hasLongPressedCard = preferences[Keys.HAS_LONG_PRESSED_CARD] ?: false,
            hasDismissedCardMenu = preferences[Keys.HAS_DISMISSED_CARD_MENU] ?: false,
            hasClickedCalendarButton = preferences[Keys.HAS_CLICKED_CALENDAR_BUTTON] ?: false,
            lastSelectedCardImage = preferences[Keys.LAST_SELECTED_CARD_IMAGE].orEmpty(),
            lastSelectedCardName = preferences[Keys.LAST_SELECTED_CARD_NAME].orEmpty(),
            singleEventOptionEnabled = preferences[Keys.SINGLE_EVENT_OPTION_ENABLED] ?: false,
            singleEventKind = SingleEventKind.fromStorage(preferences[Keys.SINGLE_EVENT_KIND]),
            dynamicColorEnabled = preferences[Keys.DYNAMIC_COLOR_ENABLED] ?: false,
            chartSingleColumn = preferences[Keys.CHART_SINGLE_COLUMN] ?: true,
            soundEffectsDisabled = preferences[Keys.SOUND_EFFECTS_DISABLED] ?: false,
            vibrationDisabled = preferences[Keys.VIBRATION_DISABLED] ?: false,
            noteImageDefaultExpanded = preferences[Keys.NOTE_IMAGE_DEFAULT_EXPANDED] ?: false,
            cardVisibilityFilter = CardVisibilityFilter.fromStorage(preferences[Keys.CARD_VISIBILITY_FILTER]),
        )
    }

    suspend fun setHasAddedFirstCard(value: Boolean = true) {
        dataStore.edit { it[Keys.HAS_ADDED_FIRST_CARD] = value }
    }

    suspend fun setHasClickedCardToCheckIn(value: Boolean = true) {
        dataStore.edit { it[Keys.HAS_CLICKED_CARD_TO_CHECK_IN] = value }
    }

    suspend fun setHasCompletedNote(value: Boolean = true) {
        dataStore.edit { it[Keys.HAS_COMPLETED_NOTE] = value }
    }

    suspend fun setHasClickedChartButton(value: Boolean = true) {
        dataStore.edit { it[Keys.HAS_CLICKED_CHART_BUTTON] = value }
    }

    suspend fun setHasClickedMonthCardForYearChart(value: Boolean = true) {
        dataStore.edit { it[Keys.HAS_CLICKED_MONTH_CARD_FOR_YEAR_CHART] = value }
    }

    suspend fun setHasReturnedFromYearChart(value: Boolean = true) {
        dataStore.edit { it[Keys.HAS_RETURNED_FROM_YEAR_CHART] = value }
    }

    suspend fun setHasReturnedFromMonthChart(value: Boolean = true) {
        dataStore.edit { it[Keys.HAS_RETURNED_FROM_MONTH_CHART] = value }
    }

    suspend fun setHasClickedDateHeaderButton(value: Boolean = true) {
        dataStore.edit { it[Keys.HAS_CLICKED_DATE_HEADER_BUTTON] = value }
    }

    suspend fun setHasSwipedPreviousDate(value: Boolean = true) {
        dataStore.edit { it[Keys.HAS_SWIPED_PREVIOUS_DATE] = value }
    }

    suspend fun setHasClickedBackupTitleButton(value: Boolean = true) {
        dataStore.edit { it[Keys.HAS_CLICKED_BACKUP_TITLE_BUTTON] = value }
    }

    suspend fun setHasLongPressedCard(value: Boolean = true) {
        dataStore.edit { it[Keys.HAS_LONG_PRESSED_CARD] = value }
    }

    suspend fun setHasDismissedCardMenu(value: Boolean = true) {
        dataStore.edit { it[Keys.HAS_DISMISSED_CARD_MENU] = value }
    }

    suspend fun setHasClickedCalendarButton(value: Boolean = true) {
        dataStore.edit { it[Keys.HAS_CLICKED_CALENDAR_BUTTON] = value }
    }

    suspend fun setLastSelectedCardImage(value: String) {
        dataStore.edit { it[Keys.LAST_SELECTED_CARD_IMAGE] = value }
    }

    suspend fun setLastSelectedCardName(value: String) {
        dataStore.edit { it[Keys.LAST_SELECTED_CARD_NAME] = value }
    }

    suspend fun setSingleEventOptionEnabled(value: Boolean) {
        dataStore.edit { it[Keys.SINGLE_EVENT_OPTION_ENABLED] = value }
    }

    suspend fun setSingleEventKind(value: SingleEventKind) {
        dataStore.edit { it[Keys.SINGLE_EVENT_KIND] = value.storageValue }
    }

    suspend fun setDynamicColorEnabled(value: Boolean) {
        dataStore.edit { it[Keys.DYNAMIC_COLOR_ENABLED] = value }
    }

    suspend fun setChartSingleColumn(value: Boolean) {
        dataStore.edit { it[Keys.CHART_SINGLE_COLUMN] = value }
    }

    suspend fun setSoundEffectsDisabled(value: Boolean) {
        dataStore.edit { it[Keys.SOUND_EFFECTS_DISABLED] = value }
    }

    suspend fun setVibrationDisabled(value: Boolean) {
        dataStore.edit { it[Keys.VIBRATION_DISABLED] = value }
    }

    suspend fun setNoteImageDefaultExpanded(value: Boolean) {
        dataStore.edit { it[Keys.NOTE_IMAGE_DEFAULT_EXPANDED] = value }
    }

    suspend fun setCardVisibilityFilter(value: CardVisibilityFilter) {
        dataStore.edit { it[Keys.CARD_VISIBILITY_FILTER] = value.storageValue }
    }

    suspend fun setCardMenuGuideCompleted() {
        dataStore.edit {
            it[Keys.HAS_LONG_PRESSED_CARD] = true
            it[Keys.HAS_DISMISSED_CARD_MENU] = true
        }
    }
}
