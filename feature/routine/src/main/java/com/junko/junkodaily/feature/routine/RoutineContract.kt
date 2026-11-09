package com.junko.junkodaily.feature.routine

import com.junko.junkodaily.core.model.CardVisibilityFilter
import com.junko.junkodaily.core.model.RoutineDailyLog
import com.junko.junkodaily.core.model.SingleEventKind
import com.junko.junkodaily.core.model.RoutineCardWithLog
import com.junko.junkodaily.core.model.UserUsageData
import java.time.Instant
import java.time.LocalDate

class RoutineContract {
    data class UiState(
        val selectedDate: LocalDate = LocalDate.now(),
        val cardWithLogsMap: Map<LocalDate, List<RoutineCardWithLog>> = emptyMap(),
        val usageData: UserUsageData = UserUsageData(),
        val isLoading: Boolean = false
    )

    sealed interface Intent {
        data class SelectDate(val date: LocalDate) : Intent
        data class InsertCard(
            val cardText: String = "",
            val cardColor: Long = 0XFFFFFFFF,
            val cardImage: String = "",
            val cardShape: String = ""
        ) : Intent
        data class InsertSingleEventCard(
            val cardText: String,
            val cardColor: Long,
            val cardImage: String,
            val cardShape: String,
            val recordDate: LocalDate,
            val noteText: String,
            val noteImage: String,
            val todoDate: LocalDate? = null,
        ) : Intent
        data class UpdateCard(
            val cardId: Long,
            val cardText: String = "",
            val cardColor: Long = 0XFFFFFFFF,
            val cardImage: String = "",
            val cardShape: String = "",
            val singleEventDate: LocalDate? = null,
            val hidden: Boolean = false,
            val todoSettledDate: LocalDate? = null,
            val todoDate: LocalDate? = null,
        ) : Intent
        data class SetTodoSettled(
            val cardId: Long,
            val recordDate: LocalDate,
            val settled: Boolean,
            val noteText: String,
            val noteImage: String,
        ) : Intent
        data class DeleteCardById(val cardId: Long) : Intent
        data class ReorderCards(val orderedCardIds: List<Long>) : Intent
        data class SetCardHidden(val cardId: Long, val hidden: Boolean) : Intent
        data class SetCardVisibilityFilter(val filter: CardVisibilityFilter) : Intent
        data class UpsertDailyLog(
            val cardId: Long = 0,
            val recordDate: LocalDate,
            val isCompleted: Boolean = false,
            val completedAt: Instant,
            val noteText: String = "",
            val noteImage: String = "",
        ) : Intent
        data class UpdateEventTime(
            val log: RoutineDailyLog,
            val hour: Int,
            val minute: Int,
        ) : Intent
        data object DismissCheckInCardHint : Intent
        data object DismissNoteHint : Intent
        data object DismissCardMenuHint : Intent
        data object DismissChartButtonHint : Intent
        data object DismissBackupTitleHint : Intent
        data object DismissDateHeaderHint : Intent
        data object DismissSwipeDateHint : Intent
        data object DismissLongPressCardHint : Intent
        data class RememberCardImage(val cardImage: String) : Intent
        data class RememberCardName(val cardName: String) : Intent
        data class RememberSingleEventKind(val kind: SingleEventKind) : Intent
    }
}
