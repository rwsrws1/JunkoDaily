package com.junko.junkodaily.core.model

import java.time.LocalDate

data class RoutineCardsAndLogs(
    val card: RoutineCard = RoutineCard(),
    val logs: List<RoutineDailyLog> = listOf(RoutineDailyLog())
)

/**
 * 这一天要不要显示这张代办。
 * 没办结时，从写下那天起每天都在；办结之后，只保留到办结那天。
 * 办结那天 [RoutineDailyLog.isCompleted] 为 true，更早的日子仍是未办结。
 */
fun RoutineCardsAndLogs.todoOnDate(date: LocalDate): RoutineDailyLog? {
    val start = card.todoDate ?: return null
    if (date.isBefore(start)) return null
    val settledDate = card.todoSettledDate
    if (settledDate != null && date.isAfter(settledDate)) return null
    val origin = logs.firstOrNull { it.recordDate == start }
    val dayLog = logs.firstOrNull { it.recordDate == date }
    val noteText = origin?.noteText?.takeIf { it.isNotBlank() } ?: dayLog?.noteText.orEmpty()
    val noteImage = origin?.noteImage?.takeIf { it.isNotBlank() } ?: dayLog?.noteImage.orEmpty()
    val settled = settledDate == date
    return RoutineDailyLog(
        cardId = card.id,
        recordDate = date,
        isCompleted = settled,
        completedAt = if (settled) dayLog?.completedAt else origin?.completedAt,
        noteText = noteText,
        noteImage = noteImage,
    )
}
