package com.junko.junkodaily.core.model

import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class RoutineCard(
    val id: Long = 0,
    val cardText: String = "",
    val cardColor: Long = 0XFFFFFFFF,
    val cardImage: String = "",
    val cardShape: String = "",
    val singleEventDate: LocalDate? = null,
    val hidden: Boolean = false,
    val todoSettledDate: LocalDate? = null,
    val todoDate: LocalDate? = null,
    val sortOrder: Int = 0,
)