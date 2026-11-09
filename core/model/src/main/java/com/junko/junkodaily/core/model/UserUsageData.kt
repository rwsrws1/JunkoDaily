package com.junko.junkodaily.core.model

data class UserUsageData(
    val hasAddedFirstCard: Boolean = false,
    val hasClickedCardToCheckIn: Boolean = false,
    val hasCompletedNote: Boolean = false,
    val hasClickedChartButton: Boolean = false,
    val hasClickedMonthCardForYearChart: Boolean = false,
    val hasReturnedFromYearChart: Boolean = false,
    val hasReturnedFromMonthChart: Boolean = false,
    val hasClickedDateHeaderButton: Boolean = false,
    val hasSwipedPreviousDate: Boolean = false,
    val hasClickedBackupTitleButton: Boolean = false,
    val hasLongPressedCard: Boolean = false,
    val hasDismissedCardMenu: Boolean = false,
    val hasClickedCalendarButton: Boolean = false,
    val lastSelectedCardImage: String = "",
    val lastSelectedCardName: String = "",
    val singleEventOptionEnabled: Boolean = false,
    val singleEventKind: SingleEventKind = SingleEventKind.Event,
    val dynamicColorEnabled: Boolean = false,
    val chartSingleColumn: Boolean = true,
    val soundEffectsDisabled: Boolean = false,
    val vibrationDisabled: Boolean = false,
    val noteImageDefaultExpanded: Boolean = false,
    val cardVisibilityFilter: CardVisibilityFilter = CardVisibilityFilter.Unhidden,
) {
    val onboardingStep: OnboardingStep
        get() {
            // 旧引导在备注步骤之前就点过备份，并且已经打开过月度详情。
            // 新引导不会写入备份标记，因此不会把正在进行的新用户提前结束。
            val legacyFinished = hasClickedBackupTitleButton &&
                hasClickedMonthCardForYearChart &&
                !hasCompletedNote &&
                !hasDismissedCardMenu
            if (hasClickedCalendarButton || legacyFinished) {
                return OnboardingStep.Done
            }
            if (!hasAddedFirstCard) return OnboardingStep.AddCard
            if (!hasClickedCardToCheckIn) return OnboardingStep.CheckIn

            val legacyPastNote = hasClickedBackupTitleButton ||
                hasLongPressedCard ||
                hasClickedMonthCardForYearChart
            if (!hasCompletedNote && !legacyPastNote) return OnboardingStep.AddNote
            if (!hasLongPressedCard && !hasClickedBackupTitleButton && !hasClickedMonthCardForYearChart) {
                return OnboardingStep.LongPress
            }

            val legacyPastMenu = hasDismissedCardMenu ||
                hasClickedDateHeaderButton ||
                hasClickedBackupTitleButton ||
                hasClickedMonthCardForYearChart ||
                hasSwipedPreviousDate
            if (!legacyPastMenu) return OnboardingStep.CloseMenu
            if (!hasClickedDateHeaderButton && !hasSwipedPreviousDate) return OnboardingStep.ExpandDates
            if (!hasSwipedPreviousDate) return OnboardingStep.SwipePreviousDate
            if (!hasClickedChartButton && !hasClickedMonthCardForYearChart) return OnboardingStep.OpenMonthlyChart
            if (!hasClickedMonthCardForYearChart) return OnboardingStep.OpenDetailRecord
            if (!hasReturnedFromYearChart) return OnboardingStep.ReturnFromDetail
            return OnboardingStep.OpenCalendar
        }
}

enum class OnboardingStep {
    AddCard,
    CheckIn,
    AddNote,
    LongPress,
    CloseMenu,
    ExpandDates,
    SwipePreviousDate,
    OpenMonthlyChart,
    OpenDetailRecord,
    ReturnFromDetail,
    OpenCalendar,
    Done,
}
