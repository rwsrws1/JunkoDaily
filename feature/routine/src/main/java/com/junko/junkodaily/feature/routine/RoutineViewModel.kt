package com.junko.junkodaily.feature.routine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.junko.junkodaily.core.data.api.RoutineRepoApi
import com.junko.junkodaily.core.model.RoutineCard
import com.junko.junkodaily.core.model.RoutineDailyLog
import com.junko.junkodaily.core.model.SingleEventKind
import com.junko.junkodaily.core.model.withCompletedTime
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class RoutineViewModel @Inject constructor(
    private val repo: RoutineRepoApi
) : ViewModel() {
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val todoSettleMutex = Mutex()

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<RoutineContract.UiState> = _selectedDate
        .flatMapLatest { centerDate ->
            // 为了保证滑动流畅，同时监听：前一天、当天、后一天 的数据 Flow
            val prevDate = centerDate.minusDays(1)
            val nextDate = centerDate.plusDays(1)

            combine(
                repo.getCardsWithLogsByDate(prevDate),
                repo.getCardsWithLogsByDate(centerDate),
                repo.getCardsWithLogsByDate(nextDate),
                repo.getUserUsageData()
            ) { prevLogs, centerLogs, nextLogs, usageData ->
                // 将多天的数据聚合到一个 Map 中
                val mapData = mapOf(
                    prevDate to prevLogs,
                    centerDate to centerLogs,
                    nextDate to nextLogs
                )
                if (!usageData.hasAddedFirstCard && mapData.values.any { it.isNotEmpty() }) {
                    repo.setHasAddedFirstCard(true)
                }
                RoutineContract.UiState(
                    selectedDate = centerDate,
                    cardWithLogsMap = mapData,
                    usageData = usageData,
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = RoutineContract.UiState(isLoading = true)
        )

    fun handleIntent(intent: RoutineContract.Intent) {
        when (intent) {
            is RoutineContract.Intent.SelectDate -> {
                _selectedDate.value = intent.date
            }

            is RoutineContract.Intent.InsertCard -> {
                viewModelScope.launch {
                    repo.insertCard(
                        RoutineCard(
                            cardText = intent.cardText,
                            cardColor = intent.cardColor,
                            cardImage = intent.cardImage,
                            cardShape = intent.cardShape
                        )
                    )
                }
            }

            is RoutineContract.Intent.InsertSingleEventCard -> {
                viewModelScope.launch {
                    val isTodo = intent.todoDate != null
                    val storedDate = if (isTodo) LocalDate.now() else intent.recordDate
                    val cardId = repo.insertCard(
                        RoutineCard(
                            cardText = intent.cardText,
                            cardColor = intent.cardColor,
                            cardImage = intent.cardImage,
                            cardShape = intent.cardShape,
                            singleEventDate = if (isTodo) null else storedDate,
                            todoDate = if (isTodo) storedDate else null,
                        )
                    )
                    repo.upsertDailyLog(
                        RoutineDailyLog(
                            cardId = cardId,
                            recordDate = storedDate,
                            isCompleted = !isTodo,
                            completedAt = Instant.now(),
                            noteText = intent.noteText,
                            noteImage = intent.noteImage,
                        )
                    )
                    repo.setHasClickedCardToCheckIn(true)
                    repo.setHasCompletedNote(true)
                }
            }

            is RoutineContract.Intent.UpdateCard -> {
                viewModelScope.launch {
                    repo.updateCard(
                        RoutineCard(
                            id = intent.cardId,
                            cardText = intent.cardText,
                            cardColor = intent.cardColor,
                            cardImage = intent.cardImage,
                            cardShape = intent.cardShape,
                            singleEventDate = intent.singleEventDate,
                            hidden = intent.hidden,
                            todoSettledDate = intent.todoSettledDate,
                            todoDate = intent.todoDate,
                        )
                    )
                }
            }

            is RoutineContract.Intent.DeleteCardById -> {
                viewModelScope.launch { repo.deleteCardById(intent.cardId) }
            }

            is RoutineContract.Intent.ReorderCards -> {
                viewModelScope.launch { repo.reorderCards(intent.orderedCardIds) }
            }

            is RoutineContract.Intent.SetCardHidden -> {
                viewModelScope.launch { repo.setCardHidden(intent.cardId, intent.hidden) }
            }

            is RoutineContract.Intent.SetCardVisibilityFilter -> {
                viewModelScope.launch { repo.setCardVisibilityFilter(intent.filter) }
            }

            is RoutineContract.Intent.SetTodoSettled -> {
                viewModelScope.launch {
                    todoSettleMutex.withLock {
                        repo.setTodoSettled(
                            cardId = intent.cardId,
                            date = intent.recordDate,
                            settled = intent.settled,
                            noteText = intent.noteText,
                            noteImage = intent.noteImage,
                        )
                    }
                }
            }

            is RoutineContract.Intent.UpsertDailyLog -> {
                viewModelScope.launch {
                    repo.upsertDailyLog(
                        RoutineDailyLog(
                            cardId = intent.cardId,
                            recordDate = intent.recordDate,
                            isCompleted = intent.isCompleted,
                            completedAt = intent.completedAt,
                            noteText = intent.noteText,
                            noteImage = intent.noteImage,
                        )
                    )
                    repo.setHasClickedCardToCheckIn(true)
                }
            }

            is RoutineContract.Intent.UpdateEventTime -> {
                viewModelScope.launch {
                    val updated = intent.log.withCompletedTime(intent.hour, intent.minute)
                        ?: return@launch
                    repo.updateDailyLog(updated)
                }
            }

            RoutineContract.Intent.DismissCheckInCardHint -> {
                viewModelScope.launch { repo.setHasClickedCardToCheckIn(true) }
            }

            RoutineContract.Intent.DismissNoteHint -> {
                viewModelScope.launch { repo.setHasCompletedNote(true) }
            }

            RoutineContract.Intent.DismissCardMenuHint -> {
                viewModelScope.launch { repo.setCardMenuGuideCompleted() }
            }

            RoutineContract.Intent.DismissChartButtonHint -> {
                viewModelScope.launch { repo.setHasClickedChartButton(true) }
            }

            RoutineContract.Intent.DismissBackupTitleHint -> {
                viewModelScope.launch { repo.setHasClickedBackupTitleButton(true) }
            }

            RoutineContract.Intent.DismissDateHeaderHint -> {
                viewModelScope.launch { repo.setHasClickedDateHeaderButton(true) }
            }

            RoutineContract.Intent.DismissSwipeDateHint -> {
                viewModelScope.launch { repo.setHasSwipedPreviousDate(true) }
            }

            RoutineContract.Intent.DismissLongPressCardHint -> {
                viewModelScope.launch { repo.setHasLongPressedCard(true) }
            }

            is RoutineContract.Intent.RememberCardImage -> {
                viewModelScope.launch { repo.setLastSelectedCardImage(intent.cardImage) }
            }

            is RoutineContract.Intent.RememberCardName -> {
                viewModelScope.launch { repo.setLastSelectedCardName(intent.cardName) }
            }

            is RoutineContract.Intent.RememberSingleEventKind -> {
                viewModelScope.launch { repo.setSingleEventKind(intent.kind) }
            }
        }
    }
}
