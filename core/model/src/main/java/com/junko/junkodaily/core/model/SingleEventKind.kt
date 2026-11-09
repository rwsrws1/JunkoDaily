package com.junko.junkodaily.core.model

enum class SingleEventKind(val storageValue: String) {
    Event("event"),
    Todo("todo");

    companion object {
        fun fromStorage(value: String?): SingleEventKind =
            entries.firstOrNull { it.storageValue == value } ?: Event
    }
}
