package com.junko.junkodaily.core.data.repository

import com.junko.junkodaily.core.data.api.RoutineRepoApi
import com.junko.junkodaily.core.database.UserDataDao
import com.junko.junkodaily.core.database.entity.RoutineCardEntity
import com.junko.junkodaily.core.database.entity.RoutineDailyLogEntity
import com.junko.junkodaily.core.database.entity.asRoutineCard
import com.junko.junkodaily.core.database.entity.asRoutineCardEntity
import com.junko.junkodaily.core.database.entity.asRoutineCardsAndLogs
import com.junko.junkodaily.core.database.entity.asRoutineDailyLog
import com.junko.junkodaily.core.database.entity.asRoutineDailyLogEntity
import com.junko.junkodaily.core.datastore.UserUsageDataSource
import com.junko.junkodaily.core.model.RoutineCard
import com.junko.junkodaily.core.model.RoutineCardWithLog
import com.junko.junkodaily.core.model.RoutineCardsAndLogs
import com.junko.junkodaily.core.model.RoutineDailyLog
import com.junko.junkodaily.core.model.UserUsageData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineRoutineRepo @Inject constructor(
    private val userDataDao: UserDataDao,
    private val userUsageDataSource: UserUsageDataSource
) : RoutineRepoApi {
    override suspend fun insertCard(card: RoutineCard): Long {
        val id = userDataDao.insertCard(card.asRoutineCardEntity())
        userUsageDataSource.setHasAddedFirstCard(true)
        return id
    }

    override suspend fun updateCard(card: RoutineCard) {
        userDataDao.updateCard(card.asRoutineCardEntity())
    }

    override fun getAllCards(): Flow<List<RoutineCard>> {
        return userDataDao.getAllCards().map { list -> list.map { it.asRoutineCard() } }
    }

    override suspend fun deleteCardById(cardId: Long) {
        userDataDao.deleteCardById(cardId)
    }

    override suspend fun upsertDailyLog(log: RoutineDailyLog) {
        userDataDao.upsertDailyLog(log.asRoutineDailyLogEntity())
    }

    override suspend fun updateDailyLog(log: RoutineDailyLog) {
        userDataDao.updateDailyLog(log.asRoutineDailyLogEntity())
    }

    override fun getCardsWithLogsByDate(date: LocalDate): Flow<List<RoutineCardWithLog>> {
        return userDataDao.getCardsWithLogsByDate(date)
    }

    override fun getCardsAllDailyLog(cardId: Long): Flow<List<RoutineDailyLog>> {
        return userDataDao.getCardsAllDailyLog(cardId).map { list -> list.map { it.asRoutineDailyLog() } }
    }

    override suspend fun getDailyLog(
        cardId: Long,
        date: LocalDate
    ): RoutineDailyLog? {
        return userDataDao.getDailyLog(cardId, date)?.asRoutineDailyLog()
    }

    override suspend fun deleteDailyLog(cardId: Long, date: LocalDate) {
        userDataDao.deleteDailyLog(cardId, date)
    }

    override fun getCardsWithLogs(): Flow<List<RoutineCardsAndLogs>> {
        return userDataDao.getCardsWithLogs().map { list ->
            list.map { it.asRoutineCardsAndLogs() }
        }
    }

    override suspend fun exportCardsAndLogsToJson(): String = withContext(Dispatchers.IO) {
        val populatedList = userDataDao.getAllCardsWithLogsOnce()
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", Instant.now().toEpochMilli())

        val cardsArray = JSONArray()
        for (item in populatedList) {
            val cardObj = JSONObject().apply {
                put("id", item.card.id)
                put("cardText", item.card.cardText)
                put("cardColor", item.card.cardColor)
                put("cardImage", item.card.cardImage)
                put("cardShape", item.card.cardShape)
            }
            val logsArray = JSONArray()
            for (log in item.logs) {
                val logObj = JSONObject().apply {
                    put("cardId", log.cardId)
                    put("recordDate", log.recordDate.toString())
                    put("isCompleted", log.isCompleted)
                    put("completedAt", log.completedAt.toEpochMilli())
                }
                logsArray.put(logObj)
            }
            cardObj.put("logs", logsArray)
            cardsArray.put(cardObj)
        }
        root.put("cards", cardsArray)
        root.toString(2)
    }

    override suspend fun importCardsAndLogsFromJson(jsonString: String) = withContext(Dispatchers.IO) {
        val root = JSONObject(jsonString)
        val cardsArray = root.getJSONArray("cards")

        val cardsToInsert = mutableListOf<RoutineCardEntity>()
        val logsToInsert = mutableListOf<RoutineDailyLogEntity>()

        for (i in 0 until cardsArray.length()) {
            val cardObj = cardsArray.getJSONObject(i)
            val cardId = cardObj.getLong("id")
            val cardEntity = RoutineCardEntity(
                id = cardId,
                cardText = cardObj.optString("cardText", ""),
                cardColor = cardObj.optLong("cardColor", 0xFFFFFFFFL),
                cardImage = cardObj.optString("cardImage", ""),
                cardShape = cardObj.optString("cardShape", "")
            )
            cardsToInsert.add(cardEntity)

            val logsArray = cardObj.optJSONArray("logs")
            if (logsArray != null) {
                for (j in 0 until logsArray.length()) {
                    val logObj = logsArray.getJSONObject(j)
                    val recordDateStr = logObj.getString("recordDate")
                    val completedAtMillis = logObj.optLong("completedAt", Instant.now().toEpochMilli())
                    val logEntity = RoutineDailyLogEntity(
                        cardId = cardId,
                        recordDate = LocalDate.parse(recordDateStr),
                        isCompleted = logObj.optBoolean("isCompleted", false),
                        completedAt = Instant.ofEpochMilli(completedAtMillis)
                    )
                    logsToInsert.add(logEntity)
                }
            }
        }

        userDataDao.replaceAllCardsAndLogs(cardsToInsert, logsToInsert)
        if (cardsToInsert.isNotEmpty()) {
            userUsageDataSource.setHasAddedFirstCard(true)
        }
    }

    override fun getUserUsageData(): Flow<UserUsageData> = userUsageDataSource.userUsageData

    override suspend fun setHasAddedFirstCard(value: Boolean) {
        userUsageDataSource.setHasAddedFirstCard(value)
    }

    override suspend fun setHasClickedCardToCheckIn(value: Boolean) {
        userUsageDataSource.setHasClickedCardToCheckIn(value)
    }

    override suspend fun setHasClickedChartButton(value: Boolean) {
        userUsageDataSource.setHasClickedChartButton(value)
    }

    override suspend fun setHasClickedMonthCardForYearChart(value: Boolean) {
        userUsageDataSource.setHasClickedMonthCardForYearChart(value)
    }

    override suspend fun setHasReturnedFromYearChart(value: Boolean) {
        userUsageDataSource.setHasReturnedFromYearChart(value)
    }

    override suspend fun setHasReturnedFromMonthChart(value: Boolean) {
        userUsageDataSource.setHasReturnedFromMonthChart(value)
    }

    override suspend fun setHasClickedDateHeaderButton(value: Boolean) {
        userUsageDataSource.setHasClickedDateHeaderButton(value)
    }

    override suspend fun setHasSwipedPreviousDate(value: Boolean) {
        userUsageDataSource.setHasSwipedPreviousDate(value)
    }

    override suspend fun setHasClickedBackupTitleButton(value: Boolean) {
        userUsageDataSource.setHasClickedBackupTitleButton(value)
    }

    override suspend fun setHasLongPressedCard(value: Boolean) {
        userUsageDataSource.setHasLongPressedCard(value)
    }
}
