package com.journal.app.presentation.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.journal.app.domain.model.Statistics
import com.journal.app.domain.usecase.statistics.GetStatisticsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val getStatisticsUseCase: GetStatisticsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    init {
        loadStatistics(StatsPeriod.LAST_30_DAYS)
    }

    fun loadStatistics(period: StatsPeriod) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, selectedPeriod = period) }
            runCatching {
                when (period) {
                    StatsPeriod.LAST_30_DAYS -> getStatisticsUseCase.getLast30DaysStatistics()
                    StatsPeriod.THIS_MONTH -> {
                        val now = YearMonth.now()
                        getStatisticsUseCase.getMonthlyStatistics(now.year, now.monthValue)
                    }
                    StatsPeriod.THIS_YEAR -> getStatisticsUseCase.getYearlyStatistics(LocalDate.now().year)
                }
            }.onSuccess { stats ->
                _uiState.update { it.copy(isLoading = false, statistics = stats) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun clearError() = _uiState.update { it.copy(error = null) }
}

enum class StatsPeriod(val label: String) {
    LAST_30_DAYS("최근 30일"),
    THIS_MONTH("이번 달"),
    THIS_YEAR("올해")
}

data class StatisticsUiState(
    val statistics: Statistics? = null,
    val selectedPeriod: StatsPeriod = StatsPeriod.LAST_30_DAYS,
    val isLoading: Boolean = false,
    val error: String? = null
)
