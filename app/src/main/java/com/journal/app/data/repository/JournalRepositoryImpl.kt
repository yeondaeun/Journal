package com.journal.app.data.repository

import com.journal.app.data.local.dao.JournalDao
import com.journal.app.data.local.entity.JournalEntity
import com.journal.app.domain.model.Journal
import com.journal.app.domain.model.Mood
import com.journal.app.domain.model.Statistics
import com.journal.app.domain.model.Weather
import com.journal.app.domain.repository.JournalRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

class JournalRepositoryImpl @Inject constructor(
    private val journalDao: JournalDao,
    private val gson: Gson
) : JournalRepository {

    override fun getAllJournals(): Flow<List<Journal>> =
        journalDao.getAllJournals().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getJournalById(id: Long): Journal? =
        journalDao.getJournalById(id)?.toDomain()

    override fun getJournalsByDate(date: LocalDate): Flow<List<Journal>> {
        val startOfDay = date.atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
        val endOfDay = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
        return journalDao.getJournalsByDate(startOfDay, endOfDay).map { it.map { e -> e.toDomain() } }
    }

    override fun getJournalsByDateRange(start: LocalDate, end: LocalDate): Flow<List<Journal>> {
        val startTime = start.atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
        val endTime = end.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
        return journalDao.getJournalsByDateRange(startTime, endTime).map { it.map { e -> e.toDomain() } }
    }

    override fun searchJournals(query: String): Flow<List<Journal>> =
        journalDao.searchJournals(query).map { it.map { e -> e.toDomain() } }

    override fun getJournalsByMood(mood: Mood): Flow<List<Journal>> =
        journalDao.getJournalsByMood(mood.name).map { it.map { e -> e.toDomain() } }

    override suspend fun createJournal(journal: Journal): Long =
        journalDao.insertJournal(journal.toEntity())

    override suspend fun updateJournal(journal: Journal) =
        journalDao.updateJournal(journal.toEntity())

    override suspend fun deleteJournal(id: Long) =
        journalDao.deleteJournalById(id)

    override fun getTotalJournalCount(): Flow<Int> =
        journalDao.getTotalJournalCount()

    override suspend fun getStatistics(start: LocalDate, end: LocalDate): Statistics {
        val startTime = start.atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
        val endTime = end.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000

        val totalCount = journalDao.getJournalCountInRange(startTime, endTime)
        val avgWordCount = journalDao.getAverageWordCount(startTime, endTime) ?: 0f
        val moodDist = journalDao.getMoodDistribution(startTime, endTime)
        val dailyActivity = journalDao.getDailyWritingActivity(startTime, endTime)
        val maxWordCount = journalDao.getMaxWordCount() ?: 0
        val totalWordCount = journalDao.getTotalWordCount() ?: 0
        val allDates = journalDao.getAllWriteDates()
        val streakDays = calculateStreak(allDates)

        return Statistics(
            totalCount = totalCount,
            averageWordCount = avgWordCount.toInt(),
            moodDistribution = moodDist.associate { Mood.valueOf(it.mood) to it.count },
            dailyActivity = dailyActivity.associate { it.date to it.count },
            maxWordCount = maxWordCount,
            totalWordCount = totalWordCount,
            currentStreakDays = streakDays
        )
    }

    private fun calculateStreak(dates: List<String>): Int {
        if (dates.isEmpty()) return 0
        var streak = 1
        for (i in 0 until dates.size - 1) {
            val current = LocalDate.parse(dates[i])
            val next = LocalDate.parse(dates[i + 1])
            if (current.minusDays(1) == next) streak++ else break
        }
        return streak
    }

    private fun JournalEntity.toDomain(): Journal {
        val imagePathsType = object : TypeToken<List<String>>() {}.type
        val tagsType = object : TypeToken<List<String>>() {}.type
        return Journal(
            id = id,
            title = title,
            content = content,
            mood = runCatching { Mood.valueOf(mood) }.getOrDefault(Mood.NEUTRAL),
            weather = runCatching { Weather.valueOf(weather) }.getOrDefault(Weather.SUNNY),
            createdAt = createdAt,
            updatedAt = updatedAt,
            imagePaths = runCatching { gson.fromJson(imagePaths, imagePathsType) }.getOrDefault(emptyList()),
            audioPath = audioPath,
            tags = runCatching { gson.fromJson(tags, tagsType) }.getOrDefault(emptyList()),
            wordCount = wordCount,
            isAiDraft = isAiDraft
        )
    }

    private fun Journal.toEntity(): JournalEntity = JournalEntity(
        id = id,
        title = title,
        content = content,
        mood = mood.name,
        weather = weather.name,
        createdAt = createdAt,
        updatedAt = updatedAt,
        imagePaths = gson.toJson(imagePaths),
        audioPath = audioPath,
        tags = gson.toJson(tags),
        wordCount = wordCount,
        isAiDraft = isAiDraft
    )
}
