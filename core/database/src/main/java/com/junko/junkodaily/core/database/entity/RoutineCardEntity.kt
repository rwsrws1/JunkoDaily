package com.junko.junkodaily.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.junko.junkodaily.core.model.RoutineCard
import java.time.LocalDate
import kotlin.String

@Entity(tableName = "routine_card")
data class RoutineCardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val cardText: String,
    val cardColor: Long,
    val cardImage: String,
    val cardShape: String,
    val singleEventDate: LocalDate? = null,
)

fun RoutineCardEntity.asRoutineCard() = RoutineCard(
    id = id,
    cardText = cardText,
    cardColor = cardColor,
    cardImage = cardImage,
    cardShape = cardShape,
    singleEventDate = singleEventDate,
)

fun RoutineCard.asRoutineCardEntity() = RoutineCardEntity(
    id = id,
    cardText = cardText,
    cardColor = cardColor,
    cardImage = cardImage,
    cardShape = cardShape,
    singleEventDate = singleEventDate,
)
