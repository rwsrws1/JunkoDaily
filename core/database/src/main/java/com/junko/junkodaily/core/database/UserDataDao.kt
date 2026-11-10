package com.junko.junkodaily.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.junko.junkodaily.core.database.entity.PopulatedRoutineCardEntity
import com.junko.junkodaily.core.database.entity.RoutineCardEntity
import com.junko.junkodaily.core.database.entity.RoutineDailyLogEntity
import com.junko.junkodaily.core.model.RoutineCardWithLog
import com.junko.junkodaily.core.model.RoutineDailyLog
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

private const val IS_TODO_CARD = "(c.todoDate IS NOT NULL)"

private const val CARDS_WITH_LOGS_BY_DATE = """
    SELECT
        c.id AS cardId,
        c.cardText AS cardText,
        c.cardColor AS cardColor,
        c.cardImage AS cardImage,
        c.cardShape AS cardShape,
        CASE
            WHEN $IS_TODO_CARD THEN COALESCE(l.recordDate, :date)
            ELSE l.recordDate
        END AS recordDate,
        CASE
            WHEN $IS_TODO_CARD THEN CASE WHEN c.todoSettledDate = :date THEN 1 ELSE 0 END
            ELSE COALESCE(l.isCompleted, 0)
        END AS isCompleted,
        CASE
            WHEN $IS_TODO_CARD AND c.todoSettledDate = :date THEN l.completedAt
            WHEN $IS_TODO_CARD THEN origin.completedAt
            ELSE l.completedAt
        END AS completedAt,
        CASE
            WHEN $IS_TODO_CARD THEN COALESCE(NULLIF(origin.noteText, ''), NULLIF(l.noteText, ''), '')
            ELSE COALESCE(l.noteText, '')
        END AS noteText,
        CASE
            WHEN $IS_TODO_CARD THEN COALESCE(NULLIF(origin.noteImage, ''), NULLIF(l.noteImage, ''), '')
            ELSE COALESCE(l.noteImage, '')
        END AS noteImage,
        c.singleEventDate AS singleEventDate,
        c.hidden AS hidden,
        c.todoSettledDate AS todoSettledDate,
        c.todoDate AS todoDate
    FROM routine_card c
    LEFT JOIN routine_daily_log l
        ON c.id = l.cardId AND l.recordDate = :date
    LEFT JOIN routine_daily_log origin
        ON c.id = origin.cardId
        AND origin.recordDate = COALESCE(c.todoDate, c.singleEventDate)
    WHERE (c.singleEventDate IS NULL AND c.todoDate IS NULL)
        OR c.singleEventDate = :date
        OR (
            $IS_TODO_CARD
            AND :date = :today
            AND (c.todoSettledDate IS NULL OR c.todoSettledDate = :today)
        )
    ORDER BY c.sortOrder ASC, c.id ASC
"""

@Dao
interface UserDataDao {
    // ================= 1. 静态卡牌增删改查 =================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: RoutineCardEntity): Long

    @Update
    suspend fun updateCard(card: RoutineCardEntity)

    @Query("SELECT * FROM routine_card ORDER BY sortOrder ASC, id ASC")
    fun getAllCards(): Flow<List<RoutineCardEntity>>

    @Query("DELETE FROM routine_card WHERE id = :cardId")
    suspend fun deleteCardById(cardId: Long)

    @Query("UPDATE routine_card SET hidden = :hidden WHERE id = :cardId")
    suspend fun setCardHidden(cardId: Long, hidden: Boolean)

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM routine_card")
    suspend fun maxSortOrder(): Int

    @Query("SELECT sortOrder FROM routine_card WHERE id = :cardId LIMIT 1")
    suspend fun getCardSortOrder(cardId: Long): Int?

    @Query("UPDATE routine_card SET sortOrder = :sortOrder WHERE id = :cardId")
    suspend fun updateCardSortOrder(cardId: Long, sortOrder: Int)

    @Transaction
    suspend fun reorderCards(orderedIds: List<Long>) {
        val placed = orderedIds.mapNotNull { id ->
            getCardSortOrder(id)?.let { id to it }
        }
        if (placed.size < 2) return
        val slots = placed.map { it.second }.sorted()
        placed.forEachIndexed { index, (id, _) ->
            updateCardSortOrder(id, slots[index])
        }
    }


    // ================= 2. 每日打卡记录 CRUD =================

    /**
     * 【增/改 - UPSERT】
     * 存在则更新，不存在则插入。
     * 因为 (cardId, recordDate) 是联合主键，REPLACE 策略可以自动处理覆盖更新。
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(log: RoutineDailyLogEntity)

    /**
     * 【改】单独修改某天卡牌的属性
     */
    @Update
    suspend fun updateDailyLog(log: RoutineDailyLogEntity)

    /**
     * 【查】获取指定日期（如 "2026-03-30"）的所有卡牌及其打卡状态
     * 使用 LEFT JOIN：即使当天还没有插入 log 记录，卡牌也会被查出来（其 log 状态字段置为默认值）
     */
    @Query(CARDS_WITH_LOGS_BY_DATE)
    fun getCardsWithLogsByDate(date: LocalDate, today: LocalDate): Flow<List<RoutineCardWithLog>>

    @Query("UPDATE routine_card SET todoSettledDate = :settledDate WHERE id = :cardId")
    suspend fun setTodoSettledDate(cardId: Long, settledDate: LocalDate?)

    @Query("UPDATE routine_daily_log SET isCompleted = 0 WHERE cardId = :cardId AND isCompleted = 1")
    suspend fun clearTodoCompletions(cardId: Long)

    @Transaction
    suspend fun applyTodoSettled(
        cardId: Long,
        settledDate: LocalDate?,
        log: RoutineDailyLogEntity?,
    ) {
        setTodoSettledDate(cardId, settledDate)
        clearTodoCompletions(cardId)
        if (log != null) {
            upsertDailyLog(log)
        }
    }

    @Query("SELECT * FROM routine_daily_log WHERE cardId = :cardId")
    fun getCardsAllDailyLog(cardId: Long): Flow<List<RoutineDailyLogEntity>>

    /**
     * 【查】获取某张卡牌在特定日期的记录
     */
    @Query("SELECT * FROM routine_daily_log WHERE cardId = :cardId AND recordDate = :date")
    suspend fun getDailyLog(cardId: Long, date: LocalDate): RoutineDailyLogEntity?

    /**
     * 【删】重置/删除某张卡牌在特定日期的打卡记录
     */
    @Query("DELETE FROM routine_daily_log WHERE cardId = :cardId AND recordDate = :date")
    suspend fun deleteDailyLog(cardId: Long, date: LocalDate)

    @Transaction
    @Query("SELECT * FROM routine_card ORDER BY sortOrder ASC, id ASC")
    fun getCardsWithLogs(): Flow<List<PopulatedRoutineCardEntity>>

    @Transaction
    @Query("SELECT * FROM routine_card ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllCardsWithLogsOnce(): List<PopulatedRoutineCardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCards(cards: List<RoutineCardEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyLogs(logs: List<RoutineDailyLogEntity>)

    @Query("DELETE FROM routine_card")
    suspend fun deleteAllCards()

    @Query("DELETE FROM routine_daily_log")
    suspend fun deleteAllDailyLogs()

    @Transaction
    suspend fun replaceAllCardsAndLogs(
        cards: List<RoutineCardEntity>,
        logs: List<RoutineDailyLogEntity>
    ) {
        deleteAllDailyLogs()
        deleteAllCards()
        insertCards(cards)
        insertDailyLogs(logs)
    }
}
