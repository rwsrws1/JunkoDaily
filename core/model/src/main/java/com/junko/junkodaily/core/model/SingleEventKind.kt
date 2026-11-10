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

/**
 * 代办只出现在 [today]。
 * 还没办结的会显示；就在今天办结的也会留下。更早办结的不再出现。
 */
fun RoutineCard.isTodoVisibleOn(date: LocalDate, today: LocalDate = LocalDate.now()): Boolean {
    if (todoDate == null || date != today) return false
    val settled = todoSettledDate
    return settled == null || settled == today
}
