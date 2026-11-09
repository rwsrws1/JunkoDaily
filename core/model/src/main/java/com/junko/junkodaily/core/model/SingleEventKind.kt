package com.junko.junkodaily.core.model

import java.time.LocalDate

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
