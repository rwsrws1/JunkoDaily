package com.junko.junkodaily.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.junko.junkodaily.core.model.RoutineDailyLog
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "routine_daily_log",
    primaryKeys = ["cardId", "recordDate"],
    indices = [Index(value = ["recordDate"])], // 针对按日期查询进行索引优化
    foreignKeys = [
        ForeignKey(
            entity = RoutineCardEntity::class,
            parentColumns = ["id"],
            childColumns = ["cardId"],
            onDelete = ForeignKey.CASCADE // 卡牌被删时，自动清理历史记录
        )
    ]
)
data class RoutineDailyLogEntity(
    val cardId: Long,
    val recordDate: LocalDate,
    val isCompleted: Boolean,
    val completedAt: Instant,
    @ColumnInfo(defaultValue = "")
    val noteText: String = "",
    @ColumnInfo(defaultValue = "")
    val noteImage: String = "",
    @ColumnInfo(defaultValue = "1")
    val checkInCount: Int = 1,
)

fun RoutineDailyLogEntity.asRoutineDailyLog() = RoutineDailyLog(
    cardId = cardId,
    recordDate = recordDate,
    isCompleted = isCompleted,
    completedAt = completedAt,
    noteText = noteText,
    noteImage = noteImage,
    checkInCount = checkInCount,
)

fun RoutineDailyLog.asRoutineDailyLogEntity() = RoutineDailyLogEntity(
    cardId = cardId,
    recordDate = recordDate ?: LocalDate.now(),
    isCompleted = isCompleted,
    completedAt = completedAt ?: Instant.now(),
    noteText = noteText,
    noteImage = noteImage,
    checkInCount = checkInCount,
)
