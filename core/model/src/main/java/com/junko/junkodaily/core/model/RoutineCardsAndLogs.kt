package com.junko.junkodaily.core.model

import java.time.LocalDate

data class RoutineCardsAndLogs(
    val card: RoutineCard = RoutineCard(),
    val logs: List<RoutineDailyLog> = listOf(RoutineDailyLog())
)

/**
 * 这一天要不要显示这张代办。代办只出现在今天。
 * 办结那天 [RoutineDailyLog.isCompleted] 为 true。
 */
fun RoutineCardsAndLogs.todoOnDate(
    date: LocalDate,
    today: LocalDate = LocalDate.now(),
): RoutineDailyLog? {
    if (!card.isTodoVisibleOn(date, today)) return null
    val start = card.todoDate ?: return null
    val settledDate = card.todoSettledDate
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
