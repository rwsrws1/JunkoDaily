package com.junko.junkodaily.core.data.repository

import android.content.Context
import android.util.Base64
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
import com.junko.junkodaily.core.model.CardVisibilityFilter
import com.junko.junkodaily.core.model.SingleEventKind
import com.junko.junkodaily.core.model.RoutineCard
import com.junko.junkodaily.core.model.RoutineCardWithLog
import com.junko.junkodaily.core.model.RoutineCardsAndLogs
import com.junko.junkodaily.core.model.RoutineDailyLog
import com.junko.junkodaily.core.model.UserUsageData
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineRoutineRepo @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userDataDao: UserDataDao,
    private val userUsageDataSource: UserUsageDataSource
) : RoutineRepoApi {
    override suspend fun insertCard(card: RoutineCard): Long {
        val sortOrder = userDataDao.maxSortOrder() + 1
        val id = userDataDao.insertCard(card.copy(sortOrder = sortOrder).asRoutineCardEntity())
        userUsageDataSource.setHasAddedFirstCard(true)
        return id
    }

    override suspend fun updateCard(card: RoutineCard) {
        val sortOrder = userDataDao.getCardSortOrder(card.id) ?: card.sortOrder
        userDataDao.updateCard(card.copy(sortOrder = sortOrder).asRoutineCardEntity())
    }

    override suspend fun reorderCards(orderedCardIds: List<Long>) {
        userDataDao.reorderCards(orderedCardIds)
    }

    override fun getAllCards(): Flow<List<RoutineCard>> {
        return userDataDao.getAllCards()
            .map { list -> list.map { it.asRoutineCard() } }
            .distinctUntilChanged()
            .flowOn(Dispatchers.Default)
    }

    override suspend fun deleteCardById(cardId: Long) {
        userDataDao.deleteCardById(cardId)
    }

    override suspend fun setCardHidden(cardId: Long, hidden: Boolean) {
        userDataDao.setCardHidden(cardId, hidden)
    }

    override suspend fun upsertDailyLog(log: RoutineDailyLog) {
        val recordDate = log.recordDate ?: LocalDate.now()
        val previousImage = userDataDao.getDailyLog(log.cardId, recordDate)?.noteImage.orEmpty()
        userDataDao.upsertDailyLog(log.asRoutineDailyLogEntity())
        if (previousImage.isNotBlank() && previousImage != log.noteImage) {
            deleteNoteImageFile(previousImage)
        }
    }

    private suspend fun deleteNoteImageFile(path: String) = withContext(Dispatchers.IO) {
        runCatching {
            val noteDir = File(context.filesDir, "note_images").canonicalFile
            val target = File(path).canonicalFile
            if (target.isFile && target.parentFile == noteDir) {
                target.delete()
            }
        }
    }

    override suspend fun updateDailyLog(log: RoutineDailyLog) {
        userDataDao.updateDailyLog(log.asRoutineDailyLogEntity())
    }

    override suspend fun setTodoSettled(
        cardId: Long,
        date: LocalDate,
        settled: Boolean,
        noteText: String,
        noteImage: String,
    ) {
        val previousImage = if (settled) {
            userDataDao.getDailyLog(cardId, date)?.noteImage.orEmpty()
        } else {
            ""
        }
        val log = if (settled) {
            RoutineDailyLog(
                cardId = cardId,
                recordDate = date,
                isCompleted = true,
                completedAt = Instant.now(),
                noteText = noteText,
                noteImage = noteImage,
            ).asRoutineDailyLogEntity()
        } else {
            null
        }
        userDataDao.applyTodoSettled(
            cardId = cardId,
            settledDate = if (settled) date else null,
            log = log,
        )
        if (settled && previousImage.isNotBlank() && previousImage != noteImage) {
            deleteNoteImageFile(previousImage)
        }
    }

    override fun getCardsWithLogsByDate(date: LocalDate): Flow<List<RoutineCardWithLog>> {
        return userDataDao.getCardsWithLogsByDate(date, LocalDate.now())
            .distinctUntilChanged()
    }

    override fun getCardsAllDailyLog(cardId: Long): Flow<List<RoutineDailyLog>> {
        return userDataDao.getCardsAllDailyLog(cardId)
            .map { list -> list.map { it.asRoutineDailyLog() } }
            .distinctUntilChanged()
            .flowOn(Dispatchers.Default)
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
        return userDataDao.getCardsWithLogs()
            .map { list ->
                list.map { it.asRoutineCardsAndLogs() }
            }
            .distinctUntilChanged()
            .flowOn(Dispatchers.Default)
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
                item.card.singleEventDate?.let { put("singleEventDate", it.toString()) }
                put("hidden", item.card.hidden)
                item.card.todoSettledDate?.let { put("todoSettledDate", it.toString()) }
                item.card.todoDate?.let { put("todoDate", it.toString()) }
                put("sortOrder", item.card.sortOrder)
            }
            val logsArray = JSONArray()
            for (log in item.logs) {
                val logObj = JSONObject().apply {
                    put("cardId", log.cardId)
                    put("recordDate", log.recordDate.toString())
                    put("isCompleted", log.isCompleted)
                    put("completedAt", log.completedAt.toEpochMilli())
                    put("noteText", log.noteText)
                    if (log.noteImage.isNotBlank()) {
                        runCatching {
                            val imgFile = File(log.noteImage)
                            if (imgFile.exists() && imgFile.isFile) {
                                val base64Str = Base64.encodeToString(imgFile.readBytes(), Base64.NO_WRAP)
                                put("noteImageBase64", base64Str)
                            }
                        }
                    }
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
        val noteImageDir = File(context.filesDir, "note_images").apply { mkdirs() }

        for (i in 0 until cardsArray.length()) {
            val cardObj = cardsArray.getJSONObject(i)
            val cardId = cardObj.getLong("id")
            val singleEventDate = cardObj.optString("singleEventDate", "")
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            val todoSettledDate = cardObj.optString("todoSettledDate", "")
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            val todoDate = cardObj.optString("todoDate", "")
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            val cardEntity = RoutineCardEntity(
                id = cardId,
                cardText = cardObj.optString("cardText", ""),
                cardColor = cardObj.optLong("cardColor", 0xFFFFFFFFL),
                cardImage = cardObj.optString("cardImage", ""),
                cardShape = cardObj.optString("cardShape", ""),
                singleEventDate = singleEventDate,
                hidden = cardObj.optBoolean("hidden", false),
                todoSettledDate = todoSettledDate,
                todoDate = todoDate,
                sortOrder = if (cardObj.has("sortOrder")) cardObj.getInt("sortOrder") else i,
            )
            cardsToInsert.add(cardEntity)

            val logsArray = cardObj.optJSONArray("logs")
            if (logsArray != null) {
                for (j in 0 until logsArray.length()) {
                    val logObj = logsArray.getJSONObject(j)
                    val recordDateStr = logObj.getString("recordDate")
                    val completedAtMillis = logObj.optLong("completedAt", Instant.now().toEpochMilli())
                    val noteText = logObj.optString("noteText", "")
                    val noteImageBase64 = logObj.optString("noteImageBase64", "")
                    var savedNoteImagePath = ""
                    if (noteImageBase64.isNotBlank()) {
                        runCatching {
                            val bytes = Base64.decode(noteImageBase64, Base64.DEFAULT)
                            val safeDateStr = recordDateStr.replace("[^a-zA-Z0-9_-]".toRegex(), "_")
                            val file = File(noteImageDir, "note_${cardId}_${safeDateStr}_${System.currentTimeMillis()}_$j.jpg")
                            file.writeBytes(bytes)
                            savedNoteImagePath = file.absolutePath
                        }
                    } else {
                        val legacyPath = logObj.optString("noteImage", "")
                        if (legacyPath.isNotBlank() && File(legacyPath).exists()) {
                            savedNoteImagePath = legacyPath
                        }
                    }
                    val logEntity = RoutineDailyLogEntity(
                        cardId = cardId,
                        recordDate = LocalDate.parse(recordDateStr),
                        isCompleted = logObj.optBoolean("isCompleted", false),
                        completedAt = Instant.ofEpochMilli(completedAtMillis),
                        noteText = noteText,
                        noteImage = savedNoteImagePath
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

    override suspend fun setHasCompletedNote(value: Boolean) {
        userUsageDataSource.setHasCompletedNote(value)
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

    override suspend fun setHasDismissedCardMenu(value: Boolean) {
        userUsageDataSource.setHasDismissedCardMenu(value)
    }

    override suspend fun setHasClickedCalendarButton(value: Boolean) {
        userUsageDataSource.setHasClickedCalendarButton(value)
    }

    override suspend fun setLastSelectedCardImage(value: String) {
        userUsageDataSource.setLastSelectedCardImage(value)
    }

    override suspend fun setLastSelectedCardName(value: String) {
        userUsageDataSource.setLastSelectedCardName(value)
    }

    override suspend fun setSingleEventOptionEnabled(value: Boolean) {
        userUsageDataSource.setSingleEventOptionEnabled(value)
    }

    override suspend fun setSingleEventKind(value: SingleEventKind) {
        userUsageDataSource.setSingleEventKind(value)
    }

    override suspend fun setDynamicColorEnabled(value: Boolean) {
        userUsageDataSource.setDynamicColorEnabled(value)
    }

    override suspend fun setChartSingleColumn(value: Boolean) {
        userUsageDataSource.setChartSingleColumn(value)
    }

    override suspend fun setSoundEffectsDisabled(value: Boolean) {
        userUsageDataSource.setSoundEffectsDisabled(value)
    }

    override suspend fun setVibrationDisabled(value: Boolean) {
        userUsageDataSource.setVibrationDisabled(value)
    }

    override suspend fun setNoteImageDefaultExpanded(value: Boolean) {
        userUsageDataSource.setNoteImageDefaultExpanded(value)
    }

    override suspend fun setCardVisibilityFilter(value: CardVisibilityFilter) {
        userUsageDataSource.setCardVisibilityFilter(value)
    }

    override suspend fun setCardMenuGuideCompleted() {
        userUsageDataSource.setCardMenuGuideCompleted()
    }
}
