package com.junko.junkodaily.core.model

enum class SingleEventKind(val storageValue: String) {
    Event("event"),
    Todo("todo");

    companion object {
        fun fromStorage(value: String?): SingleEventKind =
            entries.firstOrNull { it.storageValue == value } ?: Event

        /** 创建时写入卡片标题的选项名，用来还原当时选的是事件还是代办。 */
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
