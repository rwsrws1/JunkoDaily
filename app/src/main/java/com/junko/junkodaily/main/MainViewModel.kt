package com.junko.junkodaily.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.junko.junkodaily.core.data.api.RoutineRepoApi
import com.junko.junkodaily.core.model.UserUsageData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repo: RoutineRepoApi
) : ViewModel() {
    val usageData: StateFlow<UserUsageData?> = repo.getUserUsageData()
        .map { it as UserUsageData? }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    fun dismissChartNavHint() {
        viewModelScope.launch {
            repo.setHasClickedChartButton(true)
        }
    }

    fun dismissCalendarHint() {
        viewModelScope.launch {
            repo.setHasClickedCalendarButton(true)
        }
    }
}
