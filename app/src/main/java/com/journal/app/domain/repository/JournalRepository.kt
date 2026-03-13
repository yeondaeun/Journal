package com.journal.app.domain.repository

import com.journal.app.domain.model.Journal
import com.journal.app.domain.model.Mood
import com.journal.app.domain.model.Statistics
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface JournalRepository {
    fun getAllJournals(): Flow<List<Journal>>
    suspend fun getJournalById(id: Long): Journal?
    fun getJournalsByDate(date: LocalDate): Flow<List<Journal>>
    fun getJournalsByDateRange(start: LocalDate, end: LocalDate): Flow<List<Journal>>
    fun searchJournals(query: String): Flow<List<Journal>>
    fun getJournalsByMood(mood: Mood): Flow<List<Journal>>
    suspend fun createJournal(journal: Journal): Long
    suspend fun updateJournal(journal: Journal)
    suspend fun deleteJournal(id: Long)
    fun getTotalJournalCount(): Flow<Int>
    suspend fun getStatistics(start: LocalDate, end: LocalDate): Statistics
}
