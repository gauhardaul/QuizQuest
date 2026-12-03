package com.example.mobileproject.ui.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileproject.data.local.QuizResultEntity
import com.example.mobileproject.data.repository.HistoryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface StatisticsState {
    data object Loading : StatisticsState
    data object Error : StatisticsState
    data class Ready(val summary: StatisticsSummary) : StatisticsState
}

class StatisticsViewModel(repository: HistoryRepository) : ViewModel() {
    val state: StateFlow<StatisticsState> = repository.history
        .map<List<QuizResultEntity>, StatisticsState> { results ->
            StatisticsState.Ready(calculateStatistics(results))
        }
        .catch { emit(StatisticsState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatisticsState.Loading)
}
