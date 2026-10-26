package com.junko.junkodaily.core.model

data class UserUsageData(
    val hasAddedFirstCard: Boolean = false,
    val hasClickedCardToCheckIn: Boolean = false,
    val hasClickedChartButton: Boolean = false,
    val hasClickedMonthCardForYearChart: Boolean = false,
    val hasReturnedFromYearChart: Boolean = false,
    val hasReturnedFromMonthChart: Boolean = false,
    val hasClickedDateHeaderButton: Boolean = false,
    val hasSwipedPreviousDate: Boolean = false,
    val hasClickedBackupTitleButton: Boolean = false,
    val hasLongPressedCard: Boolean = false,
)
