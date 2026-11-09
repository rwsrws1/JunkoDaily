package com.junko.junkodaily.core.data.api

import com.junko.junkodaily.core.model.CardVisibilityFilter
import com.junko.junkodaily.core.model.SingleEventKind
import com.junko.junkodaily.core.model.RoutineCard
import com.junko.junkodaily.core.model.RoutineCardWithLog
import com.junko.junkodaily.core.model.RoutineCardsAndLogs
import com.junko.junkodaily.core.model.RoutineDailyLog
import com.junko.junkodaily.core.model.UserUsageData
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface RoutineRepoApi {
    suspend fun insertCard(card: RoutineCard): Long
    suspend fun updateCard(card: RoutineCard)
    suspend fun reorderCards(orderedCardIds: List<Long>)
    fun getAllCards(): Flow<List<RoutineCard>>
    suspend fun deleteCardById(cardId: Long)
    suspend fun setCardHidden(cardId: Long, hidden: Boolean)
    suspend fun upsertDailyLog(log: RoutineDailyLog)
    suspend fun setTodoSettled(
        cardId: Long,
        date: LocalDate,
        settled: Boolean,
        noteText: String,
        noteImage: String,
    )
    suspend fun updateDailyLog(log: RoutineDailyLog)
    fun getCardsWithLogsByDate(date: LocalDate): Flow<List<RoutineCardWithLog>>
    fun getCardsAllDailyLog(cardId: Long): Flow<List<RoutineDailyLog>>
    suspend fun getDailyLog(cardId: Long, date: LocalDate): RoutineDailyLog?
    suspend fun deleteDailyLog(cardId: Long, date: LocalDate)
    fun getCardsWithLogs(): Flow<List<RoutineCardsAndLogs>>
    suspend fun exportCardsAndLogsToJson(): String
    suspend fun importCardsAndLogsFromJson(jsonString: String)
    fun getUserUsageData(): Flow<UserUsageData>
    suspend fun setHasAddedFirstCard(value: Boolean = true)
    suspend fun setHasClickedCardToCheckIn(value: Boolean = true)
    suspend fun setHasCompletedNote(value: Boolean = true)
    suspend fun setHasClickedChartButton(value: Boolean = true)
    suspend fun setHasClickedMonthCardForYearChart(value: Boolean = true)
    suspend fun setHasReturnedFromYearChart(value: Boolean = true)
    suspend fun setHasReturnedFromMonthChart(value: Boolean = true)
    suspend fun setHasClickedDateHeaderButton(value: Boolean = true)
    suspend fun setHasSwipedPreviousDate(value: Boolean = true)
    suspend fun setHasClickedBackupTitleButton(value: Boolean = true)
    suspend fun setHasLongPressedCard(value: Boolean = true)
    suspend fun setHasDismissedCardMenu(value: Boolean = true)
    suspend fun setHasClickedCalendarButton(value: Boolean = true)
    suspend fun setLastSelectedCardImage(value: String)
    suspend fun setLastSelectedCardName(value: String)
    suspend fun setSingleEventOptionEnabled(value: Boolean)
    suspend fun setSingleEventKind(value: SingleEventKind)
    suspend fun setDynamicColorEnabled(value: Boolean)
    suspend fun setChartSingleColumn(value: Boolean)
    suspend fun setSoundEffectsDisabled(value: Boolean)
    suspend fun setVibrationDisabled(value: Boolean)
    suspend fun setNoteImageDefaultExpanded(value: Boolean)
    suspend fun setCardVisibilityFilter(value: CardVisibilityFilter)
    suspend fun setCardMenuGuideCompleted()
}
