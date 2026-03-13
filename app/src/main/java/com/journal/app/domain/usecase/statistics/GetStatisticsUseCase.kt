package com.journal.app.domain.usecase.statistics

import com.journal.app.domain.model.Statistics
import com.journal.app.domain.repository.JournalRepository
import java.time.LocalDate
import javax.inject.Inject

class GetStatisticsUseCase @Inject constructor(
    private val repository: JournalRepository
) {
    suspend operator fun invoke(start: LocalDate, end: LocalDate): Statistics =
        repository.getStatistics(start, end)

    suspend fun getMonthlyStatistics(year: Int, month: Int): Statistics {
        val start = LocalDate.of(year, month, 1)
        val end = start.withDayOfMonth(start.lengthOfMonth())
        return repository.getStatistics(start, end)
    }

    suspend fun getYearlyStatistics(year: Int): Statistics {
        val start = LocalDate.of(year, 1, 1)
        val end = LocalDate.of(year, 12, 31)
        return repository.getStatistics(start, end)
    }

    suspend fun getLast30DaysStatistics(): Statistics {
        val end = LocalDate.now()
        val start = end.minusDays(29)
        return repository.getStatistics(start, end)
    }
}
