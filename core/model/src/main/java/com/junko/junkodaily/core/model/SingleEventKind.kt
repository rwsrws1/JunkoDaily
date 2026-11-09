package com.junko.junkodaily.core.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class SingleEventKind(val storageValue: String) {
    Event("event"),
    Todo("todo");

    companion object {
        fun fromStorage(value: String?): SingleEventKind =
            entries.firstOrNull { it.storageValue == value } ?: Event

        /** 旧数据只在标题里写过选项名。新代办用 [RoutineCard.todoDate] 标记。 */
        fun fromCardText(cardText: String): SingleEventKind =
            if (
                cardText == Todo.storageValue ||
                cardText.equals("todo", ignoreCase = true) ||
                cardText == "代办" ||
                cardText == "待办" ||
                cardText == "To-do"
            ) {
                Todo
            } else {
                Event
            }
    }
}

fun RoutineCard.isTodo(): Boolean = todoDate != null

fun RoutineCardWithLog.isTodo(): Boolean = todoDate != null

/** 事件看 [RoutineCard.singleEventDate]，代办看 [RoutineCard.todoDate]。 */
fun RoutineCard.recordAnchor(): LocalDate? = todoDate ?: singleEventDate

fun RoutineCardWithLog.recordAnchor(): LocalDate? = todoDate ?: singleEventDate

/**
 * 未办结代办从建立日到 [viewed] 隔了几天。
 * 建立当天不显示；昨天建立、今天看是 1。
 */
fun openTodoAgeDays(created: LocalDate, viewed: LocalDate): Int? {
    val days = ChronoUnit.DAYS.between(created, viewed)
    return if (days > 0) days.toInt() else null
}
