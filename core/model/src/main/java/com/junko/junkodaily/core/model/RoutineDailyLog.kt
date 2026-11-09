package com.junko.junkodaily.core.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class RoutineDailyLog(
    val cardId: Long = 0,
    val recordDate: LocalDate? = LocalDate.now(),
    val isCompleted: Boolean = false,
    val completedAt: Instant? = Instant.now(),
    val noteText: String = "",
    val noteImage: String = "",
)

/** 只改这条打卡的时分，日期仍用记录日。 */
fun RoutineDailyLog.withCompletedTime(hour: Int, minute: Int): RoutineDailyLog? {
    val zone = ZoneId.systemDefault()
    val date = recordDate ?: completedAt?.atZone(zone)?.toLocalDate() ?: return null
    val completedAt = date
        .atTime(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        .atZone(zone)
        .toInstant()
    return copy(recordDate = date, completedAt = completedAt)
}
