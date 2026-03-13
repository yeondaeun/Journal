package com.journal.app.domain.usecase.journal

import com.journal.app.domain.model.Journal
import com.journal.app.domain.model.Mood
import com.journal.app.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class GetJournalListUseCase @Inject constructor(
    private val repository: JournalRepository
) {
    fun getAll(): Flow<List<Journal>> = repository.getAllJournals()

    fun getByDate(date: LocalDate): Flow<List<Journal>> = repository.getJournalsByDate(date)

    fun getByDateRange(start: LocalDate, end: LocalDate): Flow<List<Journal>> =
        repository.getJournalsByDateRange(start, end)

    fun search(query: String): Flow<List<Journal>> = repository.searchJournals(query)

    fun getByMood(mood: Mood): Flow<List<Journal>> = repository.getJournalsByMood(mood)

    fun getTotalCount(): Flow<Int> = repository.getTotalJournalCount()
}
