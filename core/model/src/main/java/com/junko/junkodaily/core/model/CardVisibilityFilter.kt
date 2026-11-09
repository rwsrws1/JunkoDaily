package com.junko.junkodaily.core.model

enum class CardVisibilityFilter(val storageValue: String) {
    Unhidden("unhidden"),
    Hidden("hidden"),
    All("all");

    fun matches(hidden: Boolean): Boolean = when (this) {
        Unhidden -> !hidden
        Hidden -> hidden
        All -> true
    }

    companion object {
        fun fromStorage(value: String?): CardVisibilityFilter =
            entries.firstOrNull { it.storageValue == value } ?: Unhidden
    }
}
